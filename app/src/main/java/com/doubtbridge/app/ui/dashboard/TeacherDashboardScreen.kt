package com.doubtbridge.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.components.PriorityBadge
import com.doubtbridge.app.ui.components.SectionTitle
import com.doubtbridge.app.ui.components.StatusPill
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusInfo
import com.doubtbridge.app.ui.theme.StatusSuccess

/** One subject assigned to the teacher. */
data class SubjectSection(
    val code: String,
    val name: String,
    val section: String,
    val students: Int
)

/** Faculty dashboard: priority queue + subjects + AI assist. */
@Composable
fun TeacherDashboardScreen(
    userName: String,
    pendingDoubts: List<DoubtEntity>,
    subjects: List<SubjectSection>,
    onOpenChat: (studentId: String, studentName: String) -> Unit,
    onResolve: (DoubtEntity) -> Unit,
    onAiAssist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstName = userName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "Sir" }
    val high = pendingDoubts.count { it.priority == QueryPriority.HIGH }
    val medium = pendingDoubts.count { it.priority == QueryPriority.MEDIUM }
    val low = pendingDoubts.count { it.priority == QueryPriority.LOW }

    Box(modifier = modifier.fillMaxSize().imePadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Good morning, $firstName 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Faculty workspace · answer what matters first",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PriorityStatChip("High", "$high", PriorityBadgeTint.HIGH, Modifier.weight(1f))
                    PriorityStatChip("Medium", "$medium", PriorityBadgeTint.MEDIUM, Modifier.weight(1f))
                    PriorityStatChip("Low", "$low", PriorityBadgeTint.LOW, Modifier.weight(1f))
                }
            }

            item { SectionTitle(text = "Priority Queue", actionLabel = "All queries", onAction = {}) }

            if (pendingDoubts.isEmpty()) {
                item {
                    DoubtBridgeCard {
                        EmptyState(
                            title = "Queue is clear",
                            subtitle = "No pending student doubts right now."
                        )
                    }
                }
            } else {
                items(items = pendingDoubts, key = { it.id }) { doubt ->
                    DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InitialsAvatar(name = doubt.studentName.ifBlank { "Student" }, size = 42.dp)
                            Spacer(modifier = Modifier.width(11.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = doubt.studentName.ifBlank { "Student" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PriorityBadge(priority = doubt.priority)
                                    StatusPill(status = doubt.status)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = doubt.message.ifBlank { "Attachment shared" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onOpenChat(doubt.studentId, doubt.studentName) },
                                modifier = Modifier.weight(1f)
                            ) { Text(text = "Reply") }

                            Button(
                                onClick = { onResolve(doubt) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(text = "Mark as resolved")
                            }
                        }
                    }
                }
            }

            item { SectionTitle(text = "My Subjects & Sections") }

            item {
                DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                    subjects.forEachIndexed { index, subject ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            androidx.compose.material3.HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = OrangePrimary.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = subject.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrangePrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${subject.section} · ${subject.students} students",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAiAssist,
            containerColor = OrangePrimary,
            contentColor = Color.White,
            icon = { Icon(imageVector = Icons.Filled.Face, contentDescription = null) },
            text = { Text(text = "AI Assist", fontWeight = FontWeight.SemiBold) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }
}

private enum class PriorityBadgeTint { HIGH, MEDIUM, LOW }

@Composable
private fun PriorityStatChip(label: String, value: String, tint: PriorityBadgeTint, modifier: Modifier) {
    val color = when (tint) {
        PriorityBadgeTint.HIGH -> com.doubtbridge.app.ui.theme.PriorityHighColor
        PriorityBadgeTint.MEDIUM -> com.doubtbridge.app.ui.theme.PriorityMediumColor
        PriorityBadgeTint.LOW -> StatusSuccess
    }
    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium, modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = color.copy(alpha = 0.18f), shape = RoundedCornerShape(8.dp)) {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.padding(7.dp).size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews with mock data                                            */
/* ------------------------------------------------------------------ */

private val mockSubjects = listOf(
    SubjectSection("CSE-301", "Database Management Systems", "CSE 3A", 64),
    SubjectSection("CSE-308", "DBMS Lab", "CSE 3A", 64),
    SubjectSection("CSE-401", "Distributed Systems", "CSE 4B", 58)
)

private val mockTeacherDoubts = listOf(
    DoubtEntity(
        id = 1, conversationId = "t1", studentId = "u-aarav", studentName = "Aarav Singh",
        teacherId = "faculty-teacher-01", teacherName = "Prof. Manish Kumar",
        senderId = "u-aarav", senderName = "Aarav Singh",
        message = "Sir, 3NF example from unit 3 is still not clear. Exam is tomorrow, please help.",
        priority = QueryPriority.HIGH, status = DoubtStatus.OPEN
    ),
    DoubtEntity(
        id = 2, conversationId = "t2", studentId = "u-meera", studentName = "Meera Joshi",
        teacherId = "faculty-teacher-01", teacherName = "Prof. Manish Kumar",
        senderId = "u-meera", senderName = "Meera Joshi",
        message = "Please share the lab record format for DBMS practical.",
        priority = QueryPriority.MEDIUM, status = DoubtStatus.OPEN
    ),
    DoubtEntity(
        id = 3, conversationId = "t3", studentId = "u-rohit", studentName = "Rohit Verma",
        teacherId = "faculty-teacher-01", teacherName = "Prof. Manish Kumar",
        senderId = "u-rohit", senderName = "Rohit Verma",
        message = "Just confirming the viva timing sir, thank you.",
        priority = QueryPriority.LOW, status = DoubtStatus.IN_PROGRESS
    )
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 900, widthDp = 360)
@Composable
private fun TeacherDashboardPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        TeacherDashboardScreen(
            userName = "Prof. Manish Kumar",
            pendingDoubts = mockTeacherDoubts,
            subjects = mockSubjects,
            onOpenChat = { _, _ -> },
            onResolve = {},
            onAiAssist = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 500, widthDp = 360)
@Composable
private fun TeacherDashboardEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        TeacherDashboardScreen(
            userName = "Dr. Neha Gupta",
            pendingDoubts = emptyList(),
            subjects = listOf(SubjectSection("CSE-302", "Operating Systems", "CSE 3B", 60)),
            onOpenChat = { _, _ -> },
            onResolve = {},
            onAiAssist = {}
        )
    }
}
