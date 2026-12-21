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
import com.pogo.wordbound.ui.GameFonts

/** Minimal fallback displayed when startup or a screen transition fails. */
class StartupErrorScreen(error: Exception) : ScreenAdapter() {
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val font = GameFonts.createRegular()
    private val detail = buildString {
        append(error.javaClass.simpleName)
        error.message?.takeIf { it.isNotBlank() }?.let { append(": "); append(it.take(240)) }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.02f, 0.06f, 0.05f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        viewport.apply()
        batch.projectionMatrix = camera.combined
        batch.begin()
        font.color = Color(0.99f, 0.95f, 0.82f, 1f)
        GameFonts.applyScale(font, 1.15f)
        font.draw(batch, "POGO COULD NOT START", 28f, 690f, 424f, Align.center, true)
        font.color = Color(0.82f, 0.78f, 0.67f, 1f)
        GameFonts.applyScale(font, 0.88f)
        font.draw(batch, detail, 34f, 625f, 412f, Align.left, true)
        font.draw(batch, "The diagnostic was also written to Android Logcat as PogoWordbound.",
            34f, 520f, 412f, Align.left, true)
        batch.end()
    }

    override fun resize(width: Int, height: Int) = viewport.update(width, height, true)

    override fun dispose() {
        batch.dispose()
        font.dispose()
    }
}
