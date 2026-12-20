package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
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

/** First playable encounter. Gameplay rules live in the renderer-independent BattleEngine. */
class BattleScreen(
    private val engine: BattleEngine
) : ScreenAdapter(), InputProcessor {
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapes = ShapeRenderer()
    private val font = BitmapFont()
    private val layout = GlyphLayout()
    private val touchPoint = Vector2()

    private val background = Color(0.027f, 0.039f, 0.075f, 1f)
    private val panel = Color(0.065f, 0.09f, 0.145f, 1f)
    private val panelHighlight = Color(0.105f, 0.145f, 0.21f, 1f)
    private val border = Color(0.19f, 0.28f, 0.36f, 1f)
    private val gold = Color(0.93f, 0.72f, 0.36f, 1f)
    private val paleGold = Color(1f, 0.87f, 0.63f, 1f)
    private val cream = Color(0.95f, 0.91f, 0.82f, 1f)
    private val muted = Color(0.61f, 0.69f, 0.75f, 1f)
    private val cyan = Color(0.34f, 0.82f, 0.82f, 1f)
    private val green = Color(0.38f, 0.76f, 0.54f, 1f)
    private val red = Color(0.88f, 0.34f, 0.32f, 1f)
    private val tileColor = Color(0.78f, 0.72f, 0.59f, 1f)
    private val tileAlt = Color(0.69f, 0.77f, 0.74f, 1f)
    private val darkInk = Color(0.13f, 0.16f, 0.19f, 1f)
    private val selectedTile = Color(0.96f, 0.78f, 0.42f, 1f)
    private val statusColor = Color(0.70f, 0.86f, 0.83f, 1f)
    private val starBright = Color(0.23f, 0.40f, 0.43f, 0.26f)
    private val starDim = Color(0.28f, 0.35f, 0.43f, 0.15f)
    private val overlayPanel = Color(0.018f, 0.027f, 0.055f, 0.96f)
    private val barBackground = Color(0.12f, 0.16f, 0.20f, 1f)
    private val pogoTail = Color(0.66f, 0.28f, 0.17f, 1f)
    private val pogoFur = Color(0.92f, 0.51f, 0.26f, 1f)
    private val pogoMuzzle = Color(0.91f, 0.82f, 0.70f, 1f)
    private val pogoMask = Color(0.22f, 0.16f, 0.17f, 1f)
    private val pogoEyes = Color(0.98f, 0.91f, 0.78f, 1f)
    private val pogoNose = Color(0.19f, 0.14f, 0.16f, 1f)
    private val enemySkin = Color(0.24f, 0.45f, 0.34f, 1f)
    private val enemyLight = Color(0.36f, 0.59f, 0.42f, 1f)
    private val enemyDark = Color(0.13f, 0.20f, 0.17f, 1f)
    private val enemyTeeth = Color(0.96f, 0.78f, 0.48f, 1f)
    private val enemyMouth = Color(0.10f, 0.15f, 0.14f, 1f)
    private val letterLabels = Array(26) { ('A' + it).toString() }

    private var statusText = "TAP OR DRAG ADJACENT LETTERS, THEN ATTACK."
    private var lastTouchedTile = -1
    private val boardX = 66f
    private val boardY = 132f
    private val tileSize = 69f
    private val tileGap = 8f

    init {
        font.data.setScale(1f)
        font.color = cream
    }

    override fun show() {
        Gdx.input.inputProcessor = this
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(background.r, background.g, background.b, 1f)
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
        shapes.color = background
        shapes.rect(0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT)

        // Quiet, deterministic forest-light specks; no per-frame random allocations.
        for (i in 0 until 48) {
            val x = ((i * 97) % 1260 + 10).toFloat()
            val y = ((i * 173) % 700 + 10).toFloat()
            shapes.color = if (i % 4 == 0) starBright else starDim
            shapes.circle(x, y, if (i % 5 == 0) 2.2f else 1.2f)
        }

        roundedRect(34f, 96f, 610f, 478f, 20f, panel)
        roundedRect(684f, 330f, 562f, 252f, 20f, panel)
        roundedRect(684f, 98f, 562f, 206f, 20f, panel)
        roundedRect(44f, 600f, 1192f, 88f, 20f, panel)

        shapes.color = border
        shapes.rect(62f, 558f, 553f, 2f)
        shapes.rect(706f, 548f, 500f, 2f)
        shapes.rect(706f, 270f, 500f, 2f)

        drawBoard()
        drawButtons()
        drawHealthBars()
        drawPogo(784f, 190f)
        drawEnemy(1030f, 440f)

        if (engine.isGameOver) {
            roundedRect(210f, 190f, 860f, 330f, 28f, overlayPanel)
            roundedRect(496f, 230f, 288f, 66f, 18f, gold)
        }
        shapes.end()
    }

    private fun drawBoard() {
        for (index in engine.tiles.indices) {
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileSize + tileGap)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileSize + tileGap)
            val selected = engine.isSelected(index)

            roundedRect(
                x, y, tileSize, tileSize, 13f,
                if (selected) selectedTile else if ((row + column) % 2 == 0) tileColor else tileAlt
            )
            if (selected) {
                roundedRect(x + 4f, y + 4f, tileSize - 8f, 4f, 2f, paleGold)
            }
        }

        if (engine.selectedIndices.size > 1) {
            shapes.color = paleGold
            for (i in 1 until engine.selectedIndices.size) {
                val first = engine.selectedIndices[i - 1]
                val second = engine.selectedIndices[i]
                val firstX = boardX + (first % BattleEngine.COLUMNS) * (tileSize + tileGap) + tileSize / 2f
                val firstY = boardY + (BattleEngine.ROWS - 1 - first / BattleEngine.COLUMNS) * (tileSize + tileGap) + tileSize / 2f
                val secondX = boardX + (second % BattleEngine.COLUMNS) * (tileSize + tileGap) + tileSize / 2f
                val secondY = boardY + (BattleEngine.ROWS - 1 - second / BattleEngine.COLUMNS) * (tileSize + tileGap) + tileSize / 2f
                shapes.rectLine(firstX, firstY, secondX, secondY, 4f)
            }
        }
    }

    private fun drawButtons() {
        roundedRect(66f, 22f, 188f, 58f, 16f, panelHighlight)
        roundedRect(270f, 22f, 344f, 58f, 16f, gold)
    }

    private fun drawHealthBars() {
        val playerRatio = engine.heroHealth.toFloat() / engine.heroMaxHealth
        val enemyRatio = engine.enemyHealth.toFloat() / engine.enemyMaxHealth

        roundedRect(876f, 155f, 330f, 18f, 8f, barBackground)
        if (playerRatio > 0f) {
            shapes.color = green
            shapes.rect(876f, 155f, 330f * playerRatio, 18f)
        }

        roundedRect(710f, 375f, 500f, 18f, 8f, barBackground)
        if (enemyRatio > 0f) {
            shapes.color = red
            shapes.rect(710f, 375f, 500f * enemyRatio, 18f)
        }
    }

    private fun drawPogo(cx: Float, cy: Float) {
        shapes.color = pogoTail
        shapes.circle(cx - 22f, cy - 14f, 23f)
        shapes.circle(cx + 8f, cy - 18f, 31f)
        shapes.circle(cx + 45f, cy - 4f, 14f)
        shapes.color = pogoFur
        shapes.triangle(cx - 36f, cy + 29f, cx - 10f, cy + 68f, cx + 1f, cy + 27f)
        shapes.triangle(cx + 17f, cy + 27f, cx + 45f, cy + 67f, cx + 47f, cy + 21f)
        shapes.circle(cx + 7f, cy + 22f, 43f)
        shapes.color = pogoMuzzle
        shapes.circle(cx - 8f, cy + 16f, 18f)
        shapes.circle(cx + 22f, cy + 16f, 18f)
        shapes.color = pogoMask
        shapes.circle(cx - 9f, cy + 25f, 12f)
        shapes.circle(cx + 24f, cy + 25f, 12f)
        shapes.color = pogoEyes
        shapes.circle(cx - 9f, cy + 25f, 5f)
        shapes.circle(cx + 24f, cy + 25f, 5f)
        shapes.circle(cx + 7f, cy + 5f, 14f)
        shapes.color = pogoNose
        shapes.circle(cx + 7f, cy + 11f, 5f)
        shapes.color = gold
        shapes.circle(cx + 7f, cy - 20f, 4f)
    }

    private fun drawEnemy(cx: Float, cy: Float) {
        shapes.color = enemySkin
        shapes.triangle(cx - 62f, cy + 24f, cx - 50f, cy + 76f, cx - 24f, cy + 28f)
        shapes.triangle(cx + 22f, cy + 28f, cx + 54f, cy + 78f, cx + 66f, cy + 21f)
        shapes.circle(cx, cy, 58f)
        shapes.color = enemyLight
        shapes.circle(cx - 29f, cy - 24f, 20f)
        shapes.circle(cx + 29f, cy - 24f, 20f)
        shapes.color = enemyDark
        shapes.circle(cx - 20f, cy + 12f, 7f)
        shapes.circle(cx + 20f, cy + 12f, 7f)
        shapes.color = enemyTeeth
        shapes.triangle(cx - 28f, cy + 5f, cx - 20f, cy - 5f, cx - 12f, cy + 5f)
        shapes.triangle(cx + 12f, cy + 5f, cx + 20f, cy - 5f, cx + 28f, cy + 5f)
        shapes.color = enemyMouth
        shapes.rect(cx - 18f, cy - 22f, 36f, 5f)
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
        drawTextAt("POGO: WORDBOUND", 70f, 666f, 1.8f, paleGold)
        drawTextAt("THE WHISPERING GROVE", 70f, 625f, 0.95f, muted)
        drawTextAt("WAVE " + engine.wave, 715f, 648f, 1.2f, gold)
        drawTextAt("SCORE  " + engine.score, 860f, 648f, 1.0f, cream)
        drawTextAt("GOLD  " + engine.gold, 1070f, 648f, 1.0f, paleGold)

        drawTextAt("ENCOUNTER", 714f, 558f, 0.82f, muted)
        drawTextAt(engine.enemy.name, 714f, 525f, 1.5f, cream)
        drawTextAt(engine.enemy.epithet, 714f, 498f, 0.85f, muted)
        drawTextAt("HP  " + engine.enemyHealth + " / " + engine.enemyMaxHealth, 714f, 402f, 0.82f, cream)

        drawTextAt("YOUR COMPANION", 876f, 277f, 0.82f, muted)
        drawTextAt("POGO", 876f, 247f, 1.6f, paleGold)
        drawTextAt("RED PANDA WORDSMITH", 876f, 222f, 0.78f, muted)
        drawTextAt("HP  " + engine.heroHealth + " / " + engine.heroMaxHealth, 876f, 190f, 0.92f, cream)
        drawTextAt("WORDS  " + engine.wordsPlayed, 876f, 126f, 0.82f, cyan)

        for (index in engine.tiles.indices) {
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val centerX = boardX + column * (tileSize + tileGap) + tileSize / 2f
            val centerY = boardY + (BattleEngine.ROWS - 1 - row) * (tileSize + tileGap) + tileSize / 2f + 11f
            drawCentered(letterLabels[engine.tiles[index] - 'A'], centerX, centerY, 1.85f, darkInk)
        }

        val wordDisplay = if (engine.selectedWord.isEmpty()) "CONNECT LETTERS TO BUILD A WORD"
        else engine.selectedWord
        drawCentered(wordDisplay, 340f, 548f, 1.25f, if (engine.selectedWord.isEmpty()) muted else paleGold)
        drawCentered(statusText, 340f, 113f, 0.80f, statusColor)

        drawCentered("CLEAR", 160f, 58f, 1.0f, cream)
        drawCentered("ATTACK", 442f, 58f, 1.15f, darkInk)

        if (engine.isGameOver) {
            drawCentered("THE GROVE HAS OVERCOME YOU", 640f, 456f, 1.7f, paleGold)
            drawCentered("Your words scored " + engine.score + " points", 640f, 405f, 1.15f, cream)
            drawCentered("Tap below to begin a new adventure", 640f, 360f, 0.95f, muted)
            drawCentered("PLAY AGAIN", 640f, 272f, 1.2f, darkInk)
        }
        batch.end()
        font.data.setScale(1f)
    }

    private fun drawTextAt(text: String, x: Float, y: Float, scale: Float, color: Color) {
        font.data.setScale(scale)
        font.color = color
        font.draw(batch, text, x, y)
    }

    private fun drawCentered(text: String, centerX: Float, y: Float, scale: Float, color: Color) {
        font.data.setScale(scale)
        font.color = color
        layout.setText(font, text)
        font.draw(batch, layout, centerX - layout.width / 2f, y)
    }

    private fun worldPoint(screenX: Int, screenY: Int): Vector2 =
        viewport.unproject(touchPoint.set(screenX.toFloat(), screenY.toFloat()))

    private fun handleWorldTouch(x: Float, y: Float) {
        if (engine.isGameOver) {
            if (x in 496f..784f && y in 230f..296f) {
                engine.restart()
                statusText = "A NEW ADVENTURE BEGINS."
                statusColor.set(cyan)
            }
            return
        }

        if (x in 66f..254f && y in 22f..80f) {
            engine.clearSelection()
            statusText = "CHOOSE A FRESH WORD."
            return
        }
        if (x in 270f..614f && y in 22f..80f) {
            showResult(engine.submitWord())
            return
        }

        if (x >= boardX && y >= boardY &&
            x < boardX + BattleEngine.COLUMNS * (tileSize + tileGap) - tileGap &&
            y < boardY + BattleEngine.ROWS * (tileSize + tileGap) - tileGap
        ) {
            val column = ((x - boardX) / (tileSize + tileGap)).toInt()
            val visualRow = ((y - boardY) / (tileSize + tileGap)).toInt()
            val row = BattleEngine.ROWS - 1 - visualRow
            val index = row * BattleEngine.COLUMNS + column
            if (index != lastTouchedTile) {
                lastTouchedTile = index
                if (engine.selectTile(index)) {
                    statusText = if (engine.selectedWord.isEmpty()) "SELECTION CLEARED."
                    else "KEEP CONNECTING NEIGHBOURING LETTERS."
                    statusColor.set(cyan)
                }
            }
        }
    }

    private fun showResult(result: WordResult) {
        when (result.kind) {
            WordResultKind.TOO_SHORT -> {
                statusText = "A WORD NEEDS AT LEAST THREE LETTERS."
                statusColor.set(gold)
            }
            WordResultKind.NOT_A_WORD -> {
                statusText = "NOT IN THE DICTIONARY: " + result.word
                statusColor.set(red)
            }
            WordResultKind.ALREADY_USED -> {
                statusText = "YOU HAVE ALREADY USED THAT WORD THIS FIGHT."
                statusColor.set(gold)
            }
            WordResultKind.ATTACK -> {
                statusText = result.word + "  -" + result.damage + " HP   /   -" +
                    result.enemyDamage + " HP TAKEN"
                statusColor.set(green)
            }
            WordResultKind.VICTORY -> {
                statusText = result.enemyName.uppercase() + " DEFEATED!  +18 HP  /  +GOLD"
                statusColor.set(paleGold)
            }
            WordResultKind.DEFEAT -> {
                statusText = "POGO HAS FALLEN. TAP PLAY AGAIN."
                statusColor.set(red)
            }
        }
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
        lastTouchedTile = -1
        val point = worldPoint(screenX, screenY)
        handleWorldTouch(point.x, point.y)
        return true
    }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
        if (engine.isGameOver) return true
        val point = worldPoint(screenX, screenY)
        if (point.x >= boardX && point.y >= boardY) {
            handleWorldTouch(point.x, point.y)
        }
        return true
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        lastTouchedTile = -1
        return true
    }
    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = true
    override fun keyDown(keycode: Int): Boolean = false
    override fun keyUp(keycode: Int): Boolean = false
    override fun keyTyped(character: Char): Boolean = false
    override fun mouseMoved(screenX: Int, screenY: Int): Boolean = false
    override fun scrolled(amountX: Float, amountY: Float): Boolean = false
}
