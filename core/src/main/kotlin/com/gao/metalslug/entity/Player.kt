package com.gao.metalslug.entity

import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.Platform
import com.gao.metalslug.system.CollisionSystem
import com.gao.metalslug.util.Facing
import com.gao.metalslug.system.InputState
import com.gao.metalslug.util.Constants.CROUCH_SPEED_MULT
import com.gao.metalslug.util.Constants.GRAVITY
import com.gao.metalslug.util.Constants.GRENADE_THROW_X
import com.gao.metalslug.util.Constants.GRENADE_THROW_Y
import com.gao.metalslug.util.Constants.JUMP_VELOCITY
import com.gao.metalslug.util.Constants.MOVE_SPEED
import com.gao.metalslug.util.Constants.PLAYER_CROUCH_HEIGHT
import com.gao.metalslug.util.Constants.PLAYER_HEIGHT
import com.gao.metalslug.util.Constants.PLAYER_INVULN_TIME
import com.gao.metalslug.util.Constants.PLAYER_MAX_HEALTH
import com.gao.metalslug.util.Constants.PLAYER_START_LIVES
import com.gao.metalslug.util.Constants.PLAYER_WIDTH
import com.gao.metalslug.util.PlayerState
import com.gao.metalslug.weapon.Pistol
import com.gao.metalslug.weapon.Weapon

/**
 * The player avatar. Position [pos] is the feet (bottom-center). Handles
 * run / jump / crouch / fire-rate / grenade cooldown / weapon switching / damage
 * and respawn with i-frames.
 */
class Player(startX: Float, groundY: Float) {

    val pos = Vector2(startX, groundY)
    val vel = Vector2()
    var health = PLAYER_MAX_HEALTH
    val maxHealth = PLAYER_MAX_HEALTH
    var lives = PLAYER_START_LIVES
    var facing = Facing.RIGHT
    var onGround = false
    var crouching = false
    var state = PlayerState.IDLE
    var invuln = 0f
    var width = PLAYER_WIDTH
    var height = PLAYER_HEIGHT

    val inventory: MutableList<Weapon> = mutableListOf(Pistol())
    var weaponIndex = 0
    val currentWeapon: Weapon get() = inventory[weaponIndex]

    var fireTimer = 0f
    var grenadeCooldown = 0f

    fun rect(): Rectangle = Rectangle(pos.x - width / 2f, pos.y, width, height)

    fun update(dt: Float, input: InputState, platforms: List<Platform>) {
        if (invuln > 0f) invuln -= dt
        if (fireTimer > 0f) fireTimer -= dt
        if (grenadeCooldown > 0f) grenadeCooldown -= dt

        var move = 0f
        if (input.moveLeft) move -= 1f
        if (input.moveRight) move += 1f
        crouching = input.crouchHeld && onGround

        val speed = if (crouching) MOVE_SPEED * CROUCH_SPEED_MULT else MOVE_SPEED
        vel.x = move * speed
        if (move < 0f) facing = Facing.LEFT
        else if (move > 0f) facing = Facing.RIGHT

        if (input.jumpPressed && onGround && !crouching) {
            vel.y = JUMP_VELOCITY
            onGround = false
        }

        vel.y += GRAVITY * dt

        val res = CollisionSystem.moveAndCollide(pos, vel, width, height, dt, platforms)
        onGround = res.onGround

        height = if (crouching) PLAYER_CROUCH_HEIGHT else PLAYER_HEIGHT

        state = when {
            health <= 0 -> PlayerState.DEAD
            !onGround -> PlayerState.JUMP
            crouching -> PlayerState.CROUCH
            move != 0f -> PlayerState.RUN
            else -> PlayerState.IDLE
        }
    }

    fun muzzle(): Vector2 {
        val my = pos.y + height * 0.6f
        val mx = pos.x + (if (facing == Facing.RIGHT) 1f else -1f) * (width / 2f + 2f)
        return Vector2(mx, my)
    }

    fun takeDamage(d: Int) {
        if (invuln > 0f || health <= 0) return
        health -= d
        if (health < 0) health = 0
        invuln = PLAYER_INVULN_TIME
    }

    fun respawn(x: Float, groundY: Float) {
        pos.set(x, groundY)
        vel.set(0f, 0f)
        health = maxHealth
        invuln = PLAYER_INVULN_TIME
        facing = Facing.RIGHT
        crouching = false
        height = PLAYER_HEIGHT
        state = PlayerState.IDLE
    }

    fun switchWeapon() {
        if (inventory.size <= 1) return
        weaponIndex = (weaponIndex + 1) % inventory.size
    }

    fun pickupWeapon(w: Weapon) {
        if (inventory.none { it.type == w.type }) inventory.add(w)
    }

    fun throwGrenade(): Grenade? {
        if (grenadeCooldown > 0f) return null
        grenadeCooldown = 1.0f
        val g = EntityPool.obtainGrenade()
        val dir = if (facing == Facing.RIGHT) 1f else -1f
        g.reset(pos.x + dir * width / 2f, pos.y + height * 0.6f, dir * GRENADE_THROW_X, GRENADE_THROW_Y)
        return g
    }

    val isDead: Boolean get() = health <= 0
}
