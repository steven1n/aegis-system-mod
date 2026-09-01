# WP-M2-ARCH-018 — Cable item-segment rendering contract

## Ruling

**ACCEPTED SUBJECT TO ADR RECORDING.** The user's clarified target is the original Cable item's
small rendered segment, not a full flat `cable_0/1/2` atlas tile. Restore that evidence-backed
`RenderBlocks` item path for Cable only. This is a custom block-item segment, **not** a new MQO item
model, and it does not affect Cable world geometry, collision, topology, communication, packets,
NBT, registry identity, or server authority.

The previous `WP-M2-ARCH-014` flat-icon ruling and its `WP-M2-ENG-016` implementation are superseded
for Cable items. The corrected implementation must remove `ItemBlockCable.getIconFromDamage` and
delete `CableItemIconTest`; neither is the contract for a normal, registered Cable client.

The user has supplied the product decision. Before Engineering begins, the CEO must record the narrow
ADR amendment described below, because the accepted ADR-005 sentence requiring 2D Cable icons is now
contradicted. No additional USER choice is needed.

## Evidence

| Finding | Level | Evidence |
|---|---|---|
| Original `RenderCable.renderInventoryBlock` calls `renderCable(block, renderer, metadata, 0.4F, 1.0F, 0.25F, 0.25F, false)` when `modelId == renderId`. | `CONFIRMED` | Archive `decompile_clean/asm/block/cable/RenderCable.kt:64-68`; original `ASM.jar` `javap -p -c RenderCable.renderInventoryBlock`, offsets 17-43. |
| Those arguments produce one longitudinal segment with bounds `(0.0, 0.4, 0.375)` to `(1.0, 0.65, 0.625)`. | `CONFIRMED` | Original `renderCable` bytecode divides the two transverse values by two and computes `0.5 ± half`; min Y is `sides1`, max Y is `sides1 + sides3`, offsets 25-76. |
| The segment renders all six faces with `RenderBlocks.getBlockIconFromSideAndMetadata(block, side, metadata)`; valid metadata 0/1/2 therefore selects the White/Gray/Black Cable texture on the segment, not a flat item sprite. | `CONFIRMED` | Archive `RenderCable.kt:31-57`; original `renderCable` bytecode offsets 110-358. |
| Original `shouldRender3DInInventory` returns true. | `CONFIRMED` | Archive `RenderCable.kt:171-173`; original bytecode returns `iconst_1`. |
| Forge's dynamic-ID branch invokes `RenderingRegistry.renderItemAsFull3DBlock`; when true, GUI, held-item, and EntityItem paths call `RenderBlocks.renderBlockAsItem`, which dispatches generic custom IDs to `RenderingRegistry.renderInventoryBlock`. | `CONFIRMED` | Forge 1.7.10 `RenderingRegistry.java:121-131`; `RenderBlocks.renderItemIn3d` bytecode; `RenderBlocks.renderBlockAsItem` custom branch invokes `FMLRenderAccessLibrary.renderInventoryBlock`; `RenderItem`/`ItemRenderer` bytecode call `renderBlockAsItem`. |
| Third-person player rendering invokes `ItemRenderer.renderItem`, so it shares the held-item branch. | `CONFIRMED` | Forge 1.7.10 `RenderPlayer.renderEquippedItems` bytecode calls `ItemRenderer.renderItem` after its 3D predicate. |
| Current `CableWorldRenderer` instead has a no-op inventory callback and returns false, intentionally selecting `ItemBlock`'s sprite route. `WP-M2-ENG-016` then added a metadata-specific flat icon override. | `CONFIRMED` | `CableWorldRenderer.kt:16,55`; `BlockCable.kt:135-136`; `CableItemIconTest.kt`; `WP-M2-ARCH-014`. |
| The QA rejection says that full-material images appeared, while the required result is the earlier small segment in the item square; world Cable behavior remains accepted. | `CONFIRMED` | `docs/tasks/ACTIVE.md:1245-1254` (`WP-M2-QA-017` result). |
| Current ADR-005 explicitly requires 2D Cable icons, conflicting with the user's newer explicit product direction. | `CONFIRMED` | `docs/decisions/ADR-005-cable-endpoint-extension-contract.md:39-41`. |
| The requested segment is a small custom `RenderBlocks` block item, not an MQO item renderer. The general no-new-MQO rule therefore remains intact. | `CONFIRMED` | Archive `RenderCable`; `docs/specifications/rendering.md:19-20`; no MQO/model loader is in the original or ruled Cable item call path. |

There is no unresolved control-flow ambiguity. The only `[INFERENCE]` below is the proposed safer
state-restoration mechanism: it preserves the confirmed original visual output while preventing a
failure from leaking state to the next item render.

## Final dispatch contract

```text
ItemStack metadata 0 / 1 / 2
  -> BlockCable.getRenderType() = registered dynamic Cable ID
  -> RenderBlocks.renderItemIn3d(dynamic ID)
  -> RenderingRegistry asks CableWorldRenderer.shouldRender3DInInventory(ID)
  -> true
  -> GUI / ItemRenderer / EntityItem call RenderBlocks.renderBlockAsItem(..., metadata, ...)
  -> RenderingRegistry.renderInventoryBlock(...)
  -> CableWorldRenderer.renderInventoryBlock(...)
  -> one small, six-faced Cable segment using that metadata's texture
```

| Context | Required caller and result |
|---|---|
| Inventory, hotbar, creative | `RenderItem.renderItemIntoGUI` takes the 3D block path and dispatches the one segment. The caller's square/item transforms frame it; the Cable renderer adds no GUI-space quad. |
| First-person hand | `ItemRenderer.renderItem` takes the same 3D block path and dispatches the one segment. No 2D atlas sprite fallback is an acceptance path. |
| Third-person hand | `RenderPlayer.renderEquippedItems` delegates to `ItemRenderer.renderItem`; result is the same segment and metadata texture. |
| Dropped `EntityItem` | `RenderItem.doRender` takes the same 3D block path and dispatches the one segment per displayed stack copy. |

No context may inspect `CableGeometry`, neighbors, endpoint extension, `CableNetwork`, port state, or
Packet 96. Item presentation has only item metadata and the already registered client render ID as
inputs.

## Exact renderer contract

### `CableWorldRenderer`

1. Keep the existing world renderer unchanged.
2. Implement `renderInventoryBlock` only when both `modelId == renderId` and `block === BlockCable`.
3. Normalize metadata through the existing Cable 0..2 clamp. Render exactly one axis-aligned segment
   with bounds `(0.0, 0.4, 0.375)–(1.0, 0.65, 0.625)`.
4. Render each of its six faces individually with `renderer.getBlockIconFromSideAndMetadata(block,
   side, metadata)`, matching original face selection. Do not call `renderStandardBlock`, do not use
   world coordinates, and do not render a center/arms/endpoint topology shape.
5. Return `true` from `shouldRender3DInInventory` for the registered Cable render ID. Forge already
   calls this handler only through that ID; a defensive equality check is permitted if it cannot
   change the registered-ID result.
6. Preserve the original local translation effect: render faces under a model-view translation of
   `(-0.5, -0.5, -0.5)`. Do not add scale, rotation, camera, lighting, tint, blend, or texture
   binding behavior beyond the caller's normal item transforms.

### State-safety requirements

- `[INFERENCE / REQUIRED SAFETY]` Save the current matrix mode, select `GL_MODELVIEW`, and balance
  `glPushMatrix`/`glPopMatrix` in `finally`; restore the prior matrix mode in `finally`. The original
  uses paired translates but does not protect exceptional exits.
- Preserve/restore all `RenderBlocks` state already captured by the current `RenderState`: bounds,
  all six UV rotations, and `overrideBlockTexture`. The final bounds must be the caller's prior
  bounds, not merely `0..1`.
- Each `Tessellator.startDrawingQuads` call must have its matching `draw`; normals are per-face as in
  original (`Y-`, `Y+`, `Z-`, `Z+`, `X-`, `X+`).
- The inventory pass must not set persistent GL color, blend, alpha-test, texture binding, lightmap,
  cull, depth-mask, or matrix state. Any future need to alter one of those states requires an
  independently bounded renderer-state decision.

### `ItemBlockCable`

- Delete the current `getIconFromDamage` override. It encodes the superseded flat-atlas contract and
  is not called on the normal 3D path.
- Retain `hasSubtypes`, current `getMetadata` clamping, and metadata-specific unlocalized names. No
  item registration or metadata meanings change.

## ADR and specification disposition

The actual ADR-005 is `docs/decisions/ADR-005-cable-endpoint-extension-contract.md`; the delegated
path `docs/adr/ADR-005-rendering-compatibility-policy.md` does not exist.

Do **not** rewrite ADR-005's endpoint-extension decision. Create a focused successor, e.g.
`ADR-006-cable-item-segment-rendering.md`, marked **Accepted** from this explicit user direction. It
must supersede only ADR-005's final item-presentation sentence and add this text:

> For `BlockCable` metadata 0/1/2 only, handheld, inventory, and dropped forms use the confirmed
> original small custom `RenderBlocks` Cable segment. The shared dynamic Cable block render ID and
> `ISimpleBlockRenderingHandler.renderInventoryBlock` are used with
> `shouldRender3DInInventory=true`; this is not an MQO item model. The six faces select the matching
> metadata texture. All non-Cable block items retain their existing 2D-icon policy. Cable item
> rendering is client-only and has no topology, packet, NBT, registry, save, or authority input.

The CEO should then amend `ARCHITECTURE.md` and `docs/specifications/rendering.md` to say that the
general 2D item rule has this narrow evidence-backed Cable exception. The current generic phrasing
must not be interpreted as permission to convert other blocks to 3D.

## Engineering contract

### Authorized production files

- `src/main/kotlin/mil/usn/asm/cable/client/CableWorldRenderer.kt`
- `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt` — delete only
  `ItemBlockCable.getIconFromDamage`.

### Authorized test changes

- Delete `src/test/kotlin/mil/usn/asm/cable/CableItemIconTest.kt`.
- Add `src/test/kotlin/mil/usn/asm/cable/CableItemSegmentRendererTest.kt`.

The focused test must assert the renderer advertises the registered Cable ID as 3D and uses the exact
segment-bounds contract through a non-GL test seam. It must not claim OpenGL face emission is proven
without a client context. Metadata 0/1/2 texture selection and all GL restoration remain runtime-QA
checks.

### Forbidden scope

- `CableGeometry`, `CableRenderType`, `ASMClientProxy`, `RegistryBlock`, world Cable render/collision
  methods, assets, models, textures, topology, ports, Packet 96/99, NBT, registry names, save data,
  and lifecycle/authority code.
- Any `IItemRenderer`, MQO item renderer, texture-atlas sprite/panel acceptance path, or change to
  normal item rendering for non-Cable blocks.

### Verification

```text
JAVA_HOME=<JDK_8> ./gradlew test --tests '*CableItemSegmentRendererTest' --tests '*CableGeometryTest' --tests '*RegistryBlockTest'
JAVA_HOME=<JDK_8> ./gradlew clean test assemble --no-daemon
git diff --check
```

## QA acceptance matrix

| Context / case | Required result |
|---|---|
| Metadata 0, 1, 2 in inventory, hotbar, creative | One small longitudinal segment inside the item presentation, with the respective White/Gray/Black texture. Never a full square material tile. |
| First-person and third-person hand | The same one segment, native item transforms only, no flat sprite and no world topology arms. |
| Dropped stack | The same segment for each metadata value; normal entity-item copies/bobbing remain vanilla behavior. |
| `F3+T` | Rebuilt atlas still maps each metadata value to the correct segment texture; no missing texture or GL error. |
| GL isolation | Immediately render unrelated items/blocks after every Cable item context; no translation, bounds, UV, texture, color, blend, matrix-mode, or lighting leak. |
| World regression | Mixed Cable kinds, junctions, UYK43/UYK44/SPY endpoints, collision, communication, save/rejoin and world reload retain the already accepted result. |
| Dedicated server | Starts without loading `CableWorldRenderer`, LWJGL, or item-renderer code. |

## Files and verification

- Changed by this package: only this report.
- Original `ASM.jar` and Forge 1.7.10 `javap -p -c` inspections, current/archive source inspection,
  and Git/source searches completed with exit code `0`.
- No client, build, production-code, test, asset, task-board, ADR, or user-resource modification was
  made.
- Worktree: shared `/Users/akiyama/IdeaProjects/Aegis-System-Mod`; branch `main`; HEAD changed during
  concurrent board updates from `2ff29cb` at initial audit to
  `f5b7be5239abeedcaaba04c0c369a4f8576b395a` at final verification. No commit, merge, staging, or
  push was performed by this package.
