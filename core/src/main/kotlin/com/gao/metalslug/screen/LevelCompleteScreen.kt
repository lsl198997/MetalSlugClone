package com.gao.metalslug.screen

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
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

/** Stage-clear summary with unlock + score, routes to next stage or menu. */
class LevelCompleteScreen(
    private val game: MetalSlugGame,
    private val levelIndex: Int,
    private val score: Int
) : com.badlogic.gdx.ScreenAdapter() {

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
        val hasNext = levelIndex + 1 < LevelRepository.count()
        inner.add(Label("关卡完成！", skin)).padBottom(16f).row()
        inner.add(Label("本局得分: $score", skin)).padBottom(8f).row()
        inner.add(Label("最高分: ${game.save.getHighScore()}", skin)).padBottom(20f).row()

        if (hasNext) {
            inner.add(TextButton("下一关", skin).apply { onClick { game.startLevel(levelIndex + 1) } }).pad(8f).row()
        } else {
            inner.add(Label("已通关全部关卡！", skin)).padBottom(12f).row()
        }
        inner.add(TextButton("重玩本关", skin).apply { onClick { game.startLevel(levelIndex) } }).pad(8f).row()
        inner.add(TextButton("返回主菜单", skin).apply { onClick { game.setScreen(MainMenuScreen(game)) } }).pad(8f).row()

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
