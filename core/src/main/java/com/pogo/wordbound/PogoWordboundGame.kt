package com.pogo.wordbound

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.pogo.wordbound.dictionary.WordDictionaryLoader
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.screens.BattleScreen

class PogoWordboundGame : Game() {
    override fun create() {
        val dictionary = WordDictionaryLoader.load(
            Gdx.files.internal("data/dictionary/scowl-us-35.txt"),
            Gdx.files.internal("data/dictionary/pogo-additions.txt")
        )
        setScreen(BattleScreen(BattleEngine(dictionary)))
    }
}
