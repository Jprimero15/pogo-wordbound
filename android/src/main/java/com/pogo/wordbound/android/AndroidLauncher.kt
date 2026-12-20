package com.pogo.wordbound.android

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.pogo.wordbound.PogoWordboundGame

class AndroidLauncher : AndroidApplication() {
    lateinit var game: PogoWordboundGame
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val configuration = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true
            useWakelock = false
            numSamples = 0
        }
        game = PogoWordboundGame()
        initialize(game, configuration)
    }
}
