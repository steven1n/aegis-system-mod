# Rendering and Asset Specification

## Current supported path

- MQO text is parsed into CPU-side groups, vertices, triangles, UVs, and normals.
- Source centimeters convert to Minecraft block units.
- UTF-8 and Windows-31J source assets are supported.
- `CustomModelLoader` caches parsed models by `ResourceLocation`.
- Display lists compile lazily on the render thread and are deleted on resource reload.
- `DirectionModelParallelLoad` isolates GL state, applies block direction, binds one normalized `asm:`
  texture, and delegates group rendering.

## Current device contract

World TESRs are registered for UYK43, UYK44, OPS-20, OPS-24B, OPS-28, SPS-49 and SPY-1D V5/V6.
OPS-28 and SPS-49 render moving groups with partial-tick shortest-arc interpolation. SPS-49 retains
its original scale. Render bounding boxes cover the actual multi-block visual extent.

Handheld, inventory, and dropped block items use the original texture icons. A 3D MQO item renderer is
out of scope unless the user explicitly changes this product decision and the visual acceptance plan.

## Thread and GL rules

- Parsing may be CPU work, but no background thread calls OpenGL.
- Renderer methods push/pop matrix and relevant attribute state even when rendering throws.
- Do not leave color, texture, culling, blend, lighting, matrix, or display-list state leaking to other
  renderers.
- Resource reload disposes existing GL objects before cache clear/rebuild.
- Client rendering reads domain state; it does not mutate authoritative gameplay state.

## Asset rules

- Use lowercase normalized `ResourceLocation(DOMAIN, path)` paths even when historical MQO material
  metadata contains absolute Windows paths.
- Case-sensitive file existence is part of acceptance.
- New assets require parse/decode audit count updates and a license/provenance check.
- OBJ models use Forge's native loader unless an accepted ADR establishes another path.
- Do not add render-only shells before the owning runtime Block/Tile/entity exists.

## Console visual-state contract (pending WP-M1-ARCH-001)

The shipped UYK models expose multiple object groups and original renderers appear to vary light level
for screen-like groups. Before implementation, the architecture package must record:

- exact group names and whether they are geometry-, texture-, visibility-, or light-state variants;
- the server-authoritative state that determines powered/off behavior;
- whether existing synchronized state is sufficient;
- expected behavior while no world/Tile data is available;
- GL lightmap restoration behavior;
- focused tests and visual acceptance images/scenes.

Until that contract is accepted, Implementation Agents must not infer emissive behavior from group
names or add a new packet/NBT flag.

## Acceptance matrix

| Area | Automated | Runtime |
|---|---|---|
| MQO syntax/geometry/groups | all shipped MQOs parse; expected groups exist | startup emits no parse failure |
| Textures | all declared model PNGs decode | no missing-texture fallback |
| Orientation/scale | transform helper tests where practical | four directions and model bounds observed |
| Rotation | normalization/wrap tests | motion is smooth and stops/starts with accepted state |
| Reload | cache lifecycle tests where practical | reload emits no GL error or stale geometry |
| Item views | registration/non-regression review | original texture icons visible in inventory/hand/drop |
