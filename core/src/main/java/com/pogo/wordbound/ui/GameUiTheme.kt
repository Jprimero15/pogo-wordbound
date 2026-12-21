package com.pogo.wordbound.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable

/**
 * Kenney CC0 fantasy UI skin. All textures are loaded once per screen and
 * nine-sliced so panels and controls retain their corner art on phone screens.
 */
internal class GameUiTheme : Disposable {
    val font = GameFonts.createBold()

    private val buttonBrown = texture("button_brown.png")
    private val buttonGrey = texture("button_grey.png")
    private val buttonRed = texture("button_red.png")
    private val panelBrown = texture("panel_brown.png")
    private val panelBorderBrown = texture("panel_border_brown.png")
    private val roundBrown = texture("round_brown.png")
    private val roundBrownDark = texture("round_brown_dark.png")
    private val roundDamagedBrown = texture("round_damaged_brown.png")
    private val bannerHanging = texture("banner_hanging.png")
    private val barBack = texture("round_brown_dark.png")
    private val greenLeft = texture("barGreen_horizontalLeft.png")
    private val greenMid = texture("barGreen_horizontalMid.png")
    private val greenRight = texture("barGreen_horizontalRight.png")
    private val redLeft = texture("barRed_horizontalLeft.png")
    private val redMid = texture("barRed_horizontalMid.png")
    private val redRight = texture("barRed_horizontalRight.png")
    private val blueLeft = texture("barBlue_horizontalLeft.png")
    private val blueMid = texture("barBlue_horizontalBlue.png")
    private val blueRight = texture("barBlue_horizontalRight.png")

    val panelDrawable: Drawable = patch(panelBrown, 18, 18, 18, 18)
    val frameDrawable: Drawable = patch(panelBorderBrown, 22, 22, 22, 22)
    val bannerDrawable: Drawable = TextureRegionDrawable(TextureRegion(bannerHanging))
    lateinit var letterTileDrawable: Drawable
        private set
    lateinit var selectedLetterTileDrawable: Drawable
        private set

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
        // The horizontal button art is the correct aspect ratio for the 5x7
        // letter cells. Using a square panel here squeezed the center and made
        // a second pale inset appear inside every tile.
        val normalTile = patch(buttonBrown, 20, 20, 14, 14)
        val selectedTile = patch(buttonGrey, 20, 20, 14, 14)
        val brownButton = patch(buttonBrown, 20, 20, 14, 14)
        val greyButton = patch(buttonGrey, 20, 20, 14, 14)
        val redButton = patch(buttonRed, 20, 20, 14, 14)
        val darkTile = patch(buttonGrey, 20, 20, 14, 14)
        val raisedTile = patch(buttonBrown, 20, 20, 14, 14)

        letterTileDrawable = patch(buttonBrown, 10, 10, 8, 8)
        selectedLetterTileDrawable = patch(buttonGrey, 10, 10, 8, 8)
        tileStyle = style(normalTile, raisedTile, Color(0.24f, 0.16f, 0.08f, 1f))
        // Selected board cells are empty placeholders, not broken/cracked
        // treasure tokens. A pressed blue-grey tile gives a subtle state cue.
        selectedTileStyle = style(selectedTile, darkTile, Color(0.20f, 0.13f, 0.06f, 1f))
        primaryButtonStyle = style(brownButton, greyButton, Color(0.20f, 0.13f, 0.06f, 1f))
        secondaryButtonStyle = style(greyButton, brownButton, Color(0.98f, 0.94f, 0.82f, 1f))
        disabledButtonStyle = style(greyButton, greyButton, Color(0.72f, 0.72f, 0.65f, 1f))
        attackIdleStyle = style(greyButton, redButton, Color(0.98f, 0.94f, 0.82f, 1f))
        attackReadyStyle = style(brownButton, redButton, Color(0.20f, 0.13f, 0.06f, 1f))
        utilityButtonStyle = style(greyButton, brownButton, Color(0.98f, 0.94f, 0.82f, 1f))
        spellButtonStyle = style(redButton, brownButton, Color(0.98f, 0.94f, 0.82f, 1f))
    }

    fun drawHealthBar(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, ratio: Float, enemy: Boolean) {
        drawBar(batch, x, y, width, height, ratio,
            if (enemy) redLeft else greenLeft,
            if (enemy) redMid else greenMid,
            if (enemy) redRight else greenRight)
    }

    fun drawManaBar(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, ratio: Float) {
        drawBar(batch, x, y, width, height, ratio, blueLeft, blueMid, blueRight)
    }

    private fun drawBar(
        batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, ratio: Float,
        left: Texture, middle: Texture, right: Texture
    ) {
        batch.draw(barBack, x, y, width, height)
        val fill = (width - height * 2f).coerceAtLeast(0f) * ratio.coerceIn(0f, 1f)
        if (ratio <= 0f) return
        batch.draw(left, x, y, height, height)
        if (fill > 0f) batch.draw(middle, x + height, y, fill, height)
        batch.draw(right, x + height + fill, y, height, height)
    }

    fun drawWordTile(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, selected: Boolean) {
        (if (selected) selectedLetterTileDrawable else letterTileDrawable).draw(batch, x, y, width, height)
    }

    private fun texture(file: String) = Texture(Gdx.files.internal("images/ui/$file")).apply {
        setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
    }

    private fun patch(texture: Texture, left: Int, right: Int, top: Int, bottom: Int): Drawable =
        NinePatchDrawable(NinePatch(texture, left, right, top, bottom))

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

    override fun dispose() {
        listOf(
            buttonBrown, buttonGrey, buttonRed, panelBrown, panelBorderBrown,
            roundBrown, roundBrownDark, roundDamagedBrown, bannerHanging, barBack,
            greenLeft, greenMid, greenRight, redLeft, redMid, redRight, blueLeft, blueMid, blueRight
        ).forEach(Texture::dispose)
        font.dispose()
    }
}
