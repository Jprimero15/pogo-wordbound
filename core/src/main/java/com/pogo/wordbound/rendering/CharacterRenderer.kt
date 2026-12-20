package com.pogo.wordbound.rendering

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import kotlin.math.sin

/** Lightweight original character staging, isolated from screen and combat logic. */
internal object CharacterRenderer {
    private val outline = Color(0.16f, 0.09f, 0.07f, 1f)
    private val fur = Color(0.77f, 0.34f, 0.16f, 1f)
    private val furLight = Color(0.97f, 0.63f, 0.32f, 1f)
    private val cream = Color(0.98f, 0.89f, 0.73f, 1f)
    private val dark = Color(0.25f, 0.17f, 0.15f, 1f)
    private val scarf = Color(0.12f, 0.52f, 0.61f, 1f)
    private val gold = Color(0.98f, 0.73f, 0.32f, 1f)
    private val enemyGreen = Color(0.35f, 0.54f, 0.34f, 1f)
    private val enemyLight = Color(0.69f, 0.78f, 0.47f, 1f)
    private val enemyDark = Color(0.10f, 0.23f, 0.16f, 1f)
    private val eye = Color(1f, 0.99f, 0.87f, 1f)

    fun drawHero(shapes: ShapeRenderer, cx: Float, cy: Float, scale: Float, elapsed: Float, hit: Boolean) {
        val bob = sin(elapsed * 2.3f) * 3f
        val pulse = if (hit) sin(elapsed * 48f) * 4f else 0f
        val x = cx + pulse
        val y = cy + bob
        fun px(v: Float) = v * scale
        shapes.color = outline
        shapes.ellipse(x + px(-68f), y + px(-65f), px(91f), px(56f))
        shapes.color = fur
        shapes.ellipse(x + px(-62f), y + px(-59f), px(79f), px(45f))
        shapes.color = cream
        shapes.ellipse(x + px(-51f), y + px(-55f), px(12f), px(34f))
        shapes.ellipse(x + px(-29f), y + px(-54f), px(12f), px(32f))

        shapes.color = outline
        shapes.ellipse(x + px(-40f), y + px(-90f), px(34f), px(20f))
        shapes.ellipse(x + px(10f), y + px(-90f), px(34f), px(20f))
        shapes.color = scarf
        shapes.ellipse(x + px(-40f), y + px(-81f), px(83f), px(72f))
        shapes.color = gold
        shapes.rect(x + px(-29f), y + px(-39f), px(59f), px(5f))

        shapes.color = outline
        shapes.triangle(x + px(-36f), y + px(28f), x + px(-29f), y + px(80f), x + px(-3f), y + px(39f))
        shapes.triangle(x + px(17f), y + px(39f), x + px(43f), y + px(78f), x + px(48f), y + px(28f))
        shapes.color = furLight
        shapes.triangle(x + px(-30f), y + px(35f), x + px(-27f), y + px(66f), x + px(-9f), y + px(41f))
        shapes.triangle(x + px(24f), y + px(41f), x + px(39f), y + px(64f), x + px(40f), y + px(34f))
        shapes.color = fur
        shapes.circle(x + px(5f), y + px(23f), px(51f))
        shapes.color = cream
        shapes.ellipse(x + px(-22f), y + px(-5f), px(62f), px(43f))
        shapes.color = dark
        shapes.ellipse(x + px(-23f), y + px(10f), px(27f), px(22f))
        shapes.ellipse(x + px(13f), y + px(10f), px(27f), px(22f))
        shapes.color = eye
        shapes.circle(x + px(-9f), y + px(21f), px(5f))
        shapes.circle(x + px(27f), y + px(21f), px(5f))
        shapes.color = outline
        shapes.circle(x + px(-8f), y + px(21f), px(2.5f))
        shapes.circle(x + px(28f), y + px(21f), px(2.5f))
        shapes.circle(x + px(12f), y + px(1f), px(4f))
        shapes.color = gold
        shapes.triangle(x + px(-19f), y + px(-24f), x + px(28f), y + px(-19f), x + px(4f), y + px(-41f))
        shapes.circle(x + px(10f), y + px(-25f), px(4f))
    }

    fun drawEnemy(shapes: ShapeRenderer, cx: Float, cy: Float, scale: Float, variant: Int, hit: Boolean) {
        val x = cx + if (hit) sin(cx * 0.1f + cy) * 5f else 0f
        val y = cy
        val body = if (hit) gold else enemyGreen
        fun px(v: Float) = v * scale
        shapes.color = enemyDark
        shapes.triangle(x + px(-48f), y + px(20f), x + px(-37f), y + px(79f), x + px(-9f), y + px(31f))
        shapes.triangle(x + px(12f), y + px(31f), x + px(41f), y + px(79f), x + px(53f), y + px(20f))
        shapes.color = body
        shapes.circle(x, y + px(5f), px(51f))
        shapes.color = enemyLight
        when (variant % 4) {
            0 -> {
                shapes.triangle(x + px(-35f), y + px(39f), x + px(-51f), y + px(83f), x + px(-8f), y + px(54f))
                shapes.triangle(x + px(8f), y + px(54f), x + px(51f), y + px(83f), x + px(35f), y + px(39f))
            }
            1 -> {
                shapes.color = enemyDark
                shapes.circle(x + px(-39f), y + px(-15f), px(10f))
                shapes.circle(x + px(39f), y + px(-15f), px(10f))
            }
            2 -> {
                shapes.color = enemyDark
                shapes.triangle(x + px(-31f), y + px(27f), x + px(-86f), y + px(68f), x + px(-57f), y + px(-18f))
                shapes.triangle(x + px(31f), y + px(27f), x + px(86f), y + px(68f), x + px(57f), y + px(-18f))
            }
            else -> {
                shapes.color = gold
                shapes.triangle(x + px(-34f), y + px(39f), x + px(-48f), y + px(89f), x + px(-12f), y + px(49f))
                shapes.triangle(x + px(12f), y + px(49f), x + px(48f), y + px(89f), x + px(34f), y + px(39f))
            }
        }
        shapes.color = enemyLight
        shapes.circle(x + px(-21f), y + px(-23f), px(23f))
        shapes.circle(x + px(22f), y + px(-23f), px(23f))
        shapes.color = enemyDark
        shapes.circle(x + px(-17f), y + px(19f), px(7f))
        shapes.circle(x + px(18f), y + px(19f), px(7f))
        shapes.color = eye
        shapes.circle(x + px(-16f), y + px(20f), px(3f))
        shapes.circle(x + px(19f), y + px(20f), px(3f))
        shapes.color = gold
        shapes.circle(x, y + px(55f), px(7f))
    }
}
