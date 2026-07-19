package com.gao.metalslug.system

import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.gao.metalslug.entity.Boss
import com.gao.metalslug.entity.Bullet
import com.gao.metalslug.entity.Enemy
import com.gao.metalslug.entity.Explosion
import com.gao.metalslug.entity.Grenade
import com.gao.metalslug.entity.Player
import com.gao.metalslug.entity.WeaponCrate
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.util.Constants.GROUND_HEIGHT
import com.gao.metalslug.util.Facing
import com.gao.metalslug.util.Owner
import com.gao.metalslug.util.Palette
import com.gao.metalslug.util.WeaponType

/**
 * Paints the world in [Layer] order: background -> terrain -> entities ->
 * projectiles -> player -> effects. Uses procedural textures from [AssetFactory].
 */
class WorldRenderer(private val assets: AssetFactory) {

    fun render(
        batch: SpriteBatch,
        camera: OrthographicCamera,
        level: LevelData,
        player: Player,
        enemies: List<Enemy>,
        boss: Boss?,
        bullets: List<Bullet>,
        grenades: List<Grenade>,
        explosions: List<Explosion>,
        crates: List<WeaponCrate>
    ) {
        drawBackground(batch, camera)

        // Weapon crates.
        val crateTex = assets["tex_crate"]
        if (crateTex != null) {
            for (c in crates) {
                if (!c.alive) continue
                val tint = when (c.type) {
                    WeaponType.MACHINE_GUN -> com.badlogic.gdx.graphics.Color(0.6f, 0.85f, 1f, 1f)
                    WeaponType.ROCKET_LAUNCHER -> com.badlogic.gdx.graphics.Color(1f, 0.6f, 0.6f, 1f)
                    else -> com.badlogic.gdx.graphics.Color.WHITE
                }
                batch.setColor(tint)
                batch.draw(crateTex, c.x - c.width / 2f, c.y, c.width, c.height)
            }
            batch.setColor(1f, 1f, 1f, 1f)
        }

        // Terrain.
        for (p in level.platforms) {
            if (!p.alive) continue
            val tex: Texture? = if (p.rect.y <= 0.01f) assets["tex_ground"]
            else if (p.breakable) assets["tex_platform_breakable"]
            else assets["tex_platform"]
            if (tex != null) batch.draw(tex, p.rect.x, p.rect.y, p.rect.width, p.rect.height)
        }

        // Enemies.
        for (e in enemies) {
            val tex: Texture? = when (e.type) {
                com.gao.metalslug.util.EnemyType.INFANTRY -> assets["tex_infantry"]
                com.gao.metalslug.util.EnemyType.TURRET -> assets["tex_turret"]
                com.gao.metalslug.util.EnemyType.SUICIDE -> assets["tex_suicide"]
            }
            if (tex != null) drawTex(batch, tex, e.pos.x - e.width / 2f, e.pos.y, e.width, e.height, e.facing == Facing.LEFT)
        }

        // Boss.
        if (boss != null) {
            val tex = assets["tex_boss"]
            if (tex != null) drawTex(batch, tex, boss.pos.x - boss.width / 2f, boss.pos.y, boss.width, boss.height, boss.facing == Facing.LEFT)
        }

        // Projectiles.
        for (b in bullets) {
            val tex: Texture? = if (b.owner == Owner.PLAYER) assets["tex_bullet_player"]
            else if (b.explosive) assets["tex_bullet_boss"]
            else assets["tex_bullet_enemy"]
            val r = b.radius
            if (tex != null) batch.draw(tex, b.pos.x - r, b.pos.y - r, r * 2f, r * 2f)
        }
        for (g in grenades) {
            val tex = assets["tex_grenade"]
            if (tex != null) batch.draw(tex, g.pos.x - 7f, g.pos.y - 7f, 14f, 14f)
        }

        // Player (blink while invulnerable).
        if (!(player.invuln > 0f && (com.badlogic.gdx.Gdx.graphics.frameId % 8 < 4))) {
            val tex = assets["tex_player"]
            if (tex != null) drawTex(batch, tex, player.pos.x - player.width / 2f, player.pos.y, player.width, player.height, player.facing == Facing.LEFT)
        }

        // Explosions.
        val exTex = assets["tex_explosion"]
        if (exTex != null) {
            for (ex in explosions) {
                batch.setColor(1f, 1f, 1f, ex.alpha)
                batch.draw(exTex, ex.x - ex.radius, ex.y - ex.radius, ex.radius * 2f, ex.radius * 2f)
            }
            batch.setColor(1f, 1f, 1f, 1f)
        }
    }

    private fun drawBackground(batch: SpriteBatch, camera: OrthographicCamera) {
        val camLeft = camera.position.x - camera.viewportWidth / 2f
        val vw = camera.viewportWidth
        val vh = camera.viewportHeight

        val sky = assets["tex_bg_far"]
        if (sky != null) batch.draw(sky, camLeft, 0f, vw, vh)

        val hills = assets["tex_bg_near"]
        if (hills != null) {
            val par = 0.5f
            val tileW = 400f
            val shift = camera.position.x * (1f - par)
            var x = camLeft - (shift % tileW) - tileW
            while (x < camLeft + vw + tileW) {
                batch.draw(hills, x, GROUND_HEIGHT - 30f, tileW, 240f)
                x += tileW
            }
        }
    }

    private fun drawTex(
        batch: SpriteBatch, tex: Texture,
        x: Float, y: Float, w: Float, h: Float, flipX: Boolean
    ) {
        batch.draw(tex, x, y, w, h, 0, 0, tex.width, tex.height, flipX, false)
    }
}
