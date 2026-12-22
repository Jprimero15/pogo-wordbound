package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BattleSceneLayoutTest {
    @Test
    fun boardTilesStayInsideTheBoardPanel() {
        assertTrue(BoardTileLayout.BOARD_X >= BattleSceneLayout.BOARD_PANEL_X)
        assertTrue(BoardTileLayout.BOARD_X + BoardTileLayout.BOARD_WIDTH <=
            BattleSceneLayout.BOARD_PANEL_X + BattleSceneLayout.BOARD_PANEL_WIDTH)
        assertTrue(BoardTileLayout.BOARD_Y >= BattleSceneLayout.BOARD_PANEL_Y)
        assertTrue(BoardTileLayout.BOARD_Y + BoardTileLayout.BOARD_HEIGHT <=
            BattleSceneLayout.BOARD_PANEL_Y + BattleSceneLayout.BOARD_PANEL_HEIGHT)
    }

    @Test
    fun centeredSevenByFiveBoardMatchesReferenceWithoutClippingOrOverlap() {
        assertEquals(7, BoardTileLayout.COLUMNS)
        assertEquals(5, BoardTileLayout.ROWS)
        assertEquals(389f, BoardTileLayout.BOARD_WIDTH, 0f)
        assertEquals(277f, BoardTileLayout.BOARD_HEIGHT, 0f)
        assertEquals(45.5f, BoardTileLayout.BOARD_X, 0f)
        assertEquals(258f, BoardTileLayout.BOARD_Y, 0f)
        val top = BoardTileLayout.BOARD_Y + BoardTileLayout.BOARD_HEIGHT
        val trayBottom = WordTrayLayout.CENTER_Y - WordTrayLayout.SLOT_HEIGHT / 2f
        assertTrue("The board must sit below the word tray", top < trayBottom)
        assertTrue(BoardTileLayout.BOARD_X >= BattleSceneLayout.BOARD_PANEL_X)
        assertTrue(BoardTileLayout.BOARD_X + BoardTileLayout.BOARD_WIDTH <=
            BattleSceneLayout.BOARD_PANEL_X + BattleSceneLayout.BOARD_PANEL_WIDTH)
    }

    @Test
    fun footerContainsOnlyThePrimaryWordActionAndCenteredMenuControl() {
        val panelRight = BattleSceneLayout.FOOTER_PANEL_X + BattleSceneLayout.FOOTER_PANEL_WIDTH
        val panelTop = BattleSceneLayout.FOOTER_PANEL_Y + BattleSceneLayout.FOOTER_PANEL_HEIGHT
        val barRight = BattleSceneLayout.ACTION_BAR_X + BattleSceneLayout.ACTION_BAR_WIDTH
        val barTop = BattleSceneLayout.ACTION_BAR_Y + BattleSceneLayout.ACTION_BAR_HEIGHT
        assertTrue(BattleSceneLayout.ACTION_BAR_X >= BattleSceneLayout.FOOTER_PANEL_X)
        assertTrue(barRight <= panelRight)
        assertTrue(BattleSceneLayout.ACTION_BAR_Y >= BattleSceneLayout.FOOTER_PANEL_Y)
        assertTrue(barTop <= panelTop)
        assertEquals(BattleSceneLayout.ACTION_BAR_WIDTH, BattleSceneLayout.ATTACK_WIDTH, 0f)
        assertEquals(BattleSceneLayout.MENU_X,
            (BattleSceneLayout.ACTION_BAR_WIDTH - BattleSceneLayout.MENU_WIDTH) / 2f, 0f)
        assertTrue(BattleSceneLayout.LOWER_ROW_Y + BattleSceneLayout.LOWER_ROW_HEIGHT <
            BattleSceneLayout.ATTACK_Y)
    }

    @Test
    fun statusStripSeparatesTheFooterAndLetterBoard() {
        val footerTop = BattleSceneLayout.FOOTER_PANEL_Y + BattleSceneLayout.FOOTER_PANEL_HEIGHT
        val statusBottom = BattleSceneLayout.STATUS_PANEL_Y + BattleSceneLayout.STATUS_PANEL_HEIGHT
        assertTrue(footerTop < BattleSceneLayout.STATUS_PANEL_Y)
        assertTrue(statusBottom < BattleSceneLayout.BOARD_PANEL_Y)
    }

    @Test
    fun headerAndFooterRemainInsidePortraitWorld() {
        assertTrue(BattleSceneLayout.HEADER_PANEL_X >= 0f)
        assertTrue(BattleSceneLayout.HEADER_PANEL_X + BattleSceneLayout.HEADER_PANEL_WIDTH <= 480f)
        assertTrue(BattleSceneLayout.HEADER_PANEL_Y + BattleSceneLayout.HEADER_PANEL_HEIGHT <= 854f)
        assertTrue(BattleSceneLayout.FOOTER_PANEL_Y >= 0f)
    }
}
