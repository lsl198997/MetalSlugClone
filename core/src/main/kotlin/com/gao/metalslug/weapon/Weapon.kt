package com.gao.metalslug.weapon

import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.entity.Bullet
import com.gao.metalslug.entity.EntityPool
import com.gao.metalslug.util.Facing
import com.gao.metalslug.util.Constants.BULLET_RADIUS

/** A player weapon. [fire] returns a (pooled) bullet configured for this weapon. */
interface Weapon {
    val type: com.gao.metalslug.util.WeaponType
    val name: String
    val damage: Float
    val fireRate: Float        // shots per second
    val projectileSpeed: Float
    val explosive: Boolean

    fun fire(origin: Vector2, facing: Facing): Bullet
}

abstract class BaseWeapon : Weapon {
    protected fun dirX(facing: Facing) = if (facing == Facing.RIGHT) 1f else -1f

    protected fun spawn(
        origin: Vector2, facing: Facing, vx: Float, vy: Float,
        damage: Float, explosive: Boolean, radius: Float
    ): Bullet {
        val b = EntityPool.obtainBullet()
        b.reset(origin.x, origin.y, vx, vy, damage, com.gao.metalslug.util.Owner.PLAYER, explosive, radius)
        return b
    }
}

class Pistol : BaseWeapon() {
    override val type = com.gao.metalslug.util.WeaponType.PISTOL
    override val name = "Pistol"
    override val damage = 25f
    override val fireRate = 4f
    override val projectileSpeed = 600f
    override val explosive = false

    override fun fire(origin: Vector2, facing: Facing): Bullet =
        spawn(origin, facing, dirX(facing) * projectileSpeed, 0f, damage, false, BULLET_RADIUS)
}

class MachineGun : BaseWeapon() {
    override val type = com.gao.metalslug.util.WeaponType.MACHINE_GUN
    override val name = "Machine Gun"
    override val damage = 12f
    override val fireRate = 12f
    override val projectileSpeed = 700f
    override val explosive = false

    override fun fire(origin: Vector2, facing: Facing): Bullet =
        spawn(origin, facing, dirX(facing) * projectileSpeed, 0f, damage, false, BULLET_RADIUS)
}

class RocketLauncher : BaseWeapon() {
    override val type = com.gao.metalslug.util.WeaponType.ROCKET_LAUNCHER
    override val name = "Rocket"
    override val damage = 80f
    override val fireRate = 1.2f
    override val projectileSpeed = 400f
    override val explosive = true

    override fun fire(origin: Vector2, facing: Facing): Bullet =
        spawn(origin, facing, dirX(facing) * projectileSpeed, 0f, damage, true, BULLET_RADIUS + 3f)
}
