# ADR-006 — Restore original Cable item-segment rendering

- **Status:** Accepted
- **Date:** 2026-09-01
- **Owners:** User / Chief Architect
- **Affected work packages:** WP-M2-ARCH-018, WP-M2-BO-019, replacement Cable item Engineering and QA

## Context

The Cable continuity package correctly restored world geometry, collision and communication, but its
world-only rendering handler selected Forge's flat item-sprite path. A metadata-aware follow-up then
displayed the full `cable_0/1/2` material texture in item contexts. The user clarified that this is
not the intended result: Cable items must retain the earlier small rendered Cable segment inside the
item square.

Original source and bytecode confirm that `RenderCable.renderInventoryBlock` rendered one six-faced
segment with metadata-specific Cable textures and that `shouldRender3DInInventory` returned `true`.
This conflicts only with ADR-005's final sentence requiring flat 2D Cable icons; the endpoint-extension
decision and every world/runtime compatibility boundary in ADR-005 remain accepted.

## Decision

For `BlockCable` metadata 0, 1 and 2 only, handheld, inventory and dropped forms use the confirmed
original small custom `RenderBlocks` Cable segment. The shared dynamic Cable block render ID and
`ISimpleBlockRenderingHandler.renderInventoryBlock` are used with
`shouldRender3DInInventory = true`.

- The segment bounds are `(0.0, 0.4, 0.375)` to `(1.0, 0.65, 0.625)`.
- All six faces use the icon selected from the item's normalized metadata, preserving White, Gray and
  Black Cable materials.
- The item renderer has no world position, neighbors, Cable arms, endpoint extension, topology,
  packet or device-state inputs.
- Renderer bounds, UV state and OpenGL matrix state must be restored on all exits.
- This is an original custom block-item render, not an MQO item model and not permission to create a
  new 3D model for Cable or any other item.

This decision supersedes only ADR-005's sentence requiring handheld, inventory and dropped Cable
items to remain flat 2D icons. It does not supersede ADR-005's endpoint-extension contract.

## Alternatives considered

- **Use each full `cable_0/1/2` texture as a flat item sprite:** rejected by runtime acceptance; this
  was the incorrect result the user reported.
- **Create a new MQO or other dedicated item model:** rejected because it is unnecessary and violates
  the product rule against inventing 3D item models.
- **Render the dynamic world Cable shape as an item:** rejected because item presentation has no world
  topology and the original item renderer used one fixed segment.

## Consequences

- Cable items recover the evidenced original presentation in inventory/hotbar, first- and
  third-person hands, and dropped `EntityItem` form.
- The flat-icon override in `ItemBlockCable` and its dedicated flat-icon test are removed.
- A focused renderer-contract test and real-client QA must verify geometry, all three metadata
  textures and renderer-state isolation.
- All non-Cable block items retain the existing original-icon/no-new-item-model policy.

## Compatibility and rollout

This is client-only presentation. It changes no packet ID, side, payload or security policy; no NBT,
GameRegistry name, Tile ID, item metadata meaning, save data, world geometry, collision, topology,
communication, lifecycle phase or authority boundary. A dedicated server must not load the client
renderer or LWJGL path.

Rollback restores the prior flat item route and does not affect saved worlds or network peers.

## Evidence

- Architecture ruling: `docs/reports/architecture/WP-M2-ARCH-018-cable-item-render-contract.md`
- Independent inventory: `docs/reports/evidence/WP-M2-BO-019-original-cable-item-render.md`
- Current renderer: `src/main/kotlin/mil/usn/asm/cable/client/CableWorldRenderer.kt`
- Original renderer: `ASM-Recovere/decompile_clean/asm/block/cable/RenderCable.kt`
- Original `ASM.jar` and Forge 1.7.10 bytecode evidence is catalogued in the two reports above.
