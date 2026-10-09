# WP-M2-ENG-105A — OBJ asset conversion

Status: author implementation and self-verification complete, pending primary integration and independent QA106. Date: 2026-10-09. Branch: `codex/obj-assets105`, base `f4ce951c6746968531ce70e10ab4ca028e962bc8`. This is an ordinary Git worktree at `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-assets105`.

## Summary and source map

- Converted all 45 active MQO resources into true OBJ, renamed the 13 existing OBJ resources with identical bytes, and removed the 45 active MQO paths. The frozen 58-name map is `docs/model-migration/names.json` (SHA-256 recorded in the conversion manifest). `SPG_62.obj` comes from `spg_62.mqo`; separate `SPG_62_LEGACY.obj` preserves old `spg_62.obj`.
- Inputs are the exact bytes of Git baseline `dd711587e9995f10a6dc6cc74c2e73f735d20989`; no archive material was edited. Offline `tools/model-migration/src/main/kotlin/mil/usn/asm/modelLoader/MqoModelData.kt` is an unchanged copy of that baseline's pure parser, SHA-256 `03ced277e46f159d43f79473c2be7e71ce338984ba27c594bf74c3c9e0732a7e`. `MqoParser.parse` and `buildGroup` define source decoding, /100 block units, reversed fan triangulation, shading/facet corner normals, and source group enumeration. The original archive's `decompile_clean/asm/modelLoader/CustomModelLoader.kt` shows historical MQO model handling, but its suspicious parallel-load decompilation is not used as conversion semantics. ARCH104, ADR018 and the current pure parser own this bounded contract.
- The converter emits exact `g` names (including `$body`), all source parser vertices and groups, and ordered triangles with positive 1-based `v/vt/vn` corner indices. Each OBJ `vt.v` is `1.0 - runtimeV` computed in Double; the runtime parser must parse that decimal as Double, flip in Double, then cast to Float to recover original Float bits. It emits neither `o`, `mtllib`, `usemtl`, nor invented texture/material assets. Current renderers own external texture binding. The manifest stores each source's raw decoded `Material` section where present, plus input/output SHA-256 and group counts; `mk214_chaff.mqo` contains no `Material` section. Original source bytes remain retrievable from pinned Git.

## Inventory and proof

| Measure | Result |
| --- | ---: |
| Converted MQO / byte-preserved OBJ renames | 45 / 13 |
| Active OBJ / active MQO / unique case-insensitive output names | 58 / 0 / 58 |
| Converted groups / vertices / triangles | 119 / 62,692 / 91,999 |
| Largest converted model | `MK_158_VLS.obj`, 3,598,714 bytes; 14,384 vertices, 17,736 triangles, 53,208 VT and VN records |
| Manifest SHA-256 | `edad63f09fc05822b244461597d174e38879af16f221492e677e1ad187478680` |

Every generated OBJ was read back in the offline tool. It compared every group name/order, every vertex, every triangle's winding and three indices, and every per-corner UV/normal against the baseline parser output. Float values compared by raw bits after the Double V flip. The 13 renames compare byte-for-byte with their pinned baseline input. The converter refuses a differing destination rather than overwrite it.

JDK 8 command (Azul `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`):

```sh
JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home ./gradlew -p tools/model-migration run --args='--output /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-assets105/src/main/resources/assets/asm/models --manifest /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-obj-assets105/docs/model-migration/conversion-manifest.json' --no-daemon
```

That command exited 0 and printed the totals above. A second run to fresh `/tmp/obj-assets105-ddekc9mx/models` plus its manifest exited 0. `diff -rq` between temporary and active model directories and `cmp` of the two manifests both exited 0. `git diff --check` exited 0. Initial in-place generation correctly stopped before writing when case-insensitive `spg_62.obj` occupied the future converted path; renaming its old OBJ to `SPG_62_LEGACY.obj` resolved the collision. The repeatability check then required exact directory-entry spelling because case-insensitive lookup otherwise aliases the removed lowercase name to the new uppercase name.

The converter's parser-copy and SHA checks pin source semantics. It uses no external model files, textures, or third-party exporter; provenance is the active repository's baseline assets. No runtime Kotlin, test, shared ledger, frozen mapping, texture/icon, archive, save, or remote was changed.

## Limits and next gate

This is author self-verification, not independent QA or native visual acceptance. Runtime parser integration, JDK 8 focused/full game suite, packaging, source-to-runtime group audit, display lists/GL, rotations, external texture binding, item icons and F3+T are pending the combined runtime branch and QA106. No game or server was launched here. Historical MQO `Material` text is provenance only; absent legacy OBJ MTLs remain absent, and no material appearance equivalence is inferred from this conversion alone.
