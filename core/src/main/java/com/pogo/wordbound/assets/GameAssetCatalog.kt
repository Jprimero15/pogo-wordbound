package com.pogo.wordbound.assets

import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.assets.loaders.TextureLoader
import com.badlogic.gdx.graphics.Texture

/** One async queue for all runtime textures used by the illustrated game. */
internal object GameAssetCatalog {
    private val texturePaths = listOf(
        "images/illustrated/backdrop-ruins.jpg",
        "images/illustrated/pogo-hero.png",
        "images/illustrated/enemy-shadow-wolf.png",
        "images/illustrated/enemy-mossback.png",
        "images/illustrated/enemy-duskwing.png",
        "images/illustrated/enemy-thornroot.png",
        "images/illustrated/portrait-pogo.png",
        "images/illustrated/portrait-shadow-wolf.png",
        "images/illustrated/portrait-mossback.png",
        "images/illustrated/portrait-duskwing.png",
        "images/illustrated/portrait-thornroot.png",
        "images/effects/slash-01.png",
        "images/effects/star-01.png",
        "images/illustrated/board-frame-ornate.png",
        "images/illustrated/ui/tile-ivory.png",
        "images/illustrated/ui/tile-ivory-pressed.png",
        "images/illustrated/ui/tile-gold-selected.png",
        "images/illustrated/ui/tile-tray.png",
        "images/illustrated/ui/word-tray-bar.png",
        "images/illustrated/ui/btn-attack-green.png",
        "images/illustrated/ui/btn-attack-green-pressed.png",
        "images/illustrated/ui/btn-attack-ready-glow.png",
        "images/illustrated/ui/btn-blue-bevel.png",
        "images/illustrated/ui/btn-blue-bevel-pressed.png",
        "images/illustrated/ui/btn-pause-round.png",
        "images/illustrated/ui/nameplate-hero.png",
        "images/illustrated/ui/nameplate-enemy.png",
        "images/illustrated/ui/chapter-badge.png",
        "images/illustrated/ui/wave-score-pill.png",
        "images/illustrated/ui/words-counter-panel.png",
        "images/illustrated/ui/hp-bar-track.png",
        "images/illustrated/ui/hp-bar-green.png",
        "images/illustrated/ui/hp-bar-red.png",
        "images/illustrated/ui/icon-crossed-swords.png",
        "images/illustrated/ui/icon-refresh.png",
        "images/illustrated/ui/word-glow-streak.png",
        "images/illustrated/ui/panel-modal-ornate.png",
        "images/ui/round_brown_dark.png"
    )

    fun enqueue(manager: AssetManager) {
        val parameters = TextureLoader.TextureParameter().apply {
            genMipMaps = true
            minFilter = Texture.TextureFilter.MipMapLinearLinear
            magFilter = Texture.TextureFilter.Linear
            wrapU = Texture.TextureWrap.ClampToEdge
            wrapV = Texture.TextureWrap.ClampToEdge
        }
        texturePaths.forEach { path ->
            if (!manager.isLoaded(path)) manager.load(path, Texture::class.java, parameters)
        }
    }
}
