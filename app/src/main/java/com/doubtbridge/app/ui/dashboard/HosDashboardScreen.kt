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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.components.SectionTitle
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusInfo
import com.doubtbridge.app.ui.theme.StatusSuccess
import com.doubtbridge.app.viewmodel.DepartmentResolution
import com.doubtbridge.app.viewmodel.JoinRequest

/** HOS / Super Admin dashboard: global overview, join requests, analytics and user management. */
@Composable
fun HosDashboardScreen(
    totalDepartments: Int,
    totalStudents: Int,
    totalFaculty: Int,
    resolutionRate: Int,
    departmentResolution: List<DepartmentResolution>,
    joinRequests: List<JoinRequest>,
    managedUsers: List<JoinRequest>,
    onApprove: (JoinRequest) -> Unit,
    onReject: (JoinRequest) -> Unit,
    onRemoveUser: (JoinRequest) -> Unit,
    onAddUser: (name: String, role: String, department: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "HOS · Admin Console",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "University-wide overview and access control",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                AdminStatCard("Departments", "$totalDepartments", Icons.Filled.Home, OrangePrimary, Modifier.weight(1f))
                AdminStatCard("Students", "$totalStudents", Icons.Filled.Person, StatusInfo, Modifier.weight(1f))
                AdminStatCard("Faculty", "$totalFaculty", Icons.Filled.AccountBox, StatusSuccess, Modifier.weight(1f))
            }
        }

        item { SectionTitle(text = "Join Requests", actionLabel = "${joinRequests.size} new") }

        if (joinRequests.isEmpty()) {
            item {
                DoubtBridgeCard {
                    EmptyState(title = "No pending requests", subtitle = "New student and faculty requests appear here.")
                }
            }
        } else {
            items(items = joinRequests, key = { it.id }) { request ->
                DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(name = request.name, size = 42.dp)
                        Spacer(modifier = Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = request.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${request.requestedRole} · ${request.department}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OrangePrimary
                            )
                            Text(
                                text = request.email,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onReject(request) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(text = "Reject", color = MaterialTheme.colorScheme.error)
                        }
                        Button(
                            onClick = { onApprove(request) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(text = "Approve")
                        }
                    }
                }
            }
        }

        item { SectionTitle(text = "System Analytics", actionLabel = "$resolutionRate% resolved") }

        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Doubt resolution rate by department",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                departmentResolution.forEach { dept ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = dept.department,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${dept.percent}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OrangePrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { dept.percent / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = OrangePrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(
                    text = "Manage Users",
                    modifier = Modifier.weight(1f),
                    actionLabel = "Add HOD / Faculty",
                    onAction = { showAddDialog = true }
                )
            }
        }

        items(items = managedUsers, key = { it.id }) { user ->
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(name = user.name, size = 40.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${user.requestedRole} · ${user.department}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangePrimary
                        )
                    }
                    IconButton(onClick = { onRemoveUser(user) }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Remove ${user.name}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddUserDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, role, department ->
                onAddUser(name, role, department)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
private fun AddUserDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, role: String, department: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Faculty") }
    var department by remember { mutableStateOf("CSE") }

    Dialog(onDismissRequest = onDismiss) {
        DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Add HOD / Faculty",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = role,
                onValueChange = { role = it },
                label = { Text("Role (HOD / Faculty)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = department,
                onValueChange = { department = it },
                label = { Text("Department") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(text = "Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onAdd(name, role, department) },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(text = "Add")
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews with mock data                                            */
/* ------------------------------------------------------------------ */

private val mockJoinRequests = listOf(
    JoinRequest("j1", "Riya Sharma", "Student", "CSE", "riya@lpu.com"),
    JoinRequest("j2", "Karan Patel", "Student", "ECE", "karan@lpu.com"),
    JoinRequest("j3", "Dr. Sonia Bansal", "Faculty", "CSE", "sonia@lpu.com")
)

private val mockManagedUsers = listOf(
    JoinRequest("faculty-hod-01", "Dr. Anita Sharma", "HOD", "CSE", "anita@lpu.com"),
    JoinRequest("faculty-teacher-01", "Prof. Manish Kumar", "Faculty", "CSE", "manish@lpu.com"),
    JoinRequest("faculty-teacher-02", "Dr. Neha Gupta", "Faculty", "ECE", "neha@lpu.com")
)

private val mockResolution = listOf(
    DepartmentResolution("CSE", 312, 360),
    DepartmentResolution("ECE", 198, 240),
    DepartmentResolution("Mechanical", 141, 190),
    DepartmentResolution("Management", 122, 150)
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 980, widthDp = 360)
@Composable
private fun HosDashboardPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        HosDashboardScreen(
            totalDepartments = 12,
            totalStudents = 8480,
            totalFaculty = 312,
            resolutionRate = 81,
            departmentResolution = mockResolution,
            joinRequests = mockJoinRequests,
            managedUsers = mockManagedUsers,
            onApprove = {},
            onReject = {},
            onRemoveUser = {},
            onAddUser = { _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 420, widthDp = 360)
@Composable
private fun HosDashboardEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        HosDashboardScreen(
            totalDepartments = 12,
            totalStudents = 8480,
            totalFaculty = 312,
            resolutionRate = 100,
            departmentResolution = mockResolution.take(1),
            joinRequests = emptyList(),
            managedUsers = emptyList(),
            onApprove = {},
            onReject = {},
            onRemoveUser = {},
            onAddUser = { _, _, _ -> }
        )
    }
}
