package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Label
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
import com.pogo.wordbound.ui.SafeAreaComposition
import com.pogo.wordbound.ui.SharedGameFonts

/** Front end matching the illustrated ruins battle theme with high-contrast readable copy. */
class MainMenuScreen(
    private val game: PogoWordboundGame,
    private val progress: GameProgress,
    private val dictionarySize: Int,
    private val art: PixorGameArt,
    private val audio: GameAudioSfx,
    fonts: SharedGameFonts,
    private val theme: GameUiTheme,
    private val batch: SpriteBatch
) : ScreenAdapter(), InputProcessor {
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val font = fonts.regular
    private val displayFont = fonts.bold
    private val compositionMatrix = Matrix4()
    private val stage = Stage(viewport, batch)
    private val uiRoot = Group()
    private val menuActions = Table()
    private val input = InputMultiplexer(stage, this)
    private var elapsed = 0f
    private var offsetX = 0f
    private var offsetY = 0f
    private var confirmationLayer: Group? = null

    private val night = Color(0.02f, 0.04f, 0.06f, 1f)
    private val goldBright = Color(1.00f, 0.86f, 0.42f, 1f)
    private val parchment = Color(1.00f, 0.96f, 0.86f, 1f)
    private val textShadow = Color(0.04f, 0.02f, 0.01f, 0.82f)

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
            pad(0f, 18f, 0f, 18f)
            label.setAlignment(Align.center)
            GameFonts.fitLabel(label, 276f, 1.08f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    audio.uiClick()
                    if (progress.hasContinue) {
                        showNewAdventureConfirmation()
                    } else {
                        game.startNewAdventure()
                    }
                }
            })
        }
        val continueRun = TextButton(
            if (progress.hasContinue) "CONTINUE JOURNEY" else "NO SAVED JOURNEY",
            if (progress.hasContinue) theme.secondaryButtonStyle else theme.disabledButtonStyle
        ).apply {
            pad(0f, 18f, 0f, 18f)
            label.setAlignment(Align.center)
            GameFonts.fitLabel(label, 276f, 0.98f)
            isDisabled = !progress.hasContinue
            touchable = if (progress.hasContinue) Touchable.enabled else Touchable.disabled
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
            defaults().center()
            add(start).width(316f).height(68f).padBottom(12f).row()
            add(continueRun).width(316f).height(60f)
            setBounds(
                MenuSceneLayout.ACTIONS_X, MenuSceneLayout.ACTIONS_Y,
                MenuSceneLayout.ACTIONS_WIDTH, MenuSceneLayout.ACTIONS_HEIGHT
            )
        }
        uiRoot.addActor(menuActions)
    }

    override fun show() {
        Gdx.input.setCatchKey(Input.Keys.BACK, true)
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

        batch.projectionMatrix = compositionProjection()
        batch.begin()
        art.drawMenuCharacter(batch, elapsed, offsetX, offsetY)

        theme.drawModalPanel(
            batch, MenuSceneLayout.CONTENT_PANEL_X, MenuSceneLayout.CONTENT_PANEL_Y,
            MenuSceneLayout.CONTENT_PANEL_WIDTH, MenuSceneLayout.CONTENT_PANEL_HEIGHT
        )
        theme.drawChapterBadge(
            batch, MenuSceneLayout.TITLE_PANEL_X, MenuSceneLayout.TITLE_PANEL_Y,
            MenuSceneLayout.TITLE_PANEL_WIDTH, MenuSceneLayout.TITLE_PANEL_HEIGHT
        )
        theme.drawModalPanel(
            batch, MenuSceneLayout.STATS_PANEL_X, MenuSceneLayout.STATS_PANEL_Y,
            MenuSceneLayout.STATS_PANEL_WIDTH, MenuSceneLayout.STATS_PANEL_HEIGHT
        )

        // Centered title text inside TITLE_PANEL (y = 350..466)
        GameFonts.drawMidlineCentered(
            batch, displayFont, "POGO",
            240f, 428f, 320f, 1.98f, goldBright, textShadow, 2.0f
        )
        GameFonts.drawMidlineCentered(
            batch, displayFont, "WORDBOUND",
            240f, 396f, 320f, 1.06f, parchment, textShadow, 1.5f
        )
        GameFonts.drawMidlineCentered(
            batch, font, "WORD DUELS IN A WILD WORLD",
            240f, 374f, 330f, 0.72f, goldBright, textShadow, 1.2f
        )
        // All three info lines centered cleanly inside STATS_PANEL (y = 55..151)
        GameFonts.drawMidlineCentered(
            batch, displayFont, "BEST WAVE ${progress.bestWave}   •   BEST SCORE ${progress.bestScore}",
            240f, 123f, 328f, 0.82f, goldBright, textShadow, 1.2f
        )
        GameFonts.drawMidlineCentered(
            batch, font, "OFFLINE DICTIONARY  •  $dictionarySize WORDS",
            240f, 102f, 328f, 0.73f, parchment, textShadow, 1.2f
        )
        GameFonts.drawMidlineCentered(
            batch, font, "TAP LETTERS  •  BUILD WORDS  •  DEFEAT FOES",
            240f, 81f, 328f, 0.69f, parchment, textShadow, 1.0f
        )
        batch.end()

        stage.act(frame)
        stage.draw()
    }

    private fun showNewAdventureConfirmation() {
        if (confirmationLayer != null) return

        val layer = Group().apply {
            setBounds(-offsetX, -offsetY, viewport.worldWidth, viewport.worldHeight)
            touchable = Touchable.enabled
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    // Consume taps outside the panel so the menu cannot activate behind it.
                }
            })
        }
        layer.addActor(com.badlogic.gdx.scenes.scene2d.ui.Image(theme.overlayPixelDrawable).apply {
            color = Color(0.015f, 0.02f, 0.025f, 0.72f)
            setBounds(0f, 0f, viewport.worldWidth, viewport.worldHeight)
            touchable = Touchable.disabled
        })
        val panel = Group().apply { setBounds(offsetX + 44f, offsetY + 306f, 392f, 242f) }
        panel.addActor(com.badlogic.gdx.scenes.scene2d.ui.Image(theme.modalPanelDrawable).apply {
            setBounds(0f, 0f, 392f, 242f)
            touchable = Touchable.disabled
        })
        panel.addActor(Label(
            "START A NEW JOURNEY?",
            Label.LabelStyle(displayFont, goldBright)
        ).apply {
            setAlignment(Align.center)
            setBounds(24f, 166f, 344f, 34f)
            GameFonts.fitLabel(this, 324f, 1.02f)
            touchable = Touchable.disabled
        })
        panel.addActor(Label(
            "Your saved journey will be replaced.",
            Label.LabelStyle(font, parchment)
        ).apply {
            setAlignment(Align.center)
            setBounds(24f, 122f, 344f, 28f)
            GameFonts.fitLabel(this, 320f, 0.86f)
            touchable = Touchable.disabled
        })
        panel.addActor(TextButton("CANCEL", theme.secondaryButtonStyle).apply {
            setBounds(28f, 32f, 152f, 58f)
            GameFonts.fitLabel(label, 126f, 0.90f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    audio.uiClick()
                    dismissNewAdventureConfirmation()
                }
            })
        })
        panel.addActor(TextButton("START NEW", theme.primaryButtonStyle).apply {
            setBounds(212f, 32f, 152f, 58f)
            GameFonts.fitLabel(label, 126f, 0.90f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    audio.uiClick()
                    dismissNewAdventureConfirmation()
                    game.startNewAdventure()
                }
            })
        })
        layer.addActor(panel)
        menuActions.isVisible = false
        menuActions.touchable = Touchable.disabled
        confirmationLayer = layer
        uiRoot.addActor(layer)
    }

    private fun dismissNewAdventureConfirmation() {
        confirmationLayer?.remove()
        confirmationLayer = null
        menuActions.isVisible = true
        menuActions.touchable = Touchable.enabled
    }

    private fun updateCompositionLayout() {
        val safe = SafeAreaComposition.calculate(
            viewport.worldWidth, viewport.worldHeight,
            viewport.screenWidth, viewport.screenHeight,
            GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT,
            Gdx.graphics.safeInsetLeft, Gdx.graphics.safeInsetTop,
            Gdx.graphics.safeInsetRight, Gdx.graphics.safeInsetBottom
        )
        offsetX = safe.x
        offsetY = safe.y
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
        if (confirmationLayer != null) {
            audio.back()
            dismissNewAdventureConfirmation()
            return true
        }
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
        if (Gdx.input.inputProcessor === input) Gdx.input.inputProcessor = null
    }
}
