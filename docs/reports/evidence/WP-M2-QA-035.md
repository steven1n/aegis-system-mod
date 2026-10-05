# WP-M2-QA-035 — Independent passive EW candidate verification

## Disposition and identity

**Original QA handoff: automated/source gate PASS; product runtime PENDING MANUAL.** The later
overall user acceptance is separately recorded in the addendum below. This is an
independent scoped QA review, with no production repair. Frozen implementation candidate:
`3192bbd9f2467dabacbb90c39ad251f5f1497e93`; exact base:
`992061ee8fb2f60c96af7f5a3b6b88eaae7109ed`; worktree
`/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-035`, branch
`codex/wp-m2-qa-035`. The worktree was clean before QA; this report is the only tracked QA
addition. Source authority is accepted ADR-002/003/007, ARCH-023/033, and ENG-034/QA-035 in
`docs/tasks/ACTIVE.md`. The primary owner supplied the ENG-034 source report; its self-check
figures are not counted as QA results below.

Environment: Azul/Zulu OpenJDK 8 `1.8.0_502` (`JAVA_HOME` selected by
`/usr/libexec/java_home -v 1.8`, its `bin` prepended to `PATH`), Gradle 7.6.6,
Kotlin 1.7.0, Forge/Minecraft 1.7.10-10.13.4.1614, macOS x86_64.

## Scope and source audit

`git diff --name-status 992061ee..3192bbd` contains exactly the seventeen authorized
paths: twelve new `machineO/{nolQ2,norq1,orq1}` Block/Tile/Model/Renderer files; bounded
`RegistryBlock.kt` and `ASMClientProxy.kt` additions; new `PassiveEwCatalogTest.kt` and
bounded `RegistryBlockTest.kt`/`ModelLoaderTest.kt` additions. Diff stat is 545 insertions,
one deletion. No assets, language files, common base classes, Cable topology, packets, ADRs,
or archive files changed. `git diff --check` against the exact base exited 0. The seven
existing model, texture, and icon asset SHA-256 values match ARCH-033 and were included in
the final JAR; the NORQ MQO's actual group is `$body` (the final test expects that group).

I read all twelve original `.kt` files in
`ASM-Recovere/decompile_clean/asm/machineO/{nolQ2,norq1,orq1}` and all twelve
same-class `.md` notes in `reading_material/machineO__{nolQ2,norq1,orq1}`. For each device:

| Candidate class | Original class and matching studied note | Verified mapping |
| --- | --- | --- |
| `BlockNOLQ2`, `BlockNORQ1`, `BlockORQ1` | Same class names in their respective source/note directories | Constructor names/tab/icons; White physical Cable declaration; `func_149689_a` yaw, metadata, schedule, dirty order; Tile factory and render flags. |
| `TileNOLQ2`, `TileNORQ1`, `TileORQ1` | Same class names in their respective source/note directories | Immutable enabled=true; NORQ1 channel default/wrap; render-only bounds; inherited structural S35 packet/read. |
| `NOLQ2Model`, `NORQ1Model`, `ORQ1Model` | Same class names in their respective source/note directories | One respective MQO, shared `wgb.png`, complete model `renderAll`. |
| `NOLQ2Renderer`, `NORQ1Renderer`, `ORQ1Renderer` | Same class names in their respective source/note directories | TESR delegation and model preload. |

Original `ModAegisSystem` registration methods and `ASMClientProxy` were also checked. The
current manifest preserves the exact local identities and relative trio order:
`asm:NOLQ2`/`TileNOLQ2`, `asm:NORQ`/`TileNORQ1`, and
`asm:ORQ1`/`TileORQ1`. Original unlocalized names are `NOLQ-2,ECM`, `NORQ-1`,
`ORQ1`; icons normalize to `asm:nolq_2`, `asm:norq_1`, `asm:orq1`. The three Blocks
expose White physically (compatible with White/Black Cable, not Gray-only), without
`CableDevice`, `ICableUpdateTile`, logical ports, or a registered business owner.

**CONFIRMED:** independent `javap -p -c` on all three original Blocks shows float multiply
and divide before double conversion, then `+2.5`, floor, `& 3`. The same methods write
metadata with flag 2, call one Block schedule, then call the manager once. `javap -v`
BootstrapMethods resolves the first device's otherwise hidden calls to
`func_72921_c`, `func_149738_a`, `func_147464_a`, and `TickEventManager.setUpdate`;
the other two have the same instruction sequence. Current source follows that order and
the inherited tick rate is 10. The current manager marks its existing server/client
dirty flags; no device is inserted into its logical member set. **CONFIRMED:** original
NORQ1 bytecode initializes channel 1 and repeatedly adds/subtracts 40 in the setter;
the current setter matches. The channel remains dormant, unsynchronized, and absent from
custom NBT. All three original Tiles use vanilla structural S35 action 1; the current
packet roundtrip test sees only `id`, `x`, `y`, `z`.

The compatibility glue is bounded: current `mil.usn.asm`/`asm:` namespace, MCP-to-SRG
method adaptation, current `getConnectableInfo(Vec3I)` interface, `canUpdate=false` to
avoid the current base Tile's business tick, and the existing reload-aware
`DirectionModelParallelLoad`/`CustomModelLoader` path. That path reads live world
metadata per render, renders each whole MQO, and isolates GL transforms/cache reload.
Original render-only AABBs are NOLQ2/ORQ1 `(-.5,0,-.5)` to `(1.5,2.3,1.5)` and NORQ1
`(-.1,0,-.1)` to `(1.2,2,1.2)` relative to the Tile. Inherited physical collision and
selection remain one block; inherited drop is one damage-zero Block Item. No custom
activation, updateTick, recurrence, 3D item renderer, GUI, entity, or custom ASM packet
appears in the candidate.

## Independent verification

| Check | Result |
| --- | --- |
| `java -version` after JDK 8 selection | Exit 0; `1.8.0_502`. |
| `./gradlew test --tests '*PassiveEwCatalogTest' --tests '*RegistryBlockTest' --tests '*ModelLoaderTest' --no-daemon` | Exit 0; 21/21 focused tests; 12 actionable tasks, 11 executed/one up-to-date. |
| `./gradlew clean test assemble --no-daemon` | Exit 0; 39 XML suites, 218 tests, zero failures/errors/skips; 20 actionable tasks, 15 executed/five up-to-date; `reobf`, `shadowModJar`, `copyShadowedJar`, `assemble` succeeded. |
| Exact-base path/diff and `git diff --check` | PASS; seventeen authorized paths, no whitespace errors. |
| Final packaged `javap` and common-side constant-pool review | PASS; all three Blocks export `func_149689_a` and `func_149915_a`, all three Tiles export `func_145844_m`; no client/LWJGL or new model/renderer reference in the six common Block/Tile classes, `RegistryBlock`, or `ASMCommonProxy`. Client types are bound only in `ASMClientProxy`. |
| `./gradlew runServer --no-daemon` in fresh QA worktree | Exit 0; Forge identified four mods, then stopped at newly generated `run/eula.txt` with `eula=false`. Discovery only; no completed dedicated startup or world. |
| `./gradlew assemble --no-daemon` after server probe | Exit 0; 17 actionable tasks, three executed/fourteen up-to-date. This restored the reobfuscated/shadowed final package after `runServer` changed its hash; it is packaging verification, not a new test run. |

Final post-probe artifact SHA-256 values from this QA worktree:

| Artifact | SHA-256 |
| --- | --- |
| `build/libs/Aegis-System-Mod-0.0-dev.jar` | `3ba735109f23ab47f856d775609d8e24abf8d71ac0d068f06ce9bd8e121686a0` |
| `build/libs/Aegis-System-Mod-0.0-sources.jar` | `abadbe0feec3d16c621cc922252d0e2d4ecba0cdaacefb4d3ca320bb53c6d4f0` |
| `build/libs/Aegis-System-Mod-0.0.jar` | `6e01c165c9507350e6fe914991ad59aa964aef577d377b03c9df90e0780a6e78` |

The initial post-clean final JAR was `f5736d13...`; the server probe changed it to
`50365abe...`; the final packaging rerun produced the full hash above. The Gradle/Kotlin
source warnings concern unchanged generated/Cable/UYK/radar/test files. Forge's ASM5
multi-release Kotlin `module-info.class` scan warnings preceded four-mod discovery and
are the existing development-environment noise, not a new EW class-load diagnosis.

## Acceptance matrix and limits

| Criterion | Result and boundary |
| --- | --- |
| Exact source and studied-note map; seventeen-path scope; canonical registry, Tile IDs, unlocalized names, icons and tab | **PASS**, source/diff/manifest inspection and focused tests. |
| Four facings, float yaw formula, flag 2 → one delay-10 schedule → existing dirty notification | **PASS** for original bytecode, current source and recording-World tests, including negative/wrapped yaw; **NOT RUN** for real WorldServer queue dispatch or vanilla TileTicks save/consume. |
| White physical declaration; no logical ports/members, Tile ticking, recurrence or custom Packet/NBT | **PASS** for source and focused tests; no live topology or communication claim. |
| S35 structural action 1, only id/x/y/z, immutable enabled and dormant NORQ1 channel wrap | **PASS** in source, original bytecode and packet tests. |
| Unit physical bounds/damage-zero drop versus render-only AABBs | **PASS** in source/inherited-behavior tests; actual player collision/drop **PENDING MANUAL**. |
| Three complete MQOs, shared wgb texture, live-metadata transform and reload-aware client seam; no 3D item model | **PASS** in source/asset/parser/cache review; visuals and F3+T **PENDING MANUAL**. |
| JDK 8 automation, package signatures, common-side discovery | **PASS** at the specific scopes above. |
| Full dedicated world after EULA | **NOT RUN**; no EULA consent given. |

At the original independent QA handoff, the product checklist was **PENDING MANUAL**: all three creative entries;
original 2D inventory/hotbar/first- and third-person hand/dropped icons; each world model
at four facings with differently oriented instances together; White/Black Cable physical
joins and rejection of Gray-only joins without logical EW communication; unit collision,
selection, ordinary damage-zero drop; save/rejoin and chunk reload; F3+T model/texture
reload; and adjacent UYK/SPY orientation/light plus OPS-28/SPS-49 rotation regression.
No client GUI was launched by QA. Instrumented real scheduler dispatch and pre-dispatch
vanilla TileTicks persistence/consumption are separately **NOT RUN**. The user must judge
the pending visual/gameplay matrix before final product acceptance.

No production, test, resource, archive, EULA setting, or shared-board file was changed by
this QA pass. No architecture conflict or production defect was found in the scoped source
and automated checks. No merge or push was performed.

## Primary-owner integration note

The primary owner reviewed this report and fast-forward integrated source `3192bbd` and report
commit `8ac51a2` into main. A wording correction identifies the White declaration's Block owner,
not the Tile. All independent measurements and manual/instrumentation limits above remain unchanged.
Documentation synchronization does not create another test result or product acceptance. Protected
user resources remain unchanged; no remote push.

## User acceptance addendum — 2026-10-05

After the candidate handoff, the product owner replied `通过 继续`. Current product disposition is
**USER ACCEPT** for the bounded NOLQ-2/NORQ-1/ORQ1 slice at `3192bbd`. This is overall user acceptance,
not independent QA observation, a per-item measurement set, an additional build, or a new client log.
The independent measurements above remain unchanged. Real WorldServer scheduler/vanilla TileTicks
instrumentation and a completed post-EULA dedicated world remain **NOT RUN**, not inferred passes.
