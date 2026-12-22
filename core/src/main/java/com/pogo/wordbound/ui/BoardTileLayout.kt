package com.pogo.wordbound.ui

import com.pogo.wordbound.config.GameConfig

/**
 * Centered seven-column by five-row square puzzle board matching the saved
 * battle reference while preserving the word-tray lane.
 */
internal object BoardTileLayout {
    const val COLUMNS = GameConfig.BOARD_COLUMNS
    const val ROWS = GameConfig.BOARD_ROWS
    const val TILE_COUNT = COLUMNS * ROWS
    const val TILE_SIZE = 53f
    const val TILE_WIDTH = TILE_SIZE
    const val TILE_HEIGHT = TILE_SIZE
    const val LABEL_MAX_WIDTH = TILE_SIZE - 16f
    const val LABEL_SCALE = 1.16f
    const val GAP_X = 3f
    const val GAP_Y = 3f
    const val BOARD_WIDTH = COLUMNS * TILE_SIZE + (COLUMNS - 1) * GAP_X
    const val BOARD_HEIGHT = ROWS * TILE_SIZE + (ROWS - 1) * GAP_Y
    const val BOARD_X = 45.5f
    const val BOARD_Y = 258f

    fun tileX(index: Int): Float {
        require(index in 0 until TILE_COUNT) { "Tile index out of range: $index" }
        return BOARD_X + (index % COLUMNS) * (TILE_SIZE + GAP_X)
    }

    fun tileY(index: Int): Float {
        require(index in 0 until TILE_COUNT) { "Tile index out of range: $index" }
        val row = index / COLUMNS
        return BOARD_Y + (ROWS - 1 - row) * (TILE_SIZE + GAP_Y)
    }

    /** Returns the row-major engine index; gutters and outside points are ignored. */
    fun hitTest(x: Float, y: Float): Int? {
        if (!x.isFinite() || !y.isFinite()) return null
        for (index in 0 until TILE_COUNT) {
            val left = tileX(index)
            val bottom = tileY(index)
            if (x >= left && x < left + TILE_SIZE &&
                y >= bottom && y < bottom + TILE_SIZE
            ) return index
        }
        return null
    }
}
