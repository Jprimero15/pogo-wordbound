package com.pogo.wordbound.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class HapticPulseGuardTest {
    @Test
    fun permissionFailureDisablesFurtherVibrationAttempts() {
        var attempts = 0
        var failures = 0
        var failureType: Class<out RuntimeException>? = null

        val guard = HapticPulseGuard(
            vibrate = { _, _ ->
                attempts++
                throw SecurityException("VIBRATE permission unavailable")
            },
            onFailure = {
                failures++
                failureType = it::class.java
            }
        )

        guard.pulse(34, 220)
        guard.pulse(50, 235)

        assertEquals(1, attempts)
        assertEquals(1, failures)
        assertEquals(SecurityException::class.java, failureType)
    }

    @Test
    fun pulseUsesPerceptibleMinimumDurationAndValidAmplitude() {
        var requestedPulse: Pair<Int, Int>? = null
        val guard = HapticPulseGuard(
            vibrate = { duration, amplitude -> requestedPulse = duration to amplitude },
            onFailure = { throw AssertionError("Unexpected vibration failure", it) }
        )

        guard.pulse(1, 0)

        assertEquals(24 to 1, requestedPulse)
    }

    @Test
    fun pulseClampsLongDurationAndAmplitudeToPlatformRange() {
        var requestedPulse: Pair<Int, Int>? = null
        val guard = HapticPulseGuard(
            vibrate = { duration, amplitude -> requestedPulse = duration to amplitude },
            onFailure = { throw AssertionError("Unexpected vibration failure", it) }
        )

        guard.pulse(500, 300)

        assertEquals(120 to 255, requestedPulse)
    }

    @Test
    fun successfulVibrationRemainsAvailableForLaterPulses() {
        val pulses = mutableListOf<Pair<Int, Int>>()
        val guard = HapticPulseGuard(
            vibrate = { duration, amplitude -> pulses.add(duration to amplitude) },
            onFailure = { throw AssertionError("Unexpected vibration failure", it) }
        )

        guard.pulse(34, 220)
        guard.pulse(50, 235)

        assertEquals(listOf(34 to 220, 50 to 235), pulses)
    }
}
