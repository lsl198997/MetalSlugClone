package com.gao.metalslug.entity

import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.util.Owner
import com.gao.metalslug.util.Constants.BULLET_RADIUS

/** A projectile. Pooled via [EntityPool]; always call [reset] after obtaining. */
class Bullet {
    val pos = Vector2()
    val vel = Vector2()
    var damage = 0f
    var owner: Owner = Owner.PLAYER
    var alive = true
    var explosive = false
    var radius = BULLET_RADIUS
    var life = 3f

    fun reset(x: Float, y: Float, vx: Float, vy: Float, damage: Float, owner: Owner, explosive: Boolean, radius: Float) {
        pos.set(x, y)
        vel.set(vx, vy)
        this.damage = damage
        this.owner = owner
        this.explosive = explosive
        this.radius = radius
        this.alive = true
        this.life = 3f
    }

    fun update(dt: Float) {
        pos.x += vel.x * dt
        pos.y += vel.y * dt
        life -= dt
        if (life <= 0f) alive = false
    }

    fun rect(): Rectangle = Rectangle(pos.x - radius, pos.y - radius, radius * 2f, radius * 2f)

    fun isOffscreen(worldWidth: Float, worldHeight: Float): Boolean =
        pos.x < -60f || pos.x > worldWidth + 60f || pos.y < -60f || pos.y > worldHeight + 60f
}
