package com.pogo.wordbound.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable

/**
 * A raster-only, layered tile face: a dark timber rim with a softly inset
 * enamel surface. The inset creates readable 2.5D depth without vector shapes.
 */
private class LayeredTileDrawable(
    private val rim: Drawable,
    private val face: Drawable,
    private val faceInset: Float,
    private val faceTint: Color
) : BaseDrawable() {
    private val restoreColor = Color()

    override fun draw(batch: Batch, x: Float, y: Float, width: Float, height: Float) {
        rim.draw(batch, x, y, width, height)
        restoreColor.set(batch.color)
        val inset = faceInset.coerceAtMost(minOf(width, height) * 0.18f)
        batch.color = faceTint
        face.draw(
            batch,
            x + inset,
            y + inset,
            (width - inset * 2f).coerceAtLeast(0f),
            (height - inset * 2f).coerceAtLeast(0f)
        )
        batch.color = restoreColor
    }
}

/** Kenney CC0 depth-gradient skin with nine-sliced raised controls. */
internal class GameUiTheme : Disposable {
    val font = GameFonts.createBold()

    private val goldButton = texture("depth-gold-rectangle.png")
    private val goldButtonFlat = texture("depth-gold-rectangle-flat.png")
    private val greenButton = texture("depth-green-rectangle.png")
    private val greenButtonFlat = texture("depth-green-rectangle-flat.png")
    private val blueButton = texture("depth-blue-rectangle.png")
    private val blueButtonFlat = texture("depth-blue-rectangle-flat.png")
    private val greyButton = texture("depth-grey-rectangle.png")
    private val greyButtonFlat = texture("depth-grey-rectangle-flat.png")
    private val goldTile = texture("depth-gold-square.png")
    private val blueTile = texture("depth-blue-square.png")
    private val woodTile = texture("round_brown.png")
    private val tileShadow = texture("round_brown_dark.png")
    private val tileShadowDrawable: Drawable = TextureRegionDrawable(TextureRegion(tileShadow))
    private val tileShadowTint = Color(0.025f, 0.018f, 0.010f, 0.52f)
    private val panelBlue = texture("panel-grey-blue.png")
    private val darkWood = texture("oga-dark-wood-board.jpg")
    private val goldFrame = texture("oga-golden-border.png")
    // Nine-slicing preserves the detailed corners instead of stretching the
    // square source frame into the portrait board panel's rectangular bounds.
    private val goldFrameDrawable: Drawable =
        NinePatchDrawable(NinePatch(goldFrame, 44, 44, 44, 44))
    private val swordIcon = texture("kenney-sword.png")
    private val shieldIcon = texture("kenney-shield.png")
    private val refreshIcon = texture("kenney-refresh.png")
    private val woodSurfaceTint = Color(0.94f, 0.82f, 0.66f, 1f)
    private val goldIconTint = Color(1f, 0.80f, 0.34f, 1f)
    val swordIconDrawable: Drawable = TextureRegionDrawable(TextureRegion(swordIcon))
    val shieldIconDrawable: Drawable = TextureRegionDrawable(TextureRegion(shieldIcon))
    val refreshIconDrawable: Drawable = TextureRegionDrawable(TextureRegion(refreshIcon))

    private val backLeft = texture("barBack_horizontalLeft.png")
    private val backMid = texture("barBack_horizontalMid.png")
    private val backRight = texture("barBack_horizontalRight.png")
    private val greenLeft = texture("barGreen_horizontalLeft.png")
    private val greenMid = texture("barGreen_horizontalMid.png")
    private val greenRight = texture("barGreen_horizontalRight.png")
    private val redLeft = texture("barRed_horizontalLeft.png")
    private val redMid = texture("barRed_horizontalMid.png")
    private val redRight = texture("barRed_horizontalRight.png")

    val panelDrawable: Drawable = patch(panelBlue, 24, 24, 24, 24)
    val frameDrawable: Drawable = panelDrawable
    val titleBannerDrawable: Drawable = patch(goldButton, 28, 28, 18, 18)
    val bannerDrawable: Drawable = titleBannerDrawable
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

    init {
        // Each letter tile is a true square stack: dark timber edge, inset
        // textured face, and a darker pressed state. The same drawable is used
        // on the board and in the animated word tray.
        val rim = TextureRegionDrawable(TextureRegion(woodTile))
        val tileUp = LayeredTileDrawable(
            rim, TextureRegionDrawable(TextureRegion(goldTile)), 3.2f,
            Color(1f, 0.92f, 0.76f, 1f)
        )
        val tileDown = LayeredTileDrawable(
            rim, TextureRegionDrawable(TextureRegion(goldTile)), 5f,
            Color(0.88f, 0.77f, 0.58f, 1f)
        )
        val selectedUp = LayeredTileDrawable(
            rim, TextureRegionDrawable(TextureRegion(blueTile)), 3.2f,
            Color(0.78f, 0.88f, 1f, 1f)
        )
        val selectedDown = LayeredTileDrawable(
            rim, TextureRegionDrawable(TextureRegion(blueTile)), 5f,
            Color(0.60f, 0.73f, 0.91f, 1f)
        )

        letterTileDrawable = tileUp
        selectedLetterTileDrawable = selectedUp
        tileStyle = style(tileUp, tileDown, Color(0.16f, 0.10f, 0.045f, 1f))
        selectedTileStyle = style(selectedUp, selectedDown, Color(0.97f, 0.98f, 1f, 1f))
        primaryButtonStyle = style(
            patch(greenButton, 28, 28, 18, 18),
            patch(greenButtonFlat, 28, 28, 18, 18),
            Color.WHITE
        )
        secondaryButtonStyle = style(
            patch(blueButton, 28, 28, 18, 18),
            patch(blueButtonFlat, 28, 28, 18, 18),
            Color.WHITE
        )
        disabledButtonStyle = style(
            patch(greyButton, 28, 28, 18, 18),
            patch(greyButtonFlat, 28, 28, 18, 18),
            Color(0.92f, 0.94f, 0.96f, 1f)
        )
        attackIdleStyle = style(
            patch(goldButton, 28, 28, 18, 18),
            patch(goldButtonFlat, 28, 28, 18, 18),
            Color(0.18f, 0.12f, 0.06f, 1f)
        )
        attackReadyStyle = primaryButtonStyle
    }

    /**
     * Draw a locally bundled wood surface, center-cropped to the destination
     * ratio so portrait grain is never stretched into a wide strip. Optional
     * gilded trim is reserved for the square letter-board frame.
     */
    fun drawWoodPanel(
        batch: SpriteBatch,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        ornate: Boolean = false
    ) {
        if (width <= 0f || height <= 0f) return
        val sourceWidth = darkWood.width
        val sourceHeight = darkWood.height
        val sourceAspect = sourceWidth.toFloat() / sourceHeight
        val targetAspect = width / height
        var sourceX = 0
        var sourceY = 0
        var cropWidth = sourceWidth
        var cropHeight = sourceHeight
        if (sourceAspect > targetAspect) {
            cropWidth = (sourceHeight * targetAspect).toInt().coerceIn(1, sourceWidth)
            sourceX = (sourceWidth - cropWidth) / 2
        } else {
            cropHeight = (sourceWidth / targetAspect).toInt().coerceIn(1, sourceHeight)
            sourceY = (sourceHeight - cropHeight) / 2
        }
        batch.color = woodSurfaceTint
        batch.draw(
            darkWood, x, y, width, height,
            sourceX, sourceY, cropWidth, cropHeight, false, false
        )
        batch.color = Color.WHITE
        if (ornate) {
            goldFrameDrawable.draw(batch, x, y, width, height)
        }
        batch.color = Color.WHITE
    }

    fun drawSwordIcon(batch: SpriteBatch, x: Float, y: Float, size: Float) =
        drawIcon(batch, swordIcon, x, y, size)

    fun drawShieldIcon(batch: SpriteBatch, x: Float, y: Float, size: Float) =
        drawIcon(batch, shieldIcon, x, y, size)

    fun drawRefreshIcon(batch: SpriteBatch, x: Float, y: Float, size: Float) =
        drawIcon(batch, refreshIcon, x, y, size)

    private fun drawIcon(batch: SpriteBatch, texture: Texture, x: Float, y: Float, size: Float) {
        batch.color = goldIconTint
        batch.draw(texture, x, y, size, size)
        batch.color = Color.WHITE
    }

    fun drawHealthBar(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float, ratio: Float, enemy: Boolean) {
        drawBar(batch, x, y, width, height, ratio,
            if (enemy) redLeft else greenLeft,
            if (enemy) redMid else greenMid,
            if (enemy) redRight else greenRight)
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

    /** Soft offset shadow beneath each square letter cell; drawn before Scene2D actors. */
    fun drawBoardTileShadows(batch: SpriteBatch) {
        batch.color = tileShadowTint
        repeat(BoardTileLayout.TILE_COUNT) { index ->
            tileShadowDrawable.draw(
                batch,
                BoardTileLayout.tileX(index) + 1.5f,
                BoardTileLayout.tileY(index) - 3f,
                BoardTileLayout.TILE_SIZE,
                BoardTileLayout.TILE_SIZE
            )
        }
        batch.setColor(1f, 1f, 1f, 1f)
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
        disabledFontColor = Color(0.24f, 0.27f, 0.29f, 1f)
    }

    override fun dispose() {
        listOf(
            goldButton, goldButtonFlat, greenButton, greenButtonFlat, blueButton, blueButtonFlat,
            greyButton, greyButtonFlat, goldTile, blueTile, woodTile, tileShadow, panelBlue,
            darkWood, goldFrame, swordIcon, shieldIcon, refreshIcon,
            backLeft, backMid, backRight, greenLeft, greenMid, greenRight, redLeft, redMid, redRight,
        ).forEach(Texture::dispose)
        font.dispose()
    }
}
