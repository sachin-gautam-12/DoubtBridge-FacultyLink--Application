package com.doubtbridge.app.data.files

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.doubtbridge.app.data.local.entity.AttachmentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Copies picked content into app-private storage so attachments survive reboots, app updates
 * and permission revocation. The returned `file://` URI is what gets stored in Room.
 *
 * `takePersistableUriPermission` is requested as well (it works for ACTION_OPEN_DOCUMENT
 * results), but the private copy is the actual guarantee - the Photo Picker does not offer
 * persistable grants.
 */
class AttachmentStore(private val context: Context) {

    private val directory: File
        get() = File(context.filesDir, ATTACHMENT_DIR).apply { if (!exists()) mkdirs() }

    suspend fun persist(
        uri: Uri,
        displayName: String?,
        type: AttachmentType
    ): PersistedAttachment? = withContext(Dispatchers.IO) {
        try {
            // Best-effort: valid for OpenDocument URIs, throws (and is ignored) for the photo picker.
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            val extension = extensionFor(uri, displayName, type)
            val target = File(
                directory,
                "att-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}.$extension"
            )

            val stream = context.contentResolver.openInputStream(uri) ?: return@withContext null

            stream.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }

            if (!target.exists() || target.length() == 0L) {
                target.delete()
                return@withContext null
            }

            PersistedAttachment(
                uri = target.toUri().toString(),
                name = displayName?.takeIf { it.isNotBlank() } ?: target.name,
                sizeBytes = target.length()
            )
        } catch (throwable: Throwable) {
            null
        }
    }

    /** Deletes one stored file (only if it lives inside our private attachment folder). */
    fun delete(uri: String?) {
        if (uri.isNullOrBlank()) return
        runCatching {
            val parsed = uri.toUri()
            if (parsed.scheme != "file") return
            val path = parsed.path ?: return
            val file = File(path)
            if (file.parentFile?.name == ATTACHMENT_DIR) file.delete()
        }
    }

    fun deleteAll(uris: Collection<String>) {
        uris.forEach { delete(it) }
    }

    /** Removes every attachment of this app (used by "Clear chat history"). */
    fun clear() {
        runCatching { directory.listFiles()?.forEach { it.delete() } }
    }

    private fun extensionFor(uri: Uri, displayName: String?, type: AttachmentType): String {
        val fromName = displayName
            ?.substringAfterLast('.', "")
            ?.lowercase()
            ?.takeIf { it.length in 1..5 && it.all(Char::isLetterOrDigit) }
        if (fromName != null) return fromName

        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        return when {
            mime == "application/pdf" -> "pdf"
            mime?.startsWith("image/") == true -> mime.substringAfter('/').substringBefore('+')
            type == AttachmentType.PDF -> "pdf"
            else -> "img"
        }
    }

    companion object {
        private const val ATTACHMENT_DIR = "attachments"
    }
}

/** Result of [AttachmentStore.persist]. */
data class PersistedAttachment(
    val uri: String,
    val name: String,
    val sizeBytes: Long
)