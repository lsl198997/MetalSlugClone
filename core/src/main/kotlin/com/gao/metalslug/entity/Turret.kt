package com.gao.metalslug.entity

import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.level.Platform
import com.gao.metalslug.util.Constants.GRAVITY
import com.gao.metalslug.util.EnemyType
import kotlin.math.abs

/** 固定炮塔：贴地生根，进入射程后向玩家开火。 */
class Turret(pos: Vector2) : Enemy(pos, Vector2(), 80, 48f, 40f) {
    override val type = EnemyType.TURRET
    override var contactDamage = 15
    private var fireCd = 1.2f

    override fun update(dt: Float, player: Player, level: LevelData, platforms: List<Platform>, bullets: MutableList<Bullet>) {
        facing = if (player.pos.x >= pos.x) com.gao.metalslug.util.Facing.RIGHT else com.gao.metalslug.util.Facing.LEFT
        vel.y += GRAVITY * dt
        val res = com.gao.metalslug.system.CollisionSystem.moveAndCollide(pos, vel, width, height, dt, platforms)
        onGround = res.onGround
        fireCd -= dt
        if (abs(player.pos.x - pos.x) < 560f && fireCd <= 0f && onGround) {
            fireCd = 1.4f
            fireAtPlayer(player, 300f, 14f, bullets)
        }
    }

    override fun scoreValue(): Int = 120
}
