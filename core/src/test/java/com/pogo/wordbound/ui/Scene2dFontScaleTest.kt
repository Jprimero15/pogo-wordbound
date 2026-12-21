package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Scene2dFontScaleTest {
    @Test
    fun preservesTheBitmapFontsRasterScaleWhenTextFits() {
        assertEquals(
            0.35f,
            Scene2dFontScale.calculate(
                baseRasterScale = 0.35f,
                measuredWidth = 18f,
                availableWidth = 64f,
                preferredScale = 1f
            ),
            0.0001f
        )
    }

    @Test
    fun appliesPreferredUiScaleAsAMultiplierOfRasterScale() {
        assertEquals(
            0.28f,
            Scene2dFontScale.calculate(
                baseRasterScale = 0.35f,
                measuredWidth = 18f,
                availableWidth = 64f,
                preferredScale = 0.8f
            ),
            0.0001f
        )
    }

    @Test
    fun longLabelsAreReducedEnoughToFitTheirAvailableWidth() {
        val rasterScale = 0.35f
        val unscaledGlyphWidth = 180f
        val measuredAtRasterScale = unscaledGlyphWidth * rasterScale
        val availableWidth = 24f

        val result = Scene2dFontScale.calculate(
            baseRasterScale = rasterScale,
            measuredWidth = measuredAtRasterScale,
            availableWidth = availableWidth,
            preferredScale = 1f
        )

        assertTrue(unscaledGlyphWidth * result <= availableWidth + 0.001f)
        assertEquals(availableWidth, unscaledGlyphWidth * result, 0.001f)
    }

    @Test
    fun narrowControlsNeverGetForcedAboveTheWidthLimitByAnArtificialMinimum() {
        val rasterScale = 0.35f
        val unscaledGlyphWidth = 300f
        val measuredAtRasterScale = unscaledGlyphWidth * rasterScale
        val availableWidth = 3f

        val result = Scene2dFontScale.calculate(
            baseRasterScale = rasterScale,
            measuredWidth = measuredAtRasterScale,
            availableWidth = availableWidth,
            preferredScale = 1f
        )

        assertTrue(unscaledGlyphWidth * result <= availableWidth + 0.001f)
    }

    @Test
    fun emptyLabelsRetainTheBaseRasterScaleAndPreferredMultiplier() {
        assertEquals(
            0.42f,
            Scene2dFontScale.calculate(
                baseRasterScale = 0.35f,
                measuredWidth = 0f,
                availableWidth = 64f,
                preferredScale = 1.2f
            ),
            0.0001f
        )
    }
}
