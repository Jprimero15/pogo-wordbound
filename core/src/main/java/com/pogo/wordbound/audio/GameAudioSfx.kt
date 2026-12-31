package com.pogo.wordbound.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Preferences
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.utils.Disposable

/** Shared, locally bundled CC0 Kenney sound cues with persisted player feedback settings. */
class GameAudioSfx(private val preferences: Preferences) : Disposable {
    private val owned = ArrayList<Sound>()
    private val click = load("ui-click.ogg")
    private val select = load("ui-select.ogg")
    private val drop = load("ui-drop.ogg")
    private val errorTone = load("ui-error.ogg")
    private val confirm = load("ui-confirm.ogg")
    private val punch = load("impact-punch.ogg")

    private val vibratorAvailable = runCatching {
        Gdx.input?.isPeripheralAvailable(Input.Peripheral.Vibrator) == true
    }.getOrDefault(false)

    // The amplitude-aware LibGDX overload falls back to ordinary vibration on
    // devices without amplitude control. Keep optional feedback fail-safe.
    private val hapticPulseGuard = HapticPulseGuard(
        vibrate = { duration, amplitude ->
            val input = Gdx.input ?: throw IllegalStateException("LibGDX input is unavailable.")
            input.vibrate(duration, amplitude, true)
        },
        onFailure = { error ->
            Gdx.app?.error(
                "PogoAudio",
                "Device haptics failed; disabling vibration for this session.",
                error
            )
        }
    )

    init {
        if (!vibratorAvailable) {
            Gdx.app?.log("PogoAudio", "The active input backend did not report a vibrator.")
        }
    }

    var isMuted: Boolean = preferences.getBoolean(KEY_MUTED, false)
        private set

    var hapticsEnabled: Boolean = preferences.getBoolean(KEY_HAPTICS, false)
        private set

    private fun load(file: String): Sound? = try {
        Gdx.audio.newSound(Gdx.files.internal("audio/sfx/$file")).also(owned::add)
    } catch (error: Exception) {
        Gdx.app.error("PogoAudio", "Could not load optional sound $file; continuing silently.", error)
        null
    }

    private fun play(sound: Sound?, volume: Float) {
        if (!isMuted) sound?.play(volume.coerceIn(0f, 1f))
    }

    private fun pulse(durationMs: Int, amplitude: Int = TILE_AMPLITUDE) {
        if (hapticsEnabled) hapticPulseGuard.pulse(durationMs, amplitude)
    }

    /** Plays a clear preview immediately after the player enables haptics. */
    fun previewHaptics() {
        pulse(56, 230)
    }

    fun setMuted(muted: Boolean) {
        if (isMuted == muted) return
        isMuted = muted
        preferences.putBoolean(KEY_MUTED, muted)
        preferences.flush()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        if (hapticsEnabled == enabled) return
        hapticsEnabled = enabled
        preferences.putBoolean(KEY_HAPTICS, enabled)
        preferences.flush()
    }

    fun uiClick() = play(click, 0.34f)
    fun selectTile() {
        play(select, 0.40f)
        pulse(34, 220)
    }
    fun undoTile() {
        play(drop, 0.40f)
        pulse(28, 195)
    }
    fun error() {
        play(errorTone, 0.46f)
        pulse(44, 230)
    }
    fun victory() {
        play(confirm, 0.62f)
        pulse(66, 245)
    }
    fun back() = play(drop, 0.40f)
    fun attack() {
        play(punch, 0.62f)
        pulse(50, 235)
    }
    fun defeat() {
        play(punch, 0.72f)
        pulse(82, 255)
    }

    override fun dispose() {
        owned.forEach(Sound::dispose)
        owned.clear()
    }

    private companion object {
        const val KEY_MUTED = "settingsMuted"
        const val KEY_HAPTICS = "settingsHaptics"
        const val TILE_AMPLITUDE = 220
    }
}
