# MetalSlugClone —— 合金弹头风格横版射击（安卓 / libGDX）

> 一款《合金弹头》风格的横版卷轴射击游戏工程（**致敬/仿制，非官方**，全部美术程序生成、不含任何 SNK 版权素材）。
> 技术栈：Kotlin + libGDX 1.12.1，标准多模块 Gradle 工程（core + android），可在 Android Studio 导入编译运行。

## 玩法概览
- 横版卷轴推进，击杀敌人、拾取武器、抵达关卡终点或击败 Boss 过关。
- 2 个关卡（Desert Outpost / Arctic Fortress），每关末尾 1 个 Boss。
- 3 种武器：手枪 / 机枪 / 火箭筒（拾取武器箱切换）。
- 角色有血量 + 多条命，死亡可复活；关卡进度用 libGDX Preferences 本地保存。

## 工程结构
```
MetalSlugClone/
├─ build.gradle / settings.gradle / gradle.properties
├─ gradlew / gradlew.bat / gradle/wrapper/
├─ core/                      # 全部游戏逻辑（跨平台）
│  ├─ build.gradle
│  └─ src/main/kotlin/com/gao/metalslug/
│     ├─ MetalSlugGame.kt      # 入口 + Screen 路由
│     ├─ screen/               # 主菜单/选关/设置/游戏/暂停/过关/失败
│     ├─ entity/               # Player / Enemy(Infantry,Turret,SuicideBomber) / Boss / Bullet / Grenade ...
│     ├─ weapon/  level/  system/  audio/  save/  util/
│     └─ assets/audio/*.wav    # 占位音效（Python 生成，可替换）
└─ android/                   # 安卓启动器与配置
   ├─ build.gradle / AndroidManifest.xml / proguard-rules.pro
   └─ src/main/kotlin/com/gao/metalslug/android/AndroidLauncher.kt
```

## 如何导入并运行（Android Studio）
1. 打开 Android Studio → `File → Open` → 选择本目录 `MetalSlugClone`（识别为多模块 Gradle 工程）。
2. 设置 `local.properties` 的 `sdk.dir` 指向本地 Android SDK。
3. 同步 Gradle（工程已声明 `distributionUrl=...gradle-8.5-bin.zip`，联网会自动下载 wrapper；若需命令行 `./gradlew`，先本地执行一次 `gradle wrapper --gradle-version 8.5` 生成 `gradle-wrapper.jar`）。
4. 要求：compileSdk/targetSdk 34、minSdk 21、JDK/Java 17（Gradle JVM 设为 17）。
5. 连接安卓设备或启动模拟器（**横屏**），运行 `android` 模块即可安装游玩。

> 桌面快速调试：本工程仅含 core+android。如需在电脑跑，可另行加一个 libGDX `gdx-backend-lwjgl3` 的 desktop 模块。

## 操作方式
**键盘（调试 / 外接键盘）**
| 键 | 动作 |
|---|---|
| A / D 或 ← / → | 左 / 右移动 |
| W / ↑ / 空格 | 跳跃（按住略延滞空） |
| S / ↓ | 蹲下 |
| J / F | 开火（按住连射） |
| K | 投掷手雷 |
| L | 切换武器 |
| Esc | 暂停 |

**触屏（真机）**：左半屏虚拟摇杆 + 跳/蹲按钮；右半屏 开火/手雷/换枪 按钮；右上角暂停。

## 替换美术 / 音效
- 美术：`core/src/main/kotlin/com/gao/metalslug/util/AssetFactory.kt` 用 Pixmap 程序生成占位图（集中在 `Palette.kt`）。要换正式美术，把生成逻辑改为 `Gdx.files.internal("tex_xxx.png")` 加载即可（资源命名约定 `tex_*`）。
- 音效：`core/assets/audio/` 下 8 个占位 `sfx_*.wav`（shoot/explosion/hit/grenade/pickup/levelclear/gameover/bgm），直接替换同名文件即可；文件缺失时 `AudioManager` 会静默降级不崩溃。

## 已知限制
- 本工程未经 Gradle 真实编译（交付环境无 Android SDK）；代码已做全局一致性审查 + 静态验收，首次在 Android Studio 同步时可能需微调版本兼容。
- 占位美术为程序生成像素图，占位音效为极简 beep；Boss 为两阶段简化 AI；关卡为硬编码（预留 JSON 加载接口）。
- 屏幕切换资源释放（P2-1）等打磨项可后续迭代。

详见同目录 `PRD_合金弹头仿制游戏.md`、`ARCH_合金弹头仿制游戏.md`、`QA_Report.md`。
