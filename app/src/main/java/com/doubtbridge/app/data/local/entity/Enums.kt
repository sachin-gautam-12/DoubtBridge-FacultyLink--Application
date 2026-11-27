package com.doubtbridge.app.data.local.entity

/**
 * The four roles supported by DoubtBridge.
 * Stored in Room by [name] through the type converters.
 */
enum class UserRole(val displayName: String) {
    STUDENT("Student"),
    TEACHER("Faculty"),
    HOD("HOD"),
    HOS("HOS (Admin)");

    /** True for every non-student role (teachers, HOD, HOS can answer doubts). */
    val isFaculty: Boolean
        get() = this != STUDENT

    companion object {
        /** Safe lookup used by the login form / database converters. */
        fun fromName(value: String?): UserRole =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: STUDENT
    }
}

/**
 * Urgency badge shown on a teacher's pending-query list.
 */
enum class QueryPriority(val displayName: String, val weight: Int) {
    HIGH("High", 0),
    MEDIUM("Medium", 1),
    LOW("Low", 2);

    companion object {
        fun fromName(value: String?): QueryPriority =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

/**
 * Lifecycle of a student doubt inside a conversation.
 */
enum class DoubtStatus(val displayName: String) {
    OPEN("Pending"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    /** Still needs attention - shows up in the faculty priority queue. */
    val isPending: Boolean get() = this == OPEN || this == IN_PROGRESS

    /** No further action needed. */
    val isResolved: Boolean get() = this == RESOLVED || this == CLOSED

    companion object {
        fun fromName(value: String?): DoubtStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OPEN
    }
}

/**
 * What (if anything) is attached to a chat message.
 */
enum class AttachmentType(val displayName: String) {
    NONE(""),
    IMAGE("Image"),
    PDF("PDF");

    val hasAttachment: Boolean
        get() = this != NONE
}

/**
 * Categories for the "My Documents" tab (create / edit / delete university documents).
 */
enum class DocumentCategory(val displayName: String) {
    TEACHER_DETAILS("Teacher Details"),
    COURSE_DETAILS("Course Details"),
    HOD_CABIN("HOD Cabin"),
    TIMINGS("Timings"),
    EXAM("Exam"),
    OTHER("Other");

    companion object {
        fun fromName(value: String?): DocumentCategory =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OTHER
    }
}
