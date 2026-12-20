package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.FitViewport
import com.pogo.wordbound.config.GameConfig

/**
 * A deliberately dependency-light fallback. If normal startup fails, display
 * the exception summary instead of leaving the user with an empty GL surface.
 */
class StartupErrorScreen(error: Exception) : ScreenAdapter() {
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val font = BitmapFont()
    private val heading = "POGO: WORDBOUND COULD NOT START"
    private val detail = buildString {
        append(error.javaClass.simpleName)
        error.message?.takeIf { it.isNotBlank() }?.let {
            append(": ")
            append(it.take(220))
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.025f, 0.055f, 0.05f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        viewport.apply()
        batch.projectionMatrix = camera.combined
        batch.begin()
        font.color = Color(0.98f, 0.95f, 0.83f, 1f)
        font.data.setScale(1.2f)
        font.draw(batch, heading, 28f, 690f, 424f, Align.center, true)
        font.color = Color(0.82f, 0.78f, 0.66f, 1f)
        font.data.setScale(0.9f)
        font.draw(batch, detail, 34f, 625f, 412f, Align.left, true)
        font.draw(
            batch,
            "The failure was also written to the Android log as PogoWordbound.",
            34f, 520f, 412f, Align.left, true
        )
        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun dispose() {
        batch.dispose()
        font.dispose()
    }
}
