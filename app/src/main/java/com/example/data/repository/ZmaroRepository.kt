package com.example.data.repository

import com.example.data.local.GuestSessionPrefs
import com.example.data.local.GuestSessionStore
import com.example.data.local.SeedData
import com.example.data.local.ZmaroDao
import com.example.data.model.CircleEntity
import com.example.data.model.CircleMemberEntity
import com.example.data.model.CircleWithMembers
import com.example.data.model.CountryCityDirectory
import com.example.data.model.JoinCircleResult
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.PatunganTransactionEntity
import com.example.data.model.UserEntity
import com.example.data.model.VerificationTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

sealed interface SendMessageResult {
    data object Sent : SendMessageResult
    data object RateLimited : SendMessageResult
    data object Empty : SendMessageResult
}

class ZmaroRepository(
    private val dao: ZmaroDao,
    private val sessionStore: GuestSessionStore
) {
    private val rateLimiterMutex = Mutex()
    private val messageTimestamps = ArrayDeque<Long>()

    val sessionPrefsFlow: Flow<GuestSessionPrefs> = sessionStore.sessionFlow

    suspend fun bootstrap(): UserEntity {
        SeedData.populateIfEmpty(dao)
        return sessionStore.ensureGuestUser(dao)
    }

    fun observeUser(userId: String): Flow<UserEntity?> = dao.observeUser(userId)

    fun observeCirclesWithMembers(currentUserId: String): Flow<List<CircleWithMembers>> {
        return combine(
            dao.observeAllCircles(),
            dao.observeAllMembers()
        ) { circles, allMembers ->
            val grouped = allMembers.groupBy { it.circleId }
            circles.map { circle ->
                val members = grouped[circle.id].orEmpty()
                val myMembership = members.firstOrNull { it.userId == currentUserId }
                CircleWithMembers(
                    circle = circle,
                    members = members,
                    isJoinedByCurrentUser = myMembership != null,
                    currentUserMember = myMembership
                )
            }
        }
    }

    fun observeMessages(circleId: String): Flow<List<MessageEntity>> =
        dao.observeMessagesForCircle(circleId)

    fun observeTransactionsForCircle(circleId: String): Flow<List<PatunganTransactionEntity>> =
        dao.observeTransactionsForCircle(circleId)

    fun observeTransactionsForUser(userId: String): Flow<List<PatunganTransactionEntity>> =
        dao.observeTransactionsForUser(userId)

    suspend fun selectCity(cityName: String) {
        sessionStore.setSelectedCity(cityName)
    }

    suspend fun selectCategory(categoryId: String) {
        sessionStore.setSelectedCategory(categoryId)
    }

    suspend fun joinCircle(circleId: String, user: UserEntity): JoinCircleResult {
        val isVerified = user.verificationTier != VerificationTier.GUEST.name
        return dao.joinCircleAtomically(circleId, user, isVerified)
    }

    suspend fun leaveCircle(circleId: String, user: UserEntity) {
        dao.removeMember(circleId, user.id)
        dao.insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                circleId = circleId,
                senderId = "system",
                senderName = "zmaro",
                senderEmoji = "👋",
                senderVerified = true,
                content = "${user.nickname} stepped out — 1 spot just opened up!",
                type = MessageType.SYSTEM.name,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun createCircle(
        host: UserEntity,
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
        patunganLabel: String
    ): String {
        val cityEntry = CountryCityDirectory.globalCities195.firstOrNull {
            it.city.equals(cityName, ignoreCase = true)
        } ?: CountryCityDirectory.featuredIndonesianAndHubCities.first()

        val circleId = "circle_${UUID.randomUUID().toString().take(8)}"
        val isVerified = host.verificationTier != VerificationTier.GUEST.name
        val cleanTitle = sanitizeInput(title).take(80)
        val cleanLocation = sanitizeInput(microLocation).take(80)
        val cleanDesc = sanitizeInput(description).ifBlank {
            "Friendly local micro-circle in ${cityEntry.city}. Come as you are!"
        }

        val entity = CircleEntity(
            id = circleId,
            emoji = emoji,
            title = cleanTitle,
            description = cleanDesc,
            cityName = cityEntry.city,
            countryName = cityEntry.country,
            countryFlag = cityEntry.flag,
            microLocation = cleanLocation,
            mapsQuery = "$cleanLocation ${cityEntry.city}",
            latitude = cityEntry.latitude,
            longitude = cityEntry.longitude,
            startTimeMillis = System.currentTimeMillis() + startsInMinutes * 60_000L,
            timeLabel = timeLabel,
            categoryId = categoryId,
            hostId = host.id,
            hostName = host.nickname,
            hostEmoji = host.avatarEmoji,
            hostVerified = isVerified,
            hostTrustScore = host.trustScore,
            maxSpots = maxSpots.coerceIn(4, 12),
            patunganPerPersonIdr = patunganPerPersonIdr.coerceAtLeast(0),
            patunganLabel = sanitizeInput(patunganLabel).take(60)
        )
        dao.createCircleWithHost(entity, host, isVerified)
        return circleId
    }

    suspend fun sendMessage(
        circleId: String,
        user: UserEntity,
        rawContent: String,
        type: MessageType = MessageType.TEXT
    ): SendMessageResult {
        val sanitized = sanitizeInput(rawContent)
        if (sanitized.isBlank()) return SendMessageResult.Empty

        // Token-bucket style anti-spam window: max 6 messages per 10 seconds
        val now = System.currentTimeMillis()
        val allowed = rateLimiterMutex.withLock {
            while (messageTimestamps.isNotEmpty() && now - messageTimestamps.first() > 10_000L) {
                messageTimestamps.removeFirst()
            }
            if (messageTimestamps.size >= 6) {
                false
            } else {
                messageTimestamps.addLast(now)
                true
            }
        }
        if (!allowed) return SendMessageResult.RateLimited

        val isVerified = user.verificationTier != VerificationTier.GUEST.name
        dao.insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                circleId = circleId,
                senderId = user.id,
                senderName = user.nickname,
                senderEmoji = user.avatarEmoji,
                senderVerified = isVerified,
                content = sanitized,
                type = type.name,
                createdAt = now
            )
        )
        return SendMessageResult.Sent
    }

    suspend fun reactToMessage(message: MessageEntity, emoji: String) {
        val map = parseReactions(message.reactionsSummary).toMutableMap()
        val current = map[emoji] ?: 0
        map[emoji] = current + 1
        val serialized = map.entries.joinToString(",") { "${it.key}:${it.value}" }
        dao.updateMessageReactions(message.id, serialized)
    }

    suspend fun checkIn(circleId: String, user: UserEntity, locationNote: String) {
        dao.checkInAndBoostTrust(circleId, user, locationNote)
    }

    suspend fun settlePatungan(
        circle: CircleEntity,
        user: UserEntity,
        method: String
    ): PatunganTransactionEntity {
        val isVerified = user.verificationTier != VerificationTier.GUEST.name
        return dao.settlePatungan(circle, user, isVerified, method)
    }

    suspend fun reportMessage(
        circleId: String,
        message: MessageEntity,
        reporterId: String,
        reason: String
    ) {
        dao.reportAndHideMessage(
            circleId = circleId,
            messageId = message.id,
            targetUserId = message.senderId,
            reporterId = reporterId,
            reason = reason
        )
    }

    suspend fun updateProfile(
        user: UserEntity,
        newNickname: String,
        newAvatarEmoji: String,
        newBio: String
    ) {
        val cleanName = sanitizeInput(newNickname).ifBlank { user.nickname }.take(32)
        val cleanBio = sanitizeInput(newBio).ifBlank { user.bio }.take(120)
        dao.upsertUser(
            user.copy(
                nickname = cleanName,
                avatarEmoji = newAvatarEmoji,
                bio = cleanBio
            )
        )
    }

    suspend fun upgradeVerificationTier(user: UserEntity, targetTier: VerificationTier) {
        val boostedTrust = when (targetTier) {
            VerificationTier.PHONE_VERIFIED -> maxOf(user.trustScore, 96)
            VerificationTier.FELLOW_GOLD -> maxOf(user.trustScore, 99)
            VerificationTier.GUEST -> user.trustScore
        }
        dao.upsertUser(
            user.copy(
                isGuest = targetTier == VerificationTier.GUEST,
                verificationTier = targetTier.name,
                trustScore = boostedTrust
            )
        )
    }

    private fun sanitizeInput(input: String): String {
        return input
            .replace(Regex("<[^>]*>"), "")
            .replace(Regex("[\\u0000-\\u001F]"), " ")
            .trim()
    }

    companion object {
        fun parseReactions(summary: String): Map<String, Int> {
            if (summary.isBlank()) return emptyMap()
            return summary.split(",").mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size == 2) {
                    val count = parts[1].toIntOrNull()
                    if (count != null && count > 0) parts[0] to count else null
                } else null
            }.toMap()
        }
    }
}
