# ASTER REV6 正式白模更新交付

2026-10-09接收修复包，跨日至2026-10-10完成独立复验与本地整合。
结果：两款正式REV6模型已导入main；源码/资产/自动验证PASS，游戏视觉待重新验收。

## 更新内容

使用ZIP根目录 `ASTER_15_White.obj` / `ASTER_30_White.obj`，目标资源名仍为
`ASTER_15.obj` / `ASTER_30.obj`。没有采用 `GroundClearance_Test_0p015`、彩色模型、MTL或PNG。
来源ZIP SHA25670f847ef1d6ccd8705de52421a07791cabd6ad1942bc4158d4072c30a605a43f。
两目标SHA25680934a197899f41db2a4834eba7079ffdd6e7fad5d9c0c1b18b16d5ee125fb93 /
38a115aa6b6da17a905e54e5fa643864733f0347c13e913f8f0e58b6720eb781，来源/旧REV5历史在provenance。

每款仅六类分组1008faces整套vertex/UV角点顺序翻转。外壳含Radome/Dart/Booster/Seam/
NozzleOuter共1968tri径向朝外，Mouth48tri法线朝+X；Recess48tri仍朝腔内，其他11类分组
不改。所有v/vt及非face文本逐字节不变，2049v/1776f/3336tri/41段/17g名及原点/尺寸保持。
当前渲染仍使用自身面法线fallback，无新增vn或渲染API适配。

## 独立验证与整合

作者source83c843470ddb2515d743013695f238c49a593de7，独立QA113报告6ba09aaf110e3e1d95025def9cac5b4e1b07cd21。
干净整合树367bbfc合入源、aed4aec合入报告后main fast-forward；代码/测试/资源等于冻结候选。
主负责人复核ZIP安全目录、原资产比较、逐面法线、作者报告/测试、独立报告及84suites410XML。

- 新法线测试在旧REV5失败，正式REV6通过；未追溯把旧总体验收称为已测过外向面。
- 独立AzulJDK8 focused3suites28tests；clean testassemble84suites410tests，0skip/failure/error，
  exit0，20tasks15executed5up-to-date。Package仍60OBJ，目标hash与ZIP rootWhite一致。
- 仅5源路径变化：2OBJ、1测试、provenance、作者报告。ProductionKotlin、姿态/边界/碰撞/
  注册/metadata/NBT/Packet/生命周期、其他58模型、贴图和图标全部未改。
- QA reobf SHA256064fd41d98507a5cec49fad7f69f5f37910fe765117b22bd53973dc10a3ff96f，
  devc26691d99e8e432ec95436b5701bb4f9addaf240b0d4860dd9bf08bf4ee3ef6d。
  作者容器hash不同；primary将两JAR展开至/tmp/aster-rev6-jar-compare.HZr4mo，entry内容diff0。
  分别保留产物hash，不把两个容器当作同一文件。

## 未解决与下一验收

游戏尚未重启/复验REV6，未使用新资产生成原生截图。需要用户下一次确认启动后检查外壁完整、
喷口、光照和F3+T；不能将数学法线/测试PASS当成Minecraft视觉PASS。
KI023为源修复/自动验证PASS，native待测。KI024整枚导弹的选中/碰撞仍只有单位底座，
这不是OBJ能修的：本轮没有新增代理方块、物理盒、World/NBT或权限改动。
喷口与地面仍几何共面，实际闪烁贡献未A/B确认；0.015测试版保持实验状态。
KI022 ADS重进/重放UYQ21 GUI问题未处理。目录计数仍35/50原版+6独立展示扩展，60OBJ。
未推送/启动游戏/服务器/改EULA/使用reset/迁移删除存档；用户cfg暂存删除和mcmod改动仍未混入。
输入ZIP、REV5文件夹、历史QA/runner和ASM-Recovere均保留原样。
