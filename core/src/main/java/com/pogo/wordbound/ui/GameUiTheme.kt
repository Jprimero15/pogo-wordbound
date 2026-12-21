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
    private val bannerHanging = texture("banner_hanging.png")
    private val wordToken = texture("round_brown.png")
    private val selectedWordToken = texture("round_brown_dark.png")
    private val backLeft = texture("barBack_horizontalLeft.png")
    private val backMid = texture("barBack_horizontalMid.png")
    private val backRight = texture("barBack_horizontalRight.png")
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
        // The source controls are 2x art. Smaller vertical insets retain a
        // generous parchment face on the shallow 5x7 game-board cells.
        val normalTile = patch(buttonBrown, 18, 18, 8, 8)
        val selectedTile = patch(buttonGrey, 18, 18, 8, 8)
        val brownButton = patch(buttonBrown, 18, 18, 8, 8)
        val greyButton = patch(buttonGrey, 18, 18, 8, 8)
        val redButton = patch(buttonRed, 18, 18, 8, 8)
        val raisedTile = patch(buttonBrown, 18, 18, 8, 8)

        // The assembled-word tray uses square medallions, not a compressed
        // 2:1 button texture. TextureRegionDrawable preserves their round shape.
        letterTileDrawable = TextureRegionDrawable(TextureRegion(wordToken))
        selectedLetterTileDrawable = TextureRegionDrawable(TextureRegion(selectedWordToken))
        tileStyle = style(normalTile, raisedTile, Color(0.24f, 0.16f, 0.08f, 1f))
        // Picked cells become neutral recessed placeholders; no cracked or
        // decorative glyph artwork appears in the original board position.
        selectedTileStyle = style(selectedTile, selectedTile, Color(0.20f, 0.13f, 0.06f, 1f))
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
        val cap = minOf(height, width / 2f)
        val trackMiddle = (width - cap * 2f).coerceAtLeast(0f)
        batch.draw(backLeft, x, y, cap, height)
        if (trackMiddle > 0f) batch.draw(backMid, x + cap, y, trackMiddle, height)
        batch.draw(backRight, x + width - cap, y, cap, height)

        val fillWidth = width * ratio.coerceIn(0f, 1f)
        if (fillWidth <= 0f) return

        // Avoid a fixed two-cap minimum fill at very low health or mana.
        // The visible fill now stays proportional to the actual ratio.
        if (fillWidth <= cap) {
            batch.draw(left, x, y, fillWidth, height)
            return
        }

        batch.draw(left, x, y, cap, height)
        val remaining = fillWidth - cap
        if (remaining <= cap) {
            batch.draw(right, x + cap, y, remaining, height)
            return
        }

        val fillMiddle = remaining - cap
        batch.draw(middle, x + cap, y, fillMiddle, height)
        batch.draw(right, x + cap + fillMiddle, y, cap, height)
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
            buttonBrown, buttonGrey, buttonRed, panelBrown, panelBorderBrown, bannerHanging,
            wordToken, selectedWordToken, backLeft, backMid, backRight, greenLeft, greenMid, greenRight,
            redLeft, redMid, redRight, blueLeft, blueMid, blueRight
        ).forEach(Texture::dispose)
        font.dispose()
    }
}
