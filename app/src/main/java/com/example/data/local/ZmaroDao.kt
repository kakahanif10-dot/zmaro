package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.model.CircleEntity
import com.example.data.model.CircleMemberEntity
import com.example.data.model.JoinCircleResult
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.PatunganStatus
import com.example.data.model.PatunganTransactionEntity
import com.example.data.model.ReportEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface ZmaroDao {

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUser(userId: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("SELECT * FROM circles ORDER BY startTimeMillis ASC")
    fun observeAllCircles(): Flow<List<CircleEntity>>

    @Query("SELECT * FROM circles WHERE id = :circleId LIMIT 1")
    fun observeCircle(circleId: String): Flow<CircleEntity?>

    @Query("SELECT * FROM circles WHERE id = :circleId LIMIT 1")
    suspend fun getCircle(circleId: String): CircleEntity?

    @Query("SELECT * FROM circle_members ORDER BY joinedAt ASC")
    fun observeAllMembers(): Flow<List<CircleMemberEntity>>

    @Query("SELECT * FROM circle_members WHERE circleId = :circleId ORDER BY joinedAt ASC")
    fun observeMembersForCircle(circleId: String): Flow<List<CircleMemberEntity>>

    @Query("SELECT COUNT(*) FROM circle_members WHERE circleId = :circleId")
    suspend fun countMembersForCircle(circleId: String): Int

    @Query("SELECT * FROM circle_members WHERE circleId = :circleId AND userId = :userId LIMIT 1")
    suspend fun getMembership(circleId: String, userId: String): CircleMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCircles(circles: List<CircleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCircle(circle: CircleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<CircleMemberEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMember(member: CircleMemberEntity): Long

    @Query("DELETE FROM circle_members WHERE circleId = :circleId AND userId = :userId")
    suspend fun removeMember(circleId: String, userId: String)

    @Query("UPDATE circle_members SET isCheckedIn = 1, checkedInAt = :checkedInAt WHERE circleId = :circleId AND userId = :userId")
    suspend fun markCheckedIn(circleId: String, userId: String, checkedInAt: Long)

    @Query("UPDATE circle_members SET patunganStatus = :status WHERE circleId = :circleId AND userId = :userId")
    suspend fun updateMemberPatunganStatus(circleId: String, userId: String, status: String)

    @Query("SELECT * FROM messages WHERE circleId = :circleId AND isHidden = 0 ORDER BY createdAt ASC")
    fun observeMessagesForCircle(circleId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET reactionsSummary = :reactions WHERE id = :messageId")
    suspend fun updateMessageReactions(messageId: String, reactions: String)

    @Query("UPDATE messages SET isHidden = 1 WHERE id = :messageId")
    suspend fun hideMessage(messageId: String)

    @Query("SELECT * FROM patungan_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactionsForUser(userId: String): Flow<List<PatunganTransactionEntity>>

    @Query("SELECT * FROM patungan_transactions WHERE circleId = :circleId ORDER BY createdAt DESC")
    fun observeTransactionsForCircle(circleId: String): Flow<List<PatunganTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: PatunganTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<PatunganTransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("SELECT COUNT(*) FROM circles")
    suspend fun countCircles(): Int

    /**
     * Atomic seat reservation transaction:
     * Prevents race conditions / overbooking so a capped circle (e.g. 6 spots)
     * never exceeds maxSpots under concurrent taps.
     */
    @Transaction
    suspend fun joinCircleAtomically(
        circleId: String,
        user: UserEntity,
        isVerified: Boolean
    ): JoinCircleResult {
        val circle = getCircle(circleId) ?: return JoinCircleResult.NotFound
        val existing = getMembership(circleId, user.id)
        if (existing != null) {
            return JoinCircleResult.AlreadyMember(circleId)
        }
        val currentCount = countMembersForCircle(circleId)
        if (currentCount >= circle.maxSpots) {
            return JoinCircleResult.CircleFull
        }

        val initialPatungan = if (circle.patunganPerPersonIdr > 0) {
            PatunganStatus.PENDING.name
        } else {
            PatunganStatus.NONE.name
        }

        insertMember(
            CircleMemberEntity(
                id = "${circleId}_${user.id}",
                circleId = circleId,
                userId = user.id,
                displayName = user.nickname,
                avatarEmoji = user.avatarEmoji,
                isVerified = isVerified,
                trustScore = user.trustScore,
                isCheckedIn = false,
                patunganStatus = initialPatungan,
                joinedAt = System.currentTimeMillis()
            )
        )

        insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                circleId = circleId,
                senderId = "system",
                senderName = "zmaro",
                senderEmoji = "✨",
                senderVerified = true,
                content = "${user.avatarEmoji} ${user.nickname} just grabbed a spot! Say hi with an icebreaker below.",
                type = MessageType.SYSTEM.name,
                createdAt = System.currentTimeMillis()
            )
        )
        return JoinCircleResult.Joined(circleId)
    }

    @Transaction
    suspend fun createCircleWithHost(
        circle: CircleEntity,
        host: UserEntity,
        isHostVerified: Boolean
    ) {
        insertCircle(circle)
        insertMember(
            CircleMemberEntity(
                id = "${circle.id}_${host.id}",
                circleId = circle.id,
                userId = host.id,
                displayName = host.nickname,
                avatarEmoji = host.avatarEmoji,
                isVerified = isHostVerified,
                trustScore = host.trustScore,
                isCheckedIn = false,
                patunganStatus = if (circle.patunganPerPersonIdr > 0) PatunganStatus.PAID.name else PatunganStatus.NONE.name,
                joinedAt = System.currentTimeMillis()
            )
        )
        upsertUser(host.copy(hostedCount = host.hostedCount + 1))
        insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                circleId = circle.id,
                senderId = "system",
                senderName = "zmaro",
                senderEmoji = "🎉",
                senderVerified = true,
                content = "Welcome to ${circle.emoji} ${circle.title}! This micro-circle is capped at ${circle.maxSpots} fellows and auto-archives 24h after meetup.",
                type = MessageType.ICEBREAKER.name,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    @Transaction
    suspend fun checkInAndBoostTrust(
        circleId: String,
        user: UserEntity,
        locationNote: String
    ) {
        val existing = getMembership(circleId, user.id) ?: return
        if (existing.isCheckedIn) return
        val now = System.currentTimeMillis()
        markCheckedIn(circleId, user.id, now)
        val boostedTrust = (user.trustScore + 2).coerceAtMost(100)
        upsertUser(
            user.copy(
                trustScore = boostedTrust,
                attendedCount = user.attendedCount + 1
            )
        )
        insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                circleId = circleId,
                senderId = user.id,
                senderName = user.nickname,
                senderEmoji = user.avatarEmoji,
                senderVerified = existing.isVerified,
                content = "📍 I'm Here! Checked in at $locationNote (+2% Trust Score)",
                type = MessageType.CHECKIN.name,
                createdAt = now
            )
        )
    }

    @Transaction
    suspend fun settlePatungan(
        circle: CircleEntity,
        user: UserEntity,
        isVerified: Boolean,
        method: String
    ): PatunganTransactionEntity {
        val now = System.currentTimeMillis()
        val ref = "ZMR-${(100000..999999).random()}"
        val tx = PatunganTransactionEntity(
            id = UUID.randomUUID().toString(),
            circleId = circle.id,
            circleTitle = "${circle.emoji} ${circle.title}",
            userId = user.id,
            userName = user.nickname,
            amountIdr = circle.patunganPerPersonIdr,
            method = method,
            status = PatunganStatus.PAID.name,
            referenceCode = ref,
            createdAt = now
        )
        insertTransaction(tx)
        updateMemberPatunganStatus(circle.id, user.id, PatunganStatus.PAID.name)
        insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                circleId = circle.id,
                senderId = user.id,
                senderName = user.nickname,
                senderEmoji = user.avatarEmoji,
                senderVerified = isVerified,
                content = "💸 Paid Rp ${formatIdr(circle.patunganPerPersonIdr)} patungan via $method ($ref) ✅",
                type = MessageType.PATUNGAN.name,
                createdAt = now
            )
        )
        return tx
    }

    @Transaction
    suspend fun reportAndHideMessage(
        circleId: String,
        messageId: String?,
        targetUserId: String,
        reporterId: String,
        reason: String
    ) {
        insertReport(
            ReportEntity(
                id = UUID.randomUUID().toString(),
                circleId = circleId,
                targetMessageId = messageId,
                targetUserId = targetUserId,
                reporterId = reporterId,
                reason = reason
            )
        )
        if (messageId != null) {
            hideMessage(messageId)
        }
    }
}

private fun formatIdr(amount: Int): String {
    return String.format(java.util.Locale.US, "%,d", amount).replace(',', '.')
}
