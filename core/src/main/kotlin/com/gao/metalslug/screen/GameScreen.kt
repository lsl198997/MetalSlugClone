package com.gao.metalslug.screen

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.viewport.FitViewport
import com.gao.metalslug.MetalSlugGame
import com.gao.metalslug.entity.Boss
import com.gao.metalslug.entity.Bullet
import com.gao.metalslug.entity.Enemy
import com.gao.metalslug.entity.EntityPool
import com.gao.metalslug.entity.Explosion
import com.gao.metalslug.entity.Grenade
import com.gao.metalslug.entity.Infantry
import com.gao.metalslug.entity.Player
import com.gao.metalslug.entity.SuicideBomber
import com.gao.metalslug.entity.Turret
import com.gao.metalslug.entity.WeaponCrate
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.level.LevelRepository
import com.gao.metalslug.level.Spawn
import com.gao.metalslug.system.CameraController
import com.gao.metalslug.system.HUD
import com.gao.metalslug.system.InputController
import com.gao.metalslug.system.KeyboardInput
import com.gao.metalslug.system.TouchInput
import com.gao.metalslug.system.WorldRenderer
import com.gao.metalslug.util.Constants.GRAVITY
import com.gao.metalslug.util.Constants.GROUND_HEIGHT
import com.gao.metalslug.util.Constants.VIRTUAL_HEIGHT
import com.gao.metalslug.util.Constants.VIRTUAL_WIDTH
import com.gao.metalslug.util.EnemyType
import com.gao.metalslug.util.Facing
import com.gao.metalslug.util.Owner
import com.gao.metalslug.util.Palette
import com.gao.metalslug.util.WeaponType
import com.gao.metalslug.weapon.MachineGun
import com.gao.metalslug.weapon.Pistol
import com.gao.metalslug.weapon.RocketLauncher

enum class ScreenState { PLAYING, CLEAR, OVER }

/**
 * The gameplay screen. Owns the player, enemies, projectiles, boss, level,
 * camera, renderer, HUD and input, and drives the per-frame update/render loop.
 */
class GameScreen(private val game: MetalSlugGame, val levelIndex: Int) : com.badlogic.gdx.ScreenAdapter() {

    private val level: LevelData = LevelRepository.get(levelIndex)

    private val worldCamera = OrthographicCamera()
    private val worldViewport = FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, worldCamera)
    private val uiCamera = OrthographicCamera()
    private val uiViewport = FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, uiCamera)

    private val touch = TouchInput(uiCamera)
    private val key = KeyboardInput()
    private val input = InputController(touch, key)
    private val cameraController = CameraController(worldCamera, level.worldWidth)
    private val renderer = WorldRenderer(game.assets)
    private val hud = HUD()
    private val font = BitmapFont()
    private val touchShape = ShapeRenderer()

    private val player = Player(120f, GROUND_HEIGHT)
    private val enemies = mutableListOf<Enemy>()
    private val pendingSpawns = level.enemySpawns.toMutableList()
    private val bullets = mutableListOf<Bullet>()
    private val grenades = mutableListOf<Grenade>()
    private val explosions = mutableListOf<Explosion>()
    private val crates = level.weaponCrates.map { WeaponCrate(it.x, it.y, it.type) }.toMutableList()

    private var boss: Boss? = null
    private var bossSpawned = false
    private var paused = false
    private var state = ScreenState.PLAYING

    private val batch: SpriteBatch get() = game.batch

    override fun show() {
        Gdx.input.inputProcessor = null
        paused = false
        player.lives = game.lives
        game.audio.playMusic("sfx_bgm")
    }

    override fun render(dt: Float) {
        if (state == ScreenState.PLAYING && !paused) update(dt.coerceAtMost(0.05f))
        if (state != ScreenState.PLAYING || paused) return
        drawScene()
    }

    /** Draws the frozen world; used both during play and behind the pause overlay. */
    fun drawScene() {
        Gdx.gl.glClearColor(Palette.SKY_BOTTOM.r, Palette.SKY_BOTTOM.g, Palette.SKY_BOTTOM.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        worldViewport.apply()
        cameraController.update(player.pos.x)
        batch.projectionMatrix = worldCamera.combined
        batch.begin()
        renderer.render(batch, worldCamera, level, player, enemies, boss, bullets, grenades, explosions, crates)
        batch.end()

        uiViewport.apply()
        uiCamera.position.set(VIRTUAL_WIDTH / 2f, VIRTUAL_HEIGHT / 2f, 0f)
        uiCamera.update()
        hud.draw(batch, uiCamera, player, boss, game.score, level.name)

        touchShape.projectionMatrix = uiCamera.combined
        touch.draw(touchShape, font, batch)
    }

    fun resumeGame() {
        paused = false
        game.audio.playMusic("sfx_bgm")
        input.resetEdges()
    }

    // --------------------------------------------------------------- update

    private fun update(dt: Float) {
        uiCamera.position.set(VIRTUAL_WIDTH / 2f, VIRTUAL_HEIGHT / 2f, 0f)
        uiCamera.update()

        val input = this.input.poll()
        if (input.pausePressed) {
            paused = true
            game.audio.pauseMusic("sfx_bgm")
            game.setScreen(PauseScreen(game, this))
            return
        }

        player.update(dt, input, level.platforms)
        if (player.pos.y < -300f) player.health = 0

        // Firing.
        if (input.fireHeld && player.fireTimer <= 0f) {
            val w = player.currentWeapon
            bullets.add(w.fire(player.muzzle(), player.facing))
            player.fireTimer = 1f / w.fireRate
            game.audio.playSound("sfx_shoot")
        }
        if (input.grenadePressed) {
            player.throwGrenade()?.let { grenades.add(it); game.audio.playSound("sfx_grenade") }
        }
        if (input.switchWeaponPressed) {
            player.switchWeapon()
            game.audio.playSound("sfx_pickup")
        }

        // Spawn enemies as the player advances.
        spawnPending(player.pos.x + 250f)

        // Enemies.
        val eIter = enemies.iterator()
        while (eIter.hasNext()) {
            val e = eIter.next()
            e.update(dt, player, level, level.platforms, bullets)
            if (!e.alive) {
                game.score += e.scoreValue()
                if (e is SuicideBomber && e.isExploding()) {
                    explosions.add(Explosion(e.pos.x, e.centerY(), 90f, 0.4f))
                    game.audio.playSound("sfx_explosion")
                    if (player.invuln <= 0f && Vector2.dst(player.pos.x, player.pos.y + player.height / 2f, e.pos.x, e.centerY()) < 90f)
                        player.takeDamage(35)
                } else {
                    explosions.add(Explosion(e.pos.x, e.centerY(), 30f, 0.3f))
                    game.audio.playSound("sfx_hit")
                }
                eIter.remove()
            } else if (e.pos.y < -250f) {
                eIter.remove()
            } else if (player.invuln <= 0f && e.rect().overlaps(player.rect())) {
                // P2-3: 近身接触伤害（SuicideBomber 的 contactDamage=0，仅由爆炸造成伤害）
                player.takeDamage(e.contactDamage)
            }
        }

        // Boss spawn + update.
        if (!bossSpawned && player.pos.x > level.worldWidth - 1000f) {
            bossSpawned = true
            boss = Boss(Vector2(level.bossSpawn.x, level.bossSpawn.y))
        }
        val b = boss
        if (b != null) {
            b.update(dt, player, level, level.platforms, bullets)
            if (b.isDefeated()) {
                game.score += b.scoreValue()
                explosions.add(Explosion(b.pos.x, b.centerY(), 120f, 0.6f))
                game.audio.playSound("sfx_explosion")
                clearLevel()
                return
            }
        }

        updateBullets(dt)
        updateGrenades(dt)
        updateExplosions(dt)
        updateCrates()

        // Player death / life loss.
        if (player.health <= 0 && state == ScreenState.PLAYING) {
            game.lives -= 1
            player.lives = game.lives
            if (game.lives <= 0) {
                gameOver()
                return
            }
            val rx = (player.pos.x - 80f).coerceAtLeast(120f)
            player.respawn(rx, GROUND_HEIGHT)
            for (bl in bullets.filter { it.owner == Owner.ENEMY }) EntityPool.freeBullet(bl)
            bullets.removeAll { it.owner == Owner.ENEMY }
        }

        // Win by reaching the goal.
        if (state == ScreenState.PLAYING && level.isAtGoal(player.pos.x)) {
            clearLevel()
            return
        }
    }

    private fun spawnPending(triggerX: Float) {
        val it = pendingSpawns.iterator()
        while (it.hasNext()) {
            val s = it.next()
            if (s.x <= triggerX) {
                enemies.add(createEnemy(s))
                it.remove()
            }
        }
    }

    private fun createEnemy(spawn: Spawn): Enemy = when (spawn.type) {
        EnemyType.INFANTRY -> Infantry(Vector2(spawn.x, spawn.y))
        EnemyType.TURRET -> Turret(Vector2(spawn.x, spawn.y))
        EnemyType.SUICIDE -> SuicideBomber(Vector2(spawn.x, spawn.y))
    }

    private fun updateBullets(dt: Float) {
        val it = bullets.iterator()
        while (it.hasNext()) {
            val bullet = it.next()
            bullet.update(dt)
            var remove = false

            for (p in level.platforms) {
                if (!p.alive) continue
                if (bullet.rect().overlaps(p.rect)) {
                    if (p.breakable) p.alive = false
                    if (bullet.explosive) {
                        explode(bullet.pos.x, bullet.pos.y, 60f, 40f, false)
                        game.audio.playSound("sfx_explosion")
                    }
                    remove = true
                    break
                }
            }

            if (!remove) {
                if (bullet.owner == Owner.PLAYER) {
                    for (e in enemies) {
                        if (e.alive && bullet.rect().overlaps(e.rect())) {
                            e.takeDamage(bullet.damage.toInt())
                            if (bullet.explosive) {
                                explode(bullet.pos.x, bullet.pos.y, 60f, 40f, false)
                                game.audio.playSound("sfx_explosion")
                            }
                            remove = true
                            break
                        }
                    }
                    val b = boss
                    if (!remove && b != null && b.alive && bullet.rect().overlaps(bossRect(b))) {
                        b.takeDamage(bullet.damage.toInt())
                        if (bullet.explosive) {
                            explode(bullet.pos.x, bullet.pos.y, 60f, 40f, false)
                            game.audio.playSound("sfx_explosion")
                        }
                        remove = true
                    }
                } else {
                    if (player.invuln <= 0f && bullet.rect().overlaps(player.rect())) {
                        player.takeDamage(bullet.damage.toInt())
                        game.audio.playSound("sfx_hit")
                        remove = true
                    }
                }
            }

            if (!remove && bullet.isOffscreen(level.worldWidth, VIRTUAL_HEIGHT + 200f)) remove = true

            if (remove) {
                it.remove()
                EntityPool.freeBullet(bullet)
            }
        }
    }

    private fun updateGrenades(dt: Float) {
        val it = grenades.iterator()
        while (it.hasNext()) {
            val g = it.next()
            g.update(dt, GRAVITY)
            if (g.pos.y <= GROUND_HEIGHT) {
                g.pos.y = GROUND_HEIGHT
                g.vel.y = 0f
                g.vel.x *= 0.8f
            }
            if (!g.alive) {
                explode(g.pos.x, g.pos.y, g.explodeRadius, g.damage, true)
                game.audio.playSound("sfx_explosion")
                it.remove()
                EntityPool.freeGrenade(g)
            }
        }
    }

    private fun updateExplosions(dt: Float) {
        val it = explosions.iterator()
        while (it.hasNext()) {
            val ex = it.next()
            ex.update(dt)
            if (!ex.alive) it.remove()
        }
    }

    private fun updateCrates() {
        for (c in crates) {
            if (!c.alive) continue
            if (player.rect().overlaps(c.rect())) {
                c.alive = false
                player.pickupWeapon(makeWeapon(c.type))
                game.score += 50
                game.audio.playSound("sfx_pickup")
            }
        }
    }

    private fun makeWeapon(type: WeaponType) = when (type) {
        WeaponType.PISTOL -> Pistol()
        WeaponType.MACHINE_GUN -> MachineGun()
        WeaponType.ROCKET_LAUNCHER -> RocketLauncher()
    }

    private fun explode(x: Float, y: Float, radius: Float, damage: Float, hitPlayer: Boolean) {
        explosions.add(Explosion(x, y, radius, 0.4f))
        for (e in enemies) {
            if (e.alive && Vector2.dst(e.pos.x, e.centerY(), x, y) < radius) e.takeDamage(damage.toInt())
        }
        val b = boss
        if (b != null && b.alive && Vector2.dst(b.pos.x, b.centerY(), x, y) < radius + b.width / 2f) {
            b.takeDamage((damage * 0.5f).toInt())
        }
        if (hitPlayer && player.invuln <= 0f &&
            Vector2.dst(player.pos.x, player.pos.y + player.height / 2f, x, y) < radius
        ) {
            player.takeDamage((damage * 0.6f).toInt())
        }
    }

    private fun bossRect(b: Boss): Rectangle = Rectangle(b.pos.x - b.width / 2f, b.pos.y, b.width, b.height)

    // --------------------------------------------------------------- transitions

    private fun clearLevel() {
        state = ScreenState.CLEAR
        game.save.unlockLevel(level.id + 1)
        game.save.setHighScore(game.score)
        game.audio.playSound("sfx_levelclear")
        game.audio.stopMusic("sfx_bgm")
        game.setScreen(LevelCompleteScreen(game, levelIndex, game.score))
    }

    private fun gameOver() {
        state = ScreenState.OVER
        game.save.setHighScore(game.score)
        game.audio.playSound("sfx_gameover")
        game.audio.stopMusic("sfx_bgm")
        game.setScreen(GameOverScreen(game, levelIndex))
    }

    // --------------------------------------------------------------- lifecycle

    override fun resize(width: Int, height: Int) {
        worldViewport.update(width, height)
        uiViewport.update(width, height)
    }

    override fun hide() {}

    override fun dispose() {
        hud.dispose()
        font.dispose()
        touchShape.dispose()
    }
}
