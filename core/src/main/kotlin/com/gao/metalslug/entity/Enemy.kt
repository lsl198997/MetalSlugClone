package com.gao.metalslug.entity

import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.level.Platform
import com.gao.metalslug.util.Facing
import com.gao.metalslug.util.Owner
import com.gao.metalslug.util.Constants.BULLET_RADIUS
import com.gao.metalslug.util.EnemyState
import com.gao.metalslug.util.EnemyType
import com.gao.metalslug.entity.EntityPool

/** Abstract enemy. Subclasses implement AI in [update]. */
abstract class Enemy(
    var pos: Vector2,
    var vel: Vector2,
    var health: Int,
    val width: Float,
    val height: Float
) {
    abstract val type: EnemyType
    var facing = Facing.LEFT
    var alive = true
    var onGround = false
    var state = EnemyState.PATROL
    open var contactDamage = 10

    abstract fun update(dt: Float, player: Player, level: LevelData, platforms: List<Platform>, bullets: MutableList<Bullet>)

    open fun takeDamage(d: Int) {
        health -= d
        if (health <= 0) alive = false
    }

    open fun rect(): Rectangle = Rectangle(pos.x - width / 2f, pos.y, width, height)

    open fun scoreValue(): Int = 100

    /** Center Y used for explosion distance checks. */
    fun centerY(): Float = pos.y + height / 2f

    protected fun fireAtPlayer(player: Player, speed: Float, damage: Float, bullets: MutableList<Bullet>) {
        val dir = if (facing == Facing.RIGHT) 1f else -1f
        val b = EntityPool.obtainBullet()
        b.reset(pos.x + dir * width / 2f, centerY(), dir * speed, 0f, damage, Owner.ENEMY, false, BULLET_RADIUS)
        bullets.add(b)
    }
}
