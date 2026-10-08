# WP-M2-QA-095-R1 — Independent NORMAL Link11 source qualification

- **Disposition:** all eight frozen source/automatic criteria PASS; native/user runtime remains pending. This is not product acceptance.
- **Frozen source:** `9f3315fb8284f323bb7267fca1434626c88d210e` (`codex/wp-m2-qa-095-r1`), parent `684adc29144ea290add78412d11a6ab99818325d`.
- **Baseline:** accepted source/tests `7dfa8ed`; 341 prior tests retained. Catalog remains 34/50 logical entries, 36 stacks, 19 TESRs.
- **Requested model/effort:** GPT-6 Luna/high. Actual runtime model identity is not exposed to this agent.
- **Artifact/history:** the failed 684adc29 QA report and original JAR artifact (`e2c339d...fdd27`) remain untouched in the earlier QA-095 tree. This report is the only intended tracked change in this fresh worktree.

## Independent verification

Used Azul Zulu JDK `1.8.0_502` at `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.

Focused command, exit 0:

```sh
./gradlew test --tests '*Link11*' --tests '*USC42*' --tests '*LinkUscConnectionTest' --tests '*UYQ21PowerSecurityTest' --tests '*NetworkSecurityTest' --tests '*NetworkSerializationTest' --tests '*EntityRadarTest' --tests '*FormationRadarTest' --tests '*CDSpyObservationGuiTest' --tests '*CDRadarObservationGuiTest' --tests '*RadarEnabledMessageTest' --tests '*UYK43ModeLifecycleTest' --tests '*UYK43Test' --tests '*CableStateCodecTest' --no-daemon
```

Ruby/REXML counted the focused XML **before** the clean run: **23 suites / 132 tests / 0 failures / 0 errors / 0 skipped**. Gradle reported 12 actionable tasks (11 executed, 1 up-to-date).

Full command, exit 0:

```sh
./gradlew clean test assemble --no-daemon
```

Ruby/REXML counted **71 suites / 375 tests / 0 failures / 0 errors / 0 skipped**. Gradle reported 20 actionable tasks (15 executed, 5 up-to-date). This retains the prior 341 tests and adds 30 Link11/source-slice cases plus 4 GUI regression cases. Independently produced packaged JAR SHA-256: `2919e22ca8270faaf9fc87caf3f8d478e9ef0fa933aa74664f2dceaeffcb2129`; dev JAR SHA-256: `64b03b1c0ff4c3700b607105c2469ea79463e6891aa9a9af202064011e3c76ce`. These are this QA build's hashes, not assumed equal to author output.

`git diff --check 322eb62..HEAD` passed. Admission-to-candidate diff is exactly **21 production + 7 test paths** (28 total), all in the frozen allowlist; no test paths were deleted. R1 itself changes exactly three authorized paths: `Link11ModePanel.kt`, `TileModeSelectionGui.kt`, `Link11GuiTest.kt`. Resources are identical to the prior frozen source and accepted baseline; immutable contract SHA remains `9578472e0fb3989127c4ad1ed78ced128dac23d96c25d7f05126e8c6cbe0ba7d`.

Packaged classes include the four Link11 messages, session, channel and new internal GUI layout. JDK 8 `javap` of packaged `PacketHandlerASM.init` confirms 80 on SERVER+CLIENT, 83 on SERVER, 81/82 on CLIENT. Policy manifest gives 80 max 33 bytes / `LINK11_CHANGE`, 83 max 25 bytes; existing 69/71 policies remain bounded. Common `Link11`, `TileUYK43_CD`, and Link11 message constant pools have no client GUI or `net.minecraft.client` references. The packaged CD exposes SRG lifecycle methods `func_145843_s`, `func_145839_a`, and `func_145841_b`; packaged `META-INF/AegisSystemMod_at.cfg` is present. This verifies packaging/static class boundaries, not Forge's normal registration lifecycle.

Original `/Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar` SHA-256 independently verified as `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`. JDK 8 `javap -p -c` confirms `NumericKeypadGuiElement(Vec2D, IntRange)` invokes the synthetic constructor with false/mask 2; mask handling applies `plusMinus=false`. In the `(IntRange, boolean)` constructor, `iload_2; ifeq 432` selects the no-plus/minus branch; bytecode offset 437 pushes width 40 and offset 439 loads `offsetForM=(20,60)`. Original `Joining` passes keypad offset `(125,10)` and an enclosing `(0,60)` subcontainer, with Enter `(80,70)` in that subcontainer. Exact decompiled caller and bytecode agree; the earlier QA-095 report's corrected false-branch note is preserved as history.

## Frozen contract criteria

| # | Result | Independent evidence and boundary |
|---|---|---|
| 1. Wire/save adapter, schemas, policies, sides and common-side | **PASS** | `Link11PacketTest` verifies original 80 Open=0/Join=1/Single=2 versus current NBT enum Single=0/Open=1/Join=2; invalid 3/negative/pairs, truncated/trailing data, 83 header-only body, 81/82 empty bodies, NORMAL 21/13 and ACTS 33/25 framing. Source/JAR registration and policies independently checked above; ACTS application remains rejected. |
| 2. Exact enrolled LINK-window authority and queued revalidation | **PASS** | `Link11SecurityTest` covers no 80 enrollment, first authorized 83, same-window LINK selection, exact CD/route/window/world identity, loaded-before-lookup, replacement/no rebind, edit/range/mode/ACTS/rate boundaries, clock reversal and cleanup. Handler source captures context and rechecks on server thread. Real SimpleImpl/Netty scheduling is **NOT RUN**. |
| 3. Physical routes, atomic public channels and bounds | **PASS** | `Link11StateTest` uses two installed production cable routes (Gray/Gray/White and Black/Black/Black) with real `SidedParts` reset/connect/business and cable objects, then tests reciprocal guards, Open/Join/Single, same-World identity, strict `<2.209E9` squared range, collision/duplicate/atomic failure, caps 128/64/256 and wait/promotion. The fixture manually registers DataLINK11; normal Forge LaunchClassLoader/global initialization is **NOT RUN**. |
| 4. One producer, shared real tracks/deltas and two exact viewers | **PASS** | `Link11RadarSharingTest` invokes installed production `TileUYK43_CD.onUpdate`, `EntityRadar.updateRadar`, track allocation and shared access with master local radar OFF/member ON. It observes one track/delta, same-tick suppression, then advances `WorldInfo` by 10 ticks and sees the same track updated/delivered. `Link11SubscriberBindingTest` verifies two viewers' snapshots/deltas, migration and close against captured access handles. Visibility uses a deterministic radar-info adapter; physical sensor scanning and native world-tick delivery are **NOT RUN**. No global counter reset or 50/51 schema change. |
| 5. Quiescence and cleanup | **PASS** | Production gates WCS, entity-bound launch targets, in-flight missile references and recorders; state tests cover newly nonquiet withdrawal before scan, precise wait retirement while preserving local recorder ownership, invalidate/chunk/mode/replacement/server reset. Actual Forge event/tick lifecycle dispatch is **NOT RUN**. |
| 6. Raw NBT, deferred restore, waiting and promotion | **PASS** | Production `readFromNBT` records private current-format intent without joining world maps/access; installed reconcile gates effective membership. Tests cover delayed route, dirty topology deferral, waiting Join with effective Single until real master, save intent, promotion rechecks, collision/malformed values and retirement. No new saved fields or fake active Join. Anvil save/rejoin is **NOT RUN**. |
| 7. Original GUI shape, input/state, text and notices | **PASS** | R1 restores original WCSB action controls to 60×20 and Enter to 40×20; numeric digits use existing `NGuiButton` 20×20, no-plus/minus C is standard 40×20 at `(20,60)` spanning the two rightmost columns of the original 60×80 keypad. Tests instantiate production `createLink11Button` and check concrete classes, labels, sizes and positions. In the 400×220 host, 200×160 child at `(170,30)`: keypad starts `(295,100)`, Enter `(250,160)`, C `(315,160)`, Generate `(230,150)`. Left Join Open/Defect move vertically to avoid the existing status rows; original horizontal keypad/Enter positions are preserved. Glyph fixture proves `Generate & Open` is 59px and all action labels fit 60px; six-digit input geometry is checked against Enter/C, and the maximum-age receipt wraps to lines no wider than 200px. Static rectangle tests check button/status/input collisions and notice width/host vertical bounds; source coordinates place the notices at y=195/205 below the controls, inside the 400×220 host. Original 81/82 two-line wording remains page-local through the sided proxy, without generic Toast/HUD migration or request-correlation claim. The ID-list form-rebuild test is a model fixture, not a real `Gui.initGui`/resize test; production `initGui` source resets `shownLink`/form caches and refreshes from installed state, and factory tests exercise the concrete renderer factory. Native GUI/input/GL/resize remains **NOT RUN**. |
| 8. Provenance, retained tests and frozen scope | **PASS** | Original method/studied mapping cross-checked against exact LINK source, `NumericKeypadGuiElement`, `NGuiButton`/WCSB source and JDK 8 caller/constructor bytecode; broader channel/radar/session/restore glue is explicitly distinguished under ADR-016 and frozen ENG-094/ARCH-091/092/093. Exact 3-path R1 diff and 28-path overall allowlisted diff verified, no resources/contract changes and no deleted tests. Independent full result 375/375. |

## R1 control geometry and source boundary

The original Join keypad grid is local `(125,10)` inside subcontainer `(0,60)`, so its original hosted x/y is `(295,100)`. Original Enter `(80,70)` maps to `(250,160)`. R1 preserves those horizontal locations and offsets, while moving action/keypad controls below the required current status pane (including USC rows y=50/60/70/80/90). The original false-default C is at keypad `(20,60)`, therefore hosted `(315,160)`, width 40; it is not the true-branch 20px C/± layout. Generate's local `(60,120)` within Opening's same subcontainer maps to `(230,150)`. Buttons are within the 200×160 child and 400×220 host. The two-line notices are rendered below the child content at host y=195/205; their widths fit the 200px pane and their glyph height remains within the 220px host.

The form-rebuild test explicitly models IDs; it does not instantiate the whole `GuiContainer` or assert a resize event. Source inspection confirms `initGui()` clears the button list, resets `shownLink`/`shownLinkForm`, reinstalls selectors, then refreshes current LINK buttons. Production refresh filters only owned Link11 IDs. GUI unit coverage instantiates the actual client-only factory for each layout spec, but native `initGui`, window resize, font/GL, click dispatch and live network response remain unobserved.

## NOT RUN and disposition

Native GUI/font scaling/GL/input/window resize, normal Forge DataLINK11 global registration/publication and lifecycle scheduling, actual Netty delivery, Anvil save/rejoin, S35, multiplayer, dedicated server and performance were **NOT RUN**. Physical visibility in the radar fixture is deterministic; the exact cable fixture manually registers DataLINK11. These boundaries do not negate the automated/source result and are not converted into runtime claims.

The initial 684adc29 criterion-7 failure and artifact remain preserved; R1 resolves the specific unsupported width/style/horizontal keypad findings without changing wireless core, packets, NBT, resources or contract. This qualifies only this candidate's source and automatic evidence. `34/50/36/19` remains unchanged; user/runtime acceptance is still pending. No source/test/resource/archive/ledger changes, game/server/EULA/world/save operations, merge or push were made in the QA worktree.
