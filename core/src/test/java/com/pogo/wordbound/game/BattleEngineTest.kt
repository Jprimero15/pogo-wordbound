package com.pogo.wordbound.game

import com.pogo.wordbound.dictionary.SetWordDictionary
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BattleEngineTest {
    private val dictionary = SetWordDictionary(
        listOf("cat", "dog", "word", "story", "quest", "play", "sun", "fox")
    )

    @Test
    fun boardUsesFiveColumnsAndSevenRows() {
        assertEquals(5, BattleEngine.COLUMNS)
        assertEquals(7, BattleEngine.ROWS)
        assertEquals(35, BattleEngine.TILE_COUNT)
    }

    @Test
    fun lettersCanBeSelectedFromAnywhereInTapOrder() {
        val engine = BattleEngine(dictionary, Random(7))
        putWord(engine, "CAT", intArrayOf(0, 17, 34))

        assertTrue(engine.selectTile(0))
        assertTrue(engine.selectTile(17))
        assertTrue(engine.selectTile(34))
        assertEquals("CAT", engine.selectedWord)
        assertTrue(engine.canSubmitWord)
    }

    @Test
    fun tappingAnySelectedTileRemovesItAndRebuildsTheWord() {
        val engine = BattleEngine(dictionary, Random(8))
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        engine.selectTile(0)
        engine.selectTile(17)
        engine.selectTile(34)

        assertTrue(engine.selectTile(17))
        assertEquals("CT", engine.selectedWord)
        assertFalse(engine.canSubmitWord)
        assertEquals(listOf(0, 34), engine.selectedIndices)
    }

    @Test
    fun validWordEnablesAttackAndDamagesEnemy() {
        val engine = BattleEngine(dictionary, Random(13))
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        engine.selectTile(0)
        assertFalse(engine.canSubmitWord)
        engine.selectTile(17)
        engine.selectTile(34)
        assertTrue(engine.canSubmitWord)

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
        putWord(engine, "XYZ", intArrayOf(0, 17, 34))
        engine.selectTile(0)
        engine.selectTile(17)
        engine.selectTile(34)
        val oldEnemyHealth = engine.enemyHealth
        val oldHeroHealth = engine.heroHealth

        val result = engine.submitWord()

        assertEquals(WordResultKind.NOT_A_WORD, result.kind)
        assertEquals(oldEnemyHealth, engine.enemyHealth)
        assertEquals(oldHeroHealth, engine.heroHealth)
        assertEquals(0, engine.wordsPlayed)
    }

    @Test
    fun duplicateWordCannotBeUsedTwiceInTheSameFight() {
        val engine = BattleEngine(dictionary, Random(23))
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        engine.selectTile(0)
        engine.selectTile(17)
        engine.selectTile(34)
        assertTrue(engine.canSubmitWord)
        assertEquals(WordResultKind.ATTACK, engine.submitWord().kind)

        putWord(engine, "CAT", intArrayOf(1, 18, 33))
        engine.selectTile(1)
        engine.selectTile(18)
        engine.selectTile(33)
        assertFalse(engine.canSubmitWord)
        assertEquals(WordResultKind.ALREADY_USED, engine.submitWord().kind)
    }

    @Test
    fun everyLetterHasEqualValueAndOnlyWordLengthChangesDamage() {
        assertEquals(24, WordScoring.score("CAT"))
        assertEquals(24, WordScoring.score("XYZ"))
        assertEquals(32, WordScoring.score("WORD"))
        assertEquals(40, WordScoring.score("STORY"))
        assertTrue(WordScoring.score("STORY") > WordScoring.score("WORD"))
    }

    @Test
    fun victoryAdvancesWaveAwardsGoldAndRestoresHealthWithoutEnemyTurn() {
        val engine = BattleEngine(
            dictionary = dictionary,
            random = Random(31),
            initialHeroHealth = 70,
            initialEnemyHealth = 24
        )
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        engine.selectTile(0)
        engine.selectTile(17)
        engine.selectTile(34)

        val result = engine.submitWord()

        assertEquals(WordResultKind.VICTORY, result.kind)
        assertEquals(2, engine.wave)
        assertEquals(88, engine.heroHealth)
        assertEquals(15, engine.gold)
        assertEquals(0, result.enemyDamage)
        assertEquals(0, engine.selectedIndices.size)
        assertFalse(engine.isGameOver)
    }

    @Test
    fun defeatIsTerminalAndCannotApplyAnotherEnemyTurn() {
        val engine = BattleEngine(
            dictionary = dictionary,
            random = Random(37),
            initialHeroHealth = 1
        )
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        engine.selectTile(0)
        engine.selectTile(17)
        engine.selectTile(34)

        val first = engine.submitWord()
        val second = engine.submitWord()

        assertEquals(WordResultKind.DEFEAT, first.kind)
        assertTrue(engine.isGameOver)
        assertEquals(0, engine.heroHealth)
        assertEquals(WordResultKind.DEFEAT, second.kind)
        assertEquals(1, engine.wordsPlayed)
    }

    @Test
    fun invalidIndicesAndSelectionsBeyondWordLimitAreRejected() {
        val engine = BattleEngine(dictionary, Random(41))
        assertFalse(engine.selectTile(-1))
        assertFalse(engine.selectTile(BattleEngine.TILE_COUNT))
        repeat(BattleEngine.MAX_WORD_LENGTH) { index ->
            assertTrue(engine.selectTile(index))
        }
        assertFalse(engine.selectTile(BattleEngine.MAX_WORD_LENGTH))
        assertEquals(BattleEngine.MAX_WORD_LENGTH, engine.selectedWord.length)
    }

    @Test
    fun restartRestoresInitialAdventureState() {
        val engine = BattleEngine(dictionary, Random(43), initialWave = 3, initialScore = 90, initialGold = 20)
        engine.restart()

        assertEquals(1, engine.wave)
        assertEquals(100, engine.heroHealth)
        assertEquals(0, engine.score)
        assertEquals(0, engine.gold)
        assertEquals(0, engine.wordsPlayed)
        assertFalse(engine.isGameOver)
        assertTrue(engine.selectedWord.isEmpty())
    }

    private fun putWord(engine: BattleEngine, word: String, indices: IntArray) {
        word.forEachIndexed { i, character -> engine.tiles[indices[i]] = character }
    }
}
