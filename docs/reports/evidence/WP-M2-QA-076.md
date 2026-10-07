# WP-M2-QA-076 — Independent UYK selector and radar relay QA

- **Date:** 2026-10-07
- **Role:** Independent, read-only QA; distinct from the source author
- **Candidate:** `92ceec9c4c45ab271530694b11537543de5d15fe`
- **Base:** `9c1b77e625c3a4f1023a3475407afc5192de17a1`
- **Worktree:** `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-076`, branch `codex/wp-m2-qa-076`
- **Authority read:** root startup/GUI/network/Forge lifecycle guidance, ADR-012 and ARCH-072/073/074, full current ENG-075 contract from the main checkout, archive AGENTS/MIGRATION, and the named original sources/notes. The archive and `decompile_clean/` were read-only.

## Result

**Automatic/source/package QA: PASS.** Both prescribed Java 8 test runs and assembly completed successfully. I found no production defect in the frozen six-path candidate. This is an independent automated/source/package result, not native game acceptance.

The exact source-to-evidence mapping reviewed was:

- Original `UYK43GUI`/`UYK44GUI` constructors, mode lists, button coordinates, radio mask 6, `onModeClicked`/`onChangeMode` callbacks, and selected-click-to-None behavior map to `TileModeSelectionGui.kt` and its client-local state helper. The original routes use the existing guarded 73/74 message paths; no local Tile mode assignment or direct Power button remains.
- Original `SPY1DElement` text lambda, `TileUYK43_SPY1D.spy1DAng`, metadata-producing lambda, and `KotlinUtil.bitSetFromIndices` map to the local metadata `BitSet` projection. The production projection requires accepted/connected ports, a valid peer in the same world, a loaded position, and identity with the installed Tile. It shows a loaded-peer scope note.
- Original `TileUYK44SurfaceRadar` Gray `cdPort` constructor and `TileUYK44.info` Gray+White capability map to the two paired changes in that existing Tile file. Radar-to-bridge remains White; Black physically carries both.
- The changed GUI implementation uses the existing OnOff texture/edge-react widget path and Unicode font renderer. Current routed GUI constructor classes and handler remain unchanged. The base GUI adapter constructor shape is not asserted as a supported external subclass ABI, as clarified by ENG-075.

Original binary provenance was checked read-only: `/Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar` hashes to `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`. Azul Java 8 `javap -p -c` independently shows `SignalKind.Gray` in the original SurfaceRadar constructor and mask 6 in both original radio constructors. For the SPY lambda's invokedynamic metadata accessor resolution, I reviewed ARCH-072's accepted `javap -v` reconciliation and matching archive notes; this QA run did not independently reconstruct that bootstrap target. These agree with the contract's source mapping; I made no archive changes.

The callback test passes a real `GuiButton` object through the helper dispatch closure, and the source-wiring audit ties `actionPerformed` to that dispatch and its request callback. This does not execute a native `GuiContainer.actionPerformed` input event or a server window; those remain outside automatic evidence.

## Verification

Runtime was Azul Zulu Java `1.8.0_502` at `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.

| Command | Exit | Result |
| --- | ---: | --- |
| `./gradlew test --tests '*UYKModeSelectionGuiTest' --tests '*UYK43Test' --tests '*UYK44Test' --tests '*UYK43ModeLifecycleTest' --tests '*CableCommunicationIntegrationTest' --tests '*CableGeometryTest' --tests '*CableStateCodecTest' --tests '*NormalPowerGraphTest' --tests '*UYQ21PowerSecurityTest' --tests '*UYQ21RuntimeTest' --tests '*NetworkSecurityTest' --no-daemon` | 0 | XML: 11 suites, 81 tests, 0 failures/errors/skips |
| `./gradlew clean test assemble --no-daemon` | 0 | XML: 53 suites, 289 tests, 0 failures/errors/skips; 20 actionable tasks, 15 executed and 5 up-to-date |

The full count is 8 above the inherited 281-test baseline: the candidate adds six GUI tests, one cable integration test, and one graph/lifecycle test. The prior White-relay graph case is updated in place to assert the accepted Gray relay behavior. The legacy Forge/Kotlin build emitted existing warnings, but no compile/test/assembly error.

Packaged JAR: `build/libs/Aegis-System-Mod-0.0.jar`, SHA-256 `f39d9d0f6bd17af191a6f45d123f5ba280c5eaf9e52d0aceb2dbf2234395cf5b`. The archive contains `TileModeSelectionGui`, `UYKModeSelectionState`, and `TileUYK44SurfaceRadar` classes, plus the existing UYK models and `widgets2.png`. No resource path changed in the candidate diff. The changed files are exactly the three permitted production files and three permitted test files; there are no production deletions or changes to IDs, policies, packet codecs, or common widgets. `git diff --check` passed.

## Acceptance criteria

| # | Status | Evidence and limit |
| ---: | --- | --- |
| 1 | **PASS** | Layout/labels/ordinals, selected toggle to None, disabled/unknown button rejection, refresh without send, no direct Power hook, and source request wiring checked by the GUI tests and source review. Palette/draw path matches the source contract. Native appearance/input remains unobserved. |
| 2 | **PASS** | Tests cover missing/unloaded/wrong-world/wrong-family/invalid/replaced Tile resolution and selected-state request mapping. The actual Forge container/window/server callback chain was not run. |
| 3 | **PASS** | Metadata index `BitSet`, duplicate collapse, invalid-face filtering, unloaded peer loss, world/installation/connection guards, and exact source line/scope notice are covered or inspected. This is client-loaded projection, not authoritative server inventory. |
| 4 | **PASS** | Physical cable integration proves White sensor and Gray relay legs, Black dual-signal relay, and rejection of the old White-only relay. Installed graph coverage also verifies the surface radar leg. These are fixtures, not a saved-world migration test. |
| 5 | **PASS** | Installed graph tests exercise the actual C&D antenna/power membership; mode-to-None cleanup, old-peer retirement, later replacement/reconnect, and loaded target route are covered by focused tests. Retained metadata fixtures are not native Anvil save/reload evidence. |
| 6 | **PASS** | Focused/full existing Packet 96 codec/order/clear, packet policy/security, mode lifecycle, and normal graph suites pass. Frozen source diff does not touch packet IDs/sides, security policy, registry, enum ordinals, NBT declarations, or phase owners. |
| 7 | **PASS** | Exact Azul JDK 8 focused and full clean test/assemble commands exited 0; XML counts, task counts, JAR hash/path presence, source scope, resources, and diff check recorded above. Current 289 tests exceed the inherited 281 baseline by the eight added tests. |
| 8 | **PASS (scope boundary); runtime NOT RUN** | The requested automated gate did not claim new product acceptance. Native GUI/GL, native window state/input, actual world save/rejoin, packet timing, multiplayer, dedicated server, and performance matrix are **NOT RUN**. Old White relay replacement remains a manual user world action. Accepted catalog remains 33/50 logical entries and 35 stacks. |

## Exact changed-path scope

1. `src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt`
2. `src/main/kotlin/mil/usn/asm/gui/UYKModeSelectionState.kt`
3. `src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44SurfaceRadar.kt`
4. `src/test/kotlin/mil/usn/asm/cable/CableCommunicationIntegrationTest.kt`
5. `src/test/kotlin/mil/usn/asm/gui/UYKModeSelectionGuiTest.kt`
6. `src/test/kotlin/mil/usn/asm/machineI/uyk43/NormalPowerGraphTest.kt`

## Limits and handoff

Native GUI/GL, native `GuiContainer.actionPerformed` and server-window ordering, packet timing, actual saved-world persistence/rejoin, multiplayer, dedicated-server startup, and performance are **NOT RUN**. No game, EULA, world, archive, shared ledger, or main-worktree resource was changed. GUI empty/unknown peer presentation must not be read as a server-confirmed absence. The known public base GUI subclass ABI question is outside this package and was explicitly left unclaimed by the contract; public routed GUI constructors and IDs remain in-scope and unchanged.

The source checkout remained at candidate SHA `92ceec9c4c45ab271530694b11537543de5d15fe` after verification. This QA result is ready for primary review; it does not itself integrate or product-accept ENG-075.
