package com.pogo.wordbound.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.NinePatch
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

    val panelDrawable: Drawable = patch(panelBrown, 18, 18, 18, 18)
    val frameDrawable: Drawable = patch(panelBorderBrown, 22, 22, 22, 22)
    val bannerDrawable: Drawable = TextureRegionDrawable(TextureRegion(bannerHanging))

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
        val normalTile = patch(panelBrown, 18, 18, 18, 18)
        val selectedTile = patch(roundDamagedBrown, 42, 42, 42, 42)
        val brownButton = patch(buttonBrown, 16, 16, 12, 12)
        val greyButton = patch(buttonGrey, 16, 16, 12, 12)
        val redButton = patch(buttonRed, 16, 16, 12, 12)
        val darkTile = patch(roundBrownDark, 42, 42, 42, 42)
        val raisedTile = patch(roundBrown, 42, 42, 42, 42)

        tileStyle = style(normalTile, raisedTile, Color(0.24f, 0.16f, 0.08f, 1f))
        selectedTileStyle = style(selectedTile, darkTile, Color(0.20f, 0.13f, 0.06f, 1f))
        primaryButtonStyle = style(brownButton, greyButton, Color(0.20f, 0.13f, 0.06f, 1f))
        secondaryButtonStyle = style(greyButton, brownButton, Color(0.98f, 0.94f, 0.82f, 1f))
        disabledButtonStyle = style(greyButton, greyButton, Color(0.72f, 0.72f, 0.65f, 1f))
        attackIdleStyle = style(greyButton, redButton, Color(0.98f, 0.94f, 0.82f, 1f))
        attackReadyStyle = style(brownButton, redButton, Color(0.20f, 0.13f, 0.06f, 1f))
        utilityButtonStyle = style(greyButton, brownButton, Color(0.98f, 0.94f, 0.82f, 1f))
        spellButtonStyle = style(redButton, brownButton, Color(0.98f, 0.94f, 0.82f, 1f))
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
            roundBrown, roundBrownDark, roundDamagedBrown, bannerHanging
        ).forEach(Texture::dispose)
        font.dispose()
    }
}
