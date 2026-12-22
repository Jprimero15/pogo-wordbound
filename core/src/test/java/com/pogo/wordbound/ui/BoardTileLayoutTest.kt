package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTileLayoutTest {
    @Test
    fun boardUsesSevenColumnsAndFiveRowsOfSquareTiles() {
        assertEquals(7, BoardTileLayout.COLUMNS)
        assertEquals(5, BoardTileLayout.ROWS)
        assertEquals(35, BoardTileLayout.TILE_COUNT)
        assertEquals(53f, BoardTileLayout.TILE_SIZE, 0f)
        assertEquals(BoardTileLayout.TILE_WIDTH, BoardTileLayout.TILE_HEIGHT, 0f)
        assertEquals(37f, BoardTileLayout.LABEL_MAX_WIDTH, 0f)
        assertTrue(BoardTileLayout.LABEL_MAX_WIDTH < BoardTileLayout.TILE_WIDTH)
        assertEquals(389f, BoardTileLayout.BOARD_WIDTH, 0f)
        assertEquals(277f, BoardTileLayout.BOARD_HEIGHT, 0f)
    }

    @Test
    fun boardCellsUseExactThreeUnitGuttersOnBothAxes() {
        for (index in 0 until BoardTileLayout.TILE_COUNT) {
            if (index % BoardTileLayout.COLUMNS != BoardTileLayout.COLUMNS - 1) {
                val gap = BoardTileLayout.tileX(index + 1) -
                    BoardTileLayout.tileX(index) - BoardTileLayout.TILE_WIDTH
                assertEquals(BoardTileLayout.GAP_X, gap, 0f)
            }
            if (index + BoardTileLayout.COLUMNS < BoardTileLayout.TILE_COUNT) {
                val gap = BoardTileLayout.tileY(index) -
                    BoardTileLayout.tileY(index + BoardTileLayout.COLUMNS) -
                    BoardTileLayout.TILE_HEIGHT
                assertEquals(BoardTileLayout.GAP_Y, gap, 0f)
            }
        }
        assertEquals(45.5f, BoardTileLayout.BOARD_X, 0f)
        assertEquals(258f, BoardTileLayout.BOARD_Y, 0f)
    }

    @Test
    fun boardLeavesTheWordTrayClearAndFitsInsideItsFrame() {
        val boardTop = BoardTileLayout.BOARD_Y + BoardTileLayout.BOARD_HEIGHT
        val trayBottom = WordTrayLayout.CENTER_Y - WordTrayLayout.SLOT_HEIGHT / 2f
        assertTrue(boardTop < trayBottom)
        assertTrue(BoardTileLayout.BOARD_Y >= BattleSceneLayout.BOARD_PANEL_Y)
        assertTrue(boardTop <= BattleSceneLayout.BOARD_PANEL_Y + BattleSceneLayout.BOARD_PANEL_HEIGHT)
        assertTrue(BoardTileLayout.BOARD_X >= BattleSceneLayout.BOARD_PANEL_X)
        assertTrue(BoardTileLayout.BOARD_X + BoardTileLayout.BOARD_WIDTH <=
            BattleSceneLayout.BOARD_PANEL_X + BattleSceneLayout.BOARD_PANEL_WIDTH)
    }

    @Test
    fun everyBoardCellMapsToItsRowMajorEngineIndex() {
        for (index in 0 until BoardTileLayout.TILE_COUNT) {
            assertEquals(
                index,
                BoardTileLayout.hitTest(
                    BoardTileLayout.tileX(index) + BoardTileLayout.TILE_SIZE / 2f,
                    BoardTileLayout.tileY(index) + BoardTileLayout.TILE_SIZE / 2f
                )
            )
        }
    }

    @Test
    fun selectedBoardCellsRemainHitTestableForUndo() {
        val index = 17
        assertEquals(
            index,
            BoardTileLayout.hitTest(
                BoardTileLayout.tileX(index) + BoardTileLayout.TILE_SIZE / 2f,
                BoardTileLayout.tileY(index) + BoardTileLayout.TILE_SIZE / 2f
            )
        )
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
            BoardTileLayout.BOARD_X + BoardTileLayout.BOARD_WIDTH + 1f, centerY
        ))
    }
}
