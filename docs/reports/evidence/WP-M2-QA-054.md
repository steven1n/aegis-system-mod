# WP-M2-QA-054 — Independent frozen NORA verification

## Summary and ownership

**Automated/source/package PASS; live product acceptance NOT RUN.** Distinct scoped QA
reviewed the frozen ENG-053 candidate, not the implementation author's result. This report is
the only QA-owned source file. Candidate NORA remains 29/46 logical entries, 31 stacks and 17
TESRs; accepted product coverage remains 28/46, 30 stacks until the separate user runtime
handoff. No client, game, EULA, dedicated world, merge or push was performed.

- Worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-054`, branch
  `codex/wp-m2-qa-054`; frozen source `7ded50bf5dec14b8c34c6801d0733ff1c088d885`,
  base `23bb96d93999baa682c4efc8335a73b9fd04a801`.
- Source diff: exactly the 14 paths in `docs/reports/architecture/WP-M2-ENG-053-contract.md`
  (eight production, six tests); no resource, archive, common Cable, packet, codec, NBT,
  base-lifecycle or unrelated source path changed. `git diff --check base...HEAD` exit 0.
- Authority: accepted ADR-009, ARCH-052 addendum and ENG-053 contract. Read the primary
  ENG-053 report separately; no test result or conclusion was inherited from it.

## Independent original-to-current mapping

| Behavior | Original evidence and current observation | Result |
| --- | --- | --- |
| Canonical Block and placement | `decompile_clean/asm/machineO/nora1/BlockNORA.kt` and studied `BlockNORA.md`; original `ModAegisSystem.kt` registers `NoraBlock`/`Tile_Nora`. Current Block uses rock, White, `Nora-1`, flat `asm:nora_1`, four facings with notify flag 2, one inherited delay-10 schedule then dirty notification, ordinary ItemBlock, unit collision/drop and no break override. NORA is appended after BMDR before hidden HitBox. | PASS, source and fixture |
| NORA master/lifecycle/S35 | Original `TileNORA.kt`, `TileNORA.md` and JDK 8 original JAR constructor/lifecycle bytecode show dormant private `enabled=true`, White master, installed register→dirty, unregister→side dirty→parent invalid, structural S35 action 1 and nullable callback. The original `TileNORA$uykPort$1` signature names `SatelliteTR.getNorPort`. Current explicit eager container has one master; current `CustomTileEntity.tryInitEntity` is the sole register owner, and base invalidation is the sole unregister owner. Child init dirties both sides; child invalidate captures nullable side, calls base, then side dirty. This is the documented ARCH-052 timing adaptation. No custom NBT key; fixture observes vanilla id/x/y/z and null-packet failure. | PASS, source/JAR/fixture; live S35 NOT RUN |
| Relay and port order | Original `TileUYK44SatelliteTR.kt`, its studied note, `ConnectionKt.kt`, and original JAR `SlavePort` default constructor prove mask bit 2 sets `addToContainer=true`; master constructor also adds its port. Original `PortsContainer.doIo` traverses masters before slaves. Current relay eagerly declares NORA slave and Gray C&D master, then explicit container categories serialize master first and slave second. Callback JAR signature names `CD.getSatellitePort`; existing C&D eight declared fields and its 5-master/2-slave category layout remain unchanged. Physical relay info follows existing BlockUYK44 Gray/White. | PASS, source/JAR/fixture |
| Normal C&D presence | Original `NormalNetworkData.getTileNora/getNoraEnabled` source and JDK 8 bytecode read C&D satellite peer→relay NORA peer and test non-null. Current `normalTileNora`/`normalNoraEnabled` are readonly computed getters with no stored Tile/flag, ACTS selection or satellite service. Actual fixture identifies the installed NORA object and returns null/false after either physical link or peer is removed and reconciled. | PASS, source/JAR/fixture; live world NOT RUN |
| Presentation | Original `NORAModel.kt`, `NORARenderer.kt`, studied notes and `ASMClientProxy.kt` bind the whole `nora_1.mqo` with `wgb.png`; current client-only model/renderer reuse the existing reload-aware direction/cache owner. Render AABB is `(-.5,0,-.5)→(1.5,2.1,1.5)` relative to Tile, separate from unit collision. The model has required `obj1`/`obj2` groups. | PASS, source/assets/tests; visible model/F3+T NOT RUN |

Original `ASM-Recovere/original/ASM.jar` SHA-256 is
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
Independent `javap -p -c` inspected original NORA/relay constructors and lifecycle,
`NormalNetworkData`, both synthetic callbacks, MasterPort, SlavePort and PortsContainer.
The three active `nora_1.mqo`, `nora_1.png` and `wgb.png` assets each compare byte for byte
against that original JAR (`cmp` exit 0). Original evidence is **CONFIRMED** only for the
named paths; current lifecycle adaptation is accepted by ARCH-052, not byte-identical original
control flow. No NORA payload, power toggle, GUI, ACTS or LSD business is inferred.

## Actual fixture and protocol findings

- `NoraPhysicalFixture` installs real `TileNORA`, `TileUYK44SatelliteTR`, `TileUYK43_CD`
  and White/Gray `TileCable` instances in its World test double. It registers them in the
  current `TickEventManager.SidedParts`; `reconcile()` invokes the production
  `WorldCableConnectionResolver` and reset→connect phases. Wrong signals, removal and
  reconnection of **either** cable, invalidated/replaced NORA or relay, direct relay mode
  replacement, pending-NBT mode replacement, repeated NORA initialization and unregister
  are asserted. The fixture manually registers the installed devices; it is not a running
  Forge world or proof of server tick scheduling.
- A populated three-device membership is checked before `removeWorld` and separately before
  `resetCableTickUpdate`; both clear the registry/snapshot membership. Whole-world clear
  does not itself null every port field on a retained detached old Tile object. The report
  claims removal from the published registry, not an impossible universal old-object null.
- Packet 96's existing codec encodes `TileNORA` with one master, relay simple class
  `TileUYK44SatelliteTR` with Gray master then NORA slave, and old C&D 5/2 categories.
  Applying connected, disconnected, restored and empty `-2` snapshots to current client
  objects converges the graph; the empty graph test is distinct from `CableConnectionSyncClient.reset`
  clearing a partially received chunk accumulator. Unknown-class and **same-class
  null-container** records are both skipped before a valid NORA record. Existing full-suite
  packet bounds, policy manifest and server-handler tests pass; the frozen diff contains no
  network/codec/security change. Matching NORA-enabled builds are the supported boundary,
  without a new version handshake or proof of mixed-build interoperability.
- `TileUYK44SatelliteTR.initEntity` calls the inherited parent after child dirty notification;
  the pending-mode path replaces and invalidates the old Tile before any child work follows.
  The normal parent `RUYKMode` request/reply path cannot execute in plain JUnit without Forge's
  LaunchClassLoader. Its source path remains inherited; actual reply, Tile installation and
  Packet 96 ordering on join are **NOT RUN**. No race or defect is asserted from that gap.

## Independent verification

Environment: Azul/Zulu OpenJDK `1.8.0_502-b07` at
`/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`, selected
with `JAVA_HOME` and `PATH`; Gradle 7.6.6 / Kotlin 1.7.0 / Forge 1.7.10-10.13.4.1614.

| Gate | Independent result |
| --- | --- |
| `./gradlew test --tests '*NoraCatalogTest' --tests '*NoraConnectionTest' --tests '*NoraSnapshotTest' --tests '*RegistryBlockTest' --tests '*MaterialProvenanceTest' --tests '*ModelLoaderTest' --no-daemon` | Exit 0; 6 XML suites, 35 tests, 0 failures/errors/skips; 12 actionable tasks, 11 executed/1 up-to-date. |
| `./gradlew clean test assemble --no-daemon` | Exit 0; 45 XML suites, 244 tests, 0 failures/errors/skips; 20 actionable tasks, 15 executed/5 up-to-date. Existing unrelated compiler/deprecation warnings, no failed gate. |
| Final `build/libs/Aegis-System-Mod-0.0.jar` | SHA-256 `0efe77368e9eaa36397258dcb302335355ab76bd74e5fb0a87baac0bbc487d01`; contains NORA Block/Tile/model/renderer, relay/CD classes, all three original assets and relocated Kotlin. Packaged assets compare to current assets (`cmp` 0). JDK 8 `javap -p` confirms SRG Block placement/factory/render and Tile invalidate/S35 overrides, port/getter methods. Common-side Block/Tile/relay/CD class constant pools contain no direct `net/minecraft/client/` class reference; renderer/model remain client-only. |

Source-author JAR hash is a different build identity; deterministic byte equality across builds
is not claimed. The final JAR hash above is the independent QA artifact after the full gate.

## Acceptance matrix and remaining handoff

| Criterion | QA disposition |
| --- | --- |
| Exact frozen path scope, original/source/JAR mapping, assets, canonical identities, lifecycle ordering, physical resolver and installed fixture, both link removal/rejoin, peer/mode replacement, populated world/reset cleanup, ordered snapshot/old CD/null-container/empty graph/accumulator, JDK 8 focused/full and package | **PASS** at source, automated fixture and package levels described above. |
| Same-build live White NORA→SatelliteTR and Gray SatelliteTR→C&D chain; remove/reconnect each cable, change relay mode and return, break/re-place peers, save/rejoin, observe server/client normal getter and Packet 96 delivery/order | **NOT RUN**; mandatory runtime handoff. No JUnit fixture is treated as a player-world or packet-delivery observation. |
| Inventory/hand/drop flat icon, whole model/four facings/multiple instances, unit collision/drop, F3+T, old console/radar/SPY/Cable regressions, chunk/world unload, real pending Block queue/TileTicks, raw S35 delivery, post-EULA dedicated world | **NOT RUN**; verify in the separate authorized runtime matrix where relevant. No game launch or EULA consent in QA-054. |

No concrete automated/source/package failure or architecture conflict was found. Live NORA
product acceptance remains pending. The exact current source's normal request/reply and snapshot
arrival order, and real world unload behavior, require observation before promoting the catalog.

## Primary acceptance addendum — 2026-10-06 (not independent QA observations)

Subsequent USER `通过验收 继续` after QA055's four-part live handoff accepts NORA overall.
ENG053/QA054/QA055 COMPLETE for scoped product delivery, accepted29/46 logical entries/31 stacks/
17 TESRs. No per-check measurements or independent QA game observations supplied; original table
above remains the historical independent evidence. Raw normal getter/Packet96-mode timing/S35/
real queue/TileTicks/post-EULA world remain unmeasured, not retroactively PASS.

Primary QA055 logs show4-Mod/Aegis init,2 integrated-world entries/rejoin/save and normal exit;
client commandexit0,16 tasks(5executed/11up-to-date), log SHA256
4605f6c01a492b76f290e1d1ae1a5ed2fde8e4dc8098d8633c8662caef035d34.
Post-exit primary JDK8 assemble(exit0,17 tasks3executed/14up-to-date) is package-only, not new tests;
current final runner release SHA25678a573166dd7dc46f0266ef384b2f3ac55caae9cac8b2bbb14d9a91309f4b782.
The independent pre-client hash is historical; no user-tested-final-packaged-hash claim.
Source unchanged7ded50b, user resources/archive protected, no remote push or source fix.
