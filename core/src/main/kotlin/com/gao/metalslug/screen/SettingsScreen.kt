package com.gao.metalslug.screen

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.viewport.FitViewport
import com.gao.metalslug.MetalSlugGame
import com.gao.metalslug.util.Constants.VIRTUAL_HEIGHT
import com.gao.metalslug.util.Constants.VIRTUAL_WIDTH
import com.gao.metalslug.util.Palette
import com.gao.metalslug.util.createSkin
import com.gao.metalslug.util.onClick

/** Settings: toggle mute (persisted). */
class SettingsScreen(private val game: MetalSlugGame) : com.badlogic.gdx.ScreenAdapter() {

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
            background = skin.newDrawable("white", Palette.SKY_TOP)
        }
        val inner = Table()
        inner.add(com.badlogic.gdx.scenes.scene2d.ui.Label("设置", skin)).padBottom(20f).row()

        muteBtn = TextButton(muteLabel(), skin).apply {
            onClick {
                val next = !game.audio.muted
                game.audio.setMuted(next)
                game.save.setMuted(next)
                muteBtn.setText(muteLabel())
            }
        }
        inner.add(muteBtn).pad(8f).row()
        inner.add(TextButton("返回", skin).apply { onClick { game.setScreen(MainMenuScreen(game)) } }).pad(8f).row()

        root.add(inner)
        stage.addActor(root)
    }

    private fun muteLabel(): String = if (game.audio.muted) "音效: 关" else "音效: 开"

    override fun render(dt: Float) {
        Gdx.gl.glClearColor(Palette.SKY_TOP.r, Palette.SKY_TOP.g, Palette.SKY_TOP.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(dt)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) { viewport.update(width, height) }
    override fun hide() {}
    override fun dispose() { stage.dispose(); skin.dispose() }
}
