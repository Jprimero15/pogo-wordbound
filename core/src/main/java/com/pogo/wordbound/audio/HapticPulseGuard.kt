package com.pogo.wordbound.audio

/**
 * Fail-closed wrapper for optional platform haptics.
 *
 * A permission, hardware, or backend failure disables further vibration attempts
 * for this process. Duration and amplitude are bounded to avoid ineffective or
 * excessively long feedback pulses.
 */
internal class HapticPulseGuard(
    private val vibrate: (Int, Int) -> Unit,
    private val onFailure: (RuntimeException) -> Unit
) {
    private var available = true

    fun pulse(durationMs: Int, amplitude: Int) {
        if (!available) return

        try {
            vibrate(
                durationMs.coerceIn(MIN_PULSE_MS, MAX_PULSE_MS),
                amplitude.coerceIn(MIN_AMPLITUDE, MAX_AMPLITUDE)
            )
        } catch (error: RuntimeException) {
            available = false
            try {
                onFailure(error)
            } catch (_: RuntimeException) {
                // Diagnostic logging is optional too; never rethrow from haptics.
            }
        }
    }

    private companion object {
        const val MIN_PULSE_MS = 24
        const val MAX_PULSE_MS = 120
        const val MIN_AMPLITUDE = 1
        const val MAX_AMPLITUDE = 255
    }
}
