package com.doubtbridge.app.ui.chatbot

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusInfo
import com.doubtbridge.app.ui.theme.StatusWarning
import com.doubtbridge.app.viewmodel.ChatbotMessage

/**
 * Full-screen AI assistant page opened by the dashboard FAB.
 *
 * Stateless: all messages/input/suggestions arrive as state and every action is a callback,
 * so the previews render with fake data and the runtime uses ChatbotViewModel.
 */
@Composable
fun AiChatbotScreen(
    messages: List<ChatbotMessage>,
    input: String,
    isThinking: Boolean,
    suggestions: List<String>,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onClear: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {

        /* ------------------------------ Top bar ------------------------------ */
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    color = OrangePrimary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Face,
                        contentDescription = null,
                        tint = OrangePrimary,
                        modifier = Modifier.padding(8.dp).size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Assistant",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Offline · answers are simulated",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onClear) {
                    Text(text = "Clear", color = OrangePrimary)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        /* ---------------------------- Disclaimer ----------------------------- */
        Surface(color = OrangePrimary.copy(alpha = 0.10f)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = OrangePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Drafts are generated on this device. Verify academic answers with your faculty.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        /* ---------------------------- Conversation --------------------------- */
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items = messages) { message ->
                AiMessageBubble(message = message)
            }
            if (isThinking) {
                item { AiThinkingRow() }
            }
        }

        /* ----------------------------- Suggestions --------------------------- */
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(items = suggestions) { suggestion ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(20.dp),
                    onClick = { onSuggestionClick(suggestion) }
                ) {
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        /* ------------------------------- Composer ---------------------------- */
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    placeholder = { Text("Ask any academic doubt…") },
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilledIconButton(
                    onClick = onSend,
                    enabled = input.isNotBlank() && !isThinking,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = OrangePrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                    modifier = Modifier.size(50.dp)
                ) {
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

@Composable
private fun AiMessageBubble(message: ChatbotMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isFromUser) {
            Surface(
                color = OrangePrimary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = OrangePrimary,
                    modifier = Modifier.padding(7.dp).size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Column(
            modifier = Modifier.fillMaxWidth(0.82f),
            horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
        ) {
            Surface(
                color = if (message.isFromUser) {
                    OrangePrimary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (message.isFromUser) 18.dp else 4.dp,
                    bottomEnd = if (message.isFromUser) 4.dp else 18.dp
                )
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isFromUser) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun AiThinkingRow() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = OrangePrimary,
            strokeWidth = 2.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "AI is thinking…",
            style = MaterialTheme.typography.labelMedium,
            color = StatusWarning
        )
    }
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

private val previewMessages = listOf(
    ChatbotMessage("Sir, what is normalization in DBMS?", isFromUser = true),
    ChatbotMessage(
        text = "DBMS answer skeleton:\n" +
            "1. Define the entity and its key (primary key uniquely identifies each row).\n" +
            "2. Foreign key references another table's primary key and enforces referential integrity.\n" +
            "3. Normalization: 1NF (atomic values), 2NF (no partial dependency), " +
            "3NF (no transitive dependency), BCNF (every determinant is a candidate key).\n" +
            "4. ACID: Atomicity, Consistency, Isolation, Durability.\n\n" +
            "Tip: you can also forward this doubt to your professor from the Query tab.",
        isFromUser = false
    ),
    ChatbotMessage("Explain time complexity with an example", isFromUser = true),
    ChatbotMessage(
        text = "Big-O tells you how work grows with input size n.\n" +
            "O(1) < O(log n) < O(n) < O(n log n) < O(n²) < O(2ⁿ).\n" +
            "Example: binary search halves the data each step, so it is O(log n).",
        isFromUser = false
    )
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 800)
@Composable
private fun AiChatbotScreenPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        AiChatbotScreen(
            messages = previewMessages,
            input = "",
            isThinking = false,
            suggestions = listOf(
                "Difference between process and thread",
                "What is 3NF?",
                "Exam preparation plan"
            ),
            onInputChange = {},
            onSend = {},
            onSuggestionClick = {},
            onClear = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 800)
@Composable
private fun AiChatbotThinkingPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        AiChatbotScreen(
            messages = previewMessages.take(2),
            input = "How do I prepare for the exam?",
            isThinking = true,
            suggestions = listOf("What is 3NF?", "Explain TCP vs UDP"),
            onInputChange = {},
            onSend = {},
            onSuggestionClick = {},
            onClear = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 600)
@Composable
private fun AiChatbotEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        AiChatbotScreen(
            messages = emptyList(),
            input = "",
            isThinking = false,
            suggestions = listOf("What is normalization?", "Big-O example"),
            onInputChange = {},
            onSend = {},
            onSuggestionClick = {},
            onClear = {},
            onBack = null
        )
    }
}
