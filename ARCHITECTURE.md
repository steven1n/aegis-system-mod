# Aegis System Mod — Current Architecture

## Scope

This document describes the implemented rewrite, not the full original mod. Proposed changes belong
in an ADR before this document is changed. Reverse-engineering evidence lives in `ASM-Recovere`.

## Runtime shape

```text
Forge lifecycle
  AegisSystemMod
    preInit → config → packet registry → block/tile registry
    init    → GUI handler → event buses → client renderers
    stop    → server-scoped state cleanup

Server-authoritative domain
  Cable topology → UYK terminals → radar engines/tracks → WCS/launching-item state
          │              │                 │
          └──────── SimpleImpl bounded messages ────────┐
                                                        ▼
Client view
  cable snapshot + radar track cache + GUI state + TESR/model/texture rendering
```

## Layer and ownership map

| Layer | Packages | Ownership and constraints |
|---|---|---|
| Entry/lifecycle | root, `proxy`, `registry` | Forge phase ordering, event-bus registration, client/server separation |
| Compatibility | `coreMod`, `hooks` | Vanilla bytecode hooks; JVM verification and exact descriptors required |
| Infrastructure | `network`, `cable`, `tileentity` | Wire contracts, main-thread dispatch, topology lifecycle, world cleanup |
| Domain primitives | `vector`, `matrix`, `observer`, `enums`, `toolStruct` | Dependency-light math, identities, capabilities, containers |
| Detection/C2 | `radarEntity`, `radar`, `datalink` | Server-authoritative tracks, formations, sensors, Link11 state |
| Consoles | `machineI.uyk43`, `machineI.uyk44` | Mode-specific TileEntity state and routing between sensors and weapons |
| Passive catalog | `machineI.cicClearBoard`, `machineO.nolQ2/norq1/orq1/strAntena/tacan` | Canonical placeable Tiles; original presentation, physical Gray (ClearBoard) / White declaration only; no business runtime/logical ports/custom NBT/Tile ticking; EW accepted, STR/TACAN automated PASS and pending manual |
| Weapons | `weapon`, `missile` | Partially migrated; runtime expansion must follow current domain contracts |
| Presentation | `gui`, `modelLoader`, per-device models/renderers | Client-only GUI/OpenGL/resources; no authority over domain state |

Dependencies should point from device/domain code toward stable primitives and infrastructure. Client
presentation may observe domain state but must not become its source of truth. New cross-layer
dependencies require architect review.

## Forge lifecycle contracts

- `preInit`: logger first, then configuration, packet registration, and block/tile registration.
- `init`: GUI routing, event-bus registrations, client renderer binding, and proxy initialization.
- World unload: clear side-specific Cable state and client radar/model-related world caches.
- Server stop: clear Link11 and any global references to server worlds or TileEntities.
- Tile construction cannot assume world/coordinates; use `CustomTileEntity.initEntity()` after install.

See `docs/specifications/forge-lifecycle.md` and ADR-002.

## State authority and threading

- The integrated/dedicated server owns Cable connectivity, power, modes, radar detections, tracks,
  weapon assignments, and persistence.
- Clients may keep render/UI caches derived from messages; a client cache must be reset on world
  boundary and must not drive server decisions.
- SimpleImpl handlers that mutate game state schedule work onto the owning Minecraft thread.
- `TickEventManager` coalesces topology changes into ordered reset → connect → business phases.
- Shared global registries must not retain strong world/entity references across unload or stop.

## Compatibility contracts

- `PacketId` discriminators and registration sides are stable wire identifiers.
- Active C2S messages must have a `ServerPacketPolicy`, bounded payload decoding, and capability/
  distance/GUI checks appropriate to the action.
- NBT keys, GameRegistry names, and legacy missing-mapping remaps are save compatibility surfaces.
- CoreMod hook names, method descriptors, and injected control flow are binary compatibility surfaces.
- Changes to any of these require an ADR, focused tests, and migration/compatibility analysis.

## Rendering and resources

- MQO parsing is CPU-only; OpenGL display lists are created lazily on the render thread.
- Resource reload disposes display lists before reparsing/rebuilding.
- Direction-aware TESRs own world rendering for twelve accepted devices, including ClearBoard
  (ENG-031 / QA-032) and the EW trio at `3192bbd` (ENG-034 / QA-035). Independent automation and
  overall user product acceptance on 2026-10-05 are separately attributed; this is not twelve
  complete business runtimes or instrumented scheduler proof. Two additional STR/TACAN TESRs at
  `575faf6` have independent automated PASS (22/22, 222/222) but PENDING MANUAL acceptance;
  fourteen installed TESRs does not mean fourteen accepted or complete business runtimes.
- OPS-28 and SPS-49 use partial-tick shortest-arc rotation interpolation.
- Handheld, inventory, and dropped block items retain their original presentation by user decision.
  They use their original texture icons unless a specific accepted ADR records an evidence-backed
  original custom item renderer. ADR-006 is the narrow Cable-only exception: it restores the original
  small fixed Cable-segment render and does not authorize a new MQO/3D item model.
- OBJ and remaining device/weapon renderers migrate with their owning runtime, not as detached shells.
- ClearBoard reuses the existing transform guard and reload-aware model cache for its three original
  variants. Metadata comes from live world state for both facing and variant. Its original one-shot
  Block update follows placement metadata; delay 10/priority 0 and vanilla pending `TileTicks` are
  accepted under the narrow ARCH-030 clarification, with no Tile tick or recurring owner.
- NOLQ-2/NORQ-1/ORQ1 reuse the unchanged live-metadata/reload-aware model path, rendering their
  whole original MQO with wgb texture and original 2D Block icons. User-approved ARCH-033 preserves
  their metadata → single inherited Block schedule → existing Cable dirty notification. This creates
  no new logical member, custom persistence, continuous ticking or communication business.
- STR/TACAN reuse the same unchanged model path with original whole MQOs/wgb and 2D icons.
  ARCH-036's user-approved named placement exception retains metadata → one inherited schedule
  → existing dirty notification. Non-ticking Tiles, physical White/Black only; original STR structural
  S35 and TACAN inherited null stay distinct. Original render AABBs do not enlarge unit collision.
  No new logical member/custom persistence/business; real queue/TileTicks remain unobserved.

See `docs/specifications/rendering.md`.

## Testing seams

- Pure algorithms and codecs are covered under `src/test/kotlin`.
- Packet registration/security policy manifests are compared in tests.
- CoreMod tests synthesize/load transformed classes so JVM verification checks bytecode frames.
- Asset tests parse every shipped MQO and decode every model texture.
- Runtime work packages add explicit Forge client/server smoke steps when automation cannot prove the
  acceptance criterion.

## Architectural change process

1. Record the problem and evidence.
2. Stop dependent implementation when the answer changes a gated contract.
3. Create a proposed ADR from `docs/decisions/ADR-TEMPLATE.md`.
4. The primary project owner records architecture acceptance; obtain user acceptance for major
   architecture/product changes or conflicts with accepted ADRs. No peer CTO dispatch is required.
5. Update this document and affected specifications.
6. Issue bounded Engineering and QA work packages.
