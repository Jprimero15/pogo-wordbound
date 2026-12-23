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
    private val chapterBadgePatch = NinePatch(chapterBadge, 36, 36, 18, 18)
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

    val characterShadowRegion: TextureRegion = TextureRegion(tileShadow)
    private val tileShadowDrawable: Drawable = TextureRegionDrawable(characterShadowRegion)
    private val tileShadowTint = Color(0.03f, 0.015f, 0.005f, 0.56f)
    private val hpTrackPatch = NinePatch(hpTrack, 22, 22, 8, 8)
    private val hpGreenPatch = NinePatch(hpGreen, 22, 22, 8, 8)
    private val hpRedPatch = NinePatch(hpRed, 22, 22, 8, 8)
    private val modalPatch: Drawable = NinePatchDrawable(NinePatch(modalPanel, 48, 48, 48, 48))

    val modalPanelDrawable: Drawable
        get() = modalPatch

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
        val greenUp = TextureRegionDrawable(TextureRegion(attackGreen))
        val greenDown = TextureRegionDrawable(TextureRegion(attackGreenPressed))
        val blueUp = TextureRegionDrawable(TextureRegion(blueButton))
        val blueDown = TextureRegionDrawable(TextureRegion(blueButtonPressed))

        tileStyle = style(tileUp, tileDown, Color(0.16f, 0.09f, 0.03f, 1f))
        pressedTileStyle = style(tileDown, tileDown, Color(0.16f, 0.09f, 0.03f, 1f))
        selectedTileStyle = style(selectedUp, tileDown, Color(0.24f, 0.12f, 0.02f, 1f))
        validTileStyle = style(validUp, validUp, Color(0.08f, 0.20f, 0.07f, 1f))
        invalidTileStyle = style(invalidUp, invalidUp, Color(0.34f, 0.06f, 0.04f, 1f))
        primaryButtonStyle = style(greenUp, greenDown, Color.WHITE)
        secondaryButtonStyle = style(blueUp, blueDown, Color.WHITE)
        disabledButtonStyle = TextButtonStyle().apply {
            up = blueUp
            down = blueDown
            over = blueUp
            font = this@GameUiTheme.font
            fontColor = Color(0.76f, 0.80f, 0.86f, 0.85f)
            disabledFontColor = Color(0.64f, 0.68f, 0.74f, 0.80f)
        }
        pauseButtonStyle = TextButtonStyle().apply {
            up = pauseDrawable
            down = pauseDrawable
            over = pauseDrawable
            font = this@GameUiTheme.font
            fontColor = Color.WHITE
        }
        attackIdleStyle = TextButtonStyle().apply {
            up = greenUp
            down = greenDown
            over = greenUp
            font = this@GameUiTheme.font
            fontColor = Color(0.90f, 0.96f, 0.88f, 0.90f)
            downFontColor = Color.WHITE
            disabledFontColor = Color(0.84f, 0.92f, 0.84f, 0.78f)
        }
        attackReadyStyle = primaryButtonStyle
    }

    fun drawOrnateBoardFrame(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        batch.draw(boardFrame, x, y, width, height)
    }

    fun drawWordTrayBar(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        batch.draw(wordTrayBar, x, y, width, height)
    }

    fun drawModalPanel(
        batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, alpha: Float = 1f
    ) {
        val previous = batch.color.cpy()
        batch.color = Color(1f, 1f, 1f, alpha.coerceIn(0f, 1f))
        modalPatch.draw(batch, x, y, width, height)
        batch.color = previous
    }

    fun drawStatusBacking(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        val previous = batch.color.cpy()
        batch.color = Color(0.025f, 0.035f, 0.04f, 0.88f)
        tileShadowDrawable.draw(batch, x, y, width, height)
        batch.color = previous
    }

    fun drawOverlayDimmer(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, alpha: Float) {
        val previous = batch.color.cpy()
        batch.color = Color(0.015f, 0.02f, 0.025f, alpha.coerceIn(0f, 0.78f))
        batch.draw(overlayPixel, x, y, width, height)
        batch.color = previous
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
        // The 22px NinePatch side caps overlap when the remaining fill is
        // narrower than 44px, so use a plain texture draw at low health.
        if (fillWidth < 44f) {
            batch.draw(if (enemy) hpRed else hpGreen, x, y, fillWidth, height)
        } else {
            (if (enemy) hpRedPatch else hpGreenPatch).draw(batch, x, y, fillWidth, height)
        }
    }

    /** Soft offset shadow beneath each square letter cell; drawn before Scene2D actors. */
    fun drawBoardTileShadows(batch: SpriteBatch) {
        batch.color = tileShadowTint
        repeat(BoardTileLayout.TILE_COUNT) { index ->
            tileShadowDrawable.draw(
                batch,
                BoardTileLayout.tileX(index) + 1.5f,
                BoardTileLayout.tileY(index) - 3.5f,
                BoardTileLayout.TILE_SIZE,
                BoardTileLayout.TILE_SIZE
            )
        }
        batch.setColor(1f, 1f, 1f, 1f)
    }

    fun drawWordTile(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, selected: Boolean) {
        (if (selected) selectedLetterTileDrawable else trayTileDrawable).draw(batch, x, y, width, height)
    }

    private fun texture(internalPath: String): Texture =
        assets.get(internalPath, Texture::class.java)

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
        if (ownsFont) font.dispose()
    }
}
