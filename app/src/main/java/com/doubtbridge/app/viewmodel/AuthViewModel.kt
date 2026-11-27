package com.doubtbridge.app.viewmodel

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doubtbridge.app.data.files.AttachmentStore
import com.doubtbridge.app.data.local.entity.AttachmentType
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.data.preferences.UserPreferences
import com.doubtbridge.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Everything the Login screen collects.
 */
data class LoginFormState(
    val name: String = "",
    val role: UserRole = UserRole.STUDENT,
    val department: String = "",
    val email: String = "",
    val year: String = "",
    val section: String = "",
    val rollNumber: String = ""
) {
    val isStudent: Boolean get() = role == UserRole.STUDENT

    /** Returns a user-facing message, or null when the form is valid. */
    fun emailValidationError(): String? = when {
        email.isBlank() -> "Email is required"
        !ALLOWED_EMAIL_DOMAINS.any { domain ->
            email.trim().lowercase().endsWith(domain)
        } -> "Email must end with @lpu.com, @gmail.com or @outlook.in"

        else -> null
    }

    /** Returns a user-facing message, or null when every required field is valid. */
    fun validationError(): String? = when {
        name.isBlank() -> "Please enter your name"
        department.isBlank() -> "Please enter your department"
        emailValidationError() != null -> emailValidationError()
        rollNumber.isBlank() -> "Please enter your registration ID"
        year.isBlank() -> "Please select your year"
        else -> null
    }

    /** The Login button is enabled only when every field passes [validationError]. */
    val canLogin: Boolean get() = validationError() == null

    companion object {
        val YEARS = listOf("1st Year", "2nd Year", "3rd Year", "4th Year")
        val ALLOWED_EMAIL_DOMAINS = listOf("@lpu.com", "@gmail.com", "@outlook.in")
    }
}

/**
 * Auth + session state.
 */
data class AuthUiState(
    val isRestoringSession: Boolean = true,
    val isLoggedIn: Boolean = false,
    val isLoggingIn: Boolean = false,
    val currentUser: UserEntity? = null,
    val errorMessage: String? = null
)

/**
 * Handles login, keeps the session in [UserPreferences] and exposes the logged-in user as state.
 * The NavGraph observes [uiState] and swaps between `login` and `main_layout` automatically.
 */
class AuthViewModel(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences,
    private val attachmentStore: AttachmentStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _loginForm = MutableStateFlow(LoginFormState())
    val loginForm: StateFlow<LoginFormState> = _loginForm.asStateFlow()

    init {
        seedFacultyDirectory()
        observeSession()
    }

    /** Guarantees the faculty directory exists even if the DB was created before it was seeded. */
    private fun seedFacultyDirectory() {
        viewModelScope.launch { userRepository.seedFacultyIfEmpty() }
    }

    /** Re-emits the signed-in user whenever the session id or the user row changes. */
    private fun observeSession() {
        viewModelScope.launch {
            userPreferences.currentUserId.collectLatest { userId ->
                if (userId == null) {
                    _uiState.update {
                        it.copy(
                            isRestoringSession = false,
                            isLoggedIn = false,
                            isLoggingIn = false,
                            currentUser = null
                        )
                    }
                    return@collectLatest
                }
                userRepository.observeUser(userId).collect { user ->
                    _uiState.update {
                        it.copy(
                            isRestoringSession = false,
                            isLoggedIn = user != null,
                            currentUser = user
                        )
                    }
                }
            }
        }
    }

    /* ------------------------------ Form edits ------------------------------ */

    fun onNameChange(value: String) = _loginForm.update { it.copy(name = value) }

    fun onRoleChange(role: UserRole) = _loginForm.update { it.copy(role = role) }

    fun onDepartmentChange(value: String) = _loginForm.update { it.copy(department = value) }

    fun onEmailChange(value: String) = _loginForm.update { it.copy(email = value) }

    fun onYearChange(value: String) = _loginForm.update { it.copy(year = value) }

    fun onSectionChange(value: String) = _loginForm.update { it.copy(section = value) }

    fun onRollNumberChange(value: String) = _loginForm.update { it.copy(rollNumber = value) }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    fun resetForm() = _loginForm.update { LoginFormState() }

    /* -------------------------------- Actions ------------------------------- */

    /** Validates the form, creates/refreshes the account and starts the session. */
    fun login() {
        val form = _loginForm.value

        val validationError = form.validationError()
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingIn = true, errorMessage = null) }
            runCatching {
                userRepository.login(
                    name = form.name,
                    role = form.role,
                    department = form.department,
                    email = form.email,
                    year = form.year,
                    section = form.section,
                    rollNumber = form.rollNumber
                )
            }.onSuccess { user ->
                // observeSession() picks this up and flips isLoggedIn.
                userPreferences.saveCurrentUserId(user.id)
                _uiState.update { it.copy(isLoggingIn = false, isLoggedIn = true, currentUser = user) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        errorMessage = throwable.message ?: "Could not sign in. Please try again."
                    )
                }
            }
        }
    }

    /** Ends the session; the NavGraph returns to the Login screen automatically. */
    fun logout() {
        userPreferences.saveCurrentUserId(null)
        resetForm()
        _uiState.update { it.copy(isLoggedIn = false, currentUser = null) }
    }

    /* -------------------------------- Profile ------------------------------- */

    fun updateProfile(
        name: String,
        department: String,
        year: String,
        section: String,
        rollNumber: String,
        profileImageUri: String?
    ) {
        val current = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            userRepository.updateProfile(
                current.copy(
                    name = name.trim(),
                    department = department.trim(),
                    year = year.trim(),
                    section = section.trim(),
                    rollNumber = rollNumber.trim(),
                    profileImageUri = profileImageUri
                )
            )
        }
    }

    /**
     * Stores a persistent copy of the picked photo in app-private storage, then points the
     * profile at it. Passing null removes the photo and deletes the old file.
     */
    fun updateProfileImage(uri: String?) {
        val current = _uiState.value.currentUser ?: return

        viewModelScope.launch {
            val previous = current.profileImageUri

            if (uri == null) {
                userRepository.updateProfileImage(current.id, null)
                attachmentStore.delete(previous)
                return@launch
            }

            val persisted = attachmentStore.persist(
                uri = uri.toUri(),
                displayName = "profile-${current.id}.jpg",
                type = AttachmentType.IMAGE
            )

            if (persisted != null) {
                userRepository.updateProfileImage(current.id, persisted.uri)
                attachmentStore.delete(previous)
            } else {
                _uiState.update {
                    it.copy(errorMessage = "Could not save that photo. Please try another one.")
                }
            }
        }
    }

    /** Removes the profile photo; the initials placeholder takes over again. */
    fun removeProfileImage() = updateProfileImage(null)
}
