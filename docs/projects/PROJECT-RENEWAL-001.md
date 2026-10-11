# PRJ-RENEWAL-001 — 新品牌与 NeoForge 1.21.1 工程翻新立项报告

- 日期：2026-10-10，Asia/Singapore。
- 状态：立项规划完成；品牌方案及架构实施合同待用户批准；没有开始代码迁移。
- 负责人：当前主负责人；不派发历史同级任务。
- 基线：本地 main `d132d7c`，运行源码等于 ENG119 `c8deeeda`。
- 配套决策：`../decisions/ADR-021-project-renewal-and-neoforge-identity.md`，Proposed。

### 2026-10-11 环境授权补充（不接受候选品牌）

用户新增「在idea的项目文件夹中立项 把项目仓库环境配置好」，授权独立本地工程与仓库。
已建立 `/Users/akiyama/IdeaProjects/Naval-Systems-Renewal`；临时身份naval_renewal_dev /
dev.navalrenewal.bootstrap，不采用Pelagos。AcceptedADR022仅放行WP-P3-ENG-131工具链/
IDEA/本地Git及bootstrap验证；完整ADR021、品牌、业务合同仍待批准。新工程的实际环境
状态在其docs/reports/BUILD_STATUS.md，后续精确交付更新共享看板。下方未建工程文字是
2026-10-10规划快照，不代表这个后来获准的环境步骤也未执行。没有远端或业务迁移授权。

环境交付完成：新仓库main source/configdaf4169、报告/IDE配置c70d9b8，本地无remote。
JDK21 clean test build成功，3项环境测试通过，未运行游戏或IDEA图形导入；详见ENG131
交付报告。这不是品牌确认、业务迁移或新版功能验收。

## 1. 授权和目标

用户要求：「你先立个项 把整个项目改头换面 包名 mod名 modid 之类的全部翻新 给我最终报告」。
随后明确：新品牌由负责人提案；将 NeoForge 1.21.1 纳入立项，实施另行批准；保留旧版，
新版先使用新存档。以上授权建立方案和共享看板，不授权实施、发布或修改旧存档。

目标是建立新的产品及工程身份，并将当前已实现业务迁移到现代平台。不是对现有工程
全局替换字符串，也不是重新发明原版业务。原版干净源码、精读文档和已验收行为仍是依据。
平台适配逐方法映射并记录必要差异；新增武器、未恢复设备不自动纳入功能等价范围。

## 2. 推荐品牌：Pelagos Naval Systems

推荐 **Pelagos Naval Systems（佩拉戈斯舰载系统，PNS）**：与旧 ASM 身份明确区分，
覆盖传感器、指挥、数据链与武器，而非仅指一个导弹或雷达型号。
备选：Nereid Naval Systems；Trident Fleet Systems。三者均为候选，未进行商标、域名、
模组平台名称占用或公开发行可用性核验，不能宣称名称唯一或已取得权利。

| 身份面 | 当前 | 推荐新身份（未批准） |
|---|---|---|
| 产品显示名 | AegisSystemMod / Aegis System Mod | Pelagos Naval Systems |
| 简称 | ASM | PNS，仅用于产品描述，不批量改设备型号 |
| modid / 资源与数据 namespace | asm | pelagos_naval |
| 根包名 | mil.usn.asm | dev.pelagos.naval |
| Gradle group | mil.usn | dev.pelagos |
| rootProject.name | Aegis-System-Mod | Pelagos-Naval-Systems |
| 入口类 | AegisSystemMod | PelagosNavalSystems |
| 产物前缀 | Aegis-System-Mod | pelagos-naval-systems |
| 资源及数据目录 | assets/asm；新版数据待建设 | assets/pelagos_naval；data/pelagos_naval |
| 创造栏注册身份 | 旧 ASMCreativeTab | pelagos_naval:equipment |
| 网络身份 | AegisSystemMod SimpleImpl channel | pelagos_naval 下具名 payload，逐消息映射待冻结 |
| 配置身份 | 旧 ASM 配置 | pelagos_naval-common/client/server，按实际需要注册 |
| 日志 / 翻译键 | 旧品牌和 asm 相关键 | 新产品日志标识及 pelagos_naval 翻译键 |
| 展示/设备资源 ID | 大写 legacy 名称及旧 namespace | 新 namespace + 小写路径；逐项对应表，不猜测 |

根包是逻辑代码组织提案，不代表已拥有对应域名。发布版本号、作者显示、项目主页、
仓库远端、新目录位置和发行平台页面另行确认，不捏造网址或自动更名远端。
UYK43、SPY-1D、OPS-28、SM-2 等真实设备型号不因品牌更新改名。

## 3. 已清点的影响面

现有生产源码324文件/21,554行，测试源码92文件/11,896行；208生产文件直接导入旧
Minecraft/Forge接口。源码、测试、生成器中421个 Kotlin/Java 文件匹配旧根包文本；
限定源码/测试/生成器的 kt/java/json/lang 清点有94文件匹配旧品牌/namespace模式。
这些是文本匹配计数，不是精确重命名任务数；资源内容、生成产物和历史文档需分别清点。
资源60 OBJ/101 PNG；网络30注册/26消息类；主入口还含字符串形式的旧 proxy 类名，
构建 manifest 和 CoreMod 亦包含类路径。只改 package 声明会遗漏反射/注入/注册引用。

本轮 USER「通过」接受 QA121 上一交付的 ADS／UYQ21／菜单重进整体结果。独立 JDK8
45聚焦/428全量通过仍是 QA120 证据；并非新平台验证。完整关闭后重启、专用服、多玩家、
现场 packet/graph/Anvil 时序和性能未补测，不伪造逐项代理观察。

## 4. 架构和产品边界

1. 旧 Forge1.7.10/JDK8 的 main、现有资源及验收存档保留；不原地升级或改 modid。
2. 新工程目标 NeoForge1.21.1/JDK21；选择具体 NeoForge、Gradle、Kotlin版本后锁定。
   旧分支规则继续 JDK8；只有获准的新工程合同使用 JDK21，不全局修改既有构建规则。
3. 新版使用新存档，不承诺加载或转换旧 Anvil、旧数字ID、Tile NBT或旧网络。
   未来若需旧存档导入，必须另立兼容项目；当前不复制、迁移或删除用户存档。
4. 原版业务/算法和已接受安全修正保留；客户端渲染、注册、线程交付和保存入口做必要适配。
   不为取得编译通过删除权限检查、创建假OFF/零状态、扩大客户端权威或发布设备空壳。
5. 真实世界模型、二维物品图标、Cable原版小段例外、OPS28/SPS49平滑旋转继续作为验收约束。
6. 现行ADR018大写OBJ交付名在旧版不变。新平台建议保留交付源名，生成小写运行时资源副本
   和映射/哈希清单；这是需要批准的新工程适配，不能悄悄改当前模型文件。
7. 原始作者、资源许可、来源及逆向证据不被品牌替换抹掉；许可/再分发清点尚未完成，
   属发行前门控。更名不产生额外再分发权利，历史报告不重写成新项目完成记录。
8. ASM-Recovere始终只读证据档案。没有创建新仓库、移动工作目录、改远端或推送授权。

官方目标约束：NeoForge1.21.1要求Java21，现代ResourceLocation路径限小写。
参见[开发环境](https://docs.neoforged.net/docs/1.21.1/gettingstarted/)及
[资源标识](https://docs.neoforged.net/docs/1.21.1/misc/resourcelocation/)。

## 5. Work Package 和依赖

| ID | 阶段/状态 | 目标和验收出口 |
|---|---|---|
| WP-P3-ARCH-122 | 立项规划 COMPLETE | 本报告、ProposedADR021、共享看板，明确候选/批准/未执行 |
| WP-P3-ARCH-123 | BLOCKED USER | 用户选品牌/批准方案后，冻结全量身份与设备ID/资源/协议映射及 exactpaths |
| WP-P3-ENG-124 | BLOCKED ARCH123 + 执行批准 | 独立checkout的新平台基础工程；新mod身份/注册/客户端隔离，旧main不变 |
| WP-P3-QA-125 | BLOCKED ENG124 | 独立审查新身份残留、加载/打包/新存档基础，不改生产代码 |
| WP-P3-ENG-126 | BLOCKED QA125 + 合同 | 静态设备、一个旋转雷达、物品图标及reload；真实模型，不以空壳充数 |
| WP-P3-QA-127 | BLOCKED ENG126 | 独立自动 + 用户视觉/旋转/多实例/reload验收 |
| WP-P3-ENG-128 | BLOCKED QA127 + 合同 | Cable→ADS/C&D→UYQ21最小完整控制链；通电/选择/GUI/卸载重进 |
| WP-P3-QA-129 | BLOCKED ENG128 | 独立逻辑/网络/存档验证和手动重进验收 |
| WP-P3-ARCH-130 | BLOCKED QA129 | 根据样板实测重估工期，分批冻结其他已有业务迁移，不提前全包派发 |

这是有序的阶段计划。后续实现包尚无冻结代码写范围，不得当作已获准代理任务。
当前不并行派实现；架构合同完成后仅真正独立且文件所有权分离的工作才可并行。
可用子代理仅GPT-6 Sol/Luna，推理级别由主负责人选；实施与独立QA分开。

## 6. 规模预算与首个交付

迁移当前已实现行为、不包含剩余设备/新导弹业务和旧存档导入的初步预算：54–95基础人日，
风险预留后70–120人日。首轮技术样板5–10人日量级；第一条可用设备链累计20–35人日。
这些是此前静态评估的规划数，不是AI墙钟承诺，不能直接相加，也不是已跑通新平台的估算。
品牌映射计入架构/注册/资源适配，不另作隐藏加项；ARCH130须按样板重新估算。

第一个实施交付应是具备新身份、干净构建和明确客户端隔离的新工程，不宣称功能等价。
最终项目验收须覆盖所有获准迁移功能、来源映射、独立QA、用户运行验收、历史资源/存档
保护和回退路径；当前只有立项文档完成，工程翻新没有完成。

## 7. 当前 Git / 验证 / 待决策

旧工程main和原origin保留；archive main及origin只读。用户暂存的cfg删除、mcmod.info
改动不覆盖/不混入提交；已单独批准提交的sounds.json bytes不变。当前不清理历史树。
本次只进行文本、引用、diff和保护状态验证；未运行NeoForge构建、迁移试验或新游戏。

待用户决定：是否采用推荐Pelagos品牌及表内身份；是否接受ProposedADR021并批准
ARCH123合同冻结；是否随后批准ENG124执行。后续公共API/协议/NBT/生命周期变化仍逐包门控。
最终报告交付不等于用户已批准新品牌或全面迁移。
