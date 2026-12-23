package com.pogo.wordbound.screens

import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.pogo.wordbound.game.BattleEngine
import com.pogo.wordbound.ui.BoardTileLayout
import com.pogo.wordbound.ui.WordTrayLayout

/** Pointer-safe routing for board and tray gestures; combat rules remain in BattleEngine. */
internal class BattleInputController(
    private val engine: BattleEngine,
    private val viewport: ExtendViewport,
    private val offsetX: () -> Float,
    private val offsetY: () -> Float,
    private val inputEnabled: () -> Boolean,
    private val chooseTile: (Int) -> Unit,
    private val onBack: () -> Unit
) : InputAdapter() {
    private val touchPoint = Vector2()
    private val pressedTilesByPointer = HashMap<Int, Int>()

    fun isTilePressed(index: Int): Boolean = pressedTilesByPointer.values.any { it == index }

    fun clearPressedTiles() {
        pressedTilesByPointer.clear()
    }

    override fun keyDown(keycode: Int): Boolean {
        if (keycode != Input.Keys.BACK) return false
        onBack()
        return true
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        if (!inputEnabled() || engine.isGameOver) return false
        val local = unproject(screenX, screenY)
        val selected = engine.selectedIndices
        val trayOrder = WordTrayLayout.hitTest(local.x, local.y, selected.size)
        if (trayOrder != null) {
            chooseTile(selected[trayOrder])
            return true
        }

        val boardIndex = BoardTileLayout.hitTest(local.x, local.y)
        if (boardIndex != null) {
            pressedTilesByPointer[pointer] = boardIndex
            return true
        }
        return false
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val pressedIndex = pressedTilesByPointer.remove(pointer) ?: return false
        if (!inputEnabled() || engine.isGameOver) return false
        val local = unproject(screenX, screenY)
        if (BoardTileLayout.hitTest(local.x, local.y) == pressedIndex) {
            chooseTile(pressedIndex)
        }
        return true
    }

    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        pressedTilesByPointer.remove(pointer)
        return false
    }

    private fun unproject(screenX: Int, screenY: Int): Vector2 {
        touchPoint.set(screenX.toFloat(), screenY.toFloat())
        viewport.unproject(touchPoint)
        touchPoint.x -= offsetX()
        touchPoint.y -= offsetY()
        return touchPoint
    }
}
