package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeAreaCompositionTest {
    @Test
    fun centersCompositionInsideSafeAreaOnStandardPortraitScreen() {
        val offset = SafeAreaComposition.calculate(
            480f, 854f, 480, 854, 480f, 854f,
            safeLeft = 0, safeTop = 24, safeRight = 0, safeBottom = 30
        )
        assertEquals(30f, offset.y, 0.001f)
        assertEquals(0f, offset.x, 0.001f)
    }

    @Test
    fun respectsSideCutoutsAndTallViewportInsets() {
        val offset = SafeAreaComposition.calculate(
            480f, 1067f, 480, 1067, 480f, 854f,
            safeLeft = 8, safeTop = 54, safeRight = 8, safeBottom = 36
        )
        assertEquals(8f, offset.x, 0.001f)
        assertTrue(offset.y >= 36f)
        assertTrue(offset.y + 854f <= 1067f - 54f + 0.001f)
    }

    @Test
    fun ignoresNegativeInsetsAndNeverCreatesNegativeOffsets() {
        val offset = SafeAreaComposition.calculate(
            480f, 854f, 480, 854, 480f, 854f,
            safeLeft = -4, safeTop = -4, safeRight = -4, safeBottom = -4
        )
        assertEquals(0f, offset.x, 0.001f)
        assertEquals(0f, offset.y, 0.001f)
    }
}
