package com.gao.metalslug.util

import com.badlogic.gdx.graphics.Color

/**
 * Central restricted palette. All placeholder art draws from these colors so the
 * pixel-art look stays consistent and zero copyrighted assets are referenced.
 */
object Palette {
    // Background / sky.
    val SKY_TOP = Color(0x16213eff)
    val SKY_BOTTOM = Color(0x3a6ea5ff)
    val HILL_FAR = Color(0x2a3a5cff)
    val HILL_NEAR = Color(0x223047ff)

    // Terrain.
    val GROUND = Color(0x6b4f2aff)
    val GROUND_TOP = Color(0x8a6a3aff)
    val PLATFORM = Color(0x5a5a66ff)
    val PLATFORM_EDGE = Color(0x7a7a88ff)
    val PLATFORM_BREAKABLE = Color(0x9a7b4fff)
    val PLATFORM_BREAKABLE_EDGE = Color(0xc79a5fff)

    // Player.
    val PLAYER = Color(0x4caf50ff)
    val PLAYER_HEAD = Color(0xffe0b2ff)
    val PLAYER_CROUCH = Color(0x388e3cff)
    val PLAYER_BULLET = Color(0xffe066ff)

    // Enemies.
    val ENEMY = Color(0xc0392bff)
    val ENEMY_HEAD = Color(0xffccccff)
    val TURRET = Color(0x7f8c8dff)
    val TURRET_BARREL = Color(0xbdc3c7ff)
    val SUICIDE = Color(0xe67e22ff)
    val SUICIDE_HEAD = Color(0xffd9a0ff)
    val ENEMY_BULLET = Color(0xff5252ff)

    // Boss.
    val BOSS = Color(0x8e44adff)
    val BOSS_EDGE = Color(0xbb8fccff)
    val BOSS_BULLET = Color(0xff4ff0ff)

    // Grenade / explosion.
    val GRENADE = Color(0x2ecc71ff)
    val EXPLOSION = Color(0xff7043ff)
    val EXPLOSION_CORE = Color(0xffe082ff)

    // Pickups.
    val CRATE = Color(0xf1c40fff)
    val CRATE_EDGE = Color(0x000000ff)

    // HUD.
    val HUD_BG = Color(0x00000099.toInt())
    val HUD_PANEL = Color(0x102030cc.toInt())
    val HUD_FG = Color.WHITE
    val HUD_HP = Color(0x2ecc71ff)
    val HUD_HP_LOW = Color(0xe74c3cff)
    val HUD_BOSS = Color(0xe74c3cff)
    val HUD_TEXT = Color.WHITE
    val TOUCH_BG = Color(0xffffff33.toInt())
    val TOUCH_EDGE = Color(0xffffffaa.toInt())
}
