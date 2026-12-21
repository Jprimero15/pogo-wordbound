package com.pogo.wordbound.ui

/**
 * Converts a requested UI multiplier into the absolute scale expected by a
 * Scene2D Label, while preserving the BitmapFont's raster-size compensation.
 *
 * [measuredWidth] must be measured with the font already at [baseRasterScale].
 */
internal object Scene2dFontScale {
    fun calculate(
        baseRasterScale: Float,
        measuredWidth: Float,
        availableWidth: Float,
        preferredScale: Float
    ): Float {
        val base = baseRasterScale.takeIf { it.isFinite() && it > 0f } ?: 1f
        val preferred = preferredScale.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 1f
        val width = availableWidth.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: Float.MAX_VALUE
        val measured = measuredWidth.takeIf { it.isFinite() && it > 0f } ?: 0f

        val fittedUiScale = if (measured > 0f) {
            minOf(preferred, width / measured)
        } else {
            preferred
        }
        return base * fittedUiScale
    }
}
