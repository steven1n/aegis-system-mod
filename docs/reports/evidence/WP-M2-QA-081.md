# WP-M2-QA-081 — Independent C&D radar observation verification

- **Role:** Independent read-only QA; distinct from the ENG-080 source author
- **Candidate:** `ef07d48132cbb0ff2fc7c779b8ea67ab45d5ada5`
- **Base:** `0b554a5c1f2673d5b5c5b4c645b921f4b863bed8`
- **Worktree:** `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-081`, branch `codex/wp-m2-qa-081`
- **Authority:** Root and GUI agent rules, architecture, roadmap, task board, build/known-issue reports, GUI/network/lifecycle specifications, ADR-002/003/011/012/013, ARCH-078/079, prior QA-076/077, and the complete frozen ENG-080 contract were reviewed. Archive evidence was read-only.
- **Evidence JAR:** `/Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar`, SHA-256 `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`; independently verified with Azul JDK 8 `shasum` and `javap`.

## Result

**Independent automated, source, and package QA: PASS.** The frozen candidate passed the prescribed focused and clean full JDK 8 builds. I found no production defect in the reviewed scope. The diff contains exactly four allowed production paths and three allowed test paths; resources, registration, packet IDs/sides, security policy, server read handler, payload definitions, and shared lifecycle owners are unchanged.

This is not native game acceptance. The native GUI/window/GL, real Forge transport and scheduler, world persistence/rejoin, multiplayer, dedicated server, and performance checks remain **NOT RUN**. The observation is explicitly last-received local radar data; neither it nor the legacy Boolean proves freshness, correlation to a GUI open, server sample time, physical cable state, or complete C&D readiness.

## Source and evidence mapping

| Current behavior | Original source / notes / binary evidence | QA finding |
| --- | --- | --- |
| Radar warning and child geometry | `decompile_clean/asm/gui/UYK43GUI.kt`, `reading_material/gui/UYK43GUI.md`, original `UYK43GUI$CDElement` bytecode | Original per-mode child is 200×160 at (170,30); warning text is `Please Connect Radar by Cable!!`, child offset (0,60), color 16734810, shown for negated `getRadarEnabled()`. Bytecode independently confirms the negated condition at offsets 57–70. Candidate renders it at screen-local (170,90), only after a valid observed false. Unknown and observed true suppress it. |
| Meaning of original radar getter | `decompile_clean/asm/machineI/uyk43/TileUYK43_CD.kt`, `reading_material/machineI__uyk43/TileUYK43_CD.md`, original `TileUYK43_CD` bytecode | Original client NORMAL reads `_radarEnabledCli`; ACTS and server Link11 branches have broader context-dependent behavior. Current supported source is `getThisRadarEnabled()` via the accepted local SurfaceRadar/SPY power consumer. The report and UI do not claim full getter parity or Link11/ACTS status. |
| Other original C&D lines | `decompile_clean/asm/toolStruct/NormalNetworkData.kt`, `IASMNetworkData.kt`, matching `reading_material/toolStruct/*` notes and both original GUI lambda classes | Original SPG count, powered-SPY metadata BitSet, USC42, VLS warning, and naval-gun/FCS warning remain unavailable in this slice. They are not rendered as zero, empty, disconnected, or disabled. Bytecode's inline gun predicate is “any listed gun missing FCS”; this work does not expose it. |
| Existing 100/76 exchange | Current `RequestRadarEnabledMessage.kt`, `RadarEnabledMessage.kt`, server policy/registration and original matching `reading_material/network__tileSync/{RequestRadarEnabledMessage,RadarEnabledMessage}.md` | Existing server-thread read guard, requester-only response, 13-byte empty request body/frame and 14-byte Boolean response frame remain. Test asserts these lengths and rejects trailing response data. There is no nonce or server sample timestamp; first-safe-lookup replacement and prior sampling history cannot be correlated. |
| UI request lifecycle | Candidate `TileModeSelectionGui.updateScreen`, `UYKModeSelectionState.dispatchCDRadarReadOnEntry`, and `CDRadarObservationGuiTest` | The production callback dispatches one existing 100 per valid NORMAL CD child entry/installed instance. Leaving CD, changing out of NORMAL, closing, reopening, or replacing the Tile resets/re-establishes the entry as scoped. No draw/tick poller or retry owner was added. |
| Client apply and transient marker | Candidate `RadarEnabledMessage.applyClientReceipt`, `TileUYK43_CD` marker/reset hooks, state and message tests | The production apply seam checks remote/current world, loaded live CD identity and replacement after first safe lookup; valid legacy Boolean, `updateLI`, and dirty callback effects remain. A NORMAL applied reply records `(value, clientWorldTick)`; unavailable tick clears to Unknown. ACTS-addressed legacy applies retain the Boolean path without acquiring a NORMAL observation. Marker is absent from NBT and clears on read, invalidate, chunk unload, and replacement. |

World/Tile lookup and mutation are deferred inside the client-thread action. The handler captures only the safe receipt-world identity before queueing. Since the unchanged wire has no generation or request nonce, a stale packet first received after a replacement may still be applied to the installed replacement; the candidate labels this as last received and does not claim correlation. The age shown is client application age, not server sample or transit age.

## Verification

Runtime: Azul Zulu Java `1.8.0_502`, `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home` with its `bin` first on `PATH`.

| Command | Exit | Result |
| --- | ---: | --- |
| `./gradlew test --tests '*CDRadarObservationGuiTest' --tests '*CDRadarObservationStateTest' --tests '*RadarEnabledMessageTest' --tests '*UYKModeSelectionGuiTest' --tests '*UYK43Test' --tests '*UYK43ModeLifecycleTest' --tests '*NetworkSecurityTest' --tests '*CableStateCodecTest' --tests '*UYQ21PowerSecurityTest' --no-daemon` | 0 | 9 XML suites, 65 tests, 0 failures/errors/skips. First run: 12 actionable tasks, 11 executed, 1 up-to-date. |
| `./gradlew clean test assemble --no-daemon` | 0 | 56 XML suites, 305 tests, 0 failures/errors/skips; 20 actionable tasks, 15 executed, 5 up-to-date. |
| `git diff --check 0b554a5c1f2673d5b5c5b4c645b921f4b863bed8..ef07d48132cbb0ff2fc7c779b8ea67ab45d5ada5` | 0 | No whitespace errors. |

**XML chronology:** The focused command ran first, followed by the clean full command. Immediately after the full command, I directly recounted `build/test-results/test/TEST-*.xml` as 56 suites / 305 tests / 0 failures, errors, or skips. I then replayed the focused command to independently capture its 9-suite / 65-test XML total; this replay replaced the full-run XML files. Therefore the current result directory contains the focused totals, while the full totals above are the direct recount captured between the two command runs.

Independent packaged artifact: `build/libs/Aegis-System-Mod-0.0.jar`, SHA-256 `61f0ea1bb10433e08b0fe1f575eee6418e7dc367066c9b65a90adaf67a04f517`. It contains the changed GUI/state, CD Tile, and 76 message classes plus the existing `widgets2.png`, `mcmod.info`, and access transformer. The frozen ENG-080 dispatch record gives the source-author JAR SHA-256 as `58a6e854cb5a15fb52ce6cef1c492131ee3ff34c394f3f6f1d8bf5b2818d9320`; the independent artifact is separately hashed and no reproducible-build equality is claimed. No asset or resource path is changed by the candidate diff.

The JDK 8 source/bytecode review also confirmed the archive JAR hash above, original child/warning positions and predicate, and the differing original getter context. Automated tests exercise the production request-dispatch helper and production packet-applier seam with installed-world fixtures; the GUI text/layout assertion itself includes source inspection, and the packet seam uses fixture-provided resolver/tick/dirty callbacks. They do not execute a native Forge GUI input event or actual network delivery.

## Acceptance criteria

| # | Result | Evidence and limit |
| ---: | --- | --- |
| 1 | **PASS** | Original warning text, position/color/predicate and supported local source map to the candidate. Unsupported C&D status rows remain absent; UI says local observation and not full readiness. Native fit/appearance is **NOT RUN**. |
| 2 | **PASS** | Initial state is Unknown despite raw default false; received true/false distinguish; only observed false shows the warning. Client application age/reversal/overflow are covered. No CDSPY or other unsupported business status appears. |
| 3 | **PASS** | Production entry-dispatch seam and wiring provide one 100 per CD child entry/instance, with close/reopen and leave/re-enter reset. Repeated idle ticks do not dispatch. This is not native screen/window or server-order evidence. |
| 4 | **PASS** | Production applier tests cover valid NORMAL receipt and legacy Boolean/updateLI/dirty effects, ACTS legacy path, missing/wrong-family/invalid/unloaded/server/wrong-world targets, unavailable callbacks, trailing bytes, replacement after safe lookup, and explicitly uncorrelated old responses. Real Forge transport/scheduler is **NOT RUN**. |
| 5 | **PASS** | Tile-local marker resets on NBT restore, invalidation, chunk unload, and replacement; no NBT key or new registration/tick/event/cache owner is added. Existing Tile lifecycle hooks delegate to their parent. Native Anvil persistence is **NOT RUN**. |
| 6 | **PASS** | Exact focused and clean full Java 8 runs pass; full XML recount is 56/305/0/0/0. Packet wire framing/security and prior UYK43 mode/lifecycle, cable snapshot and UYQ21 security regressions passed. No wire, policy, registry, or resource path is changed. |
| 7 | **PASS (automated scope); native checks NOT RUN** | QA makes no product or visual acceptance claim. Native GUI/window/GL, live transport, saved-world reload, multiplayer, dedicated server, and performance remain **NOT RUN**. Catalog remains 33/50 logical entries and 35 stacks. |

## Exact candidate paths

1. `src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt`
2. `src/main/kotlin/mil/usn/asm/gui/UYKModeSelectionState.kt`
3. `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_CD.kt`
4. `src/main/kotlin/mil/usn/asm/network/tileSync/RadarEnabledMessage.kt`
5. `src/test/kotlin/mil/usn/asm/gui/CDRadarObservationGuiTest.kt`
6. `src/test/kotlin/mil/usn/asm/machineI/uyk43/CDRadarObservationStateTest.kt`
7. `src/test/kotlin/mil/usn/asm/network/RadarEnabledMessageTest.kt`

The checkout was clean before the report was written. Build outputs are ignored; no production, test, resource, archive, shared ledger, ADR, or policy file was edited during QA. This report is ready for primary review and integration; QA does not itself accept/integrate ENG-080 or authorize a game run.
