package com.doubtbridge.app.data.repository

import com.doubtbridge.app.data.local.dao.DocumentDao
import com.doubtbridge.app.data.local.entity.DocumentCategory
import com.doubtbridge.app.data.local.entity.DocumentEntity
import kotlinx.coroutines.flow.Flow

/**
 * CRUD for the "My Documents" tab (Teacher details, course details, HOD cabin, timings...).
 */
class DocumentRepository(private val documentDao: DocumentDao) {

    fun observeDocuments(studentId: String): Flow<List<DocumentEntity>> =
        documentDao.observeDocumentsForStudent(studentId)

    fun observeAllDocuments(): Flow<List<DocumentEntity>> = documentDao.observeAllDocuments()

    suspend fun getDocument(documentId: Long): DocumentEntity? =
        documentDao.getDocumentById(documentId)

    suspend fun addDocument(
        studentId: String,
        title: String,
        content: String,
        category: DocumentCategory
    ): Long = documentDao.insertDocument(
        DocumentEntity(
            studentId = studentId,
            title = title.trim(),
            content = content.trim(),
            category = category
        )
    )

    suspend fun updateDocument(document: DocumentEntity) =
        documentDao.updateDocument(document.copy(updatedAt = System.currentTimeMillis()))

    suspend fun saveDocument(
        documentId: Long?,
        studentId: String,
        title: String,
        content: String,
        category: DocumentCategory
    ) {
        if (documentId == null || documentId == 0L) {
            addDocument(studentId, title, content, category)
        } else {
            val existing = documentDao.getDocumentById(documentId)
            if (existing == null) {
                addDocument(studentId, title, content, category)
            } else {
                updateDocument(
                    existing.copy(
                        title = title.trim(),
                        content = content.trim(),
                        category = category
                    )
                )
            }
        }
    }

    suspend fun deleteDocument(documentId: Long) = documentDao.deleteDocumentById(documentId)

    suspend fun deleteAllForStudent(studentId: String) =
        documentDao.deleteDocumentsForStudent(studentId)
}
