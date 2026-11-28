package dev.ide.android

import android.os.SystemClock

/**
 * When the user last touched the app, from `Activity.onUserInteraction`.
 */
internal object UserPresence {
    @Volatile var lastTouchMs: Long = SystemClock.elapsedRealtime()
        private set

    fun touched() {
        lastTouchMs = SystemClock.elapsedRealtime()
    }
}
