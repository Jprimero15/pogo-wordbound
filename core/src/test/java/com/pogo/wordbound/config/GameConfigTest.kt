package com.pogo.wordbound.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameConfigTest {
    @Test
    fun `virtual world uses a portrait aspect ratio`() {
        assertEquals(480f / 854f, GameConfig.aspectRatio, 0.0001f)
    }

    @Test
    fun `virtual world dimensions are portrait`() {
        assertTrue(GameConfig.WORLD_HEIGHT > GameConfig.WORLD_WIDTH)
    }

    @Test
    fun `battle board matches the seven across by five down reference`() {
        assertEquals(7, GameConfig.BOARD_COLUMNS)
        assertEquals(5, GameConfig.BOARD_ROWS)
        assertEquals(35, GameConfig.BOARD_COLUMNS * GameConfig.BOARD_ROWS)
    }

    @Test
    fun `game title is set`() {
        assertEquals("Pogo: Wordbound", GameConfig.TITLE)
    }
}
