package dev.ide.android

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import dev.ide.core.services.PublicExports
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

/**
 * Writes release builds and keystore backups under the public Download folder (`Download/<folder>/<file>`).
 * Android 10+ goes through MediaStore, which needs no storage permission for files this app creates; older
 * releases write the folder directly.
 */
internal class AndroidPublicExports(private val context: Context) : PublicExports.Sink {

    override fun save(folder: String, fileName: String, source: Path): String? =
        if (Build.VERSION.SDK_INT >= 29) saveMediaStore(folder, fileName, source) else saveLegacy(folder, fileName, source)

    private fun saveMediaStore(folder: String, fileName: String, source: Path): String? {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val relative = "${Environment.DIRECTORY_DOWNLOADS}/$folder/"
        // Replace our earlier copy of the same file rather than letting MediaStore add "name (1).apk".
        val existing = resolver.query(
            collection, arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
            arrayOf(fileName, relative), null,
        )?.use { c -> if (c.moveToFirst()) android.content.ContentUris.withAppendedId(collection, c.getLong(0)) else null }
        val uri = existing ?: resolver.insert(
            collection,
            ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
                put(MediaStore.MediaColumns.RELATIVE_PATH, relative)
            },
        ) ?: return null
        resolver.openOutputStream(uri, "wt")?.use { out -> Files.newInputStream(source).use { it.copyTo(out) } } ?: return null
        return "Download/$folder/$fileName"
    }

    @Suppress("DEPRECATION")
    private fun saveLegacy(folder: String, fileName: String, source: Path): String? {
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), folder)
        if (!dir.isDirectory && !dir.mkdirs()) return null
        Files.copy(source, File(dir, fileName).toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING)
        return "Download/$folder/$fileName"
    }
}
