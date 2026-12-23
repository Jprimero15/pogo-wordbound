package com.pogo.wordbound.screens

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.ui.BoardTileLayout
import com.pogo.wordbound.ui.GameFonts
import com.pogo.wordbound.ui.GameUiTheme
import com.pogo.wordbound.ui.WordTrayLayout
import kotlin.math.PI
import kotlin.math.sin

/** Owns selection, return, and consumed-cell refill flights independently of BattleScreen. */
internal class TileFlightAnimator(
    private val engine: BattleEngine,
    private val batch: SpriteBatch,
    private val theme: GameUiTheme,
    private val displayFont: BitmapFont,
    private val letterInk: Color,
    private val lightShadow: Color
) {
    private data class ReturnFlight(val startedAt: Float, val sourceX: Float, val sourceY: Float)
    private val selectionStarts = HashMap<Int, Float>()
    private val returnFlights = HashMap<Int, ReturnFlight>()
    private val refillStarts = HashMap<Int, Float>()

    fun startSelection(index: Int, elapsed: Float) {
        returnFlights.remove(index)
        selectionStarts[index] = elapsed
    }

    fun startReturn(index: Int, elapsed: Float, sourceX: Float, sourceY: Float) {
        selectionStarts.remove(index)
        returnFlights[index] = ReturnFlight(elapsed, sourceX, sourceY)
    }

    fun startRefill(indices: List<Int>, elapsed: Float) {
        indices.forEach { refillStarts[it] = elapsed }
    }

    fun isReturning(index: Int): Boolean = returnFlights.containsKey(index)

    fun refillDropOffset(index: Int, elapsed: Float): Float {
        val startedAt = refillStarts[index] ?: return 0f
        val progress = ((elapsed - startedAt) / 0.30f).coerceIn(0f, 1f)
        val eased = 1f - (1f - progress) * (1f - progress)
        val offset = (1f - eased) * 30f - sin(progress * PI).toFloat() * 5f
        if (progress >= 1f) refillStarts.remove(index)
        return offset
    }

    fun clearSelectionFlights() {
        selectionStarts.clear()
        returnFlights.clear()
    }

    fun draw(elapsed: Float, enabled: Boolean): Int {
        val selected = engine.selectedIndices
        if (!enabled || (selected.isEmpty() && returnFlights.isEmpty())) return 0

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
            val start = selectionStarts[index] ?: (elapsed - 0.5f)
            val progress = ((elapsed - start) / 0.30f).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
            val arc = sin(progress * PI).toFloat() * 34f
            val drawX = sourceX + (targetX - sourceX) * eased
            val drawY = sourceY + (trayY - sourceY) * eased + arc

            theme.drawWordTile(
                batch, targetX - slotWidth / 2f, trayY - slotHeight / 2f,
                slotWidth, slotHeight, selected = false
            )
            if (progress < 1f) {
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
                selectionStarts.remove(index)
            }
        }

        val iterator = returnFlights.entries.iterator()
        while (iterator.hasNext()) {
            val (index, flight) = iterator.next()
            val progress = ((elapsed - flight.startedAt) / 0.22f).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
            val targetX = BoardTileLayout.tileX(index) + BoardTileLayout.TILE_SIZE / 2f
            val targetY = BoardTileLayout.tileY(index) + BoardTileLayout.TILE_SIZE / 2f
            val drawX = flight.sourceX + (targetX - flight.sourceX) * eased
            val drawY = flight.sourceY + (targetY - flight.sourceY) * eased -
                sin(progress * PI).toFloat() * 12f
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
            if (progress >= 1f) iterator.remove()
        }
        batch.end()
        return batch.renderCalls
    }
}
