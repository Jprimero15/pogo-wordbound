package com.pogo.wordbound.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable

/**
 * Shared, code-generated Scene2D skin for Pogo: Wordbound.
 *
 * The rounded, beveled UI textures are generated once at screen creation instead
 * of being redrawn by ShapeRenderer for every button and tile on every frame.
 */
internal class GameUiTheme : Disposable {
    private val skin = Skin()
    private val font = BitmapFont()

    val tileStyle: TextButtonStyle
    val selectedTileStyle: TextButtonStyle
    val clearButtonStyle: TextButtonStyle
    val attackIdleStyle: TextButtonStyle
    val attackReadyStyle: TextButtonStyle
    val primaryButtonStyle: TextButtonStyle
    val secondaryButtonStyle: TextButtonStyle
    val disabledButtonStyle: TextButtonStyle
    val overlayButtonStyle: TextButtonStyle

    init {
        font.data.setScale(1f)
        skin.add("game-font", font, BitmapFont::class.java)

        addDrawable(
            "tile", Color(0.97f, 0.91f, 0.75f, 1f),
            Color(0.43f, 0.29f, 0.16f, 1f), Color(1f, 0.99f, 0.88f, 1f)
        )
        addDrawable(
            "tile-down", Color(0.85f, 0.74f, 0.54f, 1f),
            Color(0.29f, 0.19f, 0.11f, 1f), Color(0.96f, 0.87f, 0.67f, 1f)
        )
        addDrawable(
            "tile-selected", Color(1f, 0.78f, 0.32f, 1f),
            Color(0.54f, 0.31f, 0.10f, 1f), Color(1f, 0.91f, 0.57f, 1f)
        )
        addDrawable(
            "tile-selected-down", Color(0.91f, 0.62f, 0.20f, 1f),
            Color(0.36f, 0.22f, 0.09f, 1f), Color(1f, 0.83f, 0.40f, 1f)
        )
        addDrawable(
            "wood", Color(0.43f, 0.29f, 0.17f, 1f),
            Color(0.21f, 0.13f, 0.08f, 1f), Color(0.65f, 0.47f, 0.28f, 1f)
        )
        addDrawable(
            "wood-down", Color(0.31f, 0.20f, 0.12f, 1f),
            Color(0.15f, 0.09f, 0.05f, 1f), Color(0.47f, 0.32f, 0.18f, 1f)
        )
        addDrawable(
            "attack-idle", Color(0.58f, 0.36f, 0.15f, 1f),
            Color(0.30f, 0.18f, 0.08f, 1f), Color(0.81f, 0.59f, 0.29f, 1f)
        )
        addDrawable(
            "attack-ready", Color(0.20f, 0.57f, 0.34f, 1f),
            Color(0.08f, 0.29f, 0.17f, 1f), Color(0.48f, 0.86f, 0.48f, 1f)
        )
        addDrawable(
            "primary", Color(0.92f, 0.68f, 0.28f, 1f),
            Color(0.46f, 0.28f, 0.10f, 1f), Color(1f, 0.88f, 0.55f, 1f)
        )
        addDrawable(
            "primary-down", Color(0.76f, 0.49f, 0.18f, 1f),
            Color(0.34f, 0.20f, 0.08f, 1f), Color(0.92f, 0.70f, 0.34f, 1f)
        )
        addDrawable(
            "secondary", Color(0.20f, 0.38f, 0.28f, 1f),
            Color(0.08f, 0.19f, 0.14f, 1f), Color(0.37f, 0.56f, 0.38f, 1f)
        )
        addDrawable(
            "secondary-down", Color(0.13f, 0.28f, 0.20f, 1f),
            Color(0.05f, 0.13f, 0.09f, 1f), Color(0.26f, 0.43f, 0.29f, 1f)
        )
        addDrawable(
            "disabled", Color(0.31f, 0.33f, 0.28f, 1f),
            Color(0.17f, 0.18f, 0.15f, 1f), Color(0.43f, 0.44f, 0.36f, 1f)
        )

        val tileInk = Color(0.22f, 0.16f, 0.10f, 1f)
        val parchmentInk = Color(0.99f, 0.95f, 0.82f, 1f)
        tileStyle = style("tile", "tile-down", tileInk)
        selectedTileStyle = style("tile-selected", "tile-selected-down", tileInk)
        clearButtonStyle = style("wood", "wood-down", parchmentInk)
        attackIdleStyle = style("attack-idle", "wood-down", parchmentInk)
        attackReadyStyle = style("attack-ready", "secondary-down", Color.WHITE)
        primaryButtonStyle = style("primary", "primary-down", tileInk)
        secondaryButtonStyle = style("secondary", "secondary-down", parchmentInk)
        disabledButtonStyle = style("disabled", "disabled", Color(0.78f, 0.77f, 0.66f, 1f))
        overlayButtonStyle = style("primary", "primary-down", tileInk)
    }

    private fun style(upName: String, downName: String, textColor: Color): TextButtonStyle =
        TextButtonStyle().apply {
            up = skin.getDrawable(upName)
            down = skin.getDrawable(downName)
            over = skin.getDrawable(upName)
            font = this@GameUiTheme.font
            fontColor = textColor
            downFontColor = textColor
            overFontColor = textColor
        }

    private fun addDrawable(name: String, fill: Color, edge: Color, highlight: Color) {
        val pixmap = Pixmap(256, 128, Pixmap.Format.RGBA8888)
        pixmap.setBlending(Pixmap.Blending.SourceOver)
        pixmap.setColor(0f, 0f, 0f, 0f)
        pixmap.fill()

        roundedRect(pixmap, 2, 2, 252, 124, 28, edge)
        roundedRect(pixmap, 10, 12, 236, 108, 24, fill)
        roundedRect(pixmap, 20, 82, 216, 24, 14, highlight)
        roundedRect(pixmap, 20, 24, 216, 8, 4, Color(1f, 1f, 1f, 0.20f))

        val texture = Texture(pixmap, true)
        texture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        skin.add("$name-texture", texture, Texture::class.java)
        skin.add(name, TextureRegionDrawable(TextureRegion(texture)), Drawable::class.java)
    }

    private fun roundedRect(
        pixmap: Pixmap,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        radius: Int,
        color: Color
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
        skin.dispose()
    }
}
