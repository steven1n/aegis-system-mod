# WP-M2-ARCH-097 — CIWS 源恢复与准入合同提案

- **Date / status:** 2026-10-09；源恢复完成，合同 Proposed，生产 BLOCKED USER。
- **Authority:** USER「要 继续」接受先前明确提供的合同准备，不是批准新注册／wire／存档／武器政策。
- **Baseline:** main4b1d39c，生产／测试等于已验收9f3315f；34/50逻辑项、36栈、19TESR不变。
- **Owners:** 主负责人唯一 synthesis／Proposed ADR／共享看板写入者；Sol/high仅ARCH097-A
  及两证据文件；Luna/high仅ARCH097-B，scratch互不相同。实际模型身份未独立暴露。
- **Decision:** [Proposed ADR-017](../../decisions/ADR-017-local-ciws-complete-runtime.md)。

## 实际完成与证据层级

ARCH096 的原版控制路线／精读／bytecode 继续有效。本次 A 重建先前消失的 scratch，
不仅得到类似可读结果：helper／class／64-row map／CFR／Vineflower hashes都精确一致。
主负责人完整读 helper291行、A报告、关键命中／ticket生成 Java 片段并直接复核哈希：

| 产物 | SHA256 |
| --- | --- |
| 保留 NormalizeBullet.java | af88def32f82fddfed753cabff1cfa00a7e86b43f5d77b3fa9c6c3b8dbff90b0 |
| 保留 occurrences.tsv（64 data rows） | a54e3e6e3a16a5fc3596523a2fe2f0d07b1f253208335d0ea7d4bda7a4e29de4 |
| 新恢复 normalized class | 8f3039b9de6faed1b6504a9da4fa821f393f5478a4ec759a446635f54a83cb4f |
| Java-mode Vineflower恢复源码 | 3875999c3cb7b1b378f2ddc09e398cab67ac8660619f109e30ba7d631ae4eb3d |

43indexed／64physical、26static／31virtual／7interface；15methods／8fields和其余CFG/
operands保留；ASM9.8 BasicVerifier两类各15method通过，仅结构诊断，不是游戏运行／
链接失败路径等价。CFR damage-merge／bubble仍错误；Vineflower可读但presuper检查阻止
直接Java编译。未来Kotlin移植需明确构造语言适配，不删除原有null-check来假装编译成功。
JDK8用于helper／javap／CFR；独立Vineflower用更高Java只是反编译工具，不是Mod构建。

B 用 Forge1614 API/source/JDK8bytecode确认 rayTrace 可以走getBlock→provideChunk，
因此预检必须覆盖完整射线／expanded entity sweep／impact，而非只force当前块。
callback必需、quota可能返回null、ENTITY需先bind、release会unforce、tracking30M被有效
entityViewDistance约束；配置大数不是性能证据。最终精确查询／force-load细节以B报告为准。
force本身不加载；建议预算内明确同步loadChunk，不是无票据implicitrayload，也不增加
新等待tick状态。计数只限制本mod票据，外部事件仍有边界。

另读原版CustomParticle分派／CustomParticleBase／WhiteExplode／Smoke／DarkSmoke／AuraFX／
FireParticleIIconManager；DarkSmoke并非无资源依赖。当前RegisterIconsEvent及TextureMapHook
已经存在，四fire0..3PNG逐文件cmp原JAR0；后续client局部owners必须移植必要icon管理器，
注册／F3T同步并保留GL清理。先前九asset检查不包括这四图，不能冒称九项覆盖全部particle。

主负责人另读当前 shared AutoWeapon唯一EntityRadar消费者／其target/risk/aim函数、
WCS／bridge／PowerGraph／UYQ容器／GUI／64/69/71／registry／proxy／tick/world/stop hooks。
原版Tile JDK8再次查到404–420、462–478、520–536 **spawn→firstUpdate3/2/1交替**，
然后541–573减3／Gun67；不得误搬为先spawn三颗再update。此校准不是生产改动。

## 主负责人建议的最小边界

本地ADS-only就座控制，下游CD→WCS→typedUYK44CIWS→真实CIWS；原版本地自主索敌／
三连发／装弹／弹丸伤害／粒子声音／世界模型闭环，不是Gun页／无线武器／所有武器框架。
目标政策和原版quirks保留；服务端权威、有界ticket、瞬态bullet不恢复、晚观察者snapshot、
失败／partial volley行为均是**命名的必要适配**，数值及身份需用户最终批准ADR017。
局部移植原AutoWeapon／RotateModelTile2／EntityRadar方法，避免动已接受shared算法。

声音独立授权已取得：USER明确允许现有sounds.json修正单独提交，完成`5fa91c6`。
JSON九事件、九OGG存在、namespace及diffcheck核对0，声音字节hash仍608899f0…845c。
该提交只有声音文件，cfg暂存删除／mcmod原变更保留。只是资源域修正，非CIWS原生音效验收。

零写counterreview指出两处准入措辞风险并修订：Forge HIGHEST卸载后不可再调用丢表的
unforce/release，选择LOWEST只清本地；normaldeath有效票据表才release。预算失败保证
没有射击／伤害／弹药／声音展示，不声称force事件／同步加载IO／地形生成可回滚。
Root直接复核firstUpdate17–23的1/3常量，排除review中出现的165单位误读，不纳入最终合同。
最后的Sol零写复核因额度终止，**不记为最终独立review PASS**。USER随后「继续」只是
继续未完收尾，不是AcceptedADR。主负责人读完修正后的B／ADR，直接复查Forge1614
HIGHEST卸载注解、unloadWorld移表、unforce/release解引用路径并确认LOWEST本地清理策略；
另核对9OGG与5fa91c6父提交逐文件cmp0和现文件SHA。此为主负责人证据复核，不是独立QA。
25-chunk几何证明只涵盖已命名直接query；实际impact候选boundingBox/density rays还需
精确union/preflight，大型原版实体也不免检，超限退役。不保证外部爆炸事件扩展后全局无加载。

## 有界后续 Work Packages（均未派发生产）

### WP-M2-ENG-098 — 完整本地CIWS唯一候选

- **OWNER ROLE / model:** 一位Implementation，建议Sol/high；独立worktree，主负责人集成。
- **SUBSYSTEM:** 本地CIWS平台／控制／炮弹／展示，不含无线／其他武器。
- **OBJECTIVE:** 从A恢复原版源码和ARCH056/058/063/064精读，形成能独立验收的完整业务候选。
- **READ FIRST:** root及nearest network/gui/modelLoader/radar AGENTS、相关spec、Accepted
  ADR002/003/007/010–016、ADR017（仅Accepted后允许实施）、A/B/本合同，原版CIWS/AutoWeapon/RotateModelTile2/EntityRadar/
  bullet/base/damage/model/renderer/四particle/原packet源码与对应reading_material。
- **SCOPE:** 仅以下预定owners；**最终文件冻结和ADR接受后才READY**。新文件所有者均唯一。
  - CIWS平台：`src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/`下精确
    `BlockCIWSBlock1B.kt`、`TileCIWSBlock1B.kt`、`CIWSAutoWeaponTile.kt`、
    `CIWSRotationState.kt`、`CIWSTargeting.kt`、`CIWSClientState.kt`、`CIWSChunkTickets.kt`、
    `CIWSSweepAdmission.kt`、`CIWSBlock1BModel.kt`、`CIWSBlock1BRenderer.kt`。
  - 同目录bulletCIWS下existing`EntityBulletCIWS.kt`、新增`DamageSourceBulletCIWS.kt`、
    `RenderBulletCIWS.kt`、`BulletCIWSModel.kt`；client下新增`CIWSFireParticles.kt`，
    内含原CPWEF/CPS/CPDSM/CPAF、CustomParticleBase和FireParticleIIconManager必要移植，
    复用现有RegisterIconsEvent，不搬全particle框架／不改coreMod。
  - 现有`machineI/uyk44/TileUYK44CIWS.kt`、`machineI/uyk43/TileUYK43_WCS.kt`和
    `NormalPowerGraph.kt`：原typed互惠ports／finite容器／exact白名单。
  - `network/tileSync/AngPitchYawMessage.kt`、`PowerMessage.kt`：exactCIWS64/receipt；
    新`GunMessage.kt`、`RotateONOFFMessage.kt`、`SyncAutoWeaponMessage.kt`；
    新`network/other/PositionSoundMessage.kt`；现有`network/PacketHandlerASM.kt`注册必要CLIENT。
  - `gui/UYQ21PowerGui.kt`：CIWS资格／Unknown，不改UYQ容器ADS-only安全合同。
  - `registry/RegistryBlock.kt`、`RegistryEntity.kt`；`proxy/ASMProxy.kt`、`ASMClientProxy.kt`：
    必要common无client依赖展示分派／client注册；`AegisSystemMod.kt`、`TickEventManager.kt`
    只做callback／票据world/stop清理定点hook，不重构shared生命周期。
  - focused测试允许新的`src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSCatalogTest.kt`、
    `CIWSAmmoTest.kt`、`CIWSRotationTest.kt`、`CIWSTargetingTest.kt`、`CIWSVolleyTest.kt`、
    `CIWSBulletTest.kt`、`CIWSChunkTicketsTest.kt`、`CIWSSyncTest.kt`、`CIWSPresentationTest.kt`；
    新`network/CIWSMessageTest.kt`、`gui/CIWSPowerGuiTest.kt`；existing
    `machineI/uyk43/NormalPowerGraphTest.kt`只加精确拓扑fixture。源作者报告另包唯一所有。
  最终作者合同冻结时确认名单；任何扩大须返回架构所有者。
- **DO NOT CHANGE:** sharedAutoWeapon/EntityRadar/RotateModelTileBase、USC/OPS/SPS算法、
  公共Cablecodec／ServerPacketSecurity／现有byte/权限/NBTidentity、其他设备、AmmoItem、
  全部resources／archive／存档／remote；文件不够用立即返回架构review，不自行扩大allowlist。
- **ACCEPTANCE CRITERIA:** ADR017及ARCH096完整matrix；精确真实端口/Power身份控制、
  0/2/3/cap/ceil ammo、原target/intercept/rotation/metadata/三连发/104particles／模型pivot、
  server-onlyimpact、全部query预算/申请失败/partialdeath/restore/unload/stop、初始lateview/
  replacement/Unknown/64USC不回归、codec/bounds/common-side；无壳／假状态／资源夹带。
- **VERIFY:** JDK8focused目标先记录XML，然后`./gradlew clean test assemble --no-daemon`，
  保存exactSHA/exit/tasks/XMLfail-error-skip/JARdev+reobfhash/source-scope/originalmethodmap/
  nineassetbytecmp／原版和SRGbytecode/独立UA限制。旧375须保留但不当新功能证据。
- **REPORT:** exactcandidateSHA/tree、files/source-method/必要glue、每项PASS/FAIL/NOTRUN，
  所有native／未知和资源依赖，freeze后交独立QA。**Status BLOCKED USER／exact final freeze**。

### WP-M2-QA-099 — 独立冻结候选验证

- **OWNER ROLE / model:** 与作者不同QA，建议Luna/high；新clean frozen-SHAworktree，只诊断。
- **SUBSYSTEM:** 同一完整CIWS候选，不顺手修复或扩展其他武器。
- **OBJECTIVE:** 独立逐项验证上述原版映射／必要例外／compat与自动结果，生产不可变。
- **READ FIRST:** acceptedADR／immutablefinalcontract、candidate/selfreport、A/B/ARCH096、
  original/source-studies／localrules，不只检查author测试输出。
- **SCOPE:** 仅新`docs/reports/evidence/WP-M2-QA-099-ciws-complete-runtime.md`及ignoredbuild。
- **DO NOT CHANGE:** source/tests/resources/archive/共享docs/remote/world/runtime；sourceFAIL返作者。
- **ACCEPTANCE CRITERIA:** 所有matrix逐行source+自动PASS/FAIL/NOTRUN；资源真正完成才有完整
  candidate；actualNetty/S35/ticket/save/rejoin/GUI/sound/GL/多人/专用服/性能不从headless推断。
- **VERIFY:** exactJDK8 focused及cleanfull独立重跑，recordXMLbeforeclean、hash/exits/tasks/
  diffcheck、精确freeze源码/common-side/bytes/sourcequirks/artifacts；游戏另获用户启动权限。
- **REPORT:** report-onlycommit、冻结对象／每项证据／未测及故障归因；不冒称独立视觉或产品
  验收。**Status BLOCKED SOURCE／accepted contract／resource closure**。

## 本轮未执行与安全收尾

没有生产Kotlin／测试或代理新增资源改动；用户授权声音现有修改单独提交5fa91c6。
没有Gradle／游戏／服务器／EULA／存档／推送操作。
原375是已验收Link11独立继承结果，没有重新跑。除此独立授权声音提交，本轮只有架构／证据。
用户sounds608899f0…845c／mcmoda4d128a0…1ef和cfg暂存删除保持。Archive只读且clean。
上一轮两remote main／56worktrees清点为继承审计，本轮最终Git检查单独记录，不声称重做远端。
不再派历史同级任务；一次性7-00定时任务上一轮已删除，本轮没有新增定时任务。

等待用户最终ADR决定；声音独立提交已明确批准并完成，提出的路径／预算／新API／wire／
存档／阶段仍不是偷偷准入。
