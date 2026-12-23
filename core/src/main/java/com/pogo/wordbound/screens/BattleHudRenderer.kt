package com.pogo.wordbound.screens

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.ui.BattleSceneLayout
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.GameUiTheme
import com.pogo.wordbound.ui.WordTrayLayout
import java.util.Locale

/** Renderer and string policy for the fixed battle HUD. */
internal class BattleHudRenderer(
    private val engine: BattleEngine,
    private val font: BitmapFont,
    private val displayFont: BitmapFont,
    private val theme: GameUiTheme
) {
    private val parchmentBright = Color(1.00f, 0.97f, 0.88f, 1f)
    private val pureWhite = Color(1f, 1f, 1f, 1f)
    private val gold = Color(1.00f, 0.82f, 0.36f, 1f)
    private val goldBright = Color(1.00f, 0.92f, 0.56f, 1f)
    private val red = Color(1.00f, 0.50f, 0.44f, 1f)
    private val textShadow = Color(0.03f, 0.015f, 0.008f, 0.82f)

    fun draw(
        batch: SpriteBatch,
        overlay: BattleOverlay,
        status: String,
        statusColor: Color,
        topLift: Float,
        shownHeroHealth: Float,
        shownEnemyHealth: Float
    ) {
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

        if (overlay != BattleOverlay.NONE) return

        if (engine.selectedWord.isEmpty()) {
            GameFonts.drawMidlineCentered(
                batch, displayFont, "BUILD YOUR WORD",
                240f, WordTrayLayout.CENTER_Y, 310f, 0.90f, gold, textShadow
            )
        }

        theme.drawStatusBacking(
            batch, BattleSceneLayout.STATUS_PANEL_X, BattleSceneLayout.STATUS_PANEL_Y,
            BattleSceneLayout.STATUS_PANEL_WIDTH, BattleSceneLayout.STATUS_PANEL_HEIGHT
        )
        GameFonts.drawMidlineCentered(
            batch, displayFont, statusLine(status),
            240f, BattleSceneLayout.STATUS_PANEL_Y + BattleSceneLayout.STATUS_PANEL_HEIGHT / 2f,
            BattleSceneLayout.STATUS_PANEL_WIDTH - 12f,
            if (engine.canSubmitWord) 1.06f else 0.82f,
            statusDisplayColor(statusColor), textShadow, 1.5f
        )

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
    }

    private fun statusLine(fallback: String): String = when {
        engine.heavyStrikeWarning && engine.selectedWord.isEmpty() -> "WARNING: HEAVY STRIKE NEXT TURN"
        engine.selectedWordAlreadyUsed -> "ALREADY USED THIS FIGHT"
        engine.canSubmitWord -> "${engine.selectedWord}  •  ${engine.pendingDamage} DMG!"
        engine.selectedWord.isNotEmpty() && engine.selectedWord.length < 3 ->
            "ADD ${3 - engine.selectedWord.length} MORE LETTER${if (3 - engine.selectedWord.length == 1) "" else "S"}"
        engine.selectedWord.isNotEmpty() -> "NOT IN WORD LIST"
        engine.combo > 0 -> "COMBO x${engine.combo}  •  $fallback"
        else -> fallback
    }

    private fun statusDisplayColor(fallback: Color): Color = when {
        engine.heavyStrikeWarning && engine.selectedWord.isEmpty() -> red
        engine.selectedWordAlreadyUsed -> red
        engine.canSubmitWord -> goldBright
        engine.selectedWord.isNotEmpty() && engine.selectedWord.length < 3 -> parchmentBright
        engine.selectedWord.isNotEmpty() -> red
        else -> fallback
    }

    private fun chapterName(wave: Int): String = when ((wave - 1) / BattleEngine.WAVES_PER_CHAPTER) {
        0 -> "Forgotten Ruins"
        1 -> "Rootbound Marsh"
        2 -> "Sunken Library"
        else -> "Moonlit Spire"
    }
}
