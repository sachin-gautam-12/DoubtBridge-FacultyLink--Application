package com.doubtbridge.app.viewmodel

import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doubtbridge.app.data.ai.AiAnswerSimulator
import com.doubtbridge.app.data.files.AttachmentStore
import com.doubtbridge.app.data.local.entity.AttachmentType
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.data.local.entity.chatThreadId
import com.doubtbridge.app.data.preferences.UserPreferences
import com.doubtbridge.app.data.repository.DoubtRepository
import com.doubtbridge.app.data.repository.UserRepository
import com.doubtbridge.app.navigation.NavArgs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State of a single student <-> faculty conversation.
 */
data class ChatUiState(
    val conversationId: String = "",
    val currentUser: UserEntity? = null,
    val partner: UserEntity? = null,
    val messages: List<DoubtEntity> = emptyList(),
    val threadStatus: DoubtStatus = DoubtStatus.OPEN,
    val resolvedAt: Long? = null,
    val input: String = "",
    val selectedPriority: QueryPriority = QueryPriority.MEDIUM,
    val pendingAttachmentUri: String? = null,
    val pendingAttachmentName: String? = null,
    val pendingAttachmentType: AttachmentType = AttachmentType.NONE,
    val isSending: Boolean = false,
    val isPersistingAttachment: Boolean = false,
    val isAiTyping: Boolean = false,
    val errorMessage: String? = null
) {
    val isFacultySide: Boolean get() = currentUser?.role?.isFaculty == true

    /** True when the doubt has been resolved by faculty (or closed). */
    val isResolved: Boolean get() = threadStatus.isResolved

    val canSend: Boolean
        get() = (input.isNotBlank() || pendingAttachmentType.hasAttachment) &&
            !isSending && !isPersistingAttachment

    val hasAttachment: Boolean get() = pendingAttachmentType.hasAttachment

    val partnerTitle: String get() = partner?.name ?: "Conversation"

    val partnerSubtitle: String
        get() = partner?.let { user ->
            if (user.role.isFaculty) {
                user.cabinNo.ifBlank { user.role.displayName }
            } else {
                user.identity
            }
        }.orEmpty()
}

/**
 * Backs the chat screen.
 *
 * Streams the conversation from Room, copies picked attachments into private storage, hosts the
 * AI simulation and owns the faculty "Mark as resolved" / "Reopen" flow.
 */
class ChatViewModel(
    private val doubtRepository: DoubtRepository,
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences,
    private val attachmentStore: AttachmentStore,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _partnerId = MutableStateFlow(savedStateHandle.get<String>(NavArgs.PARTNER_ID))

    /** The active thread can be swapped without recreating this ViewModel (split chat view). */
    fun bindPartner(partnerId: String) {
        if (_partnerId.value != partnerId) _partnerId.value = partnerId
    }

    fun clearPartner() {
        _partnerId.value = null
    }

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        observeCurrentUser()
        observePartner()
        observeConversation()
    }

    /* ------------------------------ Observers ------------------------------ */

    private fun observeCurrentUser() {
        viewModelScope.launch {
            userPreferences.currentUserId.collectLatest { userId ->
                if (userId == null) {
                    _uiState.update { it.copy(currentUser = null) }
                    return@collectLatest
                }
                userRepository.observeUser(userId).collect { user ->
                    _uiState.update { it.copy(currentUser = user) }
                }
            }
        }
    }

    private fun observePartner() {
        viewModelScope.launch {
            _partnerId.collectLatest { partner ->
                if (partner == null) {
                    _uiState.update {
                        it.copy(
                            partner = null,
                            messages = emptyList(),
                            conversationId = "",
                            threadStatus = DoubtStatus.OPEN,
                            resolvedAt = null
                        )
                    }
                    return@collectLatest
                }
                userRepository.observeUser(partner).collect { user ->
                    _uiState.update { it.copy(partner = user) }
                }
            }
        }
    }

    private fun observeConversation() {
        viewModelScope.launch {
            _partnerId.collectLatest { partner ->
                if (partner == null) {
                    _uiState.update { it.copy(messages = emptyList(), conversationId = "") }
                    return@collectLatest
                }
                userPreferences.currentUserId.collectLatest { userId ->
                    if (userId == null) return@collectLatest

                    val conversationId = chatThreadId(userId, partner)
                    _uiState.update { it.copy(conversationId = conversationId) }
                    userPreferences.rememberConversation(conversationId)

                    doubtRepository.observeConversation(conversationId).collect { messages ->
                        val latest = messages.maxByOrNull { it.timestamp }
                        _uiState.update {
                            it.copy(
                                messages = messages,
                                threadStatus = latest?.status ?: DoubtStatus.OPEN,
                                resolvedAt = messages.firstOrNull { message -> message.resolvedAt != null }?.resolvedAt
                            )
                        }
                        if (messages.any { !it.isRead && it.senderId != userId }) {
                            doubtRepository.markConversationAsRead(conversationId, userId)
                        }
                    }
                }
            }
        }
    }

    /* ------------------------------ Input edits ----------------------------- */

    fun onInputChange(value: String) = _uiState.update { it.copy(input = value) }

    fun onPriorityChange(priority: QueryPriority) =
        _uiState.update { it.copy(selectedPriority = priority) }

    /**
     * Copies the picked file into private storage (survives reboot) and attaches the local URI.
     */
    fun attachFile(uri: String, displayName: String?, type: AttachmentType) {
        val parsed = uri.toUri()

        // Already a private copy (e.g. re-attaching): no need to copy again.
        if (parsed.scheme == "file") {
            _uiState.update {
                it.copy(
                    pendingAttachmentUri = uri,
                    pendingAttachmentName = displayName,
                    pendingAttachmentType = type
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPersistingAttachment = true, errorMessage = null) }
            val persisted = attachmentStore.persist(parsed, displayName, type)
            _uiState.update { state ->
                if (persisted == null) {
                    state.copy(
                        isPersistingAttachment = false,
                        errorMessage = "That file could not be attached. Please try another one."
                    )
                } else {
                    state.copy(
                        isPersistingAttachment = false,
                        pendingAttachmentUri = persisted.uri,
                        pendingAttachmentName = persisted.name,
                        pendingAttachmentType = type
                    )
                }
            }
        }
    }

    fun clearAttachment() = _uiState.update {
        it.copy(
            pendingAttachmentUri = null,
            pendingAttachmentName = null,
            pendingAttachmentType = AttachmentType.NONE
        )
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    /* -------------------------------- Sending ------------------------------- */

    fun sendMessage() {
        val state = _uiState.value
        val me = state.currentUser ?: return
        val partner = state.partner ?: return
        if (!state.canSend) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, errorMessage = null) }
            runCatching {
                // Replying to a resolved doubt reopens it automatically.
                if (state.isResolved) {
                    doubtRepository.reopenConversation(state.conversationId)
                }

                doubtRepository.sendMessage(
                    buildMessage(state, me, partner, text = state.input.trim(), isAiGenerated = false)
                )

                if (me.role.isFaculty) {
                    doubtRepository.updateConversationStatus(state.conversationId, DoubtStatus.IN_PROGRESS)
                }
            }.onFailure { throwable ->
                _uiState.update { it.copy(errorMessage = throwable.message ?: "Message not sent") }
            }
            _uiState.update {
                it.copy(
                    isSending = false,
                    input = "",
                    pendingAttachmentUri = null,
                    pendingAttachmentName = null,
                    pendingAttachmentType = AttachmentType.NONE
                )
            }
        }
    }

    fun sendQuickReply(text: String) {
        _uiState.update { it.copy(input = text) }
        sendMessage()
    }

    /* ----------------------------- AI Simulation ---------------------------- */

    /**
     * Waits [AI_THINKING_DELAY_MS] then posts an AI-generated draft answer.
     * Faculty side = "AI Assist"; student side = study-buddy draft.
     */
    fun simulateAiReply() {
        val state = _uiState.value
        val me = state.currentUser ?: return
        val partner = state.partner ?: return
        if (state.isAiTyping) return

        val question = state.messages
            .lastOrNull { !it.isAiGenerated && it.message.isNotBlank() }
            ?.message
            ?: state.input.trim()

        viewModelScope.launch {
            _uiState.update { it.copy(isAiTyping = true, errorMessage = null) }
            delay(AI_THINKING_DELAY_MS)
            runCatching {
                val draft = AiAnswerSimulator.draftAnswer(question, partner.name)
                if (state.isResolved) doubtRepository.reopenConversation(state.conversationId)
                doubtRepository.sendMessage(
                    buildMessage(state, me, partner, text = draft, isAiGenerated = true)
                )
            }.onFailure { throwable ->
                _uiState.update { it.copy(errorMessage = throwable.message ?: "AI draft failed") }
            }
            _uiState.update { it.copy(isAiTyping = false) }
        }
    }

    /* ---------------------------- Thread status ----------------------------- */

    /** Faculty action: marks the whole doubt thread resolved. */
    fun markResolved() {
        val state = _uiState.value
        val me = state.currentUser ?: return
        if (state.conversationId.isBlank()) return

        viewModelScope.launch {
            runCatching { doubtRepository.resolveConversation(state.conversationId, me.id) }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(errorMessage = throwable.message ?: "Could not update the doubt status")
                    }
                }
        }
    }

    /** Reopens a thread that was marked resolved by mistake. */
    fun reopenConversation() {
        val conversationId = _uiState.value.conversationId
        if (conversationId.isBlank()) return
        viewModelScope.launch { doubtRepository.reopenConversation(conversationId) }
    }

    /* ---------------------------- Thread actions ---------------------------- */

    /** Removes the whole thread from the local database. */
    fun deleteConversation(onDeleted: () -> Unit = {}) {
        val conversationId = _uiState.value.conversationId
        if (conversationId.isBlank()) {
            onDeleted()
            return
        }
        viewModelScope.launch {
            doubtRepository.deleteConversation(conversationId)
            onDeleted()
        }
    }

    /* -------------------------------- Helpers ------------------------------- */

    private fun buildMessage(
        state: ChatUiState,
        me: UserEntity,
        partner: UserEntity,
        text: String,
        isAiGenerated: Boolean
    ): DoubtEntity {
        val studentSends = me.role == UserRole.STUDENT
        return DoubtEntity(
            conversationId = state.conversationId,
            studentId = if (studentSends) me.id else partner.id,
            studentName = if (studentSends) me.name else partner.name,
            teacherId = if (studentSends) partner.id else me.id,
            teacherName = if (studentSends) partner.name else me.name,
            senderId = me.id,
            senderName = me.name,
            message = text,
            attachmentUri = state.pendingAttachmentUri,
            attachmentName = state.pendingAttachmentName,
            attachmentType = state.pendingAttachmentType,
            priority = state.selectedPriority,
            status = if (studentSends) DoubtStatus.OPEN else DoubtStatus.IN_PROGRESS,
            isAiGenerated = isAiGenerated,
            isRead = false,
            timestamp = System.currentTimeMillis()
        )
    }

    companion object {
        /** How long the simulated AI "thinks" before answering. */
        const val AI_THINKING_DELAY_MS = 1600L
    }
}