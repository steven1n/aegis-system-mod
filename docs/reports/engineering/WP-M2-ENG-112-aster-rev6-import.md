# WP-M2-ENG-112 — ASTER REV6 formal mesh import

Status: implementation complete; build and test evidence recorded below. Runtime rendering remains unobserved.

## Scope and provenance

Imported exactly the two formal `ROOT_WHITE` entries from `/Users/akiyama/Downloads/ASTER_15_30_REV6_GEOMETRY_FIX.zip` (archive SHA-256 `70f847ef1d6ccd8705de52421a07791cabd6ad1942bc4158d4072c30a605a43f`). The imported files and exact source hashes are:

| Model | Source entry | SHA-256 |
| --- | --- | --- |
| `ASTER_15.obj` | `ASTER_15_White.obj` | `80934a197899f41db2a4834eba7079ffdd6e7fad5d9c0c1b18b16d5ee125fb93` |
| `ASTER_30.obj` | `ASTER_30_White.obj` | `38a115aa6b6da17a905e54e5fa643864733f0347c13e913f8f0e58b6720eb781` |

The two replacements retain 2,049 vertices, 1,776 faces, 3,336 triangles, 41 group sections, 17 unique group names (18 parser names with the object alias), and the prior source bounds/origin. All non-face lines are byte-identical to REV5. Exactly the six intended groups have face-corner tokens reversed, with UV indices remaining attached to their original vertex corners:

| Group | Faces per model |
| --- | ---: |
| `01_Radome_shell` | 216 |
| `02_Dart_shell` | 288 |
| `03_Booster_shell` | 264 |
| `04_Seam_collar` | 144 |
| `13_Nozzle_outer_shell` | 72 |
| `14_Nozzle_mouth_annulus` | 24 |

The other 11 unique group names are unchanged. There are no explicit `vn` records; the production OBJ parser's facet-normal fallback is exercised by regression tests: the five exterior groups comprise 1,968 triangles with positive radial normals; the 48 mouth-annulus triangles face +X; and the 48 nozzle-recess triangles keep their inward radial normals. The mesh remains white and textureless. No MTL, texture, or `GroundClearance_Test_0p015` variant was imported. The -90-degree model-axis pose, computed ground offset, and physical unit-block collision are unchanged; no pose shift or collision fix is claimed.

The provenance JSON retains the REV5 input hashes (`0f5ce7ccba2e8710ddb097712ed675df85bef8bbb3aa8055d1cf13e5bb4d898c` and `3db194741ceff7395fdb311eb904effe33bad344f6e7579a40b5982df816988c`) as history.

## Verification

- A new outward-facet regression was run against the unchanged REV5 assets first and failed at the expected first exterior triangle (`ASTER_15.obj outer triangle 0 must face radially outward`). This establishes the targeted RED behavior.
- After importing the exact REV6 roots, `MissileDisplayTest`, `ModelLoaderTest`, and `RegistryBlockTest` all passed using Azul JDK 8 at `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.
- Focused XML totals saved before the required clean build: 28 tests, 0 failures, 0 errors, 0 skipped (display 5, model loader 11, registry 12).
- A source-line comparison verified byte-identical non-face lines and exact reversed vertex/UV corner tokens in precisely the six listed groups for both models. Hashes match the two formal root entries above.
- No native Minecraft/OpenGL launch or visual inspection was performed (`NOT RUN`). Automated GL call-state tests and CPU pose/bounds tests are inherited coverage only; they do not establish hardware rendering or acceptance of a visual appearance.

Full `./gradlew clean test assemble --no-daemon` completed successfully with exit code 0. XML totals: 84 suites, 410 tests, 0 failures, 0 errors, 0 skipped. Gradle reported `BUILD SUCCESSFUL` and `20 actionable tasks: 15 executed, 5 up-to-date`; `clean`, `test`, `reobf`, `shadowModJar`, `copyShadowedJar`, and `assemble` all completed. Packaged model count remains 60. Artifact SHA-256 values:

| Artifact | SHA-256 |
| --- | --- |
| `Aegis-System-Mod-0.0-dev.jar` | `8b5f81ce404fe17bd0861e83d68883cf40525d84fa2ae527a061274680187b60` |
| `Aegis-System-Mod-0.0.jar` | `ec98bbb398c9050f661cf1477fe082c7dbc88b4850f79ffa8e7d3289c8d1c672` |
| `Aegis-System-Mod-0.0-sources.jar` | `835b7faa73440b2e43c7fe72cc26ecf10cfc263fb9fc6b8c09b70ea2c654f067` |

`git diff --check` passed. Build warnings include pre-existing and adjacent Kotlin/Gradle deprecation warnings; they did not fail this build. Only the two ASTER OBJ files, the display regression test, this provenance JSON, and this report are in scope. Native client/rendering remains `NOT RUN`.
