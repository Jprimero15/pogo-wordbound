package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.viewport.FitViewport
import com.pogo.wordbound.config.GameConfig

/** Procedural placeholder proving the Android lifecycle and landscape renderer. */
class TitleScreen : ScreenAdapter() {
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapes = ShapeRenderer()
    private val font = BitmapFont()

    // Reuse colors and text layouts; render() should not create temporary objects.
    private val panelColor = Color(0.075f, 0.12f, 0.18f, 1f)
    private val warmTileColor = Color(0.88f, 0.76f, 0.55f, 1f)
    private val coolTileColor = Color(0.75f, 0.84f, 0.82f, 1f)
    private val buttonColor = Color(0.25f, 0.55f, 0.52f, 1f)
    private val titleColor = Color(0.98f, 0.91f, 0.73f, 1f)
    private val subtitleColor = Color(0.72f, 0.82f, 0.86f, 1f)
    private val buttonTextColor = Color(0.10f, 0.15f, 0.18f, 1f)
    private val title = GlyphLayout()
    private val subtitle = GlyphLayout()
    private val buttonText = GlyphLayout()

    init {
        font.data.setScale(2.4f)
        title.setText(font, "POGO: WORDBOUND")
        font.data.setScale(1f)
        subtitle.setText(font, "A WORD-POWERED ADVENTURE")
        font.data.setScale(1.15f)
        buttonText.setText(font, "COMING SOON")
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(
            GameConfig.CLEAR_RED, GameConfig.CLEAR_GREEN, GameConfig.CLEAR_BLUE, 1f
        )
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        viewport.apply()
        shapes.projectionMatrix = camera.combined
        batch.projectionMatrix = camera.combined
        drawPanels()
        drawText()
    }

    private fun drawPanels() {
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = panelColor
        shapes.rect(250f, 105f, 780f, 510f)

        val tileSize = 62f
        val gap = 12f
        val tileCount = 8
        var x = (GameConfig.WORLD_WIDTH - (tileCount * tileSize + (tileCount - 1) * gap)) / 2f
        for (index in 0 until tileCount) {
            shapes.color = if (index % 2 == 0) warmTileColor else coolTileColor
            shapes.rect(x, 255f, tileSize, tileSize)
            x += tileSize + gap
        }

        shapes.color = buttonColor
        shapes.rect(490f, 145f, 300f, 62f)
        shapes.end()
    }

    private fun drawText() {
        batch.begin()
        font.data.setScale(2.4f)
        font.color = titleColor
        font.draw(batch, title, (GameConfig.WORLD_WIDTH - title.width) / 2f, 510f)

        font.data.setScale(1f)
        font.color = subtitleColor
        font.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - subtitle.width) / 2f, 455f)

        font.data.setScale(1.15f)
        font.color = buttonTextColor
        font.draw(batch, buttonText, (GameConfig.WORLD_WIDTH - buttonText.width) / 2f, 185f)
        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun dispose() {
        batch.dispose()
        shapes.dispose()
        font.dispose()
    }
}
