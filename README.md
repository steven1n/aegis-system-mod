# Aegis System Mod (重构工程)

这是对原版 Aegis System Mod 的 Kotlin 现代化重构与逆向还原工程。

## 工程目标
* 将原先基于 Java 混淆代码的旧架构，逐步还原并迁移到现代化的 Kotlin 语言（遵循 Kotlin 惯用法与最佳实践）。
* 梳理解耦项目内的循环依赖，利用模块化的理念逐步接回业务逻辑（如网络通信、雷达搜寻、实体追踪算法）。
* 从底层补全各类缺失的实现（如 BFS 聚类分离算法、最小二乘法预测等），清理冗余并提高可维护性。

## 当前进度
当前是**可编译、可打包，但尚未形成游戏内运行闭环**的重写中间态：

* **已验证基础**：向量、矩阵、枚举、部分`toolStruct`、observer、coreMod、
  cable纯逻辑和网络序列化已有实现与测试。
* **测试/打包基线**：JDK 8下74个JUnit 5用例全绿，reobf、Kotlin relocation
  和`assemble`通过；cable双向断连、禁用断连和返回值语义已有回归保护。
* **启动与注册基线**：唯一Mod入口已接通Logger、配置、网络、事件、GUI路由和
  客户端renderer；UYK43、UYK44及六种雷达已注册，Forge客户端可加载到主菜单。
* **主要源码已迁入但未验收**：`radarEntity`、`radar`、`machineI.uyk43`和
  `machineI.uyk44`已有主要类型与算法骨架，但cable tick、`EntityRadar`控制流、
  CD业务stub、网络安全与游戏内集成仍需稳定化。
* **当前开发目标**：先完成“最小可运行闭环”——启动并进入集成世界，放置
  UYK43/UYK44与雷达，建立电缆连接、探测和同步航迹、保存重载。达到该目标后
  再继续`machineI_other`和`machineO`。

具体证据、任务和完成定义见`ASM-Recovere`中的`progress.md`、`TODO.md`和
`docs/00_project/07_code-quality-audit.md`。

## 编译与测试
本项目采用 Gradle 7.6.6 + ForgeGradle 1.2 构建。**必须使用 JDK 8**；当前
Kotlin 1.7.0 编译器在 JDK 25 下强制重编译会因无法解析版本号而失败。
```bash
# macOS 示例；也可在 IDE 中把 Gradle JVM 指向 JDK 8
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)

# 编译 Kotlin 源码
./gradlew compileKotlin

# 运行所有单元测试（包含字节码比对相关的边界用例）
./gradlew test

# 构建reobf并内嵌Kotlin运行库的发布jar
./gradlew assemble
```

> 测试和assemble通过只代表当前自动化基线，不代表游戏内功能已经验收。

## 参与重构
核心还原工作在 `ASM-Recovere` 中完成推演与规划，所有敲定的现代化 Kotlin 代码将会落地于本项目的 `src/main/kotlin/mil/usn/asm/`。
