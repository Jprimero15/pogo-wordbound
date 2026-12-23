package com.pogo.wordbound.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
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
import com.pogo.wordbound.ui.BattleSceneLayout
import com.pogo.wordbound.ui.BoardTileLayout
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.GameUiTheme
import com.pogo.wordbound.ui.SharedGameFonts
import com.pogo.wordbound.ui.WordTrayLayout
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** Entire battle presentation. All rules live in BattleEngine; this class only renders and routes input. */
class BattleScreen(
    private val engine: BattleEngine,
    private val progress: GameProgress,
    private val onMenu: () -> Unit,
    private val onNewAdventure: () -> Unit,
    private val art: PixorGameArt,
    private val audio: GameAudioSfx,
    fonts: SharedGameFonts,
    private val theme: GameUiTheme,
    private val batch: SpriteBatch
) : ScreenAdapter(), InputProcessor {
    private enum class Overlay { NONE, VICTORY, DEFEAT, PAUSE }

    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera)
    private val font = fonts.regular
    private val displayFont = fonts.bold
    private val compositionMatrix = Matrix4()
    private val stage = Stage(viewport, batch)
    private val uiRoot = Group()
    private val actionBar = Group()
    private val input = InputMultiplexer(this, stage)
    private val touchPoint = Vector2()
    private var offsetX = 0f
    private var offsetY = 0f

    private val tileButtons = ArrayList<TextButton>(BattleEngine.TILE_COUNT)
    private lateinit var attackButton: TextButton
    private lateinit var attackIcon: Image
    private lateinit var clearButton: TextButton
    private lateinit var clearIcon: Image
    private lateinit var pauseButton: TextButton
    private lateinit var continueButton: TextButton
    private lateinit var pauseResumeButton: TextButton
    private lateinit var retryButton: TextButton
    private lateinit var overlayMenuButton: TextButton

    private val forest = Color(0.03f, 0.06f, 0.07f, 1f)
    private val parchmentBright = Color(1.00f, 0.97f, 0.88f, 1f)
    private val pureWhite = Color(1f, 1f, 1f, 1f)
    private val gold = Color(1.00f, 0.82f, 0.36f, 1f)
    private val goldBright = Color(1.00f, 0.92f, 0.56f, 1f)
    private val green = Color(0.54f, 0.98f, 0.62f, 1f)
    private val red = Color(1.00f, 0.50f, 0.44f, 1f)
    private val letterInk = Color(0.16f, 0.09f, 0.03f, 1f)
    private val textShadow = Color(0.03f, 0.015f, 0.008f, 0.82f)
    private val lightShadow = Color(0.05f, 0.03f, 0.01f, 0.25f)

    private var overlay = Overlay.NONE
    private var elapsed = 0f
    private var status = "TAP LETTERS TO BUILD A WORD"
    private var statusColor = parchmentBright
    private var lastOverlayActive: Boolean? = null
    private var lastAttackReady: Boolean? = null
    private var overlayElapsed = 0f
    private var shownHeroHealth = engine.heroHealth.toFloat()
    private var shownEnemyHealth = engine.enemyHealth.toFloat()
    private lateinit var pauseSoundButton: TextButton
    private lateinit var pauseHapticsButton: TextButton
    private val lastTileLetters = CharArray(BattleEngine.TILE_COUNT) { '#' }
    private val lastTileSelected = BooleanArray(BattleEngine.TILE_COUNT)
    private val lastTilePressed = BooleanArray(BattleEngine.TILE_COUNT)
    private val pressedTilesByPointer = HashMap<Int, Int>()

    private data class TileReturnFlight(val startedAt: Float, val sourceX: Float, val sourceY: Float)
    private data class FloatingDamage(
        val text: String, val x: Float, val y: Float, val startedAt: Float, val color: Color
    )
    private val tileFlights = HashMap<Int, Float>()
    private val tileReturnFlights = HashMap<Int, TileReturnFlight>()
    private val tileRefillStarts = HashMap<Int, Float>()
    private val floatingDamage = ArrayList<FloatingDamage>()

    // Independent combat animation timelines so Pogo lunges cleanly before enemy retaliates.
    private var attackElapsed = -1f
    private var heroHitDelay = -1f
    private var heroHitElapsed = -1f
    private val attackDuration = 0.36f
    private val heroHitDuration = 0.36f
    private var screenShake = 0f
    private var terminalAnimation: Overlay? = null
    private var terminalElapsed = 0f
    private var heroDeathProgress = 0f
    private var enemyDeathProgress = 0f
    private val deathDuration = 0.42f
    private var defeatedEnemy = ""
    private var lastRewardGold = 0
    private var lastRewardXp = 0
    private var lastLevelUps = 0

    init {
        viewport.update(Gdx.graphics.width.coerceAtLeast(1), Gdx.graphics.height.coerceAtLeast(1), true)
        stage.addActor(uiRoot)
        updateCompositionLayout()
        GameFonts.applyScale(font, 1f)
        GameFonts.applyScale(displayFont, 1f)
        buildControls()
    }

    override fun show() {
        Gdx.input.setCatchKey(Input.Keys.BACK, true)
        Gdx.input.inputProcessor = input
    }

    override fun render(delta: Float) {
        val frame = delta.coerceIn(0f, 0.05f)
        if (overlay != Overlay.PAUSE) {
            elapsed += frame
            if (overlay != Overlay.NONE) overlayElapsed += frame
            shownHeroHealth += (engine.heroHealth - shownHeroHealth) *
                (1f - kotlin.math.exp(-12f * frame))
            shownEnemyHealth += (engine.enemyHealth - shownEnemyHealth) *
                (1f - kotlin.math.exp(-12f * frame))
            screenShake = (screenShake - frame).coerceAtLeast(0f)

            if (attackElapsed >= 0f) {
                attackElapsed += frame
                if (attackElapsed >= attackDuration) attackElapsed = -1f
            }
            if (heroHitDelay > 0f) {
                heroHitDelay -= frame
                if (heroHitDelay <= 0f) {
                    heroHitDelay = -1f
                    heroHitElapsed = 0f
                    screenShake = maxOf(screenShake, 0.16f)
                }
            }
            if (heroHitElapsed >= 0f) {
                heroHitElapsed += frame
                if (heroHitElapsed >= heroHitDuration) heroHitElapsed = -1f
            }

            terminalAnimation?.let { terminal ->
                terminalElapsed += frame
                when (terminal) {
                    Overlay.VICTORY -> {
                        enemyDeathProgress = ((terminalElapsed - attackDuration) / deathDuration)
                            .coerceIn(0f, 1f)
                        if (terminalElapsed >= attackDuration + deathDuration) {
                            overlay = Overlay.VICTORY
                            terminalAnimation = null
                            overlayElapsed = 0f
                            lastOverlayActive = null
                        }
                    }
                    Overlay.DEFEAT -> {
                        val deathStart = attackDuration + heroHitDuration
                        heroDeathProgress = ((terminalElapsed - deathStart) / deathDuration)
                            .coerceIn(0f, 1f)
                        if (terminalElapsed >= deathStart + deathDuration) {
                            overlay = Overlay.DEFEAT
                            terminalAnimation = null
                            overlayElapsed = 0f
                            lastOverlayActive = null
                        }
                    }
                    else -> Unit
                }
            }
        } else {
            overlayElapsed += frame
        }

        Gdx.gl.glClearColor(forest.r, forest.g, forest.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        viewport.apply()

        batch.projectionMatrix = compositionProjection()

        val attackProg = if (attackElapsed >= 0f) (attackElapsed / attackDuration).coerceIn(0f, 1f) else 0f
        val heroHitProg = if (heroHitElapsed >= 0f) (heroHitElapsed / heroHitDuration).coerceIn(0f, 1f) else 0f

        batch.begin()
        drawWorld(attackProg, heroHitProg)
        drawArtPanels()
        drawHud()
        drawFloatingDamage()
        batch.end()
        stage.act(frame)
        syncControls()
        stage.draw()
        batch.projectionMatrix = compositionProjection()
        drawSelectionFlights()
    }

    private fun drawWorld(attackProg: Float, heroHitProg: Float) {
        art.drawBattleCharacters(
            batch, elapsed, engine.wave, engine.enemySpriteKey,
            attackProg, heroHitProg, engine.enemy.isBoss, screenShake, offsetX, offsetY,
            heroDeathProgress, enemyDeathProgress
        )
        art.drawBattleEffects(batch, attackProg, heroHitProg)
    }

    private fun topHudLift(): Float = (offsetY * 0.72f).coerceAtLeast(0f)

    private fun drawArtPanels() {
        val topLift = topHudLift()
        // Top HUD nameplates, HP bars, portraits (drawn so portraits overlap banner edges cleanly)
        theme.drawHeroNameplate(
            batch,
            BattleSceneLayout.HERO_NAMEPLATE_X, BattleSceneLayout.HERO_NAMEPLATE_Y + topLift,
            BattleSceneLayout.HERO_NAMEPLATE_WIDTH, BattleSceneLayout.HERO_NAMEPLATE_HEIGHT
        )
        theme.drawEnemyNameplate(
            batch,
            BattleSceneLayout.ENEMY_NAMEPLATE_X, BattleSceneLayout.ENEMY_NAMEPLATE_Y + topLift,
            BattleSceneLayout.ENEMY_NAMEPLATE_WIDTH, BattleSceneLayout.ENEMY_NAMEPLATE_HEIGHT
        )
        val heroRatio = shownHeroHealth / engine.heroMaxHealth.coerceAtLeast(1)
        val enemyRatio = shownEnemyHealth / engine.enemyMaxHealth.coerceAtLeast(1)
        theme.drawHealthBar(
            batch,
            BattleSceneLayout.HERO_HP_X, BattleSceneLayout.HERO_HP_Y + topLift,
            BattleSceneLayout.HERO_HP_WIDTH, BattleSceneLayout.HERO_HP_HEIGHT,
            heroRatio, enemy = false
        )
        theme.drawHealthBar(
            batch,
            BattleSceneLayout.ENEMY_HP_X, BattleSceneLayout.ENEMY_HP_Y + topLift,
            BattleSceneLayout.ENEMY_HP_WIDTH, BattleSceneLayout.ENEMY_HP_HEIGHT,
            enemyRatio, enemy = true
        )
        batch.draw(
            art.pogoPortrait,
            BattleSceneLayout.HERO_PORTRAIT_X, BattleSceneLayout.HERO_PORTRAIT_Y + topLift,
            BattleSceneLayout.HERO_PORTRAIT_SIZE, BattleSceneLayout.HERO_PORTRAIT_SIZE
        )
        batch.draw(
            art.enemyPortrait(engine.enemySpriteKey),
            BattleSceneLayout.ENEMY_PORTRAIT_X, BattleSceneLayout.ENEMY_PORTRAIT_Y + topLift,
            BattleSceneLayout.ENEMY_PORTRAIT_SIZE, BattleSceneLayout.ENEMY_PORTRAIT_SIZE
        )
        theme.drawChapterBadge(
            batch,
            BattleSceneLayout.HEADER_PANEL_X, BattleSceneLayout.HEADER_PANEL_Y + topLift,
            BattleSceneLayout.HEADER_PANEL_WIDTH, BattleSceneLayout.HEADER_PANEL_HEIGHT
        )
        theme.drawWaveScorePill(
            batch,
            BattleSceneLayout.WAVE_PILL_X, BattleSceneLayout.WAVE_PILL_Y + topLift,
            BattleSceneLayout.WAVE_PILL_WIDTH, BattleSceneLayout.WAVE_PILL_HEIGHT
        )

        if (overlay == Overlay.NONE) {
            theme.drawWordTrayBar(
                batch,
                BattleSceneLayout.WORD_TRAY_PANEL_X, BattleSceneLayout.WORD_TRAY_PANEL_Y,
                BattleSceneLayout.WORD_TRAY_PANEL_WIDTH, BattleSceneLayout.WORD_TRAY_PANEL_HEIGHT
            )
            theme.drawOrnateBoardFrame(
                batch,
                BattleSceneLayout.BOARD_PANEL_X, BattleSceneLayout.BOARD_PANEL_Y,
                BattleSceneLayout.BOARD_PANEL_WIDTH, BattleSceneLayout.BOARD_PANEL_HEIGHT
            )
            theme.drawBoardTileShadows(batch)

            // Radiant golden energy streak behind status when word is ready
            if (engine.canSubmitWord) {
                val pulse = 0.72f + sin(elapsed * 6f).toFloat() * 0.22f
                theme.drawWordGlowStreak(batch, 30f, 88f, 420f, 58f, pulse)
                theme.drawAttackGlow(
                    batch,
                    BattleSceneLayout.ACTION_BAR_X + BattleSceneLayout.ATTACK_X - 18f,
                    BattleSceneLayout.ACTION_BAR_Y + BattleSceneLayout.ATTACK_Y - 14f,
                    BattleSceneLayout.ATTACK_WIDTH + 36f,
                    BattleSceneLayout.ATTACK_HEIGHT + 28f,
                    pulse * 0.90f
                )
            }

            // Bottom-right Words counter badge
            theme.drawWordsCounterPanel(
                batch,
                BattleSceneLayout.WORDS_PANEL_X, BattleSceneLayout.WORDS_PANEL_Y,
                BattleSceneLayout.WORDS_PANEL_WIDTH, BattleSceneLayout.WORDS_PANEL_HEIGHT
            )
        } else {
            val progress = (overlayElapsed / 0.20f).coerceIn(0f, 1f)
            theme.drawOverlayDimmer(
                batch, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT,
                0.68f * progress
            )
            val scale = 0.94f + progress * 0.06f
            val width = 396f * scale
            val height = 248f * scale
            theme.drawModalPanel(
                batch, 240f - width / 2f, 414f - height / 2f, width, height, progress
            )
        }
    }

    private fun drawHud() {
        val topLift = topHudLift()
        // Top HUD text — mathematically vertically centered inside each badge/bar
        GameFonts.drawMidlineCentered(
            batch, displayFont, "POGO",
            BattleSceneLayout.HERO_NAMEPLATE_X + BattleSceneLayout.HERO_NAMEPLATE_WIDTH / 2f + 2f,
            BattleSceneLayout.HERO_NAMEPLATE_Y + topLift + BattleSceneLayout.HERO_NAMEPLATE_HEIGHT / 2f,
            BattleSceneLayout.HERO_NAMEPLATE_WIDTH - 16f, 1.04f, pureWhite, textShadow
        )
        GameFonts.drawMidlineCentered(
            batch, displayFont, engine.enemy.name.uppercase(Locale.ROOT),
            BattleSceneLayout.ENEMY_NAMEPLATE_X + BattleSceneLayout.ENEMY_NAMEPLATE_WIDTH / 2f - 2f,
            BattleSceneLayout.ENEMY_NAMEPLATE_Y + topLift + BattleSceneLayout.ENEMY_NAMEPLATE_HEIGHT / 2f,
            BattleSceneLayout.ENEMY_NAMEPLATE_WIDTH - 14f, 0.88f, pureWhite, textShadow
        )
        GameFonts.drawMidlineCentered(
            batch, displayFont, "${shownHeroHealth.toInt().coerceAtLeast(0)} / ${engine.heroMaxHealth}",
            BattleSceneLayout.HERO_HP_X + BattleSceneLayout.HERO_HP_WIDTH / 2f + 2f,
            BattleSceneLayout.HERO_HP_Y + topLift + BattleSceneLayout.HERO_HP_HEIGHT / 2f,
            BattleSceneLayout.HERO_HP_WIDTH - 14f, 0.82f, pureWhite, textShadow
        )
        GameFonts.drawMidlineCentered(
            batch, displayFont, "${shownEnemyHealth.toInt().coerceAtLeast(0)} / ${engine.enemyMaxHealth}",
            BattleSceneLayout.ENEMY_HP_X + BattleSceneLayout.ENEMY_HP_WIDTH / 2f - 2f,
            BattleSceneLayout.ENEMY_HP_Y + topLift + BattleSceneLayout.ENEMY_HP_HEIGHT / 2f,
            BattleSceneLayout.ENEMY_HP_WIDTH - 14f, 0.82f, pureWhite, textShadow
        )

        val headerCx = BattleSceneLayout.HEADER_PANEL_X + BattleSceneLayout.HEADER_PANEL_WIDTH / 2f
        GameFonts.drawMidlineCentered(
            batch, displayFont, "Chapter ${engine.currentChapter}-${engine.waveInChapter}",
            headerCx, BattleSceneLayout.HEADER_PANEL_Y + topLift + 33f,
            BattleSceneLayout.HEADER_PANEL_WIDTH - 16f, 0.88f, goldBright, textShadow
        )
        GameFonts.drawMidlineCentered(
            batch, font, chapterName(engine.wave),
            headerCx, BattleSceneLayout.HEADER_PANEL_Y + topLift + 15f,
            BattleSceneLayout.HEADER_PANEL_WIDTH - 16f, 0.64f, parchmentBright, textShadow
        )

        val waveCx = BattleSceneLayout.WAVE_PILL_X + BattleSceneLayout.WAVE_PILL_WIDTH / 2f
        GameFonts.drawMidlineCentered(
            batch, displayFont, "Wave ${engine.waveInChapter} / ${BattleEngine.WAVES_PER_CHAPTER}",
            waveCx, BattleSceneLayout.WAVE_PILL_Y + topLift + 30f,
            BattleSceneLayout.WAVE_PILL_WIDTH - 12f, 0.72f, pureWhite, textShadow
        )
        GameFonts.drawMidlineCentered(
            batch, font, "S ${engine.score}  •  G ${engine.gold}",
            waveCx, BattleSceneLayout.WAVE_PILL_Y + topLift + 14f,
            BattleSceneLayout.WAVE_PILL_WIDTH - 10f, 0.58f, gold, textShadow
        )

        if (overlay == Overlay.NONE) {
            if (engine.selectedWord.isEmpty()) {
                GameFonts.drawMidlineCentered(
                    batch, displayFont, "BUILD YOUR WORD",
                    240f, WordTrayLayout.CENTER_Y, 310f, 0.90f, gold, textShadow
                )
            }

            // Status backing keeps gameplay feedback legible over busy ruins artwork.
            theme.drawStatusBacking(
                batch, BattleSceneLayout.STATUS_PANEL_X, BattleSceneLayout.STATUS_PANEL_Y,
                BattleSceneLayout.STATUS_PANEL_WIDTH, BattleSceneLayout.STATUS_PANEL_HEIGHT
            )
            // Status / valid word glow readout below board
            val statusText = statusLine()
            val statusCol = statusDisplayColor()
            GameFonts.drawMidlineCentered(
                batch, displayFont, statusText,
                240f, BattleSceneLayout.STATUS_PANEL_Y + BattleSceneLayout.STATUS_PANEL_HEIGHT / 2f,
                BattleSceneLayout.STATUS_PANEL_WIDTH - 12f,
                if (engine.canSubmitWord) 1.06f else 0.82f,
                statusCol, textShadow, 1.5f
            )

            // Words counter badge text
            val wordsCx = BattleSceneLayout.WORDS_PANEL_X + BattleSceneLayout.WORDS_PANEL_WIDTH / 2f
            GameFonts.drawMidlineCentered(
                batch, font, "WORDS",
                wordsCx, BattleSceneLayout.WORDS_PANEL_Y + 45f,
                BattleSceneLayout.WORDS_PANEL_WIDTH - 14f, 0.72f, parchmentBright, textShadow
            )
            GameFonts.drawMidlineCentered(
                batch, displayFont, "${engine.wordsPlayed}",
                wordsCx, BattleSceneLayout.WORDS_PANEL_Y + 22f,
                BattleSceneLayout.WORDS_PANEL_WIDTH - 14f, 1.28f, goldBright, textShadow
            )
        } else if (overlay == Overlay.VICTORY) {
            GameFonts.drawMidlineCentered(
                batch, displayFont, "VICTORY!",
                240f, 486f, 340f, 1.72f, goldBright, textShadow
            )
            GameFonts.drawMidlineCentered(
                batch, font, "$defeatedEnemy defeated",
                240f, 448f, 340f, 0.98f, parchmentBright, textShadow
            )
            GameFonts.drawMidlineCentered(
                batch, displayFont, "REWARDS: +$lastRewardGold GOLD  •  +$lastRewardXp XP",
                240f, 421f, 340f, 0.82f, gold, textShadow
            )
            if (lastLevelUps > 0) {
                GameFonts.drawMidlineCentered(
                    batch, displayFont, "LEVEL UP! NOW LV ${engine.level}",
                    240f, 397f, 340f, 0.86f, green, textShadow
                )
            }
        } else if (overlay == Overlay.PAUSE) {
            GameFonts.drawMidlineCentered(
                batch, displayFont, "PAUSED",
                240f, 486f, 340f, 1.72f, goldBright, textShadow
            )
            GameFonts.drawMidlineCentered(
                batch, font, "Your journey is safely paused.",
                240f, 448f, 340f, 0.90f, parchmentBright, textShadow
            )
        } else if (overlay == Overlay.DEFEAT) {
            GameFonts.drawMidlineCentered(
                batch, displayFont, "THE JOURNEY ENDS",
                240f, 486f, 340f, 1.32f, goldBright, textShadow
            )
            GameFonts.drawMidlineCentered(
                batch, font, "Pogo has fallen. Your discoveries remain.",
                240f, 446f, 340f, 0.86f, parchmentBright, textShadow
            )
            GameFonts.drawMidlineCentered(
                batch, displayFont, "BEST WAVE ${progress.bestWave}  •  SCORE ${progress.bestScore}",
                240f, 418f, 340f, 0.84f, gold, textShadow
            )
        }
    }

    private fun buildControls() {
        repeat(BattleEngine.TILE_COUNT) { index ->
            val x = BoardTileLayout.tileX(index)
            val y = BoardTileLayout.tileY(index)
            val button = TextButton(engine.tiles[index].toString(), theme.tileStyle).apply {
                pad(0f)
                padBottom(4f)
                label.setAlignment(Align.center)
                GameFonts.fitLabel(label, BoardTileLayout.LABEL_MAX_WIDTH, BoardTileLayout.LABEL_SCALE)
                setOrigin(Align.center)
                setBounds(x, y, BoardTileLayout.TILE_WIDTH, BoardTileLayout.TILE_HEIGHT)
            }
            tileButtons.add(button)
            uiRoot.addActor(button)
        }

        // Circular Pause/Menu button on the left stone ruin wall
        val pauseTouchSize = maxOf(
            BattleSceneLayout.PAUSE_SIZE,
            48f * Gdx.graphics.density * viewport.worldWidth / viewport.screenWidth.coerceAtLeast(1)
        )
        pauseButton = button(
            "", theme.pauseButtonStyle,
            BattleSceneLayout.PAUSE_X, BattleSceneLayout.PAUSE_Y,
            pauseTouchSize, pauseTouchSize
        ) {
            progress.saveCheckpoint(engine)
            overlay = Overlay.PAUSE
            overlayElapsed = 0f
            pressedTilesByPointer.clear()
            lastOverlayActive = null
        }

        // Bottom-left CLEAR button (returns selected tiles cleanly)
        clearButton = button(
            "CLEAR", theme.secondaryButtonStyle,
            BattleSceneLayout.CLEAR_X, BattleSceneLayout.CLEAR_Y,
            BattleSceneLayout.CLEAR_WIDTH, BattleSceneLayout.CLEAR_HEIGHT,
            parent = actionBar,
            playClick = false
        ) {
            clearSelectedWord()
        }.apply {
            pad(20f, 0f, 0f, 0f)
            GameFonts.fitLabel(label, BattleSceneLayout.CLEAR_WIDTH - 14f, 0.82f)
        }
        clearIcon = Image(theme.refreshIconDrawable).apply {
            // Disabled touchable so tapping the icon always triggers CLEAR.
            touchable = Touchable.disabled
            setBounds(
                BattleSceneLayout.CLEAR_X + (BattleSceneLayout.CLEAR_WIDTH - 24f) / 2f,
                BattleSceneLayout.CLEAR_Y + 30f,
                24f, 24f
            )
        }
        actionBar.addActor(clearIcon)

        // Center ornate emerald ATTACK button with crossed swords icon
        attackButton = button(
            "ATTACK", theme.attackIdleStyle,
            BattleSceneLayout.ATTACK_X, BattleSceneLayout.ATTACK_Y,
            BattleSceneLayout.ATTACK_WIDTH, BattleSceneLayout.ATTACK_HEIGHT,
            parent = actionBar,
            playClick = false
        ) {
            if (engine.canSubmitWord) {
                submitSelectedWord()
            } else {
                audio.error()
            }
        }.apply {
            pad(0f, 44f, 0f, 12f)
            GameFonts.fitLabel(label, BattleSceneLayout.ATTACK_WIDTH - 88f, 1.48f)
        }
        attackIcon = Image(theme.swordIconDrawable).apply {
            // Bug fix: disable touch on sibling icon so taps always reach attackButton.
            touchable = Touchable.disabled
            setBounds(
                BattleSceneLayout.ATTACK_X + 38f,
                BattleSceneLayout.ATTACK_Y + (BattleSceneLayout.ATTACK_HEIGHT - 42f) / 2f,
                42f, 42f
            )
        }
        actionBar.addActor(attackIcon)

        actionBar.setBounds(
            BattleSceneLayout.ACTION_BAR_X, BattleSceneLayout.ACTION_BAR_Y,
            BattleSceneLayout.ACTION_BAR_WIDTH, BattleSceneLayout.ACTION_BAR_HEIGHT
        )
        uiRoot.addActor(actionBar)

        continueButton = button("CONTINUE", theme.primaryButtonStyle, 98f, 322f, 284f, 62f) {
            if (engine.advanceWave()) {
                progress.saveCheckpoint(engine)
                overlay = Overlay.NONE
                terminalAnimation = null
                terminalElapsed = 0f
                heroDeathProgress = 0f
                enemyDeathProgress = 0f
                attackElapsed = -1f
                heroHitDelay = -1f
                heroHitElapsed = -1f
                screenShake = 0f
                status = "THE NEXT FOE AWAITS!"
                statusColor = parchmentBright
                lastOverlayActive = null
            }
        }
        pauseResumeButton = button("RESUME", theme.primaryButtonStyle, 98f, 322f, 284f, 60f) {
            overlay = Overlay.NONE
            overlayElapsed = 0f
            lastOverlayActive = null
        }
        pauseSoundButton = button(
            if (audio.isMuted) "SOUND: OFF" else "SOUND: ON",
            theme.secondaryButtonStyle, 66f, 242f, 162f, 56f
        ) {
            audio.setMuted(!audio.isMuted)
            pauseSoundButton.setText(if (audio.isMuted) "SOUND: OFF" else "SOUND: ON")
        }
        pauseHapticsButton = button(
            if (audio.hapticsEnabled) "HAPTICS: ON" else "HAPTICS: OFF",
            theme.secondaryButtonStyle, 252f, 242f, 162f, 56f
        ) {
            audio.setHapticsEnabled(!audio.hapticsEnabled)
            pauseHapticsButton.setText(if (audio.hapticsEnabled) "HAPTICS: ON" else "HAPTICS: OFF")
        }
        retryButton = button("RETRY", theme.primaryButtonStyle, 66f, 322f, 162f, 60f) {
            onNewAdventure()
        }.apply {
            pad(0f, 28f, 0f, 6f)
            GameFonts.fitLabel(label, 118f, 1.10f)
        }
        val retryIcon = Image(theme.refreshIconDrawable).apply {
            touchable = Touchable.disabled
            setBounds(22f, 16f, 28f, 28f)
        }
        retryButton.addActor(retryIcon)
        overlayMenuButton = button("MAIN MENU", theme.secondaryButtonStyle, 252f, 322f, 162f, 60f) {
            if (!engine.isGameOver) progress.saveCheckpoint(engine)
            onMenu()
        }.apply {
            GameFonts.fitLabel(label, 140f, 0.98f)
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
        playClick: Boolean = true,
        action: () -> Unit
    ): TextButton {
        val actor = TextButton(text, style).apply {
            pad(0f)
            label.setAlignment(Align.center)
            if (text.isNotEmpty()) {
                GameFonts.fitLabel(label, width - 22f, if (text == "ATTACK") 1.48f else 1.08f)
            }
            setBounds(x, y, width, height)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (playClick) audio.uiClick()
                    action()
                }
            })
            if (text == "CONTINUE" || text == "RESUME" ||
                text.startsWith("SOUND:") || text.startsWith("HAPTICS:") ||
                text == "RETRY" || text == "MAIN MENU") isVisible = false
        }
        parent.addActor(actor)
        return actor
    }

    private fun clearSelectedWord() {
        if (overlay != Overlay.NONE || terminalAnimation != null || engine.selectedIndices.isEmpty()) return
        val previousPicks = engine.selectedIndices.toList()
        val trayStart = WordTrayLayout.startX(previousPicks.size)
        previousPicks.forEachIndexed { order, boardIndex ->
            tileFlights.remove(boardIndex)
            tileReturnFlights[boardIndex] = TileReturnFlight(
                elapsed,
                trayStart + order * (WordTrayLayout.SLOT_WIDTH + WordTrayLayout.SLOT_GAP) +
                    WordTrayLayout.SLOT_WIDTH / 2f,
                WordTrayLayout.CENTER_Y
            )
        }
        engine.clearSelection()
        audio.undoTile()
        status = "SELECTION CLEARED"
        statusColor = parchmentBright
    }

    private fun syncControls() {
        val active = overlay == Overlay.NONE && terminalAnimation == null
        tileButtons.forEachIndexed { index, actor ->
            val selected = engine.isSelected(index)
            val pressed = !selected && pressedTilesByPointer.values.any { it == index }
            val letter = engine.tiles[index]
            val pressedChanged = lastTilePressed[index] != pressed
            if (lastTileLetters[index] != letter || lastTileSelected[index] != selected || pressedChanged) {
                actor.setText(if (selected) "" else letter.toString())
                if (!selected) {
                    GameFonts.fitLabel(
                        actor.label, BoardTileLayout.LABEL_MAX_WIDTH, BoardTileLayout.LABEL_SCALE
                    )
                }
                actor.style = when {
                    selected -> theme.selectedTileStyle
                    pressed -> theme.pressedTileStyle
                    else -> theme.tileStyle
                }
                lastTileLetters[index] = letter
                lastTileSelected[index] = selected
                lastTilePressed[index] = pressed
            }
            actor.isVisible = active && index !in tileReturnFlights
            actor.isDisabled = !active
            val refillStart = tileRefillStarts[index]
            val refillProgress = if (refillStart == null) 1f
                else ((elapsed - refillStart) / 0.30f).coerceIn(0f, 1f)
            val refillEase = 1f - (1f - refillProgress) * (1f - refillProgress)
            val dropOffset = if (refillStart == null) 0f
                else (1f - refillEase) * 30f - sin(refillProgress * PI).toFloat() * 5f
            actor.y = BoardTileLayout.tileY(index) + dropOffset
            if (refillStart != null && refillProgress >= 1f) tileRefillStarts.remove(index)
            val pulse = if (selected) sin(elapsed * 7f + index) * 0.015f else 0f
            val newScale = 1f + pulse
            if (abs(actor.scaleX - newScale) > 0.0005f) actor.setScale(newScale)
        }
        if (lastOverlayActive != active) {
            listOf(attackButton, clearButton, pauseButton).forEach {
                it.isVisible = active
                it.isDisabled = !active
            }
            attackIcon.isVisible = active
            clearIcon.isVisible = active
            continueButton.isVisible = overlay == Overlay.VICTORY
            pauseResumeButton.isVisible = overlay == Overlay.PAUSE
            pauseSoundButton.isVisible = overlay == Overlay.PAUSE
            pauseHapticsButton.isVisible = overlay == Overlay.PAUSE
            retryButton.isVisible = overlay == Overlay.DEFEAT
            overlayMenuButton.isVisible = overlay == Overlay.DEFEAT || overlay == Overlay.PAUSE
            if (overlay == Overlay.PAUSE) {
                overlayMenuButton.setBounds(98f, 166f, 284f, 56f)
            } else {
                overlayMenuButton.setBounds(252f, 322f, 162f, 60f)
            }
            lastOverlayActive = active
            lastAttackReady = null
        }

        val attackReady = engine.canSubmitWord
        if (lastAttackReady != attackReady) {
            attackButton.style = if (attackReady) theme.attackReadyStyle else theme.attackIdleStyle
            attackButton.isDisabled = !active || !attackReady
            lastAttackReady = attackReady
        }
    }

    private fun chooseTile(index: Int) {
        if (overlay != Overlay.NONE || terminalAnimation != null) return
        val previousPicks = engine.selectedIndices.toList()
        val pickedOrder = previousPicks.indexOf(index)
        if (engine.selectTile(index)) {
            if (pickedOrder >= 0) {
                audio.undoTile()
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
                status = "TILE UNDONE"
            } else {
                audio.selectTile()
                tileReturnFlights.remove(index)
                tileFlights[index] = elapsed
                status = "TAP A PICKED TILE TO UNDO"
            }
            statusColor = parchmentBright
        }
    }

    private fun submitSelectedWord() {
        val consumedIndices = engine.selectedIndices.toList()
        val result = engine.submitWord()
        if (result.kind == WordResultKind.ATTACK || result.kind == WordResultKind.VICTORY) {
            consumedIndices.forEach { tileRefillStarts[it] = elapsed }
        }
        showResult(result)
    }

    private fun showResult(result: WordResult) {
        tileFlights.clear()
        tileReturnFlights.clear()
        when (result.kind) {
            WordResultKind.TOO_SHORT -> {
                audio.error()
                status = "USE AT LEAST 3 LETTERS"
                statusColor = red
            }
            WordResultKind.NOT_A_WORD -> {
                audio.error()
                status = "${result.word} ISN'T IN THE DICTIONARY"
                statusColor = red
            }
            WordResultKind.ALREADY_USED -> {
                audio.error()
                status = "WORD ALREADY USED THIS FIGHT"
                statusColor = red
            }
            WordResultKind.ATTACK -> {
                audio.attack()
                floatingDamage += FloatingDamage("-${result.damage}", 354f, 680f, elapsed, goldBright.cpy())
                if (result.enemyDamage > 0) {
                    floatingDamage += FloatingDamage("-${result.enemyDamage}", 128f, 670f, elapsed, red.cpy())
                }
                status = "${result.word} HIT FOR ${result.damage}!  (-${result.enemyDamage} HP)"
                statusColor = green
                attackElapsed = 0f
                // Stagger enemy counterattack so Pogo's lunge reads cleanly first.
                heroHitDelay = if (result.enemyDamage > 0) 0.28f else -1f
                screenShake = 0.16f
                progress.saveCheckpoint(engine)
            }
            WordResultKind.VICTORY -> {
                audio.victory()
                floatingDamage += FloatingDamage("-${result.damage}", 354f, 680f, elapsed, goldBright.cpy())
                defeatedEnemy = result.enemyName
                lastRewardGold = result.rewardGold
                lastRewardXp = result.rewardXp
                lastLevelUps = result.levelUps
                status = "${result.enemyName.uppercase(Locale.ROOT)} DEFEATED!"
                statusColor = green
                attackElapsed = 0f
                heroHitDelay = -1f
                heroHitElapsed = -1f
                terminalAnimation = Overlay.VICTORY
                terminalElapsed = 0f
                enemyDeathProgress = 0f
                heroDeathProgress = 0f
                screenShake = 0.24f
                progress.saveCheckpoint(engine)
                lastOverlayActive = null
            }
            WordResultKind.DEFEAT -> {
                audio.defeat()
                status = "POGO HAS FALLEN"
                statusColor = red
                attackElapsed = 0f
                heroHitDelay = attackDuration
                heroHitElapsed = -1f
                terminalAnimation = Overlay.DEFEAT
                terminalElapsed = 0f
                heroDeathProgress = 0f
                enemyDeathProgress = 0f
                screenShake = 0.28f
                progress.finishRun(engine)
                lastOverlayActive = null
            }
        }
    }

    private fun drawSelectionFlights() {
        if (overlay != Overlay.NONE || terminalAnimation != null ||
            (engine.selectedIndices.isEmpty() && tileReturnFlights.isEmpty())
        ) return
        val selected = engine.selectedIndices
        val slotWidth = WordTrayLayout.SLOT_WIDTH
        val slotHeight = WordTrayLayout.SLOT_HEIGHT
        val slotGap = WordTrayLayout.SLOT_GAP
        val trayStart = WordTrayLayout.startX(selected.size)
        val trayY = WordTrayLayout.CENTER_Y

        batch.begin()
        selected.forEachIndexed { order, index ->
            val sourceX = BoardTileLayout.tileX(index) + BoardTileLayout.TILE_WIDTH / 2f
            val sourceY = BoardTileLayout.tileY(index) + BoardTileLayout.TILE_HEIGHT / 2f
            val targetX = trayStart + order * (slotWidth + slotGap) + slotWidth / 2f
            val start = tileFlights[index] ?: (elapsed - 0.5f)
            val t = ((elapsed - start) / 0.30f).coerceIn(0f, 1f)
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            val arc = sin(t * PI).toFloat() * 34f
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (trayY - sourceY) * eased + arc

            theme.drawWordTile(
                batch, targetX - slotWidth / 2f, trayY - slotHeight / 2f,
                slotWidth, slotHeight, selected = false
            )
            if (t < 1f) {
                val drawSize = BoardTileLayout.TILE_SIZE +
                    (slotWidth - BoardTileLayout.TILE_SIZE) * eased
                theme.drawWordTile(
                    batch, drawX - drawSize / 2f, drawY - drawSize / 2f,
                    drawSize, drawSize, selected = false
                )
                GameFonts.drawMidlineCentered(
                    batch, displayFont, engine.tiles[index].toString(),
                    drawX, drawY + 1.5f, drawSize * 0.78f,
                    1.22f - 0.42f * eased, letterInk, lightShadow, 0.5f
                )
            } else {
                GameFonts.drawMidlineCentered(
                    batch, displayFont, engine.tiles[index].toString(),
                    targetX, trayY + 1.2f, slotWidth - 4f,
                    0.80f, letterInk, lightShadow, 0.4f
                )
            }
        }

        val returnIterator = tileReturnFlights.entries.iterator()
        while (returnIterator.hasNext()) {
            val (index, flight) = returnIterator.next()
            val t = ((elapsed - flight.startedAt) / 0.22f).coerceIn(0f, 1f)
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            val targetX = BoardTileLayout.tileX(index) + BoardTileLayout.TILE_SIZE / 2f
            val targetY = BoardTileLayout.tileY(index) + BoardTileLayout.TILE_SIZE / 2f
            val drawX = flight.sourceX + (targetX - flight.sourceX) * eased
            val drawY = flight.sourceY + (targetY - flight.sourceY) * eased - sin(t * PI).toFloat() * 12f
            val drawSize = WordTrayLayout.SLOT_WIDTH +
                (BoardTileLayout.TILE_SIZE - WordTrayLayout.SLOT_WIDTH) * eased
            theme.drawWordTile(
                batch, drawX - drawSize / 2f, drawY - drawSize / 2f,
                drawSize, drawSize, selected = false
            )
            GameFonts.drawMidlineCentered(
                batch, displayFont, engine.tiles[index].toString(),
                drawX, drawY + 1.5f, drawSize * 0.78f,
                0.80f + 0.45f * eased, letterInk, lightShadow, 0.5f
            )
            if (t >= 1f) returnIterator.remove()
        }
        batch.end()
    }

    private fun drawFloatingDamage() {
        val iterator = floatingDamage.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            val progress = ((elapsed - item.startedAt) / 0.72f).coerceIn(0f, 1f)
            if (progress >= 1f) {
                iterator.remove()
                continue
            }
            val tint = item.color.cpy()
            tint.a *= 1f - progress
            GameFonts.drawMidlineCentered(
                batch, displayFont, item.text, item.x,
                item.y + progress * 48f, 112f, 1.05f, tint, textShadow, 1f
            )
        }
    }

    private fun statusLine(): String = when {
        engine.heavyStrikeWarning && engine.selectedWord.isEmpty() -> "WARNING: HEAVY STRIKE NEXT TURN"
        engine.selectedWordAlreadyUsed -> "ALREADY USED THIS FIGHT"
        engine.canSubmitWord -> "${engine.selectedWord}  •  ${engine.pendingDamage} DMG!"
        engine.selectedWord.isNotEmpty() && engine.selectedWord.length < 3 -> "ADD ${3 - engine.selectedWord.length} MORE LETTER${if (3 - engine.selectedWord.length == 1) "" else "S"}"
        engine.selectedWord.isNotEmpty() -> "NOT IN WORD LIST"
        engine.combo > 0 -> "COMBO x${engine.combo}  •  $status"
        else -> status
    }

    private fun statusDisplayColor(): Color = when {
        engine.heavyStrikeWarning && engine.selectedWord.isEmpty() -> red
        engine.selectedWordAlreadyUsed -> red
        engine.canSubmitWord -> goldBright
        engine.selectedWord.isNotEmpty() && engine.selectedWord.length < 3 -> parchmentBright
        engine.selectedWord.isNotEmpty() -> red
        else -> statusColor
    }

    private fun chapterName(wave: Int): String = when ((wave - 1) / BattleEngine.WAVES_PER_CHAPTER) {
        0 -> "Forgotten Ruins"
        1 -> "Rootbound Marsh"
        2 -> "Sunken Library"
        else -> "Moonlit Spire"
    }

    private fun updateCompositionLayout() {
        val safe = SafeAreaComposition.calculate(
            viewport.worldWidth, viewport.worldHeight,
            viewport.screenWidth, viewport.screenHeight,
            GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT,
            Gdx.graphics.safeInsetLeft, Gdx.graphics.safeInsetTop,
            Gdx.graphics.safeInsetRight, Gdx.graphics.safeInsetBottom
        )
        offsetX = safe.x
        offsetY = safe.y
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
        when (overlay) {
            Overlay.NONE -> {
                if (!engine.isGameOver) progress.saveCheckpoint(engine)
                pressedTilesByPointer.clear()
                overlay = Overlay.PAUSE
                overlayElapsed = 0f
                lastOverlayActive = null
            }
            Overlay.PAUSE -> {
                overlay = Overlay.NONE
                overlayElapsed = 0f
                lastOverlayActive = null
            }
            Overlay.VICTORY, Overlay.DEFEAT -> {
                if (!engine.isGameOver) progress.saveCheckpoint(engine)
                onMenu()
            }
        }
        return true
    }

    override fun keyUp(keycode: Int) = false
    override fun keyTyped(character: Char) = false

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        if (overlay != Overlay.NONE || terminalAnimation != null || engine.isGameOver) return false
        touchPoint.set(screenX.toFloat(), screenY.toFloat())
        viewport.unproject(touchPoint)
        val localX = touchPoint.x - offsetX
        val localY = touchPoint.y - offsetY

        val selected = engine.selectedIndices
        val trayOrder = WordTrayLayout.hitTest(localX, localY, selected.size)
        if (trayOrder != null) {
            chooseTile(selected[trayOrder])
            return true
        }

        val boardIndex = BoardTileLayout.hitTest(localX, localY)
        if (boardIndex != null) {
            pressedTilesByPointer[pointer] = boardIndex
            return true
        }
        return false
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val targetIndex = pressedTilesByPointer.remove(pointer) ?: return false
        if (overlay != Overlay.NONE || terminalAnimation != null || engine.isGameOver) return false
        touchPoint.set(screenX.toFloat(), screenY.toFloat())
        viewport.unproject(touchPoint)
        val localX = touchPoint.x - offsetX
        val localY = touchPoint.y - offsetY
        if (BoardTileLayout.hitTest(localX, localY) == targetIndex) {
            chooseTile(targetIndex)
        }
        return true
    }

    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        pressedTilesByPointer.remove(pointer)
        return false
    }
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int) = false
    override fun mouseMoved(screenX: Int, screenY: Int) = false
    override fun scrolled(amountX: Float, amountY: Float) = false

    override fun dispose() {
        stage.dispose()
        if (Gdx.input.inputProcessor === input) Gdx.input.inputProcessor = null
    }
}
