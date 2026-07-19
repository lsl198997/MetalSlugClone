package com.gao.metalslug.level

import com.badlogic.gdx.math.Rectangle
import com.gao.metalslug.util.EnemyType
import com.gao.metalslug.util.WeaponType

/** A solid (or breakable) platform. [alive] flips to false when destroyed. */
data class Platform(val rect: Rectangle, val breakable: Boolean) {
    var alive: Boolean = true
}

/** Enemy spawn point along the level. */
data class Spawn(val x: Float, val y: Float, val type: EnemyType)

/** Weapon pickup location. */
data class WeaponCrateData(val x: Float, val y: Float, val type: WeaponType)

/** Parallax background layer referencing a generated texture. */
data class BackgroundLayer(val textureName: String, val parallax: Float)

/**
 * Static description of one stage. Currently hardcoded (see [LevelRepository]);
 * a `loadFromJson` hook is reserved for future data-driven levels.
 */
data class LevelData(
    val id: Int,
    val name: String,
    val worldWidth: Float,
    val platforms: List<Platform>,
    val enemySpawns: List<Spawn>,
    val weaponCrates: List<WeaponCrateData>,
    val bossSpawn: Spawn,
    val goalX: Float,
    val bgLayers: List<BackgroundLayer>
) {
    fun getSpawnsBefore(x: Float): List<Spawn> = enemySpawns.filter { it.x <= x }
    fun isAtGoal(px: Float): Boolean = px >= goalX
}
