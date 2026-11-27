package com.doubtbridge.app.data.repository

import com.doubtbridge.app.data.local.dao.DoubtDao
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.chatThreadId
import kotlinx.coroutines.flow.Flow

/**
 * Chat / doubt repository. Every read returns a [Flow] so the UI updates reactively.
 */
class DoubtRepository(private val doubtDao: DoubtDao) {

    /* ------------------------------- Reads ------------------------------- */

    fun observeConversation(conversationId: String): Flow<List<DoubtEntity>> =
        doubtDao.observeConversation(conversationId)

    fun observeConversationBetween(userId: String, partnerId: String): Flow<List<DoubtEntity>> =
        doubtDao.observeConversation(chatThreadId(userId, partnerId))

    fun observeDoubtsForStudent(studentId: String): Flow<List<DoubtEntity>> =
        doubtDao.observeDoubtsForStudent(studentId)

    fun observeDoubtsForTeacher(teacherId: String): Flow<List<DoubtEntity>> =
        doubtDao.observeDoubtsForTeacher(teacherId)

    /** Teacher dashboard: only OPEN doubts, most urgent first. */
    fun observePendingDoubts(teacherId: String): Flow<List<DoubtEntity>> =
        doubtDao.observePendingDoubts(teacherId)

    fun observeUnreadCount(userId: String, isFaculty: Boolean): Flow<Int> =
        if (isFaculty) doubtDao.observeUnreadCountForTeacher(userId)
        else doubtDao.observeUnreadCountForStudent(userId)

    suspend fun lastMessage(conversationId: String): DoubtEntity? =
        doubtDao.getLastMessage(conversationId)

    /* ------------------------------ Writes ------------------------------- */

    suspend fun sendMessage(message: DoubtEntity): Long = doubtDao.insertMessage(message)

    suspend fun sendMessages(messages: List<DoubtEntity>) = doubtDao.insertMessages(messages)

    suspend fun markConversationAsRead(conversationId: String, readerId: String) =
        doubtDao.markConversationAsRead(conversationId, readerId)

    suspend fun updateStatus(messageId: Long, status: DoubtStatus) =
        doubtDao.updateStatus(messageId, status)

    suspend fun updateConversationStatus(conversationId: String, status: DoubtStatus) =
        doubtDao.updateConversationStatus(conversationId, status)

    suspend fun deleteConversation(conversationId: String) =
        doubtDao.deleteConversation(conversationId)

    suspend fun deleteForUser(userId: String) = doubtDao.deleteDoubtsForUser(userId)

    suspend fun clearAll() = doubtDao.clearAll()

    /** Resolve a student's thread directly from a role dashboard (no open chat required). */
    suspend fun resolveStudentThread(studentId: String, teacherId: String) =
        resolveConversation(chatThreadId(studentId, teacherId), teacherId)

    /* ---------------------------- Resolve flow ---------------------------- */

    /** Marks the whole thread resolved and stamps who/when. */
    suspend fun resolveConversation(conversationId: String, resolvedBy: String) =
        doubtDao.resolveConversation(
            conversationId = conversationId,
            resolvedBy = resolvedBy,
            resolvedAt = System.currentTimeMillis()
        )

    /** Reopens a resolved thread (new message or explicit "Reopen"). */
    suspend fun reopenConversation(conversationId: String) =
        doubtDao.reopenConversation(conversationId)

    /* -------------------------- Attachment cleanup ------------------------- */

    suspend fun attachmentUrisForUser(userId: String): List<String> =
        doubtDao.getAttachmentUrisForUser(userId)

    suspend fun allAttachmentUris(): List<String> = doubtDao.getAllAttachmentUris()
}
