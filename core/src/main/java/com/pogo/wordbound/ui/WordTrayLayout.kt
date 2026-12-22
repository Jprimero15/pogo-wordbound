package com.pogo.wordbound.ui

/**
 * Geometry shared by the assembled-word tray renderer and its touch target.
 * Coordinates use the game's 480x854 logical composition space.
 */
internal object WordTrayLayout {
    const val SLOT_WIDTH = 27.8f
    const val SLOT_HEIGHT = SLOT_WIDTH
    const val SLOT_GAP = 1f
    const val CENTER_X = 240f
    const val CENTER_Y = 553.5f
    private const val TOUCH_PADDING_X = 0f
    private const val TOUCH_PADDING_Y = 8f

    fun startX(count: Int): Float {
        if (count <= 0) return CENTER_X
        val width = count * SLOT_WIDTH + (count - 1) * SLOT_GAP
        return CENTER_X - width / 2f
    }

    /** Returns the selected-word position, not a board index. */
    fun hitTest(x: Float, y: Float, count: Int): Int? {
        if (count <= 0 || y < CENTER_Y - SLOT_HEIGHT / 2f - TOUCH_PADDING_Y ||
            y > CENTER_Y + SLOT_HEIGHT / 2f + TOUCH_PADDING_Y
        ) return null
        val start = startX(count)
        val totalWidth = count * SLOT_WIDTH + (count - 1) * SLOT_GAP
        if (x < start - TOUCH_PADDING_X || x > start + totalWidth + TOUCH_PADDING_X) return null
        val step = SLOT_WIDTH + SLOT_GAP
        val order = kotlin.math.floor((x - start) / step).toInt().coerceIn(0, count - 1)
        val slotStart = start + order * step
        return if (x >= slotStart - TOUCH_PADDING_X &&
            x <= slotStart + SLOT_WIDTH + TOUCH_PADDING_X
        ) order else null
    }
}
