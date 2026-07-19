package com.gao.metalslug.system

import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.gao.metalslug.entity.Boss
import com.gao.metalslug.entity.Player
import com.gao.metalslug.util.Constants.VIRTUAL_HEIGHT
import com.gao.metalslug.util.Constants.VIRTUAL_WIDTH
import com.gao.metalslug.util.Palette

/** Top status bar: HP, score, weapon, lives, and the boss health bar. */
class HUD {
    private val font = BitmapFont()
    private val shape = ShapeRenderer()

    fun draw(
        batch: SpriteBatch,
        uiCamera: OrthographicCamera,
        player: Player,
        boss: Boss?,
        score: Int,
        levelName: String
    ) {
        val top = VIRTUAL_HEIGHT

        shape.projectionMatrix = uiCamera.combined
        shape.begin(ShapeRenderer.ShapeType.Filled)
        // top panel
        shape.color = Palette.HUD_PANEL
        shape.rect(0f, top - 34f, VIRTUAL_WIDTH, 34f)

        // HP bar
        val hpFrac = (player.health.toFloat() / player.maxHealth).coerceIn(0f, 1f)
        shape.color = Palette.HUD_BG
        shape.rect(44f, top - 26f, 170f, 14f)
        shape.color = if (hpFrac > 0.3f) Palette.HUD_HP else Palette.HUD_HP_LOW
        shape.rect(44f, top - 26f, 170f * hpFrac, 14f)

        // Boss bar
        if (boss != null) {
            val bw = 420f
            val bx = (VIRTUAL_WIDTH - bw) / 2f
            val bf = (boss.health.toFloat() / boss.maxHp).coerceIn(0f, 1f)
            shape.color = Palette.HUD_BG
            shape.rect(bx, top - 64f, bw, 14f)
            shape.color = Palette.HUD_BOSS
            shape.rect(bx, top - 64f, bw * bf, 14f)
        }
        shape.end()

        batch.projectionMatrix = uiCamera.combined
        batch.begin()
        font.color = Palette.HUD_TEXT
        font.draw(batch, "HP", 10f, top - 14f)
        font.draw(batch, "SCORE $score", 230f, top - 14f)
        font.draw(batch, "WPN:${player.currentWeapon.name}", 440f, top - 14f)
        font.draw(batch, "LIVES x${player.lives}", 660f, top - 14f)
        font.draw(batch, levelName, 10f, top - 46f)
        if (boss != null) font.draw(batch, "BOSS", VIRTUAL_WIDTH / 2f - 22f, top - 50f)
        batch.end()
    }

    fun dispose() {
        font.dispose()
        shape.dispose()
    }
}
