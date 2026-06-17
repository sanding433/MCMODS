# 技术架构

> Roguelike PVP Mod · Fabric 1.20.1 · Java 17

## 技术栈

| 项 | 选型 |
|----|------|
| 加载器 | Fabric Loader 0.15.11 |
| API | Fabric API 0.92.2+1.20.1 |
| 构建 | Gradle 8.8 + Fabric Loom 1.7 |
| 语言 | Java 17 |
| 映射 | Official Mojang Mappings |

## 当前代码状态

| 项 | 当前值 |
|----|--------|
| 模组 ID | `roguelikepvp` |
| 包名 | `com.roguelikepvp` |
| 入口类 | `RoguelikePvpMod` / `RoguelikePvpClient` |
| 已实现模块 | `config/`、`command/`、`item/`、`lobby/`、`match/`、`team/`、`score/`；客户端 `client/world/`、`client/mixin/` |

> **Agent 注意**：本项目使用 **Official Mojang Mappings**（如 `net.minecraft.world.item.Item`），与 Yarn 文档中的类名可能不同。

## 建议包结构（随版本逐步落地）

```
src/main/java/.../roguelikepvp/
├── RoguelikePvpMod.java          # ModInitializer
├── config/
│   └── ModConfig.java            # 可调数值（得分、复活时间等）
├── command/
│   └── RlCommands.java           # 调试/测试命令
├── match/
│   ├── MatchManager.java         # 对局状态机
│   ├── MatchState.java           # WAITING / ACTIVE / ENDED
│   └── MatchConfig.java          # 本局参数
├── team/
│   ├── TeamService.java
│   └── TeamColor.java
├── score/
│   └── ScoreService.java
├── lobby/
│   ├── LobbyHandler.java           # 进服传送、join/leave
│   ├── LobbyStructureBuilder.java  # 31×31 金厅
│   ├── ArenaStructureBuilder.java  # 红混凝土平台
│   └── LobbyWorldHeight.java       # 超平坦固定 floorY
├── boss/
│   └── BossSpawnService.java
├── mob/
│   └── ArenaMobSpawner.java
├── submit/
│   └── SubmitZoneHandler.java
├── item/
│   ├── ModItems.java
│   └── ScoreTokenItem.java
├── treasure/
│   ├── TreasureMapItem.java
│   └── RelicRegistry.java      # 占位遗物
├── player/
│   ├── RespawnHandler.java
│   └── DeathDropHandler.java
├── progression/
│   ├── LevelService.java
│   └── TalentPicker.java       # 占位天赋
└── world/
    └── ArenaChunkGenerator.java  # 固定点位 + 随机地形

src/client/java/.../roguelikepvp/client/
├── RoguelikePvpClient.java
├── world/
│   └── RoguelikeFlatWorld.java     # 超平坦 preset 辅助
├── mixin/
│   ├── WorldCreationUiStateMixin.java
│   └── CreateWorldScreenMixin.java
└── hud/
    └── ScoreHudOverlay.java
```

## 核心模块职责

### MatchManager（对局管理）

- 单例或维度级实例，管理一局生命周期
- 状态：`LOBBY` → `COUNTDOWN` → `ACTIVE` → `ENDING` → `RESET`
- 负责：创建/销毁竞技场实例、绑定玩家、触发结算

### 维度策略

**当前实现（v0.3）**：

1. **大厅**：主世界 `(0, 0)` 固定区域，程序化封闭金厅（`LobbyStructureBuilder`）
2. **竞技场**：主世界 `(512, 512)` 红混凝土平台（`ArenaStructureBuilder`）
3. **无自定义维度**；F3 始终为 `minecraft:overworld`

**后续（v0.11+）**：对局地图随机生成、结束销毁等，见 `docs/versions/v0.11.md`。

### 数据与同步

| 数据 | 存储 | 同步 |
|------|------|------|
| 阵营积分 | 服务端 Match 实例 | 计分板 + 自定义 HUD |
| 玩家局内等级/天赋 | 玩家 NBT 或 Attachment | 服务端权威 |
| 遗物归属 | Match 实例 Map | 服务端，效果通过 Attribute / StatusEffect 应用 |
| 藏宝图坐标 | 物品 NBT | 客户端显示 lore |

### 配置驱动

所有**未定设计**的数值放入 `config/roguelikepvp.json`（或 datagen），便于策划定稿后只改配置：

- `target_score`、`team_count`
- `boss_count_initial`、`boss_spawn_interval`
- `respawn_seconds`、`submit_radius`
- `relics_per_match`、`treasure_map_drop_chance`
- 占位天赋/遗物/装备 ID 列表

## 测试策略

| 类型 | 方式 |
|------|------|
| 本地开发 | `.\gradlew.bat runClient` |
| 单人验证 | 管理员命令模拟多阵营得分（`/rl debug ...`） |
| 对局日志 | `run/logs/latest.log` + `MatchManager` 结构化日志 |
| 版本验收 | 每版 `docs/versions/vX.Y.md` 中的「测试清单」 |

## 关键依赖（Fabric API 模块）

随功能引入，按需添加：

- `fabric-command-api-v2` — 命令
- `fabric-networking-api-v1` — 客户端 HUD 同步
- `fabric-object-builder-api-v1` — 实体/物品注册
- `fabric-lifecycle-events-v1` — 世界/玩家事件
- `fabric-dimensions-v1` — 自定义维度

## 与设计的映射

| 设计模块 | 架构落点 | 首版 |
|----------|----------|------|
| 大厅/竞技场 | `lobby/` | v0.3 ✅ |
| 阵营/胜利 | `team/` + `score/` | v0.4 |
| 提交 | `submit/` + `item/` | v0.5 |
| Boss | `boss/` | v0.6 |
| 小怪 | `mob/` | v0.7 |
| 复活 | `player/` | v0.8 |
| 藏宝图/遗物 | `treasure/` | v0.9 |
| 天赋 | `progression/` | v0.10 |
| 地图 | `world/` | v0.11 |
| 对局闭环 | `match/` 扩展 | v0.12 |

## Agent 开发约束

1. **先读** `docs/versions/vX.Y.md` 再写代码
2. **每版可测**：不得合并「半套系统」
3. **设计未定** → 占位 + 配置，不写死 lore/数值
4. **改包名/模组 ID** 在 v0.2 统一做，避免中途碎片化
