package com.doubtbridge.app.data.local

import androidx.room.TypeConverter
import com.doubtbridge.app.data.local.entity.AttachmentType
import com.doubtbridge.app.data.local.entity.DocumentCategory
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.data.local.entity.UserRole

/**
 * Enum <-> String conversion for Room.
 * Values are stored as the enum [Enum.name] so SQL filters like
 * `WHERE status = 'OPEN'` keep working and stay readable in the DB.
 */
class Converters {

    /* ----------------------------- UserRole ----------------------------- */
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String?): UserRole = UserRole.fromName(value)

    /* --------------------------- QueryPriority -------------------------- */
    @TypeConverter
    fun fromQueryPriority(value: QueryPriority): String = value.name

    @TypeConverter
    fun toQueryPriority(value: String?): QueryPriority = QueryPriority.fromName(value)

    /* ---------------------------- DoubtStatus --------------------------- */
    @TypeConverter
    fun fromDoubtStatus(value: DoubtStatus): String = value.name

    @TypeConverter
    fun toDoubtStatus(value: String?): DoubtStatus = DoubtStatus.fromName(value)

    /* -------------------------- AttachmentType -------------------------- */
    @TypeConverter
    fun fromAttachmentType(value: AttachmentType): String = value.name

    @TypeConverter
    fun toAttachmentType(value: String?): AttachmentType =
        AttachmentType.entries.firstOrNull { it.name == value } ?: AttachmentType.NONE

    /* ------------------------- DocumentCategory ------------------------- */
    @TypeConverter
    fun fromDocumentCategory(value: DocumentCategory): String = value.name

    @TypeConverter
    fun toDocumentCategory(value: String?): DocumentCategory = DocumentCategory.fromName(value)
}
