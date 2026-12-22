package com.pogo.wordbound.rendering

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterAnimationLayoutTest {
    @Test
    fun heroAlwaysFacesEastDuringIdleAttackAndHitPresentation() {
        // These action states intentionally share a direction row. Lunge/recoil
        // communicates the action without turning Pogo away from the opponent.
        val idleRow = CharacterAnimationLayout.heroFacingRow()
        val attackRow = CharacterAnimationLayout.heroFacingRow()
        val hitRow = CharacterAnimationLayout.heroFacingRow()
        assertEquals(CharacterAnimationLayout.HERO_EAST_ROW, idleRow)
        assertEquals(idleRow, attackRow)
        assertEquals(idleRow, hitRow)
    }

    @Test
    fun wolfFacesWestAndBlinksWithoutChangingItsDirection() {
        assertEquals(CharacterAnimationLayout.WOLF_WEST_ROW,
            CharacterAnimationLayout.wolfFacingRow())
        assertEquals(CharacterAnimationLayout.WOLF_WEST_ROW + CharacterAnimationLayout.BLINK_ROW_OFFSET,
            CharacterAnimationLayout.wolfFacingRow(blink = true))
    }

    @Test
    fun heroBlinkUsesTheMatchingEastFacingRow() {
        assertEquals(CharacterAnimationLayout.HERO_EAST_ROW + CharacterAnimationLayout.BLINK_ROW_OFFSET,
            CharacterAnimationLayout.heroFacingRow(blink = true))
    }

    @Test
    fun animationFramesAdvanceAndWrapDeterministically() {
        assertEquals(0, CharacterAnimationLayout.frameAt(0f, 4f))
        assertEquals(1, CharacterAnimationLayout.frameAt(0.25f, 4f))
        assertEquals(3, CharacterAnimationLayout.frameAt(0.99f, 4f))
        assertEquals(4, CharacterAnimationLayout.frameAt(1f, 4f))
        assertEquals(7, CharacterAnimationLayout.frameAt(1.99f, 4f))
        assertEquals(0, CharacterAnimationLayout.frameAt(2f, 4f))
        assertEquals(0, CharacterAnimationLayout.frameAt(-1f, 4f))
    }

    @Test
    fun hugeFiniteAnimationTimesStillProduceAnInRangeFrame() {
        assertTrue(CharacterAnimationLayout.frameAt(Float.MAX_VALUE, 7f, 12) in 0 until 12)
    }

    @Test
    fun invalidFrameCountsAndRatesAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            CharacterAnimationLayout.frameAt(0f, 4f, 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CharacterAnimationLayout.frameAt(0f, 0f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CharacterAnimationLayout.frameAt(Float.NaN, 4f)
        }
    }
}
