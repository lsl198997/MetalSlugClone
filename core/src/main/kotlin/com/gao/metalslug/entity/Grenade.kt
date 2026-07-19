package com.gao.metalslug.entity

import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.util.Constants.GRENADE_FUSE
import com.gao.metalslug.util.Constants.GRENADE_RADIUS

/** Thrown grenade: parabolic arc under gravity, timed fuse, area damage on explode. */
class Grenade {
    val pos = Vector2()
    val vel = Vector2()
    var fuse = GRENADE_FUSE
    val explodeRadius = GRENADE_RADIUS
    var damage = 60f
    var alive = true

    fun reset(x: Float, y: Float, vx: Float, vy: Float) {
        pos.set(x, y)
        vel.set(vx, vy)
        fuse = GRENADE_FUSE
        alive = true
    }

    fun update(dt: Float, gravity: Float) {
        vel.y += gravity * dt
        pos.x += vel.x * dt
        pos.y += vel.y * dt
        fuse -= dt
        if (fuse <= 0f) alive = false
    }

    fun rect(): Rectangle {
        val r = 7f
        return Rectangle(pos.x - r, pos.y - r, r * 2f, r * 2f)
    }
}
