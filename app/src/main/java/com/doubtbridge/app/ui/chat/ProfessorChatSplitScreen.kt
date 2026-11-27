package com.doubtbridge.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.AttachmentType
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.domain.model.ChatThreadSummary
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.PriorityHighColor
import com.doubtbridge.app.ui.theme.StatusSuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Attachment chip state passed into the stateless screen. */
data class AttachmentUi(val name: String, val type: AttachmentType)

/**
 * Master-detail chat screen (LPU Live style):
 * a professor list on the left and the active conversation on the right on wide screens;
 * on phones the two panes switch, with a back arrow to return to the list.
 */
@Composable
fun ProfessorChatSplitScreen(
    faculty: List<UserEntity>,
    threads: List<ChatThreadSummary>,
    selectedPartner: UserEntity?,
    currentUserId: String?,
    messages: List<DoubtEntity>,
    input: String,
    priority: QueryPriority,
    attachment: AttachmentUi?,
    onSelectPartner: (UserEntity) -> Unit,
    onInputChange: (String) -> Unit,
    onPriorityChange: (QueryPriority) -> Unit,
    onSend: () -> Unit,
    onAttachImage: () -> Unit,
    onAttachPdf: () -> Unit,
    onClearAttachment: () -> Unit,
    onShowList: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        val expanded = maxWidth >= 600.dp

        if (expanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                ProfessorListPane(
                    faculty = faculty,
                    threads = threads,
                    selectedPartner = selectedPartner,
                    onSelectPartner = onSelectPartner,
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                if (selectedPartner != null) {
                    ConversationPane(
                        partner = selectedPartner,
                        messages = messages,
                        currentUserId = currentUserId,
                        input = input,
                        priority = priority,
                        attachment = attachment,
                        onInputChange = onInputChange,
                        onPriorityChange = onPriorityChange,
                        onSend = onSend,
                        onAttachImage = onAttachImage,
                        onAttachPdf = onAttachPdf,
                        onClearAttachment = onClearAttachment,
                        onBack = null,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                } else {
                    EmptyConversationPane(modifier = Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            if (selectedPartner != null) {
                ConversationPane(
                    partner = selectedPartner,
                    messages = messages,
                    currentUserId = currentUserId,
                    input = input,
                    priority = priority,
                    attachment = attachment,
                    onInputChange = onInputChange,
                    onPriorityChange = onPriorityChange,
                    onSend = onSend,
                    onAttachImage = onAttachImage,
                    onAttachPdf = onAttachPdf,
                    onClearAttachment = onClearAttachment,
                    onBack = onShowList,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                ProfessorListPane(
                    faculty = faculty,
                    threads = threads,
                    selectedPartner = null,
                    onSelectPartner = onSelectPartner,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Left pane: professor list                                          */
/* ------------------------------------------------------------------ */

@Composable
private fun ProfessorListPane(
    faculty: List<UserEntity>,
    threads: List<ChatThreadSummary>,
    selectedPartner: UserEntity?,
    onSelectPartner: (UserEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.background(MaterialTheme.colorScheme.surface)) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = "Chat with Professors",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${faculty.size} faculty · tap to open a thread",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (faculty.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Loading faculty directory…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(items = faculty, key = { it.id }) { member ->
                    val thread = threads.firstOrNull { it.partnerId == member.id }
                    val selected = member.id == selectedPartner?.id

                    Surface(
                        color = if (selected) {
                            OrangePrimary.copy(alpha = 0.14f)
                        } else {
                            Color.Transparent
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickableNoRipple { onSelectPartner(member) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InitialsAvatar(
                                name = member.name,
                                imageUri = member.profileImageUri,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.width(11.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) OrangePrimary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = member.role.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrangePrimary
                                )
                                Text(
                                    text = thread?.lastMessage.orEmpty().ifBlank {
                                        member.cabinNo.ifBlank { member.department }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if ((thread?.unreadCount ?: 0) > 0) {
                                Surface(
                                    color = OrangePrimary,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = thread?.unreadCount.toString(),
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
}

@Composable
private fun EmptyConversationPane(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = OrangePrimary.copy(alpha = 0.14f),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.List,
                contentDescription = null,
                tint = OrangePrimary,
                modifier = Modifier.padding(18.dp).size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Select a professor",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Choose a faculty member from the list to start a doubt thread.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/* ------------------------------------------------------------------ */
/*  Right pane: active conversation                                    */
/* ------------------------------------------------------------------ */

@Composable
private fun ConversationPane(
    partner: UserEntity,
    messages: List<DoubtEntity>,
    currentUserId: String?,
    input: String,
    priority: QueryPriority,
    attachment: AttachmentUi?,
    onInputChange: (String) -> Unit,
    onPriorityChange: (QueryPriority) -> Unit,
    onSend: () -> Unit,
    onAttachImage: () -> Unit,
    onAttachPdf: () -> Unit,
    onClearAttachment: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var attachMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = modifier.background(MaterialTheme.colorScheme.background)) {

        /* Header */
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to list",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                InitialsAvatar(name = partner.name, imageUri = partner.profileImageUri, size = 40.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = partner.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = partner.cabinNo.ifBlank { partner.role.displayName },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        /* Messages */
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No messages yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ask your first doubt below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(items = messages, key = { it.id }) { message ->
                    SplitMessageBubble(
                        message = message,
                        isMine = message.senderId == currentUserId
                    )
                }
            }
        }

        /* Composer */
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                if (attachment != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.List,
                                contentDescription = null,
                                tint = OrangePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = attachment.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = attachment.type.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = onClearAttachment) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove attachment",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = { attachMenuOpen = true }) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Attach",
                                tint = OrangePrimary
                            )
                        }
                        DropdownMenu(
                            expanded = attachMenuOpen,
                            onDismissRequest = { attachMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Share image") },
                                onClick = {
                                    attachMenuOpen = false
                                    onAttachImage()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share PDF") },
                                onClick = {
                                    attachMenuOpen = false
                                    onAttachPdf()
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = input,
                        onValueChange = onInputChange,
                        placeholder = { Text("Type your doubt…") },
                        maxLines = 3,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledIconButton(
                        onClick = onSend,
                        enabled = input.isNotBlank() || attachment != null,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = OrangePrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QueryPriority.entries.forEach { item ->
                        val tint = when (item) {
                            QueryPriority.HIGH -> PriorityHighColor
                            QueryPriority.MEDIUM -> com.doubtbridge.app.ui.theme.PriorityMediumColor
                            QueryPriority.LOW -> com.doubtbridge.app.ui.theme.PriorityLowColor
                        }
                        FilterChip(
                            selected = priority == item,
                            onClick = { onPriorityChange(item) },
                            label = { Text(item.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tint.copy(alpha = 0.22f),
                                selectedLabelColor = tint
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitMessageBubble(message: DoubtEntity, isMine: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isMine) {
                OrangePrimary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMine) 16.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 16.dp
            ),
            modifier = Modifier.fillMaxWidth(0.86f)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                if (message.isAiGenerated) {
                    Surface(color = Color(0xFF2A2B33), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "AI draft · review before sending",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusSuccess,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                when (message.attachmentType) {
                    AttachmentType.IMAGE -> {
                        Text(
                            text = "🖼 ${message.attachmentName ?: "Image"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    AttachmentType.PDF -> {
                        Text(
                            text = "📄 ${message.attachmentName ?: "Document.pdf"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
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
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = formatTime(message.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMine) Color(0xCCFFFFFF) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatTime(timestamp: Long): String =
    timeFormatter.format(Date(timestamp))

/** Formatter is created once, outside any @Composable (lint: NonObservableLocale). */
private val timeFormatter: SimpleDateFormat =
    SimpleDateFormat("hh:mm a", Locale.getDefault())

private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

private val previewFaculty = listOf(
    UserEntity("faculty-hod-01", "Dr. Anita Sharma", UserRole.HOD, "CSE",
        cabinNo = "Block 32 - Room 204", timing = "09:30 AM - 04:30 PM"),
    UserEntity("faculty-teacher-01", "Prof. Manish Kumar", UserRole.TEACHER, "CSE",
        cabinNo = "Block 32 - Room 210", timing = "10:00 AM - 04:00 PM"),
    UserEntity("faculty-teacher-02", "Dr. Neha Gupta", UserRole.TEACHER, "ECE",
        cabinNo = "Block 34 - Room 118", timing = "09:00 AM - 03:00 PM")
)

private val previewMessages = listOf(
    DoubtEntity(
        id = 1, conversationId = "c", studentId = "u-student", studentName = "Aarav Singh",
        teacherId = "faculty-teacher-01", teacherName = "Prof. Manish Kumar",
        senderId = "u-student", senderName = "Aarav Singh",
        message = "Sir, please explain 3NF with one example before the exam.",
        priority = QueryPriority.HIGH, timestamp = System.currentTimeMillis() - 600_000
    ),
    DoubtEntity(
        id = 2, conversationId = "c", studentId = "u-student", studentName = "Aarav Singh",
        teacherId = "faculty-teacher-01", teacherName = "Prof. Manish Kumar",
        senderId = "faculty-teacher-01", senderName = "Prof. Manish Kumar",
        message = "Sure. 3NF removes transitive dependencies - every non-key attribute depends only on the key.",
        status = DoubtStatus.IN_PROGRESS, timestamp = System.currentTimeMillis() - 480_000
    ),
    DoubtEntity(
        id = 3, conversationId = "c", studentId = "u-student", studentName = "Aarav Singh",
        teacherId = "faculty-teacher-01", teacherName = "Prof. Manish Kumar",
        senderId = "u-student", senderName = "Aarav Singh",
        message = "UNIT-3-Normalization.pdf", attachmentType = AttachmentType.PDF,
        attachmentName = "UNIT-3-Normalization.pdf", isAiGenerated = true,
        timestamp = System.currentTimeMillis() - 300_000
    )
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 1100, heightDp = 740)
@Composable
private fun ProfessorChatSplitPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ProfessorChatSplitScreen(
            faculty = previewFaculty,
            threads = listOf(
                ChatThreadSummary(
                    conversationId = "c",
                    partnerId = "faculty-teacher-01",
                    partnerName = "Prof. Manish Kumar",
                    lastMessage = "Sure. 3NF removes transitive dependencies…",
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 1,
                    priority = QueryPriority.HIGH
                )
            ),
            selectedPartner = previewFaculty[1],
            currentUserId = "u-student",
            messages = previewMessages,
            input = "",
            priority = QueryPriority.HIGH,
            attachment = null,
            onSelectPartner = {},
            onInputChange = {},
            onPriorityChange = {},
            onSend = {},
            onAttachImage = {},
            onAttachPdf = {},
            onClearAttachment = {},
            onShowList = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 400, heightDp = 740)
@Composable
private fun ProfessorChatListPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ProfessorChatSplitScreen(
            faculty = previewFaculty,
            threads = emptyList(),
            selectedPartner = null,
            currentUserId = "u-student",
            messages = emptyList(),
            input = "",
            priority = QueryPriority.MEDIUM,
            attachment = null,
            onSelectPartner = {},
            onInputChange = {},
            onPriorityChange = {},
            onSend = {},
            onAttachImage = {},
            onAttachPdf = {},
            onClearAttachment = {},
            onShowList = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 400, heightDp = 740)
@Composable
private fun ProfessorChatConversationPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        ProfessorChatSplitScreen(
            faculty = previewFaculty,
            threads = emptyList(),
            selectedPartner = previewFaculty[1],
            currentUserId = "u-student",
            messages = previewMessages,
            input = "Thank you sir!",
            priority = QueryPriority.MEDIUM,
            attachment = AttachmentUi("UNIT-3.pdf", AttachmentType.PDF),
            onSelectPartner = {},
            onInputChange = {},
            onPriorityChange = {},
            onSend = {},
            onAttachImage = {},
            onAttachPdf = {},
            onClearAttachment = {},
            onShowList = {}
        )
    }
}
