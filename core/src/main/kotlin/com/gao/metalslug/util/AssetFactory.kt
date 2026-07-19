package com.gao.metalslug.util

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Pixmap.Format
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.gao.metalslug.util.Constants.GROUND_HEIGHT
import com.gao.metalslug.util.Constants.PLAYER_HEIGHT
import com.gao.metalslug.util.Constants.PLAYER_WIDTH

/**
 * Generates every placeholder texture procedurally with [Pixmap] so the game ships
 * with zero external/copyrighted art. Textures are keyed by logical name
 * (`tex_*`) and retrieved with [get].
 */
class AssetFactory {

    private val textures = mutableMapOf<String, Texture>()

    fun create() {
        // Backgrounds.
        textures["tex_bg_far"] = verticalGradient(800, 480, Palette.SKY_TOP, Palette.SKY_BOTTOM)
        textures["tex_bg_near"] = hillsTexture(800, 200, Palette.HILL_NEAR, Palette.HILL_FAR)

        // Terrain.
        textures["tex_ground"] = terrainTile(64, GROUND_HEIGHT.toInt(), Palette.GROUND, Palette.GROUND_TOP)
        textures["tex_platform"] = terrainTile(64, 24, Palette.PLATFORM, Palette.PLATFORM_EDGE)
        textures["tex_platform_breakable"] =
            terrainTile(64, 24, Palette.PLATFORM_BREAKABLE, Palette.PLATFORM_BREAKABLE_EDGE)

        // Characters.
        textures["tex_player"] = humanoid(
            PLAYER_WIDTH.toInt(), PLAYER_HEIGHT.toInt(), Palette.PLAYER, Palette.PLAYER_HEAD
        )
        textures["tex_infantry"] = humanoid(30, 50, Palette.ENEMY, Palette.ENEMY_HEAD)
        textures["tex_suicide"] = humanoid(28, 44, Palette.SUICIDE, Palette.SUICIDE_HEAD)
        textures["tex_turret"] = turretTex(48, 40)
        textures["tex_boss"] = bossTex(170, 150)

        // Projectiles.
        textures["tex_bullet_player"] = circleTex(10, Palette.PLAYER_BULLET)
        textures["tex_bullet_enemy"] = circleTex(10, Palette.ENEMY_BULLET)
        textures["tex_bullet_boss"] = circleTex(16, Palette.BOSS_BULLET)
        textures["tex_grenade"] = circleTex(14, Palette.GRENADE)
        textures["tex_explosion"] = radialTex(64, Palette.EXPLOSION, Palette.EXPLOSION_CORE)

        // Pickups.
        textures["tex_crate"] = crateTex(30, 30)
    }

    operator fun get(name: String): Texture? = textures[name]

    fun getOr(name: String, fallback: Texture? = null): Texture? = textures[name] ?: fallback

    /** Convenience: wrap a texture as a region (used by some drawers). */
    fun region(name: String): TextureRegion? = textures[name]?.let { TextureRegion(it) }

    fun dispose() {
        for (t in textures.values) t.dispose()
        textures.clear()
    }

    // ---- Pixmap helpers -------------------------------------------------

    private fun newPixmap(w: Int, h: Int): Pixmap = Pixmap(w, h, Format.RGBA8888)

    private fun verticalGradient(w: Int, h: Int, top: Color, bottom: Color): Texture {
        val p = newPixmap(w, h)
        for (y in 0 until h) {
            val t = y / (h - 1f)
            p.setColor(top.cpy().lerp(bottom, t))
            p.drawLine(0, y, w - 1, y)
        }
        return p.toTexture()
    }

    private fun hillsTexture(w: Int, h: Int, fill: Color, far: Color): Texture {
        val p = newPixmap(w, h)
        p.setColor(far)
        p.fillRectangle(0, 0, w, h)
        p.setColor(fill)
        // A few rounded hills along the bottom.
        val hills = 5
        val step = w / hills
        for (i in 0..hills) {
            val cx = i * step
            val r = step * 0.7f
            p.fillCircle(cx, h, r.toInt())
        }
        return p.toTexture()
    }

    private fun terrainTile(w: Int, h: Int, fill: Color, edge: Color): Texture {
        val p = newPixmap(w, h)
        p.setColor(fill)
        p.fillRectangle(0, 0, w, h)
        p.setColor(edge)
        p.fillRectangle(0, 0, w, 4) // top highlight strip
        // simple pixel dither
        p.setColor(fill.cpy().mul(0.85f))
        for (x in 0 until w step 8) p.fillRectangle(x, 6, 2, h - 6)
        return p.toTexture()
    }

    private fun humanoid(w: Int, h: Int, body: Color, head: Color): Texture {
        val p = newPixmap(w, h)
        val limb = body.cpy().mul(0.7f)
        // torso
        p.setColor(body)
        p.fillRectangle((w * 0.2f).toInt(), (h * 0.35f).toInt(), (w * 0.6f).toInt(), (h * 0.42f).toInt())
        // head
        p.setColor(head)
        p.fillRectangle((w * 0.3f).toInt(), (h * 0.05f).toInt(), (w * 0.4f).toInt(), (h * 0.28f).toInt())
        // legs
        p.setColor(limb)
        p.fillRectangle((w * 0.25f).toInt(), (h * 0.77f).toInt(), (w * 0.18f).toInt(), (h * 0.23f).toInt())
        p.fillRectangle((w * 0.57f).toInt(), (h * 0.77f).toInt(), (w * 0.18f).toInt(), (h * 0.23f).toInt())
        // arms
        p.fillRectangle((w * 0.1f).toInt(), (h * 0.38f).toInt(), (w * 0.12f).toInt(), (h * 0.3f).toInt())
        p.fillRectangle((w * 0.78f).toInt(), (h * 0.38f).toInt(), (w * 0.12f).toInt(), (h * 0.3f).toInt())
        return p.toTexture()
    }

    private fun turretTex(w: Int, h: Int): Texture {
        val p = newPixmap(w, h)
        p.setColor(Palette.TURRET)
        p.fillRectangle((w * 0.15f).toInt(), (h * 0.45f).toInt(), (w * 0.7f).toInt(), (h * 0.55f).toInt())
        p.setColor(Palette.TURRET_BARREL)
        p.fillRectangle((w * 0.7f).toInt(), (h * 0.3f).toInt(), (w * 0.3f).toInt(), (h * 0.18f).toInt())
        p.setColor(Palette.TURRET_BARREL)
        p.fillCircle((w * 0.3f).toInt(), (h * 0.45f).toInt(), (w * 0.18f).toInt())
        return p.toTexture()
    }

    private fun bossTex(w: Int, h: Int): Texture {
        val p = newPixmap(w, h)
        p.setColor(Palette.BOSS)
        p.fillRectangle((w * 0.1f).toInt(), (h * 0.2f).toInt(), (w * 0.8f).toInt(), (h * 0.7f).toInt())
        p.setColor(Palette.BOSS_EDGE)
        p.fillRectangle((w * 0.1f).toInt(), (h * 0.2f).toInt(), (w * 0.8f).toInt(), 6)
        // eyes
        p.setColor(Color.WHITE)
        p.fillCircle((w * 0.35f).toInt(), (h * 0.45f).toInt(), (w * 0.06f).toInt())
        p.fillCircle((w * 0.65f).toInt(), (h * 0.45f).toInt(), (w * 0.06f).toInt())
        p.setColor(Color.RED)
        p.fillCircle((w * 0.35f).toInt(), (h * 0.45f).toInt(), (w * 0.03f).toInt())
        p.fillCircle((w * 0.65f).toInt(), (h * 0.45f).toInt(), (w * 0.03f).toInt())
        return p.toTexture()
    }

    private fun crateTex(w: Int, h: Int): Texture {
        val p = newPixmap(w, h)
        p.setColor(Palette.CRATE)
        p.fillRectangle(0, 0, w, h)
        p.setColor(Palette.CRATE_EDGE)
        p.drawRectangle(1, 1, w - 2, h - 2)
        // inner mark
        p.fillRectangle((w * 0.3f).toInt(), (h * 0.3f).toInt(), (w * 0.4f).toInt(), (h * 0.4f).toInt())
        return p.toTexture()
    }

    private fun circleTex(d: Int, color: Color): Texture {
        val p = newPixmap(d, d)
        p.setColor(color)
        p.fillCircle(d / 2, d / 2, d / 2 - 1)
        return p.toTexture()
    }

    private fun radialTex(d: Int, outer: Color, inner: Color): Texture {
        val p = newPixmap(d, d)
        p.setColor(outer)
        p.fillCircle(d / 2, d / 2, d / 2 - 1)
        p.setColor(inner)
        p.fillCircle(d / 2, d / 2, (d / 2 - 1) * 0.55f)
        return p.toTexture()
    }

    private fun Pixmap.toTexture(): Texture {
        val tex = Texture(this)
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        dispose()
        return tex
    }
}
