package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.pogo.wordbound.PogoWordboundGame
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.rendering.PixorGameArt
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.GameUiTheme

/** New front end for the adventure: readable hierarchy, one-handed actions, and clear save state. */
class MainMenuScreen(
    private val game: PogoWordboundGame,
    private val progress: GameProgress,
    private val dictionarySize: Int,
    private val art: PixorGameArt
) : ScreenAdapter(), InputProcessor {
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val shapes = ShapeRenderer()
    private val batch = SpriteBatch()
    private val font = GameFonts.createRegular()
    private val displayFont = GameFonts.createBold()
    private val layout = GlyphLayout()
    private val compositionMatrix = Matrix4()
    private val theme = GameUiTheme()
    private val stage = Stage(viewport)
    private val uiRoot = Group()
    private val menuActions = Table()
    private val input = InputMultiplexer(stage, this)
    private var elapsed = 0f
    private var offsetX = 0f
    private var offsetY = 0f

    private val night = Color(0.025f, 0.075f, 0.065f, 1f)
    private val deep = Color(0.012f, 0.043f, 0.040f, 1f)
    private val canopy = Color(0.055f, 0.14f, 0.105f, 1f)
    private val canopyLight = Color(0.10f, 0.22f, 0.15f, 1f)
    private val gold = Color(0.95f, 0.70f, 0.30f, 1f)
    private val parchment = Color(0.98f, 0.94f, 0.82f, 1f)
    private val muted = Color(0.70f, 0.77f, 0.65f, 1f)
    // Reused presentation colors keep the menu render loop allocation-free.
    private val frameRim = Color(0.14f, 0.25f, 0.17f, 1f)
    private val frameInner = Color(0.07f, 0.13f, 0.10f, 1f)
    private val groveOuter = Color(0.045f, 0.12f, 0.085f, 1f)
    private val groveMiddle = Color(0.20f, 0.31f, 0.17f, 1f)
    private val groveGlow = Color(0.76f, 0.69f, 0.36f, 0.10f)
    private val leafDark = Color(0.12f, 0.25f, 0.15f, 1f)
    private val leafLight = Color(0.20f, 0.31f, 0.17f, 1f)
    private val groundShadow = Color(0.012f, 0.035f, 0.027f, 1f)
    private val groundGlow = Color(0.96f, 0.75f, 0.37f, 0.20f)
    private val titleRim = Color(0.19f, 0.27f, 0.17f, 1f)
    private val titleFace = Color(0.05f, 0.10f, 0.08f, 1f)
    private val progressFace = Color(0.08f, 0.17f, 0.12f, 1f)

    init {
        viewport.update(Gdx.graphics.width.coerceAtLeast(1), Gdx.graphics.height.coerceAtLeast(1), true)
        stage.addActor(uiRoot)
        updateCompositionLayout()
        GameFonts.applyScale(font, 1f)
        GameFonts.applyScale(displayFont, 1f)
        buildMenu()
    }

    private fun buildMenu() {
        val start = TextButton("BEGIN ADVENTURE", theme.primaryButtonStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            GameFonts.fitLabel(label, 370f, 1.0f)
            setBounds(38f, 251f, 404f, 66f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.startNewAdventure()
                }
            })
        }
        val continueRun = TextButton(
            if (progress.hasContinue) "CONTINUE JOURNEY" else "NO SAVED JOURNEY",
            if (progress.hasContinue) theme.secondaryButtonStyle else theme.disabledButtonStyle
        ).apply {
            pad(0f)
            label.setAlignment(Align.center)
            GameFonts.fitLabel(label, 370f, 1.0f)
            setBounds(38f, 172f, 404f, 58f)
            isDisabled = !progress.hasContinue
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (progress.hasContinue) game.continueAdventure()
                }
            })
        }
        menuActions.apply {
            defaults().pad(4f)
            add(start).growX().height(66f).padBottom(8f).row()
            add(continueRun).growX().height(58f)
            setBounds(36f, 166f, 408f, 154f)
        }
        uiRoot.addActor(menuActions)
    }

    override fun show() {
        Gdx.input.inputProcessor = input
    }

    override fun render(delta: Float) {
        val frame = delta.coerceIn(0f, 0.05f)
        elapsed += frame
        Gdx.gl.glClearColor(night.r, night.g, night.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        viewport.apply()

        // ExtendViewport fills the complete device height without stretching the
        // characters or leaving FitViewport letterbox bars.
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = night
        shapes.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)
        for (i in 0 until 58) {
            val x = ((i * 137) % viewport.worldWidth.toInt().coerceAtLeast(1)).toFloat()
            val y = ((i * 79) % viewport.worldHeight.toInt().coerceAtLeast(1)).toFloat()
            shapes.color = if (i % 6 == 0) gold else canopyLight
            shapes.circle(x, y, if (i % 6 == 0) 2.0f else 1.1f)
        }
        shapes.end()

        val composition = compositionProjection()
        shapes.projectionMatrix = composition
        batch.projectionMatrix = composition

        shapes.begin(ShapeRenderer.ShapeType.Filled)
        roundedRect(13f, 13f, 454f, 828f, 26f, frameRim)
        roundedRect(19f, 19f, 442f, 816f, 22f, deep)
        roundedRect(31f, 31f, 418f, 792f, 18f, frameInner)
        roundedRect(40f, 40f, 400f, 774f, 15f, deep)

        // Raised menu plinth with layered wood, brass trim and inset face.
        roundedRect(28f, 153f, 424f, 177f, 22f, frameRim)
        roundedRect(34f, 159f, 412f, 165f, 18f, titleRim)
        roundedRect(40f, 165f, 400f, 153f, 14f, titleFace)
        roundedRect(50f, 312f, 380f, 3f, 1f, gold)

        // A layered forest clearing and a softly illuminated character stage.
        shapes.color = groveOuter
        shapes.circle(240f, 634f, 196f)
        shapes.color = canopy
        shapes.circle(240f, 634f, 177f)
        shapes.color = groveMiddle
        shapes.circle(240f, 634f, 151f)
        shapes.color = groveGlow
        shapes.circle(240f, 634f, 126f)
        for (i in 0 until 10) {
            val x = 52f + i * 42f
            shapes.color = if (i % 2 == 0) leafDark else leafLight
            shapes.ellipse(x, 468f + (i % 3) * 7f, 13f, 42f)
        }
        shapes.color = groundShadow
        shapes.ellipse(76f, 463f, 328f, 36f)
        shapes.color = groundGlow
        shapes.ellipse(110f, 474f, 260f, 13f)

        // Decorative sign plates behind the title and the progress summary.
        roundedRect(50f, 345f, 380f, 100f, 20f, titleRim)
        roundedRect(56f, 351f, 368f, 88f, 16f, titleFace)
        roundedRect(58f, 91f, 364f, 67f, 16f, canopy)
        roundedRect(64f, 97f, 352f, 55f, 12f, progressFace)
        shapes.end()

        batch.begin()
        art.drawMenuCharacter(batch, elapsed)
        // CC0 fantasy parchment, carved frame and hanging sign replace the
        // flat procedural menu plates while preserving the existing layout.
        theme.frameDrawable.draw(batch, 13f, 13f, 454f, 828f)
        theme.bannerDrawable.draw(batch, 50f, 345f, 380f, 100f)
        theme.panelDrawable.draw(batch, 58f, 91f, 364f, 67f)
        drawCenteredFit("POGO", 240f, 423f, 350f, 2.55f, 1.75f, parchment, displayFont)
        drawCenteredFit("WORDBOUND", 240f, 392f, 350f, 0.82f, 0.62f, gold, displayFont)
        drawCenteredFit("A WORD-POWERED FANTASY ADVENTURE", 240f, 366f, 350f, 0.62f, 0.42f, parchment)
        drawCenteredFit(
            "BEST WAVE  ${progress.bestWave}     •     BEST SCORE  ${progress.bestScore}",
            240f, 138f, 340f, 0.70f, 0.48f, parchment
        )
        drawCenteredFit("OFFLINE DICTIONARY  •  ${dictionarySize} WORDS", 240f, 116f, 340f, 0.62f, 0.42f, Color(0.25f, 0.17f, 0.09f, 1f))
        drawCenteredFit("SPELL WORDS  /  DEFEAT FOES  /  GROW STRONGER", 240f, 66f, 390f, 0.57f, 0.38f, muted)
        batch.end()

        stage.act(frame)
        stage.draw()
    }

    private fun roundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Color) {
        shapes.color = color
        shapes.rect(x + radius, y, width - radius * 2f, height)
        shapes.rect(x, y + radius, width, height - radius * 2f)
        shapes.circle(x + radius, y + radius, radius)
        shapes.circle(x + width - radius, y + radius, radius)
        shapes.circle(x + radius, y + height - radius, radius)
        shapes.circle(x + width - radius, y + height - radius, radius)
    }

    private fun drawCenteredFit(
        text: String, cx: Float, y: Float, maxWidth: Float, preferredScale: Float, minScale: Float,
        color: Color, typeface: BitmapFont = font
    ) {
        var scale = preferredScale
        typeface.color = color
        GameFonts.applyScale(typeface, scale)
        layout.setText(typeface, text)
        if (layout.width > maxWidth && layout.width > 0f) {
            scale = (scale * maxWidth / layout.width).coerceAtLeast(0.30f)
            GameFonts.applyScale(typeface, scale)
            layout.setText(typeface, text)
        }
        typeface.draw(batch, layout, cx - layout.width / 2f, y)
    }

    private fun updateCompositionLayout() {
        offsetX = ((viewport.worldWidth - GameConfig.WORLD_WIDTH) / 2f).coerceAtLeast(0f)
        offsetY = ((viewport.worldHeight - GameConfig.WORLD_HEIGHT) / 2f).coerceAtLeast(0f)
        uiRoot.setPosition(offsetX, offsetY)
    }

    private fun compositionProjection(): Matrix4 =
        compositionMatrix.set(camera.combined).translate(offsetX, offsetY, 0f)

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        updateCompositionLayout()
    }
    override fun keyDown(keycode: Int): Boolean {
        if (keycode != Input.Keys.BACK) return false
        Gdx.app.exit()
        return true
    }
    override fun keyUp(keycode: Int) = false
    override fun keyTyped(character: Char) = false
    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int) = false
    override fun mouseMoved(screenX: Int, screenY: Int) = false
    override fun scrolled(amountX: Float, amountY: Float) = false

    override fun dispose() {
        stage.dispose()
        theme.dispose()
        batch.dispose()
        shapes.dispose()
        font.dispose()
        displayFont.dispose()
        if (Gdx.input.inputProcessor === input) Gdx.input.inputProcessor = null
    }
}
