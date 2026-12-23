package com.pogo.wordbound.progression

import com.badlogic.gdx.Preferences
import com.pogo.wordbound.dictionary.SetWordDictionary
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.game.WordResultKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameProgressTest {
    private class InMemoryPreferences(initial: Map<String, Any> = emptyMap()) : Preferences {
        val values = LinkedHashMap<String, Any>(initial)
        var flushes = 0

        override fun putBoolean(key: String, `val`: Boolean): Preferences = apply { values[key] = `val` }
        override fun putInteger(key: String, `val`: Int): Preferences = apply { values[key] = `val` }
        override fun putLong(key: String, `val`: Long): Preferences = apply { values[key] = `val` }
        override fun putFloat(key: String, `val`: Float): Preferences = apply { values[key] = `val` }
        override fun putString(key: String, `val`: String): Preferences = apply { values[key] = `val` }
        override fun put(vals: MutableMap<String, *>): Preferences = apply {
            vals.forEach { (k, v) -> if (v != null) values[k] = v }
        }
        override fun getBoolean(key: String): Boolean = values[key] as? Boolean ?: false
        override fun getBoolean(key: String, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
        override fun getInteger(key: String): Int = values[key] as? Int ?: 0
        override fun getInteger(key: String, defValue: Int): Int = values[key] as? Int ?: defValue
        override fun getLong(key: String): Long = values[key] as? Long ?: 0L
        override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue
        override fun getFloat(key: String): Float = values[key] as? Float ?: 0f
        override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue
        override fun getString(key: String): String = values[key] as? String ?: ""
        override fun getString(key: String, defValue: String): String = values[key] as? String ?: defValue
        override fun get(): MutableMap<String, *> = LinkedHashMap(values)
        override fun contains(key: String): Boolean = values.containsKey(key)
        override fun clear() = values.clear()
        override fun remove(key: String) { values.remove(key) }
        override fun flush() { flushes += 1 }
    }

    @Test
    fun legacySaveMigrationRemovesObsoleteKeysAndDiscards35LetterBoard() {
        val prefs = InMemoryPreferences(
            mapOf(
                "saveVersion" to 4,
                "hasContinue" to true,
                "continueWave" to 6,
                "continueScore" to 420,
                "continueGold" to 95,
                "continueMana" to 12,
                "continuePotions" to 3,
                "continueBoard" to "A".repeat(35)
            )
        )
        val progress = GameProgress(prefs)

        assertEquals(6, prefs.getInteger("saveVersion"))
        assertFalse(prefs.contains("continueMana"))
        assertFalse(prefs.contains("continuePotions"))
        assertNull(progress.continueBoard)
        assertTrue(progress.hasContinue)
        assertEquals(6, progress.continueWave)
        assertEquals(420, progress.continueScore)
        assertEquals(95, progress.continueGold)
        assertEquals(0, progress.continueEnemyTurns)
        assertEquals(1, prefs.flushes)
    }

    @Test
    fun validTwentyLetterBoardSurvivesV4ToV5Migration() {
        val board = "CATDOGSUNFOXMAPREDWI"
        val prefs = InMemoryPreferences(
            mapOf(
                "saveVersion" to 4,
                "hasContinue" to true,
                "continueBoard" to board
            )
        )
        val progress = GameProgress(prefs)
        assertEquals(board, progress.continueBoard)
    }

    @Test
    fun saveCheckpointAndFinishRunPersistExpectedState() {
        val prefs = InMemoryPreferences()
        val progress = GameProgress(prefs)
        val dict = SetWordDictionary(listOf("cat", "dog", "sun", "play"))
        val engine = BattleEngine(
            dictionary = dict,
            random = Random(42),
            initialWave = 3,
            initialScore = 150,
            initialGold = 40,
            initialLevel = 2,
            initialExperience = 25,
            initialCombo = 3,
            initialEnemyTurns = 2
        )

        progress.saveCheckpoint(engine)
        assertTrue(progress.hasContinue)
        assertEquals(3, progress.continueWave)
        assertEquals(150, progress.continueScore)
        assertEquals(40, progress.continueGold)
        assertEquals(2, progress.continueLevel)
        assertEquals(25, progress.continueExperience)
        assertEquals(3, progress.continueCombo)
        assertEquals(2, progress.continueEnemyTurns)
        assertEquals(engine.boardForSave(), progress.continueBoard)
        assertEquals(3, progress.bestWave)
        assertEquals(150, progress.bestScore)

        progress.finishRun(engine)
        assertFalse(progress.hasContinue)
        assertNull(progress.continueBoard)
        assertEquals(0, progress.continueEnemyTurns)
        assertEquals(3, progress.bestWave)
        assertEquals(150, progress.bestScore)
    }

    @Test
    fun victoryCheckpointRestoresAtNextWaveWithoutReplayingRewards() {
        val preferences = InMemoryPreferences()
        val progress = GameProgress(preferences)
        val dictionary = SetWordDictionary(listOf("cat", "dog"))
        val engine = BattleEngine(dictionary, Random(76), initialEnemyHealth = 24)
        listOf('C', 'A', 'T').forEachIndexed { index, letter -> engine.tiles[index] = letter }
        listOf(0, 1, 2).forEach(engine::selectTile)

        assertEquals(WordResultKind.VICTORY, engine.submitWord().kind)
        val awardedGold = engine.gold
        progress.saveCheckpoint(engine)

        assertEquals(2, progress.continueWave)
        assertEquals(0, progress.continueEnemyHealth)
        assertEquals(awardedGold, progress.continueGold)
        assertEquals(2, progress.bestWave)

        val restored = BattleEngine(
            dictionary = dictionary,
            random = Random(77),
            initialWave = progress.continueWave,
            initialGold = progress.continueGold,
            initialHeroHealth = progress.continueHeroHealth,
            initialEnemyHealth = progress.continueEnemyHealth.takeIf { it > 0 },
            initialBoard = progress.continueBoard,
            initialEnemyTurns = progress.continueEnemyTurns
        )
        assertEquals(2, restored.wave)
        assertTrue(restored.enemyHealth > 0)
        assertEquals(awardedGold, restored.gold)
        assertFalse(restored.awaitingWaveAdvance)
    }

    @Test
    fun heroHealthIsClampedToMaxHealthForCurrentLevel() {
        val prefs = InMemoryPreferences(
            mapOf(
                "saveVersion" to 5,
                "continueLevel" to 2,
                "continueHeroHealth" to 999
            )
        )
        val progress = GameProgress(prefs)
        assertEquals(BattleEngine.BASE_HEALTH + 8, progress.continueHeroHealth)
    }

    @Test
    fun persistedWaveAndLevelClampToBattleEngineMaximums() {
        val prefs = InMemoryPreferences(
            mapOf(
                "saveVersion" to 5,
                "continueWave" to 9_999,
                "continueLevel" to 999
            )
        )
        val progress = GameProgress(prefs)
        assertEquals(BattleEngine.MAX_WAVE, progress.continueWave)
        assertEquals(BattleEngine.MAX_LEVEL, progress.continueLevel)
    }
}
