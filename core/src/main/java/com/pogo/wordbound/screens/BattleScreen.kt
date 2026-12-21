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
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.pogo.wordbound.audio.GameAudioSfx
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.game.WordResult
import com.pogo.wordbound.game.WordResultKind
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.rendering.PixorGameArt
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.BoardTileLayout
import com.pogo.wordbound.ui.BattleSceneLayout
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
    private val onNewAdventure: () -> Unit,
    private val art: PixorGameArt,
    private val audio: GameAudioSfx
) : ScreenAdapter(), InputProcessor {
    private enum class Overlay { NONE, VICTORY, DEFEAT }

    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val font = GameFonts.createRegular()
    private val displayFont = GameFonts.createBold()
    private val layout = GlyphLayout()
    private val compositionMatrix = Matrix4()
    private val theme = GameUiTheme()
    private val stage = Stage(viewport)
    private val uiRoot = Group()
    private val actionBar = Group()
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


    private val forest = Color(0.025f, 0.075f, 0.065f, 1f)
    private val parchmentBright = Color(0.99f, 0.96f, 0.85f, 1f)
    private val ink = Color(0.17f, 0.18f, 0.13f, 1f)
    private val muted = Color(0.70f, 0.77f, 0.65f, 1f)
    private val gold = Color(0.96f, 0.72f, 0.31f, 1f)
    private val green = Color(0.23f, 0.69f, 0.39f, 1f)
    private val red = Color(0.78f, 0.25f, 0.20f, 1f)
    private val letterInk = Color(0.19f, 0.14f, 0.09f, 1f)
    // Cached render colors: avoid allocating Color instances in the frame loop.
    private val spellStatus = Color(0.50f, 0.76f, 1f, 1f)

    private var overlay = Overlay.NONE
    private var elapsed = 0f
    private var status = "TAP A PICKED TILE TO UNDO IT AND LATER PICKS."
    private var statusColor = ink
    private var lastOverlayActive: Boolean? = null
    private var lastAttackReady: Boolean? = null
    private var lastSpellReady: Boolean? = null
    private var lastPotionReady: Boolean? = null
    private var lastManaLabel = -1
    private var lastPotionLabel = -1
    private val lastTileLetters = CharArray(BattleEngine.TILE_COUNT) { '#' }
    private val lastTileSelected = BooleanArray(BattleEngine.TILE_COUNT)
    private data class TileReturnFlight(val startedAt: Float, val sourceX: Float, val sourceY: Float)
    private val tileFlights = HashMap<Int, Float>()
    private val tileReturnFlights = HashMap<Int, TileReturnFlight>()
    private var hitFlash = 0f
    private var attackPulse = 0f
    private var spellPulse = 0f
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
        spellPulse = (spellPulse - frame).coerceAtLeast(0f)
        screenShake = (screenShake - frame).coerceAtLeast(0f)

        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        viewport.apply()

        // Static artwork is drawn only from vendored textures and sprites.
        batch.projectionMatrix = compositionProjection()

        drawWorld()
        drawArtPanels()
        drawHud()
        stage.act(frame)
        syncControls()
        stage.draw()
        drawSelectionFlights()
    }

    private fun drawWorld() {
        batch.begin()
        art.drawBattleCharacters(
            batch, elapsed, engine.wave, hitFlash > 0f, attackPulse > 0f || spellPulse > 0f,
            engine.enemy.isBoss, screenShake
        )
        art.drawBattleEffects(batch, elapsed, attackPulse, spellPulse, hitFlash)
        batch.end()
    }

    private fun drawArtPanels() {
        batch.begin()
        // Give each region a clear gutter. The previous nested panel stacks
        // overlapped the board, status strip and action footer.
        if (overlay == Overlay.NONE) {
            theme.panelDrawable.draw(batch, BattleSceneLayout.BOARD_PANEL_X, BattleSceneLayout.BOARD_PANEL_Y,
                BattleSceneLayout.BOARD_PANEL_WIDTH, BattleSceneLayout.BOARD_PANEL_HEIGHT)
            theme.panelDrawable.draw(batch, BattleSceneLayout.FOOTER_PANEL_X, BattleSceneLayout.FOOTER_PANEL_Y,
                BattleSceneLayout.FOOTER_PANEL_WIDTH, BattleSceneLayout.FOOTER_PANEL_HEIGHT)
            theme.drawBoardTileShadows(batch)
        } else {
            // Replace the board and footer with a single result card.
            theme.panelDrawable.draw(batch, 39f, 309f, 402f, 246f)
        }
        theme.panelDrawable.draw(batch, BattleSceneLayout.HEADER_PANEL_X, BattleSceneLayout.HEADER_PANEL_Y,
            BattleSceneLayout.HEADER_PANEL_WIDTH, BattleSceneLayout.HEADER_PANEL_HEIGHT)
        theme.panelDrawable.draw(batch, BattleSceneLayout.STATUS_PANEL_X, BattleSceneLayout.STATUS_PANEL_Y,
            BattleSceneLayout.STATUS_PANEL_WIDTH, BattleSceneLayout.STATUS_PANEL_HEIGHT)

        if (overlay == Overlay.NONE) {
            val heroRatio = engine.heroHealth.toFloat() / engine.heroMaxHealth.coerceAtLeast(1)
            val enemyRatio = engine.enemyHealth.toFloat() / engine.enemyMaxHealth.coerceAtLeast(1)
            theme.drawHealthBar(batch, 48f, 612f, 172f, 13f, heroRatio, enemy = false)
            theme.drawHealthBar(batch, 260f, 612f, 172f, 13f, enemyRatio, enemy = true)
        }
        batch.end()
    }

    private fun drawHud() {
        batch.begin()
        drawAtFit("POGO: WORDBOUND", 43f, 824f, 196f, 0.98f, 0.72f, ink, displayFont)
        drawAtFit(chapterName(engine.wave), 43f, 808f, 210f, 0.64f, 0.44f, ink)
        drawAtFit("WAVE ${engine.wave}", 282f, 824f, 88f, 0.72f, 0.50f, ink)
        drawAtFit("LV ${engine.level}", 378f, 824f, 62f, 0.72f, 0.48f, ink)

        drawCenteredFit("POGO", 139f, 766f, 150f, 0.98f, 0.78f, parchmentBright, displayFont)
        drawCenteredFit(engine.enemy.name.uppercase(Locale.ROOT), 342f, 766f, 188f, 0.82f, 0.52f, parchmentBright, displayFont)
        drawCenteredFit("HP ${engine.heroHealth}/${engine.heroMaxHealth}", 133f, 632f, 138f, 0.68f, 0.48f, parchmentBright)
        drawCenteredFit("HP ${engine.enemyHealth}/${engine.enemyMaxHealth}", 347f, 632f, 150f, 0.68f, 0.48f, parchmentBright)
        drawCenteredFit("GOLD ${engine.gold}", 240f, 654f, 120f, 0.70f, 0.48f, gold)

        // Mana is carried by the spell button to avoid a tiny, repeated HUD label.
        if (engine.selectedWord.isEmpty() && overlay == Overlay.NONE) {
            drawCenteredFit("BUILD YOUR WORD", 240f, 555f, 280f, 0.78f, 0.60f, ink)
        }
        drawCenteredFit(statusLine(), 240f, 145f, 326f, 0.72f, 0.42f, statusColor)
        if (overlay == Overlay.VICTORY) {
            drawCenteredFit("VICTORY!", 240f, 478f, 360f, 1.65f, 1.20f, ink, displayFont)
            drawCenteredFit("$defeatedEnemy defeated", 240f, 445f, 350f, 0.88f, 0.58f, ink)
            drawCenteredFit("REWARDS: +${lastRewardGold} GOLD  •  +${lastRewardXp} XP", 240f, 425f, 350f, 0.70f, 0.50f, ink)
            if (lastLevelUps > 0) drawCenteredFit("LEVEL UP!  NOW LEVEL ${engine.level}", 240f, 402f, 350f, 0.76f, 0.52f, ink)
        } else if (overlay == Overlay.DEFEAT) {
            drawCenteredFit("THE JOURNEY ENDS", 240f, 478f, 360f, 1.36f, 0.94f, ink, displayFont)
            drawCenteredFit("Pogo has fallen. Your discoveries remain.", 240f, 445f, 350f, 0.74f, 0.50f, ink)
            drawCenteredFit("BEST WAVE ${progress.bestWave}  •  SCORE ${progress.bestScore}", 240f, 423f, 350f, 0.68f, 0.48f, ink)
        }
        batch.end()
    }

    private var lastRewardGold = 0
    private var lastRewardXp = 0
    private var lastLevelUps = 0

    private fun buildControls() {
        repeat(BattleEngine.TILE_COUNT) { index ->
            val x = BoardTileLayout.tileX(index)
            val y = BoardTileLayout.tileY(index)
            val button = TextButton(engine.tiles[index].toString(), theme.tileStyle).apply {
                pad(0f)
                label.setAlignment(Align.center)
                GameFonts.fitLabel(label, BoardTileLayout.TILE_WIDTH - 14f, 1.24f)
                setOrigin(Align.center)
                setBounds(x, y, BoardTileLayout.TILE_WIDTH, BoardTileLayout.TILE_HEIGHT)
            }
            tileButtons.add(button)
            uiRoot.addActor(button)
        }

        // Explicit bounds keep the attack control from being stretched by a
        // spanning table cell when the viewport grows or shrinks.
        attackButton = button(
            "ATTACK", theme.attackIdleStyle,
            BattleSceneLayout.ATTACK_X, BattleSceneLayout.ATTACK_Y,
            BattleSceneLayout.ATTACK_WIDTH, BattleSceneLayout.ATTACK_HEIGHT,
            parent = actionBar
        ) {
            if (engine.canSubmitWord) showResult(engine.submitWord())
        }
        spellButton = button(
            "SPELL 40", theme.spellButtonStyle,
            BattleSceneLayout.SPELL_X, BattleSceneLayout.LOWER_ROW_Y,
            BattleSceneLayout.SPELL_WIDTH, BattleSceneLayout.LOWER_ROW_HEIGHT,
            parent = actionBar
        ) {
            showResult(engine.castSpell())
        }
        potionButton = button(
            "TONIC", theme.dangerButtonStyle,
            BattleSceneLayout.POTION_X, BattleSceneLayout.LOWER_ROW_Y,
            BattleSceneLayout.POTION_WIDTH, BattleSceneLayout.LOWER_ROW_HEIGHT,
            parent = actionBar
        ) {
            showResult(engine.usePotion())
        }
        menuButton = button(
            "MENU", theme.utilityButtonStyle,
            BattleSceneLayout.MENU_X, BattleSceneLayout.LOWER_ROW_Y,
            BattleSceneLayout.MENU_WIDTH, BattleSceneLayout.LOWER_ROW_HEIGHT,
            parent = actionBar
        ) {
            progress.saveCheckpoint(engine)
            onMenu()
        }

        actionBar.setBounds(
            BattleSceneLayout.ACTION_BAR_X, BattleSceneLayout.ACTION_BAR_Y,
            BattleSceneLayout.ACTION_BAR_WIDTH, BattleSceneLayout.ACTION_BAR_HEIGHT
        )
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
            GameFonts.fitLabel(label, width - 18f, 1.10f)
            setBounds(x, y, width, height)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    audio.uiClick()
                    action()
                }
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
                if (!selected) GameFonts.fitLabel(actor.label, BoardTileLayout.TILE_WIDTH - 16f, 1.16f)
                actor.style = if (selected) theme.selectedTileStyle else theme.tileStyle
                lastTileLetters[index] = letter
                lastTileSelected[index] = selected
            }
            // Keep the empty selected tile visible and tappable so it can be removed.
            actor.isVisible = active && index !in tileReturnFlights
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
                audio.undoTile()
                // The tapped tile and every later pick are returned to the board.
                val trayStart = WordTrayLayout.startX(previousPicks.size)
                previousPicks.drop(pickedOrder).forEachIndexed { offset, removedIndex ->
                    val order = pickedOrder + offset
                    tileFlights.remove(removedIndex)
                    tileReturnFlights[removedIndex] = TileReturnFlight(
                        elapsed,
                        trayStart + order * (WordTrayLayout.SLOT_WIDTH + WordTrayLayout.SLOT_GAP) +
                            WordTrayLayout.SLOT_WIDTH / 2f,
                        WordTrayLayout.CENTER_Y
                    )
                }
                status = "THAT TILE AND ALL LATER PICKS RETURNED."
            } else {
                audio.selectTile()
                tileReturnFlights.remove(index)
                tileFlights[index] = elapsed
                status = "TAP A PICKED TILE TO UNDO IT AND LATER PICKS."
            }
            statusColor = muted
        }
    }

    private fun showResult(result: WordResult) {
        tileFlights.clear()
        tileReturnFlights.clear()
        when (result.kind) {
            WordResultKind.TOO_SHORT -> {
                audio.error()
                status = "A WORD NEEDS AT LEAST THREE LETTERS."
                statusColor = red
            }
            WordResultKind.NOT_A_WORD -> {
                audio.error()
                status = "${result.word} IS NOT IN THE WORD LIBRARY."
                statusColor = red
            }
            WordResultKind.ALREADY_USED -> {
                audio.error()
                status = "THAT WORD HAS ALREADY BEEN USED IN THIS FIGHT."
                statusColor = red
            }
            WordResultKind.NO_RESOURCE -> {
                audio.error()
                status = "YOU NEED MORE MANA OR A TONIC."
                statusColor = red
            }
            WordResultKind.ATTACK -> {
                audio.attack()
                status = "${result.word} DEALS ${result.damage} DAMAGE."
                statusColor = green
                // A word hit damages both sides: the enemy reacts to the
                // player's word, then Pogo reacts to the counterattack.
                attackPulse = 0.32f
                hitFlash = if (result.enemyDamage > 0) 0.28f else 0f
                screenShake = 0.18f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.SPELL -> {
                audio.spell()
                spellPulse = 0.58f
                status = "ARCANE BURST DEALS ${result.damage} DAMAGE."
                statusColor = spellStatus
                attackPulse = 0f
                hitFlash = if (result.enemyDamage > 0) 0.28f else 0f
                screenShake = 0.24f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.POTION -> {
                audio.heal()
                status = "TONIC RESTORES ${result.healing} HEALTH."
                statusColor = green
                hitFlash = if (result.enemyDamage > 0) 0.32f else 0f
                screenShake = if (result.enemyDamage > 0) 0.12f else 0f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.VICTORY -> {
                audio.victory()
                defeatedEnemy = result.enemyName
                lastRewardGold = result.rewardGold
                lastRewardXp = result.rewardXp
                lastLevelUps = result.levelUps
                status = "${result.enemyName.uppercase(Locale.ROOT)} DEFEATED!"
                statusColor = green
                attackPulse = 0.6f
                screenShake = 0.28f
                progress.saveCheckpoint(engine)
                overlay = Overlay.VICTORY
                lastOverlayActive = null
            }
            WordResultKind.DEFEAT -> {
                audio.defeat()
                status = "POGO HAS FALLEN."
                statusColor = red
                hitFlash = 0.6f
                screenShake = 0.28f
                progress.finishRun(engine)
                overlay = Overlay.DEFEAT
                lastOverlayActive = null
            }
        }
    }

    private fun drawSelectionFlights() {
        if (overlay != Overlay.NONE ||
            (engine.selectedIndices.isEmpty() && tileReturnFlights.isEmpty())
        ) return
        val selected = engine.selectedIndices
        val slotWidth = WordTrayLayout.SLOT_WIDTH
        val slotHeight = WordTrayLayout.SLOT_HEIGHT
        val slotGap = WordTrayLayout.SLOT_GAP
        val trayStart = WordTrayLayout.startX(selected.size)
        val trayY = WordTrayLayout.CENTER_Y

        // Both the settled word and flying letters use the same Kenney button
        // texture as the board. No procedural rounded rectangles are mixed in.
        batch.begin()
        selected.forEachIndexed { order, index ->
            val sourceX = BoardTileLayout.tileX(index) + BoardTileLayout.TILE_WIDTH / 2f
            val sourceY = BoardTileLayout.tileY(index) + BoardTileLayout.TILE_HEIGHT / 2f
            val targetX = trayStart + order * (slotWidth + slotGap) + slotWidth / 2f
            val start = tileFlights[index] ?: (elapsed - 0.5f)
            val t = ((elapsed - start) / 0.34f).coerceIn(0f, 1f)
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            val arc = sin(t * PI).toFloat() * 38f
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (trayY - sourceY) * eased + arc

            theme.drawWordTile(
                batch, targetX - slotWidth / 2f, trayY - slotHeight / 2f,
                slotWidth, slotHeight, selected = false
            )
            if (t < 1f) {
                // Interpolate a single side length so a flying tile never
                // squashes or stretches as it settles into the word tray.
                val drawSize = BoardTileLayout.TILE_SIZE +
                    (slotWidth - BoardTileLayout.TILE_SIZE) * eased
                theme.drawWordTile(
                    batch, drawX - drawSize / 2f, drawY - drawSize / 2f,
                    drawSize, drawSize, selected = false
                )
            }

            val letter = engine.tiles[index].toString()
            if (t < 1f) {
                drawCenteredFit(
                    letter, drawX, drawY + 3f,
                    BoardTileLayout.TILE_WIDTH * (1f - 0.64f * eased) * 0.82f,
                    1.0f - 0.28f * eased, 0.55f, letterInk
                )
            } else {
                drawCenteredFit(letter, targetX, trayY + 3f, slotWidth - 7f, 0.88f, 0.62f, letterInk)
            }
        }

        // Undo returns the tapped letter and every later pick to their exact
        // board cells. Destination actors stay hidden until the flight lands.
        val returnIterator = tileReturnFlights.entries.iterator()
        while (returnIterator.hasNext()) {
            val (index, flight) = returnIterator.next()
            val t = ((elapsed - flight.startedAt) / 0.24f).coerceIn(0f, 1f)
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            val targetX = BoardTileLayout.tileX(index) + BoardTileLayout.TILE_SIZE / 2f
            val targetY = BoardTileLayout.tileY(index) + BoardTileLayout.TILE_SIZE / 2f
            val drawX = flight.sourceX + (targetX - flight.sourceX) * eased
            val drawY = flight.sourceY + (targetY - flight.sourceY) * eased - sin(t * PI).toFloat() * 13f
            val drawSize = WordTrayLayout.SLOT_WIDTH +
                (BoardTileLayout.TILE_SIZE - WordTrayLayout.SLOT_WIDTH) * eased
            theme.drawWordTile(batch, drawX - drawSize / 2f, drawY - drawSize / 2f,
                drawSize, drawSize, selected = false)
            drawCenteredFit(engine.tiles[index].toString(), drawX, drawY + 3f,
                drawSize - 8f, 0.92f, 0.45f, letterInk)
            if (t >= 1f) returnIterator.remove()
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

    private fun drawAtFit(
        text: String, x: Float, y: Float, maxWidth: Float, preferredScale: Float,
        @Suppress("UNUSED_PARAMETER") minScale: Float,
        color: Color, typeface: BitmapFont = font
    ) {
        var scale = preferredScale
        typeface.color = color
        GameFonts.applyScale(typeface, scale)
        layout.setText(typeface, text)
        if (layout.width > maxWidth && layout.width > 0f) {
            // Fit always wins over a preferred minimum: never let long copy overflow.
            scale = (scale * maxWidth / layout.width).coerceAtLeast(0.01f)
            GameFonts.applyScale(typeface, scale)
            layout.setText(typeface, text)
        }
        typeface.draw(batch, text, x, y)
    }

    private fun drawCenteredFit(
        text: String, cx: Float, y: Float, maxWidth: Float, preferredScale: Float,
        @Suppress("UNUSED_PARAMETER") minScale: Float,
        color: Color, typeface: BitmapFont = font
    ) {
        var scale = preferredScale
        typeface.color = color
        GameFonts.applyScale(typeface, scale)
        layout.setText(typeface, text)
        if (layout.width > maxWidth && layout.width > 0f) {
            scale = (scale * maxWidth / layout.width).coerceAtLeast(0.01f)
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
        audio.back()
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

        // Board cells and the assembled tray both expose undo targets.
        // A selected cell maps back to its original engine index, allowing
        // chooseTile() to undo that pick and every later pick.
        val boardIndex = BoardTileLayout.hitTest(localX, localY)
        if (boardIndex != null) {
            chooseTile(boardIndex)
            return true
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
        font.dispose()
        displayFont.dispose()
        if (Gdx.input.inputProcessor === input) Gdx.input.inputProcessor = null
    }
}
