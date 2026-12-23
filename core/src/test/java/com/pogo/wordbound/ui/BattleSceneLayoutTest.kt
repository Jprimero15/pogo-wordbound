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
    fun centeredFourByFiveBoardHasLargeCellsAndClearTraySpace() {
        assertEquals(4, BoardTileLayout.COLUMNS)
        assertEquals(5, BoardTileLayout.ROWS)
        assertEquals(20, BoardTileLayout.TILE_COUNT)
        assertEquals(306f, BoardTileLayout.BOARD_WIDTH, 0f)
        assertEquals(376f, BoardTileLayout.BOARD_HEIGHT, 0f)
        assertEquals(87f, BoardTileLayout.BOARD_X, 0f)
        assertEquals(144f, BoardTileLayout.BOARD_Y, 0f)
        val top = BoardTileLayout.BOARD_Y + BoardTileLayout.BOARD_HEIGHT
        val trayBottom = WordTrayLayout.CENTER_Y - WordTrayLayout.SLOT_HEIGHT / 2f
        assertEquals(17f, trayBottom - top, 0f)
        assertTrue("The board must sit below the word tray", top < trayBottom)
        assertTrue(BoardTileLayout.BOARD_X >= BattleSceneLayout.BOARD_PANEL_X)
        assertTrue(BoardTileLayout.BOARD_X + BoardTileLayout.BOARD_WIDTH <=
            BattleSceneLayout.BOARD_PANEL_X + BattleSceneLayout.BOARD_PANEL_WIDTH)
    }

    @Test
    fun maximumLengthWordTrayFitsInsideItsPlank() {
        val count = 15
        assertEquals(22f, WordTrayLayout.SLOT_WIDTH, 0f)
        assertEquals(22f, WordTrayLayout.SLOT_HEIGHT, 0f)
        val width = count * WordTrayLayout.SLOT_WIDTH + (count - 1) * WordTrayLayout.SLOT_GAP
        assertEquals(358f, width, 0f)
        val start = WordTrayLayout.startX(count)
        val width = count * WordTrayLayout.SLOT_WIDTH + (count - 1) * WordTrayLayout.SLOT_GAP
        assertTrue(start >= BattleSceneLayout.WORD_TRAY_PANEL_X)
        assertTrue(start + width <= BattleSceneLayout.WORD_TRAY_PANEL_X +
            BattleSceneLayout.WORD_TRAY_PANEL_WIDTH)
    }

    @Test
    fun footerPlacesClearAttackAndWordsCounterCleanlyWithoutOverlap() {
        val clearLeft = BattleSceneLayout.ACTION_BAR_X + BattleSceneLayout.CLEAR_X
        val clearRight = clearLeft + BattleSceneLayout.CLEAR_WIDTH
        val attackLeft = BattleSceneLayout.ACTION_BAR_X + BattleSceneLayout.ATTACK_X
        val attackRight = attackLeft + BattleSceneLayout.ATTACK_WIDTH
        val wordsLeft = BattleSceneLayout.WORDS_PANEL_X
        val wordsRight = wordsLeft + BattleSceneLayout.WORDS_PANEL_WIDTH
        assertTrue(clearLeft >= 0f)
        assertTrue(clearRight < attackLeft)
        assertTrue(attackRight < wordsLeft)
        assertTrue(wordsRight <= 480f)
        assertTrue(BattleSceneLayout.ACTION_BAR_Y >= 0f)
    }

    @Test
    fun statusStripSeparatesTheFooterAndLetterBoard() {
        val footerTop = BattleSceneLayout.FOOTER_PANEL_Y + BattleSceneLayout.FOOTER_PANEL_HEIGHT
        val statusTop = BattleSceneLayout.STATUS_PANEL_Y + BattleSceneLayout.STATUS_PANEL_HEIGHT
        assertTrue(footerTop < BattleSceneLayout.STATUS_PANEL_Y)
        assertTrue(statusTop < BattleSceneLayout.BOARD_PANEL_Y)
    }

    @Test
    fun pauseButtonClearsTheLeftBoardEdge() {
        assertTrue(BattleSceneLayout.PAUSE_X >= 0f)
        assertTrue(BattleSceneLayout.PAUSE_X + BattleSceneLayout.PAUSE_SIZE < BattleSceneLayout.BOARD_PANEL_X)
    }

    @Test
    fun nameplatesAndPortraitsStaySideBySideWithCenterBadge() {
        val badgeLeft = BattleSceneLayout.HEADER_PANEL_X
        val badgeRight = badgeLeft + BattleSceneLayout.HEADER_PANEL_WIDTH
        assertTrue(BattleSceneLayout.HERO_PORTRAIT_X >= 0f)
        assertTrue(BattleSceneLayout.HERO_NAMEPLATE_X + BattleSceneLayout.HERO_NAMEPLATE_WIDTH < badgeLeft)
        assertTrue(BattleSceneLayout.ENEMY_NAMEPLATE_X > badgeRight)
        assertTrue(BattleSceneLayout.ENEMY_PORTRAIT_X + BattleSceneLayout.ENEMY_PORTRAIT_SIZE <= 480f)
        assertTrue(BattleSceneLayout.HERO_HP_Y + BattleSceneLayout.HERO_HP_HEIGHT <= BattleSceneLayout.HERO_NAMEPLATE_Y)
        assertTrue(BattleSceneLayout.ENEMY_HP_Y + BattleSceneLayout.ENEMY_HP_HEIGHT <= BattleSceneLayout.ENEMY_NAMEPLATE_Y)
    }

    @Test
    fun headerAndFooterRemainInsidePortraitWorld() {
        assertTrue(BattleSceneLayout.HEADER_PANEL_X >= 0f)
        assertTrue(BattleSceneLayout.HEADER_PANEL_X + BattleSceneLayout.HEADER_PANEL_WIDTH <= 480f)
        assertTrue(BattleSceneLayout.HEADER_PANEL_Y + BattleSceneLayout.HEADER_PANEL_HEIGHT <= 854f)
        assertTrue(BattleSceneLayout.FOOTER_PANEL_Y >= 0f)
    }
}
