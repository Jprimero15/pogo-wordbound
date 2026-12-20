package com.pogo.wordbound.assets

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.utils.Disposable

/**
 * Shared GPU art for the game session.
 *
 * Production PNGs are loaded when present. Small generated 2D fallback textures
 * keep the game playable in source checkouts before the optional art bundle is installed.
 */
class GameAssets : Disposable {
    val pogoSheet = loadTexture("sprites/pogo-sheet.png", ::createFallbackPogoSheet)
    val brambleSlime = loadTexture("sprites/bramble-slime.png", ::createFallbackSlime)
    val uiAtlas = loadTexture("ui/ui-atlas.png", ::createFallbackUiAtlas)

    private val pogoFrames: Array<Array<TextureRegion>> =
        TextureRegion.split(pogoSheet, pogoSheet.width / 4, pogoSheet.height / 2)

    val pogoIdle = Animation(
        0.38f,
        arrayOf(pogoFrames[0][0], pogoFrames[0][1])
    ).apply { playMode = Animation.PlayMode.PINGPONG }

    val pogoRun = Animation(
        0.12f,
        arrayOf(pogoFrames[0][2], pogoFrames[0][3])
    ).apply { playMode = Animation.PlayMode.LOOP }

    val pogoAttack = Animation(
        0.11f,
        arrayOf(pogoFrames[0][2], pogoFrames[1][0], pogoFrames[0][3])
    )

    val pogoHit = Animation(
        0.16f,
        arrayOf(pogoFrames[1][1], pogoFrames[1][2])
    )

    val pogoVictory = Animation(
        0.22f,
        arrayOf(pogoFrames[1][3], pogoFrames[0][1])
    ).apply { playMode = Animation.PlayMode.PINGPONG }

    val letterTile = TextureRegion(uiAtlas, 0, 0, 144, 88)
    val selectedLetterTile = TextureRegion(uiAtlas, 148, 0, 144, 88)
    val wordSlot = TextureRegion(uiAtlas, 298, 2, 64, 64)
    val attackButton = TextureRegion(uiAtlas, 2, 98, 240, 72)
    val clearButton = TextureRegion(uiAtlas, 246, 98, 192, 72)
    val woodPanel = TextureRegion(uiAtlas, 2, 178, 256, 128)

    init {
        listOf(pogoSheet, brambleSlime, uiAtlas).forEach {
            it.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }

    override fun dispose() {
        pogoSheet.dispose()
        brambleSlime.dispose()
        uiAtlas.dispose()
    }

    companion object {
        private fun loadTexture(path: String, fallback: () -> Pixmap): Texture {
            val handle = Gdx.files.internal(path)
            if (handle.exists()) return Texture(handle)
            val pixmap = fallback()
            return try {
                Texture(pixmap)
            } finally {
                pixmap.dispose()
            }
        }

        private fun createFallbackPogoSheet(): Pixmap {
            val p = Pixmap(320, 216, Pixmap.Format.RGBA8888)
            p.setBlending(Pixmap.Blending.None)
            p.setColor(0f, 0f, 0f, 0f)
            p.fill()
            for (row in 0 until 2) for (column in 0 until 4) {
                val ox = column * 80
                val oy = row * 108
                val bob = if (column % 2 == 0) 0 else 2
                val lean = if (column == 3 || (row == 1 && column == 0)) 5 else 0
                p.setColor(0.28f, 0.12f, 0.08f, 1f)
                p.fillCircle(ox + 23 + lean, oy + 30 + bob, 21)
                p.setColor(0.82f, 0.29f, 0.11f, 1f)
                p.fillCircle(ox + 25 + lean, oy + 31 + bob, 17)
                p.setColor(0.95f, 0.52f, 0.22f, 1f)
                p.fillCircle(ox + 44 + lean, oy + 43 + bob, 24)
                p.fillTriangle(ox + 26 + lean, oy + 56 + bob, ox + 30 + lean, oy + 91 + bob, ox + 45 + lean, oy + 62 + bob)
                p.fillTriangle(ox + 52 + lean, oy + 60 + bob, ox + 67 + lean, oy + 88 + bob, ox + 71 + lean, oy + 54 + bob)
                p.setColor(0.97f, 0.88f, 0.70f, 1f)
                p.fillCircle(ox + 48 + lean, oy + 35 + bob, 13)
                p.setColor(0.24f, 0.16f, 0.13f, 1f)
                p.fillCircle(ox + 42 + lean, oy + 46 + bob, 5)
                p.fillCircle(ox + 59 + lean, oy + 46 + bob, 5)
                p.setColor(1f, 0.96f, 0.84f, 1f)
                p.fillCircle(ox + 43 + lean, oy + 47 + bob, 2)
                p.fillCircle(ox + 60 + lean, oy + 47 + bob, 2)
                p.setColor(0.04f, 0.38f, 0.42f, 1f)
                p.fillTriangle(ox + 29 + lean, oy + 27 + bob, ox + 64 + lean, oy + 24 + bob, ox + 49 + lean, oy + 8 + bob)
                p.setColor(0.83f, 0.61f, 0.23f, 1f)
                p.fillCircle(ox + 49 + lean, oy + 24 + bob, 3)
            }
            return p
        }

        private fun createFallbackSlime(): Pixmap {
            val p = Pixmap(256, 192, Pixmap.Format.RGBA8888)
            p.setBlending(Pixmap.Blending.None)
            p.setColor(0f, 0f, 0f, 0f)
            p.fill()
            p.setColor(0.08f, 0.18f, 0.27f, 1f)
            p.fillCircle(128, 116, 69)
            p.setColor(0.22f, 0.59f, 0.78f, 1f)
            p.fillCircle(128, 118, 61)
            p.fillTriangle(73, 133, 87, 184, 108, 143)
            p.fillTriangle(145, 144, 173, 184, 189, 128)
            p.setColor(0.73f, 0.88f, 0.86f, 1f)
            p.fillCircle(104, 124, 9)
            p.fillCircle(153, 124, 9)
            p.setColor(0.03f, 0.10f, 0.16f, 1f)
            p.fillCircle(106, 123, 4)
            p.fillCircle(155, 123, 4)
            p.setColor(0.05f, 0.17f, 0.25f, 1f)
            p.drawLine(115, 91, 141, 91)
            return p
        }

        private fun createFallbackUiAtlas(): Pixmap {
            val p = Pixmap(512, 320, Pixmap.Format.RGBA8888)
            p.setBlending(Pixmap.Blending.None)
            p.setColor(0f, 0f, 0f, 0f)
            p.fill()
            rounded(p, 2, 2, 140, 84, 13, 0.70f, 0.42f, 0.19f)
            rounded(p, 8, 7, 128, 72, 9, 0.98f, 0.89f, 0.66f)
            rounded(p, 150, 2, 140, 84, 13, 0.96f, 0.65f, 0.20f)
            rounded(p, 156, 7, 128, 72, 9, 1f, 0.89f, 0.48f)
            rounded(p, 298, 2, 64, 64, 9, 0.30f, 0.17f, 0.08f)
            rounded(p, 2, 98, 240, 72, 18, 0.08f, 0.31f, 0.14f)
            rounded(p, 8, 103, 228, 62, 15, 0.18f, 0.68f, 0.31f)
            rounded(p, 246, 98, 192, 72, 17, 0.08f, 0.20f, 0.47f)
            rounded(p, 252, 103, 180, 62, 14, 0.19f, 0.51f, 0.83f)
            rounded(p, 2, 178, 256, 128, 15, 0.23f, 0.13f, 0.07f)
            return p
        }

        private fun rounded(
            p: Pixmap, x: Int, y: Int, w: Int, h: Int, r: Int,
            red: Float, green: Float, blue: Float
        ) {
            p.setColor(red, green, blue, 1f)
            p.fillRectangle(x + r, y, w - 2 * r, h)
            p.fillRectangle(x, y + r, w, h - 2 * r)
            p.fillCircle(x + r, y + r, r)
            p.fillCircle(x + w - r, y + r, r)
            p.fillCircle(x + r, y + h - r, r)
            p.fillCircle(x + w - r, y + h - r, r)
        }
    }
}
