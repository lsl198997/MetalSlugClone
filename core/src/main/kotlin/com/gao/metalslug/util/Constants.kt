package com.gao.metalslug.util

/** Global constants: virtual resolution, physics tuning, sizes. 1 world unit = 1 pixel. */
object Constants {
    const val VIRTUAL_WIDTH = 800f
    const val VIRTUAL_HEIGHT = 480f

    // Physics (units: pixels, seconds).
    const val GRAVITY = -1500f
    const val MOVE_SPEED = 210f
    const val JUMP_VELOCITY = 470f
    const val CROUCH_SPEED_MULT = 0.45f
    const val GRENADE_THROW_X = 260f
    const val GRENADE_THROW_Y = 380f

    // Ground / terrain.
    const val GROUND_HEIGHT = 64f

    // Player.
    const val PLAYER_WIDTH = 30f
    const val PLAYER_HEIGHT = 52f
    const val PLAYER_CROUCH_HEIGHT = 30f
    const val PLAYER_MAX_HEALTH = 100
    const val PLAYER_START_LIVES = 3
    const val PLAYER_INVULN_TIME = 1.2f

    // Bullets / projectiles.
    const val BULLET_RADIUS = 4f
    const val GRENADE_FUSE = 1.4f
    const val GRENADE_RADIUS = 70f

    // Layer count for the 8-level render order (see Layer enum).
    const val LAYER_COUNT = 8
}
