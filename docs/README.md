# 文档索引

> **新对话 Agent 请从这里开始。**

## 项目是什么

**Roguelike PVP** — Minecraft Fabric 模组：大厅 + 独立小世界，阵营积分对抗，Boss/小怪/藏宝图多路线得分。

- 原始设计：`../设计思路文档.docx`
- 整理规格：[DESIGN.md](DESIGN.md)
- **游戏里能看到什么**：[STATUS.md](STATUS.md)（**仅玩家视角**）
- 当前待办：[TODO.md](TODO.md)（**下一步 v0.4**）

## 阅读顺序

```
1. docs/README.md     ← 你在这里
2. docs/STATUS.md   ← 进游戏能看到什么（玩家视角）
3. docs/TODO.md       ← 接下来做什么
4. docs/versions/vX.Y.md  ← 本版本验收标准
5. docs/DESIGN.md     ← 玩法设计（需要时）
6. docs/ARCHITECTURE.md ← 代码落点（写代码时）
7. docs/DEVELOPMENT.md  ← 构建/测试命令
```

## 文档一览

| 文档 | 说明 |
|------|------|
| [STATUS.md](STATUS.md) | **进游戏能看到什么**（物品、界面、聊天文字） |
| [VISION.md](VISION.md) | 愿景、范围、分层交付策略 |
| [DESIGN.md](DESIGN.md) | 从 docx 整理的设计规格（canonical） |
| [ARCHITECTURE.md](ARCHITECTURE.md) | 包结构、模块、技术选型 |
| [ROADMAP.md](ROADMAP.md) | 版本路线图与依赖 |
| [TODO.md](TODO.md) | 分版本待办 + 设计待定区 |
| [CHANGELOG.md](CHANGELOG.md) | 开发向更新日志 |
| [DEVELOPMENT.md](DEVELOPMENT.md) | 环境、命令、测试 |
| [versions/](versions/) | 每版本详细规格与测试清单 |

## 工程事实（避免误解）

| 项 | 值 |
|----|-----|
| 路径 | `c:\Users\26467\Desktop\projects\minecraft-mod` |
| MC 版本 | 1.20.1 |
| 加载器 | Fabric |
| Java | 17 |
| 当前模组 ID | `roguelikepvp` |
| 已完成版本 | v0.1、v0.2、v0.3 |
| 下一步 | v0.4 阵营与计分 |
| 测试命令 | `.\gradlew.bat runClient` |

## 重要约定

1. **每版本必须有可测试成品** — 见 `versions/vX.Y.md`
2. **设计未定项不得硬编码** — 用占位 + `config/roguelikepvp.json`
3. **设计待定区在 TODO 末尾** — 用户策划完成前不展开实现
4. **docx 与 DESIGN.md 冲突** — 以用户最新 docx 为准
