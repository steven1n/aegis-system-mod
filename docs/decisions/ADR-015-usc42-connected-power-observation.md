# ADR-015 — 先还原 USC-42 的本地连接、电源与状态观察

- **Status:** Accepted — 用户于 2026-10-08 回复「同意」，批准上一条完整 ADR-015 范围
- **Date:** 2026-10-08
- **Owners:** 用户最终裁决；主负责人负责架构与集成
- **Packages:** ARCH-086、ARCH-087（原版审计），ARCH-088（方案）；ENG-089（实现）、QA-090（独立验证）

## 背景

原版实际路线为 USC-42 White → UYK44 DataLINK11 → Gray UYK43 LINK → Gray C&D；
现有 UYQ21 → ADS → C&D NORMAL 图可以承担经授权的电源控制，但当前白名单只包括雷达。
USC-42 目前是未注册的空 Tile，DataLINK11 的端口容器和 LINK 的第二个从端口也未接入。
模型资产存在不等于业务已经还原。

ARCH-086/087 的源码、精读文档和主负责人 JDK 8 字节码复核证明了这些路径。
ADR-007 不允许把 Tier C 设备做成展示空壳；ADR-011 的电源许可及 ADR-013/014 的观察范围
均未包含 USC-42。本方案涉及新的注册、存档状态、同步消息、端口记录及控制目标资格，
必须先获得用户批准。

## 建议批准的范围

先交付一个最小完整的**本地连接／电源／状态闭环**：

- 可放置的原版 USC-42：真实世界模型、原版平面图标、原版设备局部状态。
- 完整 USC-42 → DataLINK11 → LINK → C&D 实体与逻辑接线。
- 已有就座 UYQ21/ADS/C&D 路径上的 USC-42 ON/OFF 控制。
- C&D 与 LINK 的只读本地连接及已收到的电源状态展示。

本批不开放无线 Open/Join/Close/Defect、频道管理、远程目标共享、训练／录制／提示系统或武器链。
这是对 ARCH-042 较完整 Link11 建议的明确分阶段选择，不是将 USC-42 降格为装饰设备。

## 需要批准的具体架构决定

### 1. 注册、放置与模型

采用原版名字 `asm:USC-42`／`TileUSC42`，原版 rock 材质、`asm:usc_42` 图标、单位碰撞与掉落。
四向放置沿用源码算法：metadata flag 2 → 一次父类延迟 10 / priority 0 更新 → dirty 通知。
仅渲染包围盒为 (-.5, 0, -.5) → (1.5, 2, 1.5)，不能拿它替代碰撞箱。

使用现有 usc_42.mqo / wgb.png，按 metadata 朝向渲染整个模型。
原版模型不读取 yaw、pitch 或 power：不新增可见旋转、发光或 3D 物品模型。
现有 preInit 注册与 client init 绑定阶段不变。

### 2. 设备局部状态与原版数值行为

在 USC-42 内部组合 `USC42RotationState`，不迁移公共 RotateModelTile2，不改 OPS-28/SPS-49。
恢复原版五个 NBT 键：power(Boolean)、tangYaw/tangPitch(Double)、angleSPD(Float)、
rotateONOFF(Boolean)。新实例的角度／目标为 0、power 为 false、angleSPD 为 9f、
rotateONOFF 为 true；缺失 NBT 时则为 0／0／0f／false／power false。

**保留字节码已确认的原版 NBT 怪异行为**：先令 angPitch = tangYaw，再令 angPitch = tangPitch，
不赋值 angYaw。新加载实例 angYaw 保持 0；已有实例重读时保留其旧值。
保留 tick 同步要求 pitch、yaw 两轴变化均非零的 AND 条件，以及 setTYP 自己的同步。
行为已确认，原作者意图仍不确定；纠正它们需要另一个明确决定。
不新增角度控制 GUI、角度生产者或可见动画。

### 3. Packet 64 的限定恢复

仅为精确 USC-42 类型启用原版 CLIENT 方向 64：Tile header + pitch Double + yaw Double，
NORMAL 29 字节／ACTS 41 字节 framing。保留原版服务器发送调用及加载玩家接收者。

客户端按现有主线程、已加载 Tile、世界及对象身份规则应用；拒绝非有限数值、尾随数据、
错误设备类型、未加载或失效目标。ACTS 可解码但不应用训练状态。
不启用 SERVER 方向、C2S 角度控制、Packet 70 或其他尚未还原的 Rotate2 设备。
69/71 的字节、方向、接收群体与现有边界不变；普通 71 仍为 8 格范围。
不恢复原版 71 的冗余 CLIENT 注册。

### 4. 端口形状、生命周期与 Packet 96 兼容性

USC-42 为一个 White master；DataLINK11 为 Gray master + USC slave，Tile 保留原版
Gray + White 能力；LINK 从端口顺序为 cdSlave、uyk44Slave。C&D 现有容器与顺序不变。

现有父类延迟初始化独占 Cable 注册／注销；USC 原版显式 validate、设备局部 dirty、
断线、失效、chunk 退出、NBT 重读及观察标记清理的准确次序，在批准后的冻结合同中列明。
不能重复注册，也不改公共阶段、事件总线或 codec。

Packet 96 ID/framing/公共 codec 不变，但已识别 LINK 的有限记录形状从一个从端口变成两个。
静态检查表明，旧的一槽解析器可能把第二个端口标签当成外层 record tag；
这不是已复现的运行时握手故障，Forge 的注册检查也可能更早拒绝。
本批只支持配套的新客户端／服务器构建；现有 protocol/version 不证明精确构建协商。
不借机改握手，也不承诺新旧混用。降级前须由玩家移除已放 USC 及其物品栈；
不自动导入原版存档、迁移／删除世界、建立命名空间别名或增加图／receipt 存档键。

### 5. 电源控制与客户端观察

NormalPowerGraph 白名单只新增精确 USC-42，继续保留就座、本地控制台、ADS/C&D/目标世界、
已加载对象、捕获的身份、编辑权限及再次校验。边界仍为 512 nodes / 2048 edges / 128 targets，
每 5 ticks 一次修改／8 次读取。不能改成通用 IPower 许可、ACTS 权限或方块点击开关。

USC 内部保存瞬态 NORMAL 69 最后收到值及客户端应用 tick；初始为 Unknown。
直接 setter、NBT、失效、chunk 退出及对象替换清理资格。
成功流程必须是 setter → dirty/block-update → record，保留 52f31b1 的通知顺序修复；
ACTS、时钟失败或通知失败不得产生合格观察。

USC 的 PowerGUI 行在收到合格状态前显示 Unknown、禁用控制；
旧雷达行、控件与读取频率不变。C&D/LINK 使用 GUI 私有或模块内部的已加载端口投影，
未加载／不完整图只能表示 Unknown/unavailable，不能宣称服务器确认断线。
每次进入页面及加载中的 USC 身份只发一次普通近距离 71，不新增轮询、重试或定时器；
已有 UYQ 有界读取保持原样。不新增公共 C&D getter；新增的只读 LINK 端口及 USC
内部状态接口必须在冻结合同中明确审查。

### 6. 明确的展示适配例外

原版 C&D Enabled/Disable 文本只在页面构造时生成一次，会变旧。本方案改用合格的
last-received ON/OFF、应用年龄及 loaded-only 说明，不将默认 false 冒充已确认断电。

在可用位置保留原版白色 USC 前缀与 child(0,20) 锚点；保留 SPY 行 (170,40)、
雷达警告 (170,90)，只移动新增支持说明并在已有 child 内换行。
LINK 页面仅展示本地状态及范围说明，不开放尚未支持的无线操作。

无 nonce／服务器采样时间／完整图证明：不宣称状态实时、拓扑完整或电源与拓扑同次采样。
替换后首次解析到的旧回复仍可能只是 LastReceived。
不重写 C&D NetMode、NetChannelNum、现有 Link11 maps／存档字段，不强制载入为 Single，
也不局部移植 USC 断电频道退出行为来伪装完整无线服务。

## 备选与后续

完整无线 Link11 需要单独审查 80–83、主线程、GUI 权限、频道／成员／目标所有权、
距离、全局清理和存档恢复，不能搭载到本批。
拒绝仅注册 renderer、假 Disable／Disconnected 或静默修复原版 NBT／tick 同步。

## 验证与交付门槛

批准后才冻结 ARCH-088 中最多 16 个生产／14 个测试路径，使用独立实现 worktree，
再由只读独立 QA-090 验证；本方案本身不派发生产任务。

要求 JDK 8 focused + clean test assemble，实际 XML 总数、任务／退出码、产物哈希、
源码／字节码映射、端口图、旧记录形状、资源、common-side、权限与生命周期证据。
现有 319 项仅为继承的基线，不算本批验证。

原生物品栏／图标／模型／朝向／碰撞／掉落、White/Gray/Black 实际接线、UYQ 开关、
C&D/LINK Unknown／已收到状态、近远距离、重开、卸载／替换／模式切换／保存重进、
F3+T 及雷达/SPY/旋转回归须另外验收。
真实 Netty、Anvil、多玩家、专用服务器和性能未测时保持 NOT RUN。
本轮不启动游戏／服务器、不处理 EULA／世界、不推送。

当前仍为 33/50 目录逻辑条目、35 物品栈、18 TESR；本批实现并用户通过后才可能成为
34/50、36、19，且不代表完整无线或武器业务。

## 证据与安全

详细原版方法／精读文档／现状映射见 ARCH-086/087/088。
原版 ASM.jar SHA256：
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`。
JDK 8 已复核构造、初始化、Rotate NBT/tick、CDElement、端口及回调；未执行新的 Mod 构建。

用户 cfg 暂存删除、sounds.json、mcmod.info 不覆盖、不混入提交。
历史 dirty/unmerged worktree 保留；ASM-Recovere 只读，decompile_clean 不改，
不替换 ESSM/SRBOC 缺失图标。

## 接受记录

2026-10-08 用户在本 ADR 的命名范围、重大兼容面及 ENG-089 → 独立 QA 提案之后回复「同意」。
只批准上述本地闭环及明确的必要适配，不包括无线服务、其他设备、游戏启动或远程推送。
冻结实现合同为 `docs/reports/architecture/WP-M2-ENG-089-contract.md`。
批准不是源码、构建或产品验收；当前 33/50、35 栈、18 TESR 的用户已验收基线不变。
