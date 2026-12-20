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

/** Original storybook-style front door to the adventure. */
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

    private val forest = Color(0.10f, 0.17f, 0.15f, 1f)
    private val forestDeep = Color(0.055f, 0.105f, 0.10f, 1f)
    private val woodDark = Color(0.25f, 0.14f, 0.085f, 1f)
    private val wood = Color(0.43f, 0.27f, 0.15f, 1f)
    private val woodLight = Color(0.61f, 0.42f, 0.23f, 1f)
    private val parchment = Color(0.87f, 0.78f, 0.59f, 1f)
    private val parchmentLight = Color(0.95f, 0.89f, 0.73f, 1f)
    private val ink = Color(0.22f, 0.15f, 0.10f, 1f)
    private val mutedInk = Color(0.42f, 0.32f, 0.22f, 1f)
    private val gold = Color(0.83f, 0.59f, 0.25f, 1f)
    private val goldBright = Color(0.96f, 0.76f, 0.39f, 1f)
    private val disabled = Color(0.57f, 0.52f, 0.41f, 1f)
    private val fur = Color(0.75f, 0.35f, 0.18f, 1f)
    private val furLight = Color(0.91f, 0.57f, 0.31f, 1f)
    private val cream = Color(0.97f, 0.91f, 0.78f, 1f)
    private val mask = Color(0.25f, 0.17f, 0.16f, 1f)
    private val white = Color(1f, 0.95f, 0.84f, 1f)

    init {
        font.data.setScale(1f)
    }

    override fun show() {
        Gdx.input.inputProcessor = this
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        viewport.apply()
        shapes.projectionMatrix = camera.combined
        batch.projectionMatrix = camera.combined

        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = forest
        shapes.rect(0f, 0f, 1280f, 720f)
        for (i in 0 until 64) {
            shapes.color = if (i % 3 == 0) forestDeep else woodLight
            shapes.circle(((i * 173) % 1260 + 10).toFloat(), ((i * 89) % 700 + 10).toFloat(), if (i % 5 == 0) 3f else 1.5f)
        }
        roundedRect(42f, 34f, 1196f, 652f, 30f, woodDark)
        roundedRect(52f, 44f, 1176f, 632f, 26f, woodLight)
        roundedRect(64f, 56f, 1152f, 608f, 22f, parchment)
        roundedRect(82f, 74f, 1116f, 572f, 18f, parchmentLight)
        roundedRect(615f, 106f, 530f, 500f, 24f, parchment)
        roundedRect(634f, 125f, 492f, 462f, 20f, parchmentLight)

        roundedRect(680f, 265f, 400f, 76f, 18f, gold)
        roundedRect(680f, 155f, 400f, 72f, 18f, if (progress.hasContinue) wood else disabled)
        drawPogo(350f, 330f)
        shapes.end()

        batch.begin()
        centered("POGO: WORDBOUND", 880f, 548f, 2.2f, ink)
        centered("THE WHISPERING GROVE", 880f, 502f, 1.05f, mutedInk)
        centered("A WORD-POWERED ADVENTURE", 880f, 447f, 0.90f, mutedInk)
        centered("NEW ADVENTURE", 880f, 313f, 1.15f, ink)
        centered(if (progress.hasContinue) "CONTINUE ADVENTURE" else "NO SAVED ADVENTURE", 880f, 199f, 1.0f, cream)
        centered("BEST WAVE  " + progress.bestWave + "     BEST SCORE  " + progress.bestScore, 880f, 92f, 0.90f, mutedInk)
        centered("OFFLINE WORD LIBRARY  •  " + dictionarySize + " WORDS", 880f, 67f, 0.72f, mutedInk)
        font.data.setScale(1f)
        batch.end()
    }

    private fun drawPogo(cx: Float, cy: Float) {
        // Original red-panda mascot, deliberately built from simple native shapes.
        shapes.color = fur
        shapes.circle(cx - 28f, cy - 35f, 35f)
        shapes.circle(cx + 18f, cy - 46f, 42f)
        shapes.circle(cx + 71f, cy - 25f, 22f)
        shapes.color = woodDark
        shapes.circle(cx - 48f, cy - 6f, 27f)
        shapes.circle(cx + 25f, cy - 7f, 26f)
        shapes.color = furLight
        shapes.triangle(cx - 55f, cy + 35f, cx - 25f, cy + 100f, cx + 3f, cy + 35f)
        shapes.triangle(cx + 18f, cy + 35f, cx + 54f, cy + 100f, cx + 72f, cy + 35f)
        shapes.circle(cx + 12f, cy + 25f, 77f)
        shapes.color = cream
        shapes.ellipse(cx - 30f, cy - 7f, 84f, 65f)
        shapes.color = mask
        shapes.ellipse(cx - 30f, cy + 8f, 39f, 31f)
        shapes.ellipse(cx + 20f, cy + 8f, 39f, 31f)
        shapes.color = white
        shapes.circle(cx - 10f, cy + 23f, 7f)
        shapes.circle(cx + 40f, cy + 23f, 7f)
        shapes.color = ink
        shapes.circle(cx - 10f, cy + 23f, 3f)
        shapes.circle(cx + 40f, cy + 23f, 3f)
        shapes.circle(cx + 15f, cy - 5f, 10f)
        shapes.color = goldBright
        shapes.circle(cx + 15f, cy - 37f, 6f)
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
        if (p.x in 680f..1080f && p.y in 265f..341f) {
            game.startNewAdventure()
        } else if (p.x in 680f..1080f && p.y in 155f..227f && progress.hasContinue) {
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
