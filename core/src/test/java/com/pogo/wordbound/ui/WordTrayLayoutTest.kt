package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordTrayLayoutTest {
    @Test
    fun eachVisibleWordTileHasItsOwnUndoTarget() {
        val count = 3
        val start = WordTrayLayout.startX(count)
        for (order in 0 until count) {
            val center = start + order * (WordTrayLayout.SLOT_WIDTH + WordTrayLayout.SLOT_GAP) +
                WordTrayLayout.SLOT_WIDTH / 2f
            assertEquals(order, WordTrayLayout.hitTest(center, WordTrayLayout.CENTER_Y, count))
        }
    }

    @Test
    fun maximumLengthWordFitsInsideTheBoardPanelWithEvenMargins() {
        val count = 15
        val width = count * WordTrayLayout.SLOT_WIDTH + (count - 1) * WordTrayLayout.SLOT_GAP
        val start = WordTrayLayout.startX(count)
        val end = start + width
        assertTrue(start >= 24f)
        assertTrue(end <= 456f)
        assertEquals(22f, WordTrayLayout.SLOT_WIDTH, 0f)
        assertEquals(22f, WordTrayLayout.SLOT_HEIGHT, 0f)
        assertEquals(358f, width, 0f)
        assertEquals(240f, start + width / 2f, 0.001f)
        assertEquals(0, WordTrayLayout.hitTest(start + WordTrayLayout.SLOT_WIDTH / 2f, WordTrayLayout.CENTER_Y, count))
        assertEquals(14, WordTrayLayout.hitTest(end - WordTrayLayout.SLOT_WIDTH / 2f, WordTrayLayout.CENTER_Y, count))
    }

    @Test
    fun tapsInTileGapsDoNotAccidentallyUndoANeighbor() {
        val count = 2
        val gapX = WordTrayLayout.startX(count) + WordTrayLayout.SLOT_WIDTH + WordTrayLayout.SLOT_GAP / 2f
        assertNull(WordTrayLayout.hitTest(gapX, WordTrayLayout.CENTER_Y, count))
    }

    @Test
    fun trayRejectsTouchesOutsideItsVerticalAndHorizontalBounds() {
        val count = 5
        val start = WordTrayLayout.startX(count)
        val end = start + count * WordTrayLayout.SLOT_WIDTH + (count - 1) * WordTrayLayout.SLOT_GAP
        assertNull(WordTrayLayout.hitTest(start - 1f, WordTrayLayout.CENTER_Y, count))
        assertNull(WordTrayLayout.hitTest(end + 1f, WordTrayLayout.CENTER_Y, count))
        assertNull(WordTrayLayout.hitTest(240f, 500f, count))
        assertNull(WordTrayLayout.hitTest(240f, WordTrayLayout.CENTER_Y, 0))
    }
}
