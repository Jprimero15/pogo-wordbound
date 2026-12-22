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
    private const val SUPERSAMPLE = 4f
    private const val BASE_WORLD_SIZE = 16f
    // Reused on the LibGDX render thread; fitting dozens of tile labels no
    // longer allocates a GlyphLayout for every refresh.
    private val labelMeasure = GlyphLayout()

    private val pixelScale: Float by lazy {
        minOf(
            Gdx.graphics.width.toFloat() / GameConfig.WORLD_WIDTH,
            Gdx.graphics.height.toFloat() / GameConfig.WORLD_HEIGHT
        ).coerceIn(0.65f, 4f)
    }

    private val rasterScale: Float
        get() = 1f / (pixelScale * SUPERSAMPLE)

    private val rasterSize: Int
        get() = ceil(BASE_WORLD_SIZE * pixelScale * SUPERSAMPLE).toInt().coerceIn(32, 256)

    fun createRegular(): BitmapFont = create(bold = false)

    fun createBold(): BitmapFont = create(bold = true)

    fun applyScale(font: BitmapFont, uiScale: Float) {
        // Always apply one uniform scale factor; never widen glyphs to fill a control.
        font.data.setScale(uiScale * rasterScale)
    }

    /**
     * Fit Scene2D labels using the same raster scale as direct BitmapFont draws.
     *
     * Label.setFontScale is an absolute scale override. Passing only the desired
     * UI multiplier here discards the supersampling compensation configured on
     * the generated BitmapFont, making every button label several times too big.
     * Reset to the base raster scale before measuring as Scene2D may have left
     * the shared font at the previous label's scale after the last Stage.draw().
     */
    fun fitLabel(label: Label, availableWidth: Float, preferredScale: Float = 1f) {
        val font = label.style.font
        font.data.setScale(rasterScale)

        val text = label.text.toString()
        labelMeasure.setText(font, text)

        val fittedScale = Scene2dFontScale.calculate(
            baseRasterScale = rasterScale,
            measuredWidth = labelMeasure.width,
            availableWidth = availableWidth.coerceAtLeast(1f),
            preferredScale = preferredScale
        )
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
                // The previous bold font was generated identically to regular.
                // A modest same-colour stroke gives headings/buttons a firmer weight.
                borderWidth = if (bold) 2.0f else 0f
                borderColor = Color.WHITE
                borderStraight = true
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
