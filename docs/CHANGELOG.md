# 更新日志

> Roguelike PVP Mod · 开发向变更记录（玩家视角见 [STATUS.md](STATUS.md)）  
> 最后更新：2026-06-14

---

## [0.4.0] — 阵营与计分（2026-06-14）

### 新增

- `/rl start` 开始对局：在线玩家自动分队（红/蓝，可配置 `team_count` 最多 4 队）
- 侧边栏 **阵营积分** 计分板，实时显示各队分数
- `/rl debug score <team> <amount>` 调试加分（`red`/`blue`/`green`/`yellow` 或 `1`–`4`）
- 任一方达到 `target_score`（默认 100）→ 聊天 + 标题播报胜利 → 对局 ENDED，不再加分
- 对局进行中（ACTIVE）时非 OP 也可 `/rl join` 进入竞技场

### 涉及代码

- `match/MatchManager.java`、`MatchState.java`、`MatchConfig.java`
- `team/TeamService.java`、`TeamColor.java`
- `score/ScoreService.java`
- `command/RlCommands.java`（start、debug score）
- `lobby/LobbyHandler.java`（竞技场门控联动对局状态）

---

## [未发版] — v0.3 大厅补丁（2026-06-14）

在 v0.4 开发前对 v0.3 大厅/竞技场做的稳定性与外观修复（模组版本号仍为 **0.3.0**）。

### 修复

- **出生不在大厅内**：地板 Y 改为固定 `minBuildHeight + 4`（超平坦草层），不再用高度图推算；`isInLobby` 增加 Y 范围判定；进服强制传送到大厅内出生点。
- **外墙地面缺口**：外墙从 `floorY` 起实心砌筑（含镶金黑石墙裙），不再从 `floorY + 1` 才开始。
- **多层重复大厅**：重建前 `clearLobbyVolume()` 清空 footprint；旧结构因检测条件变化会自动触发一次干净重建。
- **中心 5×5 地板洞**（约 `2.5, -60, 0.5`）：移除信标区域错误跳过铺地板的逻辑；中心地板与金十字通道连续。

### 调整

- 大厅外观：**金碧辉煌**封闭房间（平滑石英/砂岩/金块等原版方块），外包壳为石英 + 金块（**不用基岩**）。
- 竞技场平台 Y 与大厅对齐，统一使用 `LobbyWorldHeight`。
- 创建世界界面强制 **Roguelike PVP 超平坦**（客户端 mixin + datapack 预设）。

### 涉及代码

- `lobby/LobbyWorldHeight.java`（新）
- `lobby/LobbyStructureBuilder.java`
- `lobby/ArenaStructureBuilder.java`
- `lobby/LobbyHandler.java`
- `client/mixin/WorldCreationUiStateMixin.java`、`CreateWorldScreenMixin.java`
- `client/world/RoguelikeFlatWorld.java`

---

## [0.3.0] — 大厅与竞技场（2026-06-14）

### 新增

- 主世界 `(0, 0)` 程序化 **31×31 封闭大厅**；进存档默认落大厅。
- 主世界 `(512, 512)` **红混凝土竞技场平台**（约 97×97）。
- `/rl join`、`/rl leave` 在大厅与竞技场间传送。
- `arena_join_open` 配置门控；`spawn_in_lobby` 进服传送。
- 配置项：`lobby_spawn`、`arena_spawn` 等（`config/roguelikepvp.json`）。

### 方案

- **仅主世界**（`minecraft:overworld`），无自定义维度。

---

## [0.2.0] — 模组框架

- 模组 ID `roguelikepvp`；`ModConfig` + `/rl` 命令骨架。
- 得分代币物品、创造模式物品栏标签、中英文 lang。

---

## [0.1.0] — 工程基线

- Fabric 1.20.1 工程；`gradlew build` / `runClient` 可运行。
