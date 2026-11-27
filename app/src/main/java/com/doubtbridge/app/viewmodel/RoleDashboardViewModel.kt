package com.doubtbridge.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.preferences.UserPreferences
import com.doubtbridge.app.data.repository.DoubtRepository
import com.doubtbridge.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A pending join request shown to the HOS. */
data class JoinRequest(
    val id: String,
    val name: String,
    val requestedRole: String,
    val department: String,
    val email: String
)

/** Teacher performance row shown to the HOD. */
data class TeacherPerformance(
    val name: String,
    val subject: String,
    val resolved: Int,
    val avgResponseMinutes: Int
)

/** Department resolution rate shown to the HOS. */
data class DepartmentResolution(
    val department: String,
    val resolved: Int,
    val total: Int
) {
    val percent: Int get() = if (total == 0) 0 else (resolved * 100) / total
}

/**
 * Shared state for the three role dashboards.
 *
 * Operational data (resolve) is real and writes to Room; the analytics/join-request rows are
 * seeded demo data suitable for the college project report.
 */
data class RoleDashboardUiState(
    val joinRequests: List<JoinRequest> = demoJoinRequests,
    val teacherPerformance: List<TeacherPerformance> = demoTeacherPerformance,
    val escalatedDoubts: List<DoubtEntity> = demoEscalated,
    val departmentResolution: List<DepartmentResolution> = demoResolution,
    val managedUsers: List<JoinRequest> = demoManagedUsers,
    val totalStudents: Int = 0,
    val totalFaculty: Int = 0,
    val message: String? = null
) {
    val resolutionRate: Int
        get() {
            val resolved = departmentResolution.sumOf { it.resolved }
            val total = departmentResolution.sumOf { it.total }
            return if (total == 0) 0 else (resolved * 100) / total
        }

    companion object {
        val demoJoinRequests = listOf(
            JoinRequest("j1", "Riya Sharma", "Student", "CSE", "riya@lpu.com"),
            JoinRequest("j2", "Karan Patel", "Student", "ECE", "karan@lpu.com"),
            JoinRequest("j3", "Dr. Sonia Bansal", "Faculty", "CSE", "sonia@lpu.com")
        )

        val demoTeacherPerformance = listOf(
            TeacherPerformance("Prof. Manish Kumar", "DBMS", 42, 18),
            TeacherPerformance("Dr. Neha Gupta", "Operating Systems", 35, 24),
            TeacherPerformance("Prof. Arjun Mehta", "Computer Networks", 28, 31),
            TeacherPerformance("Dr. Priya Nair", "Algorithms", 51, 15)
        )

        val demoEscalated = listOf(
            DoubtEntity(
                id = 901,
                conversationId = "esc-1",
                studentId = "u-rohit",
                studentName = "Rohit Verma",
                teacherId = "faculty-teacher-01",
                teacherName = "Prof. Manish Kumar",
                senderId = "u-rohit",
                senderName = "Rohit Verma",
                message = "Sir, I have asked twice about the 3NF example and still need help before the exam.",
                priority = com.doubtbridge.app.data.local.entity.QueryPriority.HIGH
            ),
            DoubtEntity(
                id = 902,
                conversationId = "esc-2",
                studentId = "u-meera",
                studentName = "Meera Joshi",
                teacherId = "faculty-teacher-02",
                teacherName = "Dr. Neha Gupta",
                senderId = "u-meera",
                senderName = "Meera Joshi",
                message = "Lab record format is still unclear after two replies.",
                priority = com.doubtbridge.app.data.local.entity.QueryPriority.MEDIUM
            )
        )

        val demoResolution = listOf(
            DepartmentResolution("CSE", 312, 360),
            DepartmentResolution("ECE", 198, 240),
            DepartmentResolution("Mechanical", 141, 190),
            DepartmentResolution("Management", 122, 150)
        )

        val demoManagedUsers = listOf(
            JoinRequest("faculty-hod-01", "Dr. Anita Sharma", "HOD", "CSE", "anita@lpu.com"),
            JoinRequest("faculty-teacher-01", "Prof. Manish Kumar", "Faculty", "CSE", "manish@lpu.com"),
            JoinRequest("faculty-teacher-02", "Dr. Neha Gupta", "Faculty", "ECE", "neha@lpu.com")
        )
    }
}

/**
 * Backs the Faculty / HOD / HOS dashboards.
 */
class RoleDashboardViewModel(
    private val doubtRepository: DoubtRepository,
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoleDashboardUiState())
    val uiState: StateFlow<RoleDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.observeAllUsers().collect { users ->
                _uiState.update {
                    it.copy(
                        totalStudents = users.count { user -> user.role == com.doubtbridge.app.data.local.entity.UserRole.STUDENT },
                        totalFaculty = users.count { user -> user.role.isFaculty }
                    )
                }
            }
        }
    }

    /** Faculty action: resolves the whole doubt thread from the priority queue. */
    fun resolveThread(studentId: String) {
        val teacherId = userPreferences.currentUserId.value ?: return
        viewModelScope.launch {
            runCatching { doubtRepository.resolveStudentThread(studentId, teacherId) }
                .onSuccess { _uiState.update { it.copy(message = "Doubt marked as resolved") } }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(message = throwable.message ?: "Could not resolve the doubt")
                    }
                }
        }
    }

    /** HOS: approve a join request (mock in-memory flow for the demo). */
    fun approveJoin(request: JoinRequest) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    joinRequests = it.joinRequests.filterNot { r -> r.id == request.id },
                    managedUsers = it.managedUsers + request,
                    message = "${request.name} approved"
                )
            }
        }
    }

    /** HOS: reject a join request. */
    fun rejectJoin(request: JoinRequest) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    joinRequests = it.joinRequests.filterNot { r -> r.id == request.id },
                    message = "${request.name} rejected"
                )
            }
        }
    }

    /** HOS: remove a managed user (demo list only). */
    fun removeUser(request: JoinRequest) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    managedUsers = it.managedUsers.filterNot { u -> u.id == request.id },
                    message = "${request.name} removed"
                )
            }
        }
    }

    /** HOS: add a new HOD/Teacher to the demo list. */
    fun addUser(name: String, role: String, department: String) {
        if (name.isBlank()) {
            _uiState.update { it.copy(message = "Enter a name first") }
            return
        }
        viewModelScope.launch {
            val request = JoinRequest(
                id = "new-${System.currentTimeMillis()}",
                name = name.trim(),
                requestedRole = role,
                department = department.trim().ifBlank { "CSE" },
                email = ""
            )
            _uiState.update {
                it.copy(managedUsers = it.managedUsers + request, message = "${request.name} added")
            }
        }
    }

    fun consumeMessage() = _uiState.update { it.copy(message = null) }
}
