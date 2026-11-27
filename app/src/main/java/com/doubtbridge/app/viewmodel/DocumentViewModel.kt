package com.doubtbridge.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doubtbridge.app.data.local.entity.DocumentCategory
import com.doubtbridge.app.data.local.entity.DocumentEntity
import com.doubtbridge.app.data.preferences.UserPreferences
import com.doubtbridge.app.data.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State of the create/edit sheet.
 */
data class DocumentFormState(
    val documentId: Long? = null,
    val title: String = "",
    val content: String = "",
    val category: DocumentCategory = DocumentCategory.OTHER,
    val isEditing: Boolean = false
) {
    val canSave: Boolean get() = title.isNotBlank() && content.isNotBlank()
}

/**
 * State of the "My Documents" tab.
 */
data class DocumentUiState(
    val isLoading: Boolean = true,
    val documents: List<DocumentEntity> = emptyList(),
    val showEditor: Boolean = false,
    val isSaving: Boolean = false,
    val form: DocumentFormState = DocumentFormState(),
    val message: String? = null
) {
    val isEmpty: Boolean get() = documents.isEmpty() && !isLoading

    fun documentsIn(category: DocumentCategory): List<DocumentEntity> =
        documents.filter { it.category == category }
}

/**
 * Create / edit / delete the student's university documents, streamed from Room.
 */
class DocumentViewModel(
    private val documentRepository: DocumentRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentUiState())
    val uiState: StateFlow<DocumentUiState> = _uiState.asStateFlow()

    init {
        observeDocuments()
    }

    private fun observeDocuments() {
        viewModelScope.launch {
            userPreferences.currentUserId.collectLatest { userId ->
                if (userId == null) {
                    _uiState.update { it.copy(isLoading = false, documents = emptyList()) }
                    return@collectLatest
                }
                documentRepository.observeDocuments(userId).collect { documents ->
                    _uiState.update { it.copy(isLoading = false, documents = documents) }
                }
            }
        }
    }

    /* ------------------------------- Editor -------------------------------- */

    fun startCreate() = _uiState.update {
        it.copy(showEditor = true, form = DocumentFormState())
    }

    fun startEdit(document: DocumentEntity) = _uiState.update {
        it.copy(
            showEditor = true,
            form = DocumentFormState(
                documentId = document.id,
                title = document.title,
                content = document.content,
                category = document.category,
                isEditing = true
            )
        )
    }

    fun dismissEditor() = _uiState.update {
        it.copy(showEditor = false, form = DocumentFormState())
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(form = it.form.copy(title = value)) }

    fun onContentChange(value: String) = _uiState.update { it.copy(form = it.form.copy(content = value)) }

    fun onCategoryChange(category: DocumentCategory) =
        _uiState.update { it.copy(form = it.form.copy(category = category)) }

    /** Inserts a new document or updates the one being edited. */
    fun saveDocument() {
        val state = _uiState.value
        val userId = userPreferences.currentUserId.value
        if (userId == null) {
            _uiState.update { it.copy(message = "You need to be signed in to save documents") }
            return
        }
        if (!state.form.canSave) {
            _uiState.update { it.copy(message = "Title and content are required") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            runCatching {
                documentRepository.saveDocument(
                    documentId = state.form.documentId,
                    studentId = userId,
                    title = state.form.title,
                    content = state.form.content,
                    category = state.form.category
                )
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        showEditor = false,
                        form = DocumentFormState(),
                        message = if (state.form.isEditing) "Document updated" else "Document saved"
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(isSaving = false, message = throwable.message ?: "Could not save the document")
                }
            }
        }
    }

    fun deleteDocument(document: DocumentEntity) {
        viewModelScope.launch {
            runCatching { documentRepository.deleteDocument(document.id) }
                .onSuccess { _uiState.update { it.copy(message = "“${document.title}” deleted") } }
                .onFailure { throwable ->
                    _uiState.update { it.copy(message = throwable.message ?: "Could not delete the document") }
                }
        }
    }

    fun consumeMessage() = _uiState.update { it.copy(message = null) }
}
