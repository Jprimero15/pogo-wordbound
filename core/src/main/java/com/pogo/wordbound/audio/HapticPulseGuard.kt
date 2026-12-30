package com.pogo.wordbound.audio

/**
 * Fail-closed wrapper for optional platform haptics.
 *
 * A permission, hardware, or backend failure disables further vibration attempts
 * for this process. Optional feedback must never take down the game loop.
 */
internal class HapticPulseGuard(
    private val vibrate: (Int) -> Unit,
    private val onFailure: (RuntimeException) -> Unit
) {
    private var available = true

    fun pulse(durationMs: Int) {
        if (!available) return

        try {
            vibrate(durationMs.coerceAtLeast(1))
        } catch (error: RuntimeException) {
            available = false
            try {
                onFailure(error)
            } catch (_: RuntimeException) {
                // Diagnostic logging is optional too; never rethrow from haptics.
            }
        }
    }
}
