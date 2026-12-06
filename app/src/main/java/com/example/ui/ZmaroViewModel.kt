package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GuestSessionPrefs
import com.example.data.local.GuestSessionStore
import com.example.data.local.ZmaroDatabase
import com.example.data.model.CircleWithMembers
import com.example.data.model.CountryCityDirectory
import com.example.data.model.JoinCircleResult
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.PatunganTransactionEntity
import com.example.data.model.UserEntity
import com.example.data.model.VerificationTier
import com.example.data.repository.SendMessageResult
import com.example.data.repository.ZmaroRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ZmaroUiState(
    val isBooting: Boolean = true,
    val currentUser: UserEntity? = null,
    val selectedCity: String = "Batu",
    val selectedCategory: String = "ALL",
    val discoverCircles: List<CircleWithMembers> = emptyList(),
    val myCircles: List<CircleWithMembers> = emptyList(),
    val allCircles: List<CircleWithMembers> = emptyList(),
    val userTransactions: List<PatunganTransactionEntity> = emptyList(),
    val isRefreshing: Boolean = false
)

sealed interface ZmaroUiEvent {
    data class NavigateToChat(val circleId: String) : ZmaroUiEvent
    data class ShowMessage(val message: String) : ZmaroUiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class ZmaroViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ZmaroDatabase.getInstance(application)
    private val sessionStore = GuestSessionStore(application)
    private val repository = ZmaroRepository(database.zmaroDao(), sessionStore)

    private val _events = MutableSharedFlow<ZmaroUiEvent>(extraBufferCapacity = 16)
    val events = _events.asSharedFlow()

    private val _isRefreshing = MutableStateFlow(false)
    private val _isBooting = MutableStateFlow(true)

    private val sessionFlow: StateFlow<GuestSessionPrefs> = repository.sessionPrefsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, GuestSessionPrefs("", "Batu", "ALL"))

    private val currentUserFlow: Flow<UserEntity?> = sessionFlow.flatMapLatest { prefs ->
        if (prefs.userId.isBlank()) flowOf(null) else repository.observeUser(prefs.userId)
    }

    private val circlesFlow: Flow<List<CircleWithMembers>> = sessionFlow.flatMapLatest { prefs ->
        if (prefs.userId.isBlank()) flowOf(emptyList())
        else repository.observeCirclesWithMembers(prefs.userId)
    }

    private val transactionsFlow: Flow<List<PatunganTransactionEntity>> = sessionFlow.flatMapLatest { prefs ->
        if (prefs.userId.isBlank()) flowOf(emptyList())
        else repository.observeTransactionsForUser(prefs.userId)
    }

    val uiState: StateFlow<ZmaroUiState> = combine(
        _isBooting,
        currentUserFlow,
        sessionFlow,
        circlesFlow,
        transactionsFlow,
        _isRefreshing
    ) { values ->
        val booting = values[0] as Boolean
        val user = values[1] as UserEntity?
        val prefs = values[2] as GuestSessionPrefs
        @Suppress("UNCHECKED_CAST")
        val allCircles = values[3] as List<CircleWithMembers>
        @Suppress("UNCHECKED_CAST")
        val txs = values[4] as List<PatunganTransactionEntity>
        val refreshing = values[5] as Boolean

        val filteredDiscover = allCircles.filter { item ->
            val cityMatch = prefs.selectedCity.equals("All Cities", ignoreCase = true) ||
                item.circle.cityName.equals(prefs.selectedCity, ignoreCase = true)
            val catMatch = prefs.selectedCategory == "ALL" ||
                item.circle.categoryId.equals(prefs.selectedCategory, ignoreCase = true)
            cityMatch && catMatch
        }

        val joined = allCircles.filter { it.isJoinedByCurrentUser }

        ZmaroUiState(
            isBooting = booting && user == null,
            currentUser = user,
            selectedCity = prefs.selectedCity,
            selectedCategory = prefs.selectedCategory,
            discoverCircles = filteredDiscover,
            myCircles = joined,
            allCircles = allCircles,
            userTransactions = txs,
            isRefreshing = refreshing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ZmaroUiState()
    )

    init {
        viewModelScope.launch {
            repository.bootstrap()
            _isBooting.value = false
        }
    }

    fun observeMessagesForCircle(circleId: String): Flow<List<MessageEntity>> =
        repository.observeMessages(circleId)

    fun observeTransactionsForCircle(circleId: String): Flow<List<PatunganTransactionEntity>> =
        repository.observeTransactionsForCircle(circleId)

    fun selectCity(cityName: String) {
        viewModelScope.launch {
            repository.selectCity(cityName)
        }
    }

    fun selectCategory(categoryId: String) {
        viewModelScope.launch {
            repository.selectCategory(categoryId)
        }
    }

    fun autoDetectCity(latitude: Double, longitude: Double) {
        val nearest = CountryCityDirectory.findNearestCity(latitude, longitude)
        viewModelScope.launch {
            repository.selectCity(nearest.city)
            _events.emit(ZmaroUiEvent.ShowMessage("📍 Switched to ${nearest.flag} ${nearest.city}"))
        }
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _isRefreshing.value = true
            kotlinx.coroutines.delay(450)
            _isRefreshing.value = false
            _events.emit(ZmaroUiEvent.ShowMessage("✨ Circles synced in ${uiState.value.selectedCity}"))
        }
    }

    fun joinCircleAndOpenChat(circleId: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            when (val result = repository.joinCircle(circleId, user)) {
                is JoinCircleResult.Joined -> {
                    _events.emit(ZmaroUiEvent.NavigateToChat(result.circleId))
                }
                is JoinCircleResult.AlreadyMember -> {
                    _events.emit(ZmaroUiEvent.NavigateToChat(result.circleId))
                }
                JoinCircleResult.CircleFull -> {
                    _events.emit(ZmaroUiEvent.ShowMessage("😬 Circle just filled up! Pick another nearby spot."))
                }
                JoinCircleResult.NotFound -> {
                    _events.emit(ZmaroUiEvent.ShowMessage("Circle no longer exists."))
                }
            }
        }
    }

    fun leaveCircle(circleId: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.leaveCircle(circleId, user)
            _events.emit(ZmaroUiEvent.ShowMessage("👋 Left circle — your spot is now open for another fellow."))
        }
    }

    fun createCircle(
        emoji: String,
        title: String,
        description: String,
        cityName: String,
        microLocation: String,
        timeLabel: String,
        startsInMinutes: Long,
        categoryId: String,
        maxSpots: Int,
        patunganPerPersonIdr: Int,
        patunganLabel: String,
        onCreated: (String) -> Unit
    ) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            val circleId = repository.createCircle(
                host = user,
                emoji = emoji,
                title = title,
                description = description,
                cityName = cityName,
                microLocation = microLocation,
                timeLabel = timeLabel,
                startsInMinutes = startsInMinutes,
                categoryId = categoryId,
                maxSpots = maxSpots,
                patunganPerPersonIdr = patunganPerPersonIdr,
                patunganLabel = patunganLabel
            )
            repository.selectCity(cityName)
            repository.selectCategory("ALL")
            _events.emit(ZmaroUiEvent.ShowMessage("🚀 Your circle is live in $cityName!"))
            onCreated(circleId)
        }
    }

    fun sendChatMessage(
        circleId: String,
        text: String,
        type: MessageType = MessageType.TEXT
    ) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            when (repository.sendMessage(circleId, user, text, type)) {
                SendMessageResult.RateLimited -> {
                    _events.emit(ZmaroUiEvent.ShowMessage("⏳ Slow down a bit — anti-spam protection active."))
                }
                SendMessageResult.Empty, SendMessageResult.Sent -> Unit
            }
        }
    }

    fun reactToMessage(message: MessageEntity, emoji: String) {
        viewModelScope.launch {
            repository.reactToMessage(message, emoji)
        }
    }

    fun checkInToCircle(circleId: String, locationNote: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.checkIn(circleId, user, locationNote)
            _events.emit(ZmaroUiEvent.ShowMessage("📍 Checked in! Attendance Trust Score boosted."))
        }
    }

    fun settlePatungan(circleId: String, method: String) {
        val user = uiState.value.currentUser ?: return
        val circleWithMembers = uiState.value.allCircles.firstOrNull { it.circle.id == circleId } ?: return
        viewModelScope.launch {
            val tx = repository.settlePatungan(circleWithMembers.circle, user, method)
            _events.emit(ZmaroUiEvent.ShowMessage("✅ Patungan paid via $method (${tx.referenceCode})"))
        }
    }

    fun reportMessage(circleId: String, message: MessageEntity, reason: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.reportMessage(circleId, message, user.id, reason)
            _events.emit(ZmaroUiEvent.ShowMessage("🛡️ Reported & hidden. Thank you for keeping zmaro safe."))
        }
    }

    fun updateProfile(nickname: String, avatarEmoji: String, bio: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateProfile(user, nickname, avatarEmoji, bio)
            _events.emit(ZmaroUiEvent.ShowMessage("✨ Profile updated!"))
        }
    }

    fun upgradeVerification(tier: VerificationTier) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.upgradeVerificationTier(user, tier)
            val msg = when (tier) {
                VerificationTier.PHONE_VERIFIED -> "✅ Welcome to Verified Fellows! Host capacity increased to 8."
                VerificationTier.FELLOW_GOLD -> "🏅 Gold Fellow unlocked! Host capacity up to 12 & priority trust badge."
                VerificationTier.GUEST -> "Switched to Guest mode."
            }
            _events.emit(ZmaroUiEvent.ShowMessage(msg))
        }
    }
}
