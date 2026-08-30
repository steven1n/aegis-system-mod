# ADR-004 — Restore SPY-1D multi-block proxies and compatibility surfaces

- **Status:** Accepted
- **Date:** 2026-08-31
- **Owners:** User / Chief Architect
- **Affected work packages:** WP-M2-ARCH-002, WP-M2-ENG-003, WP-M2-QA-004

## Context

Current SPY-1D V5/V6 use ordinary `ItemBlock` and a single core cell. Their checked geometry extends two
blocks below the core and across 102/139 remote occupied cells, so placement is half buried and remote
air cells cannot provide collision or selection. Original source and bytecode show a custom item, a
shared proxy Block/Tile, absolute core linkage in `cx/cy/cz`, and explicit item/block/tile registrations.

Restoration adds registry and NBT compatibility surfaces governed by ADR-003. It also affects the
physical Cable access surface: every core neighbor is a proxy cell, and the original proxy Tile forwarded
Cable capability to the one core device. The server-authority and owning-thread rules of ADR-002 apply.

## Decision

The accepted implementation contract is:

1. Add the canonical current Block registration `asm:HitBoxBlock` and Tile id `TileHitBox`. Its Tile
   stores only integer `cx`, `cy`, `cz` and synchronizes them with vanilla S35 Tile updates.
2. Keep `asm:SPY1D_V5`, `asm:SPY1D_V6`, `Tile_SYP1D_V5`, and `Tile_SYP1D_V6` unchanged. Bind the two
   existing block items to `ItemBigBlock`; it inherits each core's existing 2D icon. Bind an inert,
   hidden proxy item to `asm:HitBoxBlock`.
3. Use the exact geometry, metadata, rotations, anchor offsets, occupied cells, and selection envelopes
   in `docs/specifications/spy1d-multiblock.md`.
4. Server-owned placement preflights all cells and component boxes and commits core plus proxies as one
   rollback-capable transaction. Clients receive normal Block/Tile synchronization; no custom packet.
5. A proxy delegates collision, selection, activation, pick-block, and Cable capability only after
   validating an exact V5/V6 owner and membership in that owner's rotated occupied set. It is not an
   independent Cable device or network member. No Cable traversal/source file changes are authorized.
6. Core/proxy breaking is idempotent and ownership checked. The structure produces one core item and no
   proxy items. Orphan/unlinked proxies fail closed and never destroy an arbitrary coordinate.
7. Do not auto-materialize proxies around pre-change core-only saves. Those cores remain loadable and
   unchanged until broken/replaced, avoiding silent overwrite of player blocks in the old empty volume.

## Alternatives considered

- **Core-only oversized AABB:** rejected because remote air cells are never queried as the core Block.
- **Visual-only upward translation:** rejected because it leaves placement obstruction, collision,
  selection, cleanup, and save ownership incorrect.
- **Proxy without Cable forwarding:** rejected because all six core-adjacent cells are proxies, making a
  faithfully restored radar physically unreachable from Cable.
- **Automatic expansion of existing cores:** rejected because formerly empty footprint cells may now
  contain player builds; safe conflict resolution cannot be inferred without extra migration state/UI.
- **Copy original non-transactional placement:** rejected because a failed proxy write can leave a
  partial structure. Rollback hardens only failure behavior.

## Consequences

- New placements stand at the correct height and provide real multi-cell collision/selection.
- Successful behavior matches original evidence while failure paths are server-authoritative and atomic.
- One new Block/item registry entry, one Tile registry id, and three proxy Tile NBT keys become permanent
  compatibility contracts.
- Existing core-only rewrite structures do not receive remote collision until intentionally replaced.
- Proxy count is substantial (102 V5, 139 V6); placement/removal performs bounded synchronous work on the
  server thread. No ticking proxy work and no custom network fan-out are permitted.
- JDK 8 automated geometry/transaction/registry/save tests and real-client placement/reload/Cable tests
  are mandatory before acceptance.

## Compatibility and rollout

- Existing current registry names, core metadata, core NBT, packets, assets, radar physics, and renderer
  transforms remain unchanged. New proxy blocks save under `asm:HitBoxBlock`; proxy coordinates use the
  original key meanings `cx/cy/cz`.
- Pre-change saves load without migration. Rollback to a build lacking `asm:HitBoxBlock` is not clean;
  affected SPY structures must be removed before downgrade.
- The original mod id was `AegisSystemMod`, not the rewrite's `asm`. Direct original-world namespace
  remapping is not authorized here and remains a separate migration decision; this ADR makes no claim
  that an untouched original 1.5.7a save imports cleanly.
- The user's directive to restore both SPY-1D variants' original placement and collision behavior
  accepts this bounded compatibility contract; Engineering may proceed through `WP-M2-ENG-003`.

## Evidence

- `docs/specifications/spy1d-multiblock.md` contains the evidence labels, exact geometry, occupied-cell
  derivation, lifecycle contract, and Engineering/QA scope.
- Current V5/V6 Blocks and `RegistryBlock` prove ordinary item registration, current names, and missing
  proxy infrastructure.
- Checked MQO bounds plus the current `+0.5` TESR transform match original selection envelopes.
- `ASM-Recovere/original/ASM.jar`, inspected with `javap -p -c`, confirms V5/V6 base class, metadata
  formula, offsets, item/proxy registrations, proxy NBT/S35 linkage, obstruction paths, and cleanup
  delegation. Decompiled source was used only where cross-checked or explicitly marked as inference.
