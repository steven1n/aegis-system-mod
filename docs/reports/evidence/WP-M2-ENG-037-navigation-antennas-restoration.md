# WP-M2-ENG-037 — STR / TACAN restoration evidence

## Disposition

Implementation frozen at `575faf6e4c7efc6b29f2bdb3082612c448ebf767` on 2026-10-06 in isolated
`Aegis-System-Mod-wp-m2-eng-037`, branch `codex/wp-m2-eng-037`, base `0af7d68`.
Scoped implementation uses `gpt-6-sol` / high; primary owner alone maintains this report,
shared ledgers and integration. Separate Sol/high QA-038 accepted the scoped automated gate;
primary owner fast-forward integrated unchanged source plus report-only `bf78b70` to main.
The user returned `验证通过 给我报告目前情况` on 2026-10-06, giving overall product acceptance.
This is separate from independent automation and not individually measured visual evidence.

## Authority and source map

User `保留` on 2026-10-05 approves ARCH-036 / ARCH-023's STR/TACAN-only exception:
metadata flag 2 → one inherited Block schedule → existing Cable dirty notification. No recurring
work, communication business, logical ports or custom persistence is admitted. ADR-007's exact
catalog identities and other prohibitions remain unchanged.

Archive root: `/Users/akiyama/IdeaProjects/ASM-Recovere`. Original `original/ASM.jar` SHA-256:
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
All eight clean sources and eight studied notes were read in the architecture phase; bytecode
findings and five byte-identical original assets are recorded in ARCH-036.

| Active classes | Exact clean-source inputs | Exact studied-document inputs |
|---|---|---|
| `strAntena/BlockSTR,TileSTR,STRModel,STRRenderer` | `decompile_clean/asm/machineO/strAntena/`, same four names `.kt` | `reading_material/machineO__strAntena/`, same four names `.md` |
| `tacan/BlockTACAN,TileTACAN,TACANModel,TACANRenderer` | `decompile_clean/asm/machineO/tacan/`, same four names `.kt` | `reading_material/machineO__tacan/`, same four names `.md` |

Per-method map: Block constructor/singleton → exact names/tab/icons/material; getInfo → White
physical declaration; `func_149689_a` → float-facing formula / metadata / schedule / dirty;
hasTileEntity / `func_149915_a` / `func_149686_d` / `func_149662_c` / `func_149645_b` →
Tile factory and render flags. Tile constructor/setter → immutable enabled=true, channel=1,
original repeated ±40 wrap; getRenderBoundingBox → original render-only AABB.
STR `func_145844_m` / onDataPacket → inherited structural Tile NBT, S35 action 1 / read compound;
TACAN declares neither and retains inherited null. Neither persists channel or enabled state.
Model loadModels/render → original MQO / wgb texture / whole renderAll; Renderer `func_147500_a`
and loadModel → client delegation/preload. Original ModAegisSystem registry source confirms
`STRBlock` / `TileSTR`, `TACAN` / `TileTACAN`. Short studied notes enumerate some methods only;
their bodies are confirmed by source and bytecode, not inferred from titles.

## Bounded compatibility glue

- Current `mil.usn.asm` packages and normalized `asm:` domain, retaining original local identities.
- SRG/decompiler syntax adapted to current Kotlin/Forge methods without guessed semantics.
- Physical getInfo uses existing `ICableConnectableBlock.getConnectableInfo(Vec3I)` seam.
- `canUpdate=false` prevents the current Tile base's business/init ticking; no new lifecycle owner.
- Existing DirectionModelParallelLoad/cache/GL guard supplies live metadata (accepted KI-008),
  reload-aware lookup and exception-safe rendering. No shared model API/cache changes.
- Client type guard/preload uses the existing renderer binding seam. No resources or item renderer.
- Existing TickEventManager dirty flags stay unchanged and do not create logical membership.

Original render-only bounds remain STR `(-.655,0,-.655) → (.655,3,.655)` and TACAN
`(-.3,0,-.3) → (1.3,4,1.3)`. Do not recenter STR or enlarge physical unit collision/selection.
Original non-null STR NetworkManager argument is retained; TACAN does not gain STR's S35 override.

## Verification / integration

Implementation JDK8 automation PASS. Independent QA-038 reproduced focused 22/22 and full
40 suites / 222 tests / zero failures, errors or skipped, exit 0; source/package/common-side audits
PASS. Fresh dedicated discovery stopped at EULA; no full world startup. Primary owner read both
worktrees' XML totals and final hashes. The QA report was reviewed completely before integration;
see `WP-M2-QA-038.md` for independent commands and final package identity. Reading XML alone
is not an independent build; the separate QA worktree reproduced the commands.

Initial implementation focused run: 21/22; an exact Double-list equality assertion represented
`4 - 0.655` differently from literal `3.345`. Production retained the original expression; only
the bounding-box test assertion changes to tolerance `1e-12`. Final focused rerun exit 0, 22/22.
Focused command: `./gradlew test --tests '*NavigationAntennaCatalogTest' --tests '*RegistryBlockTest'
--tests '*ModelLoaderTest' --no-daemon`.

- Full `./gradlew clean test assemble --no-daemon` exit 0: 40 suites / 222 tests / zero failures,
  errors or skipped; 20 tasks, 15 executed / five up-to-date. Azul/Zulu JDK8 `1.8.0_502`,
  Gradle 7.6.6 / Kotlin 1.7.0. Implementation evidence, not independent QA or runtime acceptance.
- Thirteen authorized paths only (428 insertions / one deletion); clean implementation worktree
  and exact-base `git diff --check` PASS. No resource changes. Root source review confirms the packet
  difference, original float arithmetic/AABBs, non-ticking Tiles and unchanged shared seams.
- Five asset hashes remain identical to ARCH-036's original-JAR inventory.

| Implementation artifact | SHA-256 |
|---|---|
| dev JAR | `fe34c608f183877882d30ba80f4e16d9fc9c72652a25082dbe707a4bfb68df73` |
| sources JAR | `c032f693ecb791f01476772b4d517f566c343ce96930f920acc4f59200edf5ee` |
| final JAR | `47991d562409b02d3d54a71604a4b1541b41add8ed6b8f71051beee397f0d563` |

Independent final post-probe package is QA-038 `build/libs/Aegis-System-Mod-0.0.jar`, SHA-256
`a8a20fba8d6411c263dfa2c929ebc84b137975e5855be9448f626ecdb78b01b6`.
After runServer regenerated development bytes, QA reassembled successfully (17 tasks, three
executed / fourteen up-to-date). This is packaging verification, not another test run. Integrated
source/test paths are identical to `575faf6`; documentation commits do not alter the candidate.

## Manual product handoff — overall USER ACCEPT, 2026-10-06

The checklist below accompanied the handoff. The user returned `验证通过 给我报告目前情况`;
this records overall acceptance, not separate measurements for every item. QA did not observe the
client visuals and no new client launch/log/test run is asserted by this closeout.

1. Both creative entries and original 2D inventory/hotbar/hand/drop icons.
2. Both original world MQOs / wgb texture, four facings and multiple coexisting instances.
3. White/Black Cable physical joins; Gray-only does not join. No communication business claim.
4. Inherited unit collision/selection and damage-zero drop, not tall visual hitboxes.
5. Save/rejoin and chunk reload preserve identity/facing; F3+T retains presentation.
6. Adjacent UYK/SPY facing/light and OPS-28/SPS-49 smooth-rotation regression.

Real WorldServer queue/vanilla TileTicks instrumentation and completed post-EULA dedicated world
remain NOT RUN unless directly observed. Stub call-order tests do not prove these internal effects.

## Safety

Main-worktree user resource deletion / sounds.json / mcmod.info remain out of scope; five original
assets already match the original JAR, so no resource change is needed. Accepted catalog remains
26/46 logical entries (28 stacks) after overall user acceptance, not 26 complete business runtimes.
All eleven Tier B1 Items and six Tier B2 devices are accepted. No archive write or remote push.
