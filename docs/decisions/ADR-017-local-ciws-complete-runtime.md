# ADR-017 — 本地 CIWS 完整业务与必要安全适配

- **Status:** Accepted — USER于2026-10-09明确回复「我接受adr017」。
- **Date:** 2026-10-09
- **Owners:** 用户裁决产品／重大架构；主负责人冻结合同、源码整合和验收。
- **Affected work packages:** ARCH-097 → ENG-098 → 独立 QA-099；声音资源授权单独记录。
- **Authority:** 前次USER「要 继续」只批准合同准备；本次「我接受adr017」接受本文件命名范围。

## Context

ARCH-096 证明现有 ADS-only UYQ21 Power 窗口能遍历下游 C&D/WCS 分支；不必加 Gun 页，
也不必放宽 console 自身 WCS 断开条件。但当前 CIWS 模式没有完整平台／弹丸业务。
ARCH-097-A 已精确复现原版炮弹机械恢复：43 indexed／64 physical callsites、15 methods／
8 fields；保留可重现 helper/map。可读 Java 不是可直接编译的生产源码或游戏运行证明。

本次准入一个完整本地Single CIWS，而不是创造栏展示壳。以下为用户接受的决定；
预算、异常路径、恢复和同步是明确的必要适配，不冒充原版常量／行为／性能测量。

## Accepted decision

### 1. 真实本地控制与原版自主行为

路线为就座 UYQ21（ADS-only Missile）→ADS→C&D→WCS→UYK44 CIWS→CIWS。
补齐 WCS infinity CIWS receiver、bridge Gray master／typed CIWS slave、平台 White master
及实际 portContainer。96 只增加该有限端口记录内容，不改公共 codec 或握手。
Exact CIWS 加入既有 Power 目标白名单；原有 512 nodes／2048 edges／128 targets、
座位／World／窗口／edit／captured identity／互惠连接／rate／普通 8 格读取守卫不放宽。
接入 WCS 的 C&D 按 ADR-016 退出无线；本批不允许无线共享武器目标。

保留原版本地 loaded-entity 筛选／风险／离散 intercept：power 且≥3 发、speed55、
intercept27、pitch−25..85、metadata-relative yaw±150、refresh5。**不增加敌对专用 IFF、
断线自动停火或 aim-ready 门控**；中立／友方可攻击实体并非统一排除。接线用于控制，
不是通电后持续射击的条件。右键只装弹／报告，不增加平台本地开关。
复用既有 Bullet_CIWS：每 Item50 发、1550 上限、原版不足整 Item 的 ceil 消耗。

正常射击顺序必须是 spawn1→firstUpdate(3)→spawn2→firstUpdate(2)→spawn3→firstUpdate(1)
→减3→Gun67，不是先 spawn 三颗再执行更新。pitch−.0015／yaw−.015 非对称扰动不改。
炮弹原版 swept block／最近实体命中、随机速度伤害、impact .25 smoking 爆炸保留；
age 到期没有爆炸。粒子为原版 1×4+20×5，四个必要类型不替换成空特效。

### 2. 永久身份、存档与源码所有权

拟注册 `asm:CIWS_Block1B`、Tile id `TileCIWSBlock1B`、Entity `BulletCIWS`／mod-local id1；
Seat id4／既有 ammo 身份不变。保留原 tracking 配置30,000,000、frequency1、velocitytrue；
不是实际无限距离或性能 PASS，须独立检查 Forge 的有效范围及专用服加载。
本批只支持匹配的新客户端／服务器，不承诺原 Mod／旧构建混用或自动迁移原世界。

Tile 保留六个原版 key：StackSize／power／tangYaw／tangPitch／angleSPD／rotateONOFF；
Entity 保留 power-only 原写读，无新 shooter／age／limit／version／迁移 key。
fresh speed5.75 与缺 NBT 得0不同；OFF 赋值也可能启用旋转；原 yaw-load／AND-sync 细节
须按原字节码保留，不在搬运中“修正”。非法非有限运动状态不能参与世界查询；失败关闭
并记录诊断，不静默重写坏存档或将未知客户端状态当 OFF。

提议把原 TileAutoWeapon、RotateModelTile2、EntityRadar.autoWeaponRadar/Internal 的
**CIWS 必要方法原样语义移植到设备局部 owners**，只做命名／类型／当前生命周期适配。
不改 shared TileAutoWeapon stub／EntityRadar／RotateModelTileBase、USC／OPS28／SPS49；
局部实现不代表共享武器基类已经完整恢复。不是授权另写通用炮弹／索敌框架。

### 3. 服务端权威、同步和原版 wire

库存、弹药、发射、damage／explosion 仅服务器；客户端仅收到状态和展示。
原 NBT read 的全局广播改为安装后服务器线程按观察者发送，不在构造／解析时操作网络。
初始／晚到观察者建议通过本设备 S35 description snapshot，使用上述既有六 key；
onDataPacket 只在拥有客户端线程验证 current World、加载、坐标及 exact installed Tile 后
应用。这是明确的新增初始同步适配，不是原版已证明的 late-viewer 保障。具体 Forge dispatch
与描述包入口必须经 ARCH-097-B 证据／独立 QA 核对；不得把单元 seam 当真实 S35 验收。

| ID | 准入方向／正文 | 约束 |
| --- | --- | --- |
| 64 | CLIENT；Tile header + pitch/yaw Double；29/41 bytes | 仅新增 exact CIWS 类型，USC 原行为不回归 |
| 67 | CLIENT；仅 Tile header；13/25 bytes | exact CIWS 原版 fire 展示，不授权客户端发射 |
| 75 | CLIENT；header + round Int；17/29 bytes | 合格0..1550，变更同步；初始补偿不伪造构造默认值 |
| 70 | CLIENT ONLY；header + Boolean；14/26 bytes | 只 CIWS 必要旋转，**不启用 SERVER70** |
| 3 | CLIENT；原版 gzip(x/y/z Int + modified UTF sound) | wire只接受原aegissystemmod:ciws_start／ciws_launch／ciws_stop；有界解压与字符串、当前World/client thread |
| 69／71 | 原方向／bytes／普通读取权限不变 | exact CIWS 目标、合格 Power receipt；Unknown/reset/旧USC和SPY顺序保持 |

ACTS header 长度在 codec fixture 中保留，但本 CIWS NORMAL 应用拒绝 ACTS。
不新增自定义 request／nonce／拒绝原因字段，不泛化旧 packet handler 到全部武器。
Power 页面只有本实例合格服务器 receipt／snapshot 才显示 ON/OFF 并允许 toggle；对象／
线路／模式／World 更换和卸载清空资格。收到值不承诺 freshness 或某次请求关联。
Packet3 建议 compressed cap1024、inflated cap256、UTF cap64 bytes，严格三事件 allowlist、
拒绝截断／尾随与错误方向；保留正常原 gzip／字段顺序／事件字符串／500格server audience。
仅在客户端展示边界把这三个固定原wire事件映射为当前`asm:ciws_*`资源事件；不接受任意
sound字符串或替换wire域名。这是明确的当前资源域兼容适配，依赖独立声音资源批准。

### 4. 有限区块能力和失败关闭（明确偏离原版缺陷）

保留原版 ENTITY ticket 能力，但只在 server、炮口／World／位置确定后申请和绑定。
不照搬4000、不在未定位 Entity.init 中 force 原点、不靠 World rayTrace 隐式加载。
索敌 LOS／风险射线只查询已加载路径，遇未加载路径放弃该候选，不为全场索敌强制加载。
炮弹每步在任何 ray／entity-query／move／water／impact 前，计算完整 query/sweep/effect
所需 chunk 集合；取得配额、bind、显式 force 后，只对这个集合调用服务器
ChunkProviderServer.loadChunk并确认加载，才执行原查询。Forge force自身不加载；
这里的有界同步加载是明确的兼容／安全选择，不是隐藏在rayTrace中加载。
未覆盖footprint先停止并复核；不增加两tick等待／后台线程／新持久化状态。
impact前还要把实际Explosion候选实体boundingBox到命中点的density射线路径计入预算，
大型原版实体也不能假定半径≤2；超限先退役，不调用伤害／爆炸造成隐式加载。
25是硬上限，不是任意实体／外部Explosion事件扩大后的完整路径都天然≤25的保证。

| Accepted application upper bound | 值 |
| --- | --- |
| 每弹 ticket / forced chunks | 1 / 最多25 |
| 每 World live tickets / ticket-chunk pairs | 128 / 512 |
| 整个服务器 live tickets / ticket-chunk pairs | 256 / 1024 |

pairs 按每张 ticket 的每个 chunk 计数，即使坐标相同也各计一份；不是坐标 union。
有效上限取应用预算与 Forge quota/depth 的较小值，不修改用户 Forge 配置。
预检整个下一集合并预留replacement容量，保留交集／当前实体chunk，先unforce旧独有项，
再force／explicit load新独有项；全体确认就绪前不查询／移动。不同时force旧新全集而
暗超ticket depth。失败／超限退役并清理，不ticket-free
降级或隐式拉块。外部mod生成／事件回调可能访问其他区块；这些预算限制本Mod持有的
ticket-chunk pairs，不保证任意外部mod全局无额外加载，原生运行／卡顿仍未测试。
正常death／异常且Forge World票据表仍有效时幂等release，清除ticket／World／shooter引用。
WorldEvent.Unload选择LOWEST：Forge HIGHEST先清World表之后只做本mod本地退役／计数／
引用清理，**不再调用unforceChunk或releaseTicket**；不能猜同优先级注册次序。
serverStopped也只清本地残留，不访问已撤销World表。保存时仍可能写出当时在途票据；
下一次加载按下述exact CIWS callback丢弃，不声称本轮已观察save/stop的原生次序。
预算是已接受的安全限额，不是负载容量保证；高并发可能安全抑制射击，必须如实诊断。

拟将原power-only NBT炮弹视为瞬态：重进不恢复旧炮弹射击、不重新伤害。
OrderedLoadingCallback只从返回列表排除本Mod exact CIWS ENTITY tickets，本地标死恢复弹
并清引用；回调此时尚未插入票据表，不调用unforce/release或请求新票据／查询World。
无爆炸／新save key，不处理别的设备票据。Forge为识别恢复实体先加载保存chunk的IO
不是本策略可阻止或回滚的；承诺的是不恢复该弹的业务副作用。
申请失败／整组三弹容量不足，在任何射击／伤害／弹药／声音／展示副作用前取消齐射。
已发生的force事件／显式加载IO或地形生成不能回滚，不宣称“任何外部副作用都没有”。
预先取得三弹预算后保留原正常 interleaved 顺序；意外 spawn 失败或 firstUpdate 异常
发生于已有真实命中之后，不能伪称可回滚：按成功 spawn 数收费、停止剩余、释放未发者，
同步实际弹药；已发者对应一次 fire 展示。firstUpdate 用 finally 恢复 motion 并安全退役
异常弹。此异常路径是已接受的行为适配；不得免费已发弹或自动重复副作用。

### 5. 展示和声音资源独立准入

世界平台／炮弹用现有真实 MQO／贴图；模型固定件、yaw、1.5958 pitch pivot、gunAng 按原版。
不得再次整体 metadata 旋转。物品／手持／掉落平台保持原平面 ciws_block1b 图标。
沿用当前模型缓存／F3T释放；所有 GL／粒子／音频 client-only，common 不能引用客户端类。
DarkSmoke需要原fire0..3图标管理器与既有RegisterIconsEvent hook，不能漏掉后用假粒子
代替；四PNG本次与原JAR逐文件cmp0，客户端首次图集／F3T订阅与GL状态须单独验收。

USER已明确允许现有sounds.json九行音频域修正单独提交，完成于`5fa91c6`。
JSON九事件及九个OGG引用核对通过，文件字节未另改；只有声音文件入该提交，cfg暂存
删除及mcmod仍排除。它消除资源域阻碍，不授权CIWS源实现，也不证明原生音效PASS。

## Alternatives considered

- 只加 CIWS 模型／创造栏：无业务，违反 ADR-007，不采用。
- 原 ticket 无上限／原 damage 客户端执行：复制已证明危险，不建议。
- 完全 loaded-only 炮弹：更简单但取消原区块能力；不是本推荐方案。
- 自动停火／敌对限定／本地开关／无线武器：改变产品行为，留待独立请求。
- 重写 shared radar／rotation／武器基础库：扩大已接受模块风险，本批不采用。

## Consequences, compatibility and rollout

本ADR已接受；按冻结唯一作者合同进入ENG098独立worktree实现、
独立 QA099。ARCH097 精读／字节码与最终方法映射仍是每个行为的依据；不得因 ADR 批准
绕过发现的新证据缺口。JDK8 focused + clean test assemble，计数/hash/exit/side／scope
证据分别记录；原生 Netty／S35／Anvil／tickets／GUI／声音／多人／专用服／性能另验。
继承375项是 Link11 基线，不是 CIWS 测试。当前34/50／36 stacks／19 TESR不提前改变。

本决定不授权 push、开游戏／服务器、EULA、存档复制／迁移／删除、自动布线或旧树清理。
用户 cfg 暂存删除／sounds／mcmod不覆盖，不与生产提交混合。Archive/decompile_clean只读。

## Evidence and acceptance record

- [ARCH096](../reports/architecture/WP-M2-ARCH-096-ciws-restoration-admission.md)：完整原版路线、控制与重大 gate。
- [ARCH097-A](../reports/architecture/WP-M2-ARCH-097-A-ciws-source-recovery.md)：精确源恢复和限制。
- [ARCH097-B](../reports/architecture/WP-M2-ARCH-097-B-ciws-lifecycle-sync-contract.md)：Forge生命周期／同步证据。
- [ARCH097](../reports/architecture/WP-M2-ARCH-097-ciws-exact-admission-contract.md)：主负责人裁决提案与后续包。

USER于2026-10-09回复「关闭周额度消耗完毕自动使用重制卡 然后我接受adr017」，接受本地
完整CIWS、原版自主目标/断线/三连发/存档quirks和本文件命名的identity/wire/初始同步/
serverauthority/finitechunk/异常/瞬态restore适配。声音资源单独授权5fa91c6继续有效。
冻结实施范围见[ENG098合同](../reports/architecture/WP-M2-ENG-098-contract.md)，随后独立QA099。
架构准入不是CIWS生产完成/游戏验收；本次没有自动消耗重置卡、重跑测试、启动游戏或推送。
