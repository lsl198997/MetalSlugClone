package com.gao.metalslug.screen

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.viewport.FitViewport
import com.gao.metalslug.MetalSlugGame
import com.gao.metalslug.level.LevelRepository
import com.gao.metalslug.util.Constants.VIRTUAL_HEIGHT
import com.gao.metalslug.util.Constants.VIRTUAL_WIDTH
import com.gao.metalslug.util.Palette
import com.gao.metalslug.util.createSkin
import com.gao.metalslug.util.onClick

/** Choose among unlocked levels. */
class LevelSelectScreen(private val game: MetalSlugGame) : com.badlogic.gdx.ScreenAdapter() {

    private lateinit var stage: Stage
    private lateinit var skin: com.badlogic.gdx.scenes.scene2d.ui.Skin
    private val viewport = FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT)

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
        inner.add(com.badlogic.gdx.scenes.scene2d.ui.Label("选择关卡", skin)).padBottom(20f).row()

        val unlocked = game.save.getUnlockedLevel()
        for (i in 0 until LevelRepository.count()) {
            val level = LevelRepository.get(i)
            val isUnlocked = (i + 1) <= unlocked
            val label = if (isUnlocked) "关卡 ${level.id} - ${level.name}" else "关卡 ${level.id} - 未解锁"
            val btn = TextButton(label, skin)
            btn.isDisabled = !isUnlocked
            if (isUnlocked) btn.onClick { game.startLevel(i) }
            inner.add(btn).pad(8f).row()
        }
        inner.add(TextButton("返回", skin).apply { onClick { game.setScreen(MainMenuScreen(game)) } }).pad(8f).row()

        root.add(inner)
        stage.addActor(root)
    }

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
