package com.gao.metalslug

import com.badlogic.gdx.Game
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.gao.metalslug.audio.AudioManager
import com.gao.metalslug.save.SaveManager
import com.gao.metalslug.screen.GameScreen
import com.gao.metalslug.screen.MainMenuScreen
import com.gao.metalslug.util.AssetFactory
import com.gao.metalslug.util.Constants.PLAYER_START_LIVES

/**
 * Application entry point. Owns shared services (assets, audio, save, batch)
 * and routes between screens.
 */
class MetalSlugGame : Game() {

    lateinit var batch: SpriteBatch
    lateinit var audio: AudioManager
    lateinit var save: SaveManager
    lateinit var assets: AssetFactory

    var score = 0
    var lives = PLAYER_START_LIVES

    override fun create() {
        assets = AssetFactory()
        assets.create()
        audio = AudioManager()
        audio.loadAll()
        save = SaveManager()
        audio.setMuted(save.isMuted())
        batch = SpriteBatch()
        setScreen(MainMenuScreen(this))
    }

    /** Start a fresh run from level 1. */
    fun startNewGame() {
        score = 0
        lives = PLAYER_START_LIVES
        setScreen(GameScreen(this, 0))
    }

    /** Jump to a specific level, keeping the current run's score and lives. */
    fun startLevel(index: Int) {
        setScreen(GameScreen(this, index))
    }

    override fun dispose() {
        batch.dispose()
        assets.dispose()
        audio.dispose()
    }
}
