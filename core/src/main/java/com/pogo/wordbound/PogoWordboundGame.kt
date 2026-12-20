package com.pogo.wordbound

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.pogo.wordbound.dictionary.WordDictionary
import com.pogo.wordbound.dictionary.WordDictionaryLoader
import com.pogo.wordbound.assets.GameAssets
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.screens.BattleScreen
import com.pogo.wordbound.screens.MainMenuScreen

class PogoWordboundGame : Game() {
    private lateinit var dictionary: WordDictionary
    private lateinit var progress: GameProgress
    private lateinit var gameAssets: GameAssets

    override fun create() {
        gameAssets = GameAssets()
        dictionary = WordDictionaryLoader.load(
            Gdx.files.internal("data/dictionary/scowl-us-60.txt")
        )
        progress = GameProgress(Gdx.app.getPreferences("pogo-wordbound-save-v1"))
        showMainMenu()
    }

    fun startNewAdventure() {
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

    fun continueAdventure() {
        if (!progress.hasContinue) {
            startNewAdventure()
            return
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

    fun showMainMenu() {
        replaceScreen(MainMenuScreen(this, progress, dictionary.size, gameAssets))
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
                onNewAdventure = ::startNewAdventure,
                assets = gameAssets
            )
        )
    }

    private fun replaceScreen(next: ScreenAdapter) {
        screen?.let {
            it.hide()
            it.dispose()
        }
        screen = next
        next.show()
        next.resize(Gdx.graphics.width, Gdx.graphics.height)
    }

    override fun dispose() {
        super.dispose()
        if (::gameAssets.isInitialized) gameAssets.dispose()
    }
}
