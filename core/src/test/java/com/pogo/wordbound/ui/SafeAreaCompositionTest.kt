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
    fun supportsTheRequestedPortraitAndTabletViewportShapes() {
        val tallHeights = listOf(854f, 1067f, 1139f)
        tallHeights.forEach { worldHeight ->
            val offset = SafeAreaComposition.calculate(
                480f, worldHeight, 480, worldHeight.toInt(), 480f, 854f,
                safeLeft = 0, safeTop = 44, safeRight = 0, safeBottom = 32
            )
            assertTrue(offset.y >= 32f)
            assertTrue(offset.y + 854f <= worldHeight - 44f + 0.001f)
        }
        val tablet = SafeAreaComposition.calculate(
            800f, 1280f, 800, 1280, 480f, 854f,
            safeLeft = 0, safeTop = 0, safeRight = 0, safeBottom = 0
        )
        assertEquals(160f, tablet.x, 0.001f)
        assertEquals(213f, tablet.y, 0.001f)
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
