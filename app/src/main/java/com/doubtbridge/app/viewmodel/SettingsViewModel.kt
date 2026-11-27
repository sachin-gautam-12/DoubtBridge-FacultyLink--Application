package com.doubtbridge.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.doubtbridge.app.data.files.AttachmentStore
import com.doubtbridge.app.data.local.DoubtBridgeDatabase
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.preferences.UserPreferences
import com.doubtbridge.app.data.repository.DocumentRepository
import com.doubtbridge.app.data.repository.DoubtRepository
import com.doubtbridge.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State of the Settings screen.
 */
data class SettingsUiState(
    val darkTheme: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val currentUser: UserEntity? = null,
    val isBusy: Boolean = false,
    val showDeleteAccountDialog: Boolean = false,
    val showClearChatDialog: Boolean = false,
    val message: String? = null
)

/**
 * Theme toggle, notification toggle, clear-chat and delete-account.
 *
 * Both destructive actions really touch Room (inside a transaction) and also delete the copied
 * attachment files, so nothing is left behind on disk.
 */
class SettingsViewModel(
    private val database: DoubtBridgeDatabase,
    private val userRepository: UserRepository,
    private val doubtRepository: DoubtRepository,
    private val documentRepository: DocumentRepository,
    private val attachmentStore: AttachmentStore,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeTheme()
        observeNotifications()
        observeCurrentUser()
    }

    private fun observeTheme() {
        viewModelScope.launch {
            userPreferences.darkTheme.collect { enabled ->
                _uiState.update { it.copy(darkTheme = enabled) }
            }
        }
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            userPreferences.notificationsEnabled.collect { enabled ->
                _uiState.update { it.copy(notificationsEnabled = enabled) }
            }
        }
    }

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

    /* ------------------------------- Toggles -------------------------------- */

    fun setDarkTheme(enabled: Boolean) = userPreferences.setDarkTheme(enabled)

    fun setNotificationsEnabled(enabled: Boolean) = userPreferences.setNotificationsEnabled(enabled)

    /* ------------------------------- Dialogs -------------------------------- */

    fun showDeleteAccountDialog(show: Boolean) =
        _uiState.update { it.copy(showDeleteAccountDialog = show) }

    fun showClearChatDialog(show: Boolean) =
        _uiState.update { it.copy(showClearChatDialog = show) }

    /* -------------------------------- Actions ------------------------------- */

    /** Deletes every doubt row from Room and every copied attachment from disk. */
    fun clearChatHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, showClearChatDialog = false) }
            runCatching {
                val attachments = doubtRepository.allAttachmentUris()
                doubtRepository.clearAll()
                attachmentStore.deleteAll(attachments)
            }.onSuccess {
                _uiState.update { it.copy(isBusy = false, message = "Chat history cleared") }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(isBusy = false, message = throwable.message ?: "Could not clear chat history")
                }
            }
        }
    }

    /**
     * Deletes the profile row, this user's doubts, this user's documents and the related files -
     * atomically inside one Room transaction - then clears the session.
     */
    fun deleteAccount() {
        val userId = _uiState.value.currentUser?.id ?: userPreferences.currentUserId.value

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, showDeleteAccountDialog = false) }
            runCatching {
                if (userId != null) {
                    val profileImage = userRepository.getUserById(userId)?.profileImageUri
                    val attachments = doubtRepository.attachmentUrisForUser(userId)

                    database.withTransaction {
                        doubtRepository.deleteForUser(userId)
                        documentRepository.deleteAllForStudent(userId)
                        userRepository.deleteUser(userId)
                    }

                    attachmentStore.deleteAll(attachments)
                    attachmentStore.delete(profileImage)
                }
                userPreferences.clear()
            }.onSuccess {
                _uiState.update {
                    it.copy(isBusy = false, currentUser = null, message = "Account deleted")
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(isBusy = false, message = throwable.message ?: "Could not delete the account")
                }
            }
        }
    }

    /** Ends the session (the NavGraph navigates back to Login). */
    fun logout() = userPreferences.saveCurrentUserId(null)

    fun consumeMessage() = _uiState.update { it.copy(message = null) }
}