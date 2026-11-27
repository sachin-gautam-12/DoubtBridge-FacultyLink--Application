package com.doubtbridge.app.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.domain.model.ChatThreadSummary
import com.doubtbridge.app.ui.components.DetailRow
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.components.PriorityBadge
import com.doubtbridge.app.ui.components.SectionTitle
import com.doubtbridge.app.ui.components.StatusPill
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.DoubtBridgeWatermark
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusInfo
import com.doubtbridge.app.ui.theme.StatusSuccess
import com.doubtbridge.app.ui.theme.StatusWarning

/** The four dashboard action cards. */
enum class DashboardAction {
    CHAT_WITH_PROFESSORS,
    ACADEMIC_DETAILS,
    FACULTY_DIRECTORY,
    CONTACT_HELPDESK
}

/**
 * Role-aware dashboard.
 *
 * Students get: welcome header, user-details card, 4 action cards, recent conversations.
 * Faculty get: welcome header, details card, 4 action cards, priority-sorted pending queries.
 * Both get the AI Chatbot FAB at the bottom-right.
 */
@Composable
fun DashboardScreen(
    user: UserEntity?,
    isFaculty: Boolean,
    facultyCount: Int,
    unreadCount: Int,
    pendingDoubts: List<DoubtEntity>,
    recentThreads: List<ChatThreadSummary>,
    onAction: (DashboardAction) -> Unit,
    onOpenChat: (partnerId: String, partnerName: String) -> Unit,
    onOpenChatbot: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Fade the action grid in on first composition.
    var cardsVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cardsVisible = true }

    Box(modifier = modifier.fillMaxSize().imePadding()) {

        // Large, low-opacity brand mark behind the dashboard content.
        DoubtBridgeWatermark(modifier = Modifier.align(Alignment.Center))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { WelcomeHeader(user = user) }

            item { UserDetailsCard(user = user, isFaculty = isFaculty) }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatChip(
                        label = if (isFaculty) "Pending" else "Unread",
                        value = "${if (isFaculty) pendingDoubts.size else unreadCount}",
                        icon = Icons.Filled.Email,
                        tint = OrangePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatChip(
                        label = "Faculty",
                        value = if (facultyCount > 0) "$facultyCount" else "6",
                        icon = Icons.Filled.Person,
                        tint = StatusInfo,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = cardsVisible,
                    enter = fadeIn(animationSpec = tween(450)) +
                        slideInVertically(
                            initialOffsetY = { it / 6 },
                            animationSpec = tween(450)
                        )
                ) {
                    Column {
                        SectionTitle(text = "Quick actions")
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ActionCard(
                                title = "Chat with Professors",
                                subtitle = "Ask your doubt",
                                icon = Icons.Filled.Email,
                                tint = OrangePrimary,
                                onClick = { onAction(DashboardAction.CHAT_WITH_PROFESSORS) },
                                modifier = Modifier.weight(1f)
                            )
                            ActionCard(
                                title = "Academic Details",
                                subtitle = "Courses & marks",
                                icon = Icons.Filled.DateRange,
                                tint = StatusInfo,
                                onClick = { onAction(DashboardAction.ACADEMIC_DETAILS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ActionCard(
                                title = "Faculty Directory",
                                subtitle = "Cabin & timings",
                                icon = Icons.Filled.Place,
                                tint = StatusSuccess,
                                onClick = { onAction(DashboardAction.FACULTY_DIRECTORY) },
                                modifier = Modifier.weight(1f)
                            )
                            ActionCard(
                                title = "Contact / Helpdesk",
                                subtitle = "Block & support",
                                icon = Icons.Filled.Phone,
                                tint = StatusWarning,
                                onClick = { onAction(DashboardAction.CONTACT_HELPDESK) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (isFaculty) {
                item {
                    SectionTitle(text = "Pending student queries")
                }
                if (pendingDoubts.isEmpty()) {
                    item {
                        DoubtBridgeCard {
                            EmptyState(
                                title = "No pending doubts",
                                subtitle = "Every student query has been answered. Great job!"
                            )
                        }
                    }
                } else {
                    items(pendingDoubts, key = { it.id }) { doubt ->
                        PendingDoubtRow(
                            doubt = doubt,
                            onClick = { onOpenChat(doubt.studentId, doubt.studentName) }
                        )
                    }
                }
            } else {
                item {
                    SectionTitle(text = "Recent conversations")
                }
                if (recentThreads.isEmpty()) {
                    item {
                        DoubtBridgeCard {
                            EmptyState(
                                title = "No conversations yet",
                                subtitle = "Open “Chat with Professors” and raise your first doubt.",
                                actionLabel = "Start now",
                                onAction = { onAction(DashboardAction.CHAT_WITH_PROFESSORS) }
                            )
                        }
                    }
                } else {
                    items(recentThreads, key = { it.conversationId }) { thread ->
                        ConversationRow(
                            thread = thread,
                            onClick = { onOpenChat(thread.partnerId, thread.partnerName) }
                        )
                    }
                }
            }
        }

        // AI Chatbot FAB - bottom right.
        ExtendedFloatingActionButton(
            onClick = onOpenChatbot,
            containerColor = OrangePrimary,
            contentColor = Color.White,
            icon = { Icon(imageVector = Icons.Filled.Face, contentDescription = null) },
            text = { Text(text = "AI Assistant", fontWeight = FontWeight.SemiBold) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun WelcomeHeader(user: UserEntity?) {
    val firstName = user?.name?.trim()?.split(" ")?.firstOrNull().orEmpty()
    Column {
        Text(
            text = if (firstName.isBlank()) "Welcome 👋" else "Hi $firstName 👋",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Ask a doubt, or chat with your faculty.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun UserDetailsCard(user: UserEntity?, isFaculty: Boolean) {
    DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(
                name = user?.name.orEmpty().ifBlank { "DoubtBridge" },
                imageUri = user?.profileImageUri,
                size = 60.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user?.name.orEmpty().ifBlank { "Not signed in" },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user?.role?.displayName.orEmpty().ifBlank { "—" },
                    style = MaterialTheme.typography.labelMedium,
                    color = OrangePrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isFaculty) {
            DetailRow(label = "Department", value = user?.department.orEmpty())
            DetailRow(label = "Cabin", value = user?.cabinNo.orEmpty())
            DetailRow(label = "Timings", value = user?.timing.orEmpty())
            DetailRow(label = "Email", value = user?.email.orEmpty())
        } else {
            DetailRow(label = "Registration no.", value = user?.rollNumber.orEmpty())
            DetailRow(label = "Year", value = user?.year.orEmpty())
            DetailRow(label = "Class / section", value = user?.section.orEmpty())
            DetailRow(label = "Department", value = user?.department.orEmpty())
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Surface(color = tint.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.padding(8.dp).size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Elevated surface + faint orange stroke makes the card pop off the gradient canvas.
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp,
            pressedElevation = 12.dp,
            hoveredElevation = 9.dp
        ),
        border = BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.20f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(color = tint.copy(alpha = 0.16f), shape = RoundedCornerShape(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.padding(10.dp).size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
}

@Composable
private fun PendingDoubtRow(doubt: DoubtEntity, onClick: () -> Unit) {
    DoubtBridgeCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(name = doubt.studentName.ifBlank { "Student" }, size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doubt.studentName.ifBlank { "Student" },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = doubt.message.ifBlank { "Attachment shared" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PriorityBadge(priority = doubt.priority)
                    StatusPill(status = doubt.status)
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(thread: ChatThreadSummary, onClick: () -> Unit) {
    DoubtBridgeCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(name = thread.partnerName, size = 44.dp)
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
                    if (thread.unreadCount > 0) {
                        Surface(color = OrangePrimary, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "${thread.unreadCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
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

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

private val previewStudent = UserEntity(
    id = "user-aarav",
    name = "Aarav Singh",
    role = UserRole.STUDENT,
    department = "Computer Science & Engineering",
    email = "aarav.singh@lpu.co.in",
    year = "3rd Year",
    section = "CSE-3A",
    rollNumber = "DB48213"
)

private val previewTeacher = UserEntity(
    id = "faculty-teacher-01",
    name = "Prof. Manish Kumar",
    role = UserRole.TEACHER,
    department = "Computer Science & Engineering",
    email = "manish.kumar@lpu.co.in",
    cabinNo = "Block 32 - Room 210",
    timing = "10:00 AM - 04:00 PM"
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 1000)
@Composable
private fun DashboardStudentPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        DashboardScreen(
            user = previewStudent,
            isFaculty = false,
            facultyCount = 6,
            unreadCount = 2,
            pendingDoubts = emptyList(),
            recentThreads = listOf(
                ChatThreadSummary(
                    conversationId = "a__b",
                    partnerId = "faculty-teacher-01",
                    partnerName = "Prof. Manish Kumar",
                    lastMessage = "Sure, share the question number and I will explain.",
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 2,
                    priority = QueryPriority.MEDIUM
                )
            ),
            onAction = {},
            onOpenChat = { _, _ -> },
            onOpenChatbot = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 1000)
@Composable
private fun DashboardStudentEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        DashboardScreen(
            user = previewStudent,
            isFaculty = false,
            facultyCount = 6,
            unreadCount = 0,
            pendingDoubts = emptyList(),
            recentThreads = emptyList(),
            onAction = {},
            onOpenChat = { _, _ -> },
            onOpenChatbot = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 1100)
@Composable
private fun DashboardFacultyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        DashboardScreen(
            user = previewTeacher,
            isFaculty = true,
            facultyCount = 6,
            unreadCount = 3,
            pendingDoubts = listOf(
                DoubtEntity(
                    id = 1,
                    conversationId = "a__b",
                    studentId = "user-aarav",
                    studentName = "Aarav Singh",
                    teacherId = "faculty-teacher-01",
                    teacherName = "Prof. Manish Kumar",
                    senderId = "user-aarav",
                    senderName = "Aarav Singh",
                    message = "Sir, I did not understand normalization (3NF) from unit 3. Can you explain with an example before the exam?",
                    priority = QueryPriority.HIGH,
                    status = DoubtStatus.OPEN
                ),
                DoubtEntity(
                    id = 2,
                    conversationId = "c__d",
                    studentId = "user-meera",
                    studentName = "Meera Joshi",
                    teacherId = "faculty-teacher-01",
                    teacherName = "Prof. Manish Kumar",
                    senderId = "user-meera",
                    senderName = "Meera Joshi",
                    message = "Please share the lab record format.",
                    priority = QueryPriority.MEDIUM,
                    status = DoubtStatus.OPEN
                ),
                DoubtEntity(
                    id = 3,
                    conversationId = "e__f",
                    studentId = "user-rohit",
                    studentName = "Rohit Verma",
                    teacherId = "faculty-teacher-01",
                    teacherName = "Prof. Manish Kumar",
                    senderId = "user-rohit",
                    senderName = "Rohit Verma",
                    message = "Thank you sir, doubt cleared.",
                    priority = QueryPriority.LOW,
                    status = DoubtStatus.OPEN
                )
            ),
            recentThreads = emptyList(),
            onAction = {},
            onOpenChat = { _, _ -> },
            onOpenChatbot = {}
        )
    }
}
