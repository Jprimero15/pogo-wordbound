package com.pogo.wordbound.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.pogo.wordbound.config.GameConfig
import kotlin.math.ceil

/**
 * Generates text atlases for the device's actual pixel density.
 *
 * The UI is authored in a 480x854 virtual stage. Glyphs are rasterized at
 * three times their final device-pixel size, then drawn back at the matching
 * world scale. This avoids enlarging LibGDX's tiny 15px default bitmap font.
 */
internal object GameFonts {
    private const val SUPERSAMPLE = 3f
    private const val BASE_FONT_PIXELS = 15f

    private val pixelScale: Float by lazy {
        minOf(
            Gdx.graphics.width.toFloat() / GameConfig.WORLD_WIDTH,
            Gdx.graphics.height.toFloat() / GameConfig.WORLD_HEIGHT
        ).coerceIn(0.65f, 4f)
    }

    private val rasterScale: Float
        get() = 1f / (pixelScale * SUPERSAMPLE)

    private val rasterSize: Int
        get() = ceil(BASE_FONT_PIXELS * pixelScale * SUPERSAMPLE).toInt().coerceIn(28, 192)

    fun createRegular(): BitmapFont = create("fonts/AtkinsonHyperlegible-Regular.ttf")

    fun createBold(): BitmapFont = create("fonts/AtkinsonHyperlegible-Bold.ttf")

    fun applyScale(font: BitmapFont, uiScale: Float) {
        font.data.setScale(uiScale * rasterScale)
    }

    private fun create(path: String): BitmapFont {
        val generator = FreeTypeFontGenerator(Gdx.files.internal(path))
        return try {
            val parameter = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
                size = rasterSize
                characters = FreeTypeFontGenerator.DEFAULT_CHARS + "—•’"
                kerning = true
                genMipMaps = false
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
