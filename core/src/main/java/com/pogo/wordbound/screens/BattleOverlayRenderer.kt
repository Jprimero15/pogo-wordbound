package com.pogo.wordbound.screens

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.progression.GameProgress
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.GameUiTheme

internal enum class BattleOverlay { NONE, VICTORY, DEFEAT, PAUSE }

/** Owns the dimmed modal surface and the victory, defeat and pause presentation. */
internal class BattleOverlayRenderer(
    private val font: BitmapFont,
    private val displayFont: BitmapFont,
    private val progress: GameProgress
) {
    private val gold = Color(1.00f, 0.82f, 0.36f, 1f)
    private val goldBright = Color(1.00f, 0.92f, 0.56f, 1f)
    private val green = Color(0.54f, 0.98f, 0.62f, 1f)
    private val parchmentBright = Color(1.00f, 0.97f, 0.88f, 1f)
    private val textShadow = Color(0.03f, 0.015f, 0.008f, 0.82f)
    private val fadeText = Color(Color.WHITE)
    private val fadeShadow = Color(textShadow)

    fun drawPanel(batch: SpriteBatch, theme: GameUiTheme, elapsed: Float) {
        val fade = (elapsed / 0.20f).coerceIn(0f, 1f)
        theme.drawOverlayDimmer(
            batch, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, 0.68f * fade
        )
        val scale = 0.94f + fade * 0.06f
        val width = 396f * scale
        val height = 248f * scale
        theme.drawModalPanel(
            batch, 240f - width / 2f, 414f - height / 2f, width, height, fade
        )
    }

    private fun tinted(base: Color, fade: Float): Color =
        fadeText.set(base.r, base.g, base.b, base.a * fade)

    fun drawText(
        batch: SpriteBatch,
        overlay: BattleOverlay,
        defeatedEnemy: String,
        rewardGold: Int,
        rewardXp: Int,
        heroLevel: Int,
        levelUps: Int,
        elapsed: Float
    ) {
        if (overlay == BattleOverlay.NONE) return
        val fade = (elapsed / 0.20f).coerceIn(0f, 1f)
        fadeShadow.set(textShadow.r, textShadow.g, textShadow.b, textShadow.a * fade)
        when (overlay) {
            BattleOverlay.VICTORY -> {
                GameFonts.drawMidlineCentered(
                    batch, displayFont, "VICTORY!",
                    240f, 486f, 340f, 1.72f, tinted(goldBright, fade), fadeShadow
                )
                GameFonts.drawMidlineCentered(
                    batch, font, "$defeatedEnemy defeated",
                    240f, 448f, 340f, 0.98f, tinted(parchmentBright, fade), fadeShadow
                )
                GameFonts.drawMidlineCentered(
                    batch, displayFont, "REWARDS: +$rewardGold GOLD  •  +$rewardXp XP",
                    240f, 421f, 340f, 0.82f, tinted(gold, fade), fadeShadow
                )
                if (levelUps > 0) {
                    GameFonts.drawMidlineCentered(
                        batch, displayFont, "LEVEL UP! NOW LV $heroLevel",
                        240f, 397f, 340f, 0.86f, tinted(green, fade), fadeShadow
                    )
                }
            }
            BattleOverlay.PAUSE -> {
                GameFonts.drawMidlineCentered(
                    batch, displayFont, "PAUSED",
                    240f, 486f, 340f, 1.72f, tinted(goldBright, fade), fadeShadow
                )
                GameFonts.drawMidlineCentered(
                    batch, font, "Your journey is safely paused.",
                    240f, 448f, 340f, 0.90f, tinted(parchmentBright, fade), fadeShadow
                )
            }
            BattleOverlay.DEFEAT -> {
                GameFonts.drawMidlineCentered(
                    batch, displayFont, "THE JOURNEY ENDS",
                    240f, 486f, 340f, 1.32f, tinted(goldBright, fade), fadeShadow
                )
                GameFonts.drawMidlineCentered(
                    batch, font, "Pogo has fallen. Your discoveries remain.",
                    240f, 446f, 340f, 0.86f, tinted(parchmentBright, fade), fadeShadow
                )
                GameFonts.drawMidlineCentered(
                    batch, displayFont, "BEST WAVE ${progress.bestWave}  •  SCORE ${progress.bestScore}",
                    240f, 418f, 340f, 0.84f, tinted(gold, fade), fadeShadow
                )
            }
            BattleOverlay.NONE -> Unit
        }
    }
}
