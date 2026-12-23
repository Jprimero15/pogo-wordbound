package com.pogo.wordbound.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.utils.Disposable
import com.pogo.wordbound.config.GameConfig
import kotlin.math.ceil

/**
 * Shared pair of supersampled font atlases owned by the Game instance so
 * screen transitions never regenerate FreeType textures.
 */
class SharedGameFonts : Disposable {
    val regular: BitmapFont = GameFonts.createRegular()
    val bold: BitmapFont = GameFonts.createBold()

    override fun dispose() {
        regular.dispose()
        bold.dispose()
    }
}

/**
 * Roboto Condensed keeps interface copy compact and consistent.
 * Glyphs are rasterized above display resolution, then drawn in the game's
 * 480x854 logical coordinate system to avoid scaling a tiny default bitmap.
 */
internal object GameFonts {
    private const val SUPERSAMPLE = 4f
    private const val BASE_WORLD_SIZE = 16f
    private val labelMeasure = GlyphLayout()
    private val drawLayout = GlyphLayout()
    private val defaultShadow = Color(0.06f, 0.03f, 0.01f, 0.78f)

    private val pixelScale: Float by lazy {
        val width = Gdx.graphics.width.coerceAtLeast(1).toFloat()
        val height = Gdx.graphics.height.coerceAtLeast(1).toFloat()
        minOf(width / GameConfig.WORLD_WIDTH, height / GameConfig.WORLD_HEIGHT).coerceIn(0.65f, 4f)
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

    /**
     * Draw text horizontally centered at [centerX] and vertically centered around
     * [centerY] (compensating for LibGDX BitmapFont's top-aligned Y anchor).
     */
    fun drawMidlineCentered(
        batch: SpriteBatch,
        font: BitmapFont,
        text: String,
        centerX: Float,
        centerY: Float,
        maxWidth: Float,
        preferredScale: Float,
        color: Color,
        shadowColor: Color = defaultShadow,
        shadowOffset: Float = 1.3f
    ) {
        var scale = preferredScale
        applyScale(font, scale)
        drawLayout.setText(font, text)
        if (drawLayout.width > maxWidth && drawLayout.width > 0f) {
            scale = (scale * maxWidth / drawLayout.width).coerceAtLeast(0.01f)
            applyScale(font, scale)
            drawLayout.setText(font, text)
        }
        val drawX = centerX - drawLayout.width / 2f
        val drawY = centerY + drawLayout.height / 2f
        if (shadowOffset > 0f) {
            for (index in 0 until drawLayout.runs.size) {
                drawLayout.runs.get(index).color.set(shadowColor)
            }
            font.draw(batch, drawLayout, drawX + shadowOffset, drawY - shadowOffset)
        }
        for (index in 0 until drawLayout.runs.size) {
            drawLayout.runs.get(index).color.set(color)
        }
        font.draw(batch, drawLayout, drawX, drawY)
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
                borderWidth = if (bold) 2.1f else 0f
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
