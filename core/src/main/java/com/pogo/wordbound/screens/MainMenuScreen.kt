package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.FitViewport
import com.pogo.wordbound.PogoWordboundGame
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.rendering.CharacterRenderer
import com.pogo.wordbound.ui.GameUiTheme
import kotlin.math.sin

/** New front end for the adventure: readable hierarchy, one-handed actions, and clear save state. */
class MainMenuScreen(
    private val game: PogoWordboundGame,
    private val progress: GameProgress,
    private val dictionarySize: Int
) : ScreenAdapter(), InputProcessor {
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val shapes = ShapeRenderer()
    private val batch = SpriteBatch()
    private val font = BitmapFont()
    private val layout = GlyphLayout()
    private val theme = GameUiTheme()
    private val stage = Stage(viewport)
    private val input = InputMultiplexer(stage, this)
    private var elapsed = 0f

    private val night = Color(0.025f, 0.075f, 0.065f, 1f)
    private val deep = Color(0.012f, 0.043f, 0.040f, 1f)
    private val canopy = Color(0.055f, 0.14f, 0.105f, 1f)
    private val canopyLight = Color(0.10f, 0.22f, 0.15f, 1f)
    private val gold = Color(0.95f, 0.70f, 0.30f, 1f)
    private val parchment = Color(0.98f, 0.94f, 0.82f, 1f)
    private val muted = Color(0.70f, 0.77f, 0.65f, 1f)

    init {
        font.data.setScale(1f)
        buildMenu()
    }

    private fun buildMenu() {
        val start = TextButton("BEGIN ADVENTURE", theme.primaryButtonStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(1.12f)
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
            label.setFontScale(1.02f)
            setBounds(38f, 172f, 404f, 58f)
            isDisabled = !progress.hasContinue
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (progress.hasContinue) game.continueAdventure()
                }
            })
        }
        stage.addActor(start)
        stage.addActor(continueRun)
    }

    override fun show() {
        Gdx.input.inputProcessor = input
    }

    override fun render(delta: Float) {
        val frame = delta.coerceIn(0f, 0.05f)
        elapsed += frame
        Gdx.gl.glClearColor(night.r, night.g, night.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        viewport.apply()
        shapes.projectionMatrix = camera.combined
        batch.projectionMatrix = camera.combined

        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = night
        shapes.rect(0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT)
        for (i in 0 until 34) {
            val x = ((i * 137) % 468 + 6).toFloat()
            val y = ((i * 79) % 835 + 8).toFloat()
            shapes.color = if (i % 5 == 0) gold else canopyLight
            shapes.circle(x, y, if (i % 5 == 0) 2.0f else 1.1f)
        }
        roundedRect(13f, 13f, 454f, 828f, 26f, Color(0.14f, 0.25f, 0.17f, 1f))
        roundedRect(19f, 19f, 442f, 816f, 22f, deep)
        shapes.color = canopy
        shapes.circle(240f, 620f, 185f)
        shapes.color = Color(0.74f, 0.67f, 0.35f, 0.07f)
        shapes.circle(240f, 620f, 158f)
        shapes.color = deep
        shapes.ellipse(76f, 468f, 328f, 30f)
        CharacterRenderer.drawHero(shapes, 240f, 620f, 1.72f, elapsed, false)
        roundedRect(58f, 91f, 364f, 67f, 16f, canopy)
        shapes.end()

        batch.begin()
        centered("POGO", 240f, 423f, 2.55f, parchment)
        centered("W O R D B O U N D", 240f, 392f, 0.88f, gold)
        centered("A WORD-POWERED FANTASY ADVENTURE", 240f, 365f, 0.62f, muted)
        centered(
            "BEST WAVE  ${progress.bestWave}       BEST SCORE  ${progress.bestScore}",
            240f, 138f, 0.70f, parchment
        )
        centered("OFFLINE DICTIONARY  •  ${dictionarySize} WORDS", 240f, 116f, 0.57f, muted)
        centered("SPELL WORDS  /  DEFEAT FOES  /  GROW STRONGER", 240f, 66f, 0.57f, muted)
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

    private fun centered(text: String, cx: Float, y: Float, scale: Float, color: Color) {
        font.data.setScale(scale)
        font.color = color
        layout.setText(font, text)
        font.draw(batch, layout, cx - layout.width / 2f, y)
    }

    override fun resize(width: Int, height: Int) = viewport.update(width, height, true)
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
        if (Gdx.input.inputProcessor === input) Gdx.input.inputProcessor = null
    }
}
