# Known Issues and Risks

## Active product defects

### KI-023 — ASTER REV5 外壳面朝内；REV6 修复资产正在集成

- **状态：** 源修复已整合本地main（83c8434/QA1136ba09aa），独立28/410自动验证PASS；
  尚未原生复验，不能因输入文件称「修好了」就关闭游戏视觉缺陷。
- **原因：** REV5 Radome/Dart/Booster/Seam/NozzleOuter/Mouth 六类分组面绕序反向。
  原白模没有vn，当前解析器按面计算法线；外壳朝内、口沿朝弹头，背面剔除时会缺外壁。
- **范围：** 两款正式REV6 rootWhite保持v/vt/原点/尺寸/分组，仅每款1008 faces翻转；
  外壳1968tri径向朝外、Mouth48tri朝+X、Recess48tri朝腔内，直接几何检查通过。
- **边界：** 补贴图不修面方向；不全模型反面，不改其他11类分组。ZIP内0.015离地副本
  仅试验，未纳入生产；喷口/地面共面是几何事实，现场深度闪烁贡献尚未A/B确认。
- **验收：** 本次替换需独立JDK8/正常方向回归与后续授权游戏验收；旧总体验收保留历史，
  不追溯宣称它包含面方向检查。

### KI-024 — 导弹展示选中/碰撞只覆盖单位底座，不覆盖整枚模型

- **状态：** USER 图像反馈及源码诊断确认；待独立架构/实现授权，当前ENG112不处理。
- **原因：** BlockMissileDisplay继承单位Block碰撞/选择，未覆盖整模型的射线命中/碰撞；
  Tile.renderAABB只控制显示剔除，不是物理盒或可选中体。ASTER高4.2/4.9格，只有底部1格可命中。
- **影响：** 瞄准上部可能穿透并选中后方地面；靠近上部不具对应物理体。其余四展示也同样
  采用单位底座，源码范围六款；用户图片直接报告两款ASTER。
- **边界：** 修正OBJ面方向不解决本项；仅改renderAABB、整体挪模型或拉大画出的选择框
  不能保证世界射线/碰撞查询命中上部。真正全尺寸命中需另做空间/代理/生命周期与存档门控。
- **下一步：** 单独冻结整模型选择/碰撞需求及兼容方案后实施；不得借资产更新新增HitBox
  代理、修改NBT/注册/世界数据/网络权限，或自动改用户存档。

### KI-022 — 重进含 ADS–C&D 系统的存档后 ADS 显示与 UYQ21 GUI 失效

- **登记日期 / 优先级：** 2026-10-09 / P1（已存在系统的控制入口失效）。
- **最新用户结果2026-10-10：** QA121后USER「通过」，接受此前提供的ADS／UYQ21／菜单重进
  交付整体结果。属于用户验收，不是代理逐项视觉观察；完全关闭再重启、现场网络/图/
  Anvil、专用服/多玩家/性能仍未确认。以下OPEN/未启动文字保留为先前交付快照。
  当前为本轮验收PASS、扩展运行覆盖待测；QA117旧d53失败不删除，翻新不自动消除其他问题。
- **状态：** ENG119修正与独立QA120自动45/428通过已合入本地main；新候选原生复验待做，
  KI022保持OPEN。QA117对旧d53候选的用户FAIL仍有效，不被测试绿色覆盖。
- **最新交付2026-10-10：** ARCH118证据确认原版使用Forge `getBlockMetadata()`；冷加载原始
  缓存为-1，旧实现把存档Black2电缆误读为White，丢失Gray控制线路。真实存档坐标的
  普通构造/NBT/生产图回归能复现，并在getter修正后恢复ADS/C&D及原版Missile模式选择。
  ENG119 `c8deeeda`仅修改kind生产getter、保留安全fallback；QA120 `b008a53`独立JDK8
  focused45/full91suites428通过，源代码与报告本地整合。已验证充分失败机制，但未捕获
  QA117现场live图，不能宣称唯一现场原因或真实游戏已修复。
- **待验收：** 新c8候选同一存档菜单重进、完全重启、ADS显示及坐下后第二次右键UYQ21
  打开GUI；不拆设备、不自动改布线或强开GUI。旧runner仍是d53，新版本未启动。
  live Netty/S35/Anvil/TileTicks、专用服/多玩家及性能未测；未经新授权不启动或推送。
- **用户原始反馈：**「一个存档存在ADS- C&D的系统时，退出重进该存档ADS的显示设备无法工作，
  拆除UYQ21方块重新放置UYQ21也无法进入GUI」。
- **最新确认2026-10-10：** USER「是和以前一样，UYQ21无法进入UI」；QA117后两次提示确属
  本轮未解决问题，不是主动None／断线验收。记录功能FAIL，保留source43/424和失败日志。
  ARCH118读取真实保存设备/元数据与原生加载路径，禁止靠强开GUI或改布线掩盖。
- **当前交付2026-10-10：** USER「批准」补充ADR020后，ENG115d53be61实现UYK43mode-only
  S35/init/一次99，server有界合并pending、保持40ticks冷却并在重建后回复、边界清理和
  clientWorldqualified96。独立QA116289e45c43focused/89suites424full通过，整合516abcb。
  Root源码/资源/实际XML/解包JARentrydiff0审核；初始Nora424/1兼容入口回归/fix保留。
  这些是source/headless证据；实际存档两种重进、ADS显示与UYQGUI/Netty/S35/Anvil仍未测，
  不提前关闭KI022。没有新game/runner/save/push/reset；usercfg/mcmod和archive原样保留。
- **QA117运行后续：** USER「要」授权启动保留runner升级至8ad64d0(source=d53)。4Mod初始化、
  三次原NewWorld进入／protocol2／正常exit0记录；后两次再出现PleaseConnect提示，不能
  判定NativePASS。无agentUI／布线／模式操作，也未知道是否用户主动None／断线测试。
  待用户确认是否原bug仍存在；不从源测试绿色否认这条运行证据，不自动重启或强开GUI。
- **后续反馈2026-10-10：** 主菜单重进和完整关闭游戏重启两种均失败；还能坐下，出现所询问
  的连接提示。提示位于客户端BlockUYQ21检查，但能坐下不能单独证明整个服务器GUI资格有效。
  ARCH114 edda36b复现客户端默认UYK类型错过96快照后不恢复的机制；匹配坐标与
  正向新快照对照通过，JDK8 focused31，主负责人强制复跑同31亦通过。
  正常区块创建None且无mode description、一次73可能早于watcher／72限8格的初始化
  缺口已源码核对；用户存档具体时序仍未观测。ProposedADR020（UYK43 S35模式初始化
  ＋一次现有99补查）待USER批准；ENG115/QA116未开始，不宣称已修复或原生验收。
- **03:00续作2026-10-10：** USER定时修复指令准入原ADR020两适配，但冻结前发现99实际
  40服务器tick冷却会拒绝安装后的单次补查，直接回复也可能早于当tick线路重建。
  ARCH114-R2 d687d845/e72d8ee独立JDK8focused27通过：真实limiter+匹配坐标／正向图控制；
  队列顺序marker仅框架fixture，非实际96投递。客户端等40ticks无法保证服务器已过40ticks。
  补充提案为服务器每liveplayer+capturedWorld有界合并一个待补查，冷却准入且重建后发送，
  退出／卸载／停止清理；这是新的pending寿命／拒绝转延迟语义，需要USER裁决。
  未改生产代码／未全量构建／未启动游戏或QA116；一次性定时任务已删除，旧存档未动。
- **复现概述（用户报告，非 QA 实测）：** 已有 ADS–C&D 系统 → 退出存档 → 重进同一存档 →
  ADS 显示设备无法工作 → 拆除并重放 UYQ21 → 仍无法进入 GUI。
- **预期：** 既有系统重载后恢复合格连接与控制入口；满足原有就座、模式、权限等条件时可打开
  UYQ21 GUI。不得通过放宽服务端检查来掩盖问题。
- **影响 / 已知限制：** 重放 UYQ21 不是用户本次测试中的有效恢复办法；尚不确定其他存档、
  其他设备/模式是否同样受影响；完整客户端重启由用户确认也失败，但非代理原生实测。
  不能据此认定存档损坏或所有 ADS 系统失效。
- **证据边界：** 用户同时接受本轮 CIWS 总体交付，此缺陷单独保留。QA103 runner 为 `cd5bf2c`
  （源码等于 `c61baca`），日志记录两次 New World 进入及 `Please Connect UYK43 C&D and ADS
  or WCS by Cable!!` 提示；提示只支持当时连接入口未满足，不能证明具体显示/GUI 操作或根因。
  用户报告尚未独立匹配逐项运行操作。没有新增复现测试或修复。
- **后续调查候选（未执行）：** 按原版精读证据核对存档载入后的模式/端口恢复、Cable 重连、
  World/Tile 身份与卸载清理、UYQ21 seat/GUI 资格；遵守 ADR-011/012/016/017。
  如需变更 NBT、wire、生命周期/线程或权限合同，先走架构门控。禁止自动改布线、迁移/删除存档。
- **看板：** `BL-P1-ADS-CD-REJOIN`；登记不授权实现或启动游戏。

### KI-021 — CIWS Smoke layer2 tick calls vanilla layer0 texture setter and crashes

- **State:** CONFIRMED actualclient crash2026-10-09, sourcea33fdd3/QA100session71997.
- **Current disposition:** original override restored in `c61baca` and integrated locally with
  independent QA102 source/automatic PASS (17 focused / 397 full). Actual Smoke regressions
  reproduce old failure and pass fixed source. USER 于2026-10-09回复「验收通过」，接受本轮
  修复后的 CIWS 总体交付；本项关闭为 USER ACCEPTED。不是代理逐项 GL/粒子实测，
  也不消除新报 KI-022。先前真实崩溃及自动覆盖缺口保留为历史证据。
- **Cause:** nestedSmoke returnsFXlayer2 butomitsoriginalCustomParticleSmoke.func70536_a override;
  inheritedEntityFX.setParticleTextureIndex throwsInvalidcalltoParticle.setMiscTex (layer0only).
  Originaloverride directlysetsindexX=index%16/indexY=index/16, sourceandbytecodeconfirmed.
- **Evidence:** QA100report/crash17.37.52 hash a609f728...938bf; init4Mods andworldjoin logged,
  noUSERpass. Earlierindependent49/395 lackedthisliveinheritance/layer combination.
- **Next:** boundedoriginaloverride restoreandactualsmoke tick/index regression, thenindependent
  JDK8/sourceQA andauthorizedcleanruntime. Do notdisable/swapSmoke/layer orswallowexception.
  Production fix is now locally integrated; game/crashsave retained, no world cleanup/resource/
  push/reset changes. 用户总体验收与自动测试、原生内部未测项保持分开。

### KI-001 — Historical ESSM entry has no current runtime path

- **Severity:** deferred; becomes player-facing only if the historical UYQ-21 GUI is restored
- **State:** audit complete; not currently reachable in the rewrite
- **Risk:** restoring the historical entry without a corresponding entity/launch branch would create
  a selectable-but-missing defect.
- **Rule:** do not guess whether to hide or implement it; this is a user product decision after audit.

### KI-002 — Historical weapon entries lack current routes or runtime slices

- **Severity:** deferred; current player impact is limited to the reachable UYK44 mode gaps
- **State:** audit complete; historical-only entries are not current selectable entries
- **Candidates:** SM-3, SM2 Block 4, SRBOC, TcTM, SM-2, four naval-gun entries and any future GUI route.

### KI-006 — WP-M2-AUDIT-001 selectable weapon/runtime audit

- **State:** audited; open runtime gaps are listed below. This report does not decide whether a
  missing choice is hidden or implemented.
- **Classification rule:** the **current conclusion** uses only a player-reachable path in the
  current `Aegis-System-Mod` rewrite. A historical UYQ-21 entry is recorded separately as evidence
  and does not automatically make the current type `SELECTABLE_BUT_MISSING`.
- **Scope note:** “historical UYQ-21 entry” refers to the archive's decompiled
  `UYQ21MissileLaunchSetGui`/`UYQ21GunLaunchSetGui`. In the current rewrite those GUI IDs remain in
  `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/gui/GuiId.kt`, but
  `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/gui/ASMGuiHandler.kt` routes only UYK43/44 and logs
  all other IDs as not migrated.
- **Evidence rule:** current source/registration is authoritative for present runtime status;
  archive decompilation is historical evidence only. A model, enum, or archive class is not counted
  as a current runtime implementation.

| 类型 | 玩家入口 | 服务端处理 | 发射平台 | 实体/效果 | 注册 | 当前结论 | 证据 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| ESSM | 当前无可达入口；历史 UYQ-21 GUI 曾列出 | 当前无武器分配 C2S handler；`Aegis-System-Mod/src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt:init` 无该消息 | 当前无具体 VLS/module branch | 当前无 `EntityMissile` concrete class/effect | 仅有类型定义；无实体注册 | `DEFINED_NOT_REACHABLE` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchableMissileType.kt:321-343`; `ASM-Recovere/decompile_clean/asm/gui/UYQ21MissileLaunchSetGui.kt:60-68`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/gui/ASMGuiHandler.kt:62-69` |
| SM-3 | 当前无 GUI route；仅有类型定义 | 当前无武器 C2S handler | 当前无分支 | 当前无 concrete entity/effect | 当前无实体注册 | `DEFINED_NOT_REACHABLE` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchableMissileType.kt:64-70,275-310`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt:42-67`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:61-100` |
| SM-2 Block 4 | 当前无 GUI route；仅有类型定义 | 当前无武器 C2S handler | 当前无分支 | 当前无 concrete entity/effect | 当前无实体注册 | `DEFINED_NOT_REACHABLE` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchableMissileType.kt:64-70,248-273`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt:42-67`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:61-100` |
| SRBOC | 当前无 GUI route；仅有类型定义 | 当前无 handler | 当前无分支 | 当前无 concrete entity/effect | 当前无实体注册 | `DEFINED_NOT_REACHABLE` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchableMissileType.kt:406-425`; `ASM-Recovere/decompile_clean/asm/missile/entity/EntitySRBOC.kt` 为历史证据，不是当前注册证据 |
| VLA | 当前 UYK44 模式按钮可达；历史 UYQ-21 GUI 另列 | UYK44 模式 packet 只改变终端模式；无武器 launch handler | `UYK44Type.VLA` falls back to `TileSimpleUYK44` (no launcher) | 无 current concrete missile entity/effect | 无 VLA entity/launcher registration | `SELECTABLE_BUT_MISSING` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/UYK44Type.kt:3-17`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44.kt:16-22,73-84`; `ASM-Recovere/decompile_clean/asm/gui/UYQ21MissileLaunchSetGui.kt:60-68` |
| TcTM | 当前无可达入口；历史 UYQ-21 GUI 曾列出 | 当前无武器 launch handler | 当前无 concrete platform | 当前无 concrete entity/effect | 当前无 entity registration | `DEFINED_NOT_REACHABLE` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchableMissileType.kt:375-404`; `ASM-Recovere/decompile_clean/asm/gui/UYQ21MissileLaunchSetGui.kt:60-68`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_CD.kt:200-214` 仅消费已有 `EntityMissile` |
| SM-2 | 当前无可达入口；历史 UYQ-21 GUI 曾列出 | 当前 CD 有 queue/sync 数据结构，但无 current spawn/launch handler | 当前无 concrete VLS | 当前无 concrete `EntitySM2` | 当前无 entity registration | `DEFINED_NOT_REACHABLE` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_CD.kt:50-60,200-214`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/toolStruct/launchingitem/MissileLaunchingItem.kt:31-82` 仅为数据/持久化；`ASM-Recovere/decompile_clean/asm/gui/UYQ21MissileLaunchSetGui.kt:60-68` |
| Harpoon | 当前 UYK44 `HarpoonMissile` 模式按钮可达 | UYK44 mode packet 可选模式；无 Harpoon fire C2S handler | `TileUYK44HarpoonMissile` 只有 ports；`TileHMLauncher` 为空 cable stub | 无 Harpoon entity/effect | UYK44 bridge Tile 已注册；HMLauncher 未注册 | `PARTIAL` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/UYK44Type.kt:9-17`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44HarpoonMissile.kt:9-14`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/weapon/mk141HMLauncher/TileHMLauncher.kt:1-7`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:81-88` |
| Tomahawk | 当前 UYK44 `TomahawkMissile` 模式按钮可达 | UYK44 mode packet 只改变终端模式；无 weapon handler | 模式创建默认 `TileSimpleUYK44` | 无 missile type、entity 或 effect | 无 Tomahawk runtime registration | `SELECTABLE_BUT_MISSING` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/UYK44Type.kt:3-17`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44.kt:73-84`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:81-88` |
| VLS / VLS missile selection | 当前 UYK44 `MissileVLS` 模式按钮可达 | UYK44 mode packet 只改变终端模式；无 VLS inventory/launch C2S path | `TileUYK44MissileVLS` 仅连接 abstract `TileVLS` | 无 current VLS missile entity/effect | UYK44 bridge Tile 已注册；无 concrete VLS registration | `PARTIAL` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44MissileVLS.kt:9-13`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/weapon/vls/TileVLS.kt:1-5`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:81-88`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt:42-67` |
| Oto 76mm | 当前无可达入口；历史 UYQ-21 gun GUI 曾列出 | 当前无 gun selection/fire C2S path | 当前无 concrete `TileNavalGun` | 当前无 projectile/effect path | 当前无 gun Tile/entity registration | `DEFINED_NOT_REACHABLE` | `ASM-Recovere/decompile_clean/asm/gui/UYQ21GunLaunchSetGui.kt:98-100`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchingItemWeaponType.kt:87-95`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/weapon/TileNavalGun.kt:4-7`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:61-100` |
| Oto 127mm | 当前无可达入口；历史 UYQ-21 gun GUI 曾列出 | 当前无 gun selection/fire C2S path | 当前无 concrete `TileNavalGun` | `EntityBullet127mm` 为空 Entity stub 且未注册 | 当前无 projectile registration | `DEFINED_NOT_REACHABLE` | `ASM-Recovere/decompile_clean/asm/gui/UYQ21GunLaunchSetGui.kt:98-100`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/weapon/otoM127mm/bullet127/EntityBullet127mm.kt:5-10`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchingItemWeaponType.kt:87-95` |
| Mk45 Mod2 | 当前无可达入口；历史 UYQ-21 gun GUI 曾列出 | 当前无 gun selection/fire C2S path | 当前无 concrete `TileNavalGun` | 当前无 projectile/effect path | 当前无 gun/projectile registration | `DEFINED_NOT_REACHABLE` | `ASM-Recovere/decompile_clean/asm/gui/UYQ21GunLaunchSetGui.kt:98-100`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/weapon/TileNavalGun.kt:4-7`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:61-100` |
| Mk45 Mod4 | 当前无可达入口；历史 UYQ-21 gun GUI 曾列出 | 当前无 gun selection/fire C2S path | 当前无 concrete `TileNavalGun` | 当前无 projectile/effect path | 当前无 gun/projectile registration | `DEFINED_NOT_REACHABLE` | `ASM-Recovere/decompile_clean/asm/gui/UYQ21GunLaunchSetGui.kt:98-100`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/weapon/TileNavalGun.kt:4-7`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:61-100` |
| CIWS | 当前 UYK44 `CIWS` 模式按钮可达 | UYK44 mode packet 只改变终端模式；无 CIWS firing handler | `TileUYK44CIWS` 只有 generic cable/WCS ports | `EntityBulletCIWS` 仅有空 Entity/NBT overrides | UYK44 bridge Tile 已注册；bullet 未注册 | `PARTIAL` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/UYK44Type.kt:16-17`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44CIWS.kt:9-13`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/bulletCIWS/EntityBulletCIWS.kt:5-10`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:81-88` |
| 舰炮选择入口（四型） | 当前无可达 gun GUI；历史 UYQ-21 gun GUI 另列；`WeaponType` 定义存在 | 当前无 gun selection/fire C2S path；packet IDs 仅保留在预留表 | 当前 `TileUYK44GunFCS` 只做 ports route，仍需 concrete `TileNavalGun` | 当前无完整 projectile/effect path | 仅 `TileUYK44GunFCS` bridge Tile 注册 | `DEFINED_NOT_REACHABLE` | `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44GunFCS.kt:16-50`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/enums/LaunchingItemWeaponType.kt:87-95`; `ASM-Recovere/decompile_clean/asm/gui/UYQ21GunLaunchSetGui.kt:98-130`; `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:85-87` |

The audit also confirms that current tests prove data serialization, mode/NBT replacement, and
guidance behavior for supplied test doubles; they do not prove a real weapon can be selected,
spawned, registered, fired, or persisted end to end.

### KI-003 — Console screen lighting contract defined

- **Severity:** visual correctness
- **State:** architecture risk resolved by `WP-M1-ARCH-001`; no longer blocks `WP-M1-ENG-002`
- **Accepted contract:** `docs/specifications/rendering.md`
- **Closure:** implemented and accepted by `WP-M1-ENG-002` / `WP-M1-QA-003`; no M1 blocker remains.

### KI-007 — UYK43 GUI mode change crashes the integrated server

- **Severity:** high (resolved)
- **State:** RESOLVED; bounded repair implemented at Engineering commit `564afc5`, integrated as
  `d8613e0`, and accepted by the resumed `WP-M1-QA-003` runtime matrix
- **Reproduction:** in the JDK 8 integration client, open an existing UYK43 in `None` mode and choose
  `SPY1`. The guarded C2S handler reaches `UYKModeSetMessage.onMessage`, then `TileUYK43.mode`.
- **Failure:** `WorldServer.scheduleBlockUpdateWithPriority` throws `NullPointerException` after
  `world.setTileEntity(...)` replaces/invalidates the old Tile and the compiled setter subsequently
  reads that old instance's public `blockType` field directly. Runtime proves the field is null at
  the call. Forge 1.7.10 invalidation itself does **not** clear the field; it only marks the Tile
  invalid. The null is a pre-existing/lazy-cache state, so the earlier "now-null because invalidated"
  wording is corrected.
- **Affected scope:** ordinary GUI mode changes, client convergence, and mode/NBT replacement. Final
  runtime QA passed `None -> SPY1 -> C&D`, powered SPY-1D leave/rejoin, and the full M1 visual matrix.
- **Evidence:** `docs/reports/evidence/WP-M1-QA-003.md`; preserved crash report SHA-256
  `1a58b1ef429602b5f3b166ea17d52da773260414a07c1c999281bc67593b666d`.
- **Closure:** Engineering captured world/coordinates/Block before replacement, avoided the old Tile
  afterward, and broadcast only after confirmed server installation. JDK 8 automated gate passed
  173/173; user-performed runtime QA passed. No further M1 action is required.

### KI-008 — Multiple SPY-1D models intermittently change visual direction

- **Severity:** high visual/collision mismatch (resolved)
- **State:** RESOLVED at `13e9ad2`; accepted by `WP-M2-QA-004`
- **Reproduction:** place multiple SPY-1D devices with different facings. An existing model could
  intermittently change visual direction after another placement and did not recover when the newer
  device was removed. Its collision direction remained correct.
- **Diagnosis:** collision derives direction from live `World.getBlockMetadata`, while the common
  direction renderer previously consumed TileEntity's cached metadata. Forge 1.7.10 bytecode confirms
  that `TileEntity.getBlockMetadata()` caches its field until lifecycle invalidation/refresh.
- **Repair:** direction-aware TESRs now resolve metadata from the Tile's live world/core coordinates,
  with a detached-Tile fallback that does not mutate the cache. MODELVIEW ownership is also isolated
  and restored for every render call.
- **Evidence:** JDK 8 final gate passed 193/193; client/integrated-server startup and handshakes passed;
  the user repeated the multi-SPY matrix and returned `PASS`. See
  `docs/reports/evidence/WP-M2-QA-004.md`.

### KI-009 — Cable item presentation did not match the original small segment render

- **Severity:** medium visual regression (resolved)
- **State:** RESOLVED at `fb30461`; accepted by `WP-M2-QA-021`
- **History:** the world-only renderer first exposed an incorrect generic item icon; the bounded
  metadata override then showed the full material tile and was rejected by the user. Archive source,
  original bytecode and Forge call-path evidence confirmed that the intended presentation was the
  original fixed six-faced Cable segment.
- **Repair:** ADR-006 authorizes the Cable-only original custom block-item path. White/Gray/Black use
  their matching metadata texture on the fixed segment; no MQO item model or new asset was added.
- **Evidence:** independent focused 16/16 and full JDK 8 205/205 gates passed, client startup produced
  no new Cable render/resource failure, and the product owner accepted the final in-game result and
  authorized merge/push. See `docs/reports/evidence/WP-M2-QA-021.md`.

## Migration and reconstruction risks

### KI-004 — Some original Kotlin decompilation is unreliable

Loop resugaring, inline iterator conditions, default-argument masks, and failed decompilation have
already produced misleading source. Suspicious behavior requires `javap -p -c` or equivalent bytecode
evidence. In particular, missile physical parameters that pass through Kotlin synthetic default
constructors must not be copied from decompiler output without verification.

### KI-005 — Remaining render assets do not imply migrated gameplay

Thirteen OBJ assets and many MQO weapon/device assets exist, but several owning Blocks, Tiles,
entities, or business flows do not. Renderers migrate with those vertical slices. Do not create
detached display shells merely to increase asset coverage.

### KI-010 — Remaining Tier C original-runtime and compatibility gates

- **State:** AUDITED, NOT IMPLEMENTED; 2026-10-06 BO-039/040/041 and ARCH-042.
- **Scope:** all 18 still-unexposed Tier C Blocks, not a new regression in accepted Tier B/M1.
- **Evidence:** BMD child constructor speed=18 is missing from source text but confirmed in JAR;
  models do not consume angle. Electric GUI dispatch expects UYQ21 and link producer not found.
  FCS bytecode/Bootstrap confirms live-server-target clearing; SPG averaging loop is mis-resugared
  and corrected by bytecode evidence, not by production edits. Mk141 launch is original disabled/
  null; Mk137 normal gate is false with an unvalidated direct-click bypass; Mk158 64-cell geometry
  conflicts with shared32 initialization. Further failed methods/variant study gaps stay open.
- **Disposition:** no silent defect repair, new capability or ADR-007 relaxation. ARCH-043 BMD
  admission is accepted via named ADR-008/user `继续`; only ENG-044 then QA-045 is cleared.
  Other per-device complete routes need separate architecture decisions; no new runtime PASS.
- **Verification:** original source/study/JDK8 bytecode only; new-device build/game/manual NOT RUN.
  Prior KI-006 historical selectable-path counts are not retroactively relabeled by this audit.

### KI-011 — Original/current registered Block Material discrepancies

- **State:** RESOLVED SOURCE-FIDELITY FINDING at1bdd738, independent QA051 and primary scoped
  acceptance2026-10-06; no reproduced runtime defect or new user game PASS claimed.
- **History/evidence:** ARCH043 identified STR iron versus original field_151576_e/rock. Separate
  BO047 reconciled all18 registered Blocks against original source/notes/JAR/SRG:12 mismatches,
  6 matches. ARCH049 admitted only original Material constants, outside BMD implementation.
- **Repair:**11 existing superclass arguments restore rock for5 passive props,4 surface radars,
  both inherited SPY variants and hidden HitBox. Matching4 iron/2 BMD rock remain unchanged;
  names/NBT/Packet/lifecycle, geometry/rotation/icons/assets and hidden fallback untouched.
- **Verification/limits:** distinct JDK8 focused21/21/full230/230, original/packaged18-row checks
  PASS. Actual mapcolor/harvest/tool/sound/game interactions NOT RUN. Previous user device
  acceptance remains accepted; do not turn source identity into a measured gameplay claim.
- **Owner/evidence:** primary; BO047/ARCH049/ENG050/QA051 reports, integrated main d88f3b5.

## Remaining verification limits

### QA-RISK-001 — ClearBoard scheduler instrumentation is not gameplay acceptance

- **State:** evidence gap retained after ENG-031 / QA-032 overall product acceptance on 2026-10-05;
  not a reproduced product defect and not a claim that the user's acceptance failed.
- **Observed:** 214/214 independent automated tests, real integrated-world startup and overall user
  acceptance. Tests record placement call order/count/delay in a test World.
- **Not observed:** real WorldServer queue dispatch, pre-dispatch vanilla TileTicks save/reload and
  consumption, or completed dedicated-world startup after EULA. No instrumentation evidence is
  inferred from `成功 继续`; EULA remains unaccepted by agents.
- **Owner/next action:** primary owner retains these limits in QA-032. Use a separately scoped
  diagnostic package if these internals must be qualified; do not opportunistically modify code.

### QA-RISK-002 — Passive EW scheduler and dedicated-world instrumentation remain unobserved

- **State:** retained evidence limits after ENG-034 / QA-035 overall user acceptance on 2026-10-05;
  not a reproduced defect and not a rejection of product acceptance.
- **Observed:** independent 218/218 automated pass, source/packaging audits, and user `通过 继续`.
  Recorded World tests prove call order/count/delay, not a real WorldServer pending queue.
- **NOT RUN:** actual queue dispatch/vanilla TileTicks persistence/consumption and completed
  post-EULA dedicated world. No agent-observed EW client visuals or new runtime log is claimed.
- **Owner/next action:** primary owner preserves these distinctions in QA-035; any internal
  qualification uses a separately scoped diagnostic package, not an opportunistic production fix.

### QA-RISK-003 — STR / TACAN scheduler and dedicated-world instrumentation remain unobserved

- **State:** retained evidence limits after ENG-037 / QA-038 overall user acceptance on 2026-10-06;
  not a reproduced defect or a rejection of product acceptance.
- **Observed:** separate JDK8 focused 22/22 and full 222/222, source/packaging/common-side audits;
  dedicated discovery only at four Mods / eula=false. Candidate integrated unchanged at `575faf6`.
- **User evidence:** `验证通过 给我报告目前情况` is overall product acceptance, not separate
  per-check measurements. QA did not observe client visuals; no new client run/log is claimed.
- **NOT RUN:** real WorldServer queue/vanilla TileTicks and post-EULA world. Recording-World
  call order/flags and bytecode one-call audits do not demonstrate queue persistence/consumption.
- **Owner/next action:** primary owner preserves these limits in QA-038; any internal qualification
  needs a separately scoped diagnostic package, not an opportunistic production fix.

### QA-RISK-004 — BMD user product acceptance is not S35/scheduler instrumentation

- **State:** retained evidence limits after overall USER `通过` acceptance2026-10-06;
  ENG-044 b0929e7/independent QA-045 f672043, not a reproduced defect or reversal of acceptance.
- **Observed:** separate Sol/high focused26/26, full229/229 JDK8 and source/assets/packaged
  SRG/common-side checks; source/report fast-forward integrated. Dedicated discovery4 Mods
  then eula=false, not complete mod/world initialization.
- **NOT RUN:** independently instrumented raw server/S35 snapshot delivery, real WorldServer
  queue/TileTicks and post-EULA dedicated world. Old independent visual/game rows remain NOT RUN
  history; overall user PASS supplies no per-check measurements or agent client-run evidence.
- **Owner/next:** primary retains detached frozen QA worktree/old matrix and separate user addendum.
  Tests exercise rawstate/NBT/direct packet apply/callbacks, not actual network or scheduler.
  Accepted catalog28/46 advances by USER acceptance, not by relabeling these internal limits.

### QA-RISK-005 — NORA product acceptance is not internal synchronization instrumentation

- **State:** source7ded50b/independent QA054e9d62b1 integrated, automated PASS and overall USER
  `通过验收 继续` product ACCEPT2026-10-06; not a reproduced defect or rejection of acceptance.
- **Observed:** distinct JDK8 focused35/35/full244/244, original source/JAR/assets/package checks;
  installed physical resolver/codec/removal/replacement/populated world/reset fixtures PASS.
- **Observed runtime/user distinction:** primary client logs prove2 integrated-world joins/save/
  unload/normal exit; user accepts four-part handoff overall, not per-check measurements. Old
  independent visual/physical NOT RUN matrix stays historical, no agent-observed visuals claimed.
- **NOT RUN:** raw normal getter/ordinary relay request-reply and Packet96 arrival versus mode
  Tile installation, S35/real queue/TileTicks and post-EULA dedicated world. Plain JUnit parent
  reply requires Forge LaunchClassLoader. No race is inferred from this retained diagnostic gap.
- **Limits/owner:** primary owns manual handoff; whole-world registry/snapshot clear does not null
  every field of an externally retained detached old Tile. No cached NORA getter state introduced.
  Accepted29/46/31 stacks after USER acceptance; next CIWS investigation is separate, no code admitted.

### KI-012 — Historical original creative denominator excluded four tab-assigned Items

- **State:** BO057 SOURCE-EVIDENCE CORRECTION2026-10-06, not a current game failure.
- **Confirmed:** original constructor/registration/creative/subitem paths give50logical/52stacks,
  not46. LauncherItem/Bullet_CIWS/Bullet_5inch/Bullet_127mm have ASM tab; two debug Items and three
  control Blocks are hidden. Current accepted29/31 unchanged; old report/ADR007 context conflict
  explicitly reported, no silent new Item admission or retroactive user-acceptance rewrite.
- **Next:** ARCH059/Proposed ADR010 count-context correction and3 original plain Ammo Items await
  named acceptance. LauncherItem has real NBT/fire requests and no constructor texture, separately
  gated; no invented substitute icon or no-op tool. ESSM/SRBOC missing-icon exclusions retained.
- **Later decision:** USER `接受`2026-10-06 accepts ADR010 correction50/52 and only3Ammo batch,
  clearing ENG060/QA061 under exact6paths. Current29/50/31 accepted, no new Item/game PASS or
  admission of Launcher/CIWS/other missing icons. Historical scopes/acceptance preserved.

### KI-013 — Original CIWS projectile/source/authority/sync/ticket gaps prevent admission

- **R3 source/auto resolved; runtime remainsopen:** finala33fdd3/independentffc3ee6 locallymain,
  49focused/395full JDK8PASS and12source rowsPASS. Registeredcompleteplatform/projectile/
  typedports/effects andsource-mappedbehavior no longerstubs inthiscandidate. Originalsource
  normalization retained, necessaryside/ticket/S35/GL adapters explicit; newdefaultsnotguessed.
  Prior06bad9e394-green audiochunk gate rejected and3R3files repaired/requalified; bda6b185 kept.
  Actualfullservervolley/ticket/partialcallback/Netty/S35/Anvil/GUI/audio/GL/F3T/save/rejoin/
  multiplayer/dedicated/performance NOTRUN; noproductclosure/counteradvance/game/push inferred.

- **Oct9 acceptance:** USER explicitly accepts ADR017, clearing only namedarchitecture/USERgate.
  ENG098 READY in frozen32production/12testpath contract; platform/projectile/typedports/effects/
  sync/lifecycle stillnotimplemented/independentlyverified. QA099 BLOCKED SOURCE; nativeNetty/
  S35/Anvil/tickets/multiplayer/dedicated/performance NOTRUN. Not a runtimeclosure orcatalogadvance.

- **Oct9 ARCH097 update:** lostscratch reproduction gap resolved: exacthistorical helper/class/
  map/generatedsource hashes matched andhelper/64-rowmap retained. ReadableJava remainsnot
  directlycompiledproduction; originalpresuper/side/ticket/sourcequirks named. ProposedADR017
  specifies localcontrol andsafety/sync/identity/resource choices, not Accepted. Forceonlymarks
  tickets; explicitadmittedchunkload proposal avoidsmistakingforceforready. USER finaladmission
  andcandidate/independentQA/nativechecks stillpending; noCIWS runtimePASS.
  Existing9soundnamespacefixes separatelyapproved/committed5fa91c6, JSON/9OGGreferences checked;
  cfgstagedD/mcmod retained, originalaudio play NOTRUN.

- **Oct9 scopedre-audit:** ARCH096 evidence complete, source stillBLOCKEDUSER forserver-owned
  damage/explosion/finite ticket/identity/NBT/sync/effect/audio admission. ReadableARCH063scratch
  isno longeravailableforhash/source review; originalJAR/cleanfileunchanged, no newcompile/game.
  CurrentAmmo alreadyaccepted, Seat4/USConly64 active; do notcopyARCH056'soldregistryabsence.
  Userdirtysounds filefixesnamespacesbutisnot anauthorizedsource resourcecommit; nine assets
  matchoriginal. NoCIWSruntimefailureorPASS inferred, exactnextpackages inARCH096.

- **State:** ARCH056/058 bounded evidence complete, no current registered CIWS platform regression.
- **Confirmed:** autonomous original firing does not require Cable/WCS; malformed clean projectile/
  invalid CFR onUpdate, missing effect-side guard, asymmetric yaw spread, empty internal loadedChunks
  tracking and bypassed base ammo-sync init require documented decisions/reconstruction. Original
  dedicated-server preInit throws, not current dedicated incompatibility proof. Audio domain mismatch
  cannot be fixed by folding protected user sounds.json into source commits.
- **Next:** primary/user full weapon contract for original versus safe authority/target/ticket/
  sync/resource behavior before any CIWS source writer. Do not invent a projectile, duplicate
  registration, new fire condition or drop original effects to claim completion. No game failure,
  bullet compile, leak-free ticket or CIWS runtime PASS inferred from this source-only study.

### QA-RISK-006 — Ammo user acceptance is not individually instrumented runtime evidence

- **State:** ENG060c78950a/independent QA061b095fd3 integrated, automatic/static/package PASS and
  USER `通过 继续`2026-10-06 overall productACCEPT, accepted32/50/34stacks. Not a reproduced defect.
- **Observed:** independent JDK8 focused28/28/full46suites248/248, original4ctor/field/directItem
  inheritance/old11 +new3 registry/2 PNG/common-side assertions. No custom use/NBT/fire hooks.
- **Attribution/limits:** primary logs prove3 registry injections/world entry/save/normal exit;
  USER accepts four-part handoff overall, not per-check GUI/31-20-22/hand-drop/inertuse/rejoin/F3T/
  NBT measurements. Independent old manual NOT RUN table remains historical; dedicated world NOT RUN.
- **Owner/next:** primary retains these distinctions; no weapon/Launcher/recipe/Packet safety
  admission/resource change from PASS. ARCH063 is scratch reference recovery only, no sourcewriter.
  Existing warnings remain, no zero-warning claim or rejection of the user's acceptance.

### KI-014 — Original CIWS player power entry and GUI-ID compatibility remain unadmitted

- **Oct9 precision:** existingADS-onlyUYQ21PowerContainer can reachC&D's downstreamWCSbranch;
  its ownconsoleWCSportremainsdisconnected. NormalPowerGraph traversesCD.wcsPort, so noGunpage/
  modeguardrelaxationneeded. CurrenttypedCIWSplatform/bridgecontainer/WCSciwsPorts/whitelist
  missing; arbitrary IPower permission remainsforbidden. Exact newtarget/ports/Sync admission
  needsUSER, not automaticallyclearedbyADR011/015/016. Detailedsource andJDK8 mapARCH096.

- **Current disposition2026-10-07:** USER QA071 `通过` accepts integrated64ccc40/e23e315
  ADS/loaded-radar Power slice overall, accepted33/50/35. This does not resolve original CIWS
  player-power/business admission or prove WCS-only Power. These remaining gates stay open.
  Historical pre-admission evidence below is not current absence of the now registered Control.
- **Admission update2026-10-07:** USER accepts ADR011's ADS/loaded-radar Power slice, ENG068 starts;
  CIWS/WCS-only genericPower remains gated. New live runtime outcome is not yet verified.
- **State:** ARCH064 confirmed route; USER `1` selects original-control-first2026-10-06. Exact new
  surfaces remain unadmitted, not a new current CIWS regression.
- **Evidence:** originalBlock activation loads/displays ammo, not power. UYQ21PowerGui enumerates
  C&D NORMAL reachable IPowerControlledByUser graph then sendsPower69. CurrentGUI factories only
  UYK43/44, no originalUYQ21/CIWS power entry. OriginalPower numericID9; currentPower8/currentUYK439.
- **Next:** ARCH065/066 evidence complete, Proposed ADR011 awaits USER; first recommended route
  is ADS-only limited original Missile header→Power, client/server-loaded radar targets only.
  Original WCS-only auto-Gun generic Power link is not proven. No local-switch exception, GUI-ID reset, broad
  distance relaxation or invented button in implementation. CIWS entity/authority/sync/ticket/audio
  gates still apply. Protected sounds.json cannot be folded into source commits as a hidden fix.
- **Source progress:** ARCH063 makes original bullet onUpdate readable in scratch, not compiled
  wholeclass or game-equivalence proof. Original unsafe behaviors preserved in reference; no source
  code/policy guard/cleanup was silently added. Currentaccepted32/50/34stacks unchanged.

### KI-015 — UYQ21 seat and power-type compatibility require explicit admission

- **Current disposition2026-10-07:** admitted adaptations at64ccc40, independent71/281 PASS and
  USER QA071 overall acceptance close the bounded seat/type integration finding. Startup/world/
  save/normalshutdown logged, not individually instrumented seat/GUI proof. Multiplayer/two-rider/
  late-arrival/dedicated/performance remain NOT RUN. Historical pre-admission findings follow.
- **Admission update2026-10-07:** exact ADR011 adaptations accepted, ENG068 implementation active,
  independent QA069 pending source. Evidence gap is not closed by approval or a new live-seat PASS.
- **State:** source/current-gap evidence, not a regression in a registered UYQ21 (none exists yet).
- **Evidence:** original EntitySeat repeats `blockX` writes and has empty read; activation fallback
  may create a seat before positioning/spawning. Original68 lacks delayed association handling.
  Current state-only `toolStruct.IPower` differs from network's category/name-bearing power.IPower;
  original UYQ21 fails current69 constructor/server/client and71 constructor/reply type paths.
- **Next:** ADR011 proposes transient server-owned seats, bounded delayed68/StartTracking sync,
  and a narrow exact-UYQ21 state adapter without invented category or broad interface refactor.
  New registry/save/lifecycle/security/presentation remains BLOCKED USER. No live seat/UI PASS.

### KI-016 — New UYQ mode-reset dirty notification lost at current phase barrier

- **Repair update:** source64ccc40 integrated; device-only one-shot notice and independent two-way
  singleton-phase fixture PASS at281. Scoped source/automatic finding resolved; USER QA071 accepts
  overall cable reconnect handoff, not separate instrumented two-way mode transition proof.
  No common Tick/phase change. Initial failed fixture retained in ENG068 provenance.
- **State:** confirmed in unintegrated ENG068 candidate2026-10-07, not an accepted-device regression.
- **Evidence:** actual TickEventManager.serverParts fixture loses Gun peer, resets mode/null and
  enables ADS during business phase; outer update clears dirty, next Tiletick/cycle never connects
  available ADS without another edit. Reverse case also requires verification before acceptance.
- **Ruling:** existing accepted reconnect contract permits only a UYQ-private one-shot next installed
  server tick dirty notice. No shared Tick/phase/packet/save change. Author repairs within scope,
  then independent QA069 repeats; no product/game PASS from the fixture alone.

### KI-017 — Original UYK communication and selector fidelity differences

- **State:** scoped source FIXED/AUTOMATED PASS92ceec9/ac2d73c81/289 + USER QA077 ACCEPT.
  Broader CD/LINK/ACTS/status/business gaps remain open, not closed by selector/source tests.
- **Communication:** original SurfaceRadar.cdPort Gray at bytecode29, inherited Gray+White Tile
  info; current accepted White master/White-only info. Restoring both may disconnect old White-
  only relay layouts; no measured save failure or automatic Cable metadata migration authorized.
- **GUI:** current248×210 minimal modes differ from original400×220/widgets/pushed/deselect→None.
  SPY child is metadata BitSet, not count. Existing added direct Power button lacks original GUI
  evidence, but removal changes accepted interaction and requires named product choice.
- **Limits:**22-mode matrix is not22 business runtimes. Full CD status/freshness/getters, LINK
  actions and ACTS WCS data incomplete. Existing100/76 does not distinguish unknown from false.
  No unsafe original client mutation/fake status/code/build/test/game admitted this phase.
- **CD observation update:** USER acceptsADR013; ENG080ef07d48/QA081084aca5 integrated,65/305
  automatic PASS. NORMALlocalUnknown/LastObserved marker/reset/one100 read nowimplemented,
  notfresh/correlated/current-generation guarantee. Native/user acceptance pending.
- **Next:** authorized radar-only clienthandoff, thenqualifiedCDSPY69/71/otherdata contracts;
  SPG/USC/VLS/gun unadmitted. No full native/multiplayer/status freshness proof claimed.

### KI-018 — C&D powered-SPY needs receipt qualification and honest graph limits

- **USER acceptance update:** QA085 `通过`2026-10-08 accepts boundedpoweredSPY viewoverall;
  scopedfindingclosed with52f31b1/independent319 andloggedcliententry/save/normalexit. Broader
  graphcompleteness/nonce/freshcorrelation/farread limitations remain; no measuredper-check/
  transport/Anvil/S35/dedicated/performance proof or extra sourceauthority fromproductPASS.
- **Current scopedsource disposition:** final52f31b1/independentQA084-R1 09c8798 integrated,
  qualifiedNORMAL69 marker/reset/originalpowergate/loadedview/one-nearby71 nowimplemented;
  independent67/319 PASS. Initial6c3349c callbackordercontract failure (318green) wasrejected,
  fixedbyauthorintwo paths and independentlyrepeated; not a reproduced acceptedgame regression.
  NativeGUI/actualtransport/world/rejoin/textfit/manual product gate remainpending. Original
  fullgraph/freshnonce/farread limitations remain, no strongerstatus promise ornewAPI/policy.
- **Admission update2026-10-08:** USER `继续` accepts named ADR014 after scope handoff;
  exact ENG083 source then independent QA084 admitted, not new runtime/product PASS.
- **State:** ARCH082 source/contract audit2026-10-08; ProposedADR014 BLOCKED USER, not a
  reproduced current gameplay defect or rejection of prior USER `验收完毕` feedback.
- **Confirmed:** originalCD returns emptyBitSet for unpowered/missingterminal, otherwise facing
  set; currentclientpower defaultfalse/no69 receipt cannotprove OFF. Ordinary71 requires8-block
  targetreach; CD GUI doesnotgrant ADR011's authenticatedUYQ remote session.96 unresolved/null
  clientports cannot distinguish server-empty from unloaded/initial data or full/fresh topology.
- **Proposal:** exactSPY-owned transient69 receipt/reset/loadedidentity qualification and one
  nearby71 entry evaluation; originalwhiteCD line with last-received power/loadedprojection.
  Missing/unavailable staysUnknown, receivedfalse maygate{}, truewithnoqualifiedpeer notempty.
  Never directlyreuse ungatedSPY-mode helper or copy staleTilemetadata over acceptedlive fix.
- **Limits:** nonce-free69/71 and96 donotprove currentwindow/Tilegeneration/simultaneous sample;
  powerage isapplicationage. No common96/policy/radius/lifecycle/NBT/registry change admitted.
  NativeGUI/world/reset/realtransport/multiplayer/dedicated/performance NOT RUN thisaudit.
- **Owner/next:** primarypresentsADR014 exact scope, conditionalENG083/QA084 remainBLOCKED.
  USERfeedback for080/081 retained separately from unchangedoldrunner0ef09f9/log; testedidentity
  unverified, no fabricated newrun. Originalsource/notes/JDK8 mapping inARCH082;305 inherited only.

### KI-019 — USC/LINK route and original state/UI semantics need admission

- **USER disposition2026-10-08:** overall `验收通过 继续还原` closes ENG-089/QA-090 local
  product handoff at7dfa8ed/6a79772. New candidate was not launched by this chat; aggregate
  feedback is not per-check/native/normal-init single-register/global-phase instrumentation or
  exact user-runtime identity proof. Existing NOT RUN limits and initial rejected report retained.
  Link11 wireless channel/track ownership remains excluded pending new audited admission.

- **Current scoped disposition:** ADR-015 implemented at7dfa8ed, final distinctQA6a79772
  independent108/341 PASS and locally integrated. Source-layout defect fixed with two-file author
  R2, actual shared glyph/wrap regression; initial5266a596/340-green rejection preserved.
  This closes the scoped source/automatic finding, not user product/native gates. Normal DataLINK
  Forge init/global publish and native GUI/GL/Netty/Anvil/rejoin/dedicated/performance NOT RUN.
  ENG-089/QA-090 pending user; wireless/runtime compatibility limits remain, no false full readiness.

- **QA candidate finding:** independent QA-090 on4b19536 (107/340 green) rejects criterion6.
  A valid Long.MAX radar age is209px in bundled Unicode font, wraps at200px from y130 to140
  and collides with added SPY support at140. Static source/glyph proof, not a native visual run.
  Author two-file R2 moves only support annotations and adds long-age regression; fresh independent
  repeat required. Original state rows/assets/protocol remain protected; initial report5266a596 retained.

- **Admission update:** USER `同意`, 2026-10-08, accepts named ADR-015; ENG-089 is READY under
  its frozen contract, QA-090 awaits source. The architecture gate is cleared only for that local
  route; no implementation/test/native result yet. Historical audit findings below remain evidence.

- **State:** source/evidence finding, ARCH086087088 COMPLETE2026-10-08, ProposedADR015
  BLOCKED USER; not a reproducedfailure in an acceptedUSC (none registered).
- **Currentgap:** emptyunregisteredUSC/noPower, DataLINK11 noinstalledcontainer/capability,
  LINKsecondrelaySlave missing, noqualifiedCDUSC consumer. CurrentUYQ whitelistradars only.
- **Originalfacts:** staticmetadata-facingusc_42/wgb modelneveruseslocalyaw/pitch; base9f/true
  versusmissingNBT0/false, Rotate2read assignsangPitchtwice/angYawunchanged; tick64sync needs
  bothaxisdeltas. C&D Enabled/Disable captionconstructedonce, visibilityupdates separately.
  These actualbehaviors areconfirmed, intentofquirks notassumed. No silentfix/spin introduced.
- **Proposal:** realUSClocalconnectedpower/status first, fullwireless80–83 deferred; newasm:
  USC-42/TileUSC42/state5keys/64CLIENT/finite96LINKslot/whitelist/oneparentlife/Unknown/privateview
  anddynamicobservedcaptionexception requireUSER. Oldknownone-slotLINK parsercouldmisreadnew
  extraslave; matchingnewbuildsonly, no guessedhandshakedisconnect or mixed-build compatibility.
- **Owner/next:** primary obtainsADR015 decision then freezesENG089/QA090; no source/game/build
  thisaudit, inherited319 notnewproof. Native/internalwireless/rotation/GUI/transport/perf NOTRUN.

### KI-020 — Link11 channel/wire/track ownership is not admitted by local USC acceptance

- **USER disposition2026-10-08:** overall `通过验收` closes ENG094/QA095-R1 radio-only product
  handoff. Independent132/375/source9f3315f/scopedlimits retained; no new per-check transport/
  performance/runner identity evidence. Fullweapons/PPI/recording/ACTS/crossdimension remain excluded.

- **Current scoped resolution2026-10-08:** AcceptedADR016 implemented at9f3315f; independent
  QA095-R1 finalfba459b passesall8source/automaticrows,23/132 focused/71/375full. Integrated
  locallyfbf862b; initialcriterion7 shape rejection65bba7f andartifact retained. This closes only
  scoped source/automatic controlshape/communication findings. Native/user runtime stillpending,
  no PPI/recording/ACTS/crossdimension/weapons/mixed-build/nativeNetty/Anvil/dedicated/performance
  qualification or catalogadvance. Originalside/provenance/compatibility limitsremain explicit.

- **Independent candidate finding2026-10-08:** QA095 rejects684adc criterion7 despite23/128/
  71/371 green. Original action60px/Enter40px and NGUiButton keypad shape were widened/restyled
  without a host need. Original no±C is40px at(20,60), confirmed originalJDK8false-branch bytecode;
  initial report wording corrected65bba7f whilefailedcandidate/artifact retained. Same-scope
  three-file ENG094-R1 repair ACTIVE thennewindependentrepeat; no mainproduction integration,
  native acceptance, catalog advance or remote operation. Fullreport WP-M2-QA-095.md.

- **Admission2026-10-08:** USER `同意` accepts separate ADR-016, clearing only ENG-094's frozen
  radio-only protocol/authority/lifecycle/access bounds and source paths. QA-095 awaits source.
  This is not a new implementation/native result or automatic wireless acceptance; prior findings retained.

- **State:** original/current source findings, ARCH-091/092/093 COMPLETE, Proposed ADR-016
  BLOCKED USER; not a reproduced failure in an accepted wireless feature (none admitted).
- **Evidence:** original80 Open0/Join1/Single2 differs from current enum/NBT0/1/2 meaning;
  generic LINK window cannot authorize an addressed CD; global overwrite/duplicate/waiting/
  access lifetime can leave crossWorld/ghost references. Original Open aggregate differs from
  current local radar gate; existing autoWCS/launch items can retain old track refs after swap.
- **Proposal:** explicit originalwire adapter/currentNBT preserved, sameWorld public bounded
  quiescent radio-only pool, exact access subscription/retirement and dedicated server capability.
  Original unsafe behavior changes require user decision; no eager fixes/new packet activation.
- **Limits/owner:** primary presents ADR-016, conditional ENG-094/QA-095 blocked; no new341/
  native/Netty/Anvil/dedicated/performance/recording/PPI proof, source/assets/worlds untouched.

## Build-environment constraints

### KI-ENV-001 — JDK 25 is incompatible with this Kotlin compiler

Kotlin 1.7.0 may fail while parsing Java version `25.0.3`. Build with JDK 8. This is an environment
constraint, not a production-code regression.

### KI-ENV-002 — Legacy Forge warning noise

Kotlin multi-release JAR scanning and Forge version-check JSON warnings are documented in
`BUILD_STATUS.md`. Escalate only when startup does not reach successful Mod load or a new error appears.

## Reporting rule

Add an issue only with reproduction/evidence, affected scope, severity, and owner/next action. Remove
or close it when the accepting QA package records evidence in `COMPLETED.md`.
