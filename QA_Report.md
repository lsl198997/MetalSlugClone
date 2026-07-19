# MetalSlugClone 验收审查报告（QA）

**审查人**：严过关（software-qa-engineer）
**工程路径**：`c:\Users\win\WorkBuddy\App\MetalSlugClone\`
**审查方式**：静态审查 + 引用一致性核对 + libGDX/Kotlin API 用法核查（本环境无 Android SDK，未执行 Gradle 编译）
**引擎版本**：libGDX 1.12.1 / Kotlin 1.9.22 / AGP 8.2.2

---

## 1. 审查范围与文件数

| 类别 | 数量 | 说明 |
|---|---|---|
| Kotlin 源文件（实际存在） | **36** | 预期 37；`entity/Turret.kt` 缺失（见 P0-1） |
| 资源（wav 音频） | 8 | `sfx_bgm/shoot/explosion/hit/grenade/levelclear/gameover/pickup`，与 `AudioManager.loadAll()` 名称完全匹配 |
| Gradle/配置 | root `build.gradle`、`settings.gradle`、`gradle.properties`、`core/build.gradle`、`android/build.gradle`、`gradle-wrapper.properties`、`AndroidManifest.xml` | 均存在 |
| Android 资源 | 5×mipmap + 3×values(xml) | 存在且被 Manifest 引用 |

逐文件审查覆盖：GameScreen / 6 个菜单类 Screen / Player / Enemy / Infantry / SuicideBomber / Boss / Bullet / Grenade / WeaponCrate / Explosion / EntityPool / InputController(+KeyboardInput) / InputState / TouchInput / CollisionSystem / CameraController / HUD / WorldRenderer / Constants / Palette / MathExt / Enums / AssetFactory / SkinFactory / Weapon / LevelData / LevelRepository / AudioManager / SaveManager / MetalSlugGame / AndroidLauncher。

> 与交付报告声称的文件树相比，存在两处不一致：
> - 报告称 `entity/Turret.kt` 存在，实际**缺失**（阻断编译）。
> - 报告称 `core/assets/audio/gen_assets.py` 存在，实际**缺失**（非阻断，wav 已就位，生成脚本无需编译）。

---

## 2. 缺陷清单

### P0 — 阻断编译（必须修复才能编译）

#### P0-1 `Turret` 实体类文件缺失
- **位置**：`GameScreen.kt:22`（import）、`GameScreen.kt:236`（`EnemyType.TURRET -> Turret(...)`）、`LevelRepository.kt:37,41`（引用 `EnemyType.TURRET` 生成刷怪点）
- **现象**：`import com.gao.metalslug.entity.Turret` 无法解析；`createEnemy()` 中实例化不存在的 `Turret` 类 → 全工程编译失败。`entity/` 目录无 `Turret.kt`（其余 10 个实体类齐全）。
- **根因**：交付时漏提交了该文件，`EnemyType.TURRET` 枚举值已存在且 LevelRepository 已布置 Turret 刷怪点，但对应实现类未落地。
- **建议修复**：新增 `core/src/main/kotlin/com/gao/metalslug/entity/Turret.kt`，仿照 `Infantry`/`SuicideBomber` 继承 `Enemy`，实现 `update` 与 `type`：
```kotlin
package com.gao.metalslug.entity

import com.badlogic.gdx.math.Vector2
import com.gao.metalslug.level.LevelData
import com.gao.metalslug.level.Platform
import com.gao.metalslug.util.Constants.GRAVITY
import com.gao.metalslug.util.EnemyState
import com.gao.metalslug.util.EnemyType

/** 固定炮塔：贴地生根，进入射程后向玩家开火。 */
class Turret(pos: Vector2) : Enemy(pos, Vector2(), 80, 48f, 40f) {
    override val type = EnemyType.TURRET
    override var contactDamage = 15
    private var fireCd = 1.2f

    override fun update(dt: Float, player: Player, level: LevelData, platforms: List<Platform>, bullets: MutableList<Bullet>) {
        facing = if (player.pos.x >= pos.x) com.gao.metalslug.util.Facing.RIGHT else com.gao.metalslug.util.Facing.LEFT
        vel.y += GRAVITY * dt
        val res = com.gao.metalslug.system.CollisionSystem.moveAndCollide(pos, vel, width, height, dt, platforms)
        onGround = res.onGround
        fireCd -= dt
        if (kotlin.math.abs(player.pos.x - pos.x) < 560f && fireCd <= 0f && onGround) {
            fireCd = 1.4f
            fireAtPlayer(player, 300f, 14f, bullets)
        }
    }
    override fun scoreValue(): Int = 120
}
```
> 资源侧已就绪：WorldRenderer.kt:69 已为 `EnemyType.TURRET` 提供 `tex_turret`，AssetFactory.kt:38 已生成该贴图，无需改动渲染/资源。

**结论**：除 P0-1 外，未再发现其他阻断编译问题（包名全部与目录一致；`KeyboardInput` 实际定义在 `InputController.kt` 内，import 可解析；weapon/LevelData 的子类与字段齐全；所有 `tex_*`/`sfx_*` 资源名与生成/加载逻辑一致）。

---

### P1 — 功能错误（编译通过但行为错误）

本次审查**未发现**会破坏编译后运行逻辑的 P1 级缺陷。胜负闭环、命数、解锁、音频容错、相机/碰撞/HUD 驱动均经逐行核对，引用签名与 libGDX API 使用合法。下列条目中仅“Boss 可被绕过”属设计层面瑕疵，归为 P2。

---

### P2 — 瑕疵 / 隐患（不影响首编，建议后续打磨）

#### P2-1 关卡切换时屏幕资源泄漏
- **位置**：`GameScreen.kt:392`（dispose）、所有 Screen 的 `dispose()`
- **现象**：libGDX `Game.setScreen()` **不会**调用旧 Screen 的 `dispose()`（`dispose()` 仅作用于 `ApplicationListener`）。每次重开关卡都会新建 `BitmapFont`/`ShapeRenderer`/`HUD`（HUD 内另含 `BitmapFont`+`ShapeRenderer`），旧实例直到应用退出才由 `MetalSlugGame.dispose()` 释放 → 反复切换关卡累积泄漏。
- **建议**：将屏幕级资源在 `hide()` 中释放，或在 `setScreen` 自定义封装里调用旧屏 `dispose()`。

#### P2-2 Boss 非硬性关卡门，可被“绕过”
- **位置**：`GameScreen.kt:181`（Boss 刷新条件 `pos.x > worldWidth-1000`）vs `GameScreen.kt:217`（到达 `goalX = worldWidth-150` 即 `clearLevel()`）
- **现象**：Boss 在 x≈2600（L1）刷新，但终点在 x≈3450。玩家可不与 Boss 交战直接跑到终点触发 `LevelComplete`，Boss 形同虚设。
- **建议**：Boss 出现后将其设为硬门（如 Boss 未击败前禁止越过 `bossSpawn.x` 之后的目标线，或到达终点时若 Boss 仍存活则改为强制战斗）。

#### P2-3 敌人接触伤害（`contactDamage`）从未被应用
- **位置**：`Enemy.kt:27`（`contactDamage` 字段）、各敌人子类赋值，但 `GameScreen.kt` 碰撞逻辑中无任何对 `e.contactDamage` 的引用
- **现象**：敌人仅通过子弹/自爆造成伤害，近身接触不掉血；`contactDamage` 成为死代码。
- **建议**：在敌人矩形与玩家矩形重叠且 `player.invuln<=0` 时施加 `e.contactDamage`。

#### P2-4 暂停时背景音乐不暂停
- **位置**：`PauseScreen.kt`（仅切输入处理器，未暂停 `sfx_bgm`）
- **现象**：进入暂停界面后 BGM 继续播放（仅静音开关会 pause 所有 Music）。属体验瑕疵。
- **建议**：`PauseScreen.show()` 中 `game.audio.pauseMusic("sfx_bgm")`，`resume()` 时再 `playMusic`。

#### P2-5 交付文件树与报告不一致
- **位置**：`core/assets/`（缺 `gen_assets.py`）、`entity/`（缺 `Turret.kt`）
- **现象**：交付文档声称存在的两个文件实际缺失；其中 `gen_assets.py` 因 wav 已生成不影响构建，可忽略；`Turret.kt` 已在 P0-1 处理。

#### P2-6 `gradle-wrapper.jar` 缺失
- **位置**：`gradle/wrapper/`（仅有 `gradle-wrapper.properties`，其注释已说明）
- **现象**：命令行 `./gradlew` 无法运行（缺 jar）。但 **Android Studio 打开工程时会自动生成/补全 wrapper 并同步**，不影响“在 Android Studio 直接编译运行”判定。
- **建议**：交付前用 `gradle wrapper --gradle-version 8.5` 生成 jar，或注明用 Android Studio 导入。

#### P2-7 core 资源目录覆盖式声明（无害）
- **位置**：`core/build.gradle` `resources { srcDirs = ['assets'] }`
- **现象**：`srcDirs =` 会**替换**默认 `src/main/resources` 源集（当前无其它资源，故无影响）。
- **建议**：改为 `srcDir 'assets'` 以“追加”更稳妥。

#### P2-8 死代码 / 语义小问题（非缺陷）
- `Enums.kt`：`Layer`、`Constants.LAYER_COUNT` 未被使用；`Boss.type == EnemyType.INFANTRY` 语义上把 Boss 标记为步兵类型（因 Boss 不在 `enemies` 列表中，目前无副作用，仅可读性隐患）。
- 上述不影响编译与运行，记录备查。

---

## 3. 智能路由判定

**路由 → Engineer（源码有 Bug 需修复）**

理由：发现的唯一阻断性问题（P0-1 缺失 `Turret.kt`）属于**源码缺失/实现缺陷**，需工程师新增实体类文件；其余皆为工程性打磨（P2），由工程师在后续迭代处理。本次无测试代码，故 **QA** 路由不适用；并非 **NoOne**（存在 P0 阻断编译项）。

---

## 4. 总体结论

**判定：当前不能直接判定“可在 Android Studio 编译运行”——存在 1 个 P0 阻断编译缺陷（缺失 `Turret.kt`），必须先修复。修复 P0-1 后，其余源码、引用、libGDX API、资源路径、关卡数据均核对一致，预期可在 Android Studio 直接编译通过。**

**首次编译最可能需要处理的 3–5 个点（按优先级）：**

1. **新增 `entity/Turret.kt`**（P0-1）：不补则整个工程编译失败，这是唯一硬性阻断项。
2. **补全 Gradle Wrapper**（P2-6）：若用命令行 `./gradlew` 构建会报 “Error: Could not find or load main class org.gradle.wrapper.GradleWrapperMain”；用 Android Studio 导入则可自动处理，但正式交付建议补 `gradle-wrapper.jar`。
3. **确认本地有 Android SDK + 网络可拉取依赖**（环境侧）：`compileSdk 34` / `agp 8.2.2` / `gdx 1.12.1` / `kotlin 1.9.22` 需在 Android Studio 中可通过 google()/mavenCentral() 下载，首次同步耗时较长。
4. **assets 合并校验**（已核对通过，仅校验）：`android/build.gradle` 的 `assets.srcDirs = ['../core/assets']` 与 `core/build.gradle` 的 `resources.srcDirs=['assets']` 都会把 8 个 wav 纳入；首次构建后可在 `app/build/intermediates` 确认 `audio/*.wav` 已打包。
5. **屏幕资源泄漏**（P2-1，可后置）：不修不影响首编与首跑，但长时间多关卡游玩存在 BitmapFont/ShapeRenderer 累积泄漏，建议正式发布前处理。

**附：已验证正确的关键点（供工程师放心）**
- 包名与目录 100% 一致；`KeyboardInput` 位于 `InputController.kt`（非独立文件），import 合法。
- 所有方法/字段签名引用一致：`Player.update/throwGrenade/muzzle/switchWeapon/pickupWeapon/respawn/takeDamage`、`Enemy.update/takeDamage/rect/centerY/scoreValue`、`Boss.update/isDefeated/scoreValue`、`Bullet.reset/update/rect/isOffscreen`、`Grenade.reset/update`、`EntityPool.obtain/free`、`Weapon.fire` 及三个子类、`LevelData`/`LevelRepository` 字段、`SaveManager`/`AudioManager` 接口、`CollisionSystem.moveAndCollide`、`CameraController.update`、`HUD.draw`、`WorldRenderer.render` 均与调用方匹配。
- libGDX API 用法合法：`Texture(Pixmap)` 后均 `dispose()`；`ShapeRenderer` begin/end 配对；`FitViewport.apply()` 配合各自相机；`Preferences` 读写 key 一致（`unlocked_level`/`high_score`/`muted`）；`AudioManager` 全路径 try/catch 静默降级、静音开关生效。
- 硬核逻辑闭环完整：MetalSlugGame 路由可达全部 7 个 Screen；GameScreen 正确驱动 update/render/输入/相机/碰撞/HUD；Boss 击败→`clearLevel`→解锁下一关；命数耗尽→`gameOver`；`SaveManager` 正确读写解锁关卡；两关数据（Desert Outpost 3600px / Arctic Fortress 4200px）与 `LevelData` 字段完全匹配。
