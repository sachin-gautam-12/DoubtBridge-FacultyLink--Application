package com.doubtbridge.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A university document owned by a student (Teacher details, cabin numbers, timings, ...).
 * Powers the "My Documents" tab where students create / edit / delete their own notes.
 */
@Entity(
    tableName = "documents",
    indices = [
        Index(value = ["studentId"]),
        Index(value = ["category"])
    ]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** Owner of the document (students in the current scope). */
    @ColumnInfo(name = "studentId")
    val studentId: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "content")
    val content: String = "",

    @ColumnInfo(name = "category")
    val category: DocumentCategory = DocumentCategory.OTHER,

    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis()
)
