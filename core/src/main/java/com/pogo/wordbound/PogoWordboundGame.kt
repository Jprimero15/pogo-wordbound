package com.pogo.wordbound

import com.badlogic.gdx.Game
import com.pogo.wordbound.screens.TitleScreen

class PogoWordboundGame : Game() {
    override fun create() {
        setScreen(TitleScreen())
    }
}
