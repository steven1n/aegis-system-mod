# 六款导弹白模展示 — 交付与视觉验收说明

日期2026-10-09。状态：功能/资产本地main，独立源码/自动验证PASS；USER「通过」接受本轮
六款展示总体验收。QA110保留启动、一次世界进入/保存/正常退出、截图及未逐项归因限制。
下方旧「未执行」矩阵是交付时待测列表，不是本次代理逐项观察或广泛OBJ设备验收。

## 已交付

| 创造栏标签（全部明确无武器功能） | Block本地注册名 |
|---|---|
| ASTER 15 Visual Display (No Weapon Function) | MissileDisplay_ASTER_15 |
| ASTER 30 Visual Display (No Weapon Function) | MissileDisplay_ASTER_30 |
| SM-2 Block 3B Visual Display (No Weapon Function) | MissileDisplay_SM2_Block3B |
| SM-2 Block 4 Visual Display (No Weapon Function) | MissileDisplay_SM2_Block4 |
| SM-3 Block 1A Visual Display (No Weapon Function) | MissileDisplay_SM3_Block1A |
| Tomahawk Visual Display (No Weapon Function) | MissileDisplay_Tomahawk |

namespace为asm。六个普通BlockItem，创造栏平面铁块图标、不同标签；放置后显示完整灰白OBJ。
没有新增3D物品栏/手持/掉落渲染器，原导弹Item/贴图图标不改。
六款直立、底部落地、可按四方向放置；几何只做展示姿态变换，不缩放或改原网格。
单个共享无参TileMissileDisplay，不tick、不保存自定义状态；类型从当前Block读取，朝向由
vanilla metadata存储/同步。无发射/制导/伤害/爆炸/弹药/GUI/电源/电缆端口或虚构业务。
碰撞/选择为普通1x1x1底座，视觉可高于/宽于底座，renderAABB覆盖完整原网格。

## 模型来源与边界

只读输入：`/Users/akiyama/Downloads/ASTER_15_30_REV5_TEXTURED_OBJ`。
取ASTER_15_White.obj和ASTER_30_White.obj，按ASTER_15.obj/ASTER_30.obj导入，字节不变；
2049顶点/3336三角形/41g分组段/17不同g名，每款包含18组合名称（含o对象别名）。
初始文档38段统计被直接文件/解析器41段证据纠正，不是资产改造。无贴图/MTL导入；输入
README只作为资产说明，未执行里面的导入指令，也不认定为官方制造/武器规格。
两个source/output SHA分别0f5ce7cc...4d898c、3db19474...16988c，完整来源见aster-provenance.json。
原58OBJ文件和45转换manifest/names保持原字节，当前模型总数60；四个旧导弹网格未改。
展示不增加原版35/50目录覆盖，六个用户扩展单独计数；不是ASTER武器还原。

## 验证及整合

作者Luna/high源36a06bd78f7060fa685e58e862d4764e34ce3cac；与当前架构/41统计说明合并候选
7dac6cb200b6e38451ec52dd1bd097e2ba227f22。独立Luna/high QA109 report5b76c9d，整合e1cd5b3；
与最新主文档合并86a0231，再main fast-forward，committed代码/测试/资源等于QA候选。
作者focused27/full409绿色与独立重复分别记录；旧focused编译/测试计数纠正保留在作者报告。

- 独立JDK8focused3 suites/27tests，full84 suites/409tests，0skip/failure/error，exit0；
  cleanassemble20tasks15executed5up-to-date。没有启动新游戏，也不把测试当视觉PASS。
- ASTER字节及41段、六种源码Float极值/所有顶点姿态和四朝向AABB、注册/无tick/无业务、
  默认纹理单元选择/捕获恢复/GL属性与MODELVIEW finally调用顺序通过源码/CPU seam检查。
  未创建native GL context。普通方块metadata实际同步和save/rejoin仍待原生验证。
- Package60OBJ/0MQO，renderer客户端隔离；原注册顺序/IDs与原图标模型不变。
- QA reobf JAR SHA256 `f463ba6ebf9b1ca39964ab3102f21465e8c810593dc37f29e662a3ae0497968d`；
  dev `03970ce5cadfe75be9eed4d0dc6860068b7f79637419e3baf108edc24bbdb95d`。
  作者reobf e652ca8e...9062aa不同；主负责人将两个JAR解包至/tmp/display-jar-compare.GbHAv1，
  `diff -qr` exit0，所有entry文件内容一致。容器hash分别保留，不误报源码差异或同一产物。
- 主负责人复核报告、84/409 XML、source/resource scope、输入hash及普通注册/client hook；
  用户cfg暂存删除/mcmod保持原状态且未混入提交，sounds.json已有修正不动，archive只读。

## 用户视觉验收（未执行）

游戏中进入ASM创造栏，搜索`Visual Display`或型号名，取上述六个**展示方块**并放置。
不要选原有导弹Item来验本次白模。建议平坦区域，间隔至少4格，四周留空，方便观察长翼。

1. 六个条目可取得/放置，标签能区分，原导弹物品图标保持。
2. 六个完整灰白模型显示；ASTER15/30长度差异、各段机身/尾翼/喷口可见，无缺失纹理。
3. 底部不半埋，四方向及同时放置多个模型互不改变姿态。
4. F3+T后仍显示，邻近UYK屏幕/OPS28/SPS49旋转与其他设备不受GL状态影响。
5. 保存退出/重进后六个模型和朝向保持，破坏移除正常；上部仅展示，物理底座为单位Block。

这些为待用户操作的矩阵，不是本代理逐项视觉观察。多人/专用服/性能和nativeGL仍NOT RUN。
本轮未启动游戏/服务器、自动摆放、改EULA、复制/删除/迁移存档或推送；未用reset。
KI-022 ADS–C&D重进与UYQ21 GUI问题保持待调查，不因本次源码验证被关闭。
