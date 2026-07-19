package com.gao.metalslug.save

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences

/**
 * Persistent progress via libGDX [Preferences]: highest unlocked level,
 * best score, and the mute flag. All logic lives in `core` so it is shared
 * across platforms.
 */
class SaveManager {

    private val prefs: Preferences = Gdx.app.getPreferences("metalslug_save")

    fun getUnlockedLevel(): Int = prefs.getInteger("unlocked_level", 1)

    fun unlockLevel(level: Int) {
        if (level > getUnlockedLevel()) prefs.putInteger("unlocked_level", level).flush()
    }

    fun getHighScore(): Int = prefs.getInteger("high_score", 0)

    fun setHighScore(score: Int) {
        if (score > getHighScore()) prefs.putInteger("high_score", score).flush()
    }

    fun isMuted(): Boolean = prefs.getBoolean("muted", false)

    fun setMuted(m: Boolean) {
        prefs.putBoolean("muted", m).flush()
    }
}
