# WP-M2-QA-113 — ASTER REV6 import

Status: independent asset and automated QA PASS. Native appearance remains NOT RUN.

Candidate: `83c843470ddb2515d743013695f238c49a593de7`, based on `60066961f40929be1ea8e72fea82251794b48f6d`. The detached worktree was tracked-clean before QA.

## Acceptance matrix

| Criterion | Result | Evidence |
|---|---|---|
| Correct input ZIP and exact ROOT_WHITE entries | PASS | Read-only ZIP SHA-256: `70f847ef1d6ccd8705de52421a07791cabd6ad1942bc4158d4072c30a605a43f`. Selected only root `ASTER_15_White.obj` (`80934a197899f41db2a4834eba7079ffdd6e7fad5d9c0c1b18b16d5ee125fb93`) and `ASTER_30_White.obj` (`38a115aa6b6da17a905e54e5fa643864733f0347c13e913f8f0e58b6720eb781`). Both installed model files compare byte-for-byte with those entries. The archive also contains colored and `GroundClearance_Test_0p015` variants; neither was selected. No README or archive script was executed. |
| REV5-to-REV6 geometry delta | PASS | Compared both active files directly with the prior Git blobs at `6006696`. All non-face lines are identical, preserving every vertex, UV, origin, bounds, group declaration, and other metadata. Each model has 1,008 face records reversed in exactly six groups: `01_Radome_shell` 216, `02_Dart_shell` 288, `03_Booster_shell` 264, `04_Seam_collar` 144, `13_Nozzle_outer_shell` 72, and `14_Nozzle_mouth_annulus` 24. Each corner token is reversed intact, preserving its vertex/UV association. The other 11 group names and all their faces are unchanged. |
| Geometry and parser-normal contract | PASS | Both files retain 2,049 vertices, 1,776 faces, 3,336 parser triangles, 41 ordered group sections, 17 unique group names, and 18 parser names including the initial object alias. Neither file contains `vn` records. The focused regression exercised the compiled `ObjParser`: 1,968 exterior triangles have positive radial normals; 48 nozzle-mouth triangles point +X; and 48 nozzle-recess triangles retain inward radial normals, for both models. Independent raw fan-triangulation of the REV5 Git blobs found the first exterior facet radial value negative (`-3.91356e-07`), corroborating the targeted prior RED result. |
| Scope and historical preservation | PASS | Relative to the prior source, only five paths changed: the two ASTER OBJ files, `MissileDisplayTest.kt`, `aster-provenance.json`, and the ENG112 report. No production Kotlin, OBJ parser/API, renderer, pose/bounds, collision, registry, metadata, NBT, packet, icon, PNG/MTL, or other model resource changed. Provenance retains both REV5 hashes and states that the ground-clearance variant was not imported. |
| Packaged model set | PASS | QA-built JAR contains 60 OBJ resources. Packaged ASTER entry hashes equal both verified ROOT_WHITE hashes. |

## Verification

- Azul OpenJDK `1.8.0_502` was selected explicitly through `JAVA_HOME` and `PATH`.
- Focused command: `./gradlew test --tests mil.usn.asm.display.MissileDisplayTest --tests mil.usn.asm.modelLoader.ModelLoaderTest --tests mil.usn.asm.registry.RegistryBlockTest --no-daemon` — exit 0; 28 tests across 3 suites, 0 skipped/failures/errors. XML was preserved at `/tmp/qa113-focused-xml-before-clean/` before the clean gate.
- Full command: `./gradlew clean test assemble --no-daemon` — exit 0; 84 suites / 410 tests / 0 skipped / 0 failures / 0 errors; 20 tasks, 15 executed and 5 up-to-date.
- QA-built artifact hashes: dev JAR `c26691d99e8e432ec95436b5701bb4f9addaf240b0d4860dd9bf08bf4ee3ef6d`; reobfuscated JAR `064fd41d98507a5cec49fad7f69f5f37910fe765117b22bd53973dc10a3ff96f`; sources JAR `6b241285685eda266ede3ec2a31892db3bec9b429ad639a5d428209f4100fbbc`.
- The ENG112 author report records different artifact hashes (`8b5f81ce…`, `ec98bbb3…`, `835b7faa…`). This QA worktree did not contain the author-built artifacts for byte comparison; the QA-produced hashes and independently checked package contents are recorded above.
- `git diff --check` passed for the source candidate. Native Minecraft/OpenGL appearance, F3+T, multiplayer, save/rejoin, and performance remain **NOT RUN**.

## Unresolved limits

The asset-only winding update does not change physical unit-block collision, pose, or ground offset. KI-024/full-size collision remains untouched. Mouth-ground coplanarity remains unchanged; this QA did not A/B test or confirm whether that contributes to observed depth flicker. No conclusion that the broader ground-clearance or collision concern is resolved, and no new user visual acceptance, is claimed.
