package com.pogo.wordbound.game

import com.pogo.wordbound.dictionary.SetWordDictionary
import kotlin.random.Random
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BattleEngineTest {
    private val dictionary = SetWordDictionary(
        listOf("cat", "dog", "word", "story", "quest", "play", "sun", "fox", "tree", "run", "map", "red", "win")
    )

    @Test
    fun boardShapeAndSelectionLimitAreStable() {
        val engine = BattleEngine(dictionary, Random(7))
        assertEquals(4, BattleEngine.COLUMNS)
        assertEquals(5, BattleEngine.ROWS)
        assertEquals(20, engine.tiles.size)
        assertEquals(20, engine.boardForSave().length)
        repeat(BattleEngine.MAX_WORD_LENGTH) { assertTrue(engine.selectTile(it)) }
        assertFalse(engine.selectTile(BattleEngine.MAX_WORD_LENGTH))
        assertEquals(BattleEngine.MAX_WORD_LENGTH, engine.selectedWord.length)
    }

    @Test
    fun legacyThirtyFiveLetterCheckpointIsSafelyRegeneratedForTwentyTiles() {
        val legacyBoard = "ABCDEFGHIJKLMNOPQRSTUVWXYABCDEFGHIJ"
        assertEquals(35, legacyBoard.length)
        val restored = BattleEngine(dictionary, Random(70), initialBoard = legacyBoard)
        assertEquals(20, restored.tiles.size)
        assertEquals(20, restored.boardForSave().length)
        assertTrue(restored.boardForSave().all { it in 'A'..'Z' })
    }

    @Test
    fun selectionUsesTapOrderAndAllowsRemovingEarlierLetters() {
        val engine = BattleEngine(dictionary, Random(8))
        putWord(engine, "CAT", intArrayOf(0, 9, 19))
        assertTrue(engine.selectTile(0))
        assertTrue(engine.selectTile(9))
        assertTrue(engine.selectTile(19))
        assertEquals("CAT", engine.selectedWord)
        assertTrue(engine.canSubmitWord)
        // Tapping the second pick returns it and all picks after it.
        assertTrue(engine.selectTile(17))
        assertEquals("C", engine.selectedWord)
        assertEquals(listOf(0), engine.selectedIndices)

        // Tapping the first remaining pick returns the whole selection.
        assertTrue(engine.selectTile(0))
        assertEquals("", engine.selectedWord)
        assertTrue(engine.selectedIndices.isEmpty())
    }

    @Test
    fun tappingFirstPickedTileReturnsEveryLaterTileToTheBoard() {
        val engine = BattleEngine(dictionary, Random(9))
        putWord(engine, "WHO", intArrayOf(2, 12, 18))
        listOf(2, 12, 27).forEach { assertTrue(engine.selectTile(it)) }
        assertEquals("WHO", engine.selectedWord)

        assertTrue(engine.selectTile(2))

        assertEquals("", engine.selectedWord)
        assertTrue(engine.selectedIndices.isEmpty())
        assertFalse(engine.isSelected(2))
        assertFalse(engine.isSelected(12))
        assertFalse(engine.isSelected(27))
    }

    @Test
    fun validWordEnablesAttackAndTriggersEnemyTurn() {
        val engine = BattleEngine(dictionary, Random(13))
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        engine.selectTile(0)
        assertFalse(engine.canSubmitWord)
        engine.selectTile(17)
        engine.selectTile(34)
        val oldEnemyHealth = engine.enemyHealth
        val oldHeroHealth = engine.heroHealth

        val result = engine.submitWord()

        assertEquals(WordResultKind.ATTACK, result.kind)
        assertEquals(26, result.damage)
        assertTrue(result.enemyDamage > 0)
        assertEquals(oldEnemyHealth - result.damage, engine.enemyHealth)
        assertEquals(oldHeroHealth - result.enemyDamage, engine.heroHealth)
        assertEquals(1, engine.wordsPlayed)
        assertEquals(15, result.manaGained)
        assertEquals(15, engine.mana)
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
    fun aDuplicateWordCannotBeReusedAgainstTheSameEnemy() {
        val engine = BattleEngine(dictionary, Random(23))
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        listOf(0, 9, 19).forEach(engine::selectTile)
        assertEquals(WordResultKind.ATTACK, engine.submitWord().kind)
        putWord(engine, "CAT", intArrayOf(1, 10, 18))
        listOf(1, 18, 33).forEach(engine::selectTile)
        assertFalse(engine.canSubmitWord)
        assertEquals(WordResultKind.ALREADY_USED, engine.submitWord().kind)
    }

    @Test
    fun victoryAwardsRewardsRestoresHealthAndAdvancesEncounter() {
        val engine = BattleEngine(
            dictionary = dictionary,
            random = Random(31),
            initialHeroHealth = 70,
            initialEnemyHealth = 24
        )
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        listOf(0, 17, 34).forEach(engine::selectTile)
        val result = engine.submitWord()
        assertEquals(WordResultKind.VICTORY, result.kind)
        assertEquals(2, engine.wave)
        assertEquals(94, engine.heroHealth)
        assertEquals(18, result.rewardGold)
        assertEquals(31, result.rewardXp)
        assertEquals(18, engine.gold)
        assertEquals(3, engine.potions)
        assertEquals(0, result.enemyDamage)
        assertFalse(engine.isGameOver)
        assertTrue(engine.enemyHealth > 0)
    }

    @Test
    fun spellConsumesManaAndDealsGuaranteedDamage() {
        val engine = BattleEngine(dictionary, Random(34), initialMana = 40, initialEnemyHealth = 20)
        val result = engine.castSpell()
        assertEquals(WordResultKind.VICTORY, result.kind)
        assertEquals(49, result.damage)
        assertEquals(12, engine.mana)
        assertEquals(2, engine.wave)
    }

    @Test
    fun potionHealsAndUsesAnEnemyTurn() {
        val engine = BattleEngine(dictionary, Random(35), initialHeroHealth = 60, initialPotions = 1)
        val result = engine.usePotion()
        assertEquals(WordResultKind.POTION, result.kind)
        assertEquals(38, result.healing)
        assertEquals(0, engine.potions)
        assertTrue(engine.heroHealth < 98)
    }

    @Test
    fun resourcesCannotBeUsedWhenUnavailable() {
        val engine = BattleEngine(dictionary, Random(36))
        assertEquals(WordResultKind.NO_RESOURCE, engine.castSpell().kind)
        assertEquals(WordResultKind.NO_RESOURCE, engine.usePotion().kind)
    }

    @Test
    fun boardAlwaysContainsAtLeastOnePlayableSeedWord() {
        val engine = BattleEngine(dictionary, Random(38))
        val counts = engine.boardForSave().groupingBy { it }.eachCount()
        val hasSeed = listOf("CAT", "DOG", "SUN", "FOX", "MAP", "RUN", "RED", "WIN", "TREE", "PLAY")
            .any { seed -> seed.groupingBy { it }.eachCount().all { (letter, count) -> (counts[letter] ?: 0) >= count } }
        assertTrue(hasSeed)
    }

    @Test
    fun bossEncounterAppearsEveryFifthWave() {
        val engine = BattleEngine(dictionary, Random(39), initialWave = 5)
        assertTrue(engine.enemy.isBoss)
        assertNotEquals(0, engine.enemy.maxHealth)
        assertTrue(engine.enemy.maxHealth > 0)
    }

    @Test
    fun defeatIsTerminal() {
        val engine = BattleEngine(dictionary, Random(41), initialHeroHealth = 1)
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        listOf(0, 17, 34).forEach(engine::selectTile)
        val result = engine.submitWord()
        assertEquals(WordResultKind.DEFEAT, result.kind)
        assertTrue(engine.isGameOver)
        assertEquals(0, engine.heroHealth)
        assertEquals(WordResultKind.DEFEAT, engine.submitWord().kind)
        assertEquals(1, engine.wordsPlayed)
    }

    @Test
    fun corruptedExtremeProgressIsClampedWithoutOverflow() {
        val engine = BattleEngine(
            dictionary = dictionary,
            random = Random(59),
            initialWave = Int.MAX_VALUE,
            initialScore = Int.MAX_VALUE,
            initialGold = Int.MAX_VALUE,
            initialLevel = Int.MAX_VALUE,
            initialExperience = Int.MAX_VALUE,
            initialEnemyHealth = 20
        )
        assertEquals(BattleEngine.MAX_WAVE, engine.wave)
        assertEquals(BattleEngine.MAX_LEVEL, engine.level)
        assertEquals(0, engine.experience)
        assertEquals(
            BattleEngine.BASE_HEALTH + (BattleEngine.MAX_LEVEL - 1) * 8,
            engine.heroMaxHealth
        )

        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        listOf(0, 17, 34).forEach(engine::selectTile)
        assertEquals(WordResultKind.VICTORY, engine.submitWord().kind)
        assertEquals(BattleEngine.MAX_WAVE, engine.wave)
        assertEquals(BattleEngine.MAX_LEVEL, engine.level)
        assertEquals(0, engine.experience)
        assertEquals(Int.MAX_VALUE, engine.score)
        assertEquals(Int.MAX_VALUE, engine.gold)
    }

    @Test
    fun experienceCanReachButNeverOverflowTheMaximumLevel() {
        val engine = BattleEngine(
            dictionary = dictionary,
            random = Random(60),
            initialLevel = BattleEngine.MAX_LEVEL - 1,
            initialExperience = (BattleEngine.MAX_LEVEL - 1) * 50 - 1,
            initialEnemyHealth = 20
        )
        putWord(engine, "CAT", intArrayOf(0, 17, 34))
        listOf(0, 17, 34).forEach(engine::selectTile)

        assertEquals(WordResultKind.VICTORY, engine.submitWord().kind)
        assertEquals(BattleEngine.MAX_LEVEL, engine.level)
        assertEquals(0, engine.experience)
        assertEquals(BattleEngine.BASE_HEALTH + (BattleEngine.MAX_LEVEL - 1) * 8, engine.heroMaxHealth)
    }

    @Test
    fun restartingResetsAllRunProgress() {
        val engine = BattleEngine(
            dictionary, Random(43), initialWave = 5, initialScore = 90, initialGold = 20,
            initialLevel = 3, initialExperience = 35, initialMana = 60, initialPotions = 5
        )
        engine.restart()
        assertEquals(1, engine.wave)
        assertEquals(1, engine.level)
        assertEquals(0, engine.experience)
        assertEquals(BattleEngine.BASE_HEALTH, engine.heroHealth)
        assertEquals(0, engine.score)
        assertEquals(0, engine.gold)
        assertEquals(0, engine.mana)
        assertEquals(2, engine.potions)
        assertFalse(engine.isGameOver)
    }

    @Test
    fun boardCheckpointCanBeRestoredExactly() {
        val first = BattleEngine(dictionary, Random(47))
        val saved = first.boardForSave()
        val restored = BattleEngine(dictionary, Random(48), initialBoard = saved)
        assertEquals(saved, restored.boardForSave())
    }

    @Test
    fun allLettersHaveEqualBaseValueAndDamageScalesWithLength() {
        assertEquals(24, WordScoring.score("CAT"))
        assertEquals(24, WordScoring.score("XYZ"))
        assertEquals(32, WordScoring.score("WORD"))
        assertEquals(40, WordScoring.score("STORY"))
        assertTrue(WordScoring.score("STORY") > WordScoring.score("WORD"))
    }

    @Test
    fun savedWordsRemainDuplicateProtectedAcrossDeviceLocaleChanges() {
        val previousLocale = Locale.getDefault()
        try {
            // This word was saved while the device used an English locale.
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            val engine = BattleEngine(
                SetWordDictionary(listOf("sit")),
                Random(53),
                initialUsedWords = listOf("sit")
            )
            putWord(engine, "SIT", intArrayOf(0, 17, 34))
            listOf(0, 17, 34).forEach(engine::selectTile)

            assertFalse(engine.canSubmitWord)
            assertEquals(WordResultKind.ALREADY_USED, engine.submitWord().kind)
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    private fun putWord(engine: BattleEngine, word: String, indices: IntArray) {
        word.forEachIndexed { index, character -> engine.tiles[indices[index]] = character }
    }
}
