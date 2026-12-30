package com.pogo.wordbound.ui

import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable

/**
 * Illustrated fantasy UI theme using locally bundled supersampled textures
 * that match the user's visual reference (ivory wooden tiles, gilded ivy board
 * frame, emerald ATTACK pill, blue beveled controls, glossy HP bars).
 */
class GameUiTheme(
    private val assets: AssetManager,
    sharedBoldFont: BitmapFont? = null
) : Disposable {
    private val ownsFont = sharedBoldFont == null
    val font: BitmapFont = sharedBoldFont ?: GameFonts.createBold()

    private val boardFrame = texture("images/illustrated/board-frame-ornate.png")
    private val tileStates = texture("images/illustrated/ui/tile-states.png")
    private val tileNormalRegion = TextureRegion(tileStates, 0, 0, 192, 192)
    private val tilePressedRegion = TextureRegion(tileStates, 192, 0, 192, 192)
    private val tileSelectedRegion = TextureRegion(tileStates, 384, 0, 192, 192)
    private val tileValidRegion = TextureRegion(tileStates, 576, 0, 192, 192)
    private val tileInvalidRegion = TextureRegion(tileStates, 768, 0, 192, 192)
    private val tileTray = texture("images/illustrated/ui/tile-tray.png")
    private val wordTrayBar = texture("images/illustrated/ui/word-tray-bar.png")
    private val attackGreen = texture("images/illustrated/ui/btn-attack-green.png")
    private val attackGreenPressed = texture("images/illustrated/ui/btn-attack-green-pressed.png")
    private val attackGlow = texture("images/illustrated/ui/btn-attack-ready-glow.png")
    private val blueButton = texture("images/illustrated/ui/btn-blue-bevel.png")
    private val blueButtonPressed = texture("images/illustrated/ui/btn-blue-bevel-pressed.png")
    private val pauseRound = texture("images/illustrated/ui/btn-pause-round.png")
    private val nameplateHero = texture("images/illustrated/ui/nameplate-hero.png")
    private val nameplateEnemy = texture("images/illustrated/ui/nameplate-enemy.png")
    private val chapterBadge = texture("images/illustrated/ui/chapter-badge.png")
    private val chapterBadgePatch = scaledPatch(chapterBadge, 36, 36, 18, 18, 0.40f)
    private val waveScorePill = texture("images/illustrated/ui/wave-score-pill.png")
    private val wordsCounterPanel = texture("images/illustrated/ui/words-counter-panel.png")
    private val hpTrack = texture("images/illustrated/ui/hp-bar-track.png")
    private val hpGreen = texture("images/illustrated/ui/hp-bar-green.png")
    private val hpRed = texture("images/illustrated/ui/hp-bar-red.png")
    private val crossedSwords = texture("images/illustrated/ui/icon-crossed-swords.png")
    private val refreshIcon = texture("images/illustrated/ui/icon-refresh.png")
    private val wordGlowStreak = texture("images/illustrated/ui/word-glow-streak.png")
    private val modalPanel = texture("images/illustrated/ui/panel-modal-ornate.png")
    private val tileShadow = texture("images/ui/round_brown_dark.png")
    private val overlayPixel = Pixmap(1, 1, Pixmap.Format.RGBA8888).let { pixmap ->
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        Texture(pixmap).also { pixmap.dispose() }
    }

    private val characterShadowRegionInternal: TextureRegion = TextureRegion(tileShadow)
    val characterShadowRegion: TextureRegion
        get() = characterShadowRegionInternal
    private val tileShadowDrawable: Drawable = TextureRegionDrawable(characterShadowRegionInternal)
    private val tileShadowTint = Color(0.03f, 0.015f, 0.005f, 0.60f)
    private val statusBackingTint = Color(0.025f, 0.035f, 0.04f, 0.88f)
    private val boardFrameShadowTint = Color(0.02f, 0.01f, 0.005f, 0.52f)
    private val savedColor = Color(Color.WHITE)
    private val hpTrackPatch = scaledPatch(hpTrack, 22, 22, 8, 8, 0.46f)
    private val hpGreenPatch = scaledPatch(hpGreen, 22, 22, 8, 8, 0.46f)
    private val hpRedPatch = scaledPatch(hpRed, 22, 22, 8, 8, 0.46f)
    private val modalPatch: Drawable = NinePatchDrawable(scaledPatch(modalPanel, 48, 48, 48, 48, 0.48f))
    private val attackGray = createGrayPillTexture(pressed = false)
    private val attackGrayPressed = createGrayPillTexture(pressed = true)

    val modalPanelDrawable: Drawable
        get() = modalPatch
    val overlayPixelDrawable: Drawable = TextureRegionDrawable(TextureRegion(overlayPixel))

    val swordIconDrawable: Drawable = TextureRegionDrawable(TextureRegion(crossedSwords))
    val refreshIconDrawable: Drawable = TextureRegionDrawable(TextureRegion(refreshIcon))
    private val pauseDrawable: Drawable = TextureRegionDrawable(TextureRegion(pauseRound))
    private val trayTileDrawable: Drawable = TextureRegionDrawable(TextureRegion(tileTray))
    private val selectedLetterTileDrawable: Drawable = TextureRegionDrawable(tileSelectedRegion)

    val tileStyle: TextButtonStyle
    val pressedTileStyle: TextButtonStyle
    val selectedTileStyle: TextButtonStyle
    val validTileStyle: TextButtonStyle
    val invalidTileStyle: TextButtonStyle
    val primaryButtonStyle: TextButtonStyle
    val secondaryButtonStyle: TextButtonStyle
    val disabledButtonStyle: TextButtonStyle
    val pauseButtonStyle: TextButtonStyle
    val attackIdleStyle: TextButtonStyle
    val attackReadyStyle: TextButtonStyle

    init {
        val tileUp = TextureRegionDrawable(tileNormalRegion)
        val tileDown = TextureRegionDrawable(tilePressedRegion)
        val selectedUp = TextureRegionDrawable(tileSelectedRegion)
        val validUp = TextureRegionDrawable(tileValidRegion)
        val invalidUp = TextureRegionDrawable(tileInvalidRegion)
        // Scale NinePatch borders from source pixels (600x180, 240x160) into logical
        // world units so rounded caps stay proportional on every button size.
        val greenUp = NinePatchDrawable(scaledPatch(attackGreen, 68, 68, 32, 32, 0.36f))
        val greenDown = NinePatchDrawable(scaledPatch(attackGreenPressed, 68, 68, 32, 32, 0.36f))
        val grayUp = NinePatchDrawable(scaledPatch(attackGray, 68, 68, 32, 32, 0.36f))
        val grayDown = NinePatchDrawable(scaledPatch(attackGrayPressed, 68, 68, 32, 32, 0.36f))
        val blueUp = NinePatchDrawable(scaledPatch(blueButton, 36, 36, 26, 26, 0.40f))
        val blueDown = NinePatchDrawable(scaledPatch(blueButtonPressed, 36, 36, 26, 26, 0.40f))

        tileStyle = style(tileUp, tileDown, Color(0.16f, 0.09f, 0.03f, 1f))
        pressedTileStyle = style(tileDown, tileDown, Color(0.16f, 0.09f, 0.03f, 1f))
        selectedTileStyle = style(selectedUp, tileDown, Color(0.24f, 0.12f, 0.02f, 1f))
        validTileStyle = style(validUp, validUp, Color(0.06f, 0.18f, 0.05f, 1f))
        invalidTileStyle = style(invalidUp, invalidUp, Color(0.28f, 0.05f, 0.03f, 1f))
        primaryButtonStyle = style(greenUp, greenDown, Color.WHITE)
        secondaryButtonStyle = style(blueUp, blueDown, Color.WHITE)
        disabledButtonStyle = TextButtonStyle().apply {
            up = grayUp
            down = grayDown
            over = grayUp
            font = this@GameUiTheme.font
            fontColor = Color(0.76f, 0.78f, 0.80f, 0.88f)
            disabledFontColor = Color(0.70f, 0.72f, 0.75f, 0.82f)
        }
        pauseButtonStyle = TextButtonStyle().apply {
            up = pauseDrawable
            down = pauseDrawable
            over = pauseDrawable
            font = this@GameUiTheme.font
            fontColor = Color.WHITE
        }
        attackIdleStyle = TextButtonStyle().apply {
            up = grayUp
            down = grayDown
            over = grayUp
            font = this@GameUiTheme.font
            fontColor = Color(0.84f, 0.86f, 0.88f, 0.92f)
            downFontColor = Color(0.92f, 0.93f, 0.95f, 0.96f)
            disabledFontColor = Color(0.80f, 0.82f, 0.84f, 0.86f)
        }
        attackReadyStyle = primaryButtonStyle
    }

    fun drawOrnateBoardFrame(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        savedColor.set(batch.color)
        batch.color = boardFrameShadowTint
        tileShadowDrawable.draw(batch, x - 6f, y - 10f, width + 12f, height + 12f)
        batch.color = savedColor
        batch.draw(boardFrame, x, y, width, height)
    }

    fun drawWordTrayBar(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        batch.draw(wordTrayBar, x, y, width, height)
    }

    fun drawModalPanel(
        batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, alpha: Float = 1f
    ) {
        savedColor.set(batch.color)
        batch.setColor(1f, 1f, 1f, alpha.coerceIn(0f, 1f))
        modalPatch.draw(batch, x, y, width, height)
        batch.color = savedColor
    }

    fun drawStatusBacking(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        savedColor.set(batch.color)
        batch.color = statusBackingTint
        tileShadowDrawable.draw(batch, x, y, width, height)
        batch.color = savedColor
    }

    fun drawOverlayDimmer(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, alpha: Float) {
        savedColor.set(batch.color)
        batch.setColor(0.015f, 0.02f, 0.025f, alpha.coerceIn(0f, 0.78f))
        batch.draw(overlayPixel, x, y, width, height)
        batch.color = savedColor
    }

    fun drawHeroNameplate(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        batch.draw(nameplateHero, x, y, width, height)
    }

    fun drawEnemyNameplate(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        batch.draw(nameplateEnemy, x, y, width, height)
    }

    fun drawChapterBadge(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        chapterBadgePatch.draw(batch, x, y, width, height)
    }

    fun drawWaveScorePill(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        batch.draw(waveScorePill, x, y, width, height)
    }

    fun drawWordsCounterPanel(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        batch.draw(wordsCounterPanel, x, y, width, height)
    }

    fun drawAttackGlow(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, alpha: Float) {
        val prev = batch.color.a
        batch.setColor(1f, 1f, 1f, alpha.coerceIn(0f, 1f))
        batch.draw(attackGlow, x, y, width, height)
        batch.setColor(1f, 1f, 1f, prev)
    }

    fun drawWordGlowStreak(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, alpha: Float) {
        val prev = batch.color.a
        batch.setColor(1f, 1f, 1f, alpha.coerceIn(0f, 1f))
        batch.draw(wordGlowStreak, x, y, width, height)
        batch.setColor(1f, 1f, 1f, prev)
    }

    fun drawHealthBar(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, ratio: Float, enemy: Boolean) {
        hpTrackPatch.draw(batch, x, y, width, height)
        val clamped = ratio.coerceIn(0f, 1f)
        if (clamped <= 0f) return
        val fillWidth = width * clamped
        if (fillWidth <= 1f) return
        // The scaled NinePatch side caps (~10px each) overlap below ~21px width.
        if (fillWidth < 22f) {
            batch.draw(if (enemy) hpRed else hpGreen, x, y, fillWidth, height)
        } else {
            (if (enemy) hpRedPatch else hpGreenPatch).draw(batch, x, y, fillWidth, height)
        }
    }

    /** Soft recessed shadow beneath each square letter cell; drawn before Scene2D actors. */
    fun drawBoardTileShadows(batch: SpriteBatch) {
        savedColor.set(batch.color)
        batch.color = tileShadowTint
        repeat(BoardTileLayout.TILE_COUNT) { index ->
            tileShadowDrawable.draw(
                batch,
                BoardTileLayout.tileX(index) - 1f,
                BoardTileLayout.tileY(index) - 4.5f,
                BoardTileLayout.TILE_SIZE + 2f,
                BoardTileLayout.TILE_SIZE + 2f
            )
        }
        batch.color = savedColor
    }

    fun drawWordTile(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, selected: Boolean) {
        (if (selected) selectedLetterTileDrawable else trayTileDrawable).draw(batch, x, y, width, height)
    }

    private fun scaledPatch(
        texture: Texture, left: Int, right: Int, top: Int, bottom: Int, scale: Float
    ): NinePatch = NinePatch(texture, left, right, top, bottom).apply {
        scale(scale, scale)
    }

    private fun texture(internalPath: String): Texture =
        assets.get(internalPath, Texture::class.java)

    /** Generates a beveled neutral-gray pill matching btn-attack-green.png (600x180). */
    private fun createGrayPillTexture(pressed: Boolean): Texture {
        val width = 600
        val height = 180
        val radius = 56f
        val border = 8f
        val innerBorder = 14f
        val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
        pixmap.setColor(0f, 0f, 0f, 0f)
        pixmap.fill()

        val outerDark = if (pressed) Color(0.14f, 0.15f, 0.17f, 1f) else Color(0.18f, 0.19f, 0.21f, 1f)
        val rimHighlight = if (pressed) Color(0.32f, 0.34f, 0.37f, 1f) else Color(0.56f, 0.58f, 0.62f, 1f)
        val topFill = if (pressed) Color(0.30f, 0.32f, 0.35f, 1f) else Color(0.46f, 0.48f, 0.51f, 1f)
        val bottomFill = if (pressed) Color(0.22f, 0.24f, 0.26f, 1f) else Color(0.29f, 0.31f, 0.34f, 1f)
        val halfW = (width - 1) / 2f
        val halfH = (height - 1) / 2f
        val innerW = halfW - radius
        val innerH = halfH - radius

        for (y in 0 until height) {
            val v = y.toFloat() / (height - 1).toFloat()
            val dy = kotlin.math.max(0f, kotlin.math.abs(y - halfH) - innerH)
            for (x in 0 until width) {
                val dx = kotlin.math.max(0f, kotlin.math.abs(x - halfW) - innerW)
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                if (dist > radius + 1f) continue
                val aa = (radius + 1f - dist).coerceIn(0f, 1f)
                val c = when {
                    dist > radius - border -> outerDark
                    dist > radius - innerBorder -> rimHighlight
                    else -> {
                        val t = if (pressed) 1f - v else v
                        val r = bottomFill.r + (topFill.r - bottomFill.r) * t
                        val g = bottomFill.g + (topFill.g - bottomFill.g) * t
                        val b = bottomFill.b + (topFill.b - bottomFill.b) * t
                        val gloss = if (!pressed && v > 0.62f) ((v - 0.62f) / 0.38f) * 0.10f else 0f
                        pixmap.drawPixel(x, height - 1 - y, Color.rgba8888(r + gloss, g + gloss, b + gloss, aa))
                        continue
                    }
                }
                pixmap.drawPixel(x, height - 1 - y, Color.rgba8888(c.r, c.g, c.b, c.a * aa))
            }
        }
        return Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            pixmap.dispose()
        }
    }

    private fun style(up: Drawable, down: Drawable, color: Color) = TextButtonStyle().apply {
        this.up = up
        this.down = down
        over = up
        font = this@GameUiTheme.font
        fontColor = color
        downFontColor = color
        overFontColor = color
        disabledFontColor = Color(0.24f, 0.27f, 0.29f, 1f)
    }

    override fun dispose() {
        overlayPixel.dispose()
        attackGray.dispose()
        attackGrayPressed.dispose()
        if (ownsFont) font.dispose()
    }
}
