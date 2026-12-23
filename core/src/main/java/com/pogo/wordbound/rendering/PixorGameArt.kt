package com.pogo.wordbound.rendering

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.utils.Disposable
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.ui.MenuSceneLayout
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Illustrated fantasy art renderer for Pogo: Wordbound. Loads the locally
 * bundled ruins backdrop, Pogo hero sprite, distinct enemy archetypes, HUD
 * portraits, ground shadows, and Kenney CC0 slash/spark combat VFX.
 * Assets are loaded once and shared across screens.
 */
class PixorGameArt(private val characterShadow: TextureRegion) : Disposable {
    private val backdrop = loadLinear("images/illustrated/backdrop-ruins.jpg")
    private val pogoSprite = loadLinear("images/illustrated/pogo-hero.png")
    private val shadowWolfSprite = loadLinear("images/illustrated/enemy-shadow-wolf.png")
    private val mossbackSprite = loadLinear("images/illustrated/enemy-mossback.png")
    private val duskwingSprite = loadLinear("images/illustrated/enemy-duskwing.png")
    private val thornrootSprite = loadLinear("images/illustrated/enemy-thornroot.png")

    val pogoPortrait: Texture = loadLinear("images/illustrated/portrait-pogo.png")
    private val shadowWolfPortrait: Texture = loadLinear("images/illustrated/portrait-shadow-wolf.png")
    private val mossbackPortrait: Texture = loadLinear("images/illustrated/portrait-mossback.png")
    private val duskwingPortrait: Texture = loadLinear("images/illustrated/portrait-duskwing.png")
    private val thornrootPortrait: Texture = loadLinear("images/illustrated/portrait-thornroot.png")

    private val slashEffectTexture = loadLinear("images/effects/slash-01.png")
    private val starEffectTexture = loadLinear("images/effects/star-01.png")
    private val slashEffect = TextureRegion(slashEffectTexture)
    private val starEffect = TextureRegion(starEffectTexture)

    private var backdropRegion = TextureRegion(backdrop)
    private var backdropAspect = 0f

    private val white = Color.WHITE
    private val shadowTint = Color(0.06f, 0.05f, 0.04f, 0.42f)
    private val slashTint = Color(1f, 0.86f, 0.36f, 1f)
    private val starTint = Color(1f, 0.95f, 0.70f, 1f)
    private val hurtTint = Color(1f, 0.38f, 0.28f, 1f)
    private val enemyFlashTint = Color(1f, 0.76f, 0.62f, 1f)
    private val heroFlashTint = Color(1f, 0.62f, 0.56f, 1f)
    private val bossAuraTint = Color(1f, 0.82f, 0.32f, 0.55f)
    private val bossTint = Color(1f, 0.92f, 0.74f, 1f)
    private val heroDeathTint = Color.WHITE.cpy()
    private val enemyDeathTint = Color.WHITE.cpy()

    // Subtle atmospheric tint per chapter while keeping the sunlit ruins crisp.
    private val ruinsChapterTint = Color(1f, 1f, 1f, 1f)
    private val marshChapterTint = Color(0.90f, 1.00f, 0.92f, 1f)
    private val libraryChapterTint = Color(0.88f, 0.93f, 1.00f, 1f)
    private val spireChapterTint = Color(0.96f, 0.90f, 1.00f, 1f)

    private fun loadLinear(internalPath: String): Texture =
        Texture(Gdx.files.internal(internalPath)).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }

    fun enemyPortrait(enemySpriteKey: String): Texture = when (enemySpriteKey) {
        "shadow-wolf" -> shadowWolfPortrait
        "mossback" -> mossbackPortrait
        "duskwing" -> duskwingPortrait
        else -> thornrootPortrait
    }

    private fun enemyTexture(enemySpriteKey: String): Texture = when (enemySpriteKey) {
        "shadow-wolf" -> shadowWolfSprite
        "mossback" -> mossbackSprite
        "duskwing" -> duskwingSprite
        else -> thornrootSprite
    }

    /** Re-crop only when viewport aspect changes; never allocate a region per frame. */
    private fun updateBackdropCrop(destinationWidth: Float, destinationHeight: Float) {
        val aspect = destinationWidth / destinationHeight
        if (!aspect.isFinite() || abs(aspect - backdropAspect) < 0.0001f) return
        val crop = ForestBackdropLayout.centerCrop(backdrop.width, backdrop.height, aspect)
        backdropRegion = TextureRegion(backdrop, crop.x, crop.y, crop.width, crop.height)
        backdropAspect = aspect
    }

    private fun drawBackdrop(
        batch: SpriteBatch,
        wave: Int,
        viewportBleedX: Float,
        viewportBleedY: Float,
        menu: Boolean
    ) {
        val bleedX = viewportBleedX.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        val bleedY = viewportBleedY.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        val width = GameConfig.WORLD_WIDTH + bleedX * 2f
        val height = GameConfig.WORLD_HEIGHT + bleedY * 2f
        updateBackdropCrop(width, height)

        batch.color = if (menu) ruinsChapterTint else when ((wave - 1) / 5) {
            0 -> ruinsChapterTint
            1 -> marshChapterTint
            2 -> libraryChapterTint
            else -> spireChapterTint
        }
        batch.draw(backdropRegion, -bleedX, -bleedY, width, height)
        batch.color = white
    }

    /** Draws Pogo standing cleanly on the sunlit ruins terrace for the main menu. */
    fun drawMenuCharacter(
        batch: SpriteBatch,
        elapsed: Float,
        viewportBleedX: Float = 0f,
        viewportBleedY: Float = 0f
    ) {
        drawBackdrop(batch, wave = 1, viewportBleedX = viewportBleedX, viewportBleedY = viewportBleedY, menu = true)
        val breath = 1f + sin(elapsed * 2.4f).toFloat() * 0.015f
        val maxSize = MenuSceneLayout.CHARACTER_SIZE
        val aspect = pogoSprite.width.toFloat() / pogoSprite.height.toFloat()
        val drawW = maxSize * breath
        val drawH = drawW / aspect
        val cx = GameConfig.WORLD_WIDTH / 2f
        val footY = MenuSceneLayout.CHARACTER_Y + 24f

        shadowTint.a = 0.36f
        batch.color = shadowTint
        batch.draw(characterShadow, cx - drawW * 0.36f, footY - 12f, drawW * 0.72f, 22f)
        batch.color = white
        batch.draw(pogoSprite, cx - drawW / 2f, footY - 4f, drawW, drawH)
    }

    /**
     * Duel stage: Pogo faces East, enemy faces West on the sunlit stone terrace.
     * Lunge and recoil are driven by independent normalized progress timers so
     * Pogo never lunges and recoils at the exact same instant.
     */
    fun drawBattleCharacters(
        batch: SpriteBatch,
        elapsed: Float,
        wave: Int,
        enemySpriteKey: String,
        attackProgress: Float,
        heroHitProgress: Float,
        isBoss: Boolean,
        screenShake: Float = 0f,
        viewportBleedX: Float = 0f,
        viewportBleedY: Float = 0f,
        heroDeathProgress: Float = 0f,
        enemyDeathProgress: Float = 0f
    ) {
        drawBackdrop(batch, wave = wave, viewportBleedX = viewportBleedX, viewportBleedY = viewportBleedY, menu = false)

        val stageShake = if (screenShake > 0f) sin(elapsed * 72f) * screenShake * 6f else 0f
        val terraceY = 622f

        // --- Hero (Pogo) ---
        val heroAttacking = attackProgress in 0.001f..0.999f
        val heroHurting = heroHitProgress in 0.001f..0.999f
        val lungeOffset = if (heroAttacking) sin(attackProgress * kotlin.math.PI).toFloat() * 34f else 0f
        val recoilOffset = if (heroHurting) sin(heroHitProgress * kotlin.math.PI).toFloat() * 14f else 0f
        val heroBreath = 1f + sin(elapsed * 2.8f).toFloat() * 0.016f
        val heroScaleY = 1f + sin(elapsed * 2.8f).toFloat() * 0.022f
        val heroAspect = pogoSprite.width.toFloat() / pogoSprite.height.toFloat()
        val heroW = 166f * heroBreath
        val heroH = (166f / heroAspect) * heroScaleY
        val heroX = 48f + stageShake + lungeOffset - recoilOffset
        val heroY = terraceY + sin(elapsed * 2.8f).toFloat() * 1.4f

        val heroAlpha = 1f - heroDeathProgress.coerceIn(0f, 1f)
        shadowTint.a = 0.42f * heroAlpha
        batch.color = shadowTint
        batch.draw(characterShadow, heroX + heroW * 0.14f, terraceY - 9f, heroW * 0.72f, 20f)
        heroDeathTint.set(if (heroHurting && heroHitProgress < 0.55f) heroFlashTint else white)
        heroDeathTint.a *= heroAlpha
        batch.color = heroDeathTint
        val heroDeathScale = 1f - heroDeathProgress.coerceIn(0f, 1f) * 0.18f
        batch.draw(pogoSprite, heroX, heroY, heroW, heroH * heroDeathScale)
        batch.color = white

        // --- Enemy ---
        val enemyTex = enemyTexture(enemySpriteKey)
        val enemyAspect = enemyTex.width.toFloat() / enemyTex.height.toFloat()
        val isHovering = enemySpriteKey == "duskwing"
        val baseWidth = when {
            isBoss -> 196f
            enemySpriteKey == "thornroot" -> 162f
            enemySpriteKey == "mossback" -> 182f
            enemySpriteKey == "duskwing" -> 184f
            else -> 178f
        }
        val enemyBreath = 1f + sin(elapsed * 2.5f + 0.8f).toFloat() * 0.014f
        val enemyScaleY = 1f + sin(elapsed * 2.5f + 0.8f).toFloat() * 0.020f
        val enemyW = baseWidth * enemyBreath
        val enemyH = (baseWidth / enemyAspect) * enemyScaleY
        val enemyRecoil = if (heroAttacking) sin(attackProgress * kotlin.math.PI).toFloat() * 18f else 0f
        val enemyLunge = if (heroHurting) sin(heroHitProgress * kotlin.math.PI).toFloat() * 28f else 0f
        val hoverBob = if (isHovering) 22f + sin(elapsed * 3.4f).toFloat() * 8f else 0f
        val enemyCenterX = 358f - stageShake + enemyRecoil - enemyLunge
        val enemyX = enemyCenterX - enemyW / 2f
        val enemyY = terraceY + hoverBob + (if (!isHovering) sin(elapsed * 2.5f + 0.8f).toFloat() * 1.2f else 0f)

        // Ground shadow
        val enemyAlpha = 1f - enemyDeathProgress.coerceIn(0f, 1f)
        val shadowScale = if (isHovering) 0.72f else 1f
        shadowTint.a = (if (isHovering) 0.28f else 0.42f) * enemyAlpha
        batch.color = shadowTint
        batch.draw(
            characterShadow,
            enemyCenterX - enemyW * 0.36f * shadowScale,
            terraceY - 9f,
            enemyW * 0.72f * shadowScale,
            20f * shadowScale
        )

        // Golden pulsing aura for boss waves
        if (isBoss) {
            bossAuraTint.a = (0.42f + sin(elapsed * 3.2f).toFloat() * 0.14f) * enemyAlpha
            batch.color = bossAuraTint
            val auraSize = maxOf(enemyW, enemyH) * 1.15f
            batch.draw(
                starEffect,
                enemyCenterX - auraSize / 2f,
                enemyY + enemyH * 0.46f - auraSize / 2f,
                auraSize / 2f, auraSize / 2f,
                auraSize, auraSize,
                1f, 1f, elapsed * 14f
            )
        }

        enemyDeathTint.set(when {
            heroAttacking && attackProgress > 0.18f && attackProgress < 0.75f -> enemyFlashTint
            isBoss -> bossTint
            else -> white
        })
        enemyDeathTint.a *= enemyAlpha
        batch.color = enemyDeathTint
        val enemyDeathScale = 1f - enemyDeathProgress.coerceIn(0f, 1f) * 0.20f
        batch.draw(enemyTex, enemyX, enemyY, enemyW, enemyH * enemyDeathScale)
        batch.color = white
    }

    /** Draw Kenney CC0 sprite effects from normalized [0..1] combat pulse progress. */
    fun drawBattleEffects(batch: SpriteBatch, attackProgress: Float, heroHitProgress: Float) {
        if (attackProgress in 0.001f..0.999f) {
            val alpha = (1f - attackProgress) * 0.92f
            val size = 104f + attackProgress * 62f
            slashTint.a = alpha
            starTint.a = alpha
            batch.color = slashTint
            batch.draw(slashEffect, 294f, 654f, size / 2f, size / 2f, size, size, 1.1f, 0.88f, -32f)
            batch.color = starTint
            val sparkSize = 44f + attackProgress * 38f
            batch.draw(starEffect, 356f - sparkSize / 2f, 692f - sparkSize / 2f, sparkSize, sparkSize)
            drawBurst(batch, 356f, 692f, attackProgress, 8, 62f, 15f, attackProgress * 220f)
        }
        if (heroHitProgress in 0.001f..0.999f) {
            val alpha = (1f - heroHitProgress) * 0.82f
            hurtTint.a = alpha
            batch.color = hurtTint
            val size = 76f + heroHitProgress * 46f
            batch.draw(starEffect, 128f - size / 2f, 688f - size / 2f, size, size)
        }
        batch.color = white
    }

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
            val distance = radius * (0.35f + progress * 0.78f)
            val size = particleSize * fade.coerceAtLeast(0.25f)
            val x = centerX + cos(angle) * distance - size / 2f
            val y = centerY + sin(angle) * distance - size / 2f
            batch.draw(
                starEffect, x, y, size / 2f, size / 2f, size, size,
                1f, 1f, rotation + index * 37f
            )
        }
    }

    override fun dispose() {
        listOf(
            backdrop, pogoSprite, shadowWolfSprite, mossbackSprite, duskwingSprite, thornrootSprite,
            pogoPortrait, shadowWolfPortrait, mossbackPortrait, duskwingPortrait, thornrootPortrait,
            slashEffectTexture, starEffectTexture
        ).forEach(Texture::dispose)
    }
}
