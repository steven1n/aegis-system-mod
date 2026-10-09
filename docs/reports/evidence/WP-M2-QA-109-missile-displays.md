# WP-M2-QA-109 — Missile visual displays

Status: independent source and automated QA PASS; native visual acceptance pending.

Candidate: `7dac6cb200b6e38451ec52dd1bd097e2ba227f22` (merge of source `36a06bd78f7060fa685e58e862d4764e34ce3cac` and the primary's current rules/count correction). Worktree was detached and tracked-clean before QA.

## Independent acceptance matrix

| Criterion | Result | Evidence |
|---|---|---|
| Six additive creative display identities; one shared Tile ID; original manifest order and identities retained | PASS | `MissileDisplayCatalog` contains ASTER 15/30, SM-2 Block 3B/4, SM-3 Block 1A, and Tomahawk. `TileMissileDisplay` is registered once as `TileMissileDisplay`. Direct comparison with the candidate's first parent confirms `RegistryBlock.blockRegistrations` is byte-for-byte unchanged; the new hook is after the frozen manifest and Cable registration. Focused `RegistryBlockTest` passed 12/12; display test passed. |
| Passive exhibit contract | PASS | Tile has a public no-argument constructor, `canUpdate() == false`, no declared fields or custom NBT/data-packet/update methods, and no Cable interface. Block placement changes only vanilla metadata on the server. Source has no weapon, entity, GUI, recipe, power, or port behavior. Physical Block collision/selection remains the inherited unit cube. |
| ASTER provenance, byte identity, parser counts, and repeated sections | PASS | Read-only input files in `/Users/akiyama/Downloads/ASTER_15_30_REV5_TEXTURED_OBJ` match the copied `ASTER_15.obj`/`ASTER_30.obj` byte-for-byte. SHA-256 values are `0f5ce7ccba2e8710ddb097712ed675df85bef8bbb3aa8055d1cf13e5bb4d898c` and `3db194741ceff7395fdb311eb904effe33bad344f6e7579a40b5982df816988c`. Direct inventory and parser tests confirm 2,049 vertices, 1,776 faces, 3,336 triangles, 41 ordered `g` sections, 17 distinct group names, and 18 names when the initial OBJ object alias is included. Every section has triangles and the renderer calls `renderAll()`. |
| Asset inventory and prior missile presentation | PASS | Active model directory and packaged JAR each contain 60 OBJ files and zero MQO files. All 58 pre-existing OBJ assets and the original conversion/name manifests are unchanged; only the two ASTER files are added. Existing missile Item code/icons and the four pre-existing missile display OBJ files are unchanged. |
| Source extrema, poses, ground placement, facing, and render culling | PASS | Independently inventoried every `v` record in all six models. Each min/max matches the source bounds in `MissileDisplayKind`, including the full-precision SM-2/SM-3/Tomahawk extrema. Reviewed the GL operation order against the CPU transform: ASTER Z−90° (source nose X=0 reaches the top, tail maximum X reaches ground), SM meshes retain Y, and Tomahawk X+90° maps its long Z axis vertical. `MissileDisplayTest` parses every actual vertex for all six models, all four metadata facings, ground minima and culling containment; all four display tests passed. |
| Flat Block icons, labels, and registry/client separation | PASS | Blocks inherit the vanilla iron-block icon; no new item renderer exists. English and Japanese labels explicitly say “Visual Display (No Weapon Function).” Pre-init uses a separate catalog hook; renderer binding and model preload are inside `ASMClientProxy`'s existing client-init path. Common Block/catalog/Tile/geometry files have no client or LWJGL imports; the TESR is `@SideOnly(Side.CLIENT)`. |
| GL state ownership | PASS, source/seam only | Renderer captures the active texture unit, selects the default texture unit before disabling texture sampling, pushes all attributes and MODELVIEW, draws all groups, and restores matrix, attributes, and original active unit through nested `finally` blocks. The recording seam test passed both successful and throwing draws. This does not exercise a native OpenGL context. |
| Original catalog count | PASS | Six visual extensions remain separate from the accepted original `35/50` catalog count; no catalog manifest or original Item registration changed. |

## Verification

- Explicit Azul OpenJDK `1.8.0_502` selected through `JAVA_HOME` and `PATH`.
- Focused command: `./gradlew test --tests mil.usn.asm.display.MissileDisplayTest --tests mil.usn.asm.modelLoader.ModelLoaderTest --tests mil.usn.asm.registry.RegistryBlockTest --no-daemon` — exit 0, 27 tests across 3 suites, 0 skipped/failures/errors. Focused XML was copied to `/tmp/qa109-focused-xml-before-clean/` before the clean gate.
- Full command: `./gradlew clean test assemble --no-daemon` — exit 0; 20 tasks, 15 executed and 5 up-to-date; XML totals 84 suites / 409 tests / 0 skipped / 0 failures / 0 errors.
- QA-produced reobfuscated JAR `build/libs/Aegis-System-Mod-0.0.jar`: SHA-256 `f463ba6ebf9b1ca39964ab3102f21465e8c810593dc37f29e662a3ae0497968d`. Packaged resource checks confirm all 60 OBJ files, both exact-case ASTER paths, the six display classes and both language files.
- The author report records JAR SHA-256 `e652ca8e4ad1f972aaf10df129324c5b6f579c711a9fa58401e8fa94da9062aa`; the independently rebuilt JAR hash differs. Both packages contain the required display classes and all 60 OBJ assets. This report records the QA-produced hash; no author artifact was available in this worktree for byte-level comparison.
- `git diff --check HEAD^ HEAD` passed. Source review confirms only the expected additive display feature paths, pre-init/client-init hooks, labels, ASTER provenance/assets, display tests, and asset-count test update in the candidate diff. No production/test/input files were changed during QA.

## Limits and remaining review

Actual Minecraft appearance, F3+T in a live client, live metadata replication, placement spacing, save/rejoin, multiplayer, dedicated-server startup, and performance are **NOT RUN**. No game or world was launched or changed. The recording GL seam is not native GL evidence. The full build reported Kotlin warnings, including unnecessary non-null assertions in `MissileDisplayGeometry.renderBounds`; they did not fail compilation or tests and were not edited under this read-only QA scope. No product-level visual acceptance is claimed.
