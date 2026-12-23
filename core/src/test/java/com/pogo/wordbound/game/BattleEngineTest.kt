package com.pogo.wordbound.game

import com.pogo.wordbound.dictionary.SetWordDictionary
import com.pogo.wordbound.dictionary.WordDictionary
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
    fun firstEncounterIntroducesShadowWolf() {
        val engine = BattleEngine(dictionary, Random(6))
        assertEquals("Shadow Wolf", engine.enemy.name)
        assertTrue(engine.enemy.maxHealth > 0)
    }

    @Test
    fun fourByFiveBoardShapeAndSelectionLimitAreStable() {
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
        val legacyBoard = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHI"
        assertEquals(35, legacyBoard.length)
        val restored = BattleEngine(dictionary, Random(70), initialBoard = legacyBoard)
        assertEquals(20, restored.tiles.size)
        assertEquals(20, restored.boardForSave().length)
        assertTrue(restored.boardForSave().all { it in 'A'..'Z' })
    }

    @Test
    fun restoringAValidButUnplayableCheckpointRepairsAPlayableWord() {
        val deadBoard = "B".repeat(BattleEngine.TILE_COUNT)
        val restored = BattleEngine(dictionary, Random(68), initialBoard = deadBoard)
        val counts = restored.boardForSave().groupingBy { it }.eachCount()
        assertTrue(
            "A valid-shape checkpoint must not restore a soft-locked board",
            hasPlayableDictionaryWord(restored.boardForSave(), dictionary, emptySet())
        )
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
        assertTrue(engine.selectTile(9))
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
        listOf(2, 12, 18).forEach { assertTrue(engine.selectTile(it)) }
        assertEquals("WHO", engine.selectedWord)

        assertTrue(engine.selectTile(2))

        assertEquals("", engine.selectedWord)
        assertTrue(engine.selectedIndices.isEmpty())
        assertFalse(engine.isSelected(2))
        assertFalse(engine.isSelected(12))
        assertFalse(engine.isSelected(18))
    }

    @Test
    fun validWordEnablesAttackAndTriggersEnemyTurn() {
        val engine = BattleEngine(dictionary, Random(13))
        putWord(engine, "CAT", intArrayOf(0, 9, 19))
        engine.selectTile(0)
        assertFalse(engine.canSubmitWord)
        engine.selectTile(9)
        engine.selectTile(19)
        val oldEnemyHealth = engine.enemyHealth
        val oldHeroHealth = engine.heroHealth

        val result = engine.submitWord()

        assertEquals(WordResultKind.ATTACK, result.kind)
        assertEquals(26, result.damage)
        assertTrue(result.enemyDamage > 0)
        assertEquals(oldEnemyHealth - result.damage, engine.enemyHealth)
        assertEquals(oldHeroHealth - result.enemyDamage, engine.heroHealth)
        assertEquals(1, engine.wordsPlayed)
        assertTrue(engine.selectedWord.isEmpty())
    }

    @Test
    fun validWordRefillsOnlyConsumedTilesAndChangesTheirLetters() {
        val engine = BattleEngine(dictionary, Random(131))
        val consumed = intArrayOf(0, 9, 19)
        putWord(engine, "CAT", consumed)
        val before = engine.tiles.copyOf()
        consumed.forEach(engine::selectTile)

        assertEquals(WordResultKind.ATTACK, engine.submitWord().kind)

        val consumedSet = consumed.toSet()
        engine.tiles.indices.filterNot { it in consumedSet }.forEach { index ->
            assertEquals("Untouched tile $index must be preserved", before[index], engine.tiles[index])
        }
        consumed.forEach { index ->
            assertNotEquals("Consumed tile $index must be refilled", before[index], engine.tiles[index])
        }
        assertTrue(engine.selectedIndices.isEmpty())
        assertTrue(engine.selectedWord.isEmpty())
    }

    @Test
    fun heavyStrikeCounterSurvivesSaveAndResumesAtTheCorrectTurn() {
        val heavyCycle = BattleEngine(
            dictionary, Random(333), initialEnemyTurns = 2, initialEnemyHealth = Int.MAX_VALUE
        )
        val freshCycle = BattleEngine(
            dictionary, Random(333), initialEnemyTurns = 0, initialEnemyHealth = Int.MAX_VALUE
        )
        listOf(heavyCycle, freshCycle).forEach { engine ->
            putWord(engine, "CAT", intArrayOf(0, 9, 19))
            listOf(0, 9, 19).forEach(engine::selectTile)
        }

        assertTrue(heavyCycle.heavyStrikeWarning)
        assertFalse(freshCycle.heavyStrikeWarning)
        val heavyDamage = heavyCycle.submitWord().enemyDamage
        val regularDamage = freshCycle.submitWord().enemyDamage
        assertFalse(heavyCycle.heavyStrikeWarning)
        assertFalse(freshCycle.heavyStrikeWarning)

        assertEquals(5, heavyDamage - regularDamage)
        assertEquals(0, heavyCycle.enemyTurnsForSave)
        assertEquals(1, freshCycle.enemyTurnsForSave)
    }

    @Test
    fun invalidWordDoesNotGiveEnemyAFreeTurn() {
        val engine = BattleEngine(SetWordDictionary(emptyList()), Random(21))
        putWord(engine, "XYZ", intArrayOf(0, 9, 19))
        engine.selectTile(0)
        engine.selectTile(9)
        engine.selectTile(19)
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
        putWord(engine, "CAT", intArrayOf(0, 9, 19))
        listOf(0, 9, 19).forEach(engine::selectTile)
        assertEquals(WordResultKind.ATTACK, engine.submitWord().kind)
        putWord(engine, "CAT", intArrayOf(1, 10, 18))
        listOf(1, 10, 18).forEach(engine::selectTile)
        assertTrue(engine.selectedWordAlreadyUsed)
        assertFalse(engine.canSubmitWord)
        assertEquals(WordResultKind.ALREADY_USED, engine.submitWord().kind)
    }

    @Test
    fun victoryAwardsRewardsAndDefersEncounterUntilContinue() {
        val engine = BattleEngine(
            dictionary = dictionary,
            random = Random(31),
            initialHeroHealth = 70,
            initialEnemyHealth = 24
        )
        val consumed = intArrayOf(0, 9, 19)
        putWord(engine, "CAT", consumed)
        val before = engine.tiles.copyOf()
        consumed.forEach(engine::selectTile)
        val result = engine.submitWord()
        assertEquals(WordResultKind.VICTORY, result.kind)
        val consumedSet = consumed.toSet()
        engine.tiles.indices.filterNot { it in consumedSet }.forEach { index ->
            assertEquals("Victory must preserve tile $index", before[index], engine.tiles[index])
        }
        consumed.forEach { index ->
            assertNotEquals("Winning word tile $index must be refilled", before[index], engine.tiles[index])
        }
        assertEquals(1, engine.wave)
        assertEquals("Shadow Wolf", engine.enemy.name)
        assertEquals(0, engine.enemyHealth)
        assertEquals(2, engine.checkpointWave)
        assertFalse(engine.canSubmitWord)
        assertFalse(engine.selectTile(4))
        val goldAfterVictory = engine.gold
        assertEquals(WordResultKind.VICTORY, engine.submitWord().kind)
        assertEquals(goldAfterVictory, engine.gold)
        assertTrue(engine.advanceWave())
        assertFalse(engine.advanceWave())
        assertEquals(2, engine.wave)
        assertEquals("Mossback", engine.enemy.name)
        assertTrue(engine.enemyHealth > 0)
        assertEquals(94, engine.heroHealth)
        assertEquals(18, result.rewardGold)
        assertEquals(31, result.rewardXp)
        assertEquals(18, engine.gold)
        assertEquals(0, result.enemyDamage)
        assertFalse(engine.isGameOver)
    }

    @Test
    fun tileRefillRestoresAPlayableSeedWithoutChangingUntouchedCells() {
        // Construct a deliberately dead board except for the word being played.
        // A zero-valued RNG makes all three replacement letters identical before
        // the seed safeguard runs, so this exercises the fallback deterministically.
        val board = CharArray(BattleEngine.TILE_COUNT) { 'B' }
        board[0] = 'C'
        board[1] = 'A'
        board[2] = 'T'
        val engine = BattleEngine(
            dictionary = dictionary,
            random = object : Random() {
                override fun nextBits(bitCount: Int): Int = 0
            },
            initialBoard = String(board)
        )

        listOf(0, 1, 2).forEach(engine::selectTile)
        assertEquals(WordResultKind.ATTACK, engine.submitWord().kind)

        val untouchedCellsStayedStable = engine.tiles.indices
            .filter { it !in setOf(0, 1, 2) }
            .all { engine.tiles[it] == 'B' }
        assertTrue("Refilling must not alter cells outside the submitted word", untouchedCellsStayedStable)

        val replacementCounts = listOf(0, 1, 2)
            .map { engine.tiles[it] }
            .groupingBy { it }
            .eachCount()
        val playableSeeds = listOf("DOG", "SUN", "FOX", "MAP", "RUN", "RED", "WIN")
        assertTrue(
            "A refill must leave a dictionary-approved playable seed in the consumed cells",
            playableSeeds.any { seed ->
                seed.groupingBy { it }.eachCount().all { (letter, count) ->
                    (replacementCounts[letter] ?: 0) >= count
                }
            }
        )
    }

    @Test
    fun boardAlwaysContainsAtLeastOnePlayableSeedWord() {
        val engine = BattleEngine(dictionary, Random(38))
        assertTrue(hasPlayableDictionaryWord(engine.boardForSave(), dictionary, emptySet()))
    }

    @Test
    fun refillGuaranteeCanUseAnyUnusedDictionaryWord() {
        val expandedDictionary = SetWordDictionary(listOf("cat", "xyz"))
        val board = CharArray(BattleEngine.TILE_COUNT) { 'B' }.apply {
            this[0] = 'C'
            this[1] = 'A'
            this[2] = 'T'
        }
        val engine = BattleEngine(expandedDictionary, Random(138), initialBoard = String(board))
        listOf(0, 1, 2).forEach(engine::selectTile)

        assertEquals(WordResultKind.ATTACK, engine.submitWord().kind)
        assertTrue(hasPlayableDictionaryWord(String(engine.tiles), expandedDictionary, setOf("cat")))
        assertTrue(engine.tiles.sliceArray(0..2).toSet().containsAll(setOf('X', 'Y', 'Z')))
        for (index in 3 until BattleEngine.TILE_COUNT) assertEquals('B', engine.tiles[index])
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
        putWord(engine, "CAT", intArrayOf(0, 9, 19))
        listOf(0, 9, 19).forEach(engine::selectTile)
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

        putWord(engine, "CAT", intArrayOf(0, 9, 19))
        listOf(0, 9, 19).forEach(engine::selectTile)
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
        putWord(engine, "CAT", intArrayOf(0, 9, 19))
        listOf(0, 9, 19).forEach(engine::selectTile)

        assertEquals(WordResultKind.VICTORY, engine.submitWord().kind)
        assertEquals(BattleEngine.MAX_LEVEL, engine.level)
        assertEquals(0, engine.experience)
        assertEquals(BattleEngine.BASE_HEALTH + (BattleEngine.MAX_LEVEL - 1) * 8, engine.heroMaxHealth)
    }

    @Test
    fun restartingResetsAllRunProgress() {
        val engine = BattleEngine(
            dictionary, Random(43), initialWave = 5, initialScore = 90, initialGold = 20,
            initialLevel = 3, initialExperience = 35
        )
        engine.restart()
        assertEquals(1, engine.wave)
        assertEquals(1, engine.level)
        assertEquals(0, engine.experience)
        assertEquals(BattleEngine.BASE_HEALTH, engine.heroHealth)
        assertEquals(0, engine.score)
        assertEquals(0, engine.gold)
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
            putWord(engine, "SIT", intArrayOf(0, 9, 19))
            listOf(0, 9, 19).forEach(engine::selectTile)

            assertFalse(engine.canSubmitWord)
            assertEquals(WordResultKind.ALREADY_USED, engine.submitWord().kind)
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    @Test
    fun shadowWolfKeepsItsDedicatedSpriteKeyOnLaterWaves() {
        val waveOne = BattleEngine(dictionary = SetWordDictionary(listOf("cat")), random = Random(1), initialWave = 1)
        val waveNine = BattleEngine(dictionary = SetWordDictionary(listOf("cat")), random = Random(1), initialWave = 9)
        assertEquals("Shadow Wolf", waveOne.enemy.name)
        assertEquals("Shadow Wolf", waveNine.enemy.name)
        assertEquals("shadow-wolf", waveOne.enemySpriteKey)
        assertEquals("shadow-wolf", waveNine.enemySpriteKey)
        assertEquals(1, waveOne.currentChapter)
        assertEquals(1, waveOne.waveInChapter)
        assertEquals(2, waveNine.currentChapter)
        assertEquals(4, waveNine.waveInChapter)
    }

    @Test
    fun pendingDamageMatchesScoringFormulaWithNextComboBonus() {
        val engine = BattleEngine(dictionary = SetWordDictionary(listOf("play")), random = Random(1), initialCombo = 2)
        putWord(engine, "PLAY", intArrayOf(0, 1, 2, 3))
        intArrayOf(0, 1, 2, 3).forEach(engine::selectTile)
        assertEquals(WordScoring.score("PLAY") + 3 * 2, engine.pendingDamage)
    }

    private fun hasPlayableDictionaryWord(
        board: String,
        source: WordDictionary,
        excludedWords: Set<String>
    ): Boolean {
        val counts = board.groupingBy { it.lowercaseChar() }.eachCount()
        return source.wordsUpTo(BattleEngine.MAX_WORD_LENGTH).any { word ->
            word !in excludedWords && word.groupingBy { it }.eachCount().all { (letter, count) ->
                (counts[letter] ?: 0) >= count
            }
        }
    }

    private fun putWord(engine: BattleEngine, word: String, indices: IntArray) {
        word.forEachIndexed { index, character -> engine.tiles[indices[index]] = character }
    }
}
