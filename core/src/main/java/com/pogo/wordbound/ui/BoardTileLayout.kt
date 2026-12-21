package com.pogo.wordbound.ui

/**
 * Square 7 × 5 presentation for the engine's 35 row-major letter slots.
 *
 * Combat uses free-order selection rather than spatial adjacency, so this
 * visual arrangement does not alter combat rules or saved board order.
 * Selected cells remain hit-testable so they can be used for undo.
 */
internal object BoardTileLayout {
    const val COLUMNS = 7
    const val ROWS = 5
    const val TILE_COUNT = COLUMNS * ROWS

    const val BOARD_X = 40f
    const val BOARD_Y = 227f
    const val TILE_SIZE = 52f
    const val TILE_WIDTH = TILE_SIZE
    const val TILE_HEIGHT = TILE_SIZE
    const val GAP_X = 6f
    const val GAP_Y = 6f

    const val BOARD_WIDTH = COLUMNS * TILE_SIZE + (COLUMNS - 1) * GAP_X
    const val BOARD_HEIGHT = ROWS * TILE_SIZE + (ROWS - 1) * GAP_Y

    fun tileX(index: Int): Float {
        require(index in 0 until TILE_COUNT) { "Tile index out of range: $index" }
        return BOARD_X + (index % COLUMNS) * (TILE_SIZE + GAP_X)
    }

    fun tileY(index: Int): Float {
        require(index in 0 until TILE_COUNT) { "Tile index out of range: $index" }
        val row = index / COLUMNS
        return BOARD_Y + (ROWS - 1 - row) * (TILE_SIZE + GAP_Y)
    }

    /** Returns the row-major engine index; gaps and outside points are ignored. */
    fun hitTest(x: Float, y: Float): Int? {
        if (!x.isFinite() || !y.isFinite()) return null
        for (index in 0 until TILE_COUNT) {
            val left = tileX(index)
            val bottom = tileY(index)
            if (x >= left && x <= left + TILE_SIZE &&
                y >= bottom && y <= bottom + TILE_SIZE
            ) return index
        }
        return null
    }
}
