package com.doubtbridge.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single chat message / doubt exchanged between a student and a faculty member.
 *
 * A "chat" is identified by [conversationId], which is a deterministic key built from the two
 * participant ids (see [chatThreadId]) so the same pair always lands in the same thread.
 */
@Entity(
    tableName = "doubts",
    indices = [
        Index(value = ["conversationId"]),
        Index(value = ["studentId"]),
        Index(value = ["teacherId"]),
        Index(value = ["timestamp"])
    ]
)
data class DoubtEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** Deterministic id of the student <-> faculty thread. */
    @ColumnInfo(name = "conversationId")
    val conversationId: String,

    @ColumnInfo(name = "studentId")
    val studentId: String,

    @ColumnInfo(name = "studentName")
    val studentName: String = "",

    @ColumnInfo(name = "teacherId")
    val teacherId: String,

    @ColumnInfo(name = "teacherName")
    val teacherName: String = "",

    /** Id of the user who actually wrote this message. */
    @ColumnInfo(name = "senderId")
    val senderId: String,

    @ColumnInfo(name = "senderName")
    val senderName: String = "",

    @ColumnInfo(name = "message")
    val message: String = "",

    /** content:// or file:// URI of a shared image / PDF. */
    @ColumnInfo(name = "attachmentUri")
    val attachmentUri: String? = null,

    @ColumnInfo(name = "attachmentName")
    val attachmentName: String? = null,

    @ColumnInfo(name = "attachmentType")
    val attachmentType: AttachmentType = AttachmentType.NONE,

    /** Urgency set by the student when raising the doubt. */
    @ColumnInfo(name = "priority")
    val priority: QueryPriority = QueryPriority.MEDIUM,

    @ColumnInfo(name = "status")
    val status: DoubtStatus = DoubtStatus.OPEN,

    /** True when the text was drafted by the AI assistant. */
    @ColumnInfo(name = "isAiGenerated")
    val isAiGenerated: Boolean = false,

    @ColumnInfo(name = "isRead")
    val isRead: Boolean = false,

    /** Set when a faculty member marks the doubt resolved. */
    @ColumnInfo(name = "resolvedAt")
    val resolvedAt: Long? = null,

    @ColumnInfo(name = "resolvedBy")
    val resolvedBy: String? = null,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
) {
    /** True when this message was sent by the student side of the thread. */
    val isFromStudent: Boolean
        get() = senderId == studentId

    /** True when this message was sent by the faculty side of the thread. */
    val isFromTeacher: Boolean
        get() = senderId == teacherId

    /** Thread-level status (every row of a conversation shares it). */
    val isResolved: Boolean
        get() = status.isResolved
}

/**
 * Builds the stable conversation key for a student/faculty pair.
 * The ids are sorted so both participants compute the exact same thread id.
 */
fun chatThreadId(firstUserId: String, secondUserId: String): String =
    listOf(firstUserId, secondUserId).sorted().joinToString("__")
