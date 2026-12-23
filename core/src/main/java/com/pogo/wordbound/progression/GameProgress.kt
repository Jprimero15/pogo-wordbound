package com.pogo.wordbound.progression

import com.badlogic.gdx.Preferences
import com.pogo.wordbound.game.BattleEngine

/**
 * Versioned local checkpoint. The whole encounter is persisted, including the
 * current board, so Continue restores the puzzle the player was looking at.
 */
class GameProgress(private val preferences: Preferences) {
    companion object {
        private const val SAVE_VERSION = 6
        private const val KEY_VERSION = "saveVersion"
    }

    init {
        migrateLegacySave()
    }

    val hasContinue: Boolean get() = preferences.getBoolean("hasContinue", false)
    val bestWave: Int get() = preferences.getInteger("bestWave", 1).coerceAtLeast(1)
    val bestScore: Int get() = preferences.getInteger("bestScore", 0).coerceAtLeast(0)
    val continueWave: Int get() = preferences.getInteger("continueWave", 1).coerceIn(1, BattleEngine.MAX_WAVE)
    val continueScore: Int get() = preferences.getInteger("continueScore", 0).coerceAtLeast(0)
    val continueGold: Int get() = preferences.getInteger("continueGold", 0).coerceAtLeast(0)
    val continueHeroHealth: Int get() = preferences.getInteger("continueHeroHealth", BattleEngine.BASE_HEALTH)
        .coerceIn(1, BattleEngine.BASE_HEALTH + (continueLevel - 1) * 8)
    val continueEnemyHealth: Int get() = preferences.getInteger("continueEnemyHealth", 0).coerceAtLeast(0)
    val continueWordsPlayed: Int get() = preferences.getInteger("continueWordsPlayed", 0).coerceAtLeast(0)
    val continueUsedWords: List<String>
        get() = preferences.getString("continueUsedWords", "").split('|').filter { it.isNotBlank() }
    val continueBoard: String?
        get() = preferences.getString("continueBoard", "").takeIf {
            it.length == BattleEngine.TILE_COUNT && it.all { letter -> letter in 'A'..'Z' }
        }
    val continueLevel: Int get() = preferences.getInteger("continueLevel", 1).coerceIn(1, BattleEngine.MAX_LEVEL)
    val continueExperience: Int get() = preferences.getInteger("continueExperience", 0).coerceAtLeast(0)
    val continueCombo: Int get() = preferences.getInteger("continueCombo", 0).coerceIn(0, 8)
    val continueEnemyTurns: Int get() = preferences.getInteger("continueEnemyTurns", 0).coerceIn(0, 2)

    fun startNewRun() {
        preferences.putInteger(KEY_VERSION, SAVE_VERSION)
        preferences.putBoolean("hasContinue", true)
        preferences.putInteger("continueWave", 1)
        preferences.putInteger("continueScore", 0)
        preferences.putInteger("continueGold", 0)
        preferences.putInteger("continueHeroHealth", BattleEngine.BASE_HEALTH)
        preferences.putInteger("continueEnemyHealth", 0)
        preferences.putInteger("continueWordsPlayed", 0)
        preferences.putString("continueUsedWords", "")
        preferences.putString("continueBoard", "")
        preferences.putInteger("continueLevel", 1)
        preferences.putInteger("continueExperience", 0)
        preferences.putInteger("continueCombo", 0)
        preferences.putInteger("continueEnemyTurns", 0)
        preferences.flush()
    }

    fun saveCheckpoint(engine: BattleEngine) {
        if (engine.isGameOver) return
        preferences.putInteger(KEY_VERSION, SAVE_VERSION)
        preferences.putBoolean("hasContinue", true)
        preferences.putInteger("continueWave", engine.checkpointWave)
        preferences.putInteger("continueScore", engine.score)
        preferences.putInteger("continueGold", engine.gold)
        preferences.putInteger("continueHeroHealth", engine.heroHealth)
        preferences.putInteger("continueEnemyHealth", engine.enemyHealth)
        preferences.putInteger("continueWordsPlayed", engine.wordsPlayed)
        preferences.putString("continueUsedWords", engine.usedWordsForSave().joinToString("|"))
        preferences.putString("continueBoard", engine.boardForSave())
        preferences.putInteger("continueLevel", engine.level)
        preferences.putInteger("continueExperience", engine.experience)
        preferences.putInteger("continueCombo", engine.combo)
        preferences.putInteger("continueEnemyTurns", engine.enemyTurnsForSave)
        preferences.putInteger("bestWave", maxOf(bestWave, engine.checkpointWave))
        preferences.putInteger("bestScore", maxOf(bestScore, engine.score))
        preferences.flush()
    }

    fun finishRun(engine: BattleEngine) {
        preferences.putInteger(KEY_VERSION, SAVE_VERSION)
        preferences.putBoolean("hasContinue", false)
        preferences.putInteger("bestWave", maxOf(bestWave, engine.wave))
        preferences.putInteger("bestScore", maxOf(bestScore, engine.score))
        preferences.putString("continueUsedWords", "")
        preferences.putString("continueBoard", "")
        preferences.putInteger("continueEnemyTurns", 0)
        preferences.flush()
    }

    private fun migrateLegacySave() {
        val storedVersion = preferences.getInteger(KEY_VERSION, 0)
        if (storedVersion >= SAVE_VERSION) return

        if (storedVersion < 2) {
            // Version 2 introduced the exact board and progression checkpoint.
            preferences.putString("continueBoard", "")
            preferences.putInteger("continueLevel", 1)
            preferences.putInteger("continueExperience", 0)
            preferences.putInteger("continueCombo", 0)
        }
        // Version 3 removes tactical spell/tonic resources. Preserve progression
        // while deleting the obsolete values.
        preferences.remove("continueMana")
        preferences.remove("continuePotions")

        if (storedVersion < 5) {
            // Version 5 returns the board from 7 columns × 5 rows to the
            // intended 4 columns × 5 rows. Preserve run progress, but
            // regenerate any incompatible 35-letter checkpoint on Continue.
            val savedBoard = preferences.getString("continueBoard", "")
            if (savedBoard.length != BattleEngine.TILE_COUNT ||
                savedBoard.any { letter -> letter !in 'A'..'Z' }
            ) {
                preferences.putString("continueBoard", "")
            }
        }
        if (storedVersion < 6 && !preferences.contains("continueEnemyTurns")) {
            // Older checkpoints did not persist the third-turn heavy-strike cycle.
            preferences.putInteger("continueEnemyTurns", 0)
        }
        preferences.putInteger(KEY_VERSION, SAVE_VERSION)
        preferences.flush()
    }
}
