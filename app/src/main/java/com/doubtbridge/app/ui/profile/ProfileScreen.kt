package com.doubtbridge.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.components.DetailRow
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Profile: view + edit the fields stored in Room, and change the profile picture.
 */
@Composable
fun ProfileScreen(
    user: UserEntity?,
    onSave: (
        name: String,
        department: String,
        year: String,
        section: String,
        rollNumber: String,
        imageUri: String?
    ) -> Unit,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(user?.id) { mutableStateOf(user?.name.orEmpty()) }
    var department by remember(user?.id) { mutableStateOf(user?.department.orEmpty()) }
    var year by remember(user?.id) { mutableStateOf(user?.year.orEmpty()) }
    var section by remember(user?.id) { mutableStateOf(user?.section.orEmpty()) }
    var rollNumber by remember(user?.id) { mutableStateOf(user?.rollNumber.orEmpty()) }

    val isStudent = user?.role == UserRole.STUDENT
    val canSave = name.isNotBlank() && department.isNotBlank()

    LazyColumn(
        modifier = modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(
                        name = name.ifBlank { "DoubtBridge" },
                        imageUri = user?.profileImageUri,
                        size = 72.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.name.orEmpty().ifBlank { "Not signed in" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = user?.role?.displayName.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = OrangePrimary
                        )
                        Text(
                            text = user?.email.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onPickImage,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Change profile photo")
                }
                if (!user?.profileImageUri.isNullOrBlank()) {
                    TextButton(
                        onClick = onRemoveImage,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Remove photo",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Edit details",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isStudent) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = year,
                            onValueChange = { year = it },
                            label = { Text("Year") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = section,
                            onValueChange = { section = it },
                            label = { Text("Section") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = rollNumber,
                        onValueChange = { rollNumber = it },
                        label = { Text("Registration number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        onSave(name, department, year, section, rollNumber, user?.profileImageUri)
                    },
                    enabled = canSave,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Save changes")
                }
            }
        }

        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Account",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                DetailRow(label = "Full name", value = user?.name.orEmpty())
                DetailRow(label = "Registration ID", value = user?.rollNumber.orEmpty())
                DetailRow(label = "Year", value = user?.year.orEmpty())
                DetailRow(label = "Department", value = user?.department.orEmpty())
                DetailRow(label = "Role", value = user?.role?.displayName.orEmpty())
                DetailRow(label = "Email", value = user?.email.orEmpty())
                DetailRow(label = "Cabin", value = user?.cabinNo.orEmpty())
                DetailRow(label = "Timings", value = user?.timing.orEmpty())
                DetailRow(
                    label = "Member since",
                    value = formatDate(user?.createdAt)
                )
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = OrangePrimary.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangePrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = user?.id.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long?): String {
    if (timestamp == null || timestamp <= 0L) return "—"
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 900, widthDp = 380)
@Composable
private fun ProfileScreenStudentPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ProfileScreen(
            user = UserEntity(
                id = "user-aarav",
                name = "Aarav Singh",
                role = UserRole.STUDENT,
                department = "Computer Science & Engineering",
                email = "aarav.singh@lpu.co.in",
                year = "3rd Year",
                section = "CSE-3A",
                rollNumber = "DB48213"
            ),
            onSave = { _, _, _, _, _, _ -> },
            onPickImage = {},
            onRemoveImage = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 760, widthDp = 380)
@Composable
private fun ProfileScreenFacultyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ProfileScreen(
            user = UserEntity(
                id = "faculty-teacher-01",
                name = "Prof. Manish Kumar",
                role = UserRole.TEACHER,
                department = "Computer Science & Engineering",
                email = "manish.kumar@lpu.co.in",
                cabinNo = "Block 32 - Room 210",
                timing = "10:00 AM - 04:00 PM"
            ),
            onSave = { _, _, _, _, _, _ -> },
            onPickImage = {},
            onRemoveImage = {}
        )
    }
}