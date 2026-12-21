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
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.game.WordResult
import com.pogo.wordbound.game.WordResultKind
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.rendering.CharacterRenderer
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.GameUiTheme
import com.pogo.wordbound.ui.WordTrayLayout
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import java.util.Locale

/** Entire battle presentation. All decisions remain in BattleEngine; this class only renders and routes input. */
class BattleScreen(
    private val engine: BattleEngine,
    private val progress: GameProgress,
    private val onMenu: () -> Unit,
    private val onNewAdventure: () -> Unit
) : ScreenAdapter(), InputProcessor {
    private enum class Overlay { NONE, VICTORY, DEFEAT }

    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val shapes = ShapeRenderer()
    private val batch = SpriteBatch()
    private val font = GameFonts.createRegular()
    private val displayFont = GameFonts.createBold()
    private val layout = GlyphLayout()
    private val compositionMatrix = Matrix4()
    private val theme = GameUiTheme()
    private val stage = Stage(viewport)
    private val uiRoot = Group()
    private val actionBar = Table()
    private val input = InputMultiplexer(this, stage)
    private val touchPoint = Vector2()
    private var offsetX = 0f
    private var offsetY = 0f
    private val tileButtons = ArrayList<TextButton>(BattleEngine.TILE_COUNT)
    private lateinit var attackButton: TextButton
    private lateinit var spellButton: TextButton
    private lateinit var potionButton: TextButton
    private lateinit var menuButton: TextButton
    private lateinit var continueButton: TextButton
    private lateinit var retryButton: TextButton
    private lateinit var overlayMenuButton: TextButton

    private val boardX = 41f
    private val boardY = 179f
    private val tileWidth = 74f
    private val tileHeight = 45f
    private val tileGapX = 7f
    private val tileGapY = 6f

    private val forest = Color(0.025f, 0.075f, 0.065f, 1f)
    private val forestDeep = Color(0.012f, 0.043f, 0.040f, 1f)
    private val panel = Color(0.11f, 0.17f, 0.13f, 1f)
    private val panelEdge = Color(0.34f, 0.43f, 0.29f, 1f)
    private val stageGreen = Color(0.12f, 0.23f, 0.17f, 1f)
    private val stageLight = Color(0.20f, 0.34f, 0.23f, 1f)
    private val parchment = Color(0.94f, 0.88f, 0.73f, 1f)
    private val parchmentBright = Color(0.99f, 0.96f, 0.85f, 1f)
    private val ink = Color(0.17f, 0.18f, 0.13f, 1f)
    private val muted = Color(0.70f, 0.77f, 0.65f, 1f)
    private val gold = Color(0.96f, 0.72f, 0.31f, 1f)
    private val green = Color(0.23f, 0.69f, 0.39f, 1f)
    private val red = Color(0.78f, 0.25f, 0.20f, 1f)
    private val barBack = Color(0.04f, 0.06f, 0.05f, 1f)
    private val manaBar = Color(0.34f, 0.62f, 0.95f, 1f)
    private val stageHalo = Color(0.78f, 0.84f, 0.48f, 0.08f)
    private val letterInk = Color(0.19f, 0.14f, 0.09f, 1f)
    // Cached render colors: avoid allocating Color instances in the frame loop.
    private val firefly = Color(0.13f, 0.20f, 0.12f, 1f)
    private val archOuter = Color(0.10f, 0.17f, 0.11f, 1f)
    private val archMiddle = Color(0.16f, 0.25f, 0.15f, 1f)
    private val archGlow = Color(0.23f, 0.31f, 0.17f, 0.34f)
    private val leafDark = Color(0.10f, 0.22f, 0.15f, 0.9f)
    private val leafLight = Color(0.25f, 0.34f, 0.18f, 0.8f)
    private val victoryPanel = Color(0.23f, 0.69f, 0.39f, 1f)
    private val defeatPanel = Color(0.96f, 0.72f, 0.31f, 1f)
    private val trayRim = Color(0.38f, 0.25f, 0.11f, 1f)
    private val trayFace = Color(0.99f, 0.96f, 0.85f, 1f)
    private val flightShadow = Color(0f, 0f, 0f, 0.32f)
    private val flightRim = Color(0.96f, 0.72f, 0.31f, 1f)
    private val flightFace = Color(0.99f, 0.96f, 0.85f, 1f)
    private val boardSurface = Color(0.88f, 0.81f, 0.64f, 1f)
    private val boardEtch = Color(0.58f, 0.48f, 0.31f, 0.20f)
    private val spellStatus = Color(0.50f, 0.76f, 1f, 1f)

    private var overlay = Overlay.NONE
    private var elapsed = 0f
    private var status = "TAP A PICKED TILE TO UNDO IT AND ALL LATER PICKS."
    private var statusColor = muted
    private var lastOverlayActive: Boolean? = null
    private var lastAttackReady: Boolean? = null
    private var lastSpellReady: Boolean? = null
    private var lastPotionReady: Boolean? = null
    private var lastManaLabel = -1
    private var lastPotionLabel = -1
    private val lastTileLetters = CharArray(BattleEngine.TILE_COUNT) { '#' }
    private val lastTileSelected = BooleanArray(BattleEngine.TILE_COUNT)
    private val tileFlights = HashMap<Int, Float>()
    private var hitFlash = 0f
    private var attackPulse = 0f
    private var screenShake = 0f
    private var defeatedEnemy = ""

    init {
        viewport.update(Gdx.graphics.width.coerceAtLeast(1), Gdx.graphics.height.coerceAtLeast(1), true)
        stage.addActor(uiRoot)
        updateCompositionLayout()
        GameFonts.applyScale(font, 1f)
        GameFonts.applyScale(displayFont, 1f)
        buildControls()
    }

    override fun show() {
        Gdx.input.inputProcessor = input
    }

    override fun render(delta: Float) {
        val frame = delta.coerceIn(0f, 0.05f)
        elapsed += frame
        hitFlash = (hitFlash - frame).coerceAtLeast(0f)
        attackPulse = (attackPulse - frame).coerceAtLeast(0f)
        screenShake = (screenShake - frame).coerceAtLeast(0f)

        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        viewport.apply()

        // Fill the complete physical portrait viewport, then draw the 480x854
        // composition centered inside any extra world space supplied by ExtendViewport.
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = forest
        shapes.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)
        for (i in 0 until 54) {
            val x = ((i * 83) % viewport.worldWidth.toInt().coerceAtLeast(1)).toFloat()
            val y = ((i * 137) % viewport.worldHeight.toInt().coerceAtLeast(1)).toFloat()
            shapes.color = if (i % 7 == 0) firefly else forestDeep
            shapes.circle(x, y, if (i % 7 == 0) 2.1f else 1.0f)
        }
        shapes.end()
        val composition = compositionProjection()
        shapes.projectionMatrix = composition
        batch.projectionMatrix = composition

        drawWorld()
        drawArtPanels()
        drawHud()
        stage.act(frame)
        syncControls()
        stage.draw()
        drawSelectionFlights()
    }

    private fun drawWorld() {
        val shake = if (screenShake > 0f) sin(elapsed * 72f) * screenShake * 7f else 0f
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        // Layered woodland frame, carved stone panels, and soft ambient accents.
        shapes.color = archOuter
        shapes.circle(240f, 700f, 205f)
        shapes.color = archMiddle
        shapes.circle(240f, 700f, 174f)
        shapes.color = archGlow
        shapes.circle(240f, 700f, 143f)
        for (i in 0 until 12) {
            val x = 34f + i * 37f
            shapes.color = if (i % 2 == 0) leafLight else leafDark
            shapes.ellipse(x, 572f + (i % 3) * 5f, 13f, 31f)
        }

        roundedRect(12f, 12f, 456f, 830f, 24f, panelEdge)
        roundedRect(18f, 18f, 444f, 818f, 20f, forestDeep)

        // Recessed action dock with layered wood trim and a dark inset face.
        roundedRect(22f, 8f, 436f, 128f, 18f, panelEdge)
        roundedRect(27f, 13f, 426f, 118f, 15f, forestDeep)
        roundedRect(32f, 18f, 416f, 108f, 12f, panel)
        roundedRect(29f, 794f, 422f, 45f, 12f, panelEdge)
        roundedRect(34f, 799f, 412f, 35f, 9f, panel)

        roundedRect(29f + shake, 588f, 422f, 195f, 20f, panelEdge)
        roundedRect(35f + shake, 594f, 410f, 183f, 16f, stageGreen)
        roundedRect(43f + shake, 602f, 394f, 166f, 13f, stageLight)
        shapes.color = stageHalo
        shapes.circle(137f + shake, 700f, 88f)
        shapes.circle(344f + shake, 700f, 88f)
        roundedRect(58f + shake, 620f, 365f, 10f, 5f, forestDeep)

        CharacterRenderer.drawHeroDuel(shapes, 139f + shake, 685f, 0.90f, elapsed, hitFlash > 0f)
        CharacterRenderer.drawEnemyDuel(shapes, 342f + shake, 685f, 0.90f, engine.wave - 1, elapsed, attackPulse > 0f)
        drawHealthBars()

        // Layered carved board: outer wood, inset brass lip and warm felt.
        roundedRect(23f, 149f, 434f, 430f, 19f, panelEdge)
        roundedRect(28f, 154f, 424f, 420f, 16f, forestDeep)
        roundedRect(33f, 159f, 414f, 410f, 13f, parchment)
        roundedRect(38f, 164f, 404f, 400f, 10f, trayRim)
        roundedRect(42f, 168f, 396f, 392f, 8f, boardSurface)
        roundedRect(42f, 539f, 396f, 21f, 6f, parchmentBright)
        // Etched separators add board structure without competing with letters.
        shapes.color = boardEtch
        for (row in 1 until BattleEngine.ROWS) {
            val y = boardY + row * (tileHeight + tileGapY) - 3f
            shapes.rect(50f, y, 380f, 1f)
        }

        if (overlay != Overlay.NONE) {
            roundedRect(31f, 315f, 418f, 224f, 22f, panelEdge)
            roundedRect(38f, 322f, 404f, 210f, 18f, parchmentBright)
            roundedRect(54f, 338f, 372f, 178f, 14f, parchment)
            roundedRect(86f, 350f, 308f, 58f, 13f, if (overlay == Overlay.VICTORY) victoryPanel else defeatPanel)
        }
        shapes.end()
    }

    private fun drawArtPanels() {
        batch.begin()
        // The transparent ornamental frame keeps the duel readable while the
        // parchment panel supplies a real textured surface behind the board.
        theme.frameDrawable.draw(batch, 29f, 588f, 422f, 195f)
        theme.panelDrawable.draw(batch, 23f, 149f, 434f, 430f)
        theme.frameDrawable.draw(batch, 23f, 149f, 434f, 430f)
        batch.end()
    }

    private fun drawHealthBars() {
        roundedRect(48f, 611f, 172f, 10f, 5f, barBack)
        roundedRect(260f, 611f, 172f, 10f, 5f, barBack)
        val heroRatio = engine.heroHealth.toFloat() / engine.heroMaxHealth.coerceAtLeast(1)
        val enemyRatio = engine.enemyHealth.toFloat() / engine.enemyMaxHealth.coerceAtLeast(1)
        if (heroRatio > 0f) roundedRect(48f, 611f, 172f * heroRatio, 10f, 5f, green)
        if (enemyRatio > 0f) roundedRect(260f, 611f, 172f * enemyRatio, 10f, 5f, red)
        roundedRect(48f, 594f, 172f, 5f, 2f, barBack)
        if (engine.mana > 0) roundedRect(48f, 594f, 172f * engine.mana / 100f, 5f, 2f, manaBar)
    }

    private fun drawHud() {
        batch.begin()
        drawAtFit("POGO: WORDBOUND", 43f, 824f, 196f, 0.98f, 0.72f, parchmentBright, displayFont)
        drawAtFit(chapterName(engine.wave), 43f, 808f, 210f, 0.53f, 0.38f, muted)
        drawAtFit("WAVE ${engine.wave}", 282f, 824f, 88f, 0.70f, 0.48f, gold)
        drawAtFit("LV ${engine.level}", 378f, 824f, 62f, 0.70f, 0.44f, parchmentBright)
        drawCenteredFit("POGO", 139f, 784f, 150f, 0.88f, 0.72f, parchmentBright)
        drawCenteredFit(engine.enemy.name.uppercase(Locale.ROOT), 342f, 784f, 188f, 0.72f, 0.42f, parchmentBright, displayFont)
        drawCenteredFit("HP ${engine.heroHealth}/${engine.heroMaxHealth}", 133f, 629f, 138f, 0.54f, 0.40f, parchmentBright)
        drawCenteredFit("HP ${engine.enemyHealth}/${engine.enemyMaxHealth}", 347f, 629f, 150f, 0.54f, 0.38f, parchmentBright)
        drawCenteredFit("GOLD ${engine.gold}", 240f, 654f, 100f, 0.56f, 0.40f, gold)
        drawCenteredFit("MANA ${engine.mana}/100", 134f, 581f, 160f, 0.48f, 0.36f, muted)
        drawCenteredFit(if (engine.enemy.isBoss) "BOSS ENCOUNTER" else engine.enemy.epithet.uppercase(Locale.ROOT), 342f, 581f, 180f, 0.46f, 0.32f, muted)
        // The selected letters are rendered as miniature flying tiles in
        // drawSelectionFlights(); do not print the same word underneath them.
        if (engine.selectedWord.isEmpty()) {
            drawCenteredFit("BUILD YOUR WORD", 240f, 558f, 280f, 0.75f, 0.58f, ink)
        }
        drawCenteredFit(statusLine(), 240f, 145f, 392f, 0.58f, 0.36f, statusColor)
        if (overlay == Overlay.VICTORY) {
            drawCenteredFit("VICTORY!", 240f, 478f, 360f, 1.65f, 1.20f, ink, displayFont)
            drawCenteredFit("$defeatedEnemy defeated", 240f, 445f, 350f, 0.83f, 0.55f, ink)
            drawCenteredFit("REWARDS: +${lastRewardGold} GOLD  •  +${lastRewardXp} XP", 240f, 425f, 350f, 0.66f, 0.48f, ink)
            if (lastLevelUps > 0) drawCenteredFit("LEVEL UP!  NOW LEVEL ${engine.level}", 240f, 402f, 350f, 0.72f, 0.50f, ink)
        } else if (overlay == Overlay.DEFEAT) {
            drawCenteredFit("THE JOURNEY ENDS", 240f, 478f, 360f, 1.36f, 0.94f, ink, displayFont)
            drawCenteredFit("Pogo has fallen. Your discoveries remain.", 240f, 445f, 350f, 0.70f, 0.48f, ink)
            drawCenteredFit("BEST WAVE ${progress.bestWave}  •  SCORE ${progress.bestScore}", 240f, 423f, 350f, 0.64f, 0.46f, ink)
        }
        batch.end()
    }

    private var lastRewardGold = 0
    private var lastRewardXp = 0
    private var lastLevelUps = 0

    private fun buildControls() {
        repeat(BattleEngine.TILE_COUNT) { index ->
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileWidth + tileGapX)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGapY)
            val button = TextButton(engine.tiles[index].toString(), theme.tileStyle).apply {
                pad(0f)
                label.setAlignment(Align.center)
                GameFonts.fitLabel(label, tileWidth - 16f, 1.16f)
                setBounds(x, y, tileWidth, tileHeight)
            }
            tileButtons.add(button)
            uiRoot.addActor(button)
        }

        attackButton = button("ATTACK", theme.attackIdleStyle, 0f, 0f, 390f, 50f, parent = actionBar) {
            if (engine.canSubmitWord) showResult(engine.submitWord())
        }
        spellButton = button("SPELL 40", theme.spellButtonStyle, 0f, 0f, 190f, 48f, parent = actionBar) {
            showResult(engine.castSpell())
        }
        potionButton = button("TONIC", theme.secondaryButtonStyle, 0f, 0f, 116f, 48f, parent = actionBar) {
            showResult(engine.usePotion())
        }
        menuButton = button("MENU", theme.utilityButtonStyle, 0f, 0f, 78f, 48f, parent = actionBar) {
            progress.saveCheckpoint(engine)
            onMenu()
        }

        // Scene2D Table resolves row widths and spacing together.
        actionBar.apply {
            defaults().pad(3f)
            add(attackButton).colspan(3).growX().height(50f).row()
            add(spellButton).growX().height(48f)
            add(potionButton).width(116f).height(48f)
            add(menuButton).width(78f).height(48f)
            setBounds(30f, 17f, 420f, 115f)
        }
        uiRoot.addActor(actionBar)

        continueButton = button("CONTINUE", theme.primaryButtonStyle, 93f, 350f, 294f, 58f) {
            overlay = Overlay.NONE
            status = "THE NEXT FOE AWAITS."
            statusColor = muted
        }
        retryButton = button("NEW RUN", theme.primaryButtonStyle, 60f, 350f, 165f, 58f) {
            onNewAdventure()
        }
        overlayMenuButton = button("MAIN MENU", theme.secondaryButtonStyle, 255f, 350f, 165f, 58f) {
            onMenu()
        }
    }

    private fun button(
        text: String,
        style: TextButton.TextButtonStyle,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        parent: Group = uiRoot,
        action: () -> Unit
    ): TextButton {
        val actor = TextButton(text, style).apply {
            pad(0f)
            label.setAlignment(Align.center)
            GameFonts.fitLabel(label, width - 20f, 1.0f)
            setBounds(x, y, width, height)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) = action()
            })
            if (text == "CONTINUE" || text == "NEW RUN" || text == "MAIN MENU") isVisible = false
        }
        // Keep the receiver explicit: inside Actor.apply, "stage" resolves to
        // Actor.stage (null until attached), not this BattleScreen's Stage.
        parent.addActor(actor)
        return actor
    }

    private fun syncControls() {
        val active = overlay == Overlay.NONE
        tileButtons.forEachIndexed { index, actor ->
            val selected = engine.isSelected(index)
            val letter = engine.tiles[index]
            if (lastTileLetters[index] != letter || lastTileSelected[index] != selected) {
                actor.setText(if (selected) "" else letter.toString())
                if (!selected) GameFonts.fitLabel(actor.label, tileWidth - 16f, 1.16f)
                actor.style = if (selected) theme.selectedTileStyle else theme.tileStyle
                lastTileLetters[index] = letter
                lastTileSelected[index] = selected
            }
            // Keep the empty selected tile visible and tappable so it can be removed.
            actor.isVisible = active
            actor.isDisabled = !active
            val pulse = if (selected) sin(elapsed * 7f + index) * 0.012f else 0f
            val newScale = 1f + pulse
            if (abs(actor.scaleX - newScale) > 0.0005f) actor.setScale(newScale)
        }

        if (lastOverlayActive != active) {
            listOf(attackButton, spellButton, potionButton, menuButton).forEach {
                it.isVisible = active
                it.isDisabled = !active
            }
            continueButton.isVisible = overlay == Overlay.VICTORY
            retryButton.isVisible = overlay == Overlay.DEFEAT
            overlayMenuButton.isVisible = overlay == Overlay.DEFEAT
            lastOverlayActive = active
            lastAttackReady = null
            lastSpellReady = null
            lastPotionReady = null
        }

        val attackReady = engine.canSubmitWord
        if (lastAttackReady != attackReady) {
            attackButton.style = if (attackReady) theme.attackReadyStyle else theme.attackIdleStyle
            attackButton.isDisabled = !active || !attackReady
            lastAttackReady = attackReady
        }
        val spellReady = engine.canCastSpell
        if (lastSpellReady != spellReady) {
            spellButton.isDisabled = !active || !spellReady
            lastSpellReady = spellReady
        }
        val potionReady = engine.canUsePotion
        if (lastPotionReady != potionReady) {
            potionButton.isDisabled = !active || !potionReady
            lastPotionReady = potionReady
        }
        if (lastManaLabel != engine.mana) {
            spellButton.setText("SPELL  ${engine.mana}/40")
            GameFonts.fitLabel(spellButton.label, spellButton.width - 20f, 1.0f)
            lastManaLabel = engine.mana
        }
        if (lastPotionLabel != engine.potions) {
            potionButton.setText("TONIC x${engine.potions}")
            GameFonts.fitLabel(potionButton.label, potionButton.width - 20f, 1.0f)
            lastPotionLabel = engine.potions
        }
    }

    private fun chooseTile(index: Int) {
        if (overlay != Overlay.NONE) return
        val previousPicks = engine.selectedIndices.toList()
        val pickedOrder = previousPicks.indexOf(index)
        if (engine.selectTile(index)) {
            if (pickedOrder >= 0) {
                // The tapped tile and every later pick are returned to the board.
                previousPicks.drop(pickedOrder).forEach(tileFlights::remove)
                status = "THAT TILE AND ALL LATER PICKS RETURNED."
            } else {
                tileFlights[index] = elapsed
                status = "TAP A PICKED TILE TO UNDO IT AND ALL LATER PICKS."
            }
            statusColor = muted
        }
    }

    private fun showResult(result: WordResult) {
        tileFlights.clear()
        when (result.kind) {
            WordResultKind.TOO_SHORT -> {
                status = "A WORD NEEDS AT LEAST THREE LETTERS."
                statusColor = red
            }
            WordResultKind.NOT_A_WORD -> {
                status = "${result.word} IS NOT IN THE WORD LIBRARY."
                statusColor = red
            }
            WordResultKind.ALREADY_USED -> {
                status = "THAT WORD HAS ALREADY BEEN USED IN THIS FIGHT."
                statusColor = red
            }
            WordResultKind.NO_RESOURCE -> {
                status = "YOU NEED MORE MANA OR A TONIC."
                statusColor = red
            }
            WordResultKind.ATTACK -> {
                status = "${result.word} DEALS ${result.damage} DAMAGE."
                statusColor = green
                hitFlash = 0.35f
                attackPulse = 0.32f
                screenShake = 0.18f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.SPELL -> {
                status = "ARCANE BURST DEALS ${result.damage} DAMAGE."
                statusColor = spellStatus
                hitFlash = 0.45f
                screenShake = 0.24f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.POTION -> {
                status = "TONIC RESTORES ${result.healing} HEALTH."
                statusColor = green
                progress.saveCheckpoint(engine)
            }
            WordResultKind.VICTORY -> {
                defeatedEnemy = result.enemyName
                lastRewardGold = result.rewardGold
                lastRewardXp = result.rewardXp
                lastLevelUps = result.levelUps
                status = "${result.enemyName.uppercase(Locale.ROOT)} DEFEATED!"
                statusColor = green
                hitFlash = 0.6f
                screenShake = 0.28f
                progress.saveCheckpoint(engine)
                overlay = Overlay.VICTORY
                lastOverlayActive = null
            }
            WordResultKind.DEFEAT -> {
                status = "POGO HAS FALLEN."
                statusColor = red
                progress.finishRun(engine)
                overlay = Overlay.DEFEAT
                lastOverlayActive = null
            }
        }
    }

    private fun drawSelectionFlights() {
        if (overlay != Overlay.NONE || engine.selectedIndices.isEmpty()) return
        val selected = engine.selectedIndices
        val slotWidth = WordTrayLayout.SLOT_WIDTH
        val slotHeight = WordTrayLayout.SLOT_HEIGHT
        val slotGap = WordTrayLayout.SLOT_GAP
        val trayStart = WordTrayLayout.startX(selected.size)
        val trayY = WordTrayLayout.CENTER_Y

        shapes.begin(ShapeRenderer.ShapeType.Filled)
        selected.forEachIndexed { order, index ->
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val sourceX = boardX + column * (tileWidth + tileGapX) + tileWidth / 2f
            val sourceY = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGapY) + tileHeight / 2f
            val targetX = trayStart + order * (slotWidth + slotGap) + slotWidth / 2f
            val start = tileFlights[index] ?: (elapsed - 0.5f)
            val t = ((elapsed - start) / 0.34f).coerceIn(0f, 1f)
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            val arc = sin(t * PI).toFloat() * 38f
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (trayY - sourceY) * eased + arc

            // Destination slots remain visible after the jump so the word builds
            // into a tactile row of miniature parchment tiles.
            roundedRect(targetX - slotWidth / 2f, trayY - slotHeight / 2f, slotWidth, slotHeight, 5f, trayRim)
            roundedRect(targetX - slotWidth / 2f + 2f, trayY - slotHeight / 2f + 2f, slotWidth - 4f, slotHeight - 4f, 4f, trayFace)

            if (t < 1f) {
                val drawWidth = tileWidth * (1f - 0.64f * eased)
                val drawHeight = tileHeight * (1f - 0.42f * eased)
                roundedRect(drawX - drawWidth / 2f + 2f, drawY - drawHeight / 2f - 3f, drawWidth, drawHeight, 9f, flightShadow)
                roundedRect(drawX - drawWidth / 2f, drawY - drawHeight / 2f, drawWidth, drawHeight, 9f, flightRim)
                roundedRect(drawX - drawWidth / 2f + 3f, drawY - drawHeight / 2f + 3f, drawWidth - 6f, drawHeight - 6f, 7f, flightFace)
            }
        }
        shapes.end()

        batch.begin()
        selected.forEachIndexed { order, index ->
            val targetX = trayStart + order * (slotWidth + slotGap) + slotWidth / 2f
            val start = tileFlights[index] ?: (elapsed - 0.5f)
            val t = ((elapsed - start) / 0.34f).coerceIn(0f, 1f)
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val sourceX = boardX + column * (tileWidth + tileGapX) + tileWidth / 2f
            val sourceY = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGapY) + tileHeight / 2f
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            val arc = sin(t * PI).toFloat() * 38f
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (trayY - sourceY) * eased + arc
            if (t < 1f) {
                drawCenteredFit(engine.tiles[index].toString(), drawX, drawY + 3f, tileWidth * (1f - 0.64f * eased) * 0.82f, 1.0f - 0.28f * eased, 0.55f, letterInk)
            } else {
                drawCenteredFit(engine.tiles[index].toString(), targetX, trayY + 3f, slotWidth - 5f, 0.72f, 0.56f, letterInk)
            }
        }
        batch.end()
    }

    private fun statusLine(): String = when {
        engine.canSubmitWord -> "VALID WORD — ATTACK READY!"
        engine.selectedWord.isNotEmpty() && engine.selectedWord.length < 3 -> "ADD AT LEAST THREE LETTERS."
        engine.selectedWord.isNotEmpty() -> "NOT IN THE WORD LIBRARY YET."
        else -> status
    }

    private fun chapterName(wave: Int): String = when ((wave - 1) / 5) {
        0 -> "THE WHISPERING GROVE"
        1 -> "THE ROOTBOUND MARSH"
        2 -> "THE SUNKEN LIBRARY"
        else -> "THE MOONLIT SPIRE"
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

    private fun drawAtFit(
        text: String, x: Float, y: Float, maxWidth: Float, preferredScale: Float, minScale: Float,
        color: Color, typeface: BitmapFont = font
    ) {
        var scale = preferredScale
        typeface.color = color
        GameFonts.applyScale(typeface, scale)
        layout.setText(typeface, text)
        if (layout.width > maxWidth && layout.width > 0f) {
            scale = (scale * maxWidth / layout.width).coerceAtLeast(0.30f)
            GameFonts.applyScale(typeface, scale)
            layout.setText(typeface, text)
        }
        typeface.draw(batch, text, x, y)
    }

    private fun drawCenteredFit(
        text: String, cx: Float, y: Float, maxWidth: Float, preferredScale: Float, minScale: Float,
        color: Color, typeface: BitmapFont = font
    ) {
        var scale = preferredScale
        typeface.color = color
        GameFonts.applyScale(typeface, scale)
        layout.setText(typeface, text)
        if (layout.width > maxWidth && layout.width > 0f) {
            scale = (scale * maxWidth / layout.width).coerceAtLeast(0.30f)
            GameFonts.applyScale(typeface, scale)
            layout.setText(typeface, text)
        }
        typeface.draw(batch, layout, cx - layout.width / 2f, y)
    }

    private fun updateCompositionLayout() {
        offsetX = ((viewport.worldWidth - GameConfig.WORLD_WIDTH) / 2f).coerceAtLeast(0f)
        offsetY = ((viewport.worldHeight - GameConfig.WORLD_HEIGHT) / 2f).coerceAtLeast(0f)
        uiRoot.setPosition(offsetX, offsetY)
    }

    private fun compositionProjection(): Matrix4 =
        compositionMatrix.set(camera.combined).translate(offsetX, offsetY, 0f)

    override fun pause() {
        if (!engine.isGameOver) progress.saveCheckpoint(engine)
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        updateCompositionLayout()
    }

    override fun keyDown(keycode: Int): Boolean {
        if (keycode != Input.Keys.BACK) return false
        if (!engine.isGameOver) progress.saveCheckpoint(engine)
        onMenu()
        return true
    }
    override fun keyUp(keycode: Int) = false
    override fun keyTyped(character: Char) = false
    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        if (overlay != Overlay.NONE || engine.isGameOver) return false
        touchPoint.set(screenX.toFloat(), screenY.toFloat())
        viewport.unproject(touchPoint)
        val localX = touchPoint.x - offsetX
        val localY = touchPoint.y - offsetY

        // Undo is performed on the assembled word tray. Its slot order maps
        // back to the original board index, so tapping a letter removes that
        // pick and every later pick while preserving the earlier prefix.
        val selected = engine.selectedIndices
        val trayOrder = WordTrayLayout.hitTest(localX, localY, selected.size)
        if (trayOrder != null) {
            chooseTile(selected[trayOrder])
            return true
        }

        // Board taps only add letters. A selected tile is intentionally not
        // an undo target here; the assembled word above is the single clear
        // undo surface, matching the visible letter tiles.
        for (index in 0 until BattleEngine.TILE_COUNT) {
            if (engine.isSelected(index)) continue
            val column = index % BattleEngine.COLUMNS
            val row = index / BattleEngine.COLUMNS
            val x = boardX + column * (tileWidth + tileGapX)
            val y = boardY + (BattleEngine.ROWS - 1 - row) * (tileHeight + tileGapY)
            if (localX >= x && localX <= x + tileWidth &&
                localY >= y && localY <= y + tileHeight
            ) {
                chooseTile(index)
                return true
            }
        }
        return false
    }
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
        displayFont.dispose()
        if (Gdx.input.inputProcessor === input) Gdx.input.inputProcessor = null
    }
}
