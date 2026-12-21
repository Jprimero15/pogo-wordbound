package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BoardTileLayoutTest {
    @Test
    fun everyBoardCellMapsToItsRowMajorEngineIndex() {
        for (index in 0 until BoardTileLayout.TILE_COUNT) {
            val centerX = BoardTileLayout.tileX(index) + BoardTileLayout.TILE_WIDTH / 2f
            val centerY = BoardTileLayout.tileY(index) + BoardTileLayout.TILE_HEIGHT / 2f
            assertEquals(index, BoardTileLayout.hitTest(centerX, centerY))
        }
    }

    @Test
    fun selectedBoardCellsRemainHitTestableForUndo() {
        val selectedIndex = 17
        val centerX = BoardTileLayout.tileX(selectedIndex) + BoardTileLayout.TILE_WIDTH / 2f
        val centerY = BoardTileLayout.tileY(selectedIndex) + BoardTileLayout.TILE_HEIGHT / 2f

        // Selection state is intentionally not filtered by hit testing: the
        // screen routes selected cell taps to BattleEngine.selectTile() undo.
        assertEquals(selectedIndex, BoardTileLayout.hitTest(centerX, centerY))
    }

    @Test
    fun boardGapsAndOutsideTouchesDoNotSelectANeighbor() {
        val gapX = BoardTileLayout.BOARD_X + BoardTileLayout.TILE_WIDTH +
            BoardTileLayout.GAP_X / 2f
        val centerY = BoardTileLayout.tileY(0) + BoardTileLayout.TILE_HEIGHT / 2f

        assertNull(BoardTileLayout.hitTest(gapX, centerY))
        assertNull(BoardTileLayout.hitTest(-1f, centerY))
        assertNull(BoardTileLayout.hitTest(Float.NaN, centerY))
    }
}
