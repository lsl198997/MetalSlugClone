package com.gao.metalslug.level

import com.badlogic.gdx.math.Rectangle
import com.gao.metalslug.util.Constants.GROUND_HEIGHT
import com.gao.metalslug.util.EnemyType
import com.gao.metalslug.util.WeaponType

/**
 * Level source. Two stages are hardcoded here; swap this for a JSON loader
 * later without touching gameplay code (the rest of the game only depends on
 * [LevelData]).
 */
object LevelRepository {

    val levels: List<LevelData> = listOf(buildLevel1(), buildLevel2())

    fun count(): Int = levels.size

    fun get(index: Int): LevelData = levels[index.coerceIn(0, levels.lastIndex)]

    private fun platform(x: Float, y: Float, w: Float, h: Float, breakable: Boolean = false) =
        Platform(Rectangle(x, y, w, h), breakable)

    private fun buildLevel1(): LevelData {
        val worldWidth = 3600f
        val platforms = mutableListOf<Platform>()
        platforms.add(platform(0f, 0f, worldWidth, GROUND_HEIGHT)) // ground
        platforms.add(platform(500f, 150f, 160f, 24f))
        platforms.add(platform(900f, 220f, 160f, 24f))
        platforms.add(platform(1400f, 170f, 200f, 24f, breakable = true))
        platforms.add(platform(2000f, 240f, 180f, 24f))
        platforms.add(platform(2600f, 180f, 200f, 24f))
        platforms.add(platform(3000f, 250f, 160f, 24f))

        val spawns = mutableListOf<Spawn>()
        spawns.add(Spawn(700f, GROUND_HEIGHT, EnemyType.INFANTRY))
        spawns.add(Spawn(1100f, GROUND_HEIGHT, EnemyType.TURRET))
        spawns.add(Spawn(1500f, GROUND_HEIGHT, EnemyType.INFANTRY))
        spawns.add(Spawn(1750f, GROUND_HEIGHT, EnemyType.SUICIDE))
        spawns.add(Spawn(2200f, GROUND_HEIGHT, EnemyType.INFANTRY))
        spawns.add(Spawn(2500f, GROUND_HEIGHT, EnemyType.TURRET))
        spawns.add(Spawn(2950f, GROUND_HEIGHT, EnemyType.SUICIDE))

        val crates = listOf(
            WeaponCrateData(950f, 244f, WeaponType.MACHINE_GUN),
            WeaponCrateData(2050f, 264f, WeaponType.ROCKET_LAUNCHER)
        )

        val bossSpawn = Spawn(worldWidth - 400f, GROUND_HEIGHT + 210f, EnemyType.INFANTRY)
        val bg = listOf(
            BackgroundLayer("tex_bg_far", 0.1f),
            BackgroundLayer("tex_bg_near", 0.5f)
        )
        return LevelData(1, "Desert Outpost", worldWidth, platforms, spawns, crates, bossSpawn, worldWidth - 150f, bg)
    }

    private fun buildLevel2(): LevelData {
        val worldWidth = 4200f
        val platforms = mutableListOf<Platform>()
        platforms.add(platform(0f, 0f, worldWidth, GROUND_HEIGHT))
        platforms.add(platform(400f, 180f, 150f, 24f))
        platforms.add(platform(800f, 260f, 150f, 24f, breakable = true))
        platforms.add(platform(1200f, 200f, 180f, 24f))
        platforms.add(platform(1700f, 280f, 160f, 24f))
        platforms.add(platform(2200f, 200f, 200f, 24f, breakable = true))
        platforms.add(platform(2800f, 260f, 180f, 24f))
        platforms.add(platform(3300f, 200f, 200f, 24f))
        platforms.add(platform(3700f, 280f, 160f, 24f))

        val spawns = mutableListOf<Spawn>()
        spawns.add(Spawn(600f, GROUND_HEIGHT, EnemyType.INFANTRY))
        spawns.add(Spawn(900f, GROUND_HEIGHT, EnemyType.SUICIDE))
        spawns.add(Spawn(1300f, GROUND_HEIGHT, EnemyType.TURRET))
        spawns.add(Spawn(1600f, GROUND_HEIGHT, EnemyType.INFANTRY))
        spawns.add(Spawn(1900f, GROUND_HEIGHT, EnemyType.SUICIDE))
        spawns.add(Spawn(2300f, GROUND_HEIGHT, EnemyType.INFANTRY))
        spawns.add(Spawn(2700f, GROUND_HEIGHT, EnemyType.TURRET))
        spawns.add(Spawn(3100f, GROUND_HEIGHT, EnemyType.SUICIDE))
        spawns.add(Spawn(3500f, GROUND_HEIGHT, EnemyType.INFANTRY))

        val crates = listOf(
            WeaponCrateData(820f, 284f, WeaponType.MACHINE_GUN),
            WeaponCrateData(2820f, 284f, WeaponType.ROCKET_LAUNCHER)
        )

        val bossSpawn = Spawn(worldWidth - 400f, GROUND_HEIGHT + 210f, EnemyType.INFANTRY)
        val bg = listOf(
            BackgroundLayer("tex_bg_far", 0.1f),
            BackgroundLayer("tex_bg_near", 0.5f)
        )
        return LevelData(2, "Arctic Fortress", worldWidth, platforms, spawns, crates, bossSpawn, worldWidth - 150f, bg)
    }
}
