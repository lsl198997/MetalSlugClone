package com.gao.metalslug.util

/** Shared enums for the whole game. */
enum class Facing { LEFT, RIGHT }

enum class Owner { PLAYER, ENEMY }

enum class WeaponType { PISTOL, MACHINE_GUN, ROCKET_LAUNCHER }

enum class PlayerState { IDLE, RUN, JUMP, CROUCH, FIRE, HURT, DEAD }

enum class EnemyState { PATROL, CHASE, ATTACK, DEAD }

enum class EnemyType { INFANTRY, TURRET, SUICIDE }

/** 8-level render order, painted back-to-front. */
enum class Layer { BG_FAR, BG_NEAR, TERRAIN, ENTITY, PROJECTILE, PLAYER, HUD, OVERLAY }
