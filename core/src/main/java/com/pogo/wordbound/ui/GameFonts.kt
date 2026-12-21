package com.pogo.wordbound.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.pogo.wordbound.config.GameConfig
import kotlin.math.ceil

/**
 * Roboto Condensed keeps interface copy compact and consistent.
 * Glyphs are rasterized above display resolution, then drawn in the game's
 * 480x854 logical coordinate system to avoid scaling a tiny default bitmap.
 */
internal object GameFonts {
    private const val SUPERSAMPLE = 2f
    private const val BASE_WORLD_SIZE = 15f

    private val pixelScale: Float by lazy {
        minOf(
            Gdx.graphics.width.toFloat() / GameConfig.WORLD_WIDTH,
            Gdx.graphics.height.toFloat() / GameConfig.WORLD_HEIGHT
        ).coerceIn(0.65f, 4f)
    }

    private val rasterScale: Float
        get() = 1f / (pixelScale * SUPERSAMPLE)

    private val rasterSize: Int
        get() = ceil(BASE_WORLD_SIZE * pixelScale * SUPERSAMPLE).toInt().coerceIn(24, 192)

    fun createRegular(): BitmapFont = create(bold = false)

    fun createBold(): BitmapFont = create(bold = true)

    fun applyScale(font: BitmapFont, uiScale: Float) {
        // Always apply one uniform scale factor; never widen glyphs to fill a control.
        font.data.setScale(uiScale * rasterScale)
    }

    /** Fit Scene2D labels by reducing uniform font size, never by stretching text. */
    fun fitLabel(label: Label, availableWidth: Float, preferredScale: Float = 1f) {
        val text = label.text.toString()
        if (text.isEmpty()) {
            label.setFontScale(preferredScale, preferredScale)
            return
        }
        val measure = GlyphLayout()
        measure.setText(label.style.font, text)
        val width = availableWidth.coerceAtLeast(1f)
        val fittedScale = if (measure.width > width && measure.width > 0f) {
            (preferredScale * width / measure.width).coerceAtLeast(0.30f)
        } else {
            preferredScale
        }
        label.setFontScale(fittedScale, fittedScale)
    }

    private fun create(bold: Boolean): BitmapFont {
        val generator = FreeTypeFontGenerator(Gdx.files.internal("fonts/RobotoCondensed[wght].ttf"))
        return try {
            val parameter = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
                size = rasterSize
                characters = FreeTypeFontGenerator.DEFAULT_CHARS + "—•’"
                kerning = true
                genMipMaps = false
                color = Color.WHITE
                borderWidth = if (bold) (rasterSize * 0.018f).coerceAtLeast(0.65f) else 0f
                borderColor = Color.WHITE
                minFilter = Texture.TextureFilter.Linear
                magFilter = Texture.TextureFilter.Linear
            }
            generator.generateFont(parameter).apply {
                setUseIntegerPositions(false)
                regions.forEach { region ->
                    region.texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                }
                data.setScale(rasterScale)
            }
        } finally {
            generator.dispose()
        }
    }
}
