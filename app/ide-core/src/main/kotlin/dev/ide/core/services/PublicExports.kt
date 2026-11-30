package dev.ide.core.services

import java.nio.file.Path

/**
 * Copies finished artifacts (signed APK/AAB) and keystore backups to a folder the user can reach outside the app,
 * e.g. `Download/<app name>/`. The platform decides what "public" means: the Android app installs a [Sink]
 * that writes through MediaStore; where none is installed (desktop, tests) exporting does nothing.
 */
object PublicExports {
    fun interface Sink {
        /** Copy [source] to `<public folder>/[folder]/[fileName]`, replacing a same-named file. Returns the path
         *  to show the user, or null when it could not be written. */
        fun save(folder: String, fileName: String, source: Path): String?
    }

    @Volatile
    var sink: Sink? = null

    /** A folder name that is safe on every filesystem: letters, digits, dot, dash, underscore and spaces. */
    fun safeName(raw: String): String =
        raw.trim().replace(Regex("[^A-Za-z0-9._ -]"), "_").trim('.', ' ').ifEmpty { "app" }

    fun save(folder: String, fileName: String, source: Path): String? =
        runCatching { sink?.save(folder, fileName, source) }.getOrNull()
}
