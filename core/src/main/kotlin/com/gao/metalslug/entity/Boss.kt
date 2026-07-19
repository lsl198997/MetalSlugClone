package com.gao.metalslug.entity

import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.level.Platform
import com.gao.metalslug.util.Constants.GROUND_HEIGHT
import com.gao.metalslug.util.EnemyType
import kotlin.math.abs

/**
 * End-of-level boss with a two-phase attack pattern. Phase 2 (below 50% HP)
 * is faster and fires a 3-way spread. Defeated when [health] reaches 0.
 */
class Boss(pos: Vector2) : Enemy(pos, Vector2(), 600, 170f, 150f) {
    override val type = EnemyType.INFANTRY
    override var contactDamage = 20
    val maxHp = 600
    var phase = 1
        private set
    private var fireCd = 1.5f
    private var moveDir = -1f

    override fun update(dt: Float, player: Player, level: LevelData, platforms: List<Platform>, bullets: MutableList<Bullet>) {
        phase = if (health > maxHp * 0.5f) 1 else 2

        val minX = level.worldWidth - 780f
        val maxX = level.worldWidth - 220f
        val hoverY = GROUND_HEIGHT + 210f

        vel.x = moveDir * (if (phase == 1) 45f else 85f)
        if (pos.x < minX) moveDir = 1f
        if (pos.x > maxX) moveDir = -1f
        vel.y = (hoverY - pos.y) * 2.2f

        pos.x += vel.x * dt
        pos.y += vel.y * dt

        fireCd -= dt
        val rate = if (phase == 1) 1.6f else 0.9f
        if (fireCd <= 0f) {
            fireCd = rate
            val dir = if (player.pos.x >= pos.x) 1f else -1f
            facing = if (dir > 0f) com.gao.metalslug.util.Facing.RIGHT else com.gao.metalslug.util.Facing.LEFT
            if (phase == 1) {
                fireAtPlayer(player, 300f, 16f, bullets)
            } else {
                for (ang in listOf(-0.22f, 0f, 0.22f)) {
                    val b = EntityPool.obtainBullet()
                    b.reset(pos.x + dir * width / 2f, centerY(), dir * 330f, ang * 330f, 18f,
                        com.gao.metalslug.util.Owner.ENEMY, false, 7f)
                    bullets.add(b)
                }
            }
        }
    }

    fun isDefeated(): Boolean = health <= 0

    override fun scoreValue(): Int = 1000
}
