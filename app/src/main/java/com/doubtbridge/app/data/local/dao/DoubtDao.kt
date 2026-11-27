package com.doubtbridge.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import kotlinx.coroutines.flow.Flow

/**
 * Chat / doubt storage.
 */
@Dao
interface DoubtDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(doubt: DoubtEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(doubts: List<DoubtEntity>)

    /** Full conversation between one student and one faculty member, oldest first. */
    @Query("SELECT * FROM doubts WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun observeConversation(conversationId: String): Flow<List<DoubtEntity>>

    @Query("SELECT * FROM doubts WHERE studentId = :studentId ORDER BY timestamp DESC")
    fun observeDoubtsForStudent(studentId: String): Flow<List<DoubtEntity>>

    @Query("SELECT * FROM doubts WHERE teacherId = :teacherId ORDER BY timestamp DESC")
    fun observeDoubtsForTeacher(teacherId: String): Flow<List<DoubtEntity>>

    /** Teacher dashboard: pending queries (OPEN + IN_PROGRESS), most urgent first. */
    @Query(
        """
        SELECT * FROM doubts
        WHERE teacherId = :teacherId AND status IN ('OPEN', 'IN_PROGRESS')
        ORDER BY
            CASE priority
                WHEN 'HIGH' THEN 0
                WHEN 'MEDIUM' THEN 1
                ELSE 2
            END,
            timestamp DESC
        """
    )
    fun observePendingDoubts(teacherId: String): Flow<List<DoubtEntity>>

    /** Marks the whole thread resolved (status + audit fields on every row). */
    @Query(
        """
        UPDATE doubts
        SET status = 'RESOLVED', resolvedAt = :resolvedAt, resolvedBy = :resolvedBy
        WHERE conversationId = :conversationId
        """
    )
    suspend fun resolveConversation(conversationId: String, resolvedBy: String, resolvedAt: Long)

    /** Reopens a resolved thread (new message or explicit "Reopen"). */
    @Query(
        """
        UPDATE doubts
        SET status = 'OPEN', resolvedAt = NULL, resolvedBy = NULL
        WHERE conversationId = :conversationId
        """
    )
    suspend fun reopenConversation(conversationId: String)

    @Query("SELECT * FROM doubts WHERE conversationId = :conversationId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessage(conversationId: String): DoubtEntity?

    /** Unread badge: messages sent by the other side that were never opened. */
    @Query("SELECT COUNT(*) FROM doubts WHERE teacherId = :teacherId AND isRead = 0 AND senderId != :teacherId")
    fun observeUnreadCountForTeacher(teacherId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM doubts WHERE studentId = :studentId AND isRead = 0 AND senderId != :studentId")
    fun observeUnreadCountForStudent(studentId: String): Flow<Int>

    @Query("UPDATE doubts SET isRead = 1 WHERE conversationId = :conversationId AND senderId != :readerId")
    suspend fun markConversationAsRead(conversationId: String, readerId: String)

    @Query("UPDATE doubts SET status = :status WHERE id = :messageId")
    suspend fun updateStatus(messageId: Long, status: DoubtStatus)

    @Query("UPDATE doubts SET status = :status WHERE conversationId = :conversationId")
    suspend fun updateConversationStatus(conversationId: String, status: DoubtStatus)

    @Query("DELETE FROM doubts WHERE conversationId = :conversationId")
    suspend fun deleteConversation(conversationId: String)

    /** Delete-account support: removes every thread this user takes part in. */
    @Query("DELETE FROM doubts WHERE studentId = :userId OR teacherId = :userId")
    suspend fun deleteDoubtsForUser(userId: String)

    /** Delete-account cleanup of copied attachment files. */
    @Query("SELECT attachmentUri FROM doubts WHERE (studentId = :userId OR teacherId = :userId) AND attachmentUri IS NOT NULL")
    suspend fun getAttachmentUrisForUser(userId: String): List<String>

    /** Clear-chat cleanup of copied attachment files. */
    @Query("SELECT attachmentUri FROM doubts WHERE attachmentUri IS NOT NULL")
    suspend fun getAllAttachmentUris(): List<String>

    @Query("DELETE FROM doubts")
    suspend fun clearAll()
}
