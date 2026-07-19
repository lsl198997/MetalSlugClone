package com.gao.metalslug.system

import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.Platform

/** AABB collision resolution for dynamic bodies against platforms. */
object CollisionSystem {

    data class Result(val onGround: Boolean, val hitCeiling: Boolean, val hitWall: Boolean)

    fun moveAndCollide(
        pos: Vector2, vel: Vector2, width: Float, height: Float,
        dt: Float, platforms: List<Platform>
    ): Result {
        var onGround = false
        var hitCeiling = false
        var hitWall = false

        // --- Horizontal ---
        pos.x += vel.x * dt
        var rect = rectOf(pos, width, height)
        for (p in platforms) {
            if (!p.alive) continue
            if (rect.overlaps(p.rect)) {
                if (vel.x > 0f) pos.x = p.rect.x - width / 2f
                else if (vel.x < 0f) pos.x = p.rect.x + p.rect.width + width / 2f
                vel.x = 0f
                hitWall = true
                rect = rectOf(pos, width, height)
            }
        }

        // --- Vertical ---
        pos.y += vel.y * dt
        rect = rectOf(pos, width, height)
        for (p in platforms) {
            if (!p.alive) continue
            if (rect.overlaps(p.rect)) {
                if (vel.y <= 0f) {
                    pos.y = p.rect.y + p.rect.height
                    onGround = true
                } else {
                    pos.y = p.rect.y - height
                    hitCeiling = true
                }
                vel.y = 0f
                rect = rectOf(pos, width, height)
            }
        }

        return Result(onGround, hitCeiling, hitWall)
    }

    fun rectOf(pos: Vector2, width: Float, height: Float): Rectangle =
        Rectangle(pos.x - width / 2f, pos.y, width, height)
}
