package com.pogo.wordbound.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.utils.Disposable

/**
 * Shared wood-and-enamel skin. Button art is supersampled and sliced as
 * NinePatches so corner radii and bevels stay consistent at every size.
 */
internal class GameUiTheme : Disposable {
    val font: BitmapFont = GameFonts.createBold()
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

        val cellSize = 64
        val gutter = 2
        val stride = cellSize + gutter * 2
        val supersample = 4
        val high = Pixmap(cellSize * supersample, cellSize * supersample, Pixmap.Format.RGBA8888)
        val atlas = Pixmap(stride * fills.size, stride, Pixmap.Format.RGBA8888)
        high.setBlending(Pixmap.Blending.SourceOver)
        atlas.setBlending(Pixmap.Blending.SourceOver)

        fills.indices.forEach { index ->
            high.setColor(0f, 0f, 0f, 0f)
            high.fill()
            val k = supersample
            drawRounded(high, 4 * k, 5 * k, 56 * k, 56 * k, 14 * k, Color(0f, 0f, 0f, 0.34f))
            drawRounded(high, 3 * k, 2 * k, 58 * k, 58 * k, 14 * k, edges[index])
            drawRounded(high, 6 * k, 5 * k, 52 * k, 52 * k, 12 * k, fills[index])
            drawRounded(high, 8 * k, 7 * k, 48 * k, 48 * k, 10 * k, fills[index])
            high.setColor(1f, 1f, 1f, 0.20f)
            high.fillRectangle(14 * k, 9 * k, 36 * k, 2 * k)
            high.setColor(0f, 0f, 0f, 0.14f)
            high.fillRectangle(13 * k, 52 * k, 38 * k, 2 * k)
            atlas.drawPixmap(
                high, 0, 0, high.width, high.height,
                index * stride + gutter, gutter, cellSize, cellSize
            )
        }
        high.dispose()
        texture = Texture(atlas)
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        atlas.dispose()

        fun drawable(index: Int): Drawable {
            val region = TextureRegion(texture, index * stride + gutter, gutter, cellSize, cellSize)
            return NinePatchDrawable(NinePatch(region, 17, 17, 17, 17))
        }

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
        disabledFontColor = Color(0.68f, 0.68f, 0.62f, 1f)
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
