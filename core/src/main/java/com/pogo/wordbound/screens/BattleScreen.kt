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
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.game.WordResult
import com.pogo.wordbound.game.WordResultKind
import com.pogo.wordbound.game.WordScoring
import com.pogo.wordbound.progression.GameProgress

/**
 * Storybook-inspired word-battle screen. Its parchment, wooden frame, tile bevels,
 * and original Pogo/creature silhouettes are rendered with reusable LibGDX primitives.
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
    private val touchPoint = Vector2()

    private val forest = Color(0.10f, 0.17f, 0.15f, 1f)
    private val forestShade = Color(0.055f, 0.105f, 0.10f, 1f)
    private val woodDark = Color(0.22f, 0.13f, 0.075f, 1f)
    private val wood = Color(0.39f, 0.25f, 0.14f, 1f)
    private val woodLight = Color(0.58f, 0.39f, 0.21f, 1f)
    private val parchment = Color(0.84f, 0.73f, 0.52f, 1f)
    private val parchmentLight = Color(0.94f, 0.87f, 0.69f, 1f)
    private val parchmentBright = Color(0.98f, 0.93f, 0.79f, 1f)
    private val ink = Color(0.22f, 0.15f, 0.10f, 1f)
    private val inkMuted = Color(0.43f, 0.33f, 0.23f, 1f)
    private val gold = Color(0.82f, 0.57f, 0.23f, 1f)
    private val goldLight = Color(0.96f, 0.76f, 0.39f, 1f)
    private val goldDark = Color(0.54f, 0.34f, 0.12f, 1f)
    private val green = Color(0.25f, 0.67f, 0.36f, 1f)
    private val greenLight = Color(0.40f, 0.82f, 0.48f, 1f)
    private val greenDark = Color(0.10f, 0.38f, 0.23f, 1f)
    private val disabled = Color(0.58f, 0.54f, 0.43f, 1f)
    private val red = Color(0.69f, 0.24f, 0.18f, 1f)
    private val redLight = Color(0.84f, 0.36f, 0.27f, 1f)
    private val barBack = Color(0.24f, 0.17f, 0.12f, 1f)
    private val fur = Color(0.72f, 0.32f, 0.16f, 1f)
    private val furLight = Color(0.91f, 0.55f, 0.29f, 1f)
    private val furDark = Color(0.37f, 0.18f, 0.12f, 1f)
    private val muzzle = Color(0.96f, 0.85f, 0.70f, 1f)
    private val mask = Color(0.24f, 0.16f, 0.15f, 1f)
    private val eyeWhite = Color(1f, 0.96f, 0.84f, 1f)
    private val creature = Color(0.27f, 0.45f, 0.30f, 1f)
    private val creatureLight = Color(0.47f, 0.63f, 0.38f, 1f)
    private val creatureDark = Color(0.13f, 0.22f, 0.17f, 1f)
    private val creatureGold = Color(0.95f, 0.73f, 0.37f, 1f)
    private val star = Color(0.73f, 0.62f, 0.39f, 0.18f)
    private val highlight = Color(1f, 0.98f, 0.88f, 0.42f)
    private val letterLabels = Array(26) { ('A' + it).toString() }

    private val boardX = 375f
    private val boardY = 235f
    private val tileWidth = 68f
    private val tileHeight = 55f
    private val tileGap = 8f
    private val boardWidth = BattleEngine.COLUMNS * tileWidth + (BattleEngine.COLUMNS - 1) * tileGap
    private val boardHeight = BattleEngine.ROWS * tileHeight + (BattleEngine.ROWS - 1) * tileGap

    private var overlay = Overlay.NONE
    private var defeatedEnemyName = ""
    private var statusText = "TAP LETTERS IN ANY ORDER TO SPELL A WORD."
    private var statusColor = inkMuted

    init {
        font.data.setScale(1f)
    }

    override fun show() {
        Gdx.input.inputProcessor = this
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        viewport.apply()
        shapes.projectionMatrix = camera.combined
        batch.projectionMatrix = camera.combined

        drawScene()
        drawText()
    }

    private fun drawScene() {
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = forest
        shapes.rect(0f, 0f, 1280f, 720f)

        for (i in 0 until 52) {
            shapes.color = if (i % 4 == 0) star else forestShade
            shapes.circle(((i * 97) % 1260 + 10).toFloat(), ((i * 173) % 700 + 10).toFloat(), if (i % 5 == 0) 2.4f else 1.3f)
        }

        roundedRect(28f, 24f, 1224f, 672f, 30f, woodDark)
        roundedRect(38f, 34f, 1204f, 652f, 26f, woodLight)
        roundedRect(48f, 44f, 1184f, 632f, 23f, parchment)
        roundedRect(58f, 54f, 1164f, 612f, 20f, parchmentLight)

        // Header and framed battle stage.
        roundedRect(72f, 612f, 1136f, 42f, 12f, wood)
        roundedRect(316f, 165f, 648f, 432f, 22f, woodDark)
        roundedRect(326f, 175f, 628f, 412f, 19f, woodLight)
        roundedRect(336f, 185f, 608f, 392f, 16f, parchment)

        roundedRect(58f, 178f, 236f, 416f, 20f, woodDark)
        roundedRect(66f, 186f, 220f, 400f, 17f, parchment)
        roundedRect(986f, 178f, 236f, 416f, 20f, woodDark)
        roundedRect(994f, 186f, 220f, 400f, 17f, parchment)

        drawCharacterPanels()
        drawBoard()
        drawActionButtons()

        if (overlay != Overlay.NONE) {
            roundedRect(270f, 206f, 740f, 308f, 24f, woodDark)
            roundedRect(280f, 216f, 720f, 288f, 21f, parchmentLight)
            roundedRect(300f, 235f, 680f, 250f, 17f, parchmentBright)
            roundedRect(500f, 246f, 280f, 62f, 15f, if (overlay == Overlay.VICTORY) green else gold)
            if (overlay == Overlay.DEFEAT) {
                roundedRect(430f, 246f, 190f, 62f, 14f, wood)
                roundedRect(660f, 246f, 190f, 62f, 14f, wood)
            }
        }
        shapes.end()
    }

    private fun drawCharacterPanels() {
        drawPogo(178f, 404f)
        drawCreature(1104f, 405f)

        roundedRect(86f, 272f, 180f, 17f, 8f, barBack)
        val heroRatio = engine.heroHealth.toFloat() / engine.heroMaxHealth
        if (heroRatio > 0f) {
            shapes.color = green
            shapes.rect(86f, 272f, 180f * heroRatio, 17f)
        }

        roundedRect(1014f, 272f, 180f, 17f, 8f, barBack)
        val enemyRatio = engine.enemyHealth.toFloat() / engine.enemyMaxHealth
        if (enemyRatio > 0f) {
            shapes.color = red
            shapes.rect(1014f, 272f, 180f * enemyRatio, 17f)
        }
    }

    private fun drawBoard() {
        for (index in engine.tiles.indices) {
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileWidth + tileGap)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap)
            val selectedOrder = engine.selectedIndices.indexOf(index)

            roundedRect(x + 1f, y - 4f, tileWidth, tileHeight, 9f, woodDark)
            roundedRect(x, y, tileWidth, tileHeight, 9f, if (selectedOrder >= 0) goldDark else wood)
            roundedRect(
                x + 3f, y + 3f, tileWidth - 6f, tileHeight - 6f, 7f,
                if (selectedOrder >= 0) goldLight else parchmentBright
            )
            if (selectedOrder >= 0) {
                roundedRect(x + 7f, y + tileHeight - 13f, 18f, 10f, 4f, goldDark)
            } else {
                roundedRect(x + 7f, y + tileHeight - 10f, tileWidth - 14f, 2f, 1f, highlight)
            }
        }
    }

    private fun drawActionButtons() {
        roundedRect(350f, 78f, 205f, 62f, 14f, woodDark)
        roundedRect(356f, 84f, 193f, 50f, 11f, woodLight)

        val attackColor = when {
            engine.canSubmitWord -> green
            engine.selectedWord.isNotEmpty() -> disabled
            else -> gold
        }
        roundedRect(580f, 78f, 310f, 62f, 14f, woodDark)
        roundedRect(586f, 84f, 298f, 50f, 11f, attackColor)
        if (engine.canSubmitWord) {
            roundedRect(592f, 88f, 286f, 5f, 2f, greenLight)
        }

        roundedRect(915f, 78f, 180f, 62f, 14f, woodDark)
        roundedRect(921f, 84f, 168f, 50f, 11f, wood)
    }

    private fun drawPogo(cx: Float, cy: Float) {
        shapes.color = furDark
        shapes.circle(cx - 39f, cy - 39f, 38f)
        shapes.circle(cx + 6f, cy - 55f, 43f)
        shapes.circle(cx + 62f, cy - 35f, 24f)
        shapes.color = fur
        shapes.circle(cx - 35f, cy - 40f, 27f)
        shapes.circle(cx + 7f, cy - 53f, 33f)
        shapes.color = furLight
        shapes.triangle(cx - 58f, cy + 34f, cx - 34f, cy + 103f, cx - 7f, cy + 33f)
        shapes.triangle(cx + 9f, cy + 34f, cx + 38f, cy + 103f, cx + 63f, cy + 33f)
        shapes.circle(cx + 5f, cy + 23f, 78f)
        shapes.color = muzzle
        shapes.ellipse(cx - 43f, cy - 12f, 98f, 64f)
        shapes.color = mask
        shapes.ellipse(cx - 36f, cy + 8f, 42f, 34f)
        shapes.ellipse(cx + 17f, cy + 8f, 42f, 34f)
        shapes.color = eyeWhite
        shapes.circle(cx - 15f, cy + 25f, 7f)
        shapes.circle(cx + 38f, cy + 25f, 7f)
        shapes.color = ink
        shapes.circle(cx - 15f, cy + 25f, 3f)
        shapes.circle(cx + 38f, cy + 25f, 3f)
        shapes.circle(cx + 11f, cy - 1f, 9f)
        shapes.color = goldLight
        shapes.circle(cx + 11f, cy - 40f, 5f)
    }

    private fun drawCreature(cx: Float, cy: Float) {
        shapes.color = creatureDark
        shapes.triangle(cx - 78f, cy + 19f, cx - 53f, cy + 113f, cx - 20f, cy + 29f)
        shapes.triangle(cx + 21f, cy + 30f, cx + 62f, cy + 112f, cx + 81f, cy + 18f)
        shapes.color = creature
        shapes.circle(cx, cy + 4f, 78f)
        shapes.color = creatureLight
        shapes.circle(cx - 30f, cy - 29f, 27f)
        shapes.circle(cx + 31f, cy - 29f, 27f)
        shapes.color = creatureDark
        shapes.circle(cx - 24f, cy + 28f, 9f)
        shapes.circle(cx + 24f, cy + 28f, 9f)
        shapes.color = eyeWhite
        shapes.circle(cx - 24f, cy + 29f, 4f)
        shapes.circle(cx + 24f, cy + 29f, 4f)
        shapes.color = creatureGold
        shapes.triangle(cx - 34f, cy + 7f, cx - 24f, cy - 8f, cx - 14f, cy + 7f)
        shapes.triangle(cx + 14f, cy + 7f, cx + 24f, cy - 8f, cx + 34f, cy + 7f)
        shapes.color = creatureDark
        shapes.rect(cx - 21f, cy - 19f, 42f, 7f)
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

        drawTextAt("POGO: WORDBOUND", 82f, 650f, 1.45f, parchmentBright)
        drawTextAt(chapterName(engine.wave), 83f, 627f, 0.72f, parchment)
        drawTextAt("WAVE  " + engine.wave, 690f, 650f, 1.05f, goldLight)
        drawTextAt("SCORE  " + engine.score, 830f, 650f, 0.95f, parchmentBright)
        drawTextAt("GOLD  " + engine.gold, 1005f, 650f, 0.95f, goldLight)
        centered("MENU", 1005f, 103f, 0.88f, parchmentBright)

        centered("POGO", 178f, 558f, 1.25f, ink)
        centered("WORDSMITH", 178f, 536f, 0.70f, inkMuted)
        centered("HP  " + engine.heroHealth + " / " + engine.heroMaxHealth, 176f, 245f, 0.86f, ink)
        centered("YOUR COMPANION", 178f, 218f, 0.66f, inkMuted)

        centered(engine.enemy.name, 1104f, 558f, 1.08f, ink)
        centered(engine.enemy.epithet, 1104f, 536f, 0.58f, inkMuted)
        centered("HP  " + engine.enemyHealth + " / " + engine.enemyMaxHealth, 1104f, 245f, 0.82f, ink)
        centered("FOE  " + engine.wave, 1104f, 218f, 0.68f, inkMuted)

        centered(
            if (engine.selectedWord.isEmpty()) "CHOOSE YOUR LETTERS"
            else engine.selectedWord,
            640f, 567f, if (engine.selectedWord.length > 9) 1.1f else 1.4f,
            ink
        )

        for (index in engine.tiles.indices) {
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileWidth + tileGap)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGap)
            val selectedOrder = engine.selectedIndices.indexOf(index)

            centered(letterLabels[engine.tiles[index] - 'A'], x + tileWidth / 2f, y + 25f, 1.45f, ink)
            drawTextAt(WordScoring.letterValue(engine.tiles[index]).toString(), x + tileWidth - 14f, y + 12f, 0.55f, inkMuted)
            if (selectedOrder >= 0) {
                centered((selectedOrder + 1).toString(), x + 16f, y + tileHeight - 5f, 0.48f, parchmentBright)
            }
        }

        centered("CLEAR", 452f, 104f, 0.95f, parchmentBright)
        centered("ATTACK", 735f, 104f, 1.12f, if (engine.canSubmitWord) parchmentBright else inkMuted)
        centered(statusLine(), 640f, 49f, 0.78f, statusColor)

        if (overlay == Overlay.VICTORY) {
            centered("VICTORY!", 640f, 442f, 2.2f, ink)
            centered(defeatedEnemyName + " has been defeated.", 640f, 397f, 1.1f, inkMuted)
            centered("The next encounter awaits. +GOLD  /  +18 HP", 640f, 355f, 0.9f, inkMuted)
            centered("CONTINUE", 640f, 269f, 1.15f, parchmentBright)
        } else if (overlay == Overlay.DEFEAT) {
            centered("THE GROVE GROWS QUIET", 640f, 438f, 1.7f, ink)
            centered("Pogo's adventure pauses here.", 640f, 394f, 1.0f, inkMuted)
            centered("BEST WAVE  " + progress.bestWave + "     BEST SCORE  " + progress.bestScore, 640f, 350f, 0.9f, inkMuted)
            centered("NEW ADVENTURE", 525f, 269f, 0.80f, parchmentBright)
            centered("MAIN MENU", 755f, 269f, 0.80f, parchmentBright)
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
        engine.canSubmitWord -> "REAL WORD RECOGNISED — READY TO ATTACK!"
        engine.selectedWord.isEmpty() -> statusText
        engine.selectedWord.length < 3 -> "PICK AT LEAST THREE LETTERS."
        else -> "NOT RECOGNISED YET — KEEP CHOOSING LETTERS."
    }

    private fun drawTextAt(text: String, x: Float, y: Float, scale: Float, color: Color) {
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
            if (x in 500f..780f && y in 246f..308f) {
                overlay = Overlay.NONE
                statusText = "FIND YOUR NEXT WORD."
            }
            return
        }
        if (overlay == Overlay.DEFEAT) {
            if (x in 430f..620f && y in 246f..308f) onNewAdventure()
            else if (x in 660f..850f && y in 246f..308f) onMenu()
            return
        }

        if (x in 915f..1095f && y in 78f..140f) {
            progress.saveCheckpoint(engine)
            onMenu()
            return
        }
        if (x in 350f..555f && y in 78f..140f) {
            engine.clearSelection()
            statusText = "SELECTION CLEARED."
            return
        }
        if (x in 580f..890f && y in 78f..140f) {
            if (engine.canSubmitWord) showResult(engine.submitWord())
            else statusText = "ATTACK IS READY WHEN A REAL WORD IS FORMED."
            return
        }

        if (x >= boardX && y >= boardY &&
            x < boardX + boardWidth && y < boardY + boardHeight
        ) {
            val column = ((x - boardX) / (tileWidth + tileGap)).toInt()
            val visualRow = ((y - boardY) / (tileHeight + tileGap)).toInt()
            val inTileX = (x - boardX) % (tileWidth + tileGap)
            val inTileY = (y - boardY) % (tileHeight + tileGap)
            if (column !in 0 until BattleEngine.COLUMNS ||
                visualRow !in 0 until BattleEngine.ROWS ||
                inTileX > tileWidth || inTileY > tileHeight
            ) return

            val row = BattleEngine.ROWS - 1 - visualRow
            val index = row * BattleEngine.COLUMNS + column
            if (engine.selectTile(index)) {
                statusText = "TAP MORE LETTERS OR REMOVE A SELECTED TILE."
                statusColor = inkMuted
            }
        }
    }

    private fun showResult(result: WordResult) {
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
                statusText = "THAT WORD HAS ALREADY BEEN USED IN THIS FIGHT."
                statusColor = red
            }
            WordResultKind.ATTACK -> {
                statusText = result.word + "  -" + result.damage + " FOE HP  /  -" +
                    result.enemyDamage + " POGO HP"
                statusColor = greenDark
                progress.saveCheckpoint(engine)
            }
            WordResultKind.VICTORY -> {
                defeatedEnemyName = result.enemyName
                statusText = result.enemyName + " DEFEATED!  +18 HP  /  GOLD EARNED"
                statusColor = greenDark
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
        if (Gdx.input.inputProcessor === this) Gdx.input.inputProcessor = null
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val p = worldPoint(screenX, screenY)
        handleWorldTouch(p.x, p.y)
        return true
    }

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
