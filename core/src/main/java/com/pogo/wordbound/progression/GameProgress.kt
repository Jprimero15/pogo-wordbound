package com.pogo.wordbound.progression

import com.badlogic.gdx.Preferences
import com.pogo.wordbound.game.BattleEngine

/** Small, versioned local checkpoint. All state stays on-device and works offline. */
class GameProgress(private val preferences: Preferences) {
    companion object {
        private const val SAVE_VERSION = 1
        private const val KEY_VERSION = "saveVersion"
    }

    val hasContinue: Boolean
        get() = preferences.getBoolean("hasContinue", false)

    val bestWave: Int
        get() = preferences.getInteger("bestWave", 1)

    val bestScore: Int
        get() = preferences.getInteger("bestScore", 0)

    val continueWave: Int
        get() = preferences.getInteger("continueWave", 1)

    val continueScore: Int
        get() = preferences.getInteger("continueScore", 0)

    val continueGold: Int
        get() = preferences.getInteger("continueGold", 0)

    val continueHeroHealth: Int
        get() = preferences.getInteger("continueHeroHealth", 100)

    val continueEnemyHealth: Int
        get() = preferences.getInteger("continueEnemyHealth", 0)

    val continueWordsPlayed: Int
        get() = preferences.getInteger("continueWordsPlayed", 0)

    val continueUsedWords: List<String>
        get() = preferences.getString("continueUsedWords", "")
            .split(',')
            .filter { it.isNotBlank() }

    fun startNewRun() {
        preferences.putInteger(KEY_VERSION, SAVE_VERSION)
        preferences.putBoolean("hasContinue", true)
        preferences.putInteger("continueWave", 1)
        preferences.putInteger("continueScore", 0)
        preferences.putInteger("continueGold", 0)
        preferences.putInteger("continueHeroHealth", 100)
        preferences.putInteger("continueEnemyHealth", 0)
        preferences.putInteger("continueWordsPlayed", 0)
        preferences.putString("continueUsedWords", "")
        preferences.flush()
    }

    fun saveCheckpoint(engine: BattleEngine) {
        if (engine.isGameOver) return
        preferences.putInteger(KEY_VERSION, SAVE_VERSION)
        preferences.putBoolean("hasContinue", true)
        preferences.putInteger("continueWave", engine.wave)
        preferences.putInteger("continueScore", engine.score)
        preferences.putInteger("continueGold", engine.gold)
        preferences.putInteger("continueHeroHealth", engine.heroHealth)
        preferences.putInteger("continueEnemyHealth", engine.enemyHealth)
        preferences.putInteger("continueWordsPlayed", engine.wordsPlayed)
        preferences.putString("continueUsedWords", engine.usedWordsForSave().joinToString(","))
        preferences.putInteger("bestWave", maxOf(bestWave, engine.wave))
        preferences.putInteger("bestScore", maxOf(bestScore, engine.score))
        preferences.flush()
    }

    fun finishRun(engine: BattleEngine) {
        preferences.putInteger(KEY_VERSION, SAVE_VERSION)
        preferences.putBoolean("hasContinue", false)
        preferences.putInteger("bestWave", maxOf(bestWave, engine.wave))
        preferences.putInteger("bestScore", maxOf(bestScore, engine.score))
        preferences.putString("continueUsedWords", "")
        preferences.flush()
    }
}
