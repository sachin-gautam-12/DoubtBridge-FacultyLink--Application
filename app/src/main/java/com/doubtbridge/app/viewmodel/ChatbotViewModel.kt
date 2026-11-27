package com.doubtbridge.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doubtbridge.app.data.ai.AiAnswerSimulator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * One bubble in the AI Chatbot conversation.
 */
data class ChatbotMessage(
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * State of the AI Chatbot sheet opened from the dashboard FAB.
 */
data class ChatbotUiState(
    val messages: List<ChatbotMessage> = listOf(
        ChatbotMessage(
            text = "Hello! I am your DoubtBridge AI assistant. Ask me about DBMS, OS or exams " +
                "and I will reply right away.",
            isFromUser = false
        )
    ),
    val input: String = "",
    val isThinking: Boolean = false,
    val suggestions: List<String> = AiAnswerSimulator.suggestedPrompts()
) {
    val canSend: Boolean get() = input.isNotBlank() && !isThinking
}

/**
 * Fully simulated academic assistant. Each reply is produced on a background coroutine after a
 * short `delay()` so the UI can show a "thinking" indicator.
 */
class ChatbotViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ChatbotUiState())
    val uiState: StateFlow<ChatbotUiState> = _uiState.asStateFlow()

    fun onInputChange(value: String) = _uiState.update { it.copy(input = value) }

    /** Sends the current input, or [prompt] when a suggestion chip was tapped. */
    fun send(prompt: String? = null) {
        val state = _uiState.value
        val question = (prompt ?: state.input).trim()
        if (question.isBlank() || state.isThinking) return

        _uiState.update {
            it.copy(
                input = "",
                isThinking = true,
                messages = it.messages + ChatbotMessage(text = question, isFromUser = true)
            )
        }

        viewModelScope.launch {
            delay(THINKING_DELAY_MS)
            val reply = AiAnswerSimulator.chatbotReply(question)
            _uiState.update {
                it.copy(
                    isThinking = false,
                    messages = it.messages + ChatbotMessage(text = reply, isFromUser = false)
                )
            }
        }
    }

    fun clearConversation() = _uiState.update {
        ChatbotUiState(suggestions = it.suggestions)
    }

    companion object {
        const val THINKING_DELAY_MS = 1200L
    }
}
