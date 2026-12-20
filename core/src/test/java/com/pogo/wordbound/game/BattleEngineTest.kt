package com.pogo.wordbound.game

import com.pogo.wordbound.dictionary.SetWordDictionary
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BattleEngineTest {
    private val featuredWords = listOf(
        "STORY", "MAGIC", "QUEST", "PANDA", "WORD", "PLAY",
        "SHINE", "BRAVE", "SPARK", "GLOW", "WISDOM", "ORACLE", "FABLE"
    )

    @Test
    fun generatedBoardAlwaysContainsAConnectedDictionaryWord() {
        val engine = BattleEngine(SetWordDictionary(featuredWords), Random(42))

        assertTrue(engine.featuredWord in featuredWords)
        selectFeaturedWord(engine)
        assertEquals(engine.featuredWord, engine.selectedWord)
    }

    @Test
    fun nonAdjacentTilesCannotBeJoined() {
        val engine = BattleEngine(SetWordDictionary(featuredWords), Random(7))
        val first = engine.featuredStartIndex
        assertTrue(engine.selectTile(first))
        assertFalse(engine.selectTile(first + 2))
        assertEquals(1, engine.selectedIndices.size)
    }

    @Test
    fun validWordDamagesEnemyAndTriggersEnemyTurn() {
        val engine = BattleEngine(SetWordDictionary(featuredWords), Random(13))
        selectFeaturedWord(engine)
        val oldEnemyHealth = engine.enemyHealth
        val oldHeroHealth = engine.heroHealth

        val result = engine.submitWord()

        assertEquals(WordResultKind.ATTACK, result.kind)
        assertTrue(result.damage > 0)
        assertTrue(engine.enemyHealth < oldEnemyHealth)
        assertTrue(engine.heroHealth < oldHeroHealth)
        assertEquals(1, engine.wordsPlayed)
        assertTrue(engine.selectedWord.isEmpty())
    }

    @Test
    fun invalidWordDoesNotGiveEnemyAFreeTurn() {
        val engine = BattleEngine(SetWordDictionary(emptyList()), Random(21))
        val first = engine.featuredStartIndex
        repeat(3) { offset -> engine.selectTile(first + offset) }
        val oldEnemyHealth = engine.enemyHealth
        val oldHeroHealth = engine.heroHealth

        val result = engine.submitWord()

        assertEquals(WordResultKind.NOT_A_WORD, result.kind)
        assertEquals(oldEnemyHealth, engine.enemyHealth)
        assertEquals(oldHeroHealth, engine.heroHealth)
        assertEquals(0, engine.wordsPlayed)
    }

    @Test
    fun longerWordsScoreMoreThanShortWords() {
        assertTrue(WordScoring.score("WORD") > WordScoring.score("CAT"))
        assertTrue(WordScoring.score("STORY") > WordScoring.score("WORD"))
    }

    private fun selectFeaturedWord(engine: BattleEngine) {
        engine.featuredWord.indices.forEach { offset ->
            assertTrue(engine.selectTile(engine.featuredStartIndex + offset))
        }
    }
}
