package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.utils.Align
import com.pogo.wordbound.dictionary.WordDictionary
import java.util.concurrent.atomic.AtomicReference

/** Non-blocking startup while AssetManager uploads art and a worker parses the offline dictionary. */
internal class StartupLoadingScreen(
    private val assets: AssetManager,
    private val batch: SpriteBatch,
    private val dictionary: AtomicReference<WordDictionary?>,
    private val failure: AtomicReference<Exception?>,
    private val onReady: (WordDictionary) -> Unit,
    private val onError: (Exception) -> Unit
) : ScreenAdapter() {
    private val font = BitmapFont().apply {
        setColor(Color(1f, 0.94f, 0.76f, 1f))
        data.setScale(1.8f)
    }
    private val detailFont = BitmapFont().apply {
        setColor(Color(0.82f, 0.88f, 0.90f, 1f))
        data.setScale(1.05f)
    }
    private var completed = false

    override fun render(delta: Float) {
        val assetsReady = assets.update()
        val wordList = dictionary.get()
        val loadError = failure.get()

        Gdx.gl.glClearColor(0.025f, 0.055f, 0.07f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        batch.projectionMatrix.setToOrtho2D(
            0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat()
        )
        batch.begin()
        val centerX = Gdx.graphics.width / 2f
        val centerY = Gdx.graphics.height / 2f
        font.draw(batch, "POGO: WORDBOUND", 0f, centerY + 38f,
            Gdx.graphics.width.toFloat(), Align.center, false)
        detailFont.draw(
            batch,
            if (wordList == null) "Preparing offline dictionary…" else "Loading illustrated game art…",
            0f, centerY - 8f, Gdx.graphics.width.toFloat(), Align.center, false
        )
        val percentage = (assets.progress * 100f).toInt().coerceIn(0, 100)
        detailFont.draw(
            batch, "ART $percentage%   •   DICTIONARY ${if (wordList == null) "…" else "READY"}",
            0f, centerY - 44f, Gdx.graphics.width.toFloat(), Align.center, false
        )
        batch.end()

        if (!completed && loadError != null) {
            completed = true
            onError(loadError)
        } else if (!completed && assetsReady && wordList != null) {
            completed = true
            onReady(wordList)
        }
    }

    override fun dispose() {
        font.dispose()
        detailFont.dispose()
    }
}
