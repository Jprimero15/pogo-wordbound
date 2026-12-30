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
            vibrate = {
                attempts++
                throw SecurityException("VIBRATE permission unavailable")
            },
            onFailure = {
                failures++
                failureType = it::class.java
            }
        )

        guard.pulse(8)
        guard.pulse(14)

        assertEquals(1, attempts)
        assertEquals(1, failures)
        assertEquals(SecurityException::class.java, failureType)
    }

    @Test
    fun vibrationDurationIsAlwaysPositive() {
        var requestedDuration = 0
        val guard = HapticPulseGuard(
            vibrate = { requestedDuration = it },
            onFailure = { throw AssertionError("Unexpected vibration failure", it) }
        )

        guard.pulse(0)

        assertEquals(1, requestedDuration)
    }

    @Test
    fun successfulVibrationRemainsAvailableForLaterPulses() {
        val durations = mutableListOf<Int>()
        val guard = HapticPulseGuard(
            vibrate = { durations.add(it); Unit },
            onFailure = { throw AssertionError("Unexpected vibration failure", it) }
        )

        guard.pulse(6)
        guard.pulse(12)

        assertEquals(listOf(6, 12), durations)
    }
}
