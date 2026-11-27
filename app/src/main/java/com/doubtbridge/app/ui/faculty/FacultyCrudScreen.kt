package com.doubtbridge.app.ui.faculty

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.doubtbridge.app.ui.components.DetailRow
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.viewmodel.FacultyUiModel

/**
 * Faculty Details CRUD page: view / add / edit / delete Name, Cabin and Timing.
 * Fully stateless - the ViewModel owns the Room data and every action is a callback.
 */
@Composable
fun FacultyCrudScreen(
    faculty: List<FacultyUiModel>,
    editing: FacultyUiModel?,
    formName: String,
    formDepartment: String,
    formCabin: String,
    formTiming: String,
    isSaving: Boolean,
    message: String?,
    onAddClick: () -> Unit,
    onEditClick: (FacultyUiModel) -> Unit,
    onDeleteClick: (FacultyUiModel) -> Unit,
    onNameChange: (String) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onCabinChange: (String) -> Unit,
    onTimingChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {

        /* ------------------------------- Header ------------------------------ */
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Faculty Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${faculty.size} records · add, edit or delete",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Add")
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        /* ------------------------------ Feedback ----------------------------- */
        if (message != null) {
            Surface(color = OrangePrimary.copy(alpha = 0.14f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelMedium,
                        color = OrangePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissMessage) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss",
                            tint = OrangePrimary
                        )
                    }
                }
            }
        }

        /* ------------------------------- Editor ------------------------------ */
        if (editing != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (editing.id.isBlank()) "Add faculty member" else "Edit ${editing.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = formName,
                        onValueChange = onNameChange,
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = formDepartment,
                        onValueChange = onDepartmentChange,
                        label = { Text("Department") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = formCabin,
                        onValueChange = onCabinChange,
                        label = { Text("Cabin number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = formTiming,
                        onValueChange = onTimingChange,
                        label = { Text("Timings") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(onClick = onCancel) {
                            Text(text = "Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onSave,
                            enabled = formName.isNotBlank() && formCabin.isNotBlank() && formTiming.isNotBlank() && !isSaving,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = if (isSaving) "Saving…" else "Save")
                        }
                    }
                }
            }
        }

        /* -------------------------------- List -------------------------------- */
        if (faculty.isEmpty()) {
            EmptyState(
                title = "No faculty records",
                subtitle = "Tap Add to create the first faculty entry.",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = faculty, key = { it.id }) { member ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InitialsAvatar(name = member.name, size = 46.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = member.role,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OrangePrimary
                                    )
                                }
                                IconButton(onClick = { onEditClick(member) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit ${member.name}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteClick(member) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete ${member.name}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            DetailRow(label = "Department", value = member.department)
                            DetailRow(label = "Cabin", value = member.cabinNo)
                            DetailRow(label = "Timings", value = member.timing)
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

private val previewFaculty = listOf(
    FacultyUiModel(
        id = "faculty-hod-01",
        name = "Dr. Anita Sharma",
        role = "HOD",
        department = "Computer Science & Engineering",
        cabinNo = "Block 32 - Room 204",
        timing = "09:30 AM - 04:30 PM",
        email = "anita.sharma@lpu.co.in"
    ),
    FacultyUiModel(
        id = "faculty-teacher-01",
        name = "Prof. Manish Kumar",
        role = "Faculty",
        department = "Computer Science & Engineering",
        cabinNo = "Block 32 - Room 210",
        timing = "10:00 AM - 04:00 PM",
        email = "manish.kumar@lpu.co.in"
    ),
    FacultyUiModel(
        id = "faculty-teacher-02",
        name = "Dr. Neha Gupta",
        role = "Faculty",
        department = "Electronics & Communication",
        cabinNo = "Block 34 - Room 118",
        timing = "09:00 AM - 03:00 PM"
    )
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 820)
@Composable
private fun FacultyCrudScreenPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        FacultyCrudScreen(
            faculty = previewFaculty,
            editing = null,
            formName = "",
            formDepartment = "",
            formCabin = "",
            formTiming = "",
            isSaving = false,
            message = null,
            onAddClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onNameChange = {},
            onDepartmentChange = {},
            onCabinChange = {},
            onTimingChange = {},
            onSave = {},
            onCancel = {},
            onDismissMessage = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 900)
@Composable
private fun FacultyCrudEditingPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        FacultyCrudScreen(
            faculty = previewFaculty,
            editing = previewFaculty[1],
            formName = previewFaculty[1].name,
            formDepartment = previewFaculty[1].department,
            formCabin = previewFaculty[1].cabinNo,
            formTiming = previewFaculty[1].timing,
            isSaving = false,
            message = null,
            onAddClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onNameChange = {},
            onDepartmentChange = {},
            onCabinChange = {},
            onTimingChange = {},
            onSave = {},
            onCancel = {},
            onDismissMessage = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 500)
@Composable
private fun FacultyCrudEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        FacultyCrudScreen(
            faculty = emptyList(),
            editing = null,
            formName = "",
            formDepartment = "",
            formCabin = "",
            formTiming = "",
            isSaving = false,
            message = null,
            onAddClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onNameChange = {},
            onDepartmentChange = {},
            onCabinChange = {},
            onTimingChange = {},
            onSave = {},
            onCancel = {},
            onDismissMessage = {}
        )
    }
}
