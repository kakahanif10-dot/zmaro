package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserEntity
import com.example.data.model.VerificationTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "zmaro_guest_session")

data class GuestSessionPrefs(
    val userId: String,
    val selectedCity: String,
    val selectedCategory: String
)

class GuestSessionStore(private val context: Context) {

    private object Keys {
        val USER_ID = stringPreferencesKey("guest_user_id")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val SELECTED_CATEGORY = stringPreferencesKey("selected_category")
    }

    val sessionFlow: Flow<GuestSessionPrefs> = context.dataStore.data.map { prefs ->
        GuestSessionPrefs(
            userId = prefs[Keys.USER_ID] ?: "",
            selectedCity = prefs[Keys.SELECTED_CITY] ?: "Batu",
            selectedCategory = prefs[Keys.SELECTED_CATEGORY] ?: "ALL"
        )
    }

    suspend fun ensureGuestUser(dao: ZmaroDao): UserEntity {
        val prefs = context.dataStore.data.first()
        var userId = prefs[Keys.USER_ID]
        if (userId.isNullOrBlank()) {
            userId = "guest_${UUID.randomUUID().toString().take(8)}"
            context.dataStore.edit { it[Keys.USER_ID] = userId }
        }

        val existing = dao.getUser(userId)
        if (existing != null) return existing

        val funNicknames = listOf(
            "Happy Otter" to "🦦",
            "Sunny Fox" to "🦊",
            "Curious Panda" to "🐼",
            "Breezy Koala" to "🐨",
            "Chill Capybara" to "🦫",
            "Bright Owl" to "🦉",
            "Kind Dolphin" to "🐬"
        )
        val (baseName, emoji) = funNicknames.random()
        val tag = (100..999).random()
        val newUser = UserEntity(
            id = userId,
            nickname = "$baseName #$tag",
            avatarEmoji = emoji,
            isGuest = true,
            verificationTier = VerificationTier.GUEST.name,
            trustScore = 94,
            attendedCount = 1,
            hostedCount = 0,
            bio = "Ready to meet real people in real places!",
            homeCity = prefs[Keys.SELECTED_CITY] ?: "Batu"
        )
        dao.upsertUser(newUser)
        return newUser
    }

    suspend fun setSelectedCity(city: String) {
        context.dataStore.edit { it[Keys.SELECTED_CITY] = city }
    }

    suspend fun setSelectedCategory(categoryId: String) {
        context.dataStore.edit { it[Keys.SELECTED_CATEGORY] = categoryId }
    }
}
