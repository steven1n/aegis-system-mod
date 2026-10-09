# OBJ 模型迁移交付报告 — ENG105 / QA106

日期：2026-10-09。状态：转换、重命名及游戏端源码接入已完成并整合本地 main；
独立源码/自动/安装包验证 PASS，原生游戏视觉与性能验收尚未执行。

## 交付结果

- 全45个 MQO 真正转换为 OBJ，不是改扩展名；13个旧 OBJ 保留原字节并重命名。
- 活跃目录及安装包均58个 OBJ / 0 MQO；MQO 游戏解析器/加载类已移除。
  原45资产与解析证据可从 Git baseline dd711587e9995f10a6dc6cc74c2e73f735d20989恢复。
  ASM-Recovere及decompile_clean没有改动。离线工具里的旧解析器不进入游戏包。
- 用户名称 `UYK_43.obj`、`SPY_1D_V5.obj` 正式使用；导弹保留字母：
  `SM_2_block3B.obj`、`SM_2_block4.obj`、`SM_3_block1A.obj`。
  全58项旧→新文件名在 [names.json](../../model-migration/names.json)，输入/输出 hashes、
  原Material信息与几何清单在 [conversion-manifest.json](../../model-migration/conversion-manifest.json)。
- 保留特殊变型，转换版 `SPG_62.obj` 与旧版 `SPG_62_LEGACY.obj` 不互相覆盖。
  既有23个游戏模型路径（含ClearBoard三变型）全部改成准确大小写 OBJ 引用。
- 世界造型、分组、单位、UV/法线、朝向/旋转/光照代码未改；物品/手持/掉落图标及
  Cable小段例外不变，没有新增3D物品模型。113份PNG/OGG/JSON资源字节未变。
- OBJ读取使用ADR018准入的局部CPU适配，保留原GL显示列表/缓存/重载所有权；
  不覆盖其他Mod的Forge全局OBJhandler，不改Packet/NBT/注册名/业务/碰撞/存档。

## 源码与整合

资产源 cf258c0435a93dca452982d98fa8a7e2d53a4e0b；运行时源 a20bfd08cff8256242e58350fa6868962eacc359；
冻结合并候选1b51036b6d3dc831efb4723b76aff573cb88a6ea。独立QA初报dd935f2及证据澄清
2a19d55仅改报告；首轮/缓存复跑任务计数分别记录，没有把被clean移除的XML称为保留文件。
主负责人复核报告、Java逐点比对程序/hash/output、全量XML、资源与产物；通过独立整合树
c679c1f合入源码，f4b661b/4b5c517合入QA报告，再main fast-forward。
committed main代码/测试/资源与冻结候选一致；局部AGENTS变化仅为共享规则的大小写例外。
用户cfg暂存删除/mcmod未提交字节保留，未混入任何迁移提交。

## 验证证据

| 项目 | 独立 QA106 结果 |
|---|---|
| 原模型与实际游戏OBJ解析器逐点比对 | 45模型、119分组（含空分组）、62692顶点、91999三角形、275997角点；位置/UV/法线Float位模式和索引全部一致 |
| 可复现转换 | 两次独立临时输出及manifest逐字节一致；13旧OBJ重命名字节一致 |
| JDK8专项 | 5 suites / 28 tests，0skip/failure/error，exit0 |
| JDK8 clean test assemble | 83 suites / 405 tests，0skip/failure/error，exit0；20tasks15executed5up-to-date，2m11s |
| 安装包与隔离 | 58OBJ/0MQO，无旧MQO类/离线工具；客户端GL所有权保持，静态common-side审核通过 |
| 原生视觉/GL/资源重载/性能 | NOT RUN；未启动游戏/服务器，不能以测试绿代替实际显示验收 |

独立 [QA106报告](../evidence/WP-M2-QA-106-obj-migration.md)保留完整路径/命令/哈希/限制。
QA reobf JAR SHA256 `1fb87f00db8ea12454c4377e3b9154201080fd4d3a73b4f35bd0843ea1cea0ff`；
dev `fa77929ff282085055938d2b60aaa4328b3ecf8f437cbfc0b0c26e08dc8cbf83`；
sources `8c9205294d9ef4ab5a977c2894d72a798d88925baac61a456a34f74139a9eb8b`。

## 风险及待验收

未压缩模型文件总大小6,678,735→22,481,046字节，增加来自显式逐角点记录；未测首次加载、
内存、帧时或性能，不能宣称性能改善/无变化。资源包如覆盖旧MQO名称，须按新映射更新；
本批不提供旧MQO格式/旧路径自动别名。原图标/纹理路径不变。
后续游戏验收需覆盖20设备TESR/CIWS弹丸、四方向/多实例、ClearBoard三变型、console发光、
OPS28/SPS49平滑启停、CIWS瞄准/开火、F3+T后再次显示和原物品图标/GL隔离。
这不是新设备业务验收；目录35/50、37 stacks、20TESR计数不变。KI-022仍登记待调查。
未推送、未启动新游戏、未复制/删除/迁移存档、未改EULA或使用reset；旧工作树全部保留。
