# WP-M2-QA-038 — Independent STR / TACAN verification

## Disposition and identity

**Scoped source and automated gate: PASS. Product runtime: PENDING MANUAL.** No production
repair was performed. The frozen candidate is
`575faf6e4c7efc6b29f2bdb3082612c448ebf767`, exact base
`0af7d68e824e2c40f035ea143b830e25ed56f4c7`, in clean QA worktree
`/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-038` on branch
`codex/wp-m2-qa-038`. The only authored tracked QA file is this report. The primary
owner's ENG-037 self-check report was read as a handoff, not used as an independent test
result. User `保留` on 2026-10-05 admits the named ARCH-036 / ARCH-023 placement sequence.

Environment: macOS x86_64; Azul/Zulu OpenJDK 8 `1.8.0_502` selected by
`JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`
with its `bin` first on `PATH`; Gradle 7.6.6, Kotlin 1.7.0,
Forge/Minecraft 1.7.10-10.13.4.1614.

## Exact scope and original-source map

`git diff --name-status` from the exact base to candidate lists thirteen authorized paths:
eight new device Block/Tile/Model/Renderer files under `machineO/strAntena` and
`machineO/tacan`; bounded `RegistryBlock.kt` and `ASMClientProxy.kt` additions; new
`NavigationAntennaCatalogTest.kt`; bounded `RegistryBlockTest.kt` and
`ModelLoaderTest.kt` additions. Diff stat: 428 insertions, one deletion. No other
production/test file, resource, shared API, Cable manager, protocol, ADR, or archive file
changed. Exact-base `git diff --check` exited 0.

I read all eight original `.kt` files in
`ASM-Recovere/decompile_clean/asm/machineO/{strAntena,tacan}` and all eight
same-name `.md` notes in `reading_material/machineO__{strAntena,tacan}`. The short
notes sometimes list methods without bodies; source and bytecode supply the semantics.

| Candidate class | Original source and studied note | Verified behavior |
| --- | --- | --- |
| `BlockSTR`, `BlockTACAN` | Same class names in their respective archive source/note directories | Iron BlockContainer; original name/tab/icon; White physical signal; float yaw, metadata, schedule and dirty sequence; Tile factory and render flags. |
| `TileSTR`, `TileTACAN` | Same class names in their respective archive source/note directories | Enabled=true, channel=1 and repeated ±40 setter, separate render-only bounds; STR structural S35, TACAN inherited null. |
| `STRModel`, `TACANModel` | Same class names in their respective archive source/note directories | Respective original MQO, shared `wgb.png`, whole `renderAll`. |
| `STRRenderer`, `TACANRenderer` | Same class names in their respective archive source/note directories | Client TESR delegation and preload. |

Original `ModAegisSystem` source confirms `STRBlock`/`TileSTR` and
`TACAN`/`TileTACAN`. Current registrations retain those exact local names under `asm`,
with STR then TACAN after the EW trio and before hidden HitBox. Unlocalized names are
`STR-antenna` and `TACAN`; original Block icons normalize to `asm:str_antenna` and
`asm:tacan`. There is no new Block item renderer: ordinary ItemBlock/icon presentation
is retained. Both blocks declare physical White, which accepts White/Black Cable and
excludes Gray-only; neither Tile is a `CableDevice` or `ICableUpdateTile`.

**CONFIRMED:** independent `javap -p -c/-v` on both original Blocks resolves float
multiply/divide before conversion to double, then `+2.5`, floor, `& 3`. Both write
metadata with flag 2, request one inherited Block schedule, then invoke the existing
dirty owner once. BootstrapMethods resolve the obscured calls to `func_72921_c`,
`func_149738_a`, `func_147464_a`, and `TickEventManager.setUpdate`. Current source
preserves the order; the inherited delay is 10. The recording-World test confirms one
schedule and flags after metadata, but it does not observe a real WorldServer queue.
The current dirty call marks the existing Cable owner and does not register a logical
device. No recurrence or custom updateTick appears.

**CONFIRMED:** original STR and TACAN bytecode both initialize channel 1 and enabled=true;
their setters repeatedly add 40 below zero and subtract 40 at or above 40. Current code
matches. Both fields are dormant, unpersisted and unsynchronized. STR's original
`func_145844_m` writes inherited Tile NBT into S35 action 1; its non-null
`NetworkManager`/packet callback reads that compound. The candidate's structural
roundtrip contains exactly `id`, `x`, `y`, `z`. Original TACAN and original base declare
no description-packet override; the candidate preserves inherited null and does not
copy STR's packet method.

**CONFIRMED:** STR's render-only local AABB remains un-recentered
`(-0.655,0,-0.655)` to `(0.655,3,0.655)`; TACAN's is `(-0.3,0,-0.3)` to
`(1.3,4,1.3)`. The inherited physical collision/selection remains the unit block and
ordinary break drops one damage-zero Block Item. STR's original MQO contains `obj1`
and `obj2`; TACAN's contains `obj1`. Both render the complete MQO through the current
reload-aware, live-metadata and exception-safe direction seam with original `wgb.png`.
The five existing model/texture/icon asset SHA-256 values match ARCH-036's original-JAR
inventory, and all five are packaged. No resource edit, 3D item model, invented light,
animation, GUI, business state, custom Packet or custom NBT was introduced.

Compatibility glue is limited to current `mil.usn.asm`/`asm:` naming, Forge MCP/SRG
method adaptation, the existing `getConnectableInfo(Vec3I)` physical seam,
`canUpdate=false` against the current ticking base, and existing client proxy/model
loader/GL guard. No shared loader, Cable algorithm, event owner or public API changed.

## Independent commands and artifacts

| Check | Observed result |
| --- | --- |
| `java -version` with selected JDK | Exit 0; OpenJDK `1.8.0_502`. |
| `./gradlew test --tests '*NavigationAntennaCatalogTest' --tests '*RegistryBlockTest' --tests '*ModelLoaderTest' --no-daemon` | Exit 0; 22/22 focused tests; 12 actionable tasks, 11 executed/one up-to-date. |
| `./gradlew clean test assemble --no-daemon` | Exit 0; 40 XML suites, 222 tests, zero failures/errors/skips; 20 actionable tasks, 15 executed/five up-to-date. `reobf`, `shadowModJar`, `copyShadowedJar`, `assemble` succeeded. |
| Exact-base diff/`git diff --check` | PASS; thirteen allowed paths, no whitespace errors. |
| Packaged `javap`/common-side constant-pool audit | PASS; both Blocks export `func_149689_a` and `func_149915_a`; STR alone exports `func_145844_m` and its data callback. No client/LWJGL or new model/renderer constant-pool reference in four common Block/Tile classes, `RegistryBlock`, or `ASMCommonProxy`. New TESRs bind only in `ASMClientProxy`. |
| Fresh `./gradlew runServer --no-daemon` | Exit 0; Forge identified four mods, then generated `run/eula.txt` with `eula=false` and stopped at the EULA gate. Discovery only. |
| Post-probe `./gradlew assemble --no-daemon` | Exit 0; 17 actionable tasks, three executed/fourteen up-to-date. Restored reobfuscated/shadowed final package after the server launch replaced it with development bytes; no new test run. |

Final post-probe QA-worktree SHA-256 values:

| JAR | SHA-256 |
| --- | --- |
| `build/libs/Aegis-System-Mod-0.0-dev.jar` | `ea3ae39bd2ebb45862652a1093298d94fd2825858125c1e5a70afee5963c3d90` |
| `build/libs/Aegis-System-Mod-0.0-sources.jar` | `9b53b39d628cdf015904aaf077117c1cef90cc1f14c229f35b08bcc60e3caf27` |
| `build/libs/Aegis-System-Mod-0.0.jar` | `a8a20fba8d6411c263dfa2c929ebc84b137975e5855be9448f626ecdb78b01b6` |

The clean-build final JAR hash was `80ad729ca822f1ba3007251cc5a569d9cbc7faa79bd0acf2916915853ff028d1`;
`runServer` changed it to `d388a4d50d0a63b3b89635045b0d24630c0727518bba9d3ddb49ddb23583b2c3`;
the full final hash above is the post-probe packaged artifact. Existing Gradle/Kotlin
warnings concern unchanged generated/Cable/UYK/radar/test files. Forge's legacy ASM5
Kotlin `module-info.class` scan and version-check warnings preceded four-mod discovery;
they are established environment noise, not a new STR/TACAN class-load finding.

## Acceptance and remaining limits

| Criterion | QA result |
| --- | --- |
| Exact thirteen-path scope, source/note/registration/icon/model map | **PASS**, source/diff/asset audit and focused tests. |
| Four facings and float formula; flag-2 metadata, one delay-10 request, existing dirty call | **PASS** in original bytecode, candidate source and recording-World tests. Real WorldServer dispatch and vanilla pending TileTicks persistence/consumption: **NOT RUN**. Dirty-call count is source/bytecode audit; stub flags alone do not count calls. |
| White/Black physical compatibility, Gray-only rejection, no logical membership; no Tile ticking/recurrence/business/custom state | **PASS** for source and automated checks; in-world joins remain **PENDING MANUAL**. |
| Enabled/channel defaults and ±40 wrap, no custom persistence; STR S35 id/x/y/z versus TACAN inherited null | **PASS** in source, bytecode, focused tests and packaged signatures. |
| Unit physical collision/selection/drop versus exact, un-recentered render AABBs | **PASS** in inherited-behavior tests; player collision/drop **PENDING MANUAL**. |
| Whole original MQOs/groups/wgb, current live metadata/reload guard, original 2D item icons | **PASS** for source/assets/parser seam; displayed visuals and F3+T **PENDING MANUAL**. |
| JDK 8 automation, packaged SRG, common-side discovery | **PASS** at the scopes above. Completed post-EULA dedicated world: **NOT RUN**. |

Manual product checklist remains **PENDING MANUAL**: both creative entries; original 2D
inventory/hotbar/first- and third-person hand/dropped icons; both world models in all
four facings with differently oriented instances together; White/Black physical Cable
arms and Gray-only rejection without a logical communication claim; unit collision,
selection and ordinary damage-zero drop; save/rejoin and chunk reload; F3+T; adjacent
UYK/SPY orientation/light and OPS-28/SPS-49 rotating-radar regression. QA launched no
client GUI. Actual WorldServer queue/TileTicks instrumentation and a post-EULA world
remain **NOT RUN**. No architecture conflict or scoped automated defect was found. No
production/test/resource/archive/shared-ledger change, EULA consent, merge or push.

## Primary-owner acceptance addendum — 2026-10-06

The original independent findings above are retained unchanged. After the runtime handoff, the
user returned `验证通过 给我报告目前情况`, giving overall product-owner acceptance. ENG-037
and QA-038 are now COMPLETE. This is not individually supplied measurements for every checklist
item, an independent QA visual observation, or an additional client launch/log/test run.
Actual queue/TileTicks instrumentation and a completed post-EULA dedicated world remain NOT RUN.
The integrated source is identical to frozen `575faf6`; accepted catalog is 26/46 logical entries
(28 stacks), not complete business runtimes. User resource changes remain excluded; no remote push.
