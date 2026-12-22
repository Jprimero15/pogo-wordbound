package com.pogo.wordbound.rendering

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CharacterAnimationLayoutTest {
    @Test
    fun hitAnimationHasPriorityOverAttackAndRun() {
        assertEquals(
            CharacterAnimationLayout.HIT_ROW,
            CharacterAnimationLayout.heroRow(hit = true, attacking = true, running = true)
        )
    }

    @Test
    fun attackAnimationHasPriorityOverRun() {
        assertEquals(
            CharacterAnimationLayout.ATTACK_ROW,
            CharacterAnimationLayout.heroRow(hit = false, attacking = true, running = true)
        )
    }

    @Test
    fun movementAndIdleStatesUseTheirDedicatedRows() {
        assertEquals(CharacterAnimationLayout.RUN_ROW,
            CharacterAnimationLayout.heroRow(hit = false, attacking = false, running = true))
        assertEquals(CharacterAnimationLayout.IDLE_ROW,
            CharacterAnimationLayout.heroRow(hit = false, attacking = false, running = false))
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
