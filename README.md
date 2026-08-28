# Aegis System Mod (重构工程)

这是对原版 Aegis System Mod 的 Kotlin 现代化重构与逆向还原工程。

## 工程目标
* 将原先基于 Java 混淆代码的旧架构，逐步还原并迁移到现代化的 Kotlin 语言（遵循 Kotlin 惯用法与最佳实践）。
* 梳理解耦项目内的循环依赖，利用模块化的理念逐步接回业务逻辑（如网络通信、雷达搜寻、实体追踪算法）。
* 从底层补全各类缺失的实现（如 BFS 聚类分离算法、最小二乘法预测等），清理冗余并提高可维护性。

## 当前进度
目前已完成：
* **核心拦截解算器基础设施**：向量库 (`vector`)、矩阵计算 (`matrix`) 以及核心数学引擎 (`toolStruct.math`) 等均已无损重构并附带单元测试覆盖。
* **网络与配置层底座**：A 层的网络总线体系与钩子已打通，全局配置 `ASMConfigCore` 及部分网络数据包架构已搭建。
* **阶段二 雷达航迹系统 (`radarEntity`) 与雷达主引擎 (`radar`)**：主控事件总线、数据缓冲轴、服务端的单目标和复杂编队（聚类分裂机制）算法已全量落地。此外，长达 800 余行的雷达侦测主引擎 `EntityRadar` 也已完全翻译并修复所有的反编译构件。

*(具体进度请参考 `ASM-Recovere` 逆向中枢库的 `progress.md`)*

## 编译与测试
本项目采用 Gradle 体系构建（适用 JDK 8/17 取决于具体的 Gradle Wrapper）。
```bash
# 编译 Kotlin 源码
./gradlew compileKotlin

# 运行所有单元测试（包含字节码比对相关的边界用例）
./gradlew test
```

## 参与重构
核心还原工作在 `ASM-Recovere` 中完成推演与规划，所有敲定的现代化 Kotlin 代码将会落地于本项目的 `src/main/kotlin/mil/usn/asm/`。

