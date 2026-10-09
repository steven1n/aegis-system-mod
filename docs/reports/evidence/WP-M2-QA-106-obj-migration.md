# WP-M2-QA-106 — Independent OBJ migration qualification

Status: PASS for source, converted assets, automated verification, and packaging at frozen candidate
`1b51036b6d3dc831efb4723b76aff573cb88a6ea`. This report is independent QA evidence, not native visual
or product acceptance. Worktree was detached and clean before verification. No production source,
test, asset, tool, shared ledger, archive, save, or user resource was changed.

## Acceptance matrix

| Criterion | Result | Evidence |
| --- | --- | --- |
| Exact mapping: 45 MQO conversions + 13 existing OBJ byte-preserving renames; 58 active OBJ and no active MQO | PASS | `names.json` has 58 unique outputs; independent filesystem inventory found 58/58 exact case-sensitive mapped names, no unmapped OBJ, and zero MQO. Conversion manifest SHA-256 `edad63f09fc05822b244461597d174e38879af16f221492e677e1ad187478680`. |
| Converted geometry/group/corner parity against the pinned original parser | PASS | Separate Java 8 reflection harness invoked production `ObjParser` and the unchanged offline `MqoParser` (`03ced277e46f159d43f79473c2be7e71ce338984ba27c594bf74c3c9e0732a7e`) using MQO bytes read from baseline `dd711587e9995f10a6dc6cc74c2e73f735d20989`. All 45 models matched ordered group names, positions, global vertex offsets, triangle order/indices, per-corner UVs and normals by raw Float bits: 119 groups, 62,692 vertices, 91,999 triangles, 275,997 corners. Empty `OTO_127_CARTRIDGE.obj` group `obj6` remains present. |
| Conversion and manifest reproducibility | PASS | Two fresh converter runs produced identical bytes for all 58 outputs and the manifest. Both reported 45 conversions, 13 preserved renames, 119 groups, 62,692 vertices, and 91,999 triangles. Manifest SHA-256 matches the committed manifest above. |
| Runtime path migration and existing presentation ownership | PASS (static/source review) | Twenty direct OBJ resource names resolve from current model callers; ClearBoard expands its existing three-variant selector to three OBJ resources, for 23 runtime meshes. Source diffs change model resource paths and the `MetasequoiaObject`→`ObjModel` API type where needed. Review found no transform, group selection, texture binding, icon, business, registry, side, threading, light-pass, cache, or reload-owner changes. |
| No global Forge OBJ handler override; common/client isolation | PASS (static/source/package review) | No `registerModelHandler`, `OBJLoader`, or `AdvancedModelLoader` use exists in current Kotlin. `ObjModel`, `CustomModelLoader`, and `DirectionModelParallelLoad` are client-only; only `ASMClientProxy` initializes the loader. CPU parser/data types have no Forge or Minecraft dependency. Both runtime JARs omit the old MQO loader/model classes and the offline converter/parser. |
| Existing image, audio, and JSON resources unchanged | PASS | SHA-256 comparison against baseline covered 113 PNG/OGG/JSON files under `assets/asm`; zero missing or changed files. |
| JDK 8 focused and full clean package gates | PASS | Results below. |

## Verification results

Azul OpenJDK `1.8.0_502` was selected explicitly through `JAVA_HOME` and `PATH`.

- Focused command: `./gradlew test --no-daemon --tests 'mil.usn.asm.modelLoader.*' --tests 'mil.usn.asm.machineI.cicClearBoard.ClearBoardCatalogTest' --tests 'mil.usn.asm.weapon.ciwsBlock1B.CIWSPresentationTest'` — exit 0; 5 suites, 28 tests, 0 failures, 0 errors, 0 skipped. It ran twice: the pre-clean run reported 12 tasks (11 executed, 1 up-to-date); its XML was later removed by `clean`. The post-clean canonical repeat reported 12 tasks (1 executed, 11 up-to-date); its retained XML is under `/tmp/wp-m2-qa106-focused-xml`.
- Full command: `./gradlew clean test assemble --no-daemon` — exit 0; 83 suites, 405 tests, 0 failures, 0 errors, 0 skipped; 20 tasks, 15 executed and 5 up-to-date; 2m11s. Its separate XML snapshot is under `/tmp/wp-m2-qa106-full-xml`.
- `git diff --check` — exit 0. Candidate source remained at the frozen SHA throughout verification.
- Runtime `build/libs/Aegis-System-Mod-0.0.jar` SHA-256: `1fb87f00db8ea12454c4377e3b9154201080fd4d3a73b4f35bd0843ea1cea0ff`.
- Runtime `build/libs/Aegis-System-Mod-0.0-dev.jar` SHA-256: `fa77929ff282085055938d2b60aaa4328b3ecf8f437cbfc0b0c26e08dc8cbf83`.
- Both runtime JARs contain exactly 58 `assets/asm/models/*.obj`, zero MQO model assets, no `MqoModelLoader` or `MetasequoiaObject` classes, and no offline conversion tool/parser classes.
- The model files total 22,481,046 bytes versus 6,678,735 baseline MQO/OBJ bytes. The increase comes with explicit per-corner OBJ records; no rendering or loading performance conclusion is made.

## Source and bytecode evidence

The checked-in conversion manifest pins the 58-way mapping and the SHA of the offline parser copy.
The converter independently re-read the exact baseline Git blobs and generated matching outputs on
both runs. The runtime parity harness exercised the compiled production OBJ parser itself rather
than using the converter's readback routine.

The independent parity harness source is `/tmp/wp-m2-qa106-parity.yjpwwh/Parity.java`, SHA-256
`4735c99c267553918ba2d87287afd8693cde7b4921fccfd63aaad23cc5b22275`. Its preserved output is
`/tmp/wp-m2-qa106-parity.yjpwwh/output.txt`, SHA-256
`6bb1f503a469f3a086155eb2b5a73d3979ff34088170713003f66c90c5b1febb`. The classpath used the
harness directory, production Kotlin classes, offline migration-tool Kotlin classes, and Kotlin
1.7.0 stdlib at these exact paths:

```text
/tmp/wp-m2-qa106-parity.yjpwwh:/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-qa106/build/classes/kotlin/main:/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-qa106/tools/model-migration/build/classes/kotlin/main:/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib/1.7.0/a5f42c684ad9003160ef0d0f693ecf0ba7b13549/kotlin-stdlib-1.7.0.jar
```

Exact Azul JDK 8 compile and execution commands:

```sh
export JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
javac -cp '/tmp/wp-m2-qa106-parity.yjpwwh:/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-qa106/build/classes/kotlin/main:/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-qa106/tools/model-migration/build/classes/kotlin/main:/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib/1.7.0/a5f42c684ad9003160ef0d0f693ecf0ba7b13549/kotlin-stdlib-1.7.0.jar' -d /tmp/wp-m2-qa106-parity.yjpwwh /tmp/wp-m2-qa106-parity.yjpwwh/Parity.java
java -Dqa.root=/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-qa106 -cp '/tmp/wp-m2-qa106-parity.yjpwwh:/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-qa106/build/classes/kotlin/main:/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-qa106/tools/model-migration/build/classes/kotlin/main:/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib/1.7.0/a5f42c684ad9003160ef0d0f693ecf0ba7b13549/kotlin-stdlib-1.7.0.jar' Parity
```

The original archive renderer evidence was reviewed for `MetasequoiaObject`, `Face`, `GroupObject`,
`CustomModelLoader`, OPS-28, SPS-49, ClearBoard, and CIWS model group/transform ownership. The model
caller diff retains those existing presentation branches while replacing mesh paths and adapting
the mesh type.

JDK 8 `javap -p -c` inspection of Forge 1.7.10 build `10.13.4.1614` confirmed the technical
disposition in ADR-018:

- `net.minecraftforge.client.model.obj.Face.addFaceForRender(Tessellator)` delegates with UV offset
  `0.0005f`; the overload sets one face normal before emitting vertices and does not use the
  per-corner `vertexNormals` array for emission.
- `WavefrontObject`'s group/object pattern is `[\\w\\d\\.]`-based and rejects `$body`.
- Two-argument `ResourceLocation` stores the resource path as supplied; its one-argument form
  lowercases the domain while retaining the path. Exact uppercase model path casing is therefore
  required in the existing callers and asset names.

## Limits and disposition

Native OpenGL output, appearance, rotations, OPS/SPS animation, lighting in-game, resource reload
under F3+T, performance, multiplayer, and dedicated-server/client behavior are **NOT RUN**. No game
or server was launched. The source/package QA result does not make any of those runtime claims and
does not constitute a new user product acceptance.

QA disposition: **PASS** for the frozen source/asset/package criteria in WP-M2-QA-106; native visual
and runtime acceptance remains outside this verification.
