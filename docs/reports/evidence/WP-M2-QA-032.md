# WP-M2-QA-032 — Independent ClearBoard candidate verification

## Current disposition (primary-owner addendum)

**USER PRODUCT ACCEPT, 2026-10-05.** Independent automation below is historical evidence from the
read-only QA phase. The later primary-owner client run and user's `成功 继续` response to the
eight-item checklist close product acceptance; they do not turn the subagent's NOT RUN observations
into independently observed passes. See the attributed addendum at the end. Real WorldServer queue/
TileTicks instrumentation and post-EULA dedicated-world verification remain NOT RUN.

## Independent phase verdict and scope (preserved)

**AUTOMATED PASS; PRODUCT ACCEPT PENDING MANUAL.** Independent read-only QA checked integrated candidate `ad3b8355f93c0f5f8b1373c7f978cc08624db925` on branch `codex/wp-m2-qa-032` in `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-032` on 2026-10-05. Focused tests, the full clean JDK 8 build, source/bytecode review, and diff audit passed. No actual game-world placement, rendering, save/rejoin, scheduler queue, or `TileTicks` behavior was observed. The dedicated-server probe stopped at the EULA boundary. No production repair, merge, push, or shared-board update was performed.

The implementation source commit `be81242fdb69de7239841c6b1a9a47f453778ac2` and integrated candidate have identical bytes for the eleven authorized production/test paths (`git diff --exit-code be81242 ad3b835 -- <eleven paths>`: exit 0). `git diff-tree -r ad3b835` lists exactly those eleven paths: four new ClearBoard Block/Tile/model/renderer files; bounded changes to `FixedLightPass.kt`, `ASMClientProxy.kt`, and `RegistryBlock.kt`; new `ClearBoardCatalogTest.kt`; and bounded additions in `FixedLightPassTest.kt`, `ModelLoaderTest.kt`, and `RegistryBlockTest.kt`. The earlier `e211108..ad3b835` range also contains the primary owner's administrative `docs/tasks/ACTIVE.md` changes from separate commits; the integration commit itself does not expand production scope. No resource file is in the candidate diff. `git diff --check e211108 ad3b835`: exit 0. The QA checkout was clean before this report.

## Environment and executable evidence

- macOS x86_64 26.7; Azul/Zulu OpenJDK `1.8.0_502` (`java -version` after `export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)`); Gradle 7.6.6, Kotlin 1.7.0, Forge/Minecraft 1.7.10-10.13.4.1614.
- Focused `./gradlew test --tests 'mil.usn.asm.machineI.cicClearBoard.ClearBoardCatalogTest' --tests 'mil.usn.asm.registry.RegistryBlockTest' --tests 'mil.usn.asm.modelLoader.ModelLoaderTest' --tests 'mil.usn.asm.modelLoader.FixedLightPassTest' --no-daemon`: exit 0, **24/24 passed** across the four named classes. The focused run included 72 placement calls, all three variant indices, all 12 valid metadata indices, activation through the actual Block callback, unit bounds/drop defaults, asset parsing, and packed-light splits.
- Independent `./gradlew clean test assemble --no-daemon`: exit 0, `BUILD SUCCESSFUL`; 20 actionable tasks, 15 executed and 5 up-to-date. `:test`, `:reobf`, `:shadowModJar`, `:copyShadowedJar`, and `:assemble` completed. Generated XML: **38 suites, 214 tests, 0 failures, 0 errors, 0 skipped** (`perl` aggregation of `build/test-results/test/TEST-*.xml`).
- Independent `build/libs/` SHA-256 **immediately after clean assemble**: `Aegis-System-Mod-0.0-dev.jar` = `0de496df226f25515d571a1215894e3a03019adee8c11139ac4b5266093b5f55`; `Aegis-System-Mod-0.0-sources.jar` = `fc28354d5c30aeffa574af3f1462dd9f49959cc9ba805688e20c47e2cea10b6e`; `Aegis-System-Mod-0.0.jar` = `7d383bf0386d24c6ce1f588fd60836442ec1f98c09ab5a3b98d9851a7e416170`. These identify this QA assembly. They differ from implementation-run whole-JAR hashes; no cause or byte-for-byte whole-JAR equivalence is inferred from that observation. The later `runServer` invocation executed `:jar` again and changed the on-disk `Aegis-System-Mod-0.0.jar` hash to `be58a9e715e699ab3441bba84cca3fa1219e139e18027733406f0f351f42b894`; the dev and sources JAR hashes remained the same. The clean-assemble final-JAR hash above was measured before this later task.
- Compilation emitted warnings in unchanged generated `Vec3IRangeGen`, `BlockHitBox`, `PortsContainer`, `TargetPosCreator`, `ClientRadarEntityData`, `UYK44Test`, and `CreativeCatalogItemTest`, plus ForgeGradle/deprecated-feature notices. None points to a ClearBoard candidate path. This does not reclassify the warnings as newly resolved or zero-warning acceptance.
- `./gradlew runServer --no-daemon`: Gradle exit 0 after Forge identified **4 mods** and then refused to proceed without EULA consent. The fresh `run/eula.txt` says `eula=false`; it was not changed. This is discovery only: no successful mod initialization, registration completion, ticking world, or gameplay pass. `run/logs/latest.log` contains the documented Forge ASM5 scan failures for Kotlin 1.7.0 multi-release `META-INF/versions/9/module-info.class` entries and development-environment patch/signature warnings; no ClearBoard/client-linkage exception appeared before the EULA stop.
- Compiled constant-pool scan with JDK 8 `javap -verbose` found no `net/minecraft/client`, `ClearBoardModel`, or `ClearBoardRenderer` reference in `RegistryBlock`, `BlockClearBoard`, or `TileClearBoard` (negative `rg`, exit 1). Renderer/model imports and TESR binding are confined to `ASMClientProxy` and client-marked classes. This static check and pre-EULA discovery do not prove complete dedicated-server loading.

## Original evidence, candidate mapping, and confidence

Archive inputs are under `/Users/akiyama/IdeaProjects/ASM-Recovere/`. I read the four `decompile_clean/asm/machineI/cicClearBoard/{BlockClearBoard,TileClearBoard,ClearBoardModel,ClearBoardRenderer}.kt` files and their four matching `reading_material/machineI__cicClearBoard/*.md` notes, plus `decompile_clean/asm/ModAegisSystem.kt` registration, BO-027/028, ARCH-023/028/029, ADR-007, and the ENG-031 report on active main. The original `original/ASM.jar` was independently inspected with JDK 8 `javap -p -c` for `BlockClearBoard` and `ClearBoardModel`; this resolves the decompiler's missing activation return and confirms placement and render order. The accepted BO-028 comparison supports inherited Forge/Minecraft 1.7.10 methods only, not whole-JAR equivalence.

| Source behavior and evidence | Candidate implementation | Result |
| --- | --- | --- |
| Original `BlockClearBoard` construction, `getInfo`, `func_149689_a`, `func_149727_a`, `func_149915_a`, render flags; Block note and ASM.jar bytecode | `BlockClearBoard.kt` uses canonical name/tab/icon, physical `SignalKind.Gray`, exact facing expression and `nextInt(3) << 2`, metadata notify flag 2 before one inherited-delay schedule call, empty/Cable/other activation truth table, real Tile factory, false/false/-1 render flags | **CONFIRMED source match** for valid placement and interaction; actual WorldServer queue **NOT RUN** |
| Original `TileClearBoard.getRenderBoundingBox`; Tile note; BO-028 inherited collision/drop/NBT inventory | `TileClearBoard.kt` has render-only `(x-1,y-.5,z-1)` to `(x+2,y+1.05,z+2)` AABB and no custom NBT/update override; inherited Block unit collision/selection and damage-0 item drop tested | **CONFIRMED source/test match**; realized survival drop and save/rejoin **NOT RUN** |
| Original `ClearBoardModel` load/render and note; ASM.jar bytecode; original asset groups | `ClearBoardModel.kt` preloads three `cic_clearboard_0{1,2,3}.mqo`, selects `metadata >> 2` without malformed-metadata fallback, binds `uyq_21_on.png`, renders `obj1`, `obj3` packed 160, `obj2` packed 200/emission .8 | **CONFIRMED source match** for sequence/values; visual and GL outcome **NOT RUN** |
| Original `ClearBoardRenderer`/note and `ModAegisSystem` registrations | `ClearBoardRenderer.kt`, `ASMClientProxy.kt`, and `RegistryBlock.kt` bind the real Tile TESR in client init and register `asm:Clearboard` / `TileClearBoard` in existing preInit flow | **CONFIRMED source match**; completed Forge registration **NOT RUN** |

Accepted adaptations are separately identified. The current `CustomTileEntity` would run `onUpdate` each Tile tick, so `TileClearBoard.canUpdate() == false` enforces the accepted passive-prop contract. Current `DirectionModelParallelLoad.loadModel` is final and handles one resource: ClearBoard preloads all three through `CustomModelLoader` and looks up the selected model on each render, allowing that loader's cache disposal/reload to replace stale objects. One `authoritativeBlockMetadata(tile)` value drives both direction and variant, preserving live multi-instance metadata instead of the original stale Tile cache. The current `CMath` has no original shared `RANDOM`; one local unseeded `java.util.Random` preserves the `nextInt(3)` formula/distribution but not an identical cross-device RNG sequence. `FixedLightPass` adds an internal packed-light argument defaulted to 200, preserving UYK callers. Rendering `obj3` with explicit emission 0 is the **accepted INFERENCE** from ARCH-029: original incoming GL emission before `obj3` is **UNCERTAIN**; original bytecode only explicitly sets .8 before `obj2` and resets it afterward. Per-pass GL/lightmap restoration is source-reviewed and render-guard tests pass, but actual OpenGL isolation is **NOT RUN**.

Five active resource SHA-256 values match the original-asset provenance recorded in ENG-031: models 01 `2a9cfd83...`, 02 `92f8930b...`, 03 `55f9f450...`, model texture `abaffbcf...`, item icon `f7b079e6...`. No asset was modified.

## Acceptance disposition

| Criterion | QA result | Limit |
| --- | --- | --- |
| Exact 11-path candidate and original/adaptation map | **PASS** | Main's separate ACTIVE.md administrative history is distinguished above. |
| Registry ID, Tile ID, original 2D icon, three assets, metadata 0..11, four facings, no invalid fallback | **PASS** by source/tests | Creative display, item appearance and placed visual are pending. |
| Activation empty/other true and Cable false, without effects | **PASS** by callback test/source | Actual player interaction is pending. |
| Unit collision/selection, damage-0 base drop, expanded culling only | **PASS** by source/tests | Harvest event/gamerule affected realized drop and in-world collision are pending. |
| Physical Gray only; no logical `CableDevice`, ports or Packet 96 member | **PASS** by type/source review | Physical join and absence from actual topology snapshot are pending. |
| No Tile ticking/custom NBT; metadata then one delay-10 request; inherited empty callback, server priority 0, client no-op | **PASS** for candidate call path and inherited-method evidence | WorldServer queue dispatch, recurrence, client queue, and vanilla `TileTicks` save/consume are **NOT RUN**. |
| `obj1` ordinary, `obj3` 160/emission-0 adaptation, `obj2` 200/.8; reload-safe lookup; UYK default 200 | **PASS** by source/asset/tests | Low-light appearance, F3+T and runtime GL isolation are **NOT RUN**. |
| Focused and full JDK 8 automation, artifact identity, diff check | **PASS** | 24/24 focused; 214/214 full; hashes above. |
| Dedicated/common startup discovery | **PASS** for pre-EULA discovery only | Full server mod-load and ticking world **NOT RUN**. |
| Final product runtime acceptance | **NOT RUN / PENDING MANUAL** | Requires the observations below and primary-owner/user acceptance. |

## Required runtime checklist and instrumentation gap

Every item below is **PENDING MANUAL**: creative-tab visibility; original 2D item in inventory, hand, hotbar and dropped form; all three world variants and four facings, including two differently oriented instances together; empty-hand, Cable ItemBlock and other-item activation; unit collision/selection and ordinary survival break/drop; save/rejoin and chunk unload/reload; physical Gray Cable joins without logical Packet 96 membership; low-light `obj1`/`obj3`/`obj2` appearance, adjacent UYK isolation and F3+T reload. No GUI client was launched in this QA package.

The accepted Option 1 scheduler needs **separate instrumented WorldServer evidence**: one server placement request after metadata flag 2, inherited delay 10/default priority 0, no duplicate client queue, inherited empty callback without recurrence, and a pre-dispatch save/reload showing only vanilla `TileTicks` persistence/consumption. The 72-call test World records method order/count/delay but is not a real `WorldServer`; the EULA-stopped probe does not close this gap.

No production/test/resource/ADR/archive/shared-document file was edited by this QA package. Only this report is its intended tracked output; generated `build/` and `run/` files are ignored. Final product acceptance remains with the primary owner after actual runtime evidence.

## Later client run and user acceptance — primary owner, 2026-10-05

This section is the primary owner's integration/acceptance addendum, not a claim that the independent
QA subagent performed these steps.

- Frozen functional source: `ad3b835`; clean QA checkout `codex/wp-m2-qa-032` at report commit
  `d86293d`. The eleven production/test paths remain identical to the integrated implementation.
- JDK 8 `./gradlew runClient --no-daemon`: exit 0, BUILD SUCCESSFUL; 16 actionable tasks,
  2 executed/14 up-to-date. `latest.log` confirms Aegis initialization and successful four-Mod
  loading, integrated-world protocol-version-2 handshake, player world entry, save/unload and normal
  client shutdown. These are log observations, not screenshots or directly observed visual tests.
- Log: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-032/run/logs/latest.log`, SHA-256
  `367a82996404eed6c14cf54491f1ad9cb8a7db27bd921c200a577f1b0785b797`. Relevant host-generated
  entries: 20:33:23 initialization/four-Mod success; 20:33:37 handshake/world entry; 20:34:10–15
  normal save/unload/shutdown. Times are quoted verbatim, not converted into the user's timezone.
- User response to the eight-item ENG-031 handoff: **`成功 继续`**. Primary owner records this as
  overall product acceptance. No individual checklist measurements or instrumented scheduler result
  were supplied; no actual Packet 96 snapshot, GL trace or TileTicks capture is invented.
- Remaining limits: original independent-phase source/test findings still apply; actual WorldServer
  queue dispatch and pre-dispatch vanilla TileTicks persistence/consumption remain NOT RUN. The
  separate dedicated-server probe still stopped at EULA, which agents did not accept.
- Launch tasks regenerate `:jar`. After normal client exit the primary owner reran JDK 8
  `assemble --no-daemon`: exit 0, 17 actionable tasks (3 executed/14 up-to-date); reobf/shadow/copy
  succeeded. Current final JAR SHA-256 is
  `25ba054c47c9128d2411035831de5622fbd012c8c236ddb88e92a19e328db589`; relocated Kotlin and
  ClearBoard SRG overrides were rechecked. This is packaging-only verification, not new tests or a
  claim the user ran this final packaged hash. Earlier independent assembly hashes remain unchanged.
- No production/test/resource/archive file changed. Main's staged cfg deletion and dirty sounds/
  metadata resources remain excluded. No remote push. Final disposition: **ACCEPT for the catalog
  product slice with the separately retained verification limits above**.
