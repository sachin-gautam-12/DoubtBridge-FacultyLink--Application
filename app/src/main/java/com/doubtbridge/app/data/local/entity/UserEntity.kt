package com.doubtbridge.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A DoubtBridge account: student, teacher, HOD or HOS.
 *
 * The record created on the Login screen is stored here too, which makes the current user
 * observable through a Flow like any other user.
 */
@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"]),
        Index(value = ["role"])
    ]
)
data class UserEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "role")
    val role: UserRole,

    @ColumnInfo(name = "department")
    val department: String = "",

    @ColumnInfo(name = "email")
    val email: String = "",

    /** Faculty cabin, e.g. "Block 32 - Room 210". */
    @ColumnInfo(name = "cabinNo")
    val cabinNo: String = "",

    /** Faculty availability, e.g. "10:00 AM - 04:00 PM". */
    @ColumnInfo(name = "timing")
    val timing: String = "",

    /** Student study year, e.g. "2nd Year". */
    @ColumnInfo(name = "year")
    val year: String = "",

    /** Student class / section, e.g. "CSE-2A". */
    @ColumnInfo(name = "section")
    val section: String = "",

    /** University registration number (students). */
    @ColumnInfo(name = "rollNumber")
    val rollNumber: String = "",

    /** Local or remote URI of the profile picture (nullable). */
    @ColumnInfo(name = "profileImageUri")
    val profileImageUri: String? = null,

    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis()
) {
    /** "AP" style initials used when no profile image is available. */
    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "U" }

    /** What to show as the user's identity line. */
    val identity: String
        get() = when {
            rollNumber.isNotBlank() -> rollNumber
            email.isNotBlank() -> email
            else -> role.displayName
        }
}
