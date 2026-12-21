package com.pogo.wordbound.config

object GameConfig {
    const val TITLE = "Pogo: Wordbound"
    const val WORLD_WIDTH = 480f
    const val WORLD_HEIGHT = 854f
    const val CLEAR_RED = 0.025f
    const val CLEAR_GREEN = 0.065f
    const val CLEAR_BLUE = 0.055f
    const val TARGET_FPS = 60
    const val BOARD_COLUMNS = 4
    const val BOARD_ROWS = 5

    val aspectRatio: Float
        get() = WORLD_WIDTH / WORLD_HEIGHT
}
