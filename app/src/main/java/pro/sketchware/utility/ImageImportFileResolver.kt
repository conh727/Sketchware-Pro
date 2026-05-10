package pro.sketchware.utility

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale

object ImageImportFileResolver {

    @JvmStatic
    fun copyToCache(context: Context, uri: Uri?): String? {
        if (uri == null) {
            return null
        }

        val extension = extensionFromName(queryDisplayName(context, uri))
            .ifEmpty { extensionFromMimeType(context, uri) }
            .ifEmpty { ".png" }

        val imageImportDir = File(context.cacheDir, "image_import")
        if (!imageImportDir.exists() && !imageImportDir.mkdirs()) {
            return null
        }

        val output = try {
            File.createTempFile("image_", extension, imageImportDir)
        } catch (_: IOException) {
            return null
        }

        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(output).use { outputStream ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) {
                            break
                        }
                        outputStream.write(buffer, 0, read)
                    }
                }
            } ?: return null
            output.absolutePath
        } catch (_: IOException) {
            null
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex >= 0) cursor.getString(nameIndex) else null
                    } else {
                        null
                    }
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun extensionFromName(filename: String?): String {
        if (filename.isNullOrEmpty()) {
            return ""
        }

        val lowerName = filename.lowercase(Locale.ROOT)
        if (lowerName.endsWith(".9.png")) {
            return ".9.png"
        }

        val dotIndex = filename.lastIndexOf('.')
        if (dotIndex < 0 || dotIndex == filename.length - 1) {
            return ""
        }

        return when (val extension = filename.substring(dotIndex).lowercase(Locale.ROOT)) {
            ".png", ".jpg", ".jpeg", ".webp" -> extension
            else -> ""
        }
    }

    private fun extensionFromMimeType(context: Context, uri: Uri): String {
        return when (context.contentResolver.getType(uri)) {
            "image/jpeg" -> ".jpg"
            "image/webp" -> ".webp"
            else -> ".png"
        }
    }
}
