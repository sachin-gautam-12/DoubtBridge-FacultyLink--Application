package com.doubtbridge.app.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole

/**
 * Default data inserted the very first time the database file is created.
 *
 * It only seeds the faculty directory (teachers / HOD / HOS) so a student immediately has
 * someone to talk to. The signed-in user is inserted later by the Login flow.
 */
object SeedData {

    private const val INSERT_USER = """
        INSERT OR REPLACE INTO users
        (id, name, role, department, email, cabinNo, timing, year, section, rollNumber, profileImageUri, createdAt)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """

    val faculty: List<UserEntity> = listOf(
        UserEntity(
            id = "faculty-hos-01",
            name = "Dr. Rajesh Verma",
            role = UserRole.HOS,
            department = "Administration",
            email = "rajesh.verma@lpu.co.in",
            cabinNo = "Block 1 - Room 101",
            timing = "09:00 AM - 05:00 PM"
        ),
        UserEntity(
            id = "faculty-hod-01",
            name = "Dr. Anita Sharma",
            role = UserRole.HOD,
            department = "Computer Science & Engineering",
            email = "anita.sharma@lpu.co.in",
            cabinNo = "Block 32 - Room 204",
            timing = "09:30 AM - 04:30 PM"
        ),
        UserEntity(
            id = "faculty-teacher-01",
            name = "Prof. Manish Kumar",
            role = UserRole.TEACHER,
            department = "Computer Science & Engineering",
            email = "manish.kumar@lpu.co.in",
            cabinNo = "Block 32 - Room 210",
            timing = "10:00 AM - 04:00 PM"
        ),
        UserEntity(
            id = "faculty-teacher-02",
            name = "Dr. Neha Gupta",
            role = UserRole.TEACHER,
            department = "Computer Science & Engineering",
            email = "neha.gupta@lpu.co.in",
            cabinNo = "Block 34 - Room 118",
            timing = "09:00 AM - 03:00 PM"
        ),
        UserEntity(
            id = "faculty-teacher-03",
            name = "Prof. Arjun Mehta",
            role = UserRole.TEACHER,
            department = "Electronics & Communication",
            email = "arjun.mehta@lpu.co.in",
            cabinNo = "Block 36 - Room 305",
            timing = "11:00 AM - 05:00 PM"
        ),
        UserEntity(
            id = "faculty-teacher-04",
            name = "Dr. Priya Nair",
            role = UserRole.TEACHER,
            department = "Computer Science & Engineering",
            email = "priya.nair@lpu.co.in",
            cabinNo = "Block 32 - Room 116",
            timing = "10:30 AM - 04:30 PM"
        )
    )

    /** Executes the seed inserts on the freshly created database. */
    fun seed(db: SupportSQLiteDatabase) {
        faculty.forEach { user ->
            db.execSQL(
                INSERT_USER,
                arrayOf<Any?>(
                    user.id,
                    user.name,
                    user.role.name,
                    user.department,
                    user.email,
                    user.cabinNo,
                    user.timing,
                    user.year,
                    user.section,
                    user.rollNumber,
                    user.profileImageUri,
                    user.createdAt
                )
            )
        }
    }
}
