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
   independent Cable device or network member. The integration addendum below defines the bounded
   Cable alias adapter required to make that accepted behavior functional.
6. Core/proxy breaking is idempotent and ownership checked. The structure produces one core item and no
   proxy items. Orphan/unlinked proxies fail closed and never destroy an arbitrary coordinate.
7. Do not auto-materialize proxies around pre-change core-only saves. Those cores remain loadable and
   unchanged until broken/replaced, avoiding silent overwrite of player blocks in the old empty volume.

## Integration addendum — collision dispatch and Cable aliases

This addendum is part of the accepted decision. It corrects two implementation assumptions exposed by
the review of Engineering candidate `8d99162`; it does not change packet, NBT, registry, save, radar,
or authority contracts.

1. Forge 1.7.10 dispatches multi-box collision through the MCP method
   `Block.addCollisionBoxesToList(World, int, int, int, AxisAlignedBB, List, Entity)`. A same-descriptor
   method named `func_149743_a` is merely a new method in the development namespace and is never called
   by the world collision path. Both the core and proxy Blocks must override the MCP method explicitly.
2. `getCollisionBoundingBoxFromPool` returns `null` for both core and proxy. The rotated selection
   envelope remains exclusive to `getSelectedBoundingBoxFromPool`; it must never become a solid cuboid.
   `addCollisionBoxesToList` adds only exact rotated component AABBs intersecting the query mask.
3. Add `CableDeviceAlias` in `cable/CableInterfaces.kt`. A valid proxy Tile implements only this alias
   role for topology, resolving to the installed core `CableDevice`; it must not implement `CableDevice`,
   own ports, register as `ICableUpdateTile`, or appear in cable state serialization.
4. `TickEventManager` provides one canonical endpoint lookup: a direct `CableDevice` resolves to itself;
   a `CableDeviceAlias` resolves to its validated core; every other Tile resolves to null. The lookup
   rejects invalid, cross-world, uninstalled, or non-owning aliases.
5. `WorldCableConnectionResolver` receives the canonical lookup plus the distinct active
   `CableNetwork`s for each signal. A network touches a logical device when any member cable has any
   neighboring coordinate whose canonical lookup is that device. Candidate discovery uses the same
   lookup, deduplicates by core identity, and applies `slaveTypes` and `getSlavePort` to the real core
   class. `isReachable` compares the canonical endpoints' touched-network identities.
6. Linking a proxy on the server calls `markDirty`, then `markBlockForUpdate` after `cx/cy/cz` are set so
   the first client S35 packet contains the link. A completed placement/removal/rollback marks the
   server Cable topology dirty once; proxies never tick and never add topology members.
7. Direct core harvesting keeps vanilla survival/creative drops. Player removal of a valid proxy routes
   to `World.func_147480_a(coreX, coreY, coreZ, !player.capabilities.isCreativeMode)`: survival yields
   exactly one core item and creative yields none; proxy harvest yields none. Invalid proxies remove only
   themselves. Non-player cleanup must not manufacture a second drop.

The original decision remains **Accepted**. The alias adapter broadens the previously stated file
boundary only as listed in the specification; the accepted one-core topology outcome is unchanged.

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
- Cable topology gains a generic coordinate-alias boundary, but the logical device/port graph and wire
  protocol remain unchanged: all proxy coordinates canonicalize to the one installed core.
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
- Forge and Engineering `javap -p -s` output confirms that candidate `8d99162` declares
  `func_149743_a` while the superclass dispatch method remains `addCollisionBoxesToList`. Current
  `deviceAt`, `slaveTypes`, `Connection.isValid`, and Cable state serialization establish the canonical
  core requirement for the alias adapter.
