package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BoardTileLayoutTest {
    @Test
    fun boardUsesFourColumnsAndFiveRowsOfSquareTiles() {
        assertEquals(4, BoardTileLayout.COLUMNS)
        assertEquals(5, BoardTileLayout.ROWS)
        assertEquals(BoardTileLayout.TILE_WIDTH, BoardTileLayout.TILE_HEIGHT, 0f)
        assertEquals(264f, BoardTileLayout.BOARD_WIDTH, 0f)
        assertEquals(332f, BoardTileLayout.BOARD_HEIGHT, 0f)
    }

    @Test
    fun boardCellsUseExactEightUnitGuttersOnBothAxes() {
        for (index in 0 until BoardTileLayout.TILE_COUNT) {
            if (index % BoardTileLayout.COLUMNS != BoardTileLayout.COLUMNS - 1) {
                val horizontalGap = BoardTileLayout.tileX(index + 1) -
                    BoardTileLayout.tileX(index) - BoardTileLayout.TILE_WIDTH
                assertEquals(BoardTileLayout.GAP_X, horizontalGap, 0f)
            }
            if (index + BoardTileLayout.COLUMNS < BoardTileLayout.TILE_COUNT) {
                val verticalGap = BoardTileLayout.tileY(index) -
                    BoardTileLayout.tileY(index + BoardTileLayout.COLUMNS) -
                    BoardTileLayout.TILE_HEIGHT
                assertEquals(BoardTileLayout.GAP_Y, verticalGap, 0f)
            }
        }
        assertEquals(BoardTileLayout.BOARD_X, BoardTileLayout.tileX(0), 0f)
        assertEquals(
            BoardTileLayout.BOARD_X + BoardTileLayout.BOARD_WIDTH,
            BoardTileLayout.tileX(BoardTileLayout.COLUMNS - 1) + BoardTileLayout.TILE_WIDTH,
            0f
        )
        assertEquals(108f, BoardTileLayout.BOARD_X, 0f)
        assertEquals(203f, BoardTileLayout.BOARD_Y, 0f)
    }

    @Test
    fun everyBoardCellMapsToItsRowMajorEngineIndex() {
        for (index in 0 until BoardTileLayout.TILE_COUNT) {
            val left = BoardTileLayout.tileX(index)
            val bottom = BoardTileLayout.tileY(index)
            assertEquals(
                index,
                BoardTileLayout.hitTest(
                    left + BoardTileLayout.TILE_SIZE / 2f,
                    bottom + BoardTileLayout.TILE_SIZE / 2f
                )
            )
        }
    }

    @Test
    fun selectedBoardCellsRemainHitTestableForUndo() {
        val selectedIndex = 17
        val centerX = BoardTileLayout.tileX(selectedIndex) + BoardTileLayout.TILE_SIZE / 2f
        val centerY = BoardTileLayout.tileY(selectedIndex) + BoardTileLayout.TILE_SIZE / 2f
        assertEquals(selectedIndex, BoardTileLayout.hitTest(centerX, centerY))
    }

    @Test
    fun boardGapsAndOutsideTouchesDoNotSelectANeighbor() {
        val gapX = BoardTileLayout.BOARD_X + BoardTileLayout.TILE_SIZE +
            BoardTileLayout.GAP_X / 2f
        val centerY = BoardTileLayout.tileY(0) + BoardTileLayout.TILE_SIZE / 2f

        assertNull(BoardTileLayout.hitTest(gapX, centerY))
        assertNull(BoardTileLayout.hitTest(-1f, centerY))
        assertNull(BoardTileLayout.hitTest(Float.NaN, centerY))
        assertNull(BoardTileLayout.hitTest(
            BoardTileLayout.BOARD_X + BoardTileLayout.BOARD_WIDTH + 1f,
            centerY
        ))
    }
}
