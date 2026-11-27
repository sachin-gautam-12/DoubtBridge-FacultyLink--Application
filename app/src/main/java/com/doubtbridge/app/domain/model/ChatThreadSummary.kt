package com.doubtbridge.app.domain.model

import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority

/**
 * One row in the chat list: the last message of a thread plus its unread badge / priority.
 */
data class ChatThreadSummary(
    val conversationId: String,
    val partnerId: String,
    val partnerName: String,
    val partnerDepartment: String = "",
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0,
    val priority: QueryPriority = QueryPriority.MEDIUM,
    val status: DoubtStatus = DoubtStatus.OPEN
)
