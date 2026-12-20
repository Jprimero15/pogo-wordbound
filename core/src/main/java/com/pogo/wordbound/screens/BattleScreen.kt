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
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.game.WordResult
import com.pogo.wordbound.game.WordResultKind
import com.pogo.wordbound.progression.GameProgress
import kotlin.math.sin

/**
 * Portrait-first word RPG battle. The upper stage presents two combatants,
 * the centre is reserved for the 5 x 7 word board, and actions stay at the bottom.
 */
class BattleScreen(
    private val engine: BattleEngine,
    private val progress: GameProgress,
    private val onMenu: () -> Unit,
    private val onNewAdventure: () -> Unit
) : ScreenAdapter(), InputProcessor {
    private enum class Overlay { NONE, VICTORY, DEFEAT }

    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapes = ShapeRenderer()
    private val font = BitmapFont()
    private val layout = GlyphLayout()
    private val uiTheme = GameUiTheme()
    private val uiStage = Stage(viewport)
    private val inputMultiplexer = InputMultiplexer(uiStage, this)
    private val tileButtons = ArrayList<TextButton>(BattleEngine.TILE_COUNT)
    private lateinit var clearButton: TextButton
    private lateinit var attackButton: TextButton
    private lateinit var victoryContinueButton: TextButton
    private lateinit var defeatNewAdventureButton: TextButton
    private lateinit var defeatMenuButton: TextButton

    private val forest = Color(0.055f, 0.12f, 0.105f, 1f)
    private val forestDeep = Color(0.025f, 0.07f, 0.065f, 1f)
    private val stageGreen = Color(0.12f, 0.23f, 0.17f, 1f)
    private val stageLight = Color(0.19f, 0.32f, 0.22f, 1f)
    private val panel = Color(0.12f, 0.17f, 0.14f, 1f)
    private val panelEdge = Color(0.34f, 0.42f, 0.29f, 1f)
    private val parchment = Color(0.91f, 0.86f, 0.70f, 1f)
    private val parchmentBright = Color(0.98f, 0.95f, 0.83f, 1f)
    private val ink = Color(0.15f, 0.18f, 0.13f, 1f)
    private val muted = Color(0.68f, 0.72f, 0.60f, 1f)
    private val tileBase = Color(1f, 0.98f, 0.88f, 1f)
    private val stageHalo = Color(0.70f, 0.83f, 0.46f, 0.08f)
    private val tileShadow = Color(0.27f, 0.20f, 0.12f, 1f)
    private val disabledAttack = Color(0.40f, 0.38f, 0.29f, 1f)
    private val readyAttack = Color(0.58f, 0.36f, 0.13f, 1f)
    private val scarfTeal = Color(0.12f, 0.51f, 0.60f, 1f)
    private val scarfShadow = Color(0.07f, 0.31f, 0.39f, 1f)
    private val gold = Color(0.91f, 0.65f, 0.24f, 1f)
    private val goldLight = Color(1f, 0.82f, 0.42f, 1f)
    private val green = Color(0.18f, 0.68f, 0.35f, 1f)
    private val greenLight = Color(0.42f, 0.91f, 0.51f, 1f)
    private val red = Color(0.78f, 0.24f, 0.20f, 1f)
    private val barBack = Color(0.055f, 0.075f, 0.06f, 1f)
    private val fur = Color(0.78f, 0.34f, 0.16f, 1f)
    private val furLight = Color(0.96f, 0.61f, 0.30f, 1f)
    private val furDark = Color(0.35f, 0.17f, 0.12f, 1f)
    private val cream = Color(0.98f, 0.89f, 0.72f, 1f)
    private val mask = Color(0.23f, 0.17f, 0.15f, 1f)
    private val eyeWhite = Color(1f, 0.98f, 0.87f, 1f)
    private val enemyFur = Color(0.35f, 0.52f, 0.31f, 1f)
    private val enemyLight = Color(0.62f, 0.72f, 0.40f, 1f)
    private val enemyDark = Color(0.12f, 0.24f, 0.17f, 1f)
    private val enemyGold = Color(0.96f, 0.75f, 0.34f, 1f)

    private val boardX = 40f
    private val boardY = 170f
    private val tileWidth = 75f
    private val tileHeight = 46f
    private val tileGap = 6f
    private val boardWidth = BattleEngine.COLUMNS * tileWidth + (BattleEngine.COLUMNS - 1) * tileGap
    private val boardHeight = BattleEngine.ROWS * tileHeight + (BattleEngine.ROWS - 1) * tileGap
    private val letterLabels = Array(26) { ('A' + it).toString() }

    private var overlay = Overlay.NONE
    private var defeatedEnemyName = ""
    private var statusText = "TAP LETTERS IN ANY ORDER TO SPELL A WORD."
    private var statusColor = muted
    private var elapsed = 0f
    private var attackAnimation = 0f
    private var hitAnimation = 0f
    private var heroHitAnimation = 0f
    private var screenShake = 0f
    private val tileFlights = HashMap<Int, Float>()
    private val lastTileLetters = CharArray(BattleEngine.TILE_COUNT) { '#' }
    private val lastTileSelection = BooleanArray(BattleEngine.TILE_COUNT)
    private var lastOverlayActive: Boolean? = null
    private var lastAttackReady: Boolean? = null

    init {
        font.data.setScale(1f)
        buildScene2dUi()
    }

    override fun show() {
        Gdx.input.inputProcessor = inputMultiplexer
    }

    override fun render(delta: Float) {
        val frame = delta.coerceIn(0f, 0.05f)
        elapsed += frame
        attackAnimation = (attackAnimation - frame).coerceAtLeast(0f)
        hitAnimation = (hitAnimation - frame).coerceAtLeast(0f)
        heroHitAnimation = (heroHitAnimation - frame).coerceAtLeast(0f)
        screenShake = (screenShake - frame).coerceAtLeast(0f)

        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        viewport.apply()
        shapes.projectionMatrix = camera.combined
        batch.projectionMatrix = camera.combined

        drawScene()
        drawText()
        uiStage.act(frame)
        syncScene2dUi()
        uiStage.draw()
        drawSelectedLetterFlights()
    }

    private fun drawScene() {
        val shake = if (screenShake > 0f) sin(elapsed * 75f) * screenShake * 8f else 0f
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = forest
        shapes.rect(0f, 0f, 480f, 854f)

        for (i in 0 until 44) {
            val x = ((i * 83) % 470 + 5).toFloat()
            val y = ((i * 137) % 840 + 7).toFloat()
            shapes.color = if (i % 4 == 0) stageLight else forestDeep
            shapes.circle(x, y, if (i % 5 == 0) 2.4f else 1.2f)
        }

        roundedRect(12f, 12f, 456f, 830f, 25f, panel)
        roundedRect(17f, 17f, 446f, 820f, 22f, panelEdge)
        roundedRect(22f, 22f, 436f, 810f, 19f, forestDeep)

        // Compact adventure header.
        roundedRect(30f, 796f, 420f, 42f, 12f, panelEdge)
        roundedRect(34f, 800f, 412f, 34f, 10f, panel)

        // Character-versus-character stage.
        roundedRect(28f + shake, 585f, 424f, 202f, 20f, panelEdge)
        roundedRect(33f + shake, 590f, 414f, 192f, 17f, stageGreen)
        roundedRect(40f + shake, 597f, 400f, 178f, 14f, stageLight)

        // Soft stage lights and a grounded platform.
        shapes.color = stageHalo
        shapes.circle(132f + shake, 700f, 92f)
        shapes.circle(348f + shake, 700f, 92f)
        roundedRect(54f + shake, 622f, 372f, 12f, 6f, enemyDark)

        drawCombatants(shake)
        drawHealthBars()
        drawWordBoard()

        if (overlay != Overlay.NONE) {
            roundedRect(30f, 315f, 420f, 224f, 22f, panelEdge)
            roundedRect(37f, 322f, 406f, 210f, 18f, parchmentBright)
            roundedRect(54f, 338f, 372f, 178f, 14f, parchment)
            roundedRect(93f, 350f, 294f, 58f, 14f, if (overlay == Overlay.VICTORY) green else gold)
            if (overlay == Overlay.DEFEAT) {
                roundedRect(60f, 350f, 165f, 58f, 12f, panelEdge)
                roundedRect(255f, 350f, 165f, 58f, 12f, panelEdge)
            }
        }
        shapes.end()
    }

    private fun drawCombatants(shake: Float) {
        val idle = sin(elapsed * 2.2f) * 4f
        val heroLunge = if (attackAnimation > 0f) {
            val progress = 1f - attackAnimation / 0.34f
            sin(progress * Math.PI).toFloat() * 23f
        } else 0f
        val enemyRecoil = if (hitAnimation > 0f) sin(elapsed * 48f) * hitAnimation * 13f else 0f
        val heroRecoil = if (heroHitAnimation > 0f) sin(elapsed * 55f) * heroHitAnimation * 11f else 0f

        drawPogo(139f + shake + heroLunge - heroRecoil, 690f + idle)
        drawEnemy(341f + shake - heroLunge * 0.45f + enemyRecoil, 690f - idle * 0.65f, hitAnimation > 0f)

        // Animated attack sparkles; deterministic positions avoid per-frame allocations.
        if (attackAnimation > 0f || hitAnimation > 0f) {
            val pulse = 1f + sin(elapsed * 30f) * 0.35f
            shapes.color = goldLight
            shapes.circle(244f + shake, 690f, 5f * pulse)
            shapes.circle(259f + shake, 713f, 3f * pulse)
            shapes.circle(228f + shake, 670f, 3f * pulse)
        }
    }

    private fun drawHealthBars() {
        roundedRect(48f, 612f, 172f, 10f, 5f, barBack)
        roundedRect(260f, 612f, 172f, 10f, 5f, barBack)
        val heroRatio = engine.heroHealth.toFloat() / engine.heroMaxHealth
        val enemyRatio = engine.enemyHealth.toFloat() / engine.enemyMaxHealth
        if (heroRatio > 0f) roundedRect(48f, 612f, 172f * heroRatio, 10f, 5f, green)
        if (enemyRatio > 0f) roundedRect(260f, 612f, 172f * enemyRatio, 10f, 5f, red)
    }

    private fun drawPogo(cx: Float, cy: Float) {
        // Layered side-facing 2D red-panda adventurer illustration.
        // The battle lunge/recoil transforms this complete pose as one character.
        shapes.color = furDark
        shapes.ellipse(cx - 70f, cy - 64f, 88f, 55f)
        shapes.color = fur
        shapes.ellipse(cx - 65f, cy - 58f, 77f, 44f)
        shapes.color = cream
        shapes.ellipse(cx - 54f, cy - 55f, 13f, 34f)
        shapes.ellipse(cx - 28f, cy - 56f, 12f, 32f)
        // Distinct pale rings make Pogo's red-panda tail readable at battle scale.
        shapes.color = furDark
        shapes.ellipse(cx - 58f, cy - 48f, 8f, 29f)
        shapes.ellipse(cx - 39f, cy - 50f, 7f, 26f)
        shapes.color = furLight
        shapes.ellipse(cx - 58f, cy - 49f, 4f, 20f)

        // Boots, tunic and belt.
        shapes.color = furDark
        shapes.ellipse(cx - 42f, cy - 89f, 34f, 20f)
        shapes.ellipse(cx + 10f, cy - 89f, 34f, 20f)
        shapes.color = panelEdge
        shapes.ellipse(cx - 39f, cy - 82f, 29f, 25f)
        shapes.ellipse(cx + 11f, cy - 82f, 29f, 25f)
        shapes.color = furDark
        shapes.ellipse(cx - 43f, cy - 50f, 86f, 76f)
        shapes.color = panel
        shapes.ellipse(cx - 38f, cy - 45f, 76f, 65f)
        shapes.color = gold
        shapes.rect(cx - 31f, cy - 39f, 62f, 5f)
        shapes.rect(cx + 10f, cy - 45f, 5f, 17f)
        shapes.circle(cx + 12f, cy - 36f, 5f)

        // Ears, head, muzzle and expressive eyes.
        shapes.color = furDark
        shapes.triangle(cx - 36f, cy + 30f, cx - 29f, cy + 80f, cx - 3f, cy + 39f)
        shapes.triangle(cx + 17f, cy + 39f, cx + 43f, cy + 78f, cx + 48f, cy + 29f)
        shapes.color = furLight
        shapes.triangle(cx - 30f, cy + 36f, cx - 27f, cy + 67f, cx - 9f, cy + 41f)
        shapes.triangle(cx + 24f, cy + 42f, cx + 39f, cy + 65f, cx + 40f, cy + 35f)
        shapes.color = furDark
        shapes.triangle(cx - 26f, cy + 42f, cx - 25f, cy + 62f, cx - 14f, cy + 44f)
        shapes.triangle(cx + 27f, cy + 45f, cx + 35f, cy + 60f, cx + 35f, cy + 42f)
        shapes.color = fur
        shapes.circle(cx + 5f, cy + 24f, 51f)
        shapes.color = cream
        shapes.ellipse(cx - 22f, cy - 4f, 62f, 43f)
        shapes.color = mask
        shapes.ellipse(cx - 23f, cy + 10f, 27f, 22f)
        shapes.ellipse(cx + 13f, cy + 10f, 27f, 22f)
        shapes.color = eyeWhite
        shapes.circle(cx - 9f, cy + 21f, 5f)
        shapes.circle(cx + 27f, cy + 21f, 5f)
        shapes.color = ink
        shapes.circle(cx - 8f, cy + 21f, 2.5f)
        shapes.circle(cx + 28f, cy + 21f, 2.5f)
        shapes.circle(cx + 12f, cy + 1f, 5f)
        shapes.color = furDark
        shapes.rect(cx + 6f, cy - 10f, 15f, 2f)

        // Teal-blue scarf and brass clasp make Pogo's silhouette recognizable.
        shapes.color = scarfShadow
        shapes.triangle(cx - 23f, cy - 22f, cx + 29f, cy - 18f, cx + 7f, cy - 43f)
        shapes.color = scarfTeal
        shapes.triangle(cx - 19f, cy - 23f, cx + 27f, cy - 19f, cx + 4f, cy - 39f)
        shapes.triangle(cx - 18f, cy - 24f, cx - 45f, cy - 45f, cx - 12f, cy - 40f)
        shapes.color = goldLight
        shapes.circle(cx + 10f, cy - 25f, 4f)
        shapes.color = furLight
        shapes.ellipse(cx - 2f, cy - 50f, 15f, 10f)
    }

    private fun drawEnemy(cx: Float, cy: Float, damaged: Boolean) {
        val bodyColor = if (damaged) goldLight else enemyFur
        shapes.color = enemyDark
        shapes.triangle(cx - 49f, cy + 20f, cx - 38f, cy + 79f, cx - 10f, cy + 31f)
        shapes.triangle(cx + 12f, cy + 31f, cx + 41f, cy + 79f, cx + 53f, cy + 20f)
        shapes.color = bodyColor
        shapes.circle(cx, cy + 5f, 51f)

        // Every chapter foe gets a distinct silhouette accent, not just a new label.
        when ((engine.wave - 1) % 4) {
            0 -> {
                shapes.color = enemyLight
                shapes.triangle(cx - 35f, cy + 39f, cx - 51f, cy + 83f, cx - 8f, cy + 54f)
                shapes.triangle(cx + 8f, cy + 54f, cx + 51f, cy + 83f, cx + 35f, cy + 39f)
                shapes.color = enemyGold
                shapes.circle(cx, cy + 61f, 8f)
            }
            1 -> {
                shapes.color = enemyDark
                shapes.triangle(cx - 43f, cy + 6f, cx - 61f, cy + 35f, cx - 22f, cy + 27f)
                shapes.triangle(cx + 22f, cy + 27f, cx + 61f, cy + 35f, cx + 43f, cy + 6f)
                shapes.color = enemyLight
                shapes.circle(cx - 39f, cy - 15f, 9f)
                shapes.circle(cx + 39f, cy - 15f, 9f)
            }
            2 -> {
                shapes.color = enemyDark
                shapes.triangle(cx - 31f, cy + 27f, cx - 86f, cy + 68f, cx - 57f, cy - 18f)
                shapes.triangle(cx + 31f, cy + 27f, cx + 86f, cy + 68f, cx + 57f, cy - 18f)
                shapes.color = enemyLight
                shapes.triangle(cx - 35f, cy + 17f, cx - 73f, cy + 50f, cx - 54f, cy - 8f)
                shapes.triangle(cx + 35f, cy + 17f, cx + 73f, cy + 50f, cx + 54f, cy - 8f)
            }
            else -> {
                shapes.color = enemyGold
                shapes.triangle(cx - 34f, cy + 39f, cx - 48f, cy + 89f, cx - 12f, cy + 49f)
                shapes.triangle(cx + 12f, cy + 49f, cx + 48f, cy + 89f, cx + 34f, cy + 39f)
                shapes.triangle(cx - 9f, cy + 48f, cx, cy + 90f, cx + 9f, cy + 48f)
            }
        }

        shapes.color = enemyLight
        shapes.circle(cx - 21f, cy - 23f, 23f)
        shapes.circle(cx + 22f, cy - 23f, 23f)
        shapes.color = enemyDark
        shapes.circle(cx - 17f, cy + 19f, 7f)
        shapes.circle(cx + 18f, cy + 19f, 7f)
        shapes.color = eyeWhite
        shapes.circle(cx - 16f, cy + 20f, 3f)
        shapes.circle(cx + 19f, cy + 20f, 3f)
        shapes.color = enemyGold
        shapes.triangle(cx - 25f, cy - 3f, cx - 17f, cy - 17f, cx - 9f, cy - 3f)
        shapes.triangle(cx + 9f, cy - 3f, cx + 17f, cy - 17f, cx + 25f, cy - 3f)
        shapes.color = enemyDark
        shapes.rect(cx - 15f, cy - 25f, 30f, 5f)
        shapes.color = enemyGold
        shapes.circle(cx, cy + 55f, 7f)
    }

    private fun drawWordBoard() {
        roundedRect(25f, 150f, 430f, 426f, 17f, panelEdge)
        roundedRect(30f, 155f, 420f, 416f, 14f, parchment)
        roundedRect(40f, 540f, 400f, 30f, 9f, parchmentBright)
        val slots = engine.selectedIndices.size.coerceAtLeast(1)
        val slotWidth = 25f
        val slotGap = 2f
        val trayWidth = slots * slotWidth + (slots - 1) * slotGap
        val trayStart = 240f - trayWidth / 2f
        for (slot in 0 until slots) {
            roundedRect(trayStart + slot * (slotWidth + slotGap), 543f, slotWidth, 23f, 5f, parchment)
        }

        // Letter tiles and action controls are Scene2D actors, drawn by uiStage.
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

    private fun drawText() {
        batch.begin()
        drawAt("POGO: WORDBOUND", 43f, 824f, 1.05f, parchmentBright)
        drawAt(chapterName(engine.wave), 43f, 808f, 0.58f, muted)
        drawAt("WAVE " + engine.wave, 292f, 824f, 0.78f, goldLight)
        drawAt("SCORE " + engine.score, 365f, 824f, 0.65f, parchmentBright)

        centered("POGO", 139f, 765f, 0.95f, parchmentBright)
        centered(engine.enemy.name.uppercase(), 341f, 765f, 0.78f, parchmentBright)
        centered("HP " + engine.heroHealth + "/" + engine.heroMaxHealth, 134f, 596f, 0.62f, parchmentBright)
        centered("HP " + engine.enemyHealth + "/" + engine.enemyMaxHealth, 346f, 596f, 0.62f, parchmentBright)
        centered("GOLD " + engine.gold, 240f, 610f, 0.62f, goldLight)

        if (engine.selectedWord.isEmpty()) {
            centered("TAP LETTERS TO BUILD A WORD", 240f, 560f, 0.82f, ink)
        }

        centered(statusLine(), 240f, 48f, 0.62f, statusColor)

        if (overlay == Overlay.VICTORY) {
            centered("VICTORY!", 240f, 478f, 1.8f, ink)
            centered(defeatedEnemyName + " has been defeated.", 240f, 445f, 0.82f, ink)
            centered("Your journey continues!", 240f, 426f, 0.76f, ink)
        } else if (overlay == Overlay.DEFEAT) {
            centered("ADVENTURE PAUSED", 240f, 478f, 1.4f, ink)
            centered("Pogo needs a new beginning.", 240f, 445f, 0.82f, ink)
            centered("BEST WAVE " + progress.bestWave + "  SCORE " + progress.bestScore, 240f, 426f, 0.70f, ink)
        }
        batch.end()
        font.data.setScale(1f)
    }

    /** Draw selection flights above the Scene2D tiles so their motion is never occluded. */
    private fun drawSelectedLetterFlights() {
        if (engine.selectedIndices.isEmpty()) return
        val selected = engine.selectedIndices
        val slotWidth = 25f
        val slotGap = 2f
        val trayWidth = selected.size * slotWidth + (selected.size - 1) * slotGap
        val trayStart = 240f - trayWidth / 2f
        batch.begin()
        selected.forEachIndexed { order, index ->
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val sourceX = boardX + column * (tileWidth + tileGap) + tileWidth / 2f
            val sourceY = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap) + 17f
            val targetX = trayStart + order * (slotWidth + slotGap) + slotWidth / 2f
            val start = tileFlights[index] ?: elapsed
            val progress = ((elapsed - start) / 0.24f).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (559f - sourceY) * eased
            centered(letterLabels[engine.tiles[index] - 'A'], drawX, drawY, 1.0f - 0.12f * eased, ink)
        }
        batch.end()
    }

    private fun chapterName(wave: Int): String = when ((wave - 1) / 4) {
        0 -> "THE WHISPERING GROVE"
        1 -> "THE ROOTBOUND MARSH"
        2 -> "THE SUNKEN LIBRARY"
        else -> "THE MOONLIT SPIRE"
    }

    private fun statusLine(): String = when {
        engine.canSubmitWord -> "WORD FOUND! YOUR ATTACK IS READY."
        engine.selectedWord.isEmpty() -> statusText
        engine.selectedWord.length < 3 -> "CHOOSE AT LEAST THREE LETTERS."
        else -> "NOT A WORD YET - KEEP SPELLING."
    }

    private fun drawAt(text: String, x: Float, y: Float, scale: Float, color: Color) {
        font.data.setScale(scale)
        font.color = color
        font.draw(batch, text, x, y)
    }

    private fun centered(text: String, cx: Float, y: Float, scale: Float, color: Color) {
        font.data.setScale(scale)
        font.color = color
        layout.setText(font, text)
        font.draw(batch, layout, cx - layout.width / 2f, y)
    }

    private fun buildScene2dUi() {
        for (index in engine.tiles.indices) {
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileWidth + tileGap)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap)
            val button = TextButton(engine.tiles[index].toString(), uiTheme.tileStyle)
            button.pad(0f)
            button.label.setAlignment(Align.center)
            button.label.setFontScale(1.22f)
            button.setSize(tileWidth, tileHeight)
            button.setPosition(x, y)
            button.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    selectTile(index)
                }
            })
            tileButtons.add(button)
            uiStage.addActor(button)
        }

        clearButton = TextButton("CLEAR", uiTheme.clearButtonStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(1.05f)
            setBounds(40f, 81f, 180f, 52f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    engine.clearSelection()
                    tileFlights.clear()
                    statusText = "SELECTION CLEARED."
                    statusColor = muted
                }
            })
        }
        attackButton = TextButton("ATTACK", uiTheme.attackIdleStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(1.12f)
            setBounds(250f, 81f, 190f, 52f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (engine.canSubmitWord) showResult(engine.submitWord())
                    else statusText = "ATTACK IS READY WHEN A REAL WORD IS FORMED."
                }
            })
        }
        victoryContinueButton = TextButton("CONTINUE", uiTheme.overlayButtonStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(1.05f)
            setBounds(93f, 350f, 294f, 58f)
            isVisible = false
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    overlay = Overlay.NONE
                    statusText = "FIND YOUR NEXT WORD."
                }
            })
        }
        defeatNewAdventureButton = TextButton("NEW ADVENTURE", uiTheme.primaryButtonStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(0.82f)
            setBounds(60f, 350f, 165f, 58f)
            isVisible = false
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    onNewAdventure()
                }
            })
        }
        defeatMenuButton = TextButton("MAIN MENU", uiTheme.secondaryButtonStyle).apply {
            pad(0f)
            label.setAlignment(Align.center)
            label.setFontScale(0.9f)
            setBounds(255f, 350f, 165f, 58f)
            isVisible = false
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    onMenu()
                }
            })
        }

        uiStage.addActor(clearButton)
        uiStage.addActor(attackButton)
        uiStage.addActor(victoryContinueButton)
        uiStage.addActor(defeatNewAdventureButton)
        uiStage.addActor(defeatMenuButton)
    }

    private fun syncScene2dUi() {
        val active = overlay == Overlay.NONE
        tileButtons.forEachIndexed { index, button ->
            val selected = engine.isSelected(index)
            val letter = engine.tiles[index]
            if (lastTileLetters[index] != letter || lastTileSelection[index] != selected) {
                button.setText(if (selected) "" else letter.toString())
                button.style = if (selected) uiTheme.selectedTileStyle else uiTheme.tileStyle
                lastTileLetters[index] = letter
                lastTileSelection[index] = selected
            }
            if (lastOverlayActive != active) {
                button.isVisible = active
                button.isDisabled = !active
            }
            val pulse = if (selected) sin(elapsed * 7f + index) * 0.012f else 0f
            val scale = 1f + pulse
            if (kotlin.math.abs(button.scaleX - scale) > 0.0005f) button.setScale(scale)
        }

        if (lastOverlayActive != active) {
            clearButton.isVisible = active
            clearButton.isDisabled = !active
            attackButton.isVisible = active
            attackButton.isDisabled = !active
            lastOverlayActive = active
        }
        val attackReady = engine.canSubmitWord
        if (lastAttackReady != attackReady) {
            attackButton.style = if (attackReady) uiTheme.attackReadyStyle else uiTheme.attackIdleStyle
            lastAttackReady = attackReady
        }
        val glow = if (engine.canSubmitWord) 0.94f + sin(elapsed * 5f) * 0.06f else 1f
        attackButton.color.set(1f, glow, glow, 1f)

        victoryContinueButton.isVisible = overlay == Overlay.VICTORY
        defeatNewAdventureButton.isVisible = overlay == Overlay.DEFEAT
        defeatMenuButton.isVisible = overlay == Overlay.DEFEAT
    }

    private fun selectTile(index: Int) {
        if (overlay != Overlay.NONE) return
        val wasSelected = engine.isSelected(index)
        if (engine.selectTile(index)) {
            if (wasSelected) tileFlights.remove(index) else tileFlights[index] = elapsed
            statusText = "TAP ANOTHER LETTER OR REMOVE A PICKED TILE."
            statusColor = muted
        }
    }

    private fun showResult(result: WordResult) {
        tileFlights.clear()
        when (result.kind) {
            WordResultKind.TOO_SHORT -> {
                statusText = "A WORD NEEDS AT LEAST THREE LETTERS."
                statusColor = red
            }
            WordResultKind.NOT_A_WORD -> {
                statusText = result.word + " IS NOT IN THE DICTIONARY."
                statusColor = red
            }
            WordResultKind.ALREADY_USED -> {
                statusText = "THAT WORD HAS ALREADY BEEN USED."
                statusColor = red
            }
            WordResultKind.ATTACK -> {
                statusText = result.word + "  -" + result.damage + " FOE HP"
                statusColor = green
                attackAnimation = 0.34f
                hitAnimation = 0.42f
                heroHitAnimation = 0.32f
                screenShake = 0.22f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.VICTORY -> {
                defeatedEnemyName = result.enemyName
                statusText = result.enemyName + " DEFEATED!"
                statusColor = green
                attackAnimation = 0.34f
                hitAnimation = 0.55f
                screenShake = 0.28f
                progress.saveCheckpoint(engine)
                overlay = Overlay.VICTORY
            }
            WordResultKind.DEFEAT -> {
                statusText = "POGO HAS FALLEN. BEGIN A NEW ADVENTURE."
                statusColor = red
                progress.finishRun(engine)
                overlay = Overlay.DEFEAT
            }
        }
    }

    override fun pause() {
        if (!engine.isGameOver) progress.saveCheckpoint(engine)
    }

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

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = false

    override fun keyDown(keycode: Int): Boolean {
        if (keycode == Input.Keys.BACK) {
            progress.saveCheckpoint(engine)
            onMenu()
            return true
        }
        return false
    }

    override fun keyUp(keycode: Int): Boolean = false
    override fun keyTyped(character: Char): Boolean = false
    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = true
    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = true
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean = false
    override fun mouseMoved(screenX: Int, screenY: Int): Boolean = false
    override fun scrolled(amountX: Float, amountY: Float): Boolean = false
}
