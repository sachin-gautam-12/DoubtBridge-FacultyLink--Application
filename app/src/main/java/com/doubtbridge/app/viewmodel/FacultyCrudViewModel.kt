package com.doubtbridge.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/** One faculty row as shown by the CRUD screen. */
data class FacultyUiModel(
    val id: String,
    val name: String,
    val role: String,
    val department: String,
    val cabinNo: String,
    val timing: String,
    val email: String = ""
)

/** State of the Faculty Details CRUD screen. */
data class FacultyCrudUiState(
    val faculty: List<FacultyUiModel> = emptyList(),
    val editing: FacultyUiModel? = null,
    val formName: String = "",
    val formDepartment: String = "",
    val formCabin: String = "",
    val formTiming: String = "",
    val isSaving: Boolean = false,
    val message: String? = null
) {
    val canSave: Boolean
        get() = formName.isNotBlank() && formCabin.isNotBlank() && formTiming.isNotBlank()
}

/**
 * Backs the Faculty Details CRUD screen. Reads from the seeded faculty directory in Room and
 * supports create / update / delete of Name, Cabin and Timing.
 */
class FacultyCrudViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacultyCrudUiState())
    val uiState: StateFlow<FacultyCrudUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.observeFaculty().collect { list ->
                _uiState.update {
                    it.copy(
                        faculty = list.map { user ->
                            FacultyUiModel(
                                id = user.id,
                                name = user.name,
                                role = user.role.displayName,
                                department = user.department,
                                cabinNo = user.cabinNo,
                                timing = user.timing,
                                email = user.email
                            )
                        }
                    )
                }
            }
        }
    }

    fun startAdd() = _uiState.update {
        it.copy(
            editing = FacultyUiModel("", "", "Faculty", "Computer Science & Engineering", "", ""),
            formName = "",
            formDepartment = "Computer Science & Engineering",
            formCabin = "",
            formTiming = "",
            message = null
        )
    }

    fun startEdit(item: FacultyUiModel) = _uiState.update {
        it.copy(
            editing = item,
            formName = item.name,
            formDepartment = item.department,
            formCabin = item.cabinNo,
            formTiming = item.timing,
            message = null
        )
    }

    fun cancelEdit() = _uiState.update {
        it.copy(
            editing = null,
            formName = "",
            formDepartment = "",
            formCabin = "",
            formTiming = ""
        )
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(formName = value) }

    fun onDepartmentChange(value: String) = _uiState.update { it.copy(formDepartment = value) }

    fun onCabinChange(value: String) = _uiState.update { it.copy(formCabin = value) }

    fun onTimingChange(value: String) = _uiState.update { it.copy(formTiming = value) }

    /** Inserts a new faculty member or updates the one being edited. */
    fun save() {
        val state = _uiState.value
        if (!state.canSave) {
            _uiState.update { it.copy(message = "Name, cabin and timing are required") }
            return
        }

        val isNew = state.editing?.id.isNullOrBlank()

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            runCatching {
                val id = if (isNew) {
                    "faculty-" + UUID.randomUUID().toString().take(8)
                } else {
                    state.editing!!.id
                }
                val role = when (state.editing?.role) {
                    "HOD" -> UserRole.HOD
                    "HOS (Admin)" -> UserRole.HOS
                    else -> UserRole.TEACHER
                }

                userRepository.upsert(
                    UserEntity(
                        id = id,
                        name = state.formName.trim(),
                        role = role,
                        department = state.formDepartment.trim(),
                        email = state.editing?.email.orEmpty(),
                        cabinNo = state.formCabin.trim(),
                        timing = state.formTiming.trim()
                    )
                )
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        editing = null,
                        formName = "",
                        formCabin = "",
                        formTiming = "",
                        message = if (isNew) "Faculty member added" else "Faculty details updated"
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(isSaving = false, message = throwable.message ?: "Could not save faculty details")
                }
            }
        }
    }

    fun delete(item: FacultyUiModel) {
        viewModelScope.launch {
            runCatching { userRepository.deleteUser(item.id) }
                .onSuccess { _uiState.update { it.copy(message = "${item.name} removed") } }
                .onFailure { throwable ->
                    _uiState.update { it.copy(message = throwable.message ?: "Could not delete faculty member") }
                }
        }
    }

    fun consumeMessage() = _uiState.update { it.copy(message = null) }
}