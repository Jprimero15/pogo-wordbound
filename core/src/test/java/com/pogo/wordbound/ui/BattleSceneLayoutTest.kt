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
    fun centeredFiveBySevenBoardLeavesUsableSideSlotsOnBothSides() {
        val boardLeft = BoardTileLayout.BOARD_X
        val boardRight = boardLeft + BoardTileLayout.BOARD_WIDTH
        val panelRight = BattleSceneLayout.BOARD_PANEL_X + BattleSceneLayout.BOARD_PANEL_WIDTH
        assertTrue(BattleSceneLayout.LEFT_SIDE_SLOT_X >= BattleSceneLayout.BOARD_PANEL_X)
        assertTrue(BattleSceneLayout.LEFT_SIDE_SLOT_X + BattleSceneLayout.SIDE_SLOT_WIDTH < boardLeft)
        assertTrue(boardRight < BattleSceneLayout.RIGHT_SIDE_SLOT_X)
        assertTrue(BattleSceneLayout.RIGHT_SIDE_SLOT_X + BattleSceneLayout.SIDE_SLOT_WIDTH <= panelRight)
        assertEquals(BoardTileLayout.BOARD_Y, BattleSceneLayout.SIDE_SLOT_Y, 0f)
        assertEquals(BoardTileLayout.BOARD_HEIGHT, BattleSceneLayout.SIDE_SLOT_HEIGHT, 0f)
        assertEquals(18.5f, boardLeft - (BattleSceneLayout.LEFT_SIDE_SLOT_X + BattleSceneLayout.SIDE_SLOT_WIDTH), 0f)
        assertEquals(18.5f, BattleSceneLayout.RIGHT_SIDE_SLOT_X - boardRight, 0f)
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
        assertTrue(BattleSceneLayout.MENU_X + BattleSceneLayout.MENU_WIDTH <=
            BattleSceneLayout.ACTION_BAR_WIDTH)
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
