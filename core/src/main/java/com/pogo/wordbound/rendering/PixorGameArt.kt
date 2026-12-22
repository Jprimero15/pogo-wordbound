package com.pogo.wordbound.rendering

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.ui.MenuSceneLayout
import com.badlogic.gdx.utils.Disposable
import kotlin.math.abs
import kotlin.math.floor

/**
 * CC0 Pixor sprite sheets rendered from low-poly 3D models. Pogo and the opening
 * Shadow Wolf use matching three-quarter directional art and face one another.
 * Assets are loaded once and shared by both screens.
 */
class PixorGameArt : Disposable {
    private data class Sheet(
        val texture: Texture,
        val cells: Array<Array<TextureRegion>>,
        val cellSize: Int
    ) {
        val columns: Int get() = cells.firstOrNull()?.size ?: 0
        val rows: Int get() = cells.size

        fun frame(direction: Int, frame: Int): TextureRegion {
            val row = cells[direction.coerceIn(0, rows - 1)]
            return row[frame.mod(row.size)]
        }
    }

    // The wolf image is fetched and validated at build time, then packaged with
    // the game's internal assets. Runtime gameplay has no image-download path.
    private val hero = load("red-panda-villager-64.png", 64, 8, 16, smooth = true)
    private val wolf = loadDirectional("wolf-56.png", 56, 12, 16, smooth = true)
    private val shadowWolfTint = Color(0.48f, 0.40f, 0.66f, 1f)
    private val wolfDamageTint = Color(1f, 0.58f, 0.48f, 1f)
    private val wolfEyeTint = Color(1f, 0.12f, 0.16f, 0.84f)
    private val mushroom = load("mushroom-man-48.png", 48, 6, 16, smooth = true)
    private val frog = load("frog-32.png", 32, 6, 16, smooth = true)
    private val birch = load("birch-tree-112.png", 112, 16, 8)
    private val bush = load("bush-56.png", 56, 12, 8)
    // Retina-resolution CC0 Kenney props, bundled with the game.
    private val forestTree = forestProp("kenney-tree-retina.png")
    private val forestPine = forestProp("kenney-tree-pine-retina.png")
    private val forestBush = forestProp("kenney-bush-retina.png")
    private val characterShadowTexture = Texture(
        Gdx.files.internal("images/ui/round_brown_dark.png")
    ).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
    private val characterShadow = TextureRegion(characterShadowTexture)
    private val shadowTint = Color(0.06f, 0.08f, 0.05f, 0.38f)
    // CC0 watercolor trees-and-ruins art gives the battle scene a painterly
    // fantasy backdrop, kept at source aspect ratio and center-cropped.
    private val forestBackground = Texture(
        Gdx.files.internal("images/forest/oga-trees-ruins-background.png")
    ).apply {
        setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
    }
    private val slashEffectTexture = effect("slash-01.png")
    private val starEffectTexture = effect("star-01.png")
    private val slashEffect = TextureRegion(slashEffectTexture)
    private val starEffect = TextureRegion(starEffectTexture)
    private val slashTint = Color(1f, 0.84f, 0.36f, 1f)
    private val starTint = Color(1f, 0.94f, 0.68f, 1f)
    private val hurtTint = Color(1f, 0.42f, 0.30f, 1f)

    private fun effect(file: String): Texture = Texture(
        Gdx.files.internal("images/effects/$file")
    ).apply {
        setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
    }

    private fun forestProp(file: String): Texture = Texture(
        Gdx.files.internal("images/forest/$file")
    ).apply {
        setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
    }

    private var forestBackgroundRegion = TextureRegion(forestBackground)
    private var forestBackgroundAspect = 0f

    /** Re-crop only when the viewport aspect changes; never allocate a region per frame. */
    private fun updateForestBackgroundCrop(destinationWidth: Float, destinationHeight: Float) {
        val aspect = destinationWidth / destinationHeight
        if (!aspect.isFinite() || abs(aspect - forestBackgroundAspect) < 0.0001f) return
        val crop = ForestBackdropLayout.centerCrop(
            forestBackground.width, forestBackground.height, aspect
        )
        forestBackgroundRegion = TextureRegion(
            forestBackground, crop.x, crop.y, crop.width, crop.height
        )
        forestBackgroundAspect = aspect
    }

    private val white = Color.WHITE
    private val bossTint = Color(1f, 0.82f, 0.48f, 1f)
    private val duskTint = Color(0.78f, 0.84f, 1f, 1f)
    private val mossTint = Color(0.82f, 1f, 0.78f, 1f)
    private val foliageTint = Color(0.78f, 0.88f, 0.72f, 1f)
    private val farFoliageTint = Color(0.32f, 0.48f, 0.35f, 0.78f)
    private val deepFoliageTint = Color(0.20f, 0.30f, 0.22f, 0.34f)
    private val midFoliageTint = Color(0.52f, 0.72f, 0.49f, 0.92f)
    private val menuForestTint = Color(0.94f, 0.99f, 0.92f, 1f)
    private val lushForestTint = Color(0.94f, 1f, 0.90f, 1f)
    private val mossForestTint = Color(0.90f, 0.98f, 0.88f, 1f)
    private val duskForestTint = Color(0.91f, 0.94f, 1f, 1f)
    private val emberForestTint = Color(1f, 0.93f, 0.88f, 1f)

    private fun load(
        file: String,
        cell: Int,
        columns: Int,
        rows: Int,
        smooth: Boolean = false
    ): Sheet {
        val texture = Texture(Gdx.files.internal("images/2.5d/$file"))
        try {
            check(texture.width == cell * columns && texture.height == cell * rows) {
                "Invalid Pixor sprite sheet $file: ${texture.width}x${texture.height}; " +
                    "expected ${cell * columns}x${cell * rows}"
            }
            val filter = if (smooth) Texture.TextureFilter.Linear else Texture.TextureFilter.Nearest
            texture.setFilter(filter, filter)
            return Sheet(texture, TextureRegion.split(texture, cell, cell), cell)
        } catch (error: Throwable) {
            texture.dispose()
            throw error
        }
    }

    /** Loads a directional sheet with a validated cell grid and enough facing rows. */
    private fun loadDirectional(
        file: String,
        cell: Int,
        columns: Int,
        minimumRows: Int,
        smooth: Boolean = false
    ): Sheet {
        val texture = Texture(Gdx.files.internal("images/2.5d/$file"))
        try {
            check(texture.width % cell == 0 && texture.height % cell == 0) {
                "Invalid Pixor sprite grid $file: ${texture.width}x${texture.height} is not divisible by $cell"
            }
            val actualColumns = texture.width / cell
            val actualRows = texture.height / cell
            check(actualColumns == columns && actualRows >= minimumRows && actualRows % 8 == 0) {
                "Invalid Pixor sprite grid $file: ${texture.width}x${texture.height}; " +
                    "expected $columns columns and at least $minimumRows directional rows"
            }
            val filter = if (smooth) Texture.TextureFilter.Linear else Texture.TextureFilter.Nearest
            texture.setFilter(filter, filter)
            return Sheet(texture, TextureRegion.split(texture, cell, cell), cell)
        } catch (error: Throwable) {
            texture.dispose()
            throw error
        }
    }

    /** Main-menu Pogo, three-quarter East-facing idle animation. */
    fun drawMenuCharacter(
        batch: SpriteBatch,
        elapsed: Float,
        viewportBleedX: Float = 0f,
        viewportBleedY: Float = 0f
    ) {
        drawForestBackdrop(batch, menu = true, wave = 1, viewportBleedX = viewportBleedX, viewportBleedY = viewportBleedY)
        drawForestProps(batch, elapsed, menu = true)
        val blink = elapsed % 4.8f > 4.48f
        val directionRow = CharacterAnimationLayout.heroFacingRow(blink)
        val frame = CharacterAnimationLayout.frameAt(elapsed, 6f, hero.columns)
        val size = MenuSceneLayout.CHARACTER_SIZE
        val breath = 1f + kotlin.math.sin(elapsed * 2.5f).toFloat() * 0.012f
        val drawSize = size * breath
        shadowTint.a = 0.34f
        batch.color = shadowTint
        batch.draw(
            characterShadow,
            MenuSceneLayout.CHARACTER_X + 40f,
            MenuSceneLayout.CHARACTER_Y - 10f,
            size - 80f,
            24f
        )
        batch.color = white
        batch.draw(
            hero.frame(directionRow, frame),
            MenuSceneLayout.CHARACTER_X + (size - drawSize) / 2f,
            MenuSceneLayout.CHARACTER_Y + (size - drawSize) / 2f,
            drawSize, drawSize
        )
        batch.color = white
    }

    /** Duel pair: hero faces East and the enemy faces West. */
    fun drawBattleCharacters(
        batch: SpriteBatch,
        elapsed: Float,
        wave: Int,
        heroHit: Boolean,
        enemyHit: Boolean,
        isBoss: Boolean,
        screenShake: Float = 0f,
        viewportBleedX: Float = 0f,
        viewportBleedY: Float = 0f
    ) {
        drawForestBackdrop(batch, menu = false, wave = wave, viewportBleedX = viewportBleedX, viewportBleedY = viewportBleedY)
        drawForestProps(batch, elapsed, menu = false)

        val heroBlink = !heroHit && !enemyHit && elapsed % 5.1f > 4.78f
        val heroRow = CharacterAnimationLayout.heroFacingRow(heroBlink)
        val heroFps = if (heroHit || enemyHit) 10f else 5f
        val heroFrame = CharacterAnimationLayout.frameAt(elapsed, heroFps, hero.columns)
        val heroBob = kotlin.math.sin(elapsed * 2.2f).toFloat() * 1.8f
        val stageShake = if (screenShake > 0f) kotlin.math.sin(elapsed * 72f) * screenShake * 4f else 0f
        val attackLunge = if (enemyHit) 12f else 0f
        val heroRecoil = if (heroHit) 5f else 0f
        val heroSize = when {
            heroHit -> 172f
            enemyHit -> 184f
            else -> 180f
        }
        val heroX = 42f + stageShake + attackLunge - heroRecoil
        val heroY = 558f + heroBob + if (heroHit) 1.5f else 0f
        val heroBreath = 1f + kotlin.math.sin(elapsed * 3.1f).toFloat() * 0.014f
        val heroDrawSize = heroSize * heroBreath

        shadowTint.a = if (heroHit) 0.30f else 0.38f
        batch.color = shadowTint
        batch.draw(characterShadow, heroX + 10f, 550f, heroSize - 20f, 24f)

        batch.color = if (heroHit) bossTint else white
        batch.draw(
            hero.frame(heroRow, heroFrame),
            heroX + (heroSize - heroDrawSize) / 2f,
            heroY + (heroSize - heroDrawSize) / 2f,
            heroDrawSize,
            heroDrawSize
        )

        if (wave == 1) {
            drawShadowWolf(batch, wolf, elapsed, stageShake, enemyHit, heroHit)
        } else {
            val enemyUsesFrog = (wave - 1).mod(4) == 0 || (wave - 1).mod(4) == 2
            val enemyFrameCount = if (enemyUsesFrog) frog.columns else mushroom.columns
            val enemyFrame = floor(elapsed * if (enemyUsesFrog) 7f else 5f)
                .toInt().mod(enemyFrameCount)
            val enemySprite = if (enemyUsesFrog) frog.frame(WEST, enemyFrame)
                else mushroom.frame(WEST, enemyFrame)
            val enemyTint = when {
                isBoss -> bossTint
                (wave - 1).mod(4) == 2 -> duskTint
                (wave - 1).mod(4) == 1 -> mossTint
                else -> white
            }
            val enemySize = if (isBoss) 192f else if (enemyUsesFrog) 176f else 184f
            val enemyDrawSize = enemySize * if (enemyHit) 1.045f else 1f
            val enemyBob = kotlin.math.sin(elapsed * 2.1f + 0.8f).toFloat() * 1.6f
            val enemyX = 354f - enemyDrawSize / 2f - stageShake + if (enemyHit) 9f else 0f
            val enemyY = 558f + enemyBob
            val enemyBreath = 1f + kotlin.math.sin(elapsed * 2.8f + 0.7f).toFloat() * 0.012f
            val enemyFrameSize = enemyDrawSize * enemyBreath

            shadowTint.a = if (enemyHit) 0.30f else 0.38f
            batch.color = shadowTint
            batch.draw(characterShadow, enemyX + 10f, 550f, enemySize - 20f, 24f)

            batch.color = enemyTint
            batch.draw(
                enemySprite,
                enemyX + (enemyDrawSize - enemyFrameSize) / 2f,
                enemyY + (enemyDrawSize - enemyFrameSize) / 2f,
                enemyFrameSize,
                enemyFrameSize
            )
            batch.color = white
        }
    }

    /**
     * The opening Shadow Wolf uses its own Pixor quadruped sheet. Dark-purple tint,
     * red eye glows, lunge/recoil and idle breathing reinforce its identity while
     * preserving its West-facing direction toward Pogo.
     */
    private fun drawShadowWolf(
        batch: SpriteBatch,
        wolfSheet: Sheet,
        elapsed: Float,
        stageShake: Float,
        enemyHit: Boolean,
        heroHit: Boolean
    ) {
        val blink = !enemyHit && !heroHit && elapsed % 5.6f > 5.25f
        val frame = CharacterAnimationLayout.frameAt(elapsed, 7f, wolfSheet.columns)
        val wolfFrame = wolfSheet.frame(CharacterAnimationLayout.wolfFacingRow(blink), frame)
        val bob = kotlin.math.sin(elapsed * 2.05f + 0.7f).toFloat() * 1.5f
        val breath = 1f + kotlin.math.sin(elapsed * 2.7f + 0.4f).toFloat() * 0.012f
        val baseSize = 216f * breath * if (enemyHit) 0.975f else 1f
        val x = 354f - baseSize / 2f - stageShake +
            when {
                heroHit -> -15f
                enemyHit -> 12f
                else -> 0f
            }
        val y = 552f + bob + if (heroHit) 2f else 0f

        shadowTint.a = if (heroHit) 0.30f else 0.40f
        batch.color = shadowTint
        batch.draw(characterShadow, x + 22f, 555f, baseSize - 44f, 23f)

        batch.color = if (enemyHit) wolfDamageTint else shadowWolfTint
        val rotation = when {
            enemyHit -> 2.5f
            heroHit -> -3.5f
            else -> kotlin.math.sin(elapsed * 1.6f).toFloat() * 0.7f
        }
        batch.draw(
            wolfFrame,
            x, y,
            baseSize / 2f, baseSize / 2f,
            baseSize, baseSize,
            1f, 1f, rotation
        )

        // Small red eye glows distinguish the opening foe without loading a
        // second effect texture; the sparkle sheet is already shared by combat.
        if (!enemyHit) {
            wolfEyeTint.a = 0.52f + kotlin.math.sin(elapsed * 3f).toFloat().coerceAtLeast(0f) * 0.20f
            batch.color = wolfEyeTint
            batch.draw(starEffect, x + baseSize * 0.42f, y + baseSize * 0.62f, 12f, 12f)
            batch.draw(starEffect, x + baseSize * 0.56f, y + baseSize * 0.64f, 10f, 10f)
        }
        batch.color = white
    }

    /** Draw Kenney CC0 sprite effects from the active combat pulses. */
    fun drawBattleEffects(batch: SpriteBatch, attackPulse: Float, heroHit: Float) {
        if (attackPulse > 0f) {
            val progress = (1f - attackPulse / 0.32f).coerceIn(0f, 1f)
            val alpha = (1f - progress) * 0.88f
            val size = 92f + progress * 54f
            slashTint.a = alpha
            starTint.a = alpha
            batch.color = slashTint
            batch.draw(slashEffect, 286f, 626f, size / 2f, size / 2f, size, size, 1.08f, 0.86f, -34f)
            batch.color = starTint
            val sparkSize = 38f + progress * 34f
            batch.draw(starEffect, 342f - sparkSize / 2f, 676f - sparkSize / 2f, sparkSize, sparkSize)
            drawBurst(batch, 342f, 676f, progress, 8, 54f, 14f, progress * 240f)
        }
        if (heroHit > 0f) {
            val progress = (1f - heroHit / 0.60f).coerceIn(0f, 1f)
            hurtTint.a = (1f - progress) * 0.78f
            batch.color = hurtTint
            val size = 68f + progress * 44f
            batch.draw(starEffect, 139f - size / 2f, 686f - size / 2f, size, size)
        }
        batch.color = white
    }

    /** Small orbiting spark fragments, reused from the bundled CC0 star texture. */
    private fun drawBurst(
        batch: SpriteBatch,
        centerX: Float,
        centerY: Float,
        progress: Float,
        count: Int,
        radius: Float,
        particleSize: Float,
        rotation: Float
    ) {
        val fade = (1f - progress).coerceIn(0f, 1f)
        for (index in 0 until count) {
            val angle = progress * 2.8f + index * (2f * kotlin.math.PI.toFloat() / count)
            val distance = radius * (0.35f + progress * 0.75f)
            val size = particleSize * fade.coerceAtLeast(0.25f)
            val x = centerX + kotlin.math.cos(angle) * distance - size / 2f
            val y = centerY + kotlin.math.sin(angle) * distance - size / 2f
            batch.draw(starEffect, x, y, size / 2f, size / 2f, size, size,
                1f, 1f, rotation + index * 37f)
        }
    }

    /**
     * Draw the full Kenney forest plate behind the Pixor foreground props.
     * The battle scene is shifted upward so the distant tree line sits around
     * the combatants' feet while the lower board/action panels cover the base.
     */
    private fun drawForestBackdrop(
        batch: SpriteBatch,
        menu: Boolean,
        wave: Int,
        viewportBleedX: Float,
        viewportBleedY: Float
    ) {
        // ExtendViewport grows one world axis on non-reference aspect ratios.
        // Cover that entire area with a proportional crop instead of exposing
        // the clear colour or stretching the watercolor plate.
        val bleedX = viewportBleedX.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        val bleedY = viewportBleedY.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        val destinationWidth = GameConfig.WORLD_WIDTH + bleedX * 2f
        val destinationHeight = GameConfig.WORLD_HEIGHT + bleedY * 2f
        updateForestBackgroundCrop(destinationWidth, destinationHeight)

        val tint = if (menu) menuForestTint else when ((wave - 1) / 5) {
            0 -> lushForestTint
            1 -> mossForestTint
            2 -> duskForestTint
            else -> emberForestTint
        }
        val bottom = (if (menu) 0f else 76f) - bleedY
        batch.color = tint
        batch.draw(
            forestBackgroundRegion,
            -bleedX,
            bottom,
            destinationWidth,
            destinationHeight
        )
        batch.color = white
    }

    private fun drawForestProps(batch: SpriteBatch, elapsed: Float, menu: Boolean) {
        // Layered, animated Pixor forest art replaces the old circular vector
        // clearing. All source cells remain square so the 2.5D silhouettes do
        // not stretch when the screen composition is fitted to a phone.
        val treeFrame = floor(elapsed * 4f).toInt().mod(birch.columns)
        val bushFrame = floor(elapsed * 5f).toInt().mod(bush.columns)

        // Retina props deepen the forest while keeping the center lane clear.
        // Draw bounds preserve the source ratios: 188:408, 212:508, 240:120.
        if (menu) {
            batch.color = farFoliageTint
            batch.draw(forestTree, -18f, 430f, 116f, 251.75f)
            batch.draw(forestPine, 382f, 430f, 106f, 254f)
            batch.color = foliageTint
            batch.draw(forestBush, 20f, 452f, 116f, 58f)
            batch.draw(forestBush, 344f, 452f, 116f, 58f)
        } else {
            batch.color = farFoliageTint
            batch.draw(forestTree, -28f, 575f, 108f, 234.13f)
            batch.draw(forestPine, 400f, 572f, 100f, 239.62f)
            batch.color = foliageTint
            batch.draw(forestBush, 6f, 580f, 116f, 58f)
            batch.draw(forestBush, 356f, 580f, 116f, 58f)
        }
        batch.color = white
        if (menu) {
            // A distant canopy layer turns the forest backdrop into a
            // textured 2.5D scene instead of relying on the clear colour.
            batch.color = deepFoliageTint
            batch.draw(birch.frame(0, treeFrame), -28f, 570f, 196f, 196f)
            batch.draw(birch.frame(4, treeFrame), 312f, 570f, 196f, 196f)
            batch.draw(birch.frame(1, treeFrame), 152f, 644f, 176f, 176f)

            batch.color = farFoliageTint
            batch.draw(birch.frame(0, treeFrame), 2f, 490f, 150f, 150f)
            batch.draw(birch.frame(4, treeFrame), 328f, 490f, 150f, 150f)

            batch.color = midFoliageTint
            batch.draw(birch.frame(EAST, treeFrame), 28f, 472f, 142f, 142f)
            batch.draw(birch.frame(WEST, treeFrame), 310f, 472f, 142f, 142f)

            batch.color = foliageTint
            batch.draw(bush.frame(EAST, bushFrame), 28f, 456f, 90f, 90f)
            batch.draw(bush.frame(WEST, bushFrame), 362f, 456f, 90f, 90f)
        } else {
            // Keep the duel in the same low-poly forest world with a
            // subdued tree layer behind the opposing character sprites.
            batch.color = deepFoliageTint
            batch.draw(birch.frame(0, treeFrame), -26f, 672f, 136f, 136f)
            batch.draw(birch.frame(4, treeFrame), 370f, 672f, 136f, 136f)
            batch.draw(birch.frame(1, treeFrame), 174f, 690f, 132f, 132f)

            batch.color = farFoliageTint
            batch.draw(birch.frame(0, treeFrame), 8f, 654f, 88f, 88f)
            batch.draw(birch.frame(4, treeFrame), 384f, 654f, 88f, 88f)

            batch.color = midFoliageTint
            batch.draw(birch.frame(EAST, treeFrame), 24f, 642f, 78f, 78f)
            batch.draw(birch.frame(WEST, treeFrame), 378f, 642f, 78f, 78f)

            // Mid-ground shrubs break up the flat clearing and create
            // overlapping depth behind the two combatants.
            batch.color = farFoliageTint
            batch.draw(bush.frame(1, bushFrame), 92f, 604f, 58f, 58f)
            batch.draw(bush.frame(5, bushFrame), 330f, 604f, 58f, 58f)

            batch.color = foliageTint
            batch.draw(bush.frame(EAST, bushFrame), 28f, 608f, 72f, 72f)
            batch.draw(bush.frame(WEST, bushFrame), 380f, 608f, 72f, 72f)
        }
        batch.color = white
    }

    override fun dispose() {
        listOf(hero.texture, wolf.texture, mushroom.texture, frog.texture, birch.texture, bush.texture,
            forestTree, forestPine, forestBush, characterShadowTexture, forestBackground,
            slashEffectTexture, starEffectTexture)
            .forEach(Texture::dispose)
    }

    private companion object {
        // Pixor creature sheet order: South, South-East, East, North-East,
        // North, North-West, West, South-West.
        const val EAST = 2
        const val WEST = 6
    }
}
