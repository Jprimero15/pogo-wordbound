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
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.assets.GameAssets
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
    private val onNewAdventure: () -> Unit,
    private val assets: GameAssets
) : ScreenAdapter(), InputProcessor {
    private enum class Overlay { NONE, VICTORY, DEFEAT }

    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapes = ShapeRenderer()
    private val font = BitmapFont()
    private val layout = GlyphLayout()
    private val touchPoint = Vector2()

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
    private val clearButton = Color(0.40f, 0.31f, 0.20f, 1f)
    private val disabledAttack = Color(0.40f, 0.38f, 0.29f, 1f)
    private val readyAttack = Color(0.58f, 0.36f, 0.13f, 1f)
    private val attackShine = Color(0.75f, 1f, 0.76f, 0.7f)
    private val gold = Color(0.91f, 0.65f, 0.24f, 1f)
    private val goldLight = Color(1f, 0.82f, 0.42f, 1f)
    private val slimeGreenTint = Color(0.78f, 1f, 0.82f, 1f)
    private val slimePurpleTint = Color(0.82f, 0.75f, 1f, 1f)
    private val slimeGoldTint = Color(1f, 0.88f, 0.68f, 1f)
    private val disabledButtonTint = Color(0.58f, 0.58f, 0.58f, 1f)
    private val green = Color(0.18f, 0.68f, 0.35f, 1f)
    private val greenLight = Color(0.42f, 0.91f, 0.51f, 1f)
    private val red = Color(0.78f, 0.24f, 0.20f, 1f)
    private val barBack = Color(0.055f, 0.075f, 0.06f, 1f)
    private val enemyDark = Color(0.12f, 0.24f, 0.17f, 1f)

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
    private var enemyAttackAnimation = 0f
    private var enemyAttackDelay = 0f
    private enum class HeroState { IDLE, ATTACK, HIT, VICTORY }
    private var heroState = HeroState.IDLE
    private var heroAnimationTime = 0f
    private val tileFlights = HashMap<Int, Float>()

    init {
        font.data.setScale(1f)
    }

    override fun show() {
        Gdx.input.inputProcessor = this
    }

    override fun render(delta: Float) {
        val frame = delta.coerceIn(0f, 0.05f)
        elapsed += frame
        attackAnimation = (attackAnimation - frame).coerceAtLeast(0f)
        hitAnimation = (hitAnimation - frame).coerceAtLeast(0f)
        heroHitAnimation = (heroHitAnimation - frame).coerceAtLeast(0f)
        screenShake = (screenShake - frame).coerceAtLeast(0f)
        enemyAttackAnimation = (enemyAttackAnimation - frame).coerceAtLeast(0f)
        if (enemyAttackDelay > 0f) {
            enemyAttackDelay = (enemyAttackDelay - frame).coerceAtLeast(0f)
            if (enemyAttackDelay == 0f) {
                enemyAttackAnimation = 0.30f
                heroHitAnimation = 0.30f
            }
        }
        heroAnimationTime += frame
        if (heroState == HeroState.ATTACK && heroAnimationTime >= 0.34f) {
            heroState = HeroState.HIT
            heroAnimationTime = 0f
        } else if (heroState == HeroState.HIT && heroAnimationTime >= 0.32f) {
            heroState = HeroState.IDLE
            heroAnimationTime = 0f
        }

        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        viewport.apply()
        shapes.projectionMatrix = camera.combined
        batch.projectionMatrix = camera.combined

        drawScene()
        drawSpriteLayer()
        drawOverlay()
        drawText()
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
        roundedRect(30f, 796f, 420f, 42f, 12f, panelEdge)
        roundedRect(34f, 800f, 412f, 34f, 10f, panel)

        // Layered forest-colored stage frame behind the combatant sprites.
        roundedRect(28f + shake, 585f, 424f, 202f, 20f, panelEdge)
        roundedRect(33f + shake, 590f, 414f, 192f, 17f, stageGreen)
        roundedRect(40f + shake, 597f, 400f, 178f, 14f, stageLight)
        shapes.end()

        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = stageHalo
        shapes.circle(132f + shake, 700f, 92f)
        shapes.circle(348f + shake, 700f, 92f)
        roundedRect(54f + shake, 622f, 372f, 12f, 6f, enemyDark)

        drawCombatants(shake)
        drawHealthBars()
        drawWordBoard()
        drawActionButtons()

        shapes.end()
    }

    private fun drawCombatants(shake: Float) {
        // Small hit sparks are separate from the sprite animations.
        if (attackAnimation > 0f || hitAnimation > 0f || enemyAttackAnimation > 0f) {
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

    }

    private fun drawActionButtons() {
        roundedRect(35f, 76f, 190f, 62f, 13f, panelEdge)
        roundedRect(40f, 81f, 180f, 52f, 10f, clearButton)

        val attackColor = when {
            engine.canSubmitWord -> green
            engine.selectedWord.isNotEmpty() -> disabledAttack
            else -> readyAttack
        }
        roundedRect(245f, 76f, 200f, 62f, 13f, panelEdge)
        roundedRect(250f, 81f, 190f, 52f, 10f, attackColor)
        if (engine.canSubmitWord) {
            val shine = 0.5f + (sin(elapsed * 5f) + 1f) * 0.12f
            attackShine.a = shine
            shapes.color = attackShine
            shapes.rect(260f, 125f, 170f, 3f)
        }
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

    /** SpriteBatch-only layer: characters, illustrated board, flying tiles and controls. */
    private fun drawSpriteLayer() {
        val shake = if (screenShake > 0f) sin(elapsed * 75f) * screenShake * 8f else 0f
        val idle = sin(elapsed * 2.2f) * 4f
        val heroLunge = if (attackAnimation > 0f) sin((1f - attackAnimation / 0.34f) * Math.PI).toFloat() * 23f else 0f
        val enemyRecoil = if (hitAnimation > 0f) sin(elapsed * 48f) * hitAnimation * 13f else 0f
        val heroRecoil = if (heroHitAnimation > 0f) sin(elapsed * 55f) * heroHitAnimation * 11f else 0f
        val enemyLunge = if (enemyAttackAnimation > 0f) sin((1f - enemyAttackAnimation / 0.30f) * Math.PI).toFloat() * 22f else 0f

        val heroFrame = when (heroState) {
            HeroState.ATTACK -> assets.pogoAttack.getKeyFrame(heroAnimationTime)
            HeroState.HIT -> assets.pogoHit.getKeyFrame(heroAnimationTime)
            HeroState.VICTORY -> assets.pogoVictory.getKeyFrame(elapsed)
            HeroState.IDLE -> assets.pogoIdle.getKeyFrame(elapsed)
        }
        val heroX = 139f + shake + heroLunge - heroRecoil
        val heroY = 620f + idle
        val enemyX = 341f + shake - heroLunge * 0.45f + enemyRecoil - enemyLunge
        val enemyY = 620f - idle * 0.65f
        val enemyTint = when ((engine.wave - 1) % 4) {
            0 -> Color.WHITE
            1 -> slimeGreenTint
            2 -> slimePurpleTint
            else -> slimeGoldTint
        }
        val enemySquash = if (hitAnimation > 0f) sin(elapsed * 34f) * hitAnimation * 0.08f else 0f
        val enemyAlpha = if (overlay == Overlay.VICTORY) 0.30f else 1f

        batch.begin()
        batch.setColor(Color.WHITE)
        batch.draw(heroFrame, heroX - 66f, heroY, 132f, 166f)
        batch.setColor(enemyTint.r, enemyTint.g, enemyTint.b, enemyTint.a * enemyAlpha)
        batch.draw(assets.shadowWolf, enemyX - 62f, enemyY - 15f, 124f, 150f * (1f - enemySquash))
        batch.setColor(Color.WHITE)

        // Normal letters all use the same illustrated tile. Selected cells become empty sockets.
        for (index in engine.tiles.indices) {
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileWidth + tileGap)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap)
            val selected = engine.isSelected(index)
            val pulse = if (selected) sin(elapsed * 7f + index) * 1.5f else 0f
            val region = if (selected) assets.selectedLetterTile else assets.letterTile
            batch.draw(region, x, y + pulse, tileWidth, tileHeight)
        }

        val selected = engine.selectedIndices
        val slotWidth = 24f
        val slotHeight = 24f
        val slotGap = 2f
        val trayWidth = selected.size * slotWidth + (selected.size - 1).coerceAtLeast(0) * slotGap
        val trayStart = 240f - trayWidth / 2f
        val trayCenterY = 554f
        for (slot in 0 until selected.size.coerceAtLeast(1)) {
            batch.draw(assets.wordSlot, trayStart + slot * (slotWidth + slotGap), trayCenterY - slotHeight / 2f, slotWidth, slotHeight)
        }
        selected.forEachIndexed { order, index ->
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val sourceX = boardX + column * (tileWidth + tileGap) + tileWidth / 2f
            val sourceY = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap) + 22f
            val targetX = trayStart + order * (slotWidth + slotGap) + slotWidth / 2f
            val targetY = trayCenterY
            val startTime = tileFlights[index] ?: elapsed
            val progress = ((elapsed - startTime) / 0.24f).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (targetY - sourceY) * eased
            val drawWidth = tileWidth + (slotWidth - tileWidth) * eased
            val drawHeight = tileHeight + (slotHeight - tileHeight) * eased
            batch.draw(assets.letterTile, drawX - drawWidth / 2f, drawY - drawHeight / 2f, drawWidth, drawHeight)
        }

        batch.draw(assets.clearButton, 40f, 81f, 180f, 52f)
        batch.setColor(if (engine.canSubmitWord) Color.WHITE else disabledButtonTint)
        batch.draw(assets.attackButton, 250f, 81f, 190f, 52f)
        batch.setColor(Color.WHITE)
        batch.end()
    }

    private fun drawOverlay() {
        if (overlay == Overlay.NONE) return
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        roundedRect(30f, 315f, 420f, 224f, 22f, panelEdge)
        roundedRect(37f, 322f, 406f, 210f, 18f, parchmentBright)
        roundedRect(54f, 338f, 372f, 178f, 14f, parchment)
        roundedRect(93f, 350f, 294f, 58f, 14f, if (overlay == Overlay.VICTORY) green else gold)
        if (overlay == Overlay.DEFEAT) {
            roundedRect(60f, 350f, 165f, 58f, 12f, panelEdge)
            roundedRect(255f, 350f, 165f, 58f, 12f, panelEdge)
        }
        shapes.end()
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

        for (index in engine.tiles.indices) {
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileWidth + tileGap)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap)
            val selectedOrder = engine.selectedIndices.indexOf(index)
            if (selectedOrder < 0) {
                centered(letterLabels[engine.tiles[index] - 'A'], x + tileWidth / 2f, y + 17f, 1.15f, ink)
            }
        }

        val selected = engine.selectedIndices
        val slotWidth = 25f
        val slotGap = 2f
        val trayWidth = selected.size * slotWidth + (selected.size - 1).coerceAtLeast(0) * slotGap
        val trayStart = 240f - trayWidth / 2f
        selected.forEachIndexed { order, index ->
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val sourceX = boardX + column * (tileWidth + tileGap) + tileWidth / 2f
            val sourceY = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap) + 17f
            val targetX = trayStart + order * (slotWidth + slotGap) + slotWidth / 2f
            val targetY = 549f
            val start = tileFlights[index] ?: elapsed
            val progress = ((elapsed - start) / 0.24f).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (targetY - sourceY) * eased
            centered(letterLabels[engine.tiles[index] - 'A'], drawX, drawY, 1.0f - 0.12f * eased, ink)
        }

        centered("CLEAR", 130f, 101f, 0.9f, parchmentBright)
        centered("ATTACK", 345f, 101f, 1.05f, if (engine.canSubmitWord) parchmentBright else muted)
        centered(statusLine(), 240f, 48f, 0.62f, statusColor)

        if (overlay == Overlay.VICTORY) {
            centered("VICTORY!", 240f, 478f, 1.8f, ink)
            centered(defeatedEnemyName + " has been defeated.", 240f, 445f, 0.82f, ink)
            centered("Your journey continues!", 240f, 426f, 0.76f, ink)
            centered("CONTINUE", 240f, 372f, 0.95f, parchmentBright)
        } else if (overlay == Overlay.DEFEAT) {
            centered("ADVENTURE PAUSED", 240f, 478f, 1.4f, ink)
            centered("Pogo needs a new beginning.", 240f, 445f, 0.82f, ink)
            centered("BEST WAVE " + progress.bestWave + "  SCORE " + progress.bestScore, 240f, 426f, 0.70f, ink)
            centered("NEW ADVENTURE", 142f, 372f, 0.72f, parchmentBright)
            centered("MAIN MENU", 337f, 372f, 0.72f, parchmentBright)
        }
        batch.end()
        font.data.setScale(1f)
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

    private fun worldPoint(screenX: Int, screenY: Int): Vector2 =
        viewport.unproject(touchPoint.set(screenX.toFloat(), screenY.toFloat()))

    private fun handleWorldTouch(x: Float, y: Float) {
        if (overlay == Overlay.VICTORY) {
            if (x in 93f..387f && y in 350f..408f) {
                if (engine.continueAfterVictory()) {
                    progress.saveCheckpoint(engine)
                    overlay = Overlay.NONE
                    heroState = HeroState.IDLE
                    heroAnimationTime = 0f
                    statusText = "FIND YOUR NEXT WORD."
                }
            }
            return
        }
        if (overlay == Overlay.DEFEAT) {
            if (x in 60f..225f && y in 350f..408f) onNewAdventure()
            else if (x in 255f..420f && y in 350f..408f) onMenu()
            return
        }

        if (x in 245f..445f && y in 76f..138f) {
            if (engine.canSubmitWord) showResult(engine.submitWord())
            else statusText = "ATTACK IS READY WHEN A REAL WORD IS FORMED."
            return
        }
        if (x in 35f..225f && y in 76f..138f) {
            engine.clearSelection()
            tileFlights.clear()
            statusText = "SELECTION CLEARED."
            statusColor = muted
            return
        }
        if (x >= boardX && y >= boardY && x < boardX + boardWidth && y < boardY + boardHeight) {
            val column = ((x - boardX) / (tileWidth + tileGap)).toInt()
            val visualRow = ((y - boardY) / (tileHeight + tileGap)).toInt()
            val inTileX = (x - boardX) % (tileWidth + tileGap)
            val inTileY = (y - boardY) % (tileHeight + tileGap)
            if (column !in 0 until BattleEngine.COLUMNS || visualRow !in 0 until BattleEngine.ROWS ||
                inTileX > tileWidth || inTileY > tileHeight
            ) return
            val row = BattleEngine.ROWS - 1 - visualRow
            val index = row * BattleEngine.COLUMNS + column
            val wasSelected = engine.isSelected(index)
            if (engine.selectTile(index)) {
                if (wasSelected) tileFlights.remove(index) else tileFlights[index] = elapsed
                statusText = "TAP ANOTHER LETTER OR REMOVE A PICKED TILE."
                statusColor = muted
            }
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
                heroState = HeroState.ATTACK
                heroAnimationTime = 0f
                attackAnimation = 0.34f
                hitAnimation = 0.28f
                heroHitAnimation = 0f
                enemyAttackAnimation = 0f
                enemyAttackDelay = 0.28f
                screenShake = 0.22f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.VICTORY -> {
                defeatedEnemyName = result.enemyName
                statusText = result.enemyName + " DEFEATED!"
                statusColor = green
                heroState = HeroState.VICTORY
                heroAnimationTime = 0f
                attackAnimation = 0.34f
                hitAnimation = 0.55f
                screenShake = 0.28f
                overlay = Overlay.VICTORY
            }
            WordResultKind.DEFEAT -> {
                statusText = "POGO HAS FALLEN. BEGIN A NEW ADVENTURE."
                statusColor = red
                heroState = HeroState.HIT
                heroAnimationTime = 0f
                progress.finishRun(engine)
                overlay = Overlay.DEFEAT
            }
        }
    }

    override fun pause() {
        if (!engine.isGameOver && !engine.isAwaitingVictory) progress.saveCheckpoint(engine)
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun dispose() {
        batch.dispose()
        shapes.dispose()
        font.dispose()
        if (Gdx.input.inputProcessor === this) Gdx.input.inputProcessor = null
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val p = worldPoint(screenX, screenY)
        handleWorldTouch(p.x, p.y)
        return true
    }

    override fun keyDown(keycode: Int): Boolean {
        if (keycode == Input.Keys.BACK) {
            if (overlay == Overlay.VICTORY && engine.continueAfterVictory()) {
                overlay = Overlay.NONE
                heroState = HeroState.IDLE
            }
            if (!engine.isGameOver && !engine.isAwaitingVictory) progress.saveCheckpoint(engine)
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
