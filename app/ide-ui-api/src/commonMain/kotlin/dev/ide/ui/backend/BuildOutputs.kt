package dev.ide.ui.backend

/** A finished build artifact (APK or AAB) in a module's build output, for the editor's Download list. */
data class UiBuildOutput(
    val path: String,
    val fileName: String,
    val module: String,
    val variant: String,
    /** "APK" or "AAB". */
    val kind: String,
    val sizeBytes: Long,
    val modifiedEpochMs: Long,
)
