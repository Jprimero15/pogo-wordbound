package com.pogo.wordbound

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import java.util.concurrent.atomic.AtomicReference
import com.pogo.wordbound.audio.GameAudioSfx
import com.pogo.wordbound.dictionary.WordDictionary
import com.pogo.wordbound.dictionary.WordDictionaryLoader
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.performance.GamePerformanceMetrics
import com.pogo.wordbound.rendering.PixorGameArt
import com.pogo.wordbound.screens.BattleScreen
import com.pogo.wordbound.screens.MainMenuScreen
import com.pogo.wordbound.screens.StartupErrorScreen
import com.pogo.wordbound.screens.StartupLoadingScreen
import com.pogo.wordbound.ui.GameUiTheme
import com.pogo.wordbound.ui.SharedGameFonts
import com.pogo.wordbound.assets.GameAssetCatalog

/** Loads shared game data once and owns screen transitions on the LibGDX thread. */
class PogoWordboundGame : Game() {
    private lateinit var dictionary: WordDictionary
    private lateinit var progress: GameProgress
    private lateinit var art: PixorGameArt
    private lateinit var audio: GameAudioSfx
    private lateinit var fonts: SharedGameFonts
    private lateinit var theme: GameUiTheme
    private lateinit var sharedBatch: SpriteBatch
    private lateinit var assetManager: AssetManager
    private val performanceMetrics = GamePerformanceMetrics()
    private var startupStartedNanos = 0L
    private val loadedDictionary = AtomicReference<WordDictionary?>()
    private val dictionaryFailure = AtomicReference<Exception?>()
    private var dictionaryLoader: Thread? = null
    private var transitionQueued = false

    override fun create() {
        try {
            startupStartedNanos = System.nanoTime()
            sharedBatch = SpriteBatch()
            assetManager = AssetManager()
            GameAssetCatalog.enqueue(assetManager)

            dictionaryLoader = Thread({
                try {
                    val dictionaryFile = Gdx.files.internal("data/dictionary/scowl-us-60.txt")
                    check(dictionaryFile.exists()) { "Missing offline word library: data/dictionary/scowl-us-60.txt" }
                    loadedDictionary.set(WordDictionaryLoader.load(dictionaryFile))
                } catch (error: Exception) {
                    dictionaryFailure.set(error)
                }
            }, "pogo-dictionary-loader").apply {
                isDaemon = true
                start()
            }

            replaceScreen(
                StartupLoadingScreen(
                    assets = assetManager,
                    batch = sharedBatch,
                    dictionary = loadedDictionary,
                    failure = dictionaryFailure,
                    onReady = ::finishStartup,
                    onError = ::showStartupError
                )
            )
        } catch (error: Exception) {
            showStartupError(error)
        }
    }

    private fun finishStartup(loaded: WordDictionary) {
        try {
            check(loaded.size >= 1_000) {
                "The bundled word library appears incomplete (${loaded.size} words)."
            }
            dictionary = loaded
            val preferences = Gdx.app.getPreferences("pogo-wordbound-save-v1")
            progress = GameProgress(preferences)
            audio = GameAudioSfx(preferences)
            fonts = SharedGameFonts()
            theme = GameUiTheme(assetManager, fonts.bold)
            art = PixorGameArt(theme.characterShadowRegion, assetManager)
            val startupMillis = (System.nanoTime() - startupStartedNanos) / 1_000_000L
            Gdx.app.log(
                "PogoWordbound",
                "Ready. Loaded ${dictionary.size} offline words in ${startupMillis}ms."
            )
            replaceScreen(createMainMenu())
        } catch (error: Exception) {
            showStartupError(error)
        }
    }

    override fun render() {
        try {
            super.render()
        } catch (error: Exception) {
            Gdx.app.error("PogoWordbound", "Render failure on ${screen?.javaClass?.simpleName ?: "no screen"}", error)
            if (screen !is StartupErrorScreen) showStartupError(error)
        }
    }

    fun startNewAdventure() {
        queueTransition {
            progress.startNewRun()
            openBattle(
                1, 0, 0, BattleEngine.BASE_HEALTH, null, 0, emptyList(),
                1, 0, 0, null
            )
        }
    }

    fun continueAdventure() {
        queueTransition {
            if (!progress.hasContinue) {
                progress.startNewRun()
                openBattle(
                    1, 0, 0, BattleEngine.BASE_HEALTH, null, 0, emptyList(),
                    1, 0, 0, null
                )
            } else {
                openBattle(
                    progress.continueWave, progress.continueScore, progress.continueGold,
                    progress.continueHeroHealth, progress.continueEnemyHealth.takeIf { it > 0 },
                    progress.continueWordsPlayed, progress.continueUsedWords,
                    progress.continueLevel, progress.continueExperience,
                    progress.continueCombo, progress.continueBoard,
                    progress.continueEnemyTurns
                )
            }
        }
    }

    fun showMainMenu() {
        queueTransition { replaceScreen(createMainMenu()) }
    }

    private fun createMainMenu(): ScreenAdapter =
        MainMenuScreen(this, progress, dictionary.size, art, audio, fonts, theme, sharedBatch)

    private fun queueTransition(transition: () -> Unit) {
        if (transitionQueued) return
        transitionQueued = true
        Gdx.app.postRunnable {
            transitionQueued = false
            try {
                transition()
            } catch (error: Exception) {
                showStartupError(error)
            }
        }
    }

    private fun openBattle(
        wave: Int, score: Int, gold: Int, health: Int, enemyHealth: Int?,
        wordsPlayed: Int, usedWords: List<String>, level: Int, experience: Int,
        combo: Int, board: String?, enemyTurns: Int = 0
    ) {
        val engine = BattleEngine(
            dictionary = dictionary,
            initialWave = wave,
            initialScore = score,
            initialGold = gold,
            initialHeroHealth = health,
            initialEnemyHealth = enemyHealth,
            initialWordsPlayed = wordsPlayed,
            initialUsedWords = usedWords,
            initialLevel = level,
            initialExperience = experience,
            initialCombo = combo,
            initialBoard = board,
            initialEnemyTurns = enemyTurns
        )
        replaceScreen(
            BattleScreen(
                engine, progress, ::showMainMenu, ::startNewAdventure, art, audio, fonts,
                theme, sharedBatch, performanceMetrics
            )
        )
    }

    private fun replaceScreen(next: ScreenAdapter) {
        val previous = screen
        if (previous === next) return

        previous?.hide()
        screen = next
        Gdx.app.log("PogoWordbound", "Active screen: ${next.javaClass.simpleName}")
        next.show()
        next.resize(Gdx.graphics.width, Gdx.graphics.height)
        previous?.dispose()
    }

    override fun dispose() {
        super.dispose()
        if (::art.isInitialized) art.dispose()
        if (::theme.isInitialized) theme.dispose()
        if (::audio.isInitialized) audio.dispose()
        if (::fonts.isInitialized) fonts.dispose()
        if (::sharedBatch.isInitialized) sharedBatch.dispose()
        if (::assetManager.isInitialized) assetManager.dispose()
        dictionaryLoader?.interrupt()
    }

    private fun showStartupError(error: Exception) {
        Gdx.app.error("PogoWordbound", "Startup or transition failed", error)
        try {
            replaceScreen(StartupErrorScreen(error))
        } catch (fallbackError: Exception) {
            Gdx.app.error("PogoWordbound", "Could not create startup diagnostic screen", fallbackError)
        }
    }
}
