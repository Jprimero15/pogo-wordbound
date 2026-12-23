package com.pogo.wordbound.ui

import kotlin.math.max

internal data class CompositionOffset(val x: Float, val y: Float)

internal object SafeAreaComposition {
    fun calculate(
        worldWidth: Float,
        worldHeight: Float,
        screenWidth: Int,
        screenHeight: Int,
        contentWidth: Float,
        contentHeight: Float,
        safeLeft: Int,
        safeTop: Int,
        safeRight: Int,
        safeBottom: Int
    ): CompositionOffset {
        val width = screenWidth.coerceAtLeast(1)
        val height = screenHeight.coerceAtLeast(1)
        val worldPerPixelX = worldWidth / width
        val worldPerPixelY = worldHeight / height
        val left = safeLeft.coerceAtLeast(0) * worldPerPixelX
        val right = safeRight.coerceAtLeast(0) * worldPerPixelX
        val top = safeTop.coerceAtLeast(0) * worldPerPixelY
        val bottom = safeBottom.coerceAtLeast(0) * worldPerPixelY
        val usableWidth = (worldWidth - left - right).coerceAtLeast(0f)
        val usableHeight = (worldHeight - top - bottom).coerceAtLeast(0f)
        return CompositionOffset(
            x = left + max(0f, (usableWidth - contentWidth) / 2f),
            y = bottom + max(0f, (usableHeight - contentHeight) / 2f)
        )
    }
}
