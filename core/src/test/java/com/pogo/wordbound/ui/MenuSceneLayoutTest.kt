package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuSceneLayoutTest {
    @Test
    fun menuActionsFitInsideTheirContentPanel() {
        assertTrue(MenuSceneLayout.ACTIONS_X >= MenuSceneLayout.CONTENT_PANEL_X)
        assertTrue(MenuSceneLayout.ACTIONS_X + MenuSceneLayout.ACTIONS_WIDTH <=
            MenuSceneLayout.CONTENT_PANEL_X + MenuSceneLayout.CONTENT_PANEL_WIDTH)
        assertTrue(MenuSceneLayout.ACTIONS_Y >= MenuSceneLayout.CONTENT_PANEL_Y)
        assertTrue(MenuSceneLayout.ACTIONS_Y + MenuSceneLayout.ACTIONS_HEIGHT <=
            MenuSceneLayout.CONTENT_PANEL_Y + MenuSceneLayout.CONTENT_PANEL_HEIGHT)
    }

    @Test
    fun titleAndCharacterHaveClearVerticalSeparation() {
        val titleTop = MenuSceneLayout.TITLE_PANEL_Y + MenuSceneLayout.TITLE_PANEL_HEIGHT
        assertTrue(MenuSceneLayout.CHARACTER_Y > titleTop)
        assertTrue(MenuSceneLayout.TITLE_PANEL_X >= 0f &&
            MenuSceneLayout.TITLE_PANEL_X + MenuSceneLayout.TITLE_PANEL_WIDTH <= 480f)
        assertTrue(MenuSceneLayout.CHARACTER_X + MenuSceneLayout.CHARACTER_SIZE <= 480f)
        assertTrue(MenuSceneLayout.CHARACTER_Y + MenuSceneLayout.CHARACTER_SIZE <= 854f)
    }

    @Test
    fun statisticsPanelJoinsTheMainContentWithoutClipping() {
        assertTrue(MenuSceneLayout.STATS_PANEL_X >= 0f)
        assertTrue(MenuSceneLayout.STATS_PANEL_X + MenuSceneLayout.STATS_PANEL_WIDTH <= 480f)
        assertTrue("Stats panel must fit 48px top and bottom NinePatch borders",
            MenuSceneLayout.STATS_PANEL_HEIGHT >= 96f)
        assertEquals(MenuSceneLayout.CONTENT_PANEL_Y,
            MenuSceneLayout.STATS_PANEL_Y + MenuSceneLayout.STATS_PANEL_HEIGHT, 0f)
    }
}
