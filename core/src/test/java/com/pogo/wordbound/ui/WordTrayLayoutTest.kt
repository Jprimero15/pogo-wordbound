package com.pogo.wordbound.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun trayTargetsAreCenteredForLongWordsAndRejectOutsideTouches() {
        val count = 15
        val start = WordTrayLayout.startX(count)
        assertEquals(0, WordTrayLayout.hitTest(start + 12f, WordTrayLayout.CENTER_Y, count))
        assertEquals(14, WordTrayLayout.hitTest(start + 14 * 26f + 12f, WordTrayLayout.CENTER_Y, count))
        assertNull(WordTrayLayout.hitTest(240f, 500f, count))
        assertNull(WordTrayLayout.hitTest(240f, WordTrayLayout.CENTER_Y, 0))
    }

    @Test
    fun tapsInTileGapsDoNotAccidentallyUndoANeighbor() {
        val count = 2
        val gapX = WordTrayLayout.startX(count) + WordTrayLayout.SLOT_WIDTH + WordTrayLayout.SLOT_GAP / 2f
        assertNull(WordTrayLayout.hitTest(gapX, WordTrayLayout.CENTER_Y, count))
    }
}
