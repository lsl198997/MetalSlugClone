package com.gao.metalslug.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.audio.Sound

/**
 * Plays sound effects and music with full fault tolerance: if a placeholder
 * file is missing or fails to decode, it is silently skipped (no crash).
 * A global mute switch routes through [setMuted].
 */
class AudioManager {

    private val sounds = mutableMapOf<String, Sound>()
    private val musics = mutableMapOf<String, Music>()
    var muted: Boolean = false
        private set

    fun loadAll() {
        listOf(
            "sfx_shoot", "sfx_explosion", "sfx_hit",
            "sfx_grenade", "sfx_levelclear", "sfx_gameover", "sfx_pickup"
        ).forEach { loadSound(it) }
        loadMusic("sfx_bgm")
    }

    private fun loadSound(name: String) {
        try {
            val file = Gdx.files.internal("audio/$name.wav")
            if (!file.exists()) return
            sounds[name] = Gdx.audio.newSound(file)
        } catch (e: Exception) {
            Gdx.app.log("AudioManager", "Sound not loaded (silent fallback): $name")
        }
    }

    private fun loadMusic(name: String) {
        try {
            val file = Gdx.files.internal("audio/$name.wav")
            if (!file.exists()) return
            musics[name] = Gdx.audio.newMusic(file)
        } catch (e: Exception) {
            Gdx.app.log("AudioManager", "Music not loaded (silent fallback): $name")
        }
    }

    fun playSound(name: String, volume: Float = 0.6f) {
        if (muted) return
        try {
            sounds[name]?.play(volume)
        } catch (e: Exception) { /* ignore */ }
    }

    fun playMusic(name: String, loop: Boolean = true, volume: Float = 0.35f) {
        if (muted) return
        try {
            val music = musics[name] ?: return
            music.isLooping = loop
            music.volume = volume
            if (!music.isPlaying) music.play()
        } catch (e: Exception) { /* ignore */ }
    }

    fun stopMusic(name: String) {
        try {
            musics[name]?.stop()
        } catch (e: Exception) { /* ignore */ }
    }

    /** Pauses looping music without losing its playback position. */
    fun pauseMusic(name: String) {
        try {
            musics[name]?.pause()
        } catch (e: Exception) { /* ignore */ }
    }

    fun setMuted(m: Boolean) {
        muted = m
        if (m) {
            for (m2 in musics.values) {
                try { m2.pause() } catch (e: Exception) { /* ignore */ }
            }
        }
    }

    fun dispose() {
        for (s in sounds.values) try { s.dispose() } catch (e: Exception) { /* ignore */ }
        for (m in musics.values) try { m.dispose() } catch (e: Exception) { /* ignore */ }
        sounds.clear()
        musics.clear()
    }
}
