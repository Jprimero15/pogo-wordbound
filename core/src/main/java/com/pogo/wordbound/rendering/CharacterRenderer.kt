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


    /**
     * Side-on 2.5D duel pose. Positive local X is the direction the character
     * faces; the hero faces right while the enemy mirrors toward the left.
     * The layered silhouette, cheek mask, muzzle, scarf and tail are all vector
     * geometry, so the artwork remains crisp at every viewport scale.
     */
    fun drawHeroDuel(
        shapes: ShapeRenderer,
        cx: Float,
        cy: Float,
        scale: Float,
        elapsed: Float,
        hit: Boolean
    ) {
        val bob = sin(elapsed * 2.35f) * 2.2f
        val recoil = if (hit) sin(elapsed * 48f) * 3.5f else 0f
        val s = scale.coerceAtLeast(0.1f)
        fun x(v: Float) = cx + (v + recoil) * s
        fun y(v: Float) = cy + v * s + bob
        fun oval(px: Float, py: Float, w: Float, h: Float, color: Color) {
            shapes.color = color
            shapes.ellipse(x(px) - w * s * 0.5f, y(py) - h * s * 0.5f, w * s, h * s)
        }
        fun circle(px: Float, py: Float, radius: Float, color: Color) {
            shapes.color = color
            shapes.circle(x(px), y(py), radius * s)
        }
        fun tri(ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float, color: Color) {
            shapes.color = color
            shapes.triangle(x(ax), y(ay), x(bx), y(by), x(cx), y(cy))
        }

        // A curled, banded red-panda tail anchors the silhouette behind Pogo.
        oval(-49f, -72f, 124f, 18f, characterShadow)
        oval(-67f, -34f, 76f, 45f, outline)
        oval(-65f, -32f, 66f, 37f, furShadow)
        oval(-80f, -31f, 17f, 32f, cream)
        oval(-58f, -30f, 17f, 34f, furLight)
        oval(-36f, -34f, 16f, 35f, cream)
        oval(-16f, -37f, 18f, 30f, fur)

        // Feet, torso and a softly shaded belly patch.
        oval(-21f, -66f, 41f, 25f, outline)
        oval(17f, -66f, 40f, 25f, outline)
        oval(-20f, -63f, 33f, 17f, furShadow)
        oval(17f, -63f, 33f, 17f, furShadow)
        oval(-7f, -31f, 96f, 82f, outline)
        oval(-5f, -28f, 88f, 76f, furShadow)
        oval(-1f, -23f, 79f, 69f, fur)
        oval(-3f, -20f, 59f, 60f, furLight)
        oval(4f, -35f, 52f, 45f, creamShadow)
        oval(7f, -31f, 46f, 40f, cream)

        // Near arm and layered scarf with a trailing end.
        oval(26f, -20f, 29f, 42f, outline)
        oval(28f, -17f, 22f, 34f, furLight)
        tri(-2f, 4f, -35f, -24f, -11f, -37f, outline)
        tri(-1f, 1f, -29f, -24f, -8f, -29f, scarf)
        oval(5f, -4f, 69f, 27f, outline)
        oval(6f, -1f, 63f, 20f, scarf)
        oval(28f, -3f, 18f, 15f, scarfLight)
        circle(29f, -2f, 7f, gold)
        circle(27f, 0f, 3f, goldLight)

        // Back and near ear, rounded head silhouette, then the forward muzzle.
        oval(-9f, 75f, 31f, 39f, outline)
        oval(24f, 77f, 34f, 41f, outline)
        oval(-8f, 77f, 23f, 31f, furShadow)
        oval(24f, 79f, 26f, 34f, fur)
        oval(-8f, 80f, 11f, 17f, creamShadow)
        oval(24f, 83f, 13f, 18f, creamShadow)
        oval(6f, 39f, 81f, 83f, outline)
        oval(8f, 42f, 73f, 76f, furShadow)
        oval(11f, 44f, 66f, 69f, fur)
        oval(-4f, 62f, 25f, 34f, furLight)
        oval(16f, 22f, 57f, 42f, creamShadow)
        oval(22f, 25f, 49f, 35f, cream)
        tri(-18f, 77f, -20f, 103f, 1f, 84f, furLight)
        tri(1f, 85f, 17f, 105f, 20f, 78f, furGlow)
        tri(35f, 32f, 48f, 18f, 51f, 39f, cream)

        // A single visible eye and brow establish the right-facing profile.
        oval(28f, 53f, 22f, 27f, outlineSoft)
        oval(31f, 54f, 15f, 20f, eyeWhite)
        oval(36f, 54f, 7f, 14f, dark)
        circle(38f, 61f, 2.7f, Color.WHITE)
        tri(17f, 70f, 35f, 74f, 43f, 67f, furShadow)
        oval(53f, 25f, 25f, 18f, creamShadow)
        oval(58f, 29f, 19f, 13f, cream)
        oval(68f, 31f, 11f, 8f, outline)
        circle(70f, 34f, 2f, goldLight)
        // Small freckles and a bright scarf clasp add readable facial detail.
        circle(44f, 15f, 1.8f, furShadow)
        circle(49f, 12f, 1.5f, furShadow)
        circle(16f, -3f, 2.8f, gold)

        // Fine vector detailing: ear insets, cheek markings, scarf stitching,
        // and small paw highlights make the side-on silhouette read as a
        // finished illustrated character rather than stacked basic shapes.
        oval(-8f, 80f, 10f, 16f, outlineSoft)
        oval(24f, 82f, 11f, 17f, furGlow)
        oval(43f, 10f, 3.5f, 3.5f, furShadow)
        oval(48f, 7f, 2.8f, 2.8f, furShadow)
        oval(-19f, -62f, 17f, 4f, furLight)
        oval(17f, -62f, 17f, 4f, furLight)
        for (stitch in 0..3) {
            circle(-12f + stitch * 9f, -1f + sin(elapsed * 2f + stitch) * 0.6f, 1.15f, goldLight)
        }
        tri(-37f, 39f, -31f, 48f, -25f, 40f, furGlow)
        tri(-42f, 30f, -35f, 38f, -29f, 30f, furGlow)
        oval(53f, 20f, 8f, 4f, cream)
        if (hit) {
            circle(31f, 47f, 4f + sin(elapsed * 37f) * 1.1f, hitGlow)
        }
    }

    /** Mirrored moss-and-root creature in a left-facing profile. */
    fun drawEnemyDuel(
        shapes: ShapeRenderer,
        cx: Float,
        cy: Float,
        scale: Float,
        variant: Int,
        elapsed: Float,
        hit: Boolean
    ) {
        val s = scale.coerceAtLeast(0.1f)
        val sway = if (hit) sin(elapsed * 42f) * 4.2f else sin(elapsed * 2.7f) * 1.5f
        val lift = sin(elapsed * 2.1f + 0.8f) * 1.8f
        val facing = -1f
        fun x(v: Float) = cx + (v + sway) * s * facing
        fun y(v: Float) = cy + v * s + lift
        fun oval(px: Float, py: Float, w: Float, h: Float, color: Color) {
            shapes.color = color
            shapes.ellipse(x(px) - w * s * 0.5f, y(py) - h * s * 0.5f, w * s, h * s)
        }
        fun circle(px: Float, py: Float, radius: Float, color: Color) {
            shapes.color = color
            shapes.circle(x(px), y(py), radius * s)
        }
        fun tri(ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float, color: Color) {
            shapes.color = color
            shapes.triangle(x(ax), y(ay), x(bx), y(by), x(cx), y(cy))
        }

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

        // Knotted roots trail behind the creature, emphasizing the mirrored pose.
        oval(-10f, -74f, 140f, 17f, characterShadow)
        tri(-30f, -39f, -84f, -77f, -51f, -24f, enemyDark)
        tri(-10f, -38f, -28f, -82f, 14f, -46f, enemyShadow)
        tri(-57f, -17f, -92f, -54f, -49f, -43f, enemyDark)
        oval(-3f, -35f, 112f, 65f, outline)
        oval(0f, -30f, 103f, 59f, enemyDark)
        oval(3f, -25f, 91f, 54f, base)
        oval(13f, -20f, 59f, 51f, highlight)
        oval(19f, -18f, 33f, 34f, enemyGlow)

        // A shoulder guard and bark plates sit behind the face.
        tri(-16f, 4f, -37f, 50f, 9f, 23f, enemyDark)
        tri(-22f, 12f, -31f, 43f, 1f, 25f, highlight)
        tri(-47f, 0f, -66f, 37f, -24f, 24f, outline)
        tri(-45f, 4f, -58f, 29f, -26f, 20f, gold)

        // Side-profile head with a forward brow, snout and single visible eye.
        oval(-13f, 78f, 34f, 39f, outline)
        oval(-12f, 80f, 25f, 31f, base)
        tri(-35f, 87f, -52f, 117f, -20f, 96f, enemyDark)
        tri(-21f, 91f, -28f, 113f, -3f, 98f, highlight)
        oval(17f, 43f, 83f, 78f, outline)
        oval(18f, 46f, 75f, 72f, enemyDark)
        oval(21f, 48f, 67f, 64f, base)
        oval(30f, 62f, 40f, 39f, highlight)
        oval(49f, 36f, 44f, 28f, base)
        oval(55f, 37f, 34f, 21f, enemyLight)

        // Thorn crest and small moss plates break the head's silhouette.
        tri(-8f, 75f, -18f, 112f, 7f, 87f, enemyDark)
        tri(7f, 82f, 18f, 117f, 27f, 83f, gold)
        tri(-35f, 70f, -50f, 100f, -21f, 82f, enemyShadow)
        oval(-31f, 55f, 18f, 16f, marshHighlight)
        oval(-5f, 31f, 13f, 12f, enemyGlow)

        // The eye looks toward Pogo; nose and jaw project to the left.
        oval(30f, 57f, 23f, 28f, enemyDark)
        oval(34f, 58f, 15f, 20f, eyeWhite)
        oval(39f, 58f, 7f, 14f, outline)
        circle(41f, 65f, 2.4f, Color.WHITE)
        tri(18f, 75f, 36f, 79f, 46f, 72f, enemyDark)
        oval(69f, 40f, 12f, 9f, outline)
        circle(71f, 43f, 1.8f, goldLight)
        oval(49f, 23f, 29f, 17f, enemyDark)
        tri(31f, 21f, 51f, 13f, 63f, 22f, outline)
        oval(8f, 3f, 28f, 23f, enemyShadow)
        circle(-1f, 8f, 3f, gold)

        // Layered bark armor, moss freckles and bioluminescent root veins
        // add a more authored woodland-creature finish while staying vector-only.
        tri(-55f, -4f, -75f, 18f, -39f, 13f, enemyDark)
        tri(-51f, -1f, -66f, 13f, -40f, 10f, highlight)
        tri(-22f, -36f, -34f, -54f, -7f, -46f, enemyShadow)
        tri(7f, -42f, 18f, -57f, 28f, -39f, enemyDark)
        oval(4f, -29f, 31f, 7f, enemyGlow)
        oval(-21f, 55f, 5f, 9f, highlight)
        circle(-33f, 48f, 2.2f, enemyGlow)
        circle(-27f, 42f, 1.6f, enemyGlow)
        circle(2f, 15f, 2.1f, goldLight)
        circle(8f, 11f, 1.4f, goldLight)
        tri(-3f, 104f, 2f, 119f, 11f, 101f, enemyGlow)
        if (variant % 4 == 1) {
            // Marsh form: reed fronds and a small seed-pod ornament.
            tri(-40f, 92f, -58f, 126f, -29f, 104f, marshHighlight)
            circle(-45f, 95f, 3f, gold)
        } else if (variant % 4 == 2) {
            // Dusk form: feather-like crown tips and a cool luminous marking.
            tri(-28f, 91f, -43f, 122f, -11f, 101f, duskHighlight)
            circle(-12f, 49f, 3f, duskHighlight)
        } else if (variant % 4 == 3) {
            // Briar form: a faceted crest and violet rune-like eye glint.
            tri(-24f, 96f, -35f, 125f, -4f, 104f, briarHighlight)
            circle(7f, 49f, 2.8f, briarHighlight)
        }
        if (hit) {
            circle(31f, 49f, 4.5f + sin(elapsed * 39f) * 1.2f, hitGlow)
        }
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
