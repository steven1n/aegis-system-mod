# WP-M2-ENG-053 / QA-054 — Frozen NORA implementation and verification package

## ID / OWNER ROLE / SUBSYSTEM

ENG053: scoped Implementation subagent, gpt-6-sol/high; NORA normal connected runtime.
QA054: distinct scoped QA subagent, gpt-6-sol/high, only after frozen source. Primary owns shared
ledgers, reports/integration and acceptance. USER accepts ADR0092026-10-06; ARCH052 addendum
freezes lifecycle. No historical same-level peer dispatch. No source author is independent QA.

## OBJECTIVE

Restore canonical real NORA Block/Tile/model and White NORA→SatelliteTR→Gray C&D peer/presence,
using original source/studied notes and exact JAR semantics, no invented satellite service/GUI.

## READ FIRST

AGENTS/ARCHITECTURE/ROADMAP/ACTIVE/BACKLOG/COMPLETED/BUILD_STATUS/KNOWN_ISSUES; modelLoader
local AGENTS, lifecycle/networking/rendering specs, accepted ADR002/003/007/009; ARCH048 complete
source/JAR/note map and ARCH052 acceptance ordering. Archive AGENTS/MIGRATION; exact inputs:
decompile_clean/asm/machineO/nora1/{BlockNORA,TileNORA,NORAModel,NORARenderer}.kt and
TileNORA$uykPort$1; machineI/uyk44/{TileUYK44,TileUYK44SatelliteTR,TileUYK44SatelliteTR$cdPort$1};
toolStruct/NormalNetworkData.getTileNora/getNoraEnabled; cable/{MasterPort,SlavePort,ConnectionKt,
PortsContainer}; ModAegisSystem/ASMClientProxy exact registration/binding; matching studied notes
under reading_material/machineO__nora1,machineI__uyk44,machineI__uyk43,cable. Current scoped
files, CustomTileEntity/TickEventManager/ports/resolver/codec read only. Bytecode-check ambiguities.

## SCOPE / file ownership

ENG053 only these14 source/test paths in its independent clean worktree:

- src/main/kotlin/mil/usn/asm/machineO/nora1/BlockNORA.kt
- src/main/kotlin/mil/usn/asm/machineO/nora1/TileNORA.kt
- src/main/kotlin/mil/usn/asm/machineO/nora1/NORAModel.kt
- src/main/kotlin/mil/usn/asm/machineO/nora1/NORARenderer.kt
- src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44SatelliteTR.kt
- src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_CD.kt (readonly normal getters/import only)
- src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt (one canonical entry/import only)
- src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt (one binding/import only)
- src/test/kotlin/mil/usn/asm/machineO/nora1/NoraCatalogTest.kt
- src/test/kotlin/mil/usn/asm/machineO/nora1/NoraConnectionTest.kt
- src/test/kotlin/mil/usn/asm/cable/serializer/NoraSnapshotTest.kt
- src/test/kotlin/mil/usn/asm/registry/RegistryBlockTest.kt (manifest and relative ordering)
- src/test/kotlin/mil/usn/asm/registry/MaterialProvenanceTest.kt (19 total,15rock/4iron)
- src/test/kotlin/mil/usn/asm/modelLoader/ModelLoaderTest.kt (NORA required groups/asset only)

Primary alone writes ENG053 evidence report/shared docs. Source agent freezes exact-path local
commit; no merge/push. QA054 only writes docs/reports/evidence/WP-M2-QA-054.md in separate clean
candidate worktree; source/tests read-only, generated build outputs permitted. No source fixes.

## DO NOT CHANGE

All other code/tests/docs/resources/archive/decompile_clean. No common UYK/base/Cable/codec,
Packet IDs/policy/bounds/handshake, existing NBT/registry names, ACTS/LSD/GUI/entity/weapon/service,
assets/item3D, SPY geometry/rotation or healthy materials. No EULA/game launch, remote push,
worktree cleanup, child agents or historical peers. Stop/report if scoped solution cannot meet gates.

## ACCEPTANCE CRITERIA

Exact canonical rock NoraBlock/Tile_Nora, Nora-1 flat asm:nora_1 icon, ordinary ItemBlock and real
whole MQO/wgb render, render-only AABB(-.5,0,-.5)→(1.5,2.1,1.5), unit collision/drop, original
float facing flag2→one inherited tickRate10 schedule→setUpdate, no break override. Nullable S35
callback behavior, action1 structural NBT only and private dormant enabled=true retained.
Exact ARCH052 lifecycle ordering, no duplicate registration/unregistration; SatelliteTR parent
mode/initial request/reply preserved. Eager logical ports use verified callbacks and unchanged
master-before-slave categories; physical original White/Gray declarations. C&D existing8 declared
fields/category shape unchanged. Live normal getters null/false after either route disconnect or
peer removal/reconciliation, no cache/mutation/selected ACTS implication.

Tests use actual real device classes and physical WorldCableConnectionResolver/TileCable or
installed-world fixtures, not only hand-connected getter mocks; cover wrong signals, installed
identity/removal/invalidation, repeated init, both relay mode replacement paths, world/reset cleanup.
Snapshot connected/disconnected/restored/reset and category/simple-class-name membership, old
C&D shape, null/unknown-container skip/bounds/security regressions. Current fixtures cannot prove
live Forge/Packet delivery: report these separately NOT RUN. Candidate catalog29/46/31 stacks
only after implementation, accepted28/46/30 until user game handoff; 17 TESRs candidate, not17
full business runtimes. Missing ESSM/SRBOC untouched. No scope weakening just to make tests pass.

## VERIFY

JDK8 at /Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home, via JAVA_HOME/PATH:
./gradlew test --tests '*NoraCatalogTest' --tests '*NoraConnectionTest' --tests '*NoraSnapshotTest' --tests '*RegistryBlockTest' --tests '*MaterialProvenanceTest' --tests '*ModelLoaderTest' --no-daemon
then ./gradlew clean test assemble --no-daemon. Record XML suites/tests/fail/errors/skips, exits,
tasks, exact source diff/diffcheck, final JAR SHA256. Original/JAR/SRG and existing assets cmp;
packaged common-side/overrides/class references. QA repeats independently against frozen source.
No client/EULA; prepare manual same-build live chain, disconnect/replace/rejoin/save/drop/facing/
icons/models/F3T and unload checklist. Runtime NOT RUN stays distinct from fixture PASS.

## REPORT

Summary, exactSHA/base/worktree/files, per-behavior original class/method/note/JAR mapping and
necessary compatibility glue, commands/exits/XML/tasks/hash, criteria PASS/FAIL/NOT RUN,
unresolved risks/architecture questions. Source commit local only; primary reviews/integrates
after independent QA. Do not mark required manual acceptance complete or claim new user PASS.
