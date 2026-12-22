package com.pogo.wordbound.rendering

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ForestBackdropLayoutTest {
    private val portraitAspect = 480f / 854f

    @Test
    fun squareKenneyBackgroundIsCenterCroppedForPortraitWithoutStretching() {
        val crop = ForestBackdropLayout.centerCrop(1024, 1024, portraitAspect)

        assertEquals(224, crop.x)
        assertEquals(0, crop.y)
        assertEquals(576, crop.width)
        assertEquals(1024, crop.height)
        assertTrue(abs(crop.width.toFloat() / crop.height - portraitAspect) < 0.001f)
    }

    @Test
    fun wideBackgroundCropsBothHorizontalEdgesEvenly() {
        val crop = ForestBackdropLayout.centerCrop(2048, 1024, portraitAspect)

        assertEquals(736, crop.x)
        assertEquals(0, crop.y)
        assertEquals(576, crop.width)
        assertEquals(1024, crop.height)
    }

    @Test
    fun tallBackgroundCropsTopAndBottomEvenly() {
        val crop = ForestBackdropLayout.centerCrop(512, 1024, portraitAspect)

        assertEquals(0, crop.x)
        assertEquals(56, crop.y)
        assertEquals(512, crop.width)
        assertEquals(911, crop.height)
        assertTrue(abs(crop.width.toFloat() / crop.height - portraitAspect) < 0.002f)
    }

    @Test
    fun extendedPortraitViewportCropsForTheActualVisibleArea() {
        val extendedHeight = 1024f
        val extendedAspect = 480f / extendedHeight
        val crop = ForestBackdropLayout.centerCrop(768, 1024, extendedAspect)

        assertTrue(abs(crop.width.toFloat() / crop.height - extendedAspect) < 0.002f)
        assertTrue(crop.width < 576)
    }

    @Test
    fun extendedWideViewportCropsForTheActualVisibleArea() {
        val extendedWidth = 512f
        val extendedAspect = extendedWidth / 854f
        val crop = ForestBackdropLayout.centerCrop(768, 1024, extendedAspect)

        assertTrue(abs(crop.width.toFloat() / crop.height - extendedAspect) < 0.002f)
        assertTrue(crop.width > 576)
    }

    @Test
    fun invalidDimensionsAndAspectRatiosAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            ForestBackdropLayout.centerCrop(0, 1024, portraitAspect)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ForestBackdropLayout.centerCrop(1024, 1024, Float.NaN)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ForestBackdropLayout.centerCrop(1024, 1024, 0f)
        }
    }
}
