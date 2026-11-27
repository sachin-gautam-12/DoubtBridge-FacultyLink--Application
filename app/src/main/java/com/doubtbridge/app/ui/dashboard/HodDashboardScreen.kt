package com.doubtbridge.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.components.PriorityBadge
import com.doubtbridge.app.ui.components.SectionTitle
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusInfo
import com.doubtbridge.app.ui.theme.StatusSuccess
import com.doubtbridge.app.viewmodel.TeacherPerformance

/** HOD dashboard: department analytics, teacher performance and escalations. */
@Composable
fun HodDashboardScreen(
    departmentName: String,
    totalStudents: Int,
    totalFaculty: Int,
    pendingCount: Int,
    teacherPerformance: List<TeacherPerformance>,
    escalatedDoubts: List<DoubtEntity>,
    onOpenChat: (studentId: String, studentName: String) -> Unit,
    onResolve: (DoubtEntity) -> Unit,
    onViewFaculty: () -> Unit,
    onViewStudents: () -> Unit,
    modifier: Modifier = Modifier
) {
    var directory: DirectoryKind? by remember { mutableStateOf(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "HOD Console",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Department of $departmentName · overview",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard("Students", "$totalStudents", Icons.Filled.Person, OrangePrimary, Modifier.weight(1f))
                StatCard("Faculty", "$totalFaculty", Icons.Filled.AccountBox, StatusInfo, Modifier.weight(1f))
                StatCard("Pending", "$pendingCount", Icons.Filled.Email, Color(0xFFF5B301), Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onViewFaculty,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                ) { Text(text = "View Faculty", style = MaterialTheme.typography.labelLarge) }

                Button(
                    onClick = { directory = DirectoryKind.STUDENTS },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(text = "View Students", style = MaterialTheme.typography.labelLarge) }
            }
        }

        item { SectionTitle(text = "Teacher Performance") }

        items(items = teacherPerformance, key = { it.name }) { teacher ->
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(name = teacher.name, size = 44.dp)
                    Spacer(modifier = Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = teacher.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = teacher.subject,
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangePrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${teacher.resolved} resolved",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = StatusSuccess
                        )
                        Text(
                            text = "avg ${teacher.avgResponseMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { SectionTitle(text = "Escalated Queries") }

        if (escalatedDoubts.isEmpty()) {
            item {
                DoubtBridgeCard {
                    EmptyState(title = "No escalations", subtitle = "Every doubt is being handled by faculty.")
                }
            }
        } else {
            items(items = escalatedDoubts, key = { it.id }) { doubt ->
                DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(name = doubt.studentName.ifBlank { "Student" }, size = 40.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = doubt.studentName.ifBlank { "Student" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                PriorityBadge(priority = doubt.priority)
                            }
                            Text(
                                text = doubt.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onOpenChat(doubt.studentId, doubt.studentName) },
                            modifier = Modifier.weight(1f)
                        ) { Text(text = "Intervene") }

                        Button(
                            onClick = { onResolve(doubt) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(text = "Resolve")
                        }
                    }
                }
            }
        }
    }

    if (directory != null) {
        DirectoryDialog(kind = directory!!, onDismiss = { directory = null })
    }
}

private enum class DirectoryKind { STUDENTS, FACULTY }

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium, modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
            Surface(color = tint.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.padding(6.dp).size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DirectoryDialog(kind: DirectoryKind, onDismiss: () -> Unit) {
    val rows = if (kind == DirectoryKind.STUDENTS) {
        listOf("Aarav Singh" to "CSE-3A · 3rd Year", "Meera Joshi" to "CSE-3A · 3rd Year", "Rohit Verma" to "CSE-3B · 3rd Year")
    } else {
        listOf("Prof. Manish Kumar" to "DBMS · Block 32-210", "Dr. Neha Gupta" to "OS · Block 34-118", "Prof. Arjun Mehta" to "Networks · Block 36-305")
    }

    Dialog(onDismissRequest = onDismiss) {
        DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (kind == DirectoryKind.STUDENTS) "All Students" else "All Faculty",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Close",
                    color = OrangePrimary,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            rows.forEach { (name, detail) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(name = name, size = 36.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews with mock data                                            */
/* ------------------------------------------------------------------ */

private val mockPerformance = listOf(
    TeacherPerformance("Prof. Manish Kumar", "DBMS", 42, 18),
    TeacherPerformance("Dr. Neha Gupta", "Operating Systems", 35, 24),
    TeacherPerformance("Prof. Arjun Mehta", "Computer Networks", 28, 31)
)

private val mockEscalated = listOf(
    DoubtEntity(
        id = 901, conversationId = "e1", studentId = "u-rohit", studentName = "Rohit Verma",
        teacherId = "faculty-teacher-01", teacherName = "Prof. Manish Kumar",
        senderId = "u-rohit", senderName = "Rohit Verma",
        message = "Asked twice about the 3NF example and still need help before the exam.",
        priority = QueryPriority.HIGH, status = DoubtStatus.OPEN
    ),
    DoubtEntity(
        id = 902, conversationId = "e2", studentId = "u-meera", studentName = "Meera Joshi",
        teacherId = "faculty-teacher-02", teacherName = "Dr. Neha Gupta",
        senderId = "u-meera", senderName = "Meera Joshi",
        message = "Lab record format is still unclear after two replies.",
        priority = QueryPriority.MEDIUM, status = DoubtStatus.IN_PROGRESS
    )
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 950, widthDp = 360)
@Composable
private fun HodDashboardPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        HodDashboardScreen(
            departmentName = "Computer Science & Engineering",
            totalStudents = 1248,
            totalFaculty = 42,
            pendingCount = 37,
            teacherPerformance = mockPerformance,
            escalatedDoubts = mockEscalated,
            onOpenChat = { _, _ -> },
            onResolve = {},
            onViewFaculty = {},
            onViewStudents = {}
        )
    }
}
