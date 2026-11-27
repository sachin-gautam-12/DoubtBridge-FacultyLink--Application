package com.doubtbridge.app.ui.chat

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.doubtbridge.app.data.local.entity.AttachmentType
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.PriorityHighColor
import com.doubtbridge.app.ui.theme.PriorityLowColor
import com.doubtbridge.app.ui.theme.PriorityMediumColor
import com.doubtbridge.app.ui.theme.StatusSuccess
import com.doubtbridge.app.ui.theme.StatusWarning
import com.doubtbridge.app.viewmodel.ChatUiState
import com.doubtbridge.app.viewmodel.ChatViewModel
import com.doubtbridge.app.viewmodel.DoubtBridgeViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Route wrapper: owns the image/PDF pickers and connects them to [ChatViewModel].
 */
@Composable
fun ChatRoute(
    onBack: () -> Unit,
    chatViewModel: ChatViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
) {
    val state by chatViewModel.uiState.collectAsStateWithLifecycle()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            chatViewModel.attachFile(
                uri = uri.toString(),
                displayName = uri.lastPathSegment ?: "Image",
                type = AttachmentType.IMAGE
            )
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            chatViewModel.attachFile(
                uri = uri.toString(),
                displayName = uri.lastPathSegment ?: "Document.pdf",
                type = AttachmentType.PDF
            )
        }
    }

    ChatScreen(
        state = state,
        onBack = onBack,
        onInputChange = chatViewModel::onInputChange,
        onSend = chatViewModel::sendMessage,
        onPriorityChange = chatViewModel::onPriorityChange,
        onPickImage = {
            imagePicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onPickPdf = { pdfPicker.launch(arrayOf("application/pdf")) },
        onClearAttachment = chatViewModel::clearAttachment,
        onAiAssist = chatViewModel::simulateAiReply,
        onMarkResolved = chatViewModel::markResolved,
        onReopen = chatViewModel::reopenConversation,
        onDismissError = chatViewModel::clearError
    )
}

/**
 * WhatsApp/Discord-style chat: header, message list, urgent-priority chips and the composer.
 */
@Composable
fun ChatScreen(
    state: ChatUiState,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onPriorityChange: (QueryPriority) -> Unit,
    onPickImage: () -> Unit,
    onPickPdf: () -> Unit,
    onClearAttachment: () -> Unit,
    onAiAssist: () -> Unit,
    onMarkResolved: () -> Unit,
    onReopen: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var showAttachMenu by remember { mutableStateOf(false) }

    LaunchedEffect(state.messages.size, state.isAiTyping) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        /* ------------------------------ Header ------------------------------ */
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                InitialsAvatar(
                    name = state.partnerTitle,
                    imageUri = state.partner?.profileImageUri,
                    size = 42.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.partnerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = state.partnerSubtitle.ifBlank { "DoubtBridge" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (state.isFacultySide) {
                    TextButton(onClick = onAiAssist, enabled = !state.isAiTyping) {
                        Text(text = "AI Assist", color = OrangePrimary)
                    }
                }
            }
        }

        // Green strip once the doubt has been resolved by faculty.
        if (state.isResolved) {
            ResolvedBanner(
                resolvedAt = state.resolvedAt,
                canReopen = state.isFacultySide,
                onReopen = onReopen
            )
        }

        if (state.errorMessage != null) {
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismissError) {
                        Text(text = "OK", color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }

        /* --------------------------- Message list --------------------------- */
        if (state.messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No messages yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.isFacultySide)
                            "Student doubts will appear here."
                        else
                            "Say hello and describe your doubt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = state.messages, key = { it.id }) { message ->
                    // Each newly inserted message fades in as it enters the list.
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = tween(300))
                    ) {
                        MessageBubble(
                            message = message,
                            isMine = message.senderId == state.currentUser?.id
                        )
                    }
                }
                if (state.isAiTyping) {
                    item { AiTypingBubble() }
                }
            }
        }

        /* ----------------------------- Composer ----------------------------- */
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (state.isFacultySide && !state.isResolved) {
                    OutlinedButton(
                        onClick = onMarkResolved,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Mark as resolved")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (state.hasAttachment) {
                    AttachmentPreview(
                        name = state.pendingAttachmentName ?: "Attachment",
                        type = state.pendingAttachmentType,
                        onClear = onClearAttachment
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (!state.isFacultySide) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Priority",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PriorityChip(
                            priority = QueryPriority.LOW,
                            selected = state.selectedPriority == QueryPriority.LOW,
                            onClick = { onPriorityChange(QueryPriority.LOW) }
                        )
                        PriorityChip(
                            priority = QueryPriority.MEDIUM,
                            selected = state.selectedPriority == QueryPriority.MEDIUM,
                            onClick = { onPriorityChange(QueryPriority.MEDIUM) }
                        )
                        PriorityChip(
                            priority = QueryPriority.HIGH,
                            selected = state.selectedPriority == QueryPriority.HIGH,
                            onClick = { onPriorityChange(QueryPriority.HIGH) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = { showAttachMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Attach a file",
                                tint = OrangePrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showAttachMenu,
                            onDismissRequest = { showAttachMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Share image") },
                                onClick = {
                                    showAttachMenu = false
                                    onPickImage()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share PDF") },
                                onClick = {
                                    showAttachMenu = false
                                    onPickPdf()
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.input,
                        onValueChange = onInputChange,
                        placeholder = { Text("Type your doubt…") },
                        maxLines = 4,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangePrimary.copy(alpha = 0.75f),
                            unfocusedBorderColor = OrangePrimary.copy(alpha = 0.30f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp, max = 120.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledIconButton(
                        onClick = onSend,
                        enabled = state.canSend,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = OrangePrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (state.isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityChip(
    priority: QueryPriority,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = when (priority) {
        QueryPriority.HIGH -> PriorityHighColor
        QueryPriority.MEDIUM -> PriorityMediumColor
        QueryPriority.LOW -> PriorityLowColor
    }
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = priority.displayName) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.22f),
            selectedLabelColor = color
        )
    )
}

@Composable
private fun MessageBubble(message: DoubtEntity, isMine: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.88f),
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
        ) {
            Surface(
                color = if (isMine) OrangePrimary else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isMine) 18.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 18.dp
                )
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    if (message.isAiGenerated) {
                        Surface(
                            color = Color(0xFF2A2B33),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "AI draft · review before sending",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusWarning,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    when (message.attachmentType) {
                        AttachmentType.IMAGE -> {
                            AsyncImage(
                                model = message.attachmentUri,
                                contentDescription = message.attachmentName ?: "Shared image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp)
                                    .clipIfPossible()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        AttachmentType.PDF -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.List,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = message.attachmentName ?: "Document.pdf",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        AttachmentType.NONE -> Unit
                    }

                    if (message.message.isNotBlank()) {
                        Text(
                            text = message.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatTime(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMine) Color(0xCCFFFFFF) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Clip helper so AsyncImage corners match the bubble. */
private fun Modifier.clipIfPossible(): Modifier = this.clip(RoundedCornerShape(12.dp))

@Composable
private fun AiTypingBubble() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = OrangePrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI is drafting an answer…",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AttachmentPreview(
    name: String,
    type: AttachmentType,
    onClear: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.List,
            contentDescription = null,
            tint = OrangePrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = type.displayName.ifBlank { "Attachment" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onClear) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove attachment",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))

private fun formatDateTime(timestamp: Long): String =
    SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(timestamp))

/** Green bar shown for a resolved doubt, with the faculty "Reopen" action. */
@Composable
private fun ResolvedBanner(
    resolvedAt: Long?,
    canReopen: Boolean,
    onReopen: () -> Unit
) {
    Surface(color = StatusSuccess.copy(alpha = 0.14f)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = StatusSuccess,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buildString {
                    append("Resolved")
                    if (resolvedAt != null) append(" · ${formatDateTime(resolvedAt)}")
                },
                style = MaterialTheme.typography.labelMedium,
                color = StatusSuccess,
                modifier = Modifier.weight(1f)
            )
            if (canReopen) {
                TextButton(onClick = onReopen) {
                    Text(text = "Reopen", color = OrangePrimary)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 760)
@Composable
private fun ChatScreenResolvedPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ChatScreen(
            state = ChatUiState(
                conversationId = "a__b",
                currentUser = previewTeacher,
                partner = previewStudent,
                messages = previewMessages(),
                threadStatus = DoubtStatus.RESOLVED,
                resolvedAt = System.currentTimeMillis()
            ),
            onBack = {},
            onInputChange = {},
            onSend = {},
            onPriorityChange = {},
            onPickImage = {},
            onPickPdf = {},
            onClearAttachment = {},
            onAiAssist = {},
            onMarkResolved = {},
            onReopen = {},
            onDismissError = {}
        )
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

private fun previewMessages(): List<DoubtEntity> = listOf(
    DoubtEntity(
        id = 1,
        conversationId = "a__b",
        studentId = previewStudent.id,
        studentName = previewStudent.name,
        teacherId = previewTeacher.id,
        teacherName = previewTeacher.name,
        senderId = previewStudent.id,
        senderName = previewStudent.name,
        message = "Sir, I did not understand normalization (3NF) from unit 3. Can you explain with an example before the exam?",
        priority = QueryPriority.HIGH,
        status = DoubtStatus.OPEN,
        timestamp = System.currentTimeMillis() - 600_000
    ),
    DoubtEntity(
        id = 2,
        conversationId = "a__b",
        studentId = previewStudent.id,
        studentName = previewStudent.name,
        teacherId = previewTeacher.id,
        teacherName = previewTeacher.name,
        senderId = previewTeacher.id,
        senderName = previewTeacher.name,
        message = "Sure Aarav. 3NF means no transitive dependency: every non-key attribute must depend only on the primary key.",
        status = DoubtStatus.IN_PROGRESS,
        timestamp = System.currentTimeMillis() - 480_000
    ),
    DoubtEntity(
        id = 3,
        conversationId = "a__b",
        studentId = previewStudent.id,
        studentName = previewStudent.name,
        teacherId = previewTeacher.id,
        teacherName = previewTeacher.name,
        senderId = previewTeacher.id,
        senderName = previewTeacher.name,
        message = "Here is the unit 3 handout with solved examples.",
        attachmentType = AttachmentType.PDF,
        attachmentName = "UNIT-3-Normalization.pdf",
        isAiGenerated = true,
        timestamp = System.currentTimeMillis() - 420_000
    )
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 760)
@Composable
private fun ChatScreenStudentPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ChatScreen(
            state = ChatUiState(
                conversationId = "a__b",
                currentUser = previewStudent,
                partner = previewTeacher,
                messages = previewMessages(),
                input = "",
                selectedPriority = QueryPriority.HIGH
            ),
            onBack = {},
            onInputChange = {},
            onSend = {},
            onPriorityChange = {},
            onPickImage = {},
            onPickPdf = {},
            onClearAttachment = {},
            onAiAssist = {},
            onMarkResolved = {},
            onReopen = {},
            onDismissError = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 760)
@Composable
private fun ChatScreenFacultyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ChatScreen(
            state = ChatUiState(
                conversationId = "a__b",
                currentUser = previewTeacher,
                partner = previewStudent,
                messages = previewMessages(),
                input = "3NF removes transitive dependencies…",
                isAiTyping = true
            ),
            onBack = {},
            onInputChange = {},
            onSend = {},
            onPriorityChange = {},
            onPickImage = {},
            onPickPdf = {},
            onClearAttachment = {},
            onAiAssist = {},
            onMarkResolved = {},
            onReopen = {},
            onDismissError = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 640)
@Composable
private fun ChatScreenEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ChatScreen(
            state = ChatUiState(
                conversationId = "",
                currentUser = previewStudent,
                partner = previewTeacher,
                messages = emptyList()
            ),
            onBack = {},
            onInputChange = {},
            onSend = {},
            onPriorityChange = {},
            onPickImage = {},
            onPickPdf = {},
            onClearAttachment = {},
            onAiAssist = {},
            onMarkResolved = {},
            onReopen = {},
            onDismissError = {}
        )
    }
}