# 开发指南

> Roguelike PVP Mod · Fabric 1.20.1

## 环境要求

| 工具 | 版本 |
|------|------|
| JDK | 17+ |
| IDE | IntelliJ IDEA（推荐 + Minecraft Development 插件） |
| Minecraft | 1.20.1 |
| 加载器 | Fabric Loader + Fabric API |

## 快速开始

**一键启动（推荐）**：双击项目根目录 **`启动游戏.bat`**。首次启动可能要等 1～3 分钟。

```powershell
cd c:\Users\26467\Desktop\projects\minecraft-mod

# 构建
.\gradlew.bat build

# 启动开发客户端（与 启动游戏.bat 相同）
.\gradlew.bat runClient

# 启动开发服务端
.\gradlew.bat runServer
```

首次 `runClient` 会下载游戏资源（已完成则约 1–2 分钟启动）。

## 项目目录

```
minecraft-mod/
├── 设计思路文档.docx      # 用户原始设计（源文件）
├── docs/                  # 规划与规格（Agent 必读）
│   ├── README.md          # 文档导航
│   ├── VISION.md          # 愿景
│   ├── DESIGN.md          # 设计规格
│   ├── ARCHITECTURE.md    # 技术架构
│   ├── ROADMAP.md         # 版本路线图
│   ├── TODO.md            # 开发待办
│   ├── CHANGELOG.md       # 更新日志
│   ├── DEVELOPMENT.md     # 本文件
│   └── versions/          # 各版本验收规格
├── src/main/              # 服务端 + 通用
├── src/client/            # 客户端
├── run/                   # 开发用 MC 实例（存档、配置、日志）
└── build/libs/            # 构建产物 .jar
```

## 测试方式

### 日常开发

1. 修改代码
2. 关闭游戏窗口
3. 再次 `.\gradlew.bat runClient`
4. 按当前版本 `docs/versions/vX.Y.md` 的测试清单验收

> Java 代码**无热重载**，改代码后必须重启客户端。

### 日志

- 控制台输出
- `run/logs/latest.log`
- 模组日志前缀：当前为 `mymod`，v0.2 后改为 `roguelikepvp`

### 调试命令（随版本增加）

v0.2 起将提供 `/rl` 命令树；每版规格文档列出该版可用命令。

## 配置与数据文件

| 路径（规划） | 用途 |
|--------------|------|
| `config/roguelikepvp.json` | 运行时数值配置 |
| `data/roguelikepvp/` | 战利品表、配方、标签 |
| `assets/roguelikepvp/lang/` | 中英文本 |

## 新对话 Agent 上手

1. 读 `docs/README.md`
2. 读 `docs/TODO.md` 确认当前版本
3. 读对应 `docs/versions/vX.Y.md`
4. 需要设计背景时读 `docs/DESIGN.md`，需要代码落点时读 `docs/ARCHITECTURE.md`

## 常见问题

| 问题 | 处理 |
|------|------|
| 首次启动很慢 | 正常，资源已缓存后会快很多 |
| Realms 授权失败日志 | 可忽略，与模组无关 |
| Loom 要求 Java 21 | 本项目锁定 Loom 1.7 + Java 17，勿随意升级 |
| 设计文档与代码不一致 | 以 `设计思路文档.docx` 为准，并更新 `docs/DESIGN.md` |
