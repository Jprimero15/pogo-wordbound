package com.pogo.wordbound.rendering

import kotlin.math.floor

/**
 * Directional-row contract for Pixor character sheets. Combat states preserve
 * each creature's facing direction; action is expressed through lunge, recoil,
 * tint and impact effects instead of rotating into an unrelated view.
 */
internal object CharacterAnimationLayout {
    const val FRAME_COLUMNS = 8
    const val DIRECTION_ROWS = 8
    const val BLINK_ROW_OFFSET = DIRECTION_ROWS
    const val HERO_EAST_ROW = 2
    const val WOLF_WEST_ROW = 6

    fun heroFacingRow(blink: Boolean = false): Int =
        HERO_EAST_ROW + if (blink) BLINK_ROW_OFFSET else 0

    fun wolfFacingRow(blink: Boolean = false): Int =
        WOLF_WEST_ROW + if (blink) BLINK_ROW_OFFSET else 0

    /** Prevent a long-running session from overflowing an integer frame counter. */
    fun frameAt(elapsed: Float, framesPerSecond: Float, frameCount: Int = FRAME_COLUMNS): Int {
        require(elapsed.isFinite()) { "Animation time must be finite" }
        require(framesPerSecond.isFinite() && framesPerSecond > 0f) {
            "Animation frame rate must be finite and positive"
        }
        require(frameCount > 0) { "Animation frame count must be positive" }
        val cycleSeconds = frameCount.toDouble() / framesPerSecond.toDouble()
        val cyclePosition = elapsed.coerceAtLeast(0f).toDouble() % cycleSeconds
        return floor(cyclePosition * framesPerSecond.toDouble()).toInt()
            .coerceIn(0, frameCount - 1)
    }
}
