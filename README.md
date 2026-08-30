# Aegis System Mod（重构工程）

这是 Aegis System Mod 1.5.7a 的 Kotlin/Forge 1.7.10 重构与行为还原工程。

## 当前状态

- P0 最小可运行战斗闭环已完成：注册、Cable 拓扑、雷达航迹、UYK43/UYK44 状态、
  网络安全、NBT 和客户端/服务端生命周期均已进入生产调用链。
- UYK43、UYK44、OPS-20/24B/28、SPS-49、SPY-1D V5/V6 已恢复真实 MQO 模型、
  贴图、方向和旋转部件；物品栏、手持和掉落物保持原始贴图图标。
- 当前自动化基线为 JDK 8 下 163/163 测试、reobf、shadow 和 assemble 通过；Forge
  客户端可重复进入同一集成世界并完成双端 Mod 握手。
- 当前里程碑是表现层状态精修，之后处理玩家可触发的 P1 缺陷及武器/导弹运行时。

当前计划、工作包和验收证据以本仓库文档为准：

- [组织章程](AGENTS.md)
- [架构](ARCHITECTURE.md)
- [路线图](docs/ROADMAP.md)
- [当前工作包](docs/tasks/ACTIVE.md)
- [构建状态](docs/reports/BUILD_STATUS.md)
- [已知问题](docs/reports/KNOWN_ISSUES.md)

`ASM-Recovere` 是伴随本项目的逆向证据与历史资料仓库，不再承担当前任务状态。

## 构建

本项目使用 Gradle 7.6.6、ForgeGradle 1.2 和 Kotlin 1.7.0。必须使用 JDK 8；JDK 25
会使旧 Kotlin 编译器无法解析 Java 版本。

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
./gradlew clean test assemble --no-daemon
```

发布产物位于 `build/libs/Aegis-System-Mod-0.0.jar`。自动化构建通过不替代工作包中
明确要求的游戏内验收。

## 开始工作

Codex 或其他代理必须先读取根目录 [AGENTS.md](AGENTS.md)。不要仅凭聊天记录或旧的
逆向清单开始修改代码。需要追查原 Mod 行为时，再进入 `ASM-Recovere` 查阅对应证据。
