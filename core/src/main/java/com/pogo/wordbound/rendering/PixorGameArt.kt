package com.pogo.wordbound.rendering

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.utils.Disposable
import kotlin.math.floor

/**
 * Bundled CC0 Pixor sprites. The source models are low-poly 3D renders exported
 * as three-quarter sprite sheets; the game uses the East/West rows so combatants
 * face one another. Assets are loaded once and shared by both screens.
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

    private val hero = load("red-panda-villager-64.png", 64, 8, 16)
    private val mushroom = load("mushroom-man-48.png", 48, 6, 16)
    private val frog = load("frog-32.png", 32, 6, 16)
    private val birch = load("birch-tree-112.png", 112, 16, 8)
    private val bush = load("bush-56.png", 56, 12, 8)

    private val white = Color.WHITE
    private val bossTint = Color(1f, 0.82f, 0.48f, 1f)
    private val duskTint = Color(0.78f, 0.84f, 1f, 1f)
    private val mossTint = Color(0.82f, 1f, 0.78f, 1f)
    private val foliageTint = Color(0.78f, 0.88f, 0.72f, 1f)

    private fun load(file: String, cell: Int, columns: Int, rows: Int): Sheet {
        val texture = Texture(Gdx.files.internal("images/2.5d/$file"))
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        check(texture.width == cell * columns && texture.height == cell * rows) {
            "Invalid Pixor sprite sheet $file: ${texture.width}x${texture.height}; " +
                "expected ${cell * columns}x${cell * rows}"
        }
        return Sheet(texture, TextureRegion.split(texture, cell, cell), cell)
    }

    /** Main-menu Pogo, three-quarter East-facing idle animation. */
    fun drawMenuCharacter(batch: SpriteBatch, elapsed: Float) {
        drawForestProps(batch, elapsed, menu = true)
        batch.color = white
        val blink = elapsed % 4.8f > 4.48f
        val directionRow = EAST + if (blink) 8 else 0
        val frame = floor(elapsed * 6f).toInt().mod(8)
        batch.draw(hero.frame(directionRow, frame), 135f, 466f, 210f, 210f)
        batch.color = white
    }

    /** Duel pair: hero faces East and the enemy faces West. */
    fun drawBattleCharacters(
        batch: SpriteBatch,
        elapsed: Float,
        wave: Int,
        heroHit: Boolean,
        enemyHit: Boolean,
        isBoss: Boolean
    ) {
        drawForestProps(batch, elapsed, menu = false)

        val heroBlink = elapsed % 5.1f > 4.82f
        val heroRow = EAST + if (heroBlink) 8 else 0
        val heroFrame = floor(elapsed * 6f).toInt().mod(8)
        val heroBob = kotlin.math.sin(elapsed * 2.2f).toFloat() * 1.8f
        val heroX = 69f + if (heroHit) 3f else 0f
        val heroY = 616f + heroBob + if (heroHit) 1.5f else 0f
        batch.color = if (heroHit) bossTint else white
        batch.draw(hero.frame(heroRow, heroFrame), heroX, heroY, 140f, 140f)

        val enemyUsesFrog = (wave - 1).mod(4) == 0 || (wave - 1).mod(4) == 2
        val enemyFrameCount = if (enemyUsesFrog) frog.columns else mushroom.columns
        val enemyFrame = floor(elapsed * if (enemyUsesFrog) 7f else 5f).toInt().mod(enemyFrameCount)
        val enemySprite = if (enemyUsesFrog) frog.frame(WEST, enemyFrame) else mushroom.frame(WEST, enemyFrame)
        val enemyTint = when {
            isBoss -> bossTint
            (wave - 1).mod(4) == 2 -> duskTint
            (wave - 1).mod(4) == 1 -> mossTint
            else -> white
        }
        val enemySize = if (isBoss) 148f else if (enemyUsesFrog) 122f else 132f
        val recoil = if (enemyHit) 3.5f else 0f
        val enemyBob = kotlin.math.sin(elapsed * 2.1f + 0.8f).toFloat() * 1.6f
        batch.color = enemyTint
        batch.draw(enemySprite, 342f - enemySize / 2f + recoil, 616f + enemyBob, enemySize, enemySize)
        batch.color = white
    }

    private fun drawForestProps(batch: SpriteBatch, elapsed: Float, menu: Boolean) {
        // East-facing tree sheets sway over 16 frames. Props are deliberately
        // behind characters and remain inside the woodland stage panels.
        val treeFrame = floor(elapsed * 4f).toInt().mod(birch.columns)
        val bushFrame = floor(elapsed * 5f).toInt().mod(bush.columns)
        if (menu) {
            batch.color = white
            // Keep source cells square; non-uniform scaling made the 2.5D
            // trees look pinched behind the menu character.
            batch.draw(birch.frame(EAST, treeFrame), 24f, 478f, 144f, 144f)
            batch.draw(birch.frame(WEST, treeFrame), 312f, 478f, 144f, 144f)
            batch.draw(bush.frame(EAST, bushFrame), 50f, 462f, 82f, 82f)
            batch.draw(bush.frame(WEST, bushFrame), 348f, 462f, 82f, 82f)
        } else {
            batch.color = foliageTint
            // A matched 2.5D tree/bush pair frames both fighters without
            // stretching the source cells or covering their silhouettes.
            batch.draw(birch.frame(EAST, treeFrame), 24f, 646f, 82f, 82f)
            batch.draw(birch.frame(WEST, treeFrame), 374f, 646f, 82f, 82f)
            batch.draw(bush.frame(EAST, bushFrame), 34f, 610f, 68f, 68f)
            batch.draw(bush.frame(WEST, bushFrame), 378f, 610f, 68f, 68f)
        }
        batch.color = white
    }

    override fun dispose() {
        listOf(hero.texture, mushroom.texture, frog.texture, birch.texture, bush.texture)
            .forEach(Texture::dispose)
    }

    private companion object {
        // Pixor sheet order: South, South-East, East, North-East, North,
        // North-West, West, South-West. The next eight rows are blink variants.
        const val EAST = 2
        const val WEST = 6
    }
}
