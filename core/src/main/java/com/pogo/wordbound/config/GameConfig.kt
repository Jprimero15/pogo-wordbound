package com.pogo.wordbound.config

object GameConfig {
    const val TITLE = "Pogo: Wordbound"
    const val WORLD_WIDTH = 480f
    const val WORLD_HEIGHT = 854f
    const val CLEAR_RED = 0.035f
    const val CLEAR_GREEN = 0.055f
    const val CLEAR_BLUE = 0.095f

    val aspectRatio: Float
        get() = WORLD_WIDTH / WORLD_HEIGHT
}
