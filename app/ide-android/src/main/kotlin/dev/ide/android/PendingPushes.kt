package dev.ide.android

import android.content.Context
import dev.ide.ui.backend.UiNotification
import dev.ide.ui.backend.UiNotificationKind

/**
 * Pushes that arrived with no engine to put them in, and the current FCM token.
 *
 * Preferences rather than a file or a database: this is written from a service that may have seconds to
 * live, so the write has to be cheap, and the payload is a handful of short strings.
 *
 * Deliberately no dependency on ide-core. This runs before, or entirely without, the engine, so it cannot
 * reach the notification center; the engine drains it the other way round.
 */
internal object PendingPushes {

    private const val PREFS = "codeassist.push"
    private const val KEY_PENDING = "pending"
    private const val KEY_TOKEN = "token"
    private const val KEY_TOKEN_SENT = "token.registered"

    /** Cap, so a pathological sender cannot grow preferences without bound. */
    private const val MAX_PENDING = 50

    /** Unit separator: cannot occur in a payload, because every field is sanitised on the way in. */
    private const val SEP = '\u001F'

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun add(context: Context, notification: UiNotification) {
        val existing = prefs(context).getString(KEY_PENDING, "").orEmpty()
        // The same keyed-replacement rule the notification center uses, applied here too, so a push that
        // arrives twice before the app is opened does not become two entries.
        val kept = existing.lineSequence()
            .filter { line ->
                line.isNotBlank() &&
                    (notification.key == null || !line.startsWith(notification.key + SEP))
            }
            .toMutableList()
        kept += encode(notification)
        prefs(context).edit()
            .putString(KEY_PENDING, kept.takeLast(MAX_PENDING).joinToString("\n"))
            .apply()
    }

    /** Take everything pending, clearing it. Called once by the engine at startup. */
    fun drain(context: Context): List<UiNotification> {
        val raw = prefs(context).getString(KEY_PENDING, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        prefs(context).edit().remove(KEY_PENDING).apply()
        return raw.lineSequence().mapNotNull { decode(it) }.toList()
    }

    fun storeToken(context: Context, token: String) {
        // A rotated token has to be sent again, so a NEW token clears the "registered" marker. The same token
        // must not: every launch stores the token FCM hands back before checking [tokenNeedsRegistering], and
        // clearing the marker there made every launch re-register (18k requests a day for ~2k devices).
        val prefs = prefs(context)
        if (prefs.getString(KEY_TOKEN, null) == token) return
        prefs.edit().putString(KEY_TOKEN, token).remove(KEY_TOKEN_SENT).apply()
    }

    fun token(context: Context): String? = prefs(context).getString(KEY_TOKEN, null)

    /** Whether [token] has already been accepted by the backend, so a launch does not re-register it. */
    fun tokenNeedsRegistering(context: Context, token: String): Boolean =
        prefs(context).getString(KEY_TOKEN_SENT, null) != token

    fun markTokenRegistered(context: Context, token: String) {
        prefs(context).edit().putString(KEY_TOKEN_SENT, token).apply()
    }

    // Separator-delimited rather than JSON: no parser to reach for, and the fields cannot contain the
    // separator or a newline because both are stripped on the way in.
    private fun encode(n: UiNotification): String = listOf(
        n.key.orEmpty(), n.kind.name, n.title, n.body.orEmpty(),
        NotificationTargets.type(n.target).orEmpty(), NotificationTargets.id(n.target).orEmpty(), n.timestampMs.toString(),
    ).joinToString(SEP.toString()) { field ->
        field.replace('\n', ' ').replace(SEP, ' ')
    }

    private fun decode(line: String): UiNotification? {
        val parts = line.split(SEP)
        if (parts.size < 7) return null
        val key = parts[0].takeIf { it.isNotEmpty() }
        val title = parts[2].takeIf { it.isNotBlank() } ?: return null
        return UiNotification(
            id = key ?: "push-" + parts[6],
            kind = UiNotificationKind.entries.firstOrNull { it.name == parts[1] } ?: UiNotificationKind.SYSTEM,
            title = title,
            body = parts[3].takeIf { it.isNotEmpty() },
            timestampMs = parts[6].toLongOrNull() ?: System.currentTimeMillis(),
            target = NotificationTargets.of(parts[4], parts[5]),
            key = key,
        )
    }
}
