package com.pogo.wordbound.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.utils.Disposable

/** Shared, locally bundled CC0 Kenney sound cues. Missing codecs never block gameplay. */
internal class GameAudioSfx : Disposable {
    private val owned = ArrayList<Sound>()
    private val click = load("ui-click.ogg")
    private val select = load("ui-select.ogg")
    private val drop = load("ui-drop.ogg")
    private val errorTone = load("ui-error.ogg")
    private val confirm = load("ui-confirm.ogg")
    private val punch = load("impact-punch.ogg")
    private val magic = load("impact-bell.ogg")

    private fun load(file: String): Sound? = try {
        Gdx.audio.newSound(Gdx.files.internal("audio/sfx/$file")).also(owned::add)
    } catch (error: Exception) {
        Gdx.app.error("PogoAudio", "Could not load optional sound $file; continuing silently.", error)
        null
    }

    private fun play(sound: Sound?, volume: Float) {
        sound?.play(volume.coerceIn(0f, 1f))
    }

    fun uiClick() = play(click, 0.34f)
    fun selectTile() = play(select, 0.40f)
    fun undoTile() = play(drop, 0.40f)
    fun error() = play(errorTone, 0.46f)
    fun heal() = play(confirm, 0.48f)
    fun victory() = play(confirm, 0.62f)
    fun back() = play(drop, 0.40f)
    fun attack() = play(punch, 0.62f)
    fun spell() = play(magic, 0.58f)
    fun defeat() = play(punch, 0.72f)

    override fun dispose() {
        owned.forEach(Sound::dispose)
        owned.clear()
    }
}
