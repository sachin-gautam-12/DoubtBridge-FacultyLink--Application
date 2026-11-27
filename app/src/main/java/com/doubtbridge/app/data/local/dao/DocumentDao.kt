package com.doubtbridge.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.doubtbridge.app.data.local.entity.DocumentEntity
import kotlinx.coroutines.flow.Flow

/**
 * CRUD for the student's own university documents.
 */
@Dao
interface DocumentDao {

    @Insert
    suspend fun insertDocument(document: DocumentEntity): Long

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("SELECT * FROM documents WHERE studentId = :studentId ORDER BY updatedAt DESC")
    fun observeDocumentsForStudent(studentId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents ORDER BY updatedAt DESC")
    fun observeAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :documentId LIMIT 1")
    suspend fun getDocumentById(documentId: Long): DocumentEntity?

    @Query("DELETE FROM documents WHERE id = :documentId")
    suspend fun deleteDocumentById(documentId: Long)

    /** Delete-account support: removes all documents owned by a user. */
    @Query("DELETE FROM documents WHERE studentId = :studentId")
    suspend fun deleteDocumentsForStudent(studentId: String)
}
