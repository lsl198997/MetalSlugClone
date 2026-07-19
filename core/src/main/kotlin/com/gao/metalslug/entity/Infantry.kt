package com.gao.metalslug.entity

import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.level.Platform
import com.gao.metalslug.util.Constants.GRAVITY
import com.gao.metalslug.util.EnemyState
import com.gao.metalslug.util.EnemyType
import kotlin.math.abs

/** Patrolling infantry: moves toward the player when in range and fires. */
class Infantry(pos: Vector2) : Enemy(pos, Vector2(), 50, 30f, 50f) {
    override val type = EnemyType.INFANTRY
    private var fireCd = 0.8f

    override fun update(dt: Float, player: Player, level: LevelData, platforms: List<Platform>, bullets: MutableList<Bullet>) {
        fireCd -= dt
        val dx = player.pos.x - pos.x
        facing = if (dx >= 0f) com.gao.metalslug.util.Facing.RIGHT else com.gao.metalslug.util.Facing.LEFT
        val dist = abs(dx)

        vel.x = 0f
        if (dist in 130f..520f) {
            vel.x = (if (dx > 0f) 1f else -1f) * 95f
            state = EnemyState.CHASE
        } else {
            state = EnemyState.PATROL
        }

        vel.y += GRAVITY * dt
        val res = com.gao.metalslug.system.CollisionSystem.moveAndCollide(pos, vel, width, height, dt, platforms)
        onGround = res.onGround

        if (dist < 540f && fireCd <= 0f && onGround) {
            fireCd = 1.6f
            fireAtPlayer(player, 320f, 12f, bullets)
        }
    }

    override fun scoreValue(): Int = 100
}
