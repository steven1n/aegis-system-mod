# WP-M2-ENG-105B — Client OBJ runtime adapter

Status: runtime source frozen for asset integration; final combined asset gate pending.
Base: `f4ce951c6746968531ce70e10ab4ca028e962bc8` on `codex/obj-runtime105`.
Owner: sole runtime/test implementation author, GPT-6 Sol/high. This is author verification, not independent QA106.

## Source and decision mapping

- `[CONFIRMED]` Accepted ADR-018 and `docs/model-migration/names.json` authorize the exact uppercase model-only paths, OBJ runtime switch, and minimal CPU adapter. ARCH104 records the 45 MQO / 13 existing OBJ inventory and animated group contracts.
- `[CONFIRMED]` Original `ASM-Recovere/decompile_clean/asm/modelLoader/CustomModelLoader.kt::init` registers the MQO handler; original `MetasequoiaObject.kt` and `Face.kt::addFaceForRender` establish group rendering and per-corner normal/UV behavior. Current pre-migration `MetasequoiaObject.kt::{renderAll,renderOnly,renderPart,renderAllExcept,compile,dispose,load}` supplied the exact lazy display-list and reload-safe wrapper transplanted into `ObjModel.kt`; current `CustomModelLoader.kt::{init,load,onResourceManagerReload}` retains its cache/reload owner. The old runtime MQO parser and handler are removed, and no global Forge OBJ handler is registered.
- `[CONFIRMED]` Original `radar/ops28/OPS28Model.kt::{renderB,renderU,render}` and `radar/sps49/SPS49Model.kt::{renderB,renderU,render}` specify the fixed/moving groups and SPS scale. Current model render methods, DirectionModelParallelLoad transform/bind, fixed-light pass, CIWS pivot/yaw/pitch/gun order, and icons are unchanged except mesh paths and model type.
- `[CONFIRMED]` Original `machineI/cicClearBoard/ClearBoardModel.kt::{loadModels,render}` selects three metadata variants and obj1/obj3/obj2 passes. Original `weapon/ciwsBlock1B/CIWSBlock1BModel.kt::{renderB,renderY,renderP,renderG,render}` supplies the model group and pivot contract. ADR-006/007/017 and rendering specification retain item icons and device presentation boundaries.
- `[CONFIRMED]` JDK8 `javap -p -c` of Forge 1614 `net.minecraftforge.client.model.obj.Face` shows native `addFaceForRender` inserts a 0.0005 UV offset; ADR-018 records native face-normal flattening and the `$body` group-pattern limitation. The local parser and existing GL wrapper preserve each triangle corner's own normal and UV without that inset.

## Bounded adaptation

`ObjParser` reads UTF-8 OBJ `v`, `vt`, `vn`, `o`, `g`, and `f`; positive and negative one-based indices, `v/vt/vn`, `v//vn`, and plain vertices are validated at face declaration. Triangles retain source order; polygon fan triangulation only handles the thirteen legacy OBJ assets. Coordinates are used directly as block-unit floats, with no scaling or winding reversal. The converted assets store OBJ V as `1.0 - runtimeV`; parsing Double then applying `(1.0 - sourceV).toFloat()` restores the original Float value. Every explicit `g` section, including an empty one, remains in order. An `o` followed by `g` before faces is one section with both names, so renderAll does not duplicate faces; renderOnly can find either alias. Absent UV uses `(0,0)` and absent normals use that face's computed normal for legacy OBJ compatibility. `mtllib`, `usemtl`, and `s` remain inert source metadata; renderers keep external texture binding.

Parser bounds: 16 MiB resource bytes, 1,000,000 lines, 16,384 characters per line, 250,000 entries per vertex/UV/normal table, 500,000 triangles, 8,192 groups, 256 face corners. Non-finite or out-of-range values fail closed. The client cache remains keyed by exact `ResourceLocation`; GL lists are lazy by group section index and disposed by the same resource-reload listener. No background GL work, domain API, packet/NBT, registry, collision, rotation, texture or item path changed.

All 23 runtime meshes now resolve through the frozen mapping (20 direct model paths plus three ClearBoard variants). Tests retain the existing direction/cardinal and texture checks, migrate full-asset/group assertions to OBJ, and add focused index/normal/UV/group/legacy-input cases. Converted-asset assertions require 58 OBJ / 0 MQO, exact 45-group declaration order, 119 groups (including empty `OTO_127_CARTRIDGE.obj` `obj6`), 62,692 declared vertices, and 91,999 triangles.

## Author verification before asset integration

- Azul JDK `1.8.0_502`: `./gradlew compileKotlin compileTestKotlin --no-daemon` — exit 0.
- Azul JDK `1.8.0_502`: `./gradlew test --tests mil.usn.asm.modelLoader.ObjParserTest --no-daemon` — exit 0, 7 focused tests, including parsing all 13 legacy OBJ files present at this stage.
- `git diff --check` — exit 0. Source search found no remaining game-runtime MQO parser, handler, or `.mqo` mesh reference; the `.mqo` test assertion remains deliberately to require zero packaged legacy meshes after asset integration.
- Converted-asset tests, final focused test set, `./gradlew clean test assemble --no-daemon`, XML totals, JAR hashes, and exact combined scope are pending the separate asset commit. Current 13 OBJ / 45 MQO resource state makes the final asset tests intentionally not runnable yet.

## Limits

This author gate does not establish independent source/asset parity or native appearance. Actual GL output, all device orientation/lighting, OPS28/SPS49 animation, CIWS, F3+T disposal, item appearance, performance, multiplayer and dedicated client behavior remain NOT RUN. QA106 and user runtime acceptance are separate. No game, server, save, archive, remote, or resource mutation occurred in this runtime worktree.
