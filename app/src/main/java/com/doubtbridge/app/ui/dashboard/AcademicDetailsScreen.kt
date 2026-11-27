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
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.components.DetailRow
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusInfo

private data class Subject(
    val code: String,
    val name: String,
    val faculty: String,
    val credits: Int
)

private val demoSemester = listOf(
    Subject("CSE-301", "Database Management Systems", "Prof. Manish Kumar", 4),
    Subject("CSE-302", "Operating Systems", "Dr. Neha Gupta", 4),
    Subject("CSE-303", "Computer Networks", "Prof. Arjun Mehta", 3),
    Subject("CSE-304", "Design & Analysis of Algorithms", "Dr. Priya Nair", 4),
    Subject("CSE-305", "DBMS Lab", "Prof. Manish Kumar", 2)
)

/**
 * Academic Details: the student's academic profile plus the current semester subject list.
 */
@Composable
fun AcademicDetailsScreen(
    user: UserEntity?,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(
                        name = user?.name.orEmpty().ifBlank { "DoubtBridge" },
                        imageUri = user?.profileImageUri,
                        size = 54.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.name.orEmpty().ifBlank { "Student" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user?.role?.displayName.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangePrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                DetailRow(label = "Registration no.", value = user?.rollNumber.orEmpty())
                DetailRow(label = "Programme", value = user?.department.orEmpty())
                DetailRow(label = "Year", value = user?.year.orEmpty())
                DetailRow(label = "Class / section", value = user?.section.orEmpty())
            }
        }

        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Current semester",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = StatusInfo.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "20 credits",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusInfo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        items(items = demoSemester, key = { it.code }) { subject ->
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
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
                            text = subject.faculty,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${subject.credits} cr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Marks and attendance are maintained by the university ERP. " +
                        "This screen shows the academic profile stored on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 820)
@Composable
private fun AcademicDetailsPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        AcademicDetailsScreen(
            user = UserEntity(
                id = "user-aarav",
                name = "Aarav Singh",
                role = UserRole.STUDENT,
                department = "Computer Science & Engineering",
                email = "aarav.singh@lpu.co.in",
                year = "3rd Year",
                section = "CSE-3A",
                rollNumber = "DB48213"
            )
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 320)
@Composable
private fun AcademicDetailsEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        AcademicDetailsScreen(user = null)
    }
}