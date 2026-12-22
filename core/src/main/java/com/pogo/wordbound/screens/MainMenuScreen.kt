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
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.pogo.wordbound.PogoWordboundGame
import com.pogo.wordbound.audio.GameAudioSfx
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.rendering.PixorGameArt
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.GameUiTheme
import com.pogo.wordbound.ui.MenuSceneLayout

/** New front end for the adventure: readable hierarchy, one-handed actions, and clear save state. */
class MainMenuScreen(
    private val game: PogoWordboundGame,
    private val progress: GameProgress,
    private val dictionarySize: Int,
    private val art: PixorGameArt,
    private val audio: GameAudioSfx
) : ScreenAdapter(), InputProcessor {
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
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

    private val night = Color(0.012f, 0.043f, 0.040f, 1f)
    private val gold = Color(0.95f, 0.70f, 0.30f, 1f)
    private val parchment = Color(0.98f, 0.94f, 0.82f, 1f)
    private val muted = Color(0.70f, 0.77f, 0.65f, 1f)
    private val darkInk = Color(0.25f, 0.17f, 0.09f, 1f)
    private val textShadow = Color(0.015f, 0.010f, 0.006f, 0.62f)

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
            GameFonts.fitLabel(label, 352f, 1.16f)
            setBounds(60f, 251f, 360f, 66f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    audio.uiClick()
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
            GameFonts.fitLabel(label, 352f, 1.10f)
            setBounds(60f, 172f, 360f, 58f)
            isDisabled = !progress.hasContinue
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (progress.hasContinue) {
                        audio.uiClick()
                        game.continueAdventure()
                    }
                }
            })
        }
        menuActions.apply {
            defaults().pad(4f)
            add(start).growX().height(70f).padBottom(8f).row()
            add(continueRun).growX().height(60f)
            setBounds(MenuSceneLayout.ACTIONS_X, MenuSceneLayout.ACTIONS_Y,
                MenuSceneLayout.ACTIONS_WIDTH, MenuSceneLayout.ACTIONS_HEIGHT)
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

        // The menu is composed from bundled artwork: Pixor's layered forest
        // sprites and Kenney's nine-sliced frame, wood plinth, parchment panel,
        // and hanging title sign. No static screen art is vector-drawn.
        batch.projectionMatrix = compositionProjection()
        batch.begin()
        art.drawMenuCharacter(batch, elapsed, offsetX, offsetY)

        // Match the battle materials: dark timber surfaces, a gilded title
        // sign, and the same locally bundled fantasy panels.
        theme.drawWoodPanel(batch, MenuSceneLayout.CONTENT_PANEL_X, MenuSceneLayout.CONTENT_PANEL_Y,
            MenuSceneLayout.CONTENT_PANEL_WIDTH, MenuSceneLayout.CONTENT_PANEL_HEIGHT)
        theme.titleBannerDrawable.draw(batch, MenuSceneLayout.TITLE_PANEL_X, MenuSceneLayout.TITLE_PANEL_Y,
            MenuSceneLayout.TITLE_PANEL_WIDTH, MenuSceneLayout.TITLE_PANEL_HEIGHT)
        theme.drawWoodPanel(batch, MenuSceneLayout.STATS_PANEL_X, MenuSceneLayout.STATS_PANEL_Y,
            MenuSceneLayout.STATS_PANEL_WIDTH, MenuSceneLayout.STATS_PANEL_HEIGHT)

        drawCenteredFit("POGO", 240f, 423f, 350f, 2.45f, 1.75f, darkInk, displayFont)
        drawCenteredFit("WORDBOUND", 240f, 392f, 350f, 0.98f, 0.72f, darkInk, displayFont)
        drawCenteredFit("WORD DUELS IN A WILD WORLD", 240f, 366f, 360f, 0.84f, 0.60f, darkInk)
        drawCenteredFit(
            "BEST WAVE  ${progress.bestWave}     •     BEST SCORE  ${progress.bestScore}",
            240f, 138f, 340f, 0.82f, 0.60f, darkInk
        )
        drawCenteredFit(
            "OFFLINE DICTIONARY  •  ${dictionarySize} WORDS",
            240f, 116f, 340f, 0.78f, 0.56f, darkInk
        )
        drawCenteredFit("TAP LETTERS  •  BUILD WORDS  •  DEFEAT FOES", 240f, 52f, 410f, 0.78f, 0.56f, parchment)
        batch.end()

        stage.act(frame)
        stage.draw()
    }

    private fun drawCenteredFit(
        text: String, cx: Float, y: Float, maxWidth: Float, preferredScale: Float,
        @Suppress("UNUSED_PARAMETER") minScale: Float,
        color: Color, typeface: BitmapFont = font
    ) {
        var scale = preferredScale
        typeface.color = color
        GameFonts.applyScale(typeface, scale)
        layout.setText(typeface, text)
        if (layout.width > maxWidth && layout.width > 0f) {
            // Fit always wins over a preferred minimum so long menu copy never overflows.
            scale = (scale * maxWidth / layout.width).coerceAtLeast(0.01f)
            GameFonts.applyScale(typeface, scale)
            layout.setText(typeface, text)
        }
        val drawX = cx - layout.width / 2f
        typeface.color = textShadow
        layout.setText(typeface, text)
        typeface.draw(batch, layout, drawX + 1.1f, y - 1.1f)
        typeface.color = color
        layout.setText(typeface, text)
        typeface.draw(batch, layout, drawX, y)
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
        font.dispose()
        displayFont.dispose()
        if (Gdx.input.inputProcessor === input) Gdx.input.inputProcessor = null
    }
}
