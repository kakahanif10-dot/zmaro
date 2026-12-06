package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class VerificationTier(val label: String, val badgeEmoji: String, val maxHostSpots: Int) {
    GUEST("Guest Fellow", "🌱", 6),
    PHONE_VERIFIED("Verified Fellow", "✅", 8),
    FELLOW_GOLD("Gold Fellow", "🏅", 12)
}

enum class MessageType {
    TEXT,
    SYSTEM,
    ICEBREAKER,
    CHECKIN,
    PATUNGAN
}

enum class PatunganStatus(val label: String) {
    NONE("Free Meetup"),
    PENDING("Pending ⏳"),
    PAID("Paid ✅")
}

data class VibeCategory(
    val id: String,
    val emoji: String,
    val label: String
)

val DEFAULT_VIBE_CATEGORIES = listOf(
    VibeCategory("ALL", "🔥", "All Vibes"),
    VibeCategory("RUN", "🏃", "Morning Run"),
    VibeCategory("COFFEE", "☕", "Coffee & Talk"),
    VibeCategory("BADMINTON", "🏸", "Badminton"),
    VibeCategory("TECH", "💻", "Tech & AI"),
    VibeCategory("BOOKS", "📚", "Book Swap"),
    VibeCategory("PLANTS", "🪴", "Plant Lovers"),
    VibeCategory("GAMES", "🎲", "Board Games")
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    val avatarEmoji: String,
    val isGuest: Boolean = true,
    val verificationTier: String = VerificationTier.GUEST.name,
    val trustScore: Int = 92,
    val attendedCount: Int = 1,
    val hostedCount: Int = 0,
    val bio: String = "Exploring real places with real people.",
    val homeCity: String = "Batu",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "circles",
    indices = [
        Index(value = ["cityName", "categoryId"], name = "idx_events_city_category"),
        Index(value = ["startTimeMillis"], name = "idx_events_start_time")
    ]
)
data class CircleEntity(
    @PrimaryKey val id: String,
    val emoji: String,
    val title: String,
    val description: String,
    val cityName: String,
    val countryName: String,
    val countryFlag: String,
    val microLocation: String,
    val mapsQuery: String,
    val latitude: Double,
    val longitude: Double,
    val startTimeMillis: Long,
    val timeLabel: String,
    val categoryId: String,
    val hostId: String,
    val hostName: String,
    val hostEmoji: String,
    val hostVerified: Boolean,
    val hostTrustScore: Int,
    val maxSpots: Int,
    val patunganPerPersonIdr: Int = 0,
    val patunganLabel: String = "",
    val archiveAfterHours: Int = 24,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "circle_members",
    indices = [
        Index(value = ["circleId", "userId"], unique = true, name = "idx_member_circle_user")
    ]
)
data class CircleMemberEntity(
    @PrimaryKey val id: String,
    val circleId: String,
    val userId: String,
    val displayName: String,
    val avatarEmoji: String,
    val isVerified: Boolean,
    val trustScore: Int,
    val isCheckedIn: Boolean = false,
    val checkedInAt: Long? = null,
    val patunganStatus: String = PatunganStatus.NONE.name,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "messages",
    indices = [
        Index(value = ["circleId", "createdAt"], name = "idx_messages_group_created")
    ]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val circleId: String,
    val senderId: String,
    val senderName: String,
    val senderEmoji: String,
    val senderVerified: Boolean,
    val content: String,
    val type: String = MessageType.TEXT.name,
    val reactionsSummary: String = "",
    val isHidden: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "patungan_transactions",
    indices = [
        Index(value = ["circleId", "userId"], name = "idx_patungan_circle_user")
    ]
)
data class PatunganTransactionEntity(
    @PrimaryKey val id: String,
    val circleId: String,
    val circleTitle: String,
    val userId: String,
    val userName: String,
    val amountIdr: Int,
    val method: String = "QRIS",
    val status: String = PatunganStatus.PAID.name,
    val referenceCode: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val circleId: String,
    val targetMessageId: String?,
    val targetUserId: String,
    val reporterId: String,
    val reason: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class CircleWithMembers(
    val circle: CircleEntity,
    val members: List<CircleMemberEntity>,
    val isJoinedByCurrentUser: Boolean,
    val currentUserMember: CircleMemberEntity?
) {
    val filledSpots: Int get() = members.size
    val spotsRemaining: Int get() = (circle.maxSpots - members.size).coerceAtLeast(0)
    val isFull: Boolean get() = members.size >= circle.maxSpots
    val paidCount: Int get() = members.count { it.patunganStatus == PatunganStatus.PAID.name }
}

sealed interface JoinCircleResult {
    data class Joined(val circleId: String) : JoinCircleResult
    data class AlreadyMember(val circleId: String) : JoinCircleResult
    data object CircleFull : JoinCircleResult
    data object NotFound : JoinCircleResult
}
