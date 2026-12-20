package com.pogo.wordbound.assets

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.utils.Disposable

/**
 * Shared GPU assets for the entire game session.
 *
 * Textures are loaded once in PogoWordboundGame and remain alive while screens
 * are replaced. Sprite animation state/time stays screen-local.
 */
class GameAssets : Disposable {
    val pogoSheet = Texture(Gdx.files.internal("sprites/pogo-sheet.png"))
    val brambleSlime = Texture(Gdx.files.internal("sprites/bramble-slime.png"))
    val uiAtlas = Texture(Gdx.files.internal("ui/ui-atlas.png"))
    val forestStage = Texture(Gdx.files.internal("backgrounds/forest-stage.jpg"))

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

    // Atlas coordinates are authored in assets/ui/ui-atlas.png.
    val letterTile = TextureRegion(uiAtlas, 0, 0, 144, 88)
    val selectedLetterTile = TextureRegion(uiAtlas, 148, 0, 144, 88)
    val wordSlot = TextureRegion(uiAtlas, 298, 2, 64, 64)
    val attackButton = TextureRegion(uiAtlas, 2, 98, 240, 72)
    val clearButton = TextureRegion(uiAtlas, 246, 98, 192, 72)
    val woodPanel = TextureRegion(uiAtlas, 2, 178, 256, 128)

    init {
        listOf(pogoSheet, brambleSlime, uiAtlas, forestStage).forEach { texture ->
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }

    override fun dispose() {
        pogoSheet.dispose()
        brambleSlime.dispose()
        uiAtlas.dispose()
        forestStage.dispose()
    }
}
