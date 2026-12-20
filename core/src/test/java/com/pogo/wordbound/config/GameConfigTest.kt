package com.pogo.wordbound.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameConfigTest {
    @Test
    fun `virtual world uses a 16 by 9 aspect ratio`() {
        assertEquals(16f / 9f, GameConfig.aspectRatio, 0.0001f)
    }

    @Test
    fun `virtual world dimensions are landscape`() {
        assertTrue(GameConfig.WORLD_WIDTH > GameConfig.WORLD_HEIGHT)
    }

    @Test
    fun `game title is set`() {
        assertEquals("Pogo: Wordbound", GameConfig.TITLE)
    }
}
