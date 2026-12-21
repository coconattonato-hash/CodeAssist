package dev.ide.ui.theme.colors

import androidx.compose.ui.graphics.Color

/**
 * App themes that ship with the IDE. They go through the same [ContributedAppThemes] registry a plugin
 * uses, so each one shows up in Settings -> Appearance beside the accent presets.
 *
 * Besides Material role names, a theme may name three IDE surfaces the Material scheme has no role for:
 * `editorBackground`, `consoleBackground` and `glassTint`.
 */
object BuiltInAppThemes {
    const val GITHUB_ID = "ca.builtin.github"
    const val RECODE_GREEN_ID = "ca.builtin.recode.green"

    private fun c(hex: Long) = Color(hex)

    /** Approximation of GitHub's Primer "Dark Default" / "Light Default" palettes. */
    val GITHUB = ContributedAppTheme(
        id = GITHUB_ID,
        name = "GitHub",
        seed = c(0xFF1F6FEB),
        dark = mapOf(
            "primary" to c(0xFF58A6FF), "onPrimary" to c(0xFF0D1117),
            "primaryContainer" to c(0xFF1F6FEB), "onPrimaryContainer" to c(0xFFFFFFFF),
            "secondary" to c(0xFF8B949E), "onSecondary" to c(0xFF0D1117),
            "secondaryContainer" to c(0xFF21262D), "onSecondaryContainer" to c(0xFFE6EDF3),
            "tertiary" to c(0xFF3FB950), "onTertiary" to c(0xFF0D1117),
            "tertiaryContainer" to c(0xFF238636), "onTertiaryContainer" to c(0xFFFFFFFF),
            "background" to c(0xFF0D1117), "onBackground" to c(0xFFE6EDF3),
            "surface" to c(0xFF0D1117), "onSurface" to c(0xFFE6EDF3),
            "surfaceVariant" to c(0xFF161B22), "onSurfaceVariant" to c(0xFF8B949E),
            "surfaceTint" to c(0xFF58A6FF),
            "surfaceDim" to c(0xFF010409), "surfaceBright" to c(0xFF21262D),
            "surfaceContainerLowest" to c(0xFF010409), "surfaceContainerLow" to c(0xFF0D1117),
            "surfaceContainer" to c(0xFF161B22), "surfaceContainerHigh" to c(0xFF1C2128),
            "surfaceContainerHighest" to c(0xFF262C36),
            "outline" to c(0xFF484F58), "outlineVariant" to c(0xFF30363D),
            "error" to c(0xFFF85149), "onError" to c(0xFF0D1117),
            "errorContainer" to c(0xFF8E1519), "onErrorContainer" to c(0xFFFFDCD7),
            "inverseSurface" to c(0xFFE6EDF3), "inverseOnSurface" to c(0xFF0D1117),
            "inversePrimary" to c(0xFF0969DA),
            "editorBackground" to c(0xFF0D1117), "consoleBackground" to c(0xFF010409),
            "glassTint" to c(0xFF161B22),
        ),
        light = mapOf(
            "primary" to c(0xFF0969DA), "onPrimary" to c(0xFFFFFFFF),
            "primaryContainer" to c(0xFFDDF4FF), "onPrimaryContainer" to c(0xFF0550AE),
            "secondary" to c(0xFF656D76), "onSecondary" to c(0xFFFFFFFF),
            "secondaryContainer" to c(0xFFEAEEF2), "onSecondaryContainer" to c(0xFF1F2328),
            "tertiary" to c(0xFF1A7F37), "onTertiary" to c(0xFFFFFFFF),
            "tertiaryContainer" to c(0xFFDAFBE1), "onTertiaryContainer" to c(0xFF116329),
            "background" to c(0xFFFFFFFF), "onBackground" to c(0xFF1F2328),
            "surface" to c(0xFFFFFFFF), "onSurface" to c(0xFF1F2328),
            "surfaceVariant" to c(0xFFF6F8FA), "onSurfaceVariant" to c(0xFF656D76),
            "surfaceTint" to c(0xFF0969DA),
            "surfaceDim" to c(0xFFEAEEF2), "surfaceBright" to c(0xFFFFFFFF),
            "surfaceContainerLowest" to c(0xFFFFFFFF), "surfaceContainerLow" to c(0xFFF6F8FA),
            "surfaceContainer" to c(0xFFF3F4F6), "surfaceContainerHigh" to c(0xFFEAEEF2),
            "surfaceContainerHighest" to c(0xFFD8DEE4),
            "outline" to c(0xFF818B98), "outlineVariant" to c(0xFFD1D9E0),
            "error" to c(0xFFCF222E), "onError" to c(0xFFFFFFFF),
            "errorContainer" to c(0xFFFFEBE9), "onErrorContainer" to c(0xFF82071E),
            "inverseSurface" to c(0xFF25292E), "inverseOnSurface" to c(0xFFF6F8FA),
            "inversePrimary" to c(0xFF58A6FF),
            "editorBackground" to c(0xFFFFFFFF), "consoleBackground" to c(0xFFF6F8FA),
            "glassTint" to c(0xFFFFFFFF),
        ),
    )

    /** The GitHub look with the icon's green as the accent. */
    val RECODE_GREEN = ContributedAppTheme(
        id = RECODE_GREEN_ID,
        name = "Recode green",
        seed = c(0xFF0E9F6E),
        dark = mapOf(
            "primary" to c(0xFF34F28E), "onPrimary" to c(0xFF0D1117),
            "primaryContainer" to c(0xFF0E9F6E), "onPrimaryContainer" to c(0xFFFFFFFF),
            "secondary" to c(0xFF8B949E), "onSecondary" to c(0xFF0D1117),
            "secondaryContainer" to c(0xFF21262D), "onSecondaryContainer" to c(0xFFE6EDF3),
            "tertiary" to c(0xFF02DE95), "onTertiary" to c(0xFF0D1117),
            "tertiaryContainer" to c(0xFF0B6B4A), "onTertiaryContainer" to c(0xFFFFFFFF),
            "background" to c(0xFF0D1117), "onBackground" to c(0xFFE6EDF3),
            "surface" to c(0xFF0D1117), "onSurface" to c(0xFFE6EDF3),
            "surfaceVariant" to c(0xFF161B22), "onSurfaceVariant" to c(0xFF8B949E),
            "surfaceTint" to c(0xFF34F28E),
            "surfaceDim" to c(0xFF010409), "surfaceBright" to c(0xFF21262D),
            "surfaceContainerLowest" to c(0xFF010409), "surfaceContainerLow" to c(0xFF0D1117),
            "surfaceContainer" to c(0xFF161B22), "surfaceContainerHigh" to c(0xFF1C2128),
            "surfaceContainerHighest" to c(0xFF262C36),
            "outline" to c(0xFF484F58), "outlineVariant" to c(0xFF30363D),
            "error" to c(0xFFF85149), "onError" to c(0xFF0D1117),
            "errorContainer" to c(0xFF8E1519), "onErrorContainer" to c(0xFFFFDCD7),
            "inverseSurface" to c(0xFFE6EDF3), "inverseOnSurface" to c(0xFF0D1117),
            "inversePrimary" to c(0xFF0A8F5C),
            "editorBackground" to c(0xFF0D1117), "consoleBackground" to c(0xFF010409),
            "glassTint" to c(0xFF161B22),
        ),
        light = mapOf(
            "primary" to c(0xFF0A8F5C), "onPrimary" to c(0xFFFFFFFF),
            "primaryContainer" to c(0xFFD9F8E8), "onPrimaryContainer" to c(0xFF066B43),
            "secondary" to c(0xFF656D76), "onSecondary" to c(0xFFFFFFFF),
            "secondaryContainer" to c(0xFFEAEEF2), "onSecondaryContainer" to c(0xFF1F2328),
            "tertiary" to c(0xFF0B7A55), "onTertiary" to c(0xFFFFFFFF),
            "tertiaryContainer" to c(0xFFD4F5EA), "onTertiaryContainer" to c(0xFF065239),
            "background" to c(0xFFFFFFFF), "onBackground" to c(0xFF1F2328),
            "surface" to c(0xFFFFFFFF), "onSurface" to c(0xFF1F2328),
            "surfaceVariant" to c(0xFFF6F8FA), "onSurfaceVariant" to c(0xFF656D76),
            "surfaceTint" to c(0xFF0A8F5C),
            "surfaceDim" to c(0xFFEAEEF2), "surfaceBright" to c(0xFFFFFFFF),
            "surfaceContainerLowest" to c(0xFFFFFFFF), "surfaceContainerLow" to c(0xFFF6F8FA),
            "surfaceContainer" to c(0xFFF3F4F6), "surfaceContainerHigh" to c(0xFFEAEEF2),
            "surfaceContainerHighest" to c(0xFFD8DEE4),
            "outline" to c(0xFF818B98), "outlineVariant" to c(0xFFD1D9E0),
            "error" to c(0xFFCF222E), "onError" to c(0xFFFFFFFF),
            "errorContainer" to c(0xFFFFEBE9), "onErrorContainer" to c(0xFF82071E),
            "inverseSurface" to c(0xFF25292E), "inverseOnSurface" to c(0xFFF6F8FA),
            "inversePrimary" to c(0xFF34F28E),
            "editorBackground" to c(0xFFFFFFFF), "consoleBackground" to c(0xFFF6F8FA),
            "glassTint" to c(0xFFFFFFFF),
        ),
    )

    private var registered = false

    /** Registers every built-in app theme. Safe to call more than once. */
    fun registerAll() {
        if (registered) return
        registered = true
        ContributedAppThemes.register(GITHUB)
        ContributedAppThemes.register(RECODE_GREEN)
    }
}
