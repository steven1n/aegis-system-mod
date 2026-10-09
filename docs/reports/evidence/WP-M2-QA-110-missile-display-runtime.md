# WP-M2-QA-110 — 导弹展示客户端运行与用户验收

日期：2026-10-09 Asia/Singapore。结果：USER 回复「通过」，接受六款展示方块本轮总体验收。
自动验证、运行日志、静态截图观察和用户反馈分别记录，不合并为未测项目 PASS。

## 身份与启动

- USER「要」授权启动，未授权代理自动进入世界/摆放/迁移存档。
- 全新普通 Git runner：`/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-display-run110`，
  detached `06041834b620517463ec3f4b1f4db2325a5aea02`；代码/测试/资源与QA109候选7dac6cb相同。
  启动前没有 run/saves；未复制旧世界、未覆盖QA109独立产物，tracked Git保持干净。
- 显式 AzulJDK8.0.502，`./gradlew runClient --no-daemon`，session28423。
- 22:38:27 Aegis initialization complete；22:38:28 FML成功加载4Mods。
  22:39:08 integrated server启动，22:39:09 New World/protocol2/player进入，随后游戏保存。
  代理没有执行任何游戏UI、世界创建、物品发放、摆放或布线操作。
- 22:43:34保存并停止服务器，22:43:35客户端停止；最终exit0，BUILD SUCCESSFUL6m27s，
  16tasks15executed1up-to-date。此为启动/运行任务，不是新的409测试重复。

## 保留证据

当前runner runtime JAR SHA256 `506515b95a77de0e954aa4bf4bfca28a18c08e204785a72d66baebce99b43869`。
runClient生成的运行产物，不是QA109 reobf `f463ba6e...97968d`；二者不能混报。
最终latest.log SHA256 `c2d6bfb936a0fd288289380ac48fe5d446a50be8d5cb631e4f0e777506e6e165`。
游戏生成New World/level.dat SHA256 `c29ab92edcdde6749f555973290e46aa2f458dc4681b1efa940d519a55e48469`。
新存档和截图原地保留；没有代理复制/删除/迁移/改写，不能声称游戏活动期间字节未变。

运行中留下4张截图，均在runner的run/screenshots：

| 文件 | SHA256 |
|---|---|
| 2026-10-09_22.41.26.png | 690a925f8150b6ffec2aeb9b19e5755601843c9afec59fd3b7a573365e8080b2 |
| 2026-10-09_22.41.33.png | 8b483b9ee2a9c136e44a0e3b05848943bd91942bb31cd631bdcc0eb5331ff895 |
| 2026-10-09_22.42.26.png | 33c5f0833646df754a6b305efd8dc15b86e648b5225b635a7ba94ae8baab7fc5 |
| 2026-10-09_22.42.29.png | 9f3f6a62c15cc71f5cfba2ba573e689cc97fec9d4ef908b25a047ae68aea308d |

主负责人本次只读取22.41.26及22.42.29两张静态截图：第一张可见六个直立灰白导弹形态并列，
热键栏及手持为平面铁块图标；第二张可见单个模型的底部/尾翼近景与单位选择框。
截图未显示型号标签，不能据此逐个独立验证身份；也不能从静态帧推断四方向切换、多实例
不串方向、F3+T、保存重进、GL状态完整恢复或性能。没有原生屏幕/实时交互观察。

## 归因与限制

USER「通过」是对六款展示方块handoff的总体验收，关闭ENG108/QA109/QA110交付；不是新
武器运行时准入。原目录35/50不变，另有6个用户接受的非武器视觉扩展，当前60OBJ。
本次不是20个旧设备的完整OBJ迁移视觉矩阵反馈；ENG105/QA106的广泛原生项目保持原状态。
日志无新的FATAL/Invalid call/Ticking Particle匹配，但保留开发signature/binary-patch、
splash.properties写入、Kotlin多版本module-info扫描及Forge版本检查JSON等启动诊断。
这些没有阻止4Mod初始化/世界进入/正常退出；不是零警告或零ERROR验收。
日志仅两次启动时ResourceManager reload，未记录用户测试阶段新增reload；不单独宣称F3+T
已由日志/代理实测。逐项GL/metadata传输/save-rejoin/多人/专用服/性能仍未测或未单独归因。

源码36a06bd、独立QA10927/409结果保持，没有新代码/测试/资源/build验证。当前只更新文档。
未推送、未启动第二游戏、未改EULA/输入文件/Archive/usercfg或mcmod，未使用reset。
KI-022 ADS–C&D重进/重放UYQ21仍无法GUI的已报缺陷不因本次验收关闭；下一任务未自动开工。
