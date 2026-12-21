package com.pogo.wordbound.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable

/** A compact shared skin: one tiny generated texture and one font per screen. */
internal class GameUiTheme : Disposable {
    val font = GameFonts.createBold()
    private val texture: Texture
    val tileStyle: TextButtonStyle
    val selectedTileStyle: TextButtonStyle
    val primaryButtonStyle: TextButtonStyle
    val secondaryButtonStyle: TextButtonStyle
    val disabledButtonStyle: TextButtonStyle
    val attackIdleStyle: TextButtonStyle
    val attackReadyStyle: TextButtonStyle
    val utilityButtonStyle: TextButtonStyle
    val spellButtonStyle: TextButtonStyle

    init {
        val fills = listOf(
            Color(0.96f, 0.89f, 0.71f, 1f),
            Color(1.00f, 0.75f, 0.29f, 1f),
            Color(0.77f, 0.55f, 0.28f, 1f),
            Color(0.19f, 0.38f, 0.28f, 1f),
            Color(0.15f, 0.51f, 0.34f, 1f),
            Color(0.35f, 0.28f, 0.20f, 1f),
            Color(0.31f, 0.33f, 0.29f, 1f)
        )
        val edges = listOf(
            Color(0.42f, 0.28f, 0.14f, 1f),
            Color(0.55f, 0.31f, 0.09f, 1f),
            Color(0.25f, 0.15f, 0.08f, 1f),
            Color(0.06f, 0.17f, 0.12f, 1f),
            Color(0.06f, 0.26f, 0.15f, 1f),
            Color(0.13f, 0.09f, 0.06f, 1f),
            Color(0.16f, 0.17f, 0.15f, 1f)
        )
        val cellSize = 128
        val pixmap = Pixmap(fills.size * cellSize, cellSize, Pixmap.Format.RGBA8888)
        pixmap.setBlending(Pixmap.Blending.None)
        pixmap.setColor(0f, 0f, 0f, 0f)
        pixmap.fill()
        fills.indices.forEach { index ->
            val x = index * cellSize
            // Larger generated bevels retain their shape at phone and tablet sizes.
            drawRounded(pixmap, x + 2, 2, 124, 124, 24, edges[index])
            drawRounded(pixmap, x + 6, 6, 116, 116, 21, edges[index])
            drawRounded(pixmap, x + 10, 12, 108, 104, 18, fills[index])
            pixmap.setColor(0.035f, 0.025f, 0.018f, 0.20f)
            pixmap.fillRectangle(x + 22, 16, 84, 8)
            pixmap.setColor(1f, 1f, 1f, 0.25f)
            pixmap.fillRectangle(x + 24, 98, 80, 6)
            pixmap.setColor(1f, 1f, 1f, 0.10f)
            pixmap.fillRectangle(x + 18, 88, 92, 4)
            pixmap.setColor(1f, 0.94f, 0.76f, 0.12f)
            pixmap.fillCircle(x + 24, 100, 6)
            pixmap.setColor(0f, 0f, 0f, 0.10f)
            pixmap.fillRectangle(x + 18, 18, 3, 76)
            pixmap.fillRectangle(x + 107, 18, 3, 76)
        }
        texture = Texture(pixmap)
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()

        fun drawable(index: Int): Drawable =
            TextureRegionDrawable(TextureRegion(texture, index * cellSize, 0, cellSize, cellSize))

        tileStyle = style(drawable(0), drawable(0), Color(0.19f, 0.14f, 0.09f, 1f))
        selectedTileStyle = style(drawable(1), drawable(2), Color(0.20f, 0.13f, 0.06f, 1f))
        primaryButtonStyle = style(drawable(1), drawable(2), Color(0.20f, 0.13f, 0.06f, 1f))
        secondaryButtonStyle = style(drawable(3), drawable(5), Color(0.98f, 0.94f, 0.82f, 1f))
        disabledButtonStyle = style(drawable(6), drawable(6), Color(0.72f, 0.72f, 0.65f, 1f))
        attackIdleStyle = style(drawable(5), drawable(2), Color(0.99f, 0.94f, 0.82f, 1f))
        attackReadyStyle = style(drawable(4), drawable(3), Color.WHITE)
        utilityButtonStyle = style(drawable(3), drawable(5), Color(0.98f, 0.94f, 0.82f, 1f))
        spellButtonStyle = style(drawable(1), drawable(2), Color(0.20f, 0.13f, 0.06f, 1f))
    }

    private fun style(up: Drawable, down: Drawable, color: Color) = TextButtonStyle().apply {
        this.up = up
        this.down = down
        over = up
        font = this@GameUiTheme.font
        fontColor = color
        downFontColor = color
        overFontColor = color
    }

    private fun drawRounded(
        pixmap: Pixmap, x: Int, y: Int, width: Int, height: Int, radius: Int, color: Color
    ) {
        pixmap.setColor(color)
        pixmap.fillRectangle(x + radius, y, width - radius * 2, height)
        pixmap.fillRectangle(x, y + radius, width, height - radius * 2)
        pixmap.fillCircle(x + radius, y + radius, radius)
        pixmap.fillCircle(x + width - radius - 1, y + radius, radius)
        pixmap.fillCircle(x + radius, y + height - radius - 1, radius)
        pixmap.fillCircle(x + width - radius - 1, y + height - radius - 1, radius)
    }

    override fun dispose() {
        texture.dispose()
        font.dispose()
    }
}
