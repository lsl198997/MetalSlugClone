package com.gao.metalslug.entity

import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.level.Platform
import com.gao.metalslug.util.Constants.GRAVITY
import com.gao.metalslug.util.EnemyState
import com.gao.metalslug.util.EnemyType
import kotlin.math.abs

/** Suicide bomber: rushes the player, then detonates for area damage. */
class SuicideBomber(pos: Vector2) : Enemy(pos, Vector2(), 30, 28f, 44f) {
    override val type = EnemyType.SUICIDE
    override var contactDamage = 0
    private var triggered = false
    private var fuse = 0f

    override fun update(dt: Float, player: Player, level: LevelData, platforms: List<Platform>, bullets: MutableList<Bullet>) {
        val dx = player.pos.x - pos.x
        val dist = abs(dx)
        facing = if (dx >= 0f) com.gao.metalslug.util.Facing.RIGHT else com.gao.metalslug.util.Facing.LEFT

        if (!triggered) {
            vel.x = (if (dx > 0f) 1f else -1f) * 155f
            if (dist < 62f) {
                triggered = true
                fuse = 0.6f
                vel.x = 0f
                state = EnemyState.ATTACK
            }
        } else {
            fuse -= dt
            vel.x = 0f
            if (fuse <= 0f) alive = false
        }

        vel.y += GRAVITY * dt
        val res = com.gao.metalslug.system.CollisionSystem.moveAndCollide(pos, vel, width, height, dt, platforms)
        onGround = res.onGround
    }

    /** True once the fuse has elapsed and the bomber should detonate. */
    fun isExploding(): Boolean = triggered && fuse <= 0f

    override fun scoreValue(): Int = 150
}
