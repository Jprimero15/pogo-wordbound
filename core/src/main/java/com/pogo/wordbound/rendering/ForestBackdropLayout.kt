package com.pogo.wordbound.rendering

import kotlin.math.roundToInt

/** Pixel-space crop used to fit a background texture into a target aspect ratio. */
internal data class ForestBackgroundCrop(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int
)

/**
 * Computes a centered cover crop. The returned region fills the target bounds
 * without distorting the original art; excess width or height is discarded.
 */
internal object ForestBackdropLayout {
    fun centerCrop(sourceWidth: Int, sourceHeight: Int, targetAspect: Float): ForestBackgroundCrop {
        require(sourceWidth > 0) { "Source width must be positive" }
        require(sourceHeight > 0) { "Source height must be positive" }
        require(targetAspect.isFinite() && targetAspect > 0f) {
            "Target aspect ratio must be finite and positive"
        }

        val sourceAspect = sourceWidth.toFloat() / sourceHeight
        return if (sourceAspect > targetAspect) {
            val cropWidth = (sourceHeight * targetAspect)
                .roundToInt()
                .coerceIn(1, sourceWidth)
            ForestBackgroundCrop(
                x = (sourceWidth - cropWidth) / 2,
                y = 0,
                width = cropWidth,
                height = sourceHeight
            )
        } else {
            val cropHeight = (sourceWidth / targetAspect)
                .roundToInt()
                .coerceIn(1, sourceHeight)
            ForestBackgroundCrop(
                x = 0,
                y = (sourceHeight - cropHeight) / 2,
                width = sourceWidth,
                height = cropHeight
            )
        }
    }
}
