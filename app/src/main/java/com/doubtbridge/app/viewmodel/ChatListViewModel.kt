package com.doubtbridge.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.preferences.UserPreferences
import com.doubtbridge.app.data.repository.DoubtRepository
import com.doubtbridge.app.data.repository.UserRepository
import com.doubtbridge.app.domain.model.ChatThreadSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State of the "Query" tab (chat list).
 */
data class ChatListUiState(
    val isLoading: Boolean = true,
    val currentUser: UserEntity? = null,
    val isFaculty: Boolean = false,
    /** Students: every faculty member they can talk to. */
    val faculty: List<UserEntity> = emptyList(),
    /** Faculty: one entry per student thread, newest first. */
    val threads: List<ChatThreadSummary> = emptyList(),
    /** Faculty dashboard: pending (OPEN) doubts, most urgent first. */
    val pendingDoubts: List<DoubtEntity> = emptyList(),
    val unreadCount: Int = 0,
    val searchQuery: String = ""
) {
    /** Faculty list filtered by the search box. */
    val visibleFaculty: List<UserEntity>
        get() = if (searchQuery.isBlank()) faculty else faculty.filter { user ->
            user.name.contains(searchQuery, ignoreCase = true) ||
                user.department.contains(searchQuery, ignoreCase = true) ||
                user.cabinNo.contains(searchQuery, ignoreCase = true)
        }

    /** Thread list filtered by the search box. */
    val visibleThreads: List<ChatThreadSummary>
        get() = if (searchQuery.isBlank()) threads else threads.filter { thread ->
            thread.partnerName.contains(searchQuery, ignoreCase = true) ||
                thread.lastMessage.contains(searchQuery, ignoreCase = true)
        }

    val pendingCount: Int get() = pendingDoubts.size
}

/**
 * Feeds the Query tab and the teacher dashboard: the faculty directory, the chat threads, unread
 * counters and the prioritised pending-doubt list.
 */
class ChatListViewModel(
    private val doubtRepository: DoubtRepository,
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatListUiState())
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            userPreferences.currentUserId.collectLatest { userId ->
                if (userId == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = null,
                            threads = emptyList(),
                            pendingDoubts = emptyList(),
                            unreadCount = 0
                        )
                    }
                    return@collectLatest
                }

                combine(
                    userRepository.observeUser(userId),
                    userRepository.observeFaculty(),
                    doubtRepository.observeDoubtsForTeacher(userId),
                    doubtRepository.observeDoubtsForStudent(userId),
                    _searchQuery
                ) { user, faculty, asTeacher, asStudent, query ->
                    val isFaculty = user?.role?.isFaculty == true
                    val relevantDoubts = if (isFaculty) asTeacher else asStudent

                    ChatListUiState(
                        isLoading = false,
                        currentUser = user,
                        isFaculty = isFaculty,
                        faculty = faculty,
                        threads = buildThreads(relevantDoubts, userId),
                        pendingDoubts = asTeacher
                            .filter { it.status.isPending }
                            .groupBy { it.conversationId }
                            .mapNotNull { (_, messages) ->
                                messages.maxByOrNull { it.timestamp }
                            }
                            .sortedWith(
                                compareBy({ it.priority.weight }, { -it.timestamp })
                            ),
                        unreadCount = relevantDoubts.count { !it.isRead && it.senderId != userId },
                        searchQuery = query
                    )
                }.collect { state -> _uiState.value = state }
            }
        }
    }

    fun onSearchQueryChange(value: String) {
        _searchQuery.value = value
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    /** Groups a flat message list into one summary per conversation, newest first. */
    private fun buildThreads(doubts: List<DoubtEntity>, currentUserId: String): List<ChatThreadSummary> =
        doubts.groupBy { it.conversationId }
            .mapNotNull { (conversationId, messages) ->
                val last = messages.maxByOrNull { it.timestamp } ?: return@mapNotNull null
                val partnerIsStudent = last.teacherId == currentUserId
                val partnerId = if (partnerIsStudent) last.studentId else last.teacherId
                val partnerName = if (partnerIsStudent) last.studentName else last.teacherName

                ChatThreadSummary(
                    conversationId = conversationId,
                    partnerId = partnerId,
                    partnerName = partnerName.ifBlank { "DoubtBridge user" },
                    lastMessage = last.message.ifBlank {
                        last.attachmentType.displayName.ifBlank { "Attachment" }
                    },
                    lastTimestamp = last.timestamp,
                    unreadCount = messages.count { !it.isRead && it.senderId != currentUserId },
                    priority = last.priority,
                    status = last.status
                )
            }
            .sortedByDescending { it.lastTimestamp }
}
