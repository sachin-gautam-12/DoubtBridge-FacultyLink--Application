package com.doubtbridge.app.ui.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.domain.model.ChatThreadSummary
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.components.PriorityBadge
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary

/**
 * Notifications: unread replies plus (for faculty) newly raised doubts.
 */
@Composable
fun NotificationsScreen(
    threads: List<ChatThreadSummary>,
    pendingDoubts: List<DoubtEntity>,
    isFaculty: Boolean,
    onOpenChat: (partnerId: String, partnerName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val unreadThreads = threads.filter { it.unreadCount > 0 }
    val isEmpty = unreadThreads.isEmpty() && (!isFaculty || pendingDoubts.isEmpty())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isEmpty) {
            item {
                DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                    EmptyState(
                        title = "You're all caught up",
                        subtitle = "New replies and student doubts will show up here."
                    )
                }
            }
        }

        if (isFaculty && pendingDoubts.isNotEmpty()) {
            item {
                Text(
                    text = "New student doubts · ${pendingDoubts.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            itemsIndexed(
                items = pendingDoubts,
                key = { _, doubt -> "doubt-${doubt.id}" }
            ) { _, doubt ->
                DoubtBridgeCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenChat(doubt.studentId, doubt.studentName) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(
                            name = doubt.studentName.ifBlank { "Student" },
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = doubt.studentName.ifBlank { "Student" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                PriorityBadge(priority = doubt.priority)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = doubt.message.ifBlank { "Attachment shared" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (unreadThreads.isNotEmpty()) {
            item {
                Text(
                    text = "Unread messages · ${unreadThreads.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(items = unreadThreads, key = { it.conversationId }) { thread ->
                DoubtBridgeCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenChat(thread.partnerId, thread.partnerName) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(name = thread.partnerName, size = 42.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = thread.partnerName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(color = OrangePrimary, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = "${thread.unreadCount} new",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = thread.lastMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 700)
@Composable
private fun NotificationsFacultyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        NotificationsScreen(
            threads = listOf(
                ChatThreadSummary(
                    conversationId = "a__b",
                    partnerId = "user-meera",
                    partnerName = "Meera Joshi",
                    lastMessage = "Thank you sir!",
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 2
                )
            ),
            pendingDoubts = listOf(
                DoubtEntity(
                    id = 1,
                    conversationId = "c__d",
                    studentId = "user-aarav",
                    studentName = "Aarav Singh",
                    teacherId = "faculty-teacher-01",
                    teacherName = "Prof. Manish Kumar",
                    senderId = "user-aarav",
                    senderName = "Aarav Singh",
                    message = "Sir, please explain 3NF with an example.",
                    priority = QueryPriority.HIGH,
                    status = DoubtStatus.OPEN
                )
            ),
            isFaculty = true,
            onOpenChat = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 360)
@Composable
private fun NotificationsEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        NotificationsScreen(
            threads = emptyList(),
            pendingDoubts = emptyList(),
            isFaculty = false,
            onOpenChat = { _, _ -> }
        )
    }
}