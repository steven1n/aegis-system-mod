# WP-M2-ENG-044 — BMD_L/BMD_R original local-runtime restoration

## Current phase

Frozen source `b0929e78428159a19be3f0b82ed71a0af318facb`, self-check and independent QA-045
automated PASS, integrated with report-only f672043. User `通过 清理git的分支 把最新的分支合并到main去`
on2026-10-06 records overall product acceptance after the handoff, not per-check/agent-observed
runtime measurements. Other feature admission and instrumentation limits remain unchanged.
User `继续` after the named ADR-008 handoff accepts the exact two-device contract, recorded in
admission main commit `991bacd66b7161056764bfc0608b7ed8adc6bf0b`. Scope is not STR repair,
another Tier C device, Packet70 activation, weapon/GUI business or remote push.

Source owner: scoped `bmd_implementation`, actual gpt-6-sol/high, branch `codex/wp-m2-eng-044`,
`/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-044`. Primary owner writes this report,
shared task documents and integration review only. Separate QA-045 will reproduce gates against
the frozen source SHA; no self-check is called independent QA.

## Original-source contract and permitted glue

Source/notes/JAR/Forge mapping and five original asset hashes are in ARCH-043 and accepted ADR-008.
Original nine BMD source classes map to nine new current classes; original RotateModelTile
raw angle/update/NBT/S35 maps into BMD-owned TileBMD deriving unchanged RotateModelTileBase.
Current final updateEntity/tryInitEntity/onUpdate is compatibility glue, not a new tick owner.
Original explicit init dirty→validate (func145829_t) is distinct from cache refresh/parent init;
count this explicit init call, not Forge's separate installation validations. Constructor speed18
is bytecode-confirmed despite omitted decompiler text. Block material is mapped rock, not iron.

| Current owner / behavior | Exact original input and studied map |
| --- | --- |
| machineO/bmd/TileBMD angle/update/read/write/description/onDataPacket | machineO/bmd/TileBMD.kt:8–12 and roateModelBase/RotateModelTile.kt:10–46; machineO__bmd/TileBMD.md plus ARCH-043 deliberate missing-base study/JAR Bootstrap |
| bmdL/BlockBMDL placed/break/info/factory/constructor | machineO/bmdL/BlockBMDL.kt:19–75 ↔ machineO__bmdL/BlockBMDL.md; original JAR callback body and SRG material mapping |
| bmdRUHF/BlockBMDR same callbacks | machineO/bmdRUHF/BlockBMDR.kt:19–75 ↔ machineO__bmdRUHF/BlockBMDR.md; original JAR verified separately |
| bmdL/TileBMDL and bmdRUHF/TileBMDR construction/info/init/bounds | both archive Tile*.kt:13–29 ↔ same-named studied notes; original child constructor0–11 proves18f, init0–12 proves explicit dirty→validate |
| bmdL/BMDLModel and bmdRUHF/BMDRModel render/load | both archive models:19–36 ↔ matching studied notes; JAR render/renderB and Bootstrap8 renderAll; five original asset cmp/hash map in ARCH-043 |
| pair BMDLRenderer/BMDRRenderer TESR/preload | both archive renderer sources:11–20 ↔ matching notes; accepted current type guard/live-metadata/reload cache/GL wrapper is unchanged compatibility glue |
| RegistryBlock/proxy pair identity/bind | archive ModAegisSystem.kt:301–302,407–408 and ASMClientProxy.kt:186–187; BO-022/040 and ARCH-043 |

New tests map to these original methods and admitted current lifecycle seams. Original
BlockContainer inheritance supplies hasTileEntity=true; no redundant override or new factory owner
is added. Namespace normalization, current property/interfaces, internal-set Kotlin accessors,
typed TESR guard, onUpdate seam and immutable shared cache use are necessary integration glue,
not new packet/tick/math/gameplay designs. Existing relative registry order stays unchanged;
left/right are inserted in that order before hidden HitBox. No current BMD console mode is replaced.

Original names BMDLBlock/TileBMDL and BMDRBlock/TileBMDR under current asm; raw0/18/true fresh
versus missing-NBT0/0/false; enabled subtraction then <=0 reset360; vanilla S35 action1; Block
float-facing flag2→single inherited schedule→dirty, break superclass→side dirty. Render AABB
(-.3,0,-.3)→(1.3,2.75,1.3) is not collision enlargement. Whole original left(obj2)/right(obj1)
MQOs/wgb, live placement facing, static rendering and flat original Block icons. No new assets,
emission/spin/ports/topology membership, per-tick markDirty/sync or extra persistent fields.

Exactly14 source/test paths: nine device files, two registry/proxy additions, BmdCatalogTest,
RegistryBlockTest and ModelLoaderTest. Shared rotation, Packet70, other-device sources/resources,
protected staged cfg deletion/sounds/mcmod and archive are out of scope. No archive namespace import.

## Verification and integration

Implementation self-check focused gate passed26/26 (6 BmdCatalogTest,10 RegistryBlockTest,
10 ModelLoaderTest). First attempt stopped at test compilation for one generic Class assertion;
it was corrected before the successful focused rerun. No production/architecture failure is
inferred from this test-code correction. Full JDK8 clean test assemble exits0:41 XML suites,
229 tests,0 failures/errors/skips;20 tasks,15 executed/5 up-to-date. Primary directly read XML
headers and independently reconciled these totals, not inherited222/222 baseline.

Final source-worktree JAR SHA256:
f234aa6de13e5cc07e28c0041a2094220f63eeccbcd3a8dadb44759365ef4b22.
Dev JAR65223641d88d99755ccc5f5cc70fa526a518b92c0c2db6a55c203efd1c04d431;
sources JAR822a46ddd2c4b30334f552487f7fdae64df8bb2c74cf9001ff0a4e2e51441c52.
Implementation reports original-JAR/rock/validate/NBT/S35/SRG and common-side packaged checks
PASS; primary read packaged TileBMD bytecode and final hashes. Independent QA repeats these gates.

Primary compared the frozen commit against base991bacd with the explicit allowed path manifest:
exact14 match, no docs/resources/archive or shared rotation/Packet changes. All nine new source
classes, registry/proxy and focused test diffs reviewed. Source worktree is clean at freeze.
Nullable NetworkManager and nullable break Block retain original callback nullability; the tests
apply S35 with null NetworkManager. Tests cover raw18→360, disabled77 hold, selected-side break
dirty after superclass Tile removal, no double init and no logical tick membership. Stub call/order/
NBT snapshots are not real WorldServer queue, packet delivery or harvest/gameplay measurements.

Game/manual checks,
initial vanilla snapshot delivery, real scheduler/TileTicks and completed dedicated world remain
NOT RUN until separately observed. No new client launch/EULA acceptance or product count increase.

Accepted catalog baseline remains26/46 logical entries (28 stacks); two new entries are a candidate
only until runtime/user acceptance. Implementation or architecture approval is not product PASS.

## Runtime handoff (PENDING USER / NOT RUN)

**Later user acceptance:** the aggregate2026-10-06 PASS closes this bounded product slice.
The earlier pending handoff and matrix below remain phase history; no individual measurements,
agent client run, raw S35/queue/TileTicks or post-EULA dedicated-world evidence is invented.
Accepted coverage advances to28/46 logical entries/30 stacks, not28 complete business runtimes.
Source and QA worktree directories are retained detached at their frozen SHAs after OPS-046
branch-only cleanup; their historical branch names above remain source-phase provenance.

Independent QA-045 separately reproduced focused26/26, full41 XML suites/229 tests/0 failures/
errors/skips and exact source/assets/SRG/common-side audits. Primary directly read the independent
report/XML/hash and verified QA commit changes only its report, no source fix. Both source and QA
commits are integrated without overwriting main's staged cfg deletion or dirty sounds/mcmod.
QA runServer discovery exits0 after identifying4 Mods, then stops at eula=false; this does not
complete mod/world initialization. QA reassembled after probe (17 tasks/3 executed/14 up-to-date),
final QA release SHA256 edd527c734ec38419921d97a65fb2a413b9672a73bd8bddf319c2e2e3d6f2dba.
Packaging-only reassembly is not a second test run; earlier ENG JAR hashes remain historical.
No mainline build was run with user dirty resources, no client launch, EULA acceptance or push.

Integration checks: QA commit f672043 changes only QA-045 report; b0929e7 is its source ancestor.
Main fast-forward succeeded while retaining staged cfg deletion; main src matches frozen b0929e7
(git diff b0929e7 HEAD -- src empty). Post-integration protected sounds SHA256 remains
608899f0ac6bf34474245886a4b18067664cf307fc08e30ab0fc8c89ff84845c and mcmod remains
a4d128a0e1976e6851864284780c37c8fda8002e78c12ad6e3aac5e49041c1ef. Archive main5b34b25 clean.
Nine primary-owned documentation paths are frozen for the final local progress commit; no
production file is staged by that commit and accepted product coverage is not advanced.

1. Enter a test world; creative tab shows separate BMD_L and BMD_R. Inventory/hotbar/hand/drop
   retain original flat icons, not a spinning or 3D item model.
2. Place both devices in four directions, then multiple differently oriented instances. Real models/
   wgb texture are stable, with no angle-driven visible spin; existing placed models do not change.
3. Collision/selection stay unit cell even though models/render bounds extend beyond it. Break in
   survival gives one canonical item; creative break gives none; no leftover Tile or false port.
4. White/Black physical Cable may join; Gray-only does not. BMD does not gain logical communication,
   a port, power toggle, radar detection or a relationship to the UYK43 BMD console mode.
5. Save/quit/rejoin and chunk reload retain each canonical device/facing/model; F3+T reload is stable.
   Regression: UYK/SPY multi-instance direction and OPS28/SPS49 smooth start/stop remain unchanged.

Actual raw NBT/server Tile step/S35 delivery and scheduler/TileTicks are separate instrumented
checks: unit-test tag roundtrip, direct onDataPacket call and recorded World callbacks are not those
observations. A later overall USER product PASS must be attributed separately, not relabel every
unmeasured internal item. No game/client launch is performed in ENG-044 or initial QA-045.
