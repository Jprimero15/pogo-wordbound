package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.viewport.FitViewport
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
        font.data.setScale(1f)
    }

    override fun show() {
        Gdx.input.inputProcessor = this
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
            shapes.circle(x, y, if (i % 6 == 0) 2.4f else 1.1f)
        }

        roundedRect(13f, 13f, 454f, 828f, 25f, panelEdge)
        roundedRect(19f, 19f, 442f, 816f, 21f, panel)
        roundedRect(27f, 27f, 426f, 800f, 18f, forestDeep)

        // A soft halo keeps the mascot visually dominant without obscuring the world.
        shapes.color = haloColor
        shapes.circle(240f, 602f, 154f)
        shapes.color = haloSoftColor
        shapes.circle(240f, 602f, 185f)

        drawPogo(240f, 590f + sin(elapsed * 2.1f) * 5f)

        // Ground shadow.
        shapes.color = shadowColor
        shapes.ellipse(150f, 475f, 180f, 25f)

        roundedRect(42f, 278f, 396f, 76f, 17f, panelEdge)
        roundedRect(47f, 283f, 386f, 66f, 14f, gold)
        roundedRect(42f, 190f, 396f, 68f, 16f, panelEdge)
        roundedRect(47f, 195f, 386f, 58f, 13f, if (progress.hasContinue) forestGlow else disabled)
        roundedRect(55f, 96f, 370f, 62f, 14f, panel)
        shapes.end()

        batch.begin()
        centered("POGO", 240f, 425f, 2.35f, parchmentBright)
        centered("W O R D B O U N D", 240f, 396f, 0.82f, goldBright)
        centered("A WORD-POWERED ADVENTURE", 240f, 370f, 0.66f, muted)
        centered("NEW ADVENTURE", 240f, 326f, 1.12f, ink)
        centered(if (progress.hasContinue) "CONTINUE ADVENTURE" else "NO SAVED ADVENTURE", 240f, 231f, 0.92f, parchmentBright)
        centered("BEST WAVE  " + progress.bestWave + "     BEST SCORE  " + progress.bestScore, 240f, 133f, 0.72f, parchmentBright)
        centered("OFFLINE WORD LIBRARY  •  " + dictionarySize + " WORDS", 240f, 114f, 0.58f, muted)
        centered("TAP LETTERS. CAST WORDS. EXPLORE.", 240f, 65f, 0.62f, muted)
        batch.end()
        font.data.setScale(1f)
    }

    private fun drawPogo(cx: Float, cy: Float) {
        // Red panda hero in a forward-facing, ready-for-adventure pose.
        shapes.color = furDark
        shapes.circle(cx - 55f, cy - 55f, 42f)
        shapes.color = fur
        shapes.circle(cx - 44f, cy - 52f, 31f)
        shapes.color = furDark
        shapes.circle(cx + 54f, cy - 48f, 31f)
        shapes.color = fur
        shapes.circle(cx + 42f, cy - 49f, 23f)
        shapes.color = furLight
        shapes.triangle(cx - 70f, cy + 38f, cx - 51f, cy + 120f, cx - 13f, cy + 42f)
        shapes.triangle(cx + 12f, cy + 42f, cx + 54f, cy + 120f, cx + 72f, cy + 38f)
        shapes.color = fur
        shapes.circle(cx, cy + 22f, 93f)
        shapes.color = cream
        shapes.ellipse(cx - 58f, cy - 26f, 116f, 75f)
        shapes.color = mask
        shapes.ellipse(cx - 55f, cy + 9f, 48f, 39f)
        shapes.ellipse(cx + 7f, cy + 9f, 48f, 39f)
        shapes.color = eyeWhite
        shapes.circle(cx - 30f, cy + 30f, 9f)
        shapes.circle(cx + 30f, cy + 30f, 9f)
        shapes.color = ink
        shapes.circle(cx - 28f, cy + 30f, 4f)
        shapes.circle(cx + 32f, cy + 30f, 4f)
        shapes.circle(cx, cy - 4f, 12f)
        shapes.color = goldBright
        shapes.circle(cx, cy - 53f, 7f)
        // Small scarf and satchel details.
        shapes.color = scarfColor
        shapes.triangle(cx - 38f, cy - 36f, cx + 38f, cy - 36f, cx + 13f, cy - 64f)
        shapes.color = gold
        shapes.circle(cx + 65f, cy - 76f, 11f)
    }

    private fun roundedRect(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) {
        shapes.color = color
        shapes.rect(x + r, y, w - 2f * r, h)
        shapes.rect(x, y + r, w, h - 2f * r)
        shapes.circle(x + r, y + r, r)
        shapes.circle(x + w - r, y + r, r)
        shapes.circle(x + r, y + h - r, r)
        shapes.circle(x + w - r, y + h - r, r)
    }

    private fun centered(text: String, cx: Float, y: Float, scale: Float, color: Color) {
        font.data.setScale(scale)
        font.color = color
        layout.setText(font, text)
        font.draw(batch, layout, cx - layout.width / 2f, y)
    }

    private fun worldPoint(x: Int, y: Int): Vector2 =
        viewport.unproject(point.set(x.toFloat(), y.toFloat()))

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val p = worldPoint(screenX, screenY)
        if (p.x in 42f..438f && p.y in 278f..354f) {
            game.startNewAdventure()
        } else if (p.x in 42f..438f && p.y in 190f..258f && progress.hasContinue) {
            game.continueAdventure()
        }
        return true
    }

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
        if (Gdx.input.inputProcessor === this) Gdx.input.inputProcessor = null
    }
}
