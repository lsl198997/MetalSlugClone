package com.gao.metalslug.screen

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.viewport.FitViewport
import com.gao.metalslug.MetalSlugGame
import com.gao.metalslug.util.Constants.VIRTUAL_HEIGHT
import com.gao.metalslug.util.Constants.VIRTUAL_WIDTH
import com.gao.metalslug.util.Palette
import com.gao.metalslug.util.createSkin
import com.gao.metalslug.util.onClick

/** Pause overlay. The frozen world is drawn by [gameScreen]. */
class PauseScreen(
    private val game: MetalSlugGame,
    private val gameScreen: GameScreen
) : com.badlogic.gdx.ScreenAdapter() {

    private lateinit var stage: Stage
    private lateinit var skin: com.badlogic.gdx.scenes.scene2d.ui.Skin
    private val viewport = FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT)
    private lateinit var muteBtn: TextButton

    override fun show() {
        skin = createSkin()
        stage = Stage(viewport, game.batch)
        Gdx.input.inputProcessor = stage
        buildUi()
    }

    private fun buildUi() {
        val root = Table().apply {
            setFillParent(true)
            background = skin.newDrawable("white", Color(0f, 0f, 0f, 0.55f))
        }
        val inner = Table()
        inner.add(Label("暂停", skin)).padBottom(16f).row()
        inner.add(TextButton("继续游戏", skin).apply { onClick { resume() } }).pad(8f).row()
        inner.add(TextButton("重开本关", skin).apply { onClick { game.startLevel(gameScreen.levelIndex) } }).pad(8f).row()
        inner.add(TextButton("返回主菜单", skin).apply { onClick { game.setScreen(MainMenuScreen(game)) } }).pad(8f).row()
        muteBtn = TextButton(muteLabel(), skin).apply {
            onClick {
                val next = !game.audio.muted
                game.audio.setMuted(next)
                game.save.setMuted(next)
                muteBtn.setText(muteLabel())
            }
        }
        inner.add(muteBtn).pad(8f).row()
        root.add(inner)
        stage.addActor(root)
    }

    private fun resume() {
        gameScreen.resumeGame()
        game.setScreen(gameScreen)
    }

    private fun muteLabel(): String = if (game.audio.muted) "音效: 关" else "音效: 开"

    override fun render(dt: Float) {
        gameScreen.drawScene()
        stage.act(dt)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) { viewport.update(width, height) }
    override fun hide() {}
    override fun dispose() { stage.dispose(); skin.dispose() }
}
