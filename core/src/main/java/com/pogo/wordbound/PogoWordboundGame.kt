package com.pogo.wordbound

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.pogo.wordbound.dictionary.WordDictionary
import com.pogo.wordbound.dictionary.WordDictionaryLoader
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.screens.BattleScreen
import com.pogo.wordbound.screens.MainMenuScreen

class PogoWordboundGame : Game() {
    private lateinit var dictionary: WordDictionary
    private lateinit var progress: GameProgress
    private var screenChangeQueued = false

    override fun create() {
        dictionary = WordDictionaryLoader.load(
            Gdx.files.internal("data/dictionary/scowl-us-60.txt")
        )
        progress = GameProgress(Gdx.app.getPreferences("pogo-wordbound-save-v1"))
        showMainMenu()
    }

    fun startNewAdventure() = enqueueScreenChange {
        progress.startNewRun()
        startBattle(
            wave = 1,
            score = 0,
            gold = 0,
            heroHealth = 100,
            enemyHealth = null,
            wordsPlayed = 0,
            usedWords = emptyList()
        )
    }

    fun continueAdventure() = enqueueScreenChange {
        if (!progress.hasContinue) {
            progress.startNewRun()
            startBattle(1, 0, 0, 100, null, 0, emptyList())
            return@enqueueScreenChange
        }
        startBattle(
            wave = progress.continueWave,
            score = progress.continueScore,
            gold = progress.continueGold,
            heroHealth = progress.continueHeroHealth,
            enemyHealth = progress.continueEnemyHealth.takeIf { it > 0 },
            wordsPlayed = progress.continueWordsPlayed,
            usedWords = progress.continueUsedWords
        )
    }

    fun showMainMenu() = enqueueScreenChange {
        replaceScreen(MainMenuScreen(this, progress, dictionary.size))
    }

    private fun enqueueScreenChange(change: () -> Unit) {
        if (screenChangeQueued) return
        screenChangeQueued = true
        Gdx.app.postRunnable {
            screenChangeQueued = false
            change()
        }
    }

    private fun startBattle(
        wave: Int,
        score: Int,
        gold: Int,
        heroHealth: Int,
        enemyHealth: Int?,
        wordsPlayed: Int,
        usedWords: List<String>
    ) {
        val engine = BattleEngine(
            dictionary = dictionary,
            initialWave = wave,
            initialScore = score,
            initialGold = gold,
            initialHeroHealth = heroHealth,
            initialEnemyHealth = enemyHealth,
            initialWordsPlayed = wordsPlayed,
            initialUsedWords = usedWords
        )
        replaceScreen(
            BattleScreen(
                engine = engine,
                progress = progress,
                onMenu = ::showMainMenu,
                onNewAdventure = ::startNewAdventure
            )
        )
    }

    private fun replaceScreen(next: ScreenAdapter) {
        val previous = screen
        // Game.setScreen owns hide/show. Dispose the old screen only after the
        // new screen is installed, and never call show() twice.
        next.resize(Gdx.graphics.width, Gdx.graphics.height)
        screen = next
        previous?.dispose()
    }

    override fun dispose() {
        super.dispose()
    }
}
