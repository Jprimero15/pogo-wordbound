package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.FitViewport
import com.pogo.wordbound.ui.GameUiTheme
import com.pogo.wordbound.PogoWordboundGame
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.progression.GameProgress
import kotlin.math.sin

/** Portrait adventure front door with an animated original Pogo mascot. */
class MainMenuScreen(
    private val game: PogoWordboundGame,
    private val progress: GameProgress,
    private val dictionarySize: Int
) : ScreenAdapter(), InputProcessor {
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapes = ShapeRenderer()
    private val font = BitmapFont()
    private val layout = GlyphLayout()
    private val point = Vector2()
    private val uiTheme = GameUiTheme()
    private val uiStage = Stage(viewport)
    private val inputMultiplexer = InputMultiplexer(uiStage, this)

    private val forest = Color(0.045f, 0.105f, 0.09f, 1f)
    private val forestDeep = Color(0.02f, 0.055f, 0.05f, 1f)
    private val forestGlow = Color(0.16f, 0.27f, 0.18f, 1f)
    private val panel = Color(0.11f, 0.17f, 0.13f, 1f)
    private val panelEdge = Color(0.34f, 0.43f, 0.29f, 1f)
    private val parchment = Color(0.93f, 0.87f, 0.72f, 1f)
    private val parchmentBright = Color(0.99f, 0.96f, 0.85f, 1f)
    private val ink = Color(0.15f, 0.19f, 0.13f, 1f)
    private val muted = Color(0.67f, 0.73f, 0.60f, 1f)
    private val starColor = Color(0.16f, 0.27f, 0.18f, 1f)
    private val dimStarColor = Color(0.02f, 0.055f, 0.05f, 1f)
    private val haloColor = Color(0.73f, 0.82f, 0.42f, 0.09f)
    private val haloSoftColor = Color(0.73f, 0.82f, 0.42f, 0.06f)
    private val shadowColor = Color(0.015f, 0.035f, 0.03f, 0.45f)
    private val scarfColor = Color(0.70f, 0.20f, 0.16f, 1f)
    private val scarfShadow = Color(0.43f, 0.12f, 0.11f, 1f)
    private val gold = Color(0.91f, 0.64f, 0.23f, 1f)
    private val goldBright = Color(1f, 0.82f, 0.43f, 1f)
    private val disabled = Color(0.35f, 0.37f, 0.30f, 1f)
    private val fur = Color(0.78f, 0.34f, 0.16f, 1f)
    private val furLight = Color(0.96f, 0.61f, 0.30f, 1f)
    private val furDark = Color(0.35f, 0.17f, 0.12f, 1f)
    private val cream = Color(0.98f, 0.89f, 0.72f, 1f)
    private val mask = Color(0.23f, 0.17f, 0.15f, 1f)
    private val eyeWhite = Color(1f, 0.98f, 0.87f, 1f)
    private var elapsed = 0f

    init {
        font.data.setScale(1.25f)
        buildMenuUi()
    }

    private fun buildMenuUi() {
        val newAdventure = TextButton("NEW ADVENTURE", uiTheme.primaryButtonStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(1.25f)
            setBounds(47f, 283f, 386f, 66f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.startNewAdventure()
                }
            })
        }
        val continueAdventure = TextButton(
            if (progress.hasContinue) "CONTINUE ADVENTURE" else "NO SAVED ADVENTURE",
            if (progress.hasContinue) uiTheme.secondaryButtonStyle else uiTheme.disabledButtonStyle
        ).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(1.08f)
            setBounds(47f, 195f, 386f, 58f)
            isDisabled = !progress.hasContinue
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (progress.hasContinue) game.continueAdventure()
                }
            })
        }
        uiStage.addActor(newAdventure)
        uiStage.addActor(continueAdventure)
    }

    override fun show() {
        Gdx.input.inputProcessor = inputMultiplexer
    }

    override fun render(delta: Float) {
        elapsed += delta.coerceIn(0f, 0.05f)
        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        viewport.apply()
        shapes.projectionMatrix = camera.combined
        batch.projectionMatrix = camera.combined

        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = forest
        shapes.rect(0f, 0f, 480f, 854f)

        for (i in 0 until 78) {
            val x = ((i * 173) % 470 + 5).toFloat()
            val y = ((i * 89) % 840 + 7).toFloat()
            shapes.color = if (i % 4 == 0) starColor else dimStarColor
            shapes.circle(x, y, if (i % 6 == 0) 2.4f else 1.1f, 48)
        }

        roundedRect(13f, 13f, 454f, 828f, 25f, panelEdge)
        roundedRect(19f, 19f, 442f, 816f, 21f, panel)
        roundedRect(27f, 27f, 426f, 800f, 18f, forestDeep)

        // A soft halo keeps the mascot visually dominant without obscuring the world.
        shapes.color = haloColor
        shapes.circle(240f, 602f, 154f, 48)
        shapes.color = haloSoftColor
        shapes.circle(240f, 602f, 185f, 48)

        drawPogo(240f, 590f + sin(elapsed * 2.1f) * 5f)

        // Ground shadow.
        shapes.color = shadowColor
        shapes.ellipse(150f, 475f, 180f, 25f)

        roundedRect(55f, 96f, 370f, 62f, 14f, panel)
        shapes.end()

        batch.begin()
        centered("POGO", 240f, 425f, 2.35f, parchmentBright)
        centered("W O R D B O U N D", 240f, 396f, 0.82f, goldBright)
        centered("A WORD-POWERED ADVENTURE", 240f, 370f, 0.66f, muted)
        centered("BEST WAVE  " + progress.bestWave + "     BEST SCORE  " + progress.bestScore, 240f, 133f, 0.72f, parchmentBright)
        centered("OFFLINE WORD LIBRARY  •  " + dictionarySize + " WORDS", 240f, 114f, 0.58f, muted)
        centered("TAP LETTERS. CAST WORDS. EXPLORE.", 240f, 65f, 0.62f, muted)
        batch.end()
        uiStage.act(delta.coerceIn(0f, 0.05f))
        uiStage.draw()
        font.data.setScale(1.25f)
    }

    private fun drawPogo(cx: Float, cy: Float) {
        // Layered 2D mascot illustration: striped tail, soft fur silhouette,
        // adventurer tunic, scarf, satchel, expressive face and warm highlights.
        val bob = sin(elapsed * 2.1f) * 2.5f
        shapes.color = furDark
        shapes.ellipse(cx - 118f, cy - 86f + bob, 105f, 78f)
        shapes.color = fur
        shapes.ellipse(cx - 111f, cy - 80f + bob, 91f, 66f)
        shapes.color = cream
        shapes.ellipse(cx - 91f, cy - 73f + bob, 20f, 52f)
        shapes.ellipse(cx - 56f, cy - 74f + bob, 18f, 48f)
        shapes.color = furDark
        shapes.ellipse(cx - 84f, cy - 70f + bob, 6f, 38f)
        shapes.ellipse(cx - 48f, cy - 69f + bob, 6f, 35f)
        shapes.color = furLight
        shapes.ellipse(cx - 84f, cy - 71f + bob, 3f, 25f)
        shapes.color = furDark
        shapes.ellipse(cx + 51f, cy - 77f + bob, 67f, 58f)
        shapes.color = fur
        shapes.ellipse(cx + 58f, cy - 71f + bob, 54f, 46f)

        // Boots and tunic establish a readable adventurer silhouette.
        shapes.color = furDark
        shapes.ellipse(cx - 69f, cy - 107f + bob, 54f, 27f)
        shapes.ellipse(cx + 18f, cy - 107f + bob, 54f, 27f)
        shapes.color = panelEdge
        shapes.ellipse(cx - 65f, cy - 98f + bob, 48f, 38f)
        shapes.ellipse(cx + 17f, cy - 98f + bob, 48f, 38f)
        shapes.color = gold
        shapes.rect(cx - 47f, cy - 88f + bob, 7f, 17f)
        shapes.rect(cx + 35f, cy - 88f + bob, 7f, 17f)

        shapes.color = furDark
        shapes.ellipse(cx - 77f, cy - 56f + bob, 154f, 124f)
        shapes.color = scarfColor
        shapes.ellipse(cx - 69f, cy - 51f + bob, 138f, 106f)
        shapes.color = panel
        shapes.ellipse(cx - 49f, cy - 62f + bob, 98f, 83f)
        shapes.color = gold
        shapes.rect(cx - 47f, cy - 62f + bob, 94f, 5f)
        shapes.circle(cx + 37f, cy - 57f + bob, 7f, 48)

        // Head and ears.
        shapes.color = furDark
        shapes.triangle(cx - 91f, cy + 51f + bob, cx - 78f, cy + 137f + bob, cx - 27f, cy + 74f + bob)
        shapes.triangle(cx + 27f, cy + 74f + bob, cx + 78f, cy + 137f + bob, cx + 91f, cy + 51f + bob)
        shapes.color = furLight
        shapes.triangle(cx - 80f, cy + 58f + bob, cx - 73f, cy + 119f + bob, cx - 39f, cy + 72f + bob)
        shapes.triangle(cx + 39f, cy + 72f + bob, cx + 73f, cy + 119f + bob, cx + 80f, cy + 58f + bob)
        shapes.color = furDark
        shapes.triangle(cx - 70f, cy + 78f + bob, cx - 73f, cy + 111f + bob, cx - 50f, cy + 83f + bob)
        shapes.triangle(cx + 50f, cy + 83f + bob, cx + 73f, cy + 111f + bob, cx + 70f, cy + 78f + bob)
        shapes.color = fur
        shapes.circle(cx, cy + 28f + bob, 91f, 48)
        shapes.color = cream
        shapes.ellipse(cx - 58f, cy - 23f + bob, 116f, 72f)
        shapes.color = mask
        shapes.ellipse(cx - 56f, cy + 6f + bob, 49f, 43f)
        shapes.ellipse(cx + 7f, cy + 6f + bob, 49f, 43f)
        shapes.color = eyeWhite
        shapes.circle(cx - 31f, cy + 31f + bob, 10f, 48)
        shapes.circle(cx + 31f, cy + 31f + bob, 10f, 48)
        shapes.color = ink
        shapes.circle(cx - 28f, cy + 31f + bob, 4.5f, 48)
        shapes.circle(cx + 34f, cy + 31f + bob, 4.5f, 48)
        shapes.color = eyeWhite
        shapes.circle(cx - 30f, cy + 35f + bob, 2.5f, 48)
        shapes.circle(cx + 32f, cy + 35f + bob, 2.5f, 48)
        shapes.color = furDark
        shapes.circle(cx - 47f, cy - 8f + bob, 2f, 48)
        shapes.circle(cx - 39f, cy - 3f + bob, 2f, 48)
        shapes.circle(cx + 39f, cy - 3f + bob, 2f, 48)
        shapes.circle(cx + 47f, cy - 8f + bob, 2f, 48)
        shapes.circle(cx, cy - 4f + bob, 11f, 48)
        shapes.color = furDark
        shapes.ellipse(cx - 20f, cy - 21f + bob, 40f, 5f)

        // Flowing scarf, buckle and satchel details.
        shapes.color = goldBright
        shapes.circle(cx + 1f, cy - 54f + bob, 8f, 48)
        shapes.color = scarfShadow
        shapes.triangle(cx - 44f, cy - 31f + bob, cx + 41f, cy - 31f + bob, cx + 16f, cy - 72f + bob)
        shapes.color = scarfColor
        shapes.triangle(cx - 40f, cy - 34f + bob, cx + 39f, cy - 34f + bob, cx + 13f, cy - 68f + bob)
        shapes.triangle(cx - 45f, cy - 29f + bob, cx - 99f, cy - 2f + bob, cx - 49f, cy - 48f + bob)
        shapes.color = gold
        shapes.circle(cx + 66f, cy - 77f + bob, 11f, 48)
        shapes.rect(cx + 59f, cy - 88f + bob, 14f, 4f)
    }

    private fun roundedRect(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) {
        shapes.color = color
        shapes.rect(x + r, y, w - 2f * r, h)
        shapes.rect(x, y + r, w, h - 2f * r)
        shapes.circle(x + r, y + r, r, 48)
        shapes.circle(x + w - r, y + r, r, 48)
        shapes.circle(x + r, y + h - r, r, 48)
        shapes.circle(x + w - r, y + h - r, r, 48)
    }

    private fun centered(text: String, cx: Float, y: Float, scale: Float, color: Color) {
        font.data.setScale(scale)
        font.color = color
        layout.setText(font, text)
        font.draw(batch, layout, cx - layout.width / 2f, y)
    }

    private fun worldPoint(x: Int, y: Int): Vector2 =
        viewport.unproject(point.set(x.toFloat(), y.toFloat()))

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = false

    override fun keyDown(keycode: Int): Boolean = keycode == Input.Keys.BACK
    override fun keyUp(keycode: Int): Boolean = false
    override fun keyTyped(character: Char): Boolean = false
    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = true
    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = true
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean = false
    override fun mouseMoved(screenX: Int, screenY: Int): Boolean = false
    override fun scrolled(amountX: Float, amountY: Float): Boolean = false

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun dispose() {
        batch.dispose()
        shapes.dispose()
        font.dispose()
        uiStage.dispose()
        uiTheme.dispose()
        if (Gdx.input.inputProcessor === inputMultiplexer) Gdx.input.inputProcessor = null
    }
}
