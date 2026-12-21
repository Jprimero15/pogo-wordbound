package com.pogo.wordbound.rendering

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import kotlin.math.sin

/**
 * Original layered 2D character artwork built from vector primitives.
 * Highlights, inset shadows and overlapping silhouettes give the sprites depth
 * while keeping rendering lightweight and resolution independent.
 */
internal object CharacterRenderer {
    private val outline = Color(0.13f, 0.075f, 0.055f, 1f)
    private val outlineSoft = Color(0.22f, 0.12f, 0.075f, 1f)
    private val furShadow = Color(0.53f, 0.20f, 0.09f, 1f)
    private val fur = Color(0.79f, 0.34f, 0.15f, 1f)
    private val furLight = Color(0.98f, 0.59f, 0.27f, 1f)
    private val furGlow = Color(1.0f, 0.75f, 0.43f, 1f)
    private val cream = Color(1.0f, 0.91f, 0.75f, 1f)
    private val creamShadow = Color(0.78f, 0.63f, 0.44f, 1f)
    private val dark = Color(0.22f, 0.13f, 0.10f, 1f)
    private val scarf = Color(0.08f, 0.43f, 0.52f, 1f)
    private val scarfLight = Color(0.20f, 0.68f, 0.72f, 1f)
    private val gold = Color(0.98f, 0.73f, 0.30f, 1f)
    private val goldLight = Color(1.0f, 0.88f, 0.50f, 1f)
    private val eyeWhite = Color(1f, 0.99f, 0.88f, 1f)
    private val enemyGreen = Color(0.29f, 0.48f, 0.30f, 1f)
    private val enemyLight = Color(0.59f, 0.75f, 0.42f, 1f)
    private val enemyGlow = Color(0.82f, 0.88f, 0.53f, 1f)
    private val enemyDark = Color(0.075f, 0.19f, 0.12f, 1f)
    private val enemyShadow = Color(0.12f, 0.29f, 0.18f, 1f)
    private val violet = Color(0.40f, 0.32f, 0.57f, 1f)
    private val characterShadow = Color(0.025f, 0.035f, 0.025f, 0.38f)
    private val marshBody = Color(0.36f, 0.43f, 0.27f, 1f)
    private val duskBody = Color(0.31f, 0.36f, 0.49f, 1f)
    private val briarBody = Color(0.42f, 0.30f, 0.46f, 1f)
    private val marshHighlight = Color(0.73f, 0.72f, 0.42f, 1f)
    private val duskHighlight = Color(0.66f, 0.77f, 0.91f, 1f)
    private val briarHighlight = Color(0.80f, 0.65f, 0.88f, 1f)
    private val hitGlow = Color(1f, 0.85f, 0.52f, 1f)

    fun drawHero(shapes: ShapeRenderer, cx: Float, cy: Float, scale: Float, elapsed: Float, hit: Boolean) {
        val bob = sin(elapsed * 2.2f) * 2.8f
        val pulse = if (hit) sin(elapsed * 46f) * 4.5f else 0f
        val x = cx + pulse
        val y = cy + bob
        fun px(v: Float) = v * scale

        // Ground shadow and curled tail.
        shapes.color = characterShadow
        shapes.ellipse(x + px(-70f), y + px(-75f), px(139f), px(22f))
        shapes.color = outline
        shapes.ellipse(x + px(34f), y + px(-53f), px(51f), px(39f))
        shapes.color = fur
        shapes.ellipse(x + px(38f), y + px(-49f), px(39f), px(29f))
        shapes.color = furGlow
        shapes.circle(x + px(69f), y + px(-31f), px(8f))

        // Feet sit behind the body and have dark lower edges for depth.
        shapes.color = outline
        shapes.ellipse(x + px(-47f), y + px(-76f), px(45f), px(24f))
        shapes.ellipse(x + px(8f), y + px(-76f), px(45f), px(24f))
        shapes.color = furShadow
        shapes.ellipse(x + px(-42f), y + px(-72f), px(36f), px(17f))
        shapes.ellipse(x + px(13f), y + px(-72f), px(36f), px(17f))
        shapes.color = furLight
        shapes.ellipse(x + px(-36f), y + px(-69f), px(25f), px(9f))
        shapes.ellipse(x + px(19f), y + px(-69f), px(25f), px(9f))

        // Torso silhouette, warm fur and soft belly patch.
        shapes.color = outline
        shapes.ellipse(x + px(-62f), y + px(-66f), px(125f), px(96f))
        shapes.color = furShadow
        shapes.ellipse(x + px(-56f), y + px(-60f), px(112f), px(83f))
        shapes.color = fur
        shapes.ellipse(x + px(-52f), y + px(-54f), px(103f), px(76f))
        shapes.color = furLight
        shapes.ellipse(x + px(-43f), y + px(-43f), px(82f), px(63f))
        shapes.color = creamShadow
        shapes.ellipse(x + px(-34f), y + px(-54f), px(68f), px(49f))
        shapes.color = cream
        shapes.ellipse(x + px(-30f), y + px(-49f), px(59f), px(43f))

        // Arms rest over the tummy.
        shapes.color = outline
        shapes.ellipse(x + px(-61f), y + px(-31f), px(34f), px(45f))
        shapes.ellipse(x + px(31f), y + px(-31f), px(34f), px(45f))
        shapes.color = furLight
        shapes.ellipse(x + px(-56f), y + px(-25f), px(25f), px(34f))
        shapes.ellipse(x + px(36f), y + px(-25f), px(25f), px(34f))
        shapes.color = cream
        shapes.circle(x + px(-42f), y + px(-43f), px(9f))
        shapes.circle(x + px(48f), y + px(-43f), px(9f))

        // Scarf, long ribbon and a small gold clasp.
        shapes.color = outline
        shapes.triangle(x + px(-34f), y + px(-4f), x + px(-70f), y + px(-27f), x + px(-41f), y + px(-39f))
        shapes.triangle(x + px(-26f), y + px(-8f), x + px(-53f), y + px(-38f), x + px(-20f), y + px(-29f))
        shapes.color = scarf
        shapes.ellipse(x + px(-43f), y + px(-13f), px(88f), px(35f))
        shapes.color = scarfLight
        shapes.ellipse(x + px(-35f), y + px(-8f), px(69f), px(21f))
        shapes.color = gold
        shapes.circle(x + px(13f), y + px(-15f), px(10f))
        shapes.color = goldLight
        shapes.circle(x + px(10f), y + px(-12f), px(4f))

        // Head, ears and crown tuft.
        shapes.color = outline
        shapes.ellipse(x + px(-55f), y + px(-1f), px(111f), px(101f))
        shapes.ellipse(x + px(-51f), y + px(50f), px(38f), px(52f))
        shapes.ellipse(x + px(16f), y + px(50f), px(38f), px(52f))
        shapes.color = furShadow
        shapes.ellipse(x + px(-48f), y + px(6f), px(95f), px(87f))
        shapes.color = fur
        shapes.ellipse(x + px(-44f), y + px(10f), px(87f), px(81f))
        shapes.color = furGlow
        shapes.ellipse(x + px(-34f), y + px(49f), px(27f), px(32f))
        shapes.ellipse(x + px(17f), y + px(49f), px(27f), px(32f))
        shapes.color = cream
        shapes.ellipse(x + px(-45f), y + px(-3f), px(90f), px(52f))
        shapes.color = creamShadow
        shapes.ellipse(x + px(-37f), y + px(-5f), px(74f), px(30f))
        shapes.color = cream
        shapes.ellipse(x + px(-33f), y + px(-1f), px(65f), px(25f))

        // Brow tufts and cheek fur.
        shapes.color = furLight
        shapes.triangle(x + px(-46f), y + px(58f), x + px(-54f), y + px(89f), x + px(-22f), y + px(71f))
        shapes.triangle(x + px(18f), y + px(70f), x + px(48f), y + px(91f), x + px(42f), y + px(57f))
        shapes.color = cream
        shapes.circle(x + px(-33f), y + px(2f), px(13f))
        shapes.circle(x + px(34f), y + px(2f), px(13f))

        // Eyes have inset shadows, bright sclera and tiny catchlights.
        shapes.color = outlineSoft
        shapes.ellipse(x + px(-34f), y + px(28f), px(28f), px(34f))
        shapes.ellipse(x + px(7f), y + px(28f), px(28f), px(34f))
        shapes.color = eyeWhite
        shapes.ellipse(x + px(-30f), y + px(31f), px(20f), px(25f))
        shapes.ellipse(x + px(11f), y + px(31f), px(20f), px(25f))
        shapes.color = dark
        shapes.ellipse(x + px(-23f), y + px(34f), px(10f), px(16f))
        shapes.ellipse(x + px(18f), y + px(34f), px(10f), px(16f))
        shapes.color = Color.WHITE
        shapes.circle(x + px(-21f), y + px(44f), px(3.5f))
        shapes.circle(x + px(20f), y + px(44f), px(3.5f))

        // Nose, muzzle and warm cheek freckles.
        shapes.color = outline
        shapes.ellipse(x + px(-9f), y + px(9f), px(19f), px(13f))
        shapes.color = dark
        shapes.ellipse(x + px(-5f), y + px(12f), px(11f), px(7f))
        shapes.color = furShadow
        shapes.circle(x + px(-35f), y + px(5f), px(2.2f))
        shapes.circle(x + px(-29f), y + px(1f), px(1.8f))
        shapes.circle(x + px(34f), y + px(5f), px(2.2f))
        shapes.circle(x + px(28f), y + px(1f), px(1.8f))
        shapes.color = gold
        shapes.triangle(x + px(-12f), y + px(83f), x + px(12f), y + px(83f), x + px(0f), y + px(99f))
        shapes.color = goldLight
        shapes.circle(x + px(1f), y + px(86f), px(3.5f))
    }

    fun drawEnemy(shapes: ShapeRenderer, cx: Float, cy: Float, scale: Float, variant: Int, hit: Boolean) {
        val wobble = if (hit) sin(cx * 0.1f + cy) * 5f else sin(cy * 0.03f) * 1.5f
        val x = cx + wobble
        val y = cy + sin(cx * 0.02f) * 1.5f
        fun px(v: Float) = v * scale
        val base = when (variant % 4) {
            0 -> enemyGreen
            1 -> marshBody
            2 -> duskBody
            else -> briarBody
        }
        val highlight = when (variant % 4) {
            0 -> enemyLight
            1 -> marshHighlight
            2 -> duskHighlight
            else -> briarHighlight
        }

        // Ground shadow, root feet and the bark-like lower body.
        shapes.color = Color(0.02f, 0.035f, 0.025f, 0.38f)
        shapes.ellipse(x + px(-62f), y + px(-70f), px(124f), px(19f))
        shapes.color = enemyDark
        shapes.triangle(x + px(-42f), y + px(-35f), x + px(-64f), y + px(-78f), x + px(-12f), y + px(-54f))
        shapes.triangle(x + px(8f), y + px(-54f), x + px(60f), y + px(-78f), x + px(40f), y + px(-35f))
        shapes.color = enemyShadow
        shapes.ellipse(x + px(-55f), y + px(-55f), px(110f), px(45f))

        // Main rounded body with a darker lower rim and inset glow.
        shapes.color = outline
        shapes.circle(x, y + px(1f), px(58f))
        shapes.color = enemyDark
        shapes.circle(x, y + px(4f), px(53f))
        shapes.color = base
        shapes.circle(x, y + px(8f), px(49f))
        shapes.color = highlight
        shapes.ellipse(x + px(-32f), y + px(7f), px(64f), px(76f))
        shapes.color = enemyGlow
        shapes.ellipse(x + px(-20f), y + px(29f), px(40f), px(38f))

        // Silhouette changes by enemy family.
        when (variant % 4) {
            0 -> {
                shapes.color = enemyDark
                shapes.triangle(x + px(-32f), y + px(44f), x + px(-53f), y + px(91f), x + px(-5f), y + px(65f))
                shapes.triangle(x + px(5f), y + px(65f), x + px(53f), y + px(91f), x + px(32f), y + px(44f))
                shapes.color = enemyLight
                shapes.triangle(x + px(-33f), y + px(50f), x + px(-44f), y + px(77f), x + px(-13f), y + px(61f))
                shapes.triangle(x + px(13f), y + px(61f), x + px(44f), y + px(77f), x + px(33f), y + px(50f))
            }
            1 -> {
                shapes.color = outline
                shapes.circle(x + px(-43f), y + px(-12f), px(13f))
                shapes.circle(x + px(43f), y + px(-12f), px(13f))
                shapes.color = highlight
                shapes.circle(x + px(-43f), y + px(-10f), px(8f))
                shapes.circle(x + px(43f), y + px(-10f), px(8f))
                shapes.color = gold
                shapes.triangle(x + px(-21f), y + px(45f), x + px(-37f), y + px(82f), x + px(-3f), y + px(59f))
                shapes.triangle(x + px(3f), y + px(59f), x + px(37f), y + px(82f), x + px(21f), y + px(45f))
            }
            2 -> {
                shapes.color = enemyDark
                shapes.triangle(x + px(-35f), y + px(31f), x + px(-91f), y + px(73f), x + px(-57f), y + px(-22f))
                shapes.triangle(x + px(57f), y + px(-22f), x + px(91f), y + px(73f), x + px(35f), y + px(31f))
                shapes.color = highlight
                shapes.triangle(x + px(-43f), y + px(14f), x + px(-75f), y + px(55f), x + px(-50f), y + px(-10f))
                shapes.triangle(x + px(50f), y + px(-10f), x + px(75f), y + px(55f), x + px(43f), y + px(14f))
            }
            else -> {
                shapes.color = outline
                shapes.triangle(x + px(-35f), y + px(37f), x + px(-55f), y + px(99f), x + px(-7f), y + px(61f))
                shapes.triangle(x + px(7f), y + px(61f), x + px(55f), y + px(99f), x + px(35f), y + px(37f))
                shapes.color = gold
                shapes.triangle(x + px(-33f), y + px(43f), x + px(-46f), y + px(84f), x + px(-13f), y + px(59f))
                shapes.triangle(x + px(13f), y + px(59f), x + px(46f), y + px(84f), x + px(33f), y + px(43f))
                shapes.color = violet
                shapes.circle(x, y + px(65f), px(9f))
            }
        }

        // Expression: brow shadows, glowing eyes and a simple muzzle.
        shapes.color = enemyDark
        shapes.ellipse(x + px(-36f), y + px(5f), px(29f), px(35f))
        shapes.ellipse(x + px(7f), y + px(5f), px(29f), px(35f))
        shapes.color = eyeWhite
        shapes.ellipse(x + px(-31f), y + px(10f), px(19f), px(23f))
        shapes.ellipse(x + px(12f), y + px(10f), px(19f), px(23f))
        shapes.color = outline
        shapes.ellipse(x + px(-25f), y + px(15f), px(9f), px(15f))
        shapes.ellipse(x + px(17f), y + px(15f), px(9f), px(15f))
        shapes.color = Color.WHITE
        shapes.circle(x + px(-22f), y + px(25f), px(3f))
        shapes.circle(x + px(20f), y + px(25f), px(3f))
        shapes.color = enemyDark
        shapes.ellipse(x + px(-12f), y + px(-21f), px(24f), px(14f))
        shapes.color = gold
        shapes.circle(x, y + px(57f), px(7f))
        shapes.color = goldLight
        shapes.circle(x - px(2f), y + px(59f), px(2.5f))
        if (hit) {
            shapes.color = hitGlow
            shapes.circle(x, y + px(7f), px(5f))
        }
    }
}
