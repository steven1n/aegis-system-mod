# WP-M2-ARCH-104 — MQO → OBJ 迁移清点与命名待决项

日期：2026-10-09。负责人：当前主负责人（Architecture / Evidence 阶段）。
状态：只读清点完成；正式转换、最终重命名及游戏端替换等待命名/交付范围确认。

## 后续裁决（当前有效，取代下方初始待决项）

USER2026-10-09明确：`UYK_43.obj`、`SPY_1D_V5.obj`；导弹字母版本保留；直接迁移游戏至OBJ。
ARCH104命名/范围阶段完成，ADR018冻结必要适配及 `docs/model-migration/names.json` 全58项映射。
不补0/发明Block；保留特殊变型和独立SPG62 legacy资产。Forge1614 Face字节码证明native
render只用面法线并有.0005UV inset；Wavefront group regex不接受$body，故使用保持原GL列表/
缓存生命周期的局部OBJ读取适配。ResourceLocation1.7.10构造器原样保留resourcePath，已用
JDK8 javap核对；大小写按用户例子、命名空间/贴图不改。原设备算法/视觉合同不扩大。
独立资产与运行时作者在分离worktree，文件所有权不重叠；合并后的冻结源码须独立QA106。
下面为原始清点记录，不代表当前仍等用户答复，也不代表已经转换/测试完成。

## 用户指令与边界

用户要求抛弃 MQO、迁移 OBJ，由负责人转换并重命名；设备命名为
`设备代_数字_数字.obj`，导弹在后面加 `_block数字.obj`。
这是新的模型格式/命名方向，不是创建新设备业务、3D 物品图标、改注册名/存档字段或修复
KI-022 的授权。只以活跃仓库模型为输入；ASM-Recovere 原始模型/decompile_clean 保持只读。
尚不确定第二个数字的含义、无版本设备处理、字母变型、特殊 OBJ 及本批是否切换游戏端。
不编造版本号、不合并外观不同的变型，不覆盖既有 OBJ。

## 当前事实（CONFIRMED，文件/源码只读核对）

- `src/main/resources/assets/asm/models/` 共58模型文件：45 MQO、13 OBJ；没有 MTL 文件。
- 现有生产引用展开 ClearBoard 三变型后，共23个实际 MQO 路径，全部文件存在。
  这不是23个设备，也不是58个完整业务；当前已接受20 TESR及35/50目录覆盖不变。
- `CustomModelLoader.load()` 明确只接受 `.mqo`，缓存具体 `MetasequoiaObject`。
  `DirectionModelParallelLoad.renderModel()` 也依赖该具体类型。单改扩展名不能迁移游戏。
- `MqoParser` 将顶点 `/100f`，按现有规则反向三角化并构建面角法线；MQO 本身有 UV、
  shading/facet 及作者 scale/translation/visible 元数据。转换须核对这些语义，不能让外部
  导出器另烘焙作者变换后再叠加游戏变换。当前静态扫描不是完整模型解析/视觉等价证明。
- OPS28 分组 `obj2`固定/`obj1`旋转；SPS49 `obj1`固定/`obj2,obj3`旋转，外层缩放0.42。
  原版干净源码和当前模型代码对应；当前 partial-tick 平滑旋转不得改变。
- UYK43/44 屏幕、ClearBoard 固定光照、CIWS 固定/yaw/pitch/gunAng 分组均有现有合同。
  文件重命名不意味着改内部对象名或合并模型分组。
- `spg_62.mqo` 与 `spg_62.obj` 同时存在；其内部组分别为 `obj0/obj1/obj2` 和
  `pitch/yaw/base`。尚未证明二者可互换，不能覆盖或按同名自动去重。
- 六个现有 OBJ 引用缺失 MTL：NORA1C、OPS39、ORN6E、RIM66M5、VLS cell/uptake hatch。
  Forge 当前是否依赖这些 MTL、如何保留外部绑定贴图，仍需针对实际解析/使用路径验证。
  不能把 MTL 缺失直接认定为当前游戏故障，也不能以猜测贴图来补齐。

## 全量输入清单（不是最终输出名称）

45 MQO：

```text
an_sps_49.mqo
anuyh3.mqo
bgm-109 tomahawk.mqo
bmd_antenna_left.mqo
bmd_antenna_right_uhf.mqo
cic_clearboard_01.mqo
cic_clearboard_02.mqo
cic_clearboard_03.mqo
cic_electric_control.mqo
ciws_20_102mmap.mqo
ciws_block1b.mqo
fcs_2.mqo
fcs_2_31.mqo
lsd.mqo
mk137_launcher_srboc.mqo
mk13_canister.mqo
mk141_hml.mqo
mk14_canister.mqo
mk158_vls.mqo
mk159_vls.mqo
mk18_canister_adapter.mqo
mk214_chaff.mqo
mk45_5inch_gun_mod2.mqo
mk45_5inch_gun_mod4.mqo
nolq_2_ecm.mqo
nora_1.mqo
norq_1.mqo
ops_20.mqo
ops_24b.mqo
ops_28d.mqo
orq_1.mqo
oto127mm_ballet.mqo
oto127mm_cartridge.mqo
oto_melara127mm_gun.mqo
rim-156a_sm-2_block4.mqo
rim-161b_sm-3_block1a.mqo
spg_62.mqo
spy_1d_v_5block.mqo
spy_1d_v_6block.mqo
str_antenna.mqo
tacan.mqo
usc_42.mqo
uyk_43.mqo
uyk_44.mqo
uyq_21.mqo
```

13 existing OBJ：

```text
an_sps_49_kukiki.obj
an_uyh_3_kukiki.obj
cic_electric_control_kiukiki.obj
nora_1c_yukikaze.obj
norq_1_yukikaze.obj
ops_39_yukikaze.obj
orn_6e_yukikaze.obj
rim_66m_5_sm_2block3b.obj
spg_62.obj
spq_9b_yukikaze.obj
usc_42_yukikaze.obj
vls_cell_hatch.obj
vls_uptake_hatch.obj
```

## 待用户明确的命名和交付选择

1. UYK43 / SPY1D V5 各给一个最终名称；第二个数字表示什么，无版本设备如何命名。
2. 导弹1A/3B字母版本是否保留；无 Block 的 Tomahawk、炮弹/弹壳/罐体/舱盖，以及
   Yukikaze/kukiki 等特殊版本不能靠统一补0或截掉字母来猜身份。
3. 本批只交付转换/重命名资产（旧文件和游戏加载暂留），还是同步迁移加载器/引用并在
   验证后移除活跃 MQO。若选后者，需要先冻结共享渲染 API/缓存适配和验收合同；当前规则
   默认 Forge native OBJ，不能未经架构记录另写公共解析/缓存或改变生命周期。

## 拟定执行与验收（尚未实施）

ARCH104 命名映射/范围冻结 → ENG105 独立 worktree 转换（可复现工具、输入/输出 hashes、
无冲突名称映射）→ QA106 独立几何/贴图/分组核对；若含游戏端，则加入 JDK8 focused +
`clean test assemble`、全部引用与资源检查、手动方向/屏幕光照/OPS28和SPS49旋转/CIWS/
F3+T/原物品图标回归。OBJ/MTL 仅包含原模型数据和有证据的贴图路径，不换造型。
45 MQO 全量转换与13现有 OBJ 的保留/重命名分别计数；不提前保证58最终唯一文件，因为
用户尚未决定变型和同名处理。未迁移业务的模型只作为资产，不注册展示空壳。

## 证据与保护

已读根/局部规则、当前架构/路线图/任务/报告、rendering 规格、ADR006/007 和既有设备
合同；当前 MqoModelData/MetasequoiaObject/CustomModelLoader、模型引用、原版
decompile_clean/asm/modelLoader/CustomModelLoader、radar/ops28/OPS28Model 与
radar/sps49/SPS49Model。原版可疑并行加载反编译并非本批新后台加载的授权。
没有转换工具/生产/模型/贴图编辑、构建或游戏运行；无转换完成或视觉 PASS。
main `ee76ffd`，cfg 暂存删除与 mcmod 未提交改动保留；sounds.json 仍为单独获准版本。
未推送，未改 archive、存档、EULA 或 reset 权限。后续所有资产编辑先在隔离 worktree。
