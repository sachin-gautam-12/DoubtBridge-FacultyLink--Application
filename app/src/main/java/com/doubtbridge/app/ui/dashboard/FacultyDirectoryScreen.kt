package com.doubtbridge.app.ui.dashboard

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.components.DetailRow
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary

/**
 * Faculty Directory: every teacher / HOD / HOS with cabin, timings and a direct chat action.
 */
@Composable
fun FacultyDirectoryScreen(
    faculty: List<UserEntity>,
    onOpenChat: (partnerId: String, partnerName: String) -> Unit,
    onManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (faculty.isEmpty()) {
        EmptyState(
            title = "Directory is empty",
            subtitle = "Faculty records are seeded on first launch.",
            modifier = modifier.fillMaxSize()
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cabin & timings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tap Chat to ask a doubt, or Manage to edit faculty records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onManageClick) {
                    Text(text = "Manage", color = OrangePrimary)
                }
            }
        }
        items(items = faculty, key = { it.id }) { member ->
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(
                        name = member.name,
                        imageUri = member.profileImageUri,
                        size = 48.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = member.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = member.role.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangePrimary
                        )
                    }
                    TextButton(onClick = { onOpenChat(member.id, member.name) }) {
                        Text(text = "Chat", color = OrangePrimary)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                DetailRow(label = "Department", value = member.department)
                DetailRow(label = "Cabin", value = member.cabinNo)
                DetailRow(label = "Timings", value = member.timing)
                DetailRow(label = "Email", value = member.email)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 700)
@Composable
private fun FacultyDirectoryPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        FacultyDirectoryScreen(
            faculty = listOf(
                UserEntity(
                    id = "faculty-hod-01",
                    name = "Dr. Anita Sharma",
                    role = UserRole.HOD,
                    department = "Computer Science & Engineering",
                    email = "anita.sharma@lpu.co.in",
                    cabinNo = "Block 32 - Room 204",
                    timing = "09:30 AM - 04:30 PM"
                ),
                UserEntity(
                    id = "faculty-teacher-01",
                    name = "Prof. Manish Kumar",
                    role = UserRole.TEACHER,
                    department = "Computer Science & Engineering",
                    email = "manish.kumar@lpu.co.in",
                    cabinNo = "Block 32 - Room 210",
                    timing = "10:00 AM - 04:00 PM"
                )
            ),
            onOpenChat = { _, _ -> },
            onManageClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 300)
@Composable
private fun FacultyDirectoryEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        FacultyDirectoryScreen(
            faculty = emptyList(),
            onOpenChat = { _, _ -> },
            onManageClick = {}
        )
    }
}