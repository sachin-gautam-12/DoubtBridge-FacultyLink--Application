package com.doubtbridge.app.data.repository

import com.doubtbridge.app.data.local.SeedData
import com.doubtbridge.app.data.local.dao.UserDao
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Single entry point for user data. ViewModels never touch the DAO directly.
 */
class UserRepository(private val userDao: UserDao) {

    /* ------------------------------- Reads ------------------------------- */

    fun observeUser(userId: String): Flow<UserEntity?> = userDao.observeUser(userId)

    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()

    /** Everyone a student can chat with: Faculty, HOD and HOS. */
    fun observeFaculty(): Flow<List<UserEntity>> = userDao.observeFaculty()

    fun observeUsersByRole(role: UserRole): Flow<List<UserEntity>> = userDao.observeUsersByRole(role)

    suspend fun getUserById(userId: String): UserEntity? = userDao.getUserById(userId)

    suspend fun getUserByEmail(email: String): UserEntity? = userDao.getUserByEmail(email.trim().lowercase())

    suspend fun facultyCount(): Int = userDao.facultyCount()

    /* ------------------------------ Writes ------------------------------- */

    /**
     * Creates (or refreshes) the account behind the Login screen and returns it.
     *
     * The id is deterministic: if the email already exists in the database (for example a seeded
     * faculty member) that exact record is reused and only the editable fields are refreshed.
     */
    suspend fun login(
        name: String,
        role: UserRole,
        department: String,
        email: String,
        year: String = "",
        section: String = "",
        rollNumber: String = ""
    ): UserEntity {
        val cleanEmail = email.trim().lowercase()
        val existing = if (cleanEmail.isNotBlank()) userDao.getUserByEmail(cleanEmail) else null
        val id = existing?.id ?: generateUserId(cleanEmail, role)

        val resolvedRollNumber = rollNumber.trim().ifBlank {
            existing?.rollNumber?.takeIf { it.isNotBlank() }
                ?: if (role == UserRole.STUDENT) generateRollNumber(id) else ""
        }

        val user = UserEntity(
            id = id,
            name = name.trim(),
            role = role,
            department = department.trim(),
            email = cleanEmail,
            cabinNo = existing?.cabinNo.orEmpty(),
            timing = existing?.timing.orEmpty(),
            year = year.trim().ifBlank { existing?.year.orEmpty() },
            section = section.trim().ifBlank { existing?.section.orEmpty() },
            rollNumber = resolvedRollNumber,
            profileImageUri = existing?.profileImageUri,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )

        userDao.upsertUser(user)
        return user
    }

    suspend fun updateProfile(user: UserEntity) = userDao.updateUser(user)

    suspend fun updateProfileImage(userId: String, uri: String?) {
        val current = userDao.getUserById(userId) ?: return
        userDao.updateUser(current.copy(profileImageUri = uri))
    }

    suspend fun upsert(user: UserEntity) = userDao.upsertUser(user)

    suspend fun deleteUser(userId: String) = userDao.deleteUserById(userId)

    /** Safety net: makes sure the faculty directory exists before the first chat. */
    suspend fun seedFacultyIfEmpty() {
        if (userDao.facultyCount() == 0) {
            userDao.upsertUsers(SeedData.faculty)
        }
    }

    /* ------------------------------ Helpers ------------------------------ */

    private fun generateUserId(email: String, role: UserRole): String =
        if (email.isNotBlank()) {
            "user-" + email.replace(Regex("[^a-z0-9]+"), "-")
        } else {
            "user-${role.name.lowercase()}-" + UUID.randomUUID().toString().take(8)
        }

    private fun generateRollNumber(userId: String): String =
        "DB" + (10000L + (userId.hashCode().toLong() and 0x7FFFFFFFL) % 90000L).toString()
}
