# WP-M2-QA-090-R1 — independent USC-42 requalification

- **Result:** automated/source QA PASS for frozen candidate `7dfa8ed0c315cfb2aacb1d0bd72df0a11e932275`; native observations remain NOT RUN. This does not accept/integrate the source or advance product counts.
- **Base:** admission `211deec4c7e780e464ef8e960fd4c5fd7d245e94`. Prior frozen candidate `4b195365355453b28bfff3980cc5176720b7ae69`; implementation source `5181cc1f09d1b5147a56d0a31c3a57c4a4840e18`.
- **Worktree:** `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-090-r1`, branch `codex/wp-m2-qa-090-r1`; clean at start. The full candidate changes exactly the original 26 allowlisted source/test paths (16 production, 10 tests); R1 changes only the two GUI paths below compared with R0.
- **Requested model / effort:** `gpt-6-luna/high`; runtime identity was not independently exposed by available tools.

## Preserved R0 history

The separate old report is `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-090/docs/reports/evidence/WP-M2-QA-090.md`, report-only commit `5266a596b6019daf71c12283b64ab2db383fab5a`. It recorded R0 focused 19 suites/107 tests and full 65 suites/340 tests green, but rejected criterion 6 due to a real bundled-font source-layout overlap. Its built JAR SHA was `038b141b736918d829586bf212536bee8bcbb8fd4b51f9e4933fd2c3164a2765`. R0 report/worktree/JAR were left untouched and not copied into R1. The author-reported R2 history states that two inherited source-string assertions failed before the final fix; that is author-attributed and was not independently reproduced. Final R1 was independently green.

The old finding remains accurate for the old code: the string `Radar client application age: 9223372036854775807 ticks` has Unicode width 209 px and wraps at y=140, colliding with the old SPY power row at y=140. R1 moves only the added support rows and adds a shared source/test layout seam; it does not alter gameplay, packet, NBT, route, or API behavior.

## R1 layout delta and evidence

| Path | R1 change | Result |
| --- | --- | --- |
| `src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt` | Introduces internal `CDObservationSupportLayout` for child width, row step, age text and support coordinates. Production `drawCDTextWithinChild` calls the same wrapper used by tests. Radar age starts y=130; SPY power moved to y=160; SPY age starts y=170. | Protected SPY `(170,40)`, USC `(170,50)`/child `(0,20)`, radar warning `(170,90)`, radar status y=120 and original SPY page rows are unchanged. Added rows do not overlap the preserved positions. |
| `src/test/kotlin/mil/usn/asm/gui/USC42ObservationGuiTest.kt` | Adds a maximum-age Unicode width and layout regression using bundled `glyph_sizes.bin`. | Confirms 65,536 glyph bytes, old 209-pixel width, radar age rows y=130/140, SPY age rows y=170/180, SPY power y=160, <=200-pixel emitted lines, 10-pixel row separation and final rendered row ending by y=189 within child end y=190. |

The regression's glyph formula was checked against Java 8 Forge `FontRenderer.getStringWidth/getCharWidth` bytecode: string widths sum character widths; Unicode mode reads `glyphWidth`; the nibble fallback and half-width formula match the test. Exact Forge binary SHA-256 `a44cdf80fd58f28beb13d07cd9770039c329e819ad79733c06537b73a773baaf`; extracted `assets/minecraft/font/glyph_sizes.bin` SHA-256 `5ea60550bc768960cb1bba0f45103b89ecce439b9669521fd941a215b42a3d4c`. `UnicodeFontRenderer` selects Unicode mode. This is source/font/test evidence only, not native visual observation across game scale, font/language, or resize conditions.

## Independent verification

Environment: Azul/Zulu OpenJDK `1.8.0_502` at `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`; Gradle `7.6.6`.

Focused command run first (exit 0, `BUILD SUCCESSFUL`):

```sh
./gradlew test --tests '*USC42*' --tests '*LinkUscConnectionTest' --tests '*NormalPowerGraphTest' --tests '*UYQ21PowerSecurityTest' --tests '*NetworkSecurityTest' --tests '*NetworkSerializationTest' --tests '*RegistryBlockTest' --tests '*MaterialProvenanceTest' --tests '*ModelLoaderTest' --tests '*CableStateCodecTest' --tests '*CDSpyObservationGuiTest' --tests '*CDRadarObservationGuiTest' --tests '*RadarEnabledMessageTest' --tests '*UYK43ModeLifecycleTest' --tests '*UYK44Test' --no-daemon
```

Focused XML captured before clean full run: **19 suites, 108 tests, 0 failures, 0 errors, 0 skipped**. All six `LinkUscConnectionTest` tests ran, including all-Black; all four `USC42ObservationGuiTest` tests ran, including maximum-age layout regression.

Full command (exit 0, `BUILD SUCCESSFUL`):

```sh
./gradlew clean test assemble --no-daemon
```

Full XML: **65 suites, 341 tests, 0 failures, 0 errors, 0 skipped**. 20 actionable tasks, 15 executed and 5 up-to-date; `clean`, compilation, `test`, `jar`, `devJar`, `reobf`, `shadowModJar`, `copyShadowedJar`, and `assemble` completed. No focused replay after full. The inherited 319 baseline is not a separate R1 run.

Artifact SHA-256:

- `build/libs/Aegis-System-Mod-0.0.jar`: `ed5b20f28eec7d6f16864be4bef366ddcb2d99765a65634475e4b99ac342dc1f`
- `build/shadowing/Aegis-System-Mod.jar`: same SHA as above.
- dev JAR `e746d7d1a746fdfee001fa76f9ac0a9f6c5ff9b696c6d32275d802408d0b1239`; sources JAR `f656eb66ab26601a8f876382284964c0271ae6c1cea88988edce5f3f4e5a1e5b`.

Scope/package checks:

- `git diff --check 211deec..7dfa8ed` emitted no diagnostics; source candidate was clean after build before report creation. Only the 26 frozen allowlisted paths changed against admission. No source/resources/archive/ADRs/contract/shared policy/codec or other docs were changed. Contract SHA-256 remains `34c207f1761051bd844da4d214688c1b2a29faeff22d116ce034bfe1981d7a7b`.
- Original ASM JAR SHA-256 remains `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`. Original JDK 8 `javap` was rerun for `RotateModelTile2`, `Tool`, and the USC callback. Full R0 source/studied-note mapping is preserved in the old report; its source mapping remains unchanged except the two GUI paths above. Confirmed ties include the two-axis AND tick sync, `setTYP` sync, yaw NBT quirk, Tool facing offsets, and USC callback → `TileUYK44DataLINK11.getUsc42Port`.
- Packaged `BlockUSC42` has mapped Forge placement/Tile callbacks and the exact original rock, `USC-42` name and `asm:usc_42` icon. Package contains `usc_42.mqo`, block icon and model texture; their unchanged hashes match original: model `53392cdca3d4cf69d0a5c39af06a9c63453d85f5bfa2b2c5f294db02895aff1a`; icon `b4a2ab81442ee60e58ba315b8d66deda0b33a5b3c98a95af2c84f56ce647aff1`; `wgb.png` `dbbf10747c8ec7caf2b4d05100cb960b51e4de4f8ea09e8576ea2945973a1bc0`.
- Packaged Packet 64 registration is CLIENT-only; the common message constant pool has no `net.minecraft.client` class reference. No 70 or 80–83 registration was added. Existing policy and codec paths are unchanged; no new protocol negotiation or wireless behavior is claimed.
- R1 layout retains only the permitted source/test delta. Normal DataLINK11 Forge init/global server phase publishing remains NOT RUN: its ordinary parent initialization reaches a Forge packet sender requiring `LaunchClassLoader`; test fixtures manually register DataLINK11 and exercise production side-local `SidedParts`. Actual LINK/USC tryInit and parent pending-NBT replacement are exercised. Manual registration is not evidence of ordinary Forge initialization or single registration.

## Frozen criteria disposition

1. **PASS — source/test/package; native placed behavior NOT RUN.** Canonical `asm:USC-42` / `TileUSC42`, original physical/icon/material/placement, four-facing update order, unit bounds/drop source, render-only AABB and full metadata-facing model are preserved. Model is static; no animated or 3D item presentation was introduced. No actual creative, placement, collision/drop or F3+T observation.
2. **PASS — automated/source/package; real Netty/watchers NOT RUN.** Five raw keys, fresh versus absent-NBT defaults, bytecode-confirmed yaw load quirk, AND sync, `setTYP`, exact Tool metadata offsets and Packet 64 NORMAL/ACTS sizes/order/finite/trailing/current loaded identity behavior remain covered. Registration is CLIENT-only; common message has no client-class linkage. No real watcher/Netty run.
3. **PASS with scoped NOT RUN — installed route fixtures.** Production resolver/reset/connect/business seams test White USC, Gray DataLINK11/LINK/C&D legs, Black alternatives, wrong physical kind, replacement/retirement, pending-NBT parent replacement and graph connection. LINK/USC tryInit is exercised. Normal DataLINK11 Forge startup/single registration and global server phase publication stay **NOT RUN**; manually registered fixture is not proof of these gates.
4. **PASS — codec fixture/static compatibility.** Populated Packet 96 category order, old one-slot second-label sensitivity, mirrored restoration and stale-peer cleanup remain covered; codec/ID/framing unchanged. Matching-build-only remains; no live mixed-build handshake.
5. **PASS — automated authorization; live player/network NOT RUN.** Exact USC target in existing seated UYQ path, captured identity/replacement denial, seat/console/world/mode/edit/range/session/rate/graph limits remain covered. No generic `IPower` elevation or policy widening.
6. **PASS — repaired deterministic source layout; native GUI NOT RUN.** Shared production/test layout seam now places maximum checked radar age at y=130/140, SPY power at y=160 and maximum SPY age at y=170/180. Exact bundled Unicode formula, child width, row separation and y=189 bottom bound pass. Original SPY y=40, USC y=50, radar warning y=90, labels/Unknown/no-send-until-qualified/loaded-only/last-received/entry-tracker behavior remain. No native font-fit, GL, resize, scale, language or input observation.
7. **PASS — source scope/regressions/evidence boundaries.** Frozen 26-path allowlist retained, old tests preserved in 341-test full suite, assets and protected shared files unchanged, prior R0 rejection preserved. No product count advancement asserted. Native GUI/GL/real Netty/Anvil/ordinary Forge DataLINK11 init/multiplayer/dedicated/performance remain NOT RUN.

Additional NOT RUN: actual White/Gray/Black Cable placement, live UYQ ON/OFF, C&D/LINK window and input, in-game distance/rate, TileTicks, actual Forge phase lifecycle, save/rejoin, multiplayer, dedicated, performance, and visual/font/GL/resize matrix. No game/server/EULA/world was started or modified. R1 is report-only independent QA and does not integrate or accept implementation; primary review remains required.
