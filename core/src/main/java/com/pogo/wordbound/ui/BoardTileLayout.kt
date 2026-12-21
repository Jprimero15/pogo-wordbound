package com.pogo.wordbound.ui

/**
 * Fixed logical geometry for the 5 × 7 letter board.
 *
 * Selected cells deliberately remain hit-testable so a player can undo from
 * the original board position or from the animated word-tray slot.
 */
internal object BoardTileLayout {
    const val COLUMNS = 5
    const val ROWS = 7
    const val TILE_COUNT = COLUMNS * ROWS

    const val BOARD_X = 41f
    const val BOARD_Y = 179f
    const val TILE_WIDTH = 74f
    const val TILE_HEIGHT = 45f
    const val GAP_X = 7f
    const val GAP_Y = 6f

    fun tileX(index: Int): Float {
        require(index in 0 until TILE_COUNT) { "Tile index out of range: $index" }
        return BOARD_X + (index % COLUMNS) * (TILE_WIDTH + GAP_X)
    }

    fun tileY(index: Int): Float {
        require(index in 0 until TILE_COUNT) { "Tile index out of range: $index" }
        val row = index / COLUMNS
        return BOARD_Y + (ROWS - 1 - row) * (TILE_HEIGHT + GAP_Y)
    }

    /** Returns the row-major engine index; gaps and outside points are ignored. */
    fun hitTest(x: Float, y: Float): Int? {
        if (!x.isFinite() || !y.isFinite()) return null
        for (index in 0 until TILE_COUNT) {
            val left = tileX(index)
            val bottom = tileY(index)
            if (x >= left && x <= left + TILE_WIDTH &&
                y >= bottom && y <= bottom + TILE_HEIGHT
            ) return index
        }
        return null
    }
}
