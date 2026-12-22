package com.pogo.wordbound.rendering

import kotlin.math.floor

/**
 * State-to-pose contract for the locally bundled Pixor directional sheets.
 *
 * Combat states select right-facing directional rows and advance frames within
 * those rows. The source pack does not contain separate attack/hit sheets, so
 * lunge, recoil and impact VFX provide the action-specific motion.
 */
internal object CharacterAnimationLayout {
    const val FRAME_COLUMNS = 8
    // Pixor rows: South, South-East, East, North-East, North, North-West,
    // West, South-West. Use the four right-facing rows for combat states.
    const val IDLE_ROW = 2
    const val ATTACK_ROW = 3
    const val HIT_ROW = 1
    const val RUN_ROW = 1
    const val ROW_COUNT = 8

    fun heroRow(hit: Boolean, attacking: Boolean, running: Boolean = false): Int = when {
        hit -> HIT_ROW
        attacking -> ATTACK_ROW
        running -> RUN_ROW
        else -> IDLE_ROW
    }

    fun frameAt(elapsed: Float, framesPerSecond: Float, frameCount: Int = FRAME_COLUMNS): Int {
        require(elapsed.isFinite()) { "Animation time must be finite" }
        require(framesPerSecond.isFinite() && framesPerSecond > 0f) {
            "Animation frame rate must be finite and positive"
        }
        require(frameCount > 0) { "Animation frame count must be positive" }
        val safeElapsed = elapsed.coerceAtLeast(0f)
        return floor(safeElapsed * framesPerSecond).toInt().mod(frameCount)
    }
}
