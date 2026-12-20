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
import com.pogo.wordbound.screens.StartupErrorScreen

/**
 * Owns application startup, persistent progress, and all screen transitions.
 * The first screen is installed synchronously on LibGDX's GL thread; only
 * transitions initiated by UI input are deferred until the input callback ends.
 */
class PogoWordboundGame : Game() {
    private lateinit var dictionary: WordDictionary
    private lateinit var progress: GameProgress
    private var screenChangeQueued = false

    override fun create() {
        try {
            val dictionaryFile = Gdx.files.internal("data/dictionary/scowl-us-60.txt")
            check(dictionaryFile.exists()) {
                "The bundled word dictionary is missing: data/dictionary/scowl-us-60.txt"
            }
            dictionary = WordDictionaryLoader.load(dictionaryFile)
            check(dictionary.size > 0) { "The bundled word dictionary is empty." }
            progress = GameProgress(Gdx.app.getPreferences("pogo-wordbound-save-v1"))
            Gdx.app.log("PogoWordbound", "Loaded offline dictionary (${dictionary.size} words).")

            // Do not enqueue the first screen: Game.render() has nothing to draw
            // while screen is null, which can look like a permanently white window.
            replaceScreen(createMainMenu())
        } catch (error: Exception) {
            showStartupError(error)
        }
    }

    override fun render() {
        try {
            super.render()
        } catch (error: Exception) {
            Gdx.app.error("PogoWordbound", "Render failed on ${screen?.javaClass?.simpleName ?: "no active screen"}", error)
            if (screen !is StartupErrorScreen) showStartupError(error)
        }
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
        } else {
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
    }

    fun showMainMenu() = enqueueScreenChange {
        replaceScreen(createMainMenu())
    }

    private fun createMainMenu(): ScreenAdapter =
        MainMenuScreen(this, progress, dictionary.size)

    private fun enqueueScreenChange(change: () -> Unit) {
        if (screenChangeQueued) return
        screenChangeQueued = true
        Gdx.app.postRunnable {
            screenChangeQueued = false
            try {
                change()
            } catch (error: Exception) {
                showStartupError(error)
            }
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
        if (previous === next) return
        next.resize(Gdx.graphics.width, Gdx.graphics.height)
        // LibGDX Game.setScreen handles hide/show and swaps the active screen.
        screen = next
        Gdx.app.log("PogoWordbound", "Active screen: ${next.javaClass.simpleName}")
        // Dispose only after the replacement is active; its show() may install
        // a different InputProcessor, which the old screen must not clear.
        previous?.dispose()
    }

    private fun showStartupError(error: Exception) {
        Gdx.app.error("PogoWordbound", "Screen startup/transition failed", error)
        try {
            replaceScreen(StartupErrorScreen(error))
        } catch (fallbackError: Exception) {
            Gdx.app.error("PogoWordbound", "Unable to create diagnostic screen", fallbackError)
        }
    }

    override fun dispose() {
        super.dispose()
    }
}
