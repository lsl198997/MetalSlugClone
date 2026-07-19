package com.gao.metalslug.entity

import com.badlogic.gdx.utils.Pool

/** Object pools for projectiles to avoid per-frame allocations / GC churn. */
object EntityPool {
    private val bulletPool = object : Pool<Bullet>() {
        override fun newObject(): Bullet = Bullet()
    }
    private val grenadePool = object : Pool<Grenade>() {
        override fun newObject(): Grenade = Grenade()
    }

    fun obtainBullet(): Bullet = bulletPool.obtain()
    fun freeBullet(b: Bullet) = bulletPool.free(b)

    fun obtainGrenade(): Grenade = grenadePool.obtain()
    fun freeGrenade(g: Grenade) = grenadePool.free(g)
}
