package com.doubtbridge.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.DocumentCategory
import com.doubtbridge.app.data.local.entity.DocumentEntity
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.domain.model.ChatThreadSummary
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.EmptyState
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.components.PriorityBadge
import com.doubtbridge.app.ui.components.SectionTitle
import com.doubtbridge.app.ui.components.StatusPill
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusWarning
import com.doubtbridge.app.viewmodel.DocumentFormState
import com.doubtbridge.app.viewmodel.DocumentUiState

/**
 * The Query section: two tabs (Chat with Professors / My Documents).
 * Faculty members see the pending-query queue + their student threads instead of documents.
 */
@Composable
fun QueryScreen(
    startTab: Int,
    currentUser: UserEntity?,
    isFaculty: Boolean,
    faculty: List<UserEntity>,
    threads: List<ChatThreadSummary>,
    pendingDoubts: List<DoubtEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    documentState: DocumentUiState,
    onDocumentCreate: () -> Unit,
    onDocumentEdit: (DocumentEntity) -> Unit,
    onDocumentDelete: (DocumentEntity) -> Unit,
    onOpenChat: (partnerId: String, partnerName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(startTab.coerceIn(0, 1)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        if (!isFaculty) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = OrangePrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Chat with Professors",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(text = "My Documents", style = MaterialTheme.typography.labelLarge)
                    }
                )
            }
        }

        when {
            isFaculty -> FacultyQueryTab(
                threads = threads,
                pendingDoubts = pendingDoubts,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onOpenChat = onOpenChat
            )

            selectedTab == 1 -> DocumentsTab(
                state = documentState,
                onCreate = onDocumentCreate,
                onEdit = onDocumentEdit,
                onDelete = onDocumentDelete
            )

            else -> StudentChatTab(
                currentUser = currentUser,
                faculty = faculty,
                threads = threads,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onOpenChat = onOpenChat
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Student: faculty list                                             */
/* ------------------------------------------------------------------ */

@Composable
private fun StudentChatTab(
    currentUser: UserEntity?,
    faculty: List<UserEntity>,
    threads: List<ChatThreadSummary>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenChat: (partnerId: String, partnerName: String) -> Unit
) {
    val threadByPartner = remember(threads) { threads.associateBy { it.partnerId } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SearchField(query = searchQuery, onQueryChange = onSearchQueryChange)
        }

        item {
            SectionTitle(text = "Faculty · ${faculty.size}")
        }

        if (faculty.isEmpty()) {
            item {
                EmptyState(
                    title = "No faculty found",
                    subtitle = "The faculty directory is still loading."
                )
            }
        } else {
            items(items = faculty, key = { it.id }) { member ->
                val thread = threadByPartner[member.id]
                FacultyRow(
                    member = member,
                    lastMessage = thread?.lastMessage,
                    unreadCount = thread?.unreadCount ?: 0,
                    onClick = { onOpenChat(member.id, member.name) }
                )
            }
        }

        item {
            Text(
                text = "Signed in as ${currentUser?.name ?: "guest"} · ${currentUser?.identity.orEmpty()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun FacultyRow(
    member: UserEntity,
    lastMessage: String?,
    unreadCount: Int,
    onClick: () -> Unit
) {
    DoubtBridgeCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(name = member.name, imageUri = member.profileImageUri, size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (unreadCount > 0) {
                        Surface(color = OrangePrimary, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${member.role.displayName} · ${member.department}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OrangePrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (lastMessage.isNullOrBlank()) {
                        listOf(member.cabinNo, member.timing).filter { it.isNotBlank() }
                            .joinToString(" · ")
                            .ifBlank { "Tap to start a conversation" }
                    } else {
                        lastMessage
                    },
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
/*  Faculty: pending queue + threads                                   */
/* ------------------------------------------------------------------ */

@Composable
private fun FacultyQueryTab(
    threads: List<ChatThreadSummary>,
    pendingDoubts: List<DoubtEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenChat: (partnerId: String, partnerName: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SearchField(query = searchQuery, onQueryChange = onSearchQueryChange) }

        if (pendingDoubts.isNotEmpty()) {
            item {
                SectionTitle(text = "Pending queries · ${pendingDoubts.size}")
            }
            items(items = pendingDoubts, key = { "pending-${it.id}" }) { doubt ->
                PendingQueryRow(
                    doubt = doubt,
                    onClick = { onOpenChat(doubt.studentId, doubt.studentName) }
                )
            }
        }

        item {
            SectionTitle(text = "All conversations")
        }

        if (threads.isEmpty()) {
            item {
                EmptyState(
                    title = "No conversations yet",
                    subtitle = "Student doubts will appear here as soon as they message you."
                )
            }
        } else {
            items(items = threads, key = { it.conversationId }) { thread ->
                DoubtBridgeCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenChat(thread.partnerId, thread.partnerName) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(name = thread.partnerName, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = thread.partnerName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = thread.lastMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (thread.unreadCount > 0) {
                            Surface(color = OrangePrimary, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = thread.unreadCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingQueryRow(doubt: DoubtEntity, onClick: () -> Unit) {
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
                Text(
                    text = doubt.message.ifBlank { "Attachment shared" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PriorityBadge(priority = doubt.priority)
                    StatusPill(status = doubt.status)
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search by name, department or cabin") },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

/* ------------------------------------------------------------------ */
/*  Documents tab                                                     */
/* ------------------------------------------------------------------ */

@Composable
private fun DocumentsTab(
    state: DocumentUiState,
    onCreate: () -> Unit,
    onEdit: (DocumentEntity) -> Unit,
    onDelete: (DocumentEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "My Documents",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.documents.size} saved locally",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onCreate,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "New")
                }
            }
        }

        if (state.isEmpty) {
            item {
                DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                    EmptyState(
                        title = "No documents yet",
                        subtitle = "Save teacher details, cabin numbers, timings or exam notes.",
                        actionLabel = "Create document",
                        onAction = onCreate
                    )
                }
            }
        } else {
            items(items = state.documents, key = { it.id }) { document ->
                DocumentCard(
                    document = document,
                    onEdit = { onEdit(document) },
                    onDelete = { onDelete(document) }
                )
            }
        }
    }
}

@Composable
private fun DocumentCard(
    document: DocumentEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    color = OrangePrimary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = document.category.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = OrangePrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
        if (document.content.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = document.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Create / edit document bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentEditorSheet(
    form: DocumentFormState,
    isSaving: Boolean,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onCategoryChange: (DocumentCategory) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = if (form.isEditing) "Edit document" else "New document",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = form.title,
                onValueChange = onTitleChange,
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            CategoryDropdown(
                selected = form.category,
                onCategoryChange = onCategoryChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = form.content,
                onValueChange = onContentChange,
                label = { Text("Details") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(text = "Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onSave,
                    enabled = form.canSave && !isSaving,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = if (isSaving) "Saving…" else "Save")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    selected: DocumentCategory,
    onCategoryChange: (DocumentCategory) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DocumentCategory.entries.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.displayName) },
                    onClick = {
                        onCategoryChange(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

private val previewFaculty: List<UserEntity> = listOf(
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
    ),
    UserEntity(
        id = "faculty-teacher-02",
        name = "Dr. Neha Gupta",
        role = UserRole.TEACHER,
        department = "Electronics & Communication",
        email = "neha.gupta@lpu.co.in",
        cabinNo = "Block 34 - Room 118",
        timing = "09:00 AM - 03:00 PM"
    )
)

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

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 780)
@Composable
private fun QueryScreenStudentPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        QueryScreen(
            startTab = 0,
            currentUser = previewStudent,
            isFaculty = false,
            faculty = previewFaculty,
            threads = listOf(
                ChatThreadSummary(
                    conversationId = "a__b",
                    partnerId = "faculty-teacher-01",
                    partnerName = "Prof. Manish Kumar",
                    lastMessage = "Sure, share the question number.",
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 2
                )
            ),
            pendingDoubts = emptyList(),
            searchQuery = "",
            onSearchQueryChange = {},
            documentState = DocumentUiState(isLoading = false),
            onDocumentCreate = {},
            onDocumentEdit = {},
            onDocumentDelete = {},
            onOpenChat = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 780)
@Composable
private fun QueryScreenDocumentsPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        QueryScreen(
            startTab = 1,
            currentUser = previewStudent,
            isFaculty = false,
            faculty = previewFaculty,
            threads = emptyList(),
            pendingDoubts = emptyList(),
            searchQuery = "",
            onSearchQueryChange = {},
            documentState = DocumentUiState(
                isLoading = false,
                documents = listOf(
                    DocumentEntity(
                        id = 1,
                        studentId = "user-aarav",
                        title = "DBMS - Prof. Manish Kumar",
                        content = "Block 32 - Room 210 · Mon/Wed 10:00 AM - 04:00 PM · manish.kumar@lpu.co.in",
                        category = DocumentCategory.TEACHER_DETAILS
                    ),
                    DocumentEntity(
                        id = 2,
                        studentId = "user-aarav",
                        title = "HOD cabin",
                        content = "Dr. Anita Sharma · Block 32 - Room 204 · 09:30 AM - 04:30 PM",
                        category = DocumentCategory.HOD_CABIN
                    )
                )
            ),
            onDocumentCreate = {},
            onDocumentEdit = {},
            onDocumentDelete = {},
            onOpenChat = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 800)
@Composable
private fun QueryScreenFacultyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        QueryScreen(
            startTab = 0,
            currentUser = previewFaculty[1],
            isFaculty = true,
            faculty = previewFaculty,
            threads = emptyList(),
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
                    message = "Sir, please explain 3NF with an example before the exam.",
                    priority = QueryPriority.HIGH,
                    status = DoubtStatus.OPEN
                )
            ),
            searchQuery = "",
            onSearchQueryChange = {},
            documentState = DocumentUiState(isLoading = false),
            onDocumentCreate = {},
            onDocumentEdit = {},
            onDocumentDelete = {},
            onOpenChat = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 620)
@Composable
private fun DocumentEditorPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        DocumentEditorSheet(
            form = DocumentFormState(
                title = "DBMS - Prof. Manish Kumar",
                content = "Block 32 - Room 210 · Mon/Wed 10:00 AM - 04:00 PM",
                category = DocumentCategory.TEACHER_DETAILS
            ),
            isSaving = false,
            onTitleChange = {},
            onContentChange = {},
            onCategoryChange = {},
            onSave = {},
            onDismiss = {}
        )
    }
}