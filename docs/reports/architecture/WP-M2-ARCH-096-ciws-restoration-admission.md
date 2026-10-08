# WP-M2-ARCH-096 — CIWS 原版通信、控制与最小完整还原准入审计

- **Status:** COMPLETE evidence / implementation BLOCKED USER；不是 CIWS 实现或运行验收。
- **Date:** 2026-10-09，07:00 Asia/Singapore 一次性续作。
- **Baseline:** main362fbf1，生产／测试与9f3315f一致；Link11最终QA fba459b已集成。
  USER2026-10-08整体通过、既有独立132/375不变；34/50逻辑条目、36栈、19TESR不变。
- **Owners:** 主负责人读取／审查／唯一报告与看板写入者；ciws_runtime_review请求Sol/high，
  零写入原版运行／票据／特效反查，随后补充ADS支线精度检查。不是实现作者／独立实现QA。
  实际模型身份未独立暴露；主任务运行模型不可由代理改变，未声称已改变。
- **Authority:** Accepted ADR002/003/007/010–016；ARCH042/056/058/063/064为原版证据，
  不能将旧报告的“当前缺失”当作2026-10-09仍然缺失的状态。

## 结论：控制入口可复用，但平台、武器与安全适配均须新准入

建议下一完整产品交付为 **本地 Single CIWS**：

`就座UYQ21（ADS-only Missile）→ADS→C&D→WCS支线→UYK44 CIWS→CIWS`

先在这个实际端口图上控制CIWS电源，再恢复装弹、本地自主索敌／瞄准／三连发、真实炮弹
命中／消失／区块清理，以及原版世界模型、炮弹模型、粒子和声音。不能只增加创造栏模型。
不需要恢复Gun页、不改变UYQ自身WCS连接条件，也不增加本地CIWS开关。

原版 **通电后射击是本地自主扫描**；不持续要求Cable/WCS连接，也不等待瞄准完成。
因此“接线用于控制”与“接线是射击条件”是两个不同概念。增加断线自动停火、仅敌对目标
或aim-ready门控都属于新产品行为，不能在搬运时暗加。保留原版筛选也可能涉及中立／友方
可攻击实体，须用户明确选择，而不是宣称已有IFF保护。

此C&D接入WCS后按ADR016退出无线共享并回到Single；本批不恢复Link11共享武器目标。

## 原版方法／精读文档／字节码与当前缺口

原版S路径基于`ASM-Recovere/decompile_clean/asm`，N路径基于`reading_material`。
原JAR SHA256 `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`。

| 行为 | 原版证据与置信度 | 当前与必要准入 |
|---|---|---|
| 装弹／放置 | CONFIRMED S `weapon/ciwsBlock1B/BlockCIWSBlock1B.onBlockActivated/onBlockPlacedBy`、`TileCIWSBlock1B.addBullet`，对应N四个设备笔记；ARCH056与本次source复查 | 原版rock、White、四向metadata／单次父Block更新、平面ciws_block1b图标；每Item50发，最多1550，余量不足一Item仍按ceil消耗。现有Bullet_CIWS已在ADR010注册，必须复用，不重复注册；平台尚未注册。客户端不能权威改库存／弹药。 |
| 电源人类入口 | CONFIRMED S `gui/UYQ21PowerGui.clickPowerButton`、CD `getListPower`；N `gui/UYQ21PowerGui.md`；主负责人新JDK8分别0–64、36–120复核 | 原版遍历C&D端口图中的IPowerControlledByUser，再发69，不是全局CIWS数组。当前ADS-only受限页／容器已存在；精确CIWS白名单及Unknown／合格收到状态需新增准入，但座位／距离／编辑／捕获对象／速率守卫不放宽。 |
| 物理／逻辑通信 | CONFIRMED S `TileUYK44CIWS`及wcsPort回调、CIWS uykPort回调、WCS ciwsPorts；N `machineI__uyk44/TileUYK44CIWS.md`，主负责人新JDK8构造Gray29–33 | 原版平台White master→bridge typed CIWS slave、bridge Gray master→WCS infinity CIWS接收者；当前bridge是generic slave/White master且portContainer为空，WCS缺ciwsPorts。新有限记录内容／匹配构建／生命周期／型别必须明确，不改公共96 codec。 |
| 自主扫描／三连发 | CONFIRMED Tile `func_145845_h`16–35、199–231、367–590；N Tile算法；ARCH056和Sol新JDK8反查 | power且≥3发；speed55、intercept27、pitch−25..85、metadata-relative yaw±150、refresh计数5；spawn后firstUpdate3/2/1，再−3、Gun67。没有Cable/WCS/aim-ready门控。现有TileAutoWeapon假零角度／gunHeight0／固定一发／no-op setter不是可用炮座。 |
| 原版状态／同步细节 | CONFIRMED Tile setPower0–42、initEntity81–85，新主负责人JDK8；S TileAutoWeapon/RotateModelTile2；ARCH056/058 | power任一赋值在服务器可开启旋转，即使请求OFF，也不能误改为rotateONOFF=power。原版类别为WeaponMissile，不凭“炮”名称改分类。Tile保存StackSize/power及继承tangYaw/tangPitch/angleSPD/rotateONOFF；新speed5.75与缺NBT0不同。原版child调用validate绕过base round-sync，不能声称已有初始弹药同步。 |
| 炮弹运动／命中 | CONFIRMED ARCH058原JAR精确offset；Sol新JDK8反查；N `weapon__base/EntityWeaponBase.md` | swept block/最近实体、speed×power随机伤害、impact0.25 smoking爆炸；age到期死亡无爆炸，firing limit=intercept+3，yaw扰动−.015与pitch−.0015不同。原版damage/explode无server guard，需有名的服务端权威适配。当前bullet是未注册空Entity。 |
| 区块／存档 | CONFIRMED ARCH058/063与新JDK8反查；N `toolStruct/IChunkLoadHandler.md` | 原版server ENTITY ticket、death release，但loadedChunks从未add，无法证明运动时旧chunk释放。原版4000不是安全预算。弹NBT只power，不保存shooter/age/limit或base health；不能静默新增keys。恢复、超限／申请失败、构造定位次序、world unload/stop和重复release必须冻结。 |
| 模型／特效／声音 | CONFIRMED S `CIWSBlock1BModel.render`、`RenderBulletCIWS.renderB`、Tile `fire`，N设备model/renderer；ARCH056新JDK8粒子计数 | obj0固定、obj1 yaw、obj2 pitch／1.5958平移、obj3 gunAng；不能把metadata额外旋转一遍。Gun67触发1×4+20×5原版粒子，不能复制错误反编译循环或空特效。三OGG与两个MQO已存在且本次bytecmp匹配；当前无已恢复particle业务。 |

主负责人读取了当前`NormalPowerGraph.collect`完整BFS与`UYQ21PowerContainer`：
`canInteractWith`限制的是**console自己的**wcsPort；`collect(cd)`遍历CD所有master/slave/
infinity连接，包括CD.wcsPort。未来完善下游typed节点后可保持现有ADS-only窗口身份。
当前走到CIWS bridge的null portContainer会fail closed；这不是可以越过的空实现。
Sol第一版“WCS侧控制不可达”的概括经精确补查纠正：不能据此添加Gun页或取消ADS守卫。

## 明确需要用户／新ADR裁决的边界

1. **本地完整CIWS与目标策略**：推荐保留上述原版自主筛选、三连发、原版spread／角度，
   不增加Cable/WCS/瞄准完成条件；若要只打敌对／强制断线停火，另行命名产品例外。
2. **永久身份和存档**：拟`asm:CIWS_Block1B`／`TileCIWSBlock1B`，原entity `BulletCIWS`／
   mod-local ID1（Seat仍ID4）。原tracking配置30000000/frequency1/velocitytrue须明确选择；
   配置大数不等于实际全世界追踪或性能PASS。复用Bullet_CIWS Item；不导入原Mod命名空间。
   保留原版Tile与bullet缺键／读写行为；修正原始异常必须逐项记录，不能增加隐藏迁移字段。
3. **服务端权威与同步**：推荐弹药／发射／伤害／爆炸仅服务器执行，客户端只应用S2C与原版
   展示。原版NBT读取中的全局发包应延后到installed阶段；初始／late-viewer弹药／角度／power
   同步要有实际安全路径，不能把default0/false当服务器确认值或制造fresh/nonce承诺。
4. **有限ticket所有权**：推荐保留原版chunk能力但修复有界force/unforce/release／restore，
   不照搬4000、不在未定位构造中申请、不留下旧World／shooter引用。具体server/World/
   每弹预算及跨越未加载sweep的策略需在下一个合同用Forge1614证据冻结，再获准实施；
   此报告没有偷偷选择数值、no-ticket降级或无边界隐式chunk加载行为。
5. **消息与控制资格**：64仅扩展精确CIWS类型，保留已接受USC行为；拟恢复67/75/3 CLIENT，
   70优先只恢复CIWS必要S2C旋转，未证明CIWS人类C2S调用前不启用SERVER70。69/71只是新增
   精确CIWS受控目标，不放宽普通8格读取，不改变bytes／existing policies／ADS窗口守卫。
   新graph记录内容、原版消息bounds/audience与client/common侧隔离都需明示批准。
6. **源码所有权**：恢复原版真实aim/rotation/autoWeapon能力，不能用当前fake stub。
   shared TileAutoWeapon/EntityRadar公共接口若要变化，须先审模块所有权与所有调用者；
   优先设备局部状态／必要适配，不重写已接受radar/OPS28/SPS49/USC算法。准确file allowlist
   和client-only particle/proxy边界在合同中冻结，不能把“相关目录”当任意写权限。
7. **声音资源单独裁决**：committed HEAD三事件仍引用`aegissystemmod:ciws01/02/03`，
   文件在asm资源域；用户未提交版本已规范到asm（整个文件9行替换，不只CIWS三条）。
   不能直接搬这个dirty文件进源码包，也不能只改Packet3 event名就声称音效已通。
   需用户另选其资源修复独立提交或批准CIWS三事件的独立资源范围／合并方案；cfg与mcmod
   始终不是该资源提交。完整CIWS声音验收依赖这个选择，本次未修改任何资源。

上面只是下一步准入提案，**不是Accepted ADR或实现GO**。ADR016 radio-only范围不变。

## 源码可读性与执行依赖

ARCH063记录的机械normalization15methods/8fields/43indexed/64physical及Java-mode恢复
仍是有出处的历史结构证据，不是本次重新生成或编译成功。其`/tmp/wp-m2-arch-063.8ROsZnhs`
已不存在；本次不能复核normalizedclass／occurrences／generatedJava哈希。原JAR和cleanbullet
哈希仍匹配，缺临时产物不等于原版字节码损坏或先前结论被推翻。

进入源码搬运前必须在新scratch重建机械产物并复核offset/Bootstrap/CFG／null checks／
damage merge／4bubble/constructor，或取得同等可审证据。Java presuper null-check语言适配
必须说明；不得手写通用炮弹替代、编辑decompile_clean或运行会覆盖archive的救援脚本。
JDK8用于原bytecode/helper/CFR/Mod构建；若重用需要更高JDK的独立Vineflower，只能是独立
反编译诊断工具，不能把JDK25用于Kotlin7/Forge构建，也不能冒充原类运行等价。

依赖：ARCH096 evidence → **USER范围／重大策略裁决** → ARCH097源恢复／确切合同与
必要Proposed ADR → USER最终ADR准入 → ENG098一份完整候选 → QA099独立验证 → 授权游戏验收。
身份／参数／资源／生命周期未冻结，不派发生产任务。不可并行写共同registry/network/GUI。

## 最小可验收 Work Packages（未派发）

### WP-M2-ARCH-097 — 源恢复与CIWS确切兼容／安全合同

- **OWNER ROLE:** 主负责人Architecture；必要Sol/Luna有限证据子代理。
- **SUBSYSTEM:** 原版CIWS完整装弹／控制／射击／弹丸／展示；**Status BLOCKED USER**。
- **OBJECTIVE:** 重建缺失scratch并冻结全部新surface／策略／file ownership后提交明确准入ADR。
- **READ FIRST:** 本报告、ARCH056/058/063/064、Accepted ADR011/015/016与上表原版精读／JAR。
- **SCOPE:** 新scratch、架构报告／Proposed ADR／合同；不写production。
- **DO NOT CHANGE:** archive/source/resources/acceptedADRs／世界／remote；不选择暗含target新行为。
- **ACCEPTANCE CRITERIA:** 源方法可复核、Forge ticket/初始化/late-sync与exactpath/parameters
  无未命名猜测，声音资源独立owner/权限，USER Accepted与Proposed清楚区分。
- **VERIFY:** JDK8 original/normalized bytecode/hash/shape与独立source阅读、document diffcheck；无375新QA。
- **REPORT:** original→current方法映射、必要glue／各USER决定、精确施工和独立验收清单，未批准则停。

### WP-M2-ENG-098 — 单一完整本地CIWS候选

- **OWNER ROLE:** 一位Implementation作者、独立worktree；**Status BLOCKED ARCH097/USER**。
- **SUBSYSTEM / OBJECTIVE:** 上述实际ADS→CD→WCS→CIWS电源／装弹／真实发射命中与完整展示闭环。
- **READ FIRST:** Accepted新ADR与冻结合同、源恢复产物／原JAR／notes，不把本报告当writer allowlist。
- **SCOPE:** 条件inventory仅包括CIWS四Block/Tile/model/renderer、existingbullet与新增damage/render/
  ticket/state/effects、typedUYK44/WCS、NormalPowerGraph/PowerUI、精确64/67/70/75/3/69关联者、
  existingregistry/proxy/startup hooks与对应tests。粒子仅必要原版CPWEF/CPS/CPDSM/CPAF owners；
  shared AutoWeapon/Radar边界须先审。准确文件／方法由ARCH097冻结；资源另包，不重复Ammo注册。
- **DO NOT CHANGE:** 未列source/其他武器／radar／wireless／公共codec／图标／原始资源／userdirty。
- **ACCEPTANCE CRITERIA:** 下表完整matrix、原版行为／安全例外分别证明、至少保留既有375基线，
  不先主线注册展示壳；待完整耦合源码／展示／资源依赖全部满足再产生候选。
- **VERIFY:** JDK8 focused后clean test assemble、实际XML/tasks/exits/JAR/SRG/common-side/source
  map/assets/exactscope；仅ownedsource commit/freeze，非nativePASS。
- **REPORT:** SHA/worktree/method map/glue／criteria／nativeNOTRUN，主负责人审查后交独立QA。

### WP-M2-QA-099 — 完整CIWS独立源码／自动与后续运行验收

- **OWNER ROLE:** 与作者不同的只读QA、独立frozen-sourceworktree；**Status BLOCKED SOURCE**。
- **SUBSYSTEM / OBJECTIVE:** 完整合同逐项独立证据，不以构建全绿替代source/runtime验收。
- **READ FIRST:** frozenCandidate／AcceptedADR／合同／source map／本报告、原版JAR与精读。
- **SCOPE:** 一个QA报告、ignored构建诊断，源码不可变；sourcefailure返回作者。
- **DO NOT CHANGE:** source/tests/resources/archive/sharedledgers；不重构、开游戏/服/EULA/存档或推送。
- **ACCEPTANCE CRITERIA:** 全matrix PASS/FAIL/NOTRUN、原版shape/source、common-side/registration/
  guards/128旧limits；实际GUI/Netty/Anvil/tickets/多人/专用服/性能另列，不能由单元测试或USER总体推断。
- **VERIFY:** 精确JDK8 focused/full独立重跑、先记录focusedXML再clean、真实task/exit/hash/bytecode。
- **REPORT:** report-onlycommit、冻结证据与缺口；之后另获启动权限，用户完成游戏产品验收。

## 必须冻结的验收矩阵

| 组 | 最低自动／source证据 | 原生仍需另外观察 |
|---|---|---|
| 电源／接线 | 两套真实installed ADS/CD/WCS Gray／White逻辑链（Black Cable仅作双信号替代fixture）、null容器失败、None/更换/reconnect、exactCIWS目标/身份/seat/edit/range/rate/旧radar-USC守卫；有WCS则radio Single | 实际Power页、真实装置ON/OFF、断线后原版自主行为、不误报Unknown为OFF |
| 装弹／射击 | 0/2/3发、1550cap／partialceil／wrongItem／客户端不消费，server三spawn与firstUpdate3/2/1、−3与67，真实aim/ray/exclusion/risk/spread；不增加Cable/aim gate | 模型朝向／炮座／gunAng、装弹与返回归零、真实目标命中／不命中 |
| 弹丸／票据 | entityID/构造/muzzle定位、swept hit／creative/Enderman/bullet排除、伤害／0.25爆炸server-only、miss/age无爆炸、有限moving/sweep预算／failure/restore/重复death/world/stop；NBT缺键/sourcequirks | 跨chunk实际计数、真实load/save/rejoin、异常退出与专用服行为 |
| 同步／展示 | 64CIWS+USC不回归、67visual非C2S、75初始／变更／latearrival、70精确S2C且拒绝不支持side、3有界gzip/UTF/原文三事件；原版104粒子、nineassetbytecmp、GL隔离/重载 | 粒子／声音／GL/font/UI/Netty时序、F3T、packet/Anvil/S35/TileTicks与多人性能 |

数值预算尚未冻结，表中既有128targets等不是新CIWS ticket许可。当前catalog仍34/50；
未来CIWS整体验收才可能35/50，不提前增加世界renderer或宣称其他12设备／3Items可用。

## 本次验证与Git／调度收尾

主负责人完整重读startup8文件、局部AGENTS/spec/相关AcceptedADRs/模板与上述五reports；
原版source/notes/JDK8 PowerGUI、CD graph、bridge构造、CIWS init/setPower反查退出0。
Sol零写review独立原JARbytecode检查Tile/bullet/base/Mod关键branches，未执行原Mod。
主负责人`cmp`九资产均0：两MQO、三OGG、wgb/bullet模型PNG、两item/blockPNG。
原cleanbullet SHA256 `7bdfc1ff5c275076f7fa2618e11ea5108f88e850517e6f4f4419d61b923281ef`匹配。

56activeworktrees已清点：source9f3315f/最终QA fba459b已main集成；原QA095保留2独立报告
commits，其他历史unique/ARCH006 dirty rendering/BO005 untrackedreport均保留。Archive仅clean
main5b34b25；两remote main read-only ls-remote分别d5d5943、5b34b25，没有fetch/push。
main仍是USERcfg暂存删除与sounds/mcmod变更，报告／看板另写。用户hash仍sounds608899f0…
845c、mcmoda4d128a0…1ef；文档commit必须explicit --only paths，不收cfg删除。

Gradle构建／测试／game／server／EULA／world migration／原生CIWS／performance：本次全部NOT RUN。
旧375是Link11独立继承证据，不能称为CIWSQA。本次只完成准入审计；所有实现／新注册／
消息／存档／公共API／lifecycle／声音资源决定停在用户gate。一次性7-00-aegis执行后删除，
不继续每日重复；调度删除不是暂停一个在跑的CIWS实现（本次没有生产作者）。

Sol/high零写counterreview完整读取本报告后确认上述ADS支线／数值／OFF旋转／类别／
currentAmmo/Seat64／scratch边界，无另一具体合同事实阻碍；指出验收表的Black不能当逻辑
port信号。主负责人已明确Gray／White route与Black双信号Cable fixture的区别。这是架构
证据反查，不是独立CIWS实施QA或用户的重大范围批准。
