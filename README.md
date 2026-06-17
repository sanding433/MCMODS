# Roguelike PVP Mod

Minecraft 1.20.1 Fabric 模组：**大厅 + 独立小世界** 的阵营积分 Roguelike PVP。

> 设计来源：项目根目录 `设计思路文档.docx`

## 当前状态

| 项 | 值 |
|----|-----|
| 版本进度 | **v0.3 完成**，下一步 **v0.4** |
| 模组 ID | `roguelikepvp` |
| 测试 | `.\gradlew.bat runClient` |

## 新对话 Agent 入口

**请先读** [`docs/README.md`](docs/README.md) → [`docs/STATUS.md`](docs/STATUS.md) → [`docs/TODO.md`](docs/TODO.md)

## 快速开始

```powershell
cd c:\Users\26467\Desktop\projects\minecraft-mod
.\gradlew.bat runClient
```

环境：Java 17 · Fabric Loader · Fabric API · 详见 [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md)

## 文档结构

| 文档 | 说明 |
|------|------|
| [docs/STATUS.md](docs/STATUS.md) | **进游戏能看到什么** |
| [docs/VISION.md](docs/VISION.md) | 愿景与范围 |
| [docs/DESIGN.md](docs/DESIGN.md) | 设计规格（整理自 docx） |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | 技术架构 |
| [docs/ROADMAP.md](docs/ROADMAP.md) | 版本路线图 |
| [docs/TODO.md](docs/TODO.md) | 分版本待办 + 设计待定 |
| [docs/versions/](docs/versions/) | 每版本验收标准 |

## 版本概览

```
v0.1 工程基线 ✅ → v0.2 框架 ✅ → v0.3 大厅/竞技场 ✅ → v0.4 计分
→ v0.5 提交 → v0.6 Boss → v0.7 小怪 → v0.8 复活
→ v0.9 藏宝图 → v0.10 天赋 → v0.11 地图 → v0.12 对局闭环 → v1.0 MVP
```

设计相关内容（天赋树、遗物库、数值平衡等）排在 **TODO 末尾**，策划定稿后再拆版本。

## 构建

```powershell
.\gradlew.bat build    # 产物：build/libs/*.jar
```

## 许可

模板基于 Fabric Example Mod（CC0）。玩法设计归项目作者。
