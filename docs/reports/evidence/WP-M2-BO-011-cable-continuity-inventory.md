# WP-M2-BO-011 — Cable continuity and communication inventory

## Summary

This report is a mechanical current/archive inventory only. Current Aegis-System-Mod source and
registrations are authoritative; `ASM-Recovere` is historical evidence and does not authorize
implementation or architecture changes.

| Inventory item | Count / result |
|---|---|
| Registered Cable block / Tile | 1 / 1 |
| Current Cable kinds and block textures | 3 / 3 (`White`, `Gray`, `Black`; `cable_0.png`–`cable_2.png`) |
| Current Cable renderer / custom render-ID bindings | 0 found |
| Current endpoint extension declarations | 1 (`TileUYK43`); not declared by current interface |
| Current alias contract | Implemented: `CableDeviceAlias` plus validated resolver path |
| Cable sync messages | Packet 96 client, Packet 99 server |
| Cable-focused tests inspected | 6 files, including topology, codec, framing, packets, registry, alias lifecycle |

## Method and function mapping

| Original method/area | Current mapping | Result and exact evidence |
|---|---|---|
| `BlockCable` metadata, kind and connectability | `BlockCable` and `CableKind`; current block reports all signals through `getConnectableInfo` | PRESENT: `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:20-42`; `src/main/kotlin/mil/usn/asm/cable/CableKind.kt:6-41`. Archive: `/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/block/cable/BlockCable.kt:38-45,320-366` |
| Original `TileCable` lifecycle/network grouping | `TileCable`, `CableConnectionMaker`, `CableNetwork` | PRESENT current equivalent: `src/main/kotlin/mil/usn/asm/cable/CableNetwork.kt:38-83,98-151`; archive: `.../decompile_clean/asm/block/cable/TileCable.kt:28-84,118-335` |
| Original `ICableConnectableBlock.getInfo` | `ICableConnectableBlock.getConnectableInfo` | PRESENT with changed signature: `src/main/kotlin/mil/usn/asm/cable/CableInterfaces.kt:5-12`; archive: `.../decompile_clean/asm/cable/ICableConnectableBlock.kt:5-6` |
| Original `ICableConnectableTile.getCableExtendedLong` | Only `TileUYK43.getCableExtendedLong`; current interface has no such member | PARTIAL: `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43.kt:115-121`; interface `src/main/kotlin/mil/usn/asm/cable/CableInterfaces.kt:21-24`; archive interface `.../decompile_clean/asm/cable/ICableConnectableTile.kt:6-15` |
| Historical Cable-to-Cable renderer | No current `RenderCable` or equivalent found | MISSING current path. Archive renderer loops all `EnumFacing` and renders center/arms: `.../decompile_clean/asm/block/cable/RenderCable.kt:17-21,64-145` |
| Historical Cable-to-device extension renderer | No current Cable renderer consumes endpoint extension | MISSING consumer. Archive call and extension AABB: `.../decompile_clean/asm/block/cable/RenderCable.kt:117-132` |
| Historical ray selection (`func_149731_a`) | No current `BlockCable` selection override found | MISSING current directional path: archive `.../decompile_clean/asm/block/cable/BlockCable.kt:75-115` |
| Historical collision (`func_149743_a`) | No current `addCollisionBoxesToList`/equivalent on `BlockCable` | MISSING current directional path: archive `.../decompile_clean/asm/block/cable/BlockCable.kt:117-160` |
| Historical selected bounds (`func_149633_g`) | No current selected-bounds override on `BlockCable` | MISSING current directional path: archive `.../decompile_clean/asm/block/cable/BlockCable.kt:162-237` |
| Historical custom render ID / `RenderCable` binding | Current client proxy binds only device TESRs | MISSING current Cable binding: `src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt:31-56`; archive render ID `.../decompile_clean/asm/block/cable/BlockCable.kt:238-247` and renderer `RenderCable.kt:171-175` |
| Historical item variants/icons | Current subtype item and icon registration | PRESENT: `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:60-83`; assets `src/main/resources/assets/asm/textures/blocks/cable_0.png`, `_1.png`, `_2.png`. Preserve original item presentation. |

Historical geometry is evidence, not a current contract: archive `normalArm` is transverse
`0.4..0.6`, arm direction `0.6..1.0` (`RenderCable.kt:18,70-121`), while the current center
bound is `0.35..0.65` (`BlockCable.kt:24-29`).

## Registration, assets and client lifecycle

| Concern | Evidence | Result |
|---|---|---|
| Forge block/tile registration | `src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:91-100` | `BlockCable` registered as `Cable`; `TileCable` as `TileCable` |
| Three Cable icons | `BlockCable.kt:65-72`; three PNGs under `src/main/resources/assets/asm/textures/blocks/` | PRESENT; no cable-specific model/blockstate renderer found |
| Renderer binding | `ASMClientProxy.kt:31-56` | 0 Cable renderer bindings; 8 device TESR bindings |
| Generic model reload | `src/main/kotlin/mil/usn/asm/modelLoader/CustomModelLoader.kt:13-39` | MQO cache reload exists, but no Cable renderer/display-list consumer is registered |
| Alias | `src/main/kotlin/mil/usn/asm/cable/CableInterfaces.kt:26-27`; resolver `src/main/kotlin/mil/usn/asm/TickEventManager.kt:270-285`; proxy `src/main/kotlin/mil/usn/asm/block/hitbox/TileHitBox.kt:15` | PRESENT current alias implementation; accepted ADR-004 mapping is exercised by tests |

## Topology and endpoint inventory

| Concern | Current evidence | Result |
|---|---|---|
| Placement/removal and Tile lifecycle triggers | `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:44-58`; `CableNetwork.kt:73-81` | Dirty update requested on placement, removal, init and invalidation |
| Coalesced rebuild | `src/main/kotlin/mil/usn/asm/TickEventManager.kt:21-31,125-181,188-287` | Server rebuilds cable components and installs resolver after reset/connect/business scheduling |
| Six-neighbor physical topology | `src/main/kotlin/mil/usn/asm/cable/CableNetwork.kt:107-121,130-149,154`; resolver `CableConnectionResolver.kt:72-79` | PRESENT; six directions explicit |
| Signal compatibility | `src/main/kotlin/mil/usn/asm/cable/CableKind.kt:22-32`; `CableNetwork.kt:130-149`; `CableConnectionResolver.kt:50-69` | PRESENT; White/Black and Gray/Black compatibility is explicit |
| Direct and alias device lookup | `TickEventManager.kt:270-285` | PRESENT; aliases resolve to validated installed cores and do not become cable devices |
| Logical port graph | `src/main/kotlin/mil/usn/asm/cable/Ports.kt:24-214`; `PortsContainer.kt:13-91` | Separate from physical Cable membership |

The current implementation therefore distinguishes physical `CableNetwork` components, logical
Master/Slave port links, and client-synchronized device state. This inventory does not infer a
rendering contract from visual adjacency.

## Packet 96/99

| Packet | Registration / side | Handler and payload | Evidence |
|---|---|---|---|
| 96 `CABLE_CONNECTION_DATA_PACKET` | `src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt:60,184`; CLIENT | Chunk ID/data, bounded decode `src/main/kotlin/mil/usn/asm/network/tileSync/CableConnectionDataPacketMessage.kt:14-45`; server publication `src/main/kotlin/mil/usn/asm/cable/serializer/CableConnectionSync.kt:14-64` | Synchronizes CableDevice port graph; no physical Cable geometry fields |
| 99 `REQUEST_CABLE_CONNECTION_DATA` | `PacketHandlerASM.kt:61,187`; SERVER; policy `src/main/kotlin/mil/usn/asm/network/ServerPacketSecurity.kt:71-78` | Empty request and rate-limited server response `src/main/kotlin/mil/usn/asm/network/tileSync/RequestCableConnectionDataMessage.kt:12-29` | Client requests latest graph; no renderer-state payload |

## Tests and coverage boundary

| Test file | Directly proves | Does not prove |
|---|---|---|
| `src/test/kotlin/mil/usn/asm/cable/CableTest.kt:10-308` | Ports, same/different components, SignalKind barrier, alias resolver cases | Forge renderer, AABB, ray selection, actual client geometry |
| `src/test/kotlin/mil/usn/asm/cable/serializer/CableStateCodecTest.kt:17-118` | Port graph encode/apply and client restore | Physical Cable geometry |
| `src/test/kotlin/mil/usn/asm/cable/serializer/CableWireFormatTest.kt:16-169` | GZIP/chunk/reassembly and stale stream handling | Render integration |
| `src/test/kotlin/mil/usn/asm/network/CableConnectionPacketTest.kt:13-40` and `NetworkSecurityTest.kt:177-185` | Packet round trip, bounds and payload safety | Render/collision/selection |
| `src/test/kotlin/mil/usn/asm/registry/RegistryBlockTest.kt:34-64` | Tile constructor, 3 kinds, registry manifest/tab checks | Render-ID/resource binding |
| `src/test/kotlin/mil/usn/asm/block/hitbox/BigBlockLifecycleTest.kt:28-30` | Proxy is alias, not CableDevice/ticking member | Cable visual endpoint geometry |

No current test asserts Cable renderer registration, directional AABBs, four-way/five-way/six-way
rendered junctions, resource reload of a Cable renderer, or Cable-to-device visual extension.

## Evidence-supported gaps

1. Current `BlockCable` has center bounds only; historical arm/endpoint collision, selection and
   rendering methods are absent.
2. Current `ASMClientProxy` has no Cable renderer/render-ID registration.
3. The sole current `getCableExtendedLong` implementation is not part of the current Cable tile
   interface, and no current Cable block renderer consumes it.
4. Packet 96 contains device-port graph state, not physical Cable component or geometry state.
5. Geometry and resource-reload QA coverage is absent, despite topology/codec/alias tests.

## User-resource safety

Before and after this work, the main worktree's pre-existing user resource statuses were unchanged:

```text
D  src/main/resources/META-INF/AegisSystemMod_at.cfg
 M src/main/resources/assets/asm/sounds.json
 M src/main/resources/mcmod.info
```

This package did not open, modify, add, or stage those files.

## Files changed

Only:

`docs/reports/evidence/WP-M2-BO-011-cable-continuity-inventory.md`

No commit, merge, push, or test/build execution was performed.

## Commands and exit status

- Required repository searches and numbered source inspection: exit `0`.
- `git diff --no-index --check /dev/null docs/reports/evidence/WP-M2-BO-011-cable-continuity-inventory.md`: exit `1` as expected for a new-file comparison; no whitespace diagnostic was emitted. The report was not staged.
- Owned-file diff inventory: only the report path.
- Main worktree resource status check: exit `0`; existing `D/M/M` statuses unchanged.
- No full build or tests run.

## Uncertainties

- Archive decompiled source is historical evidence; geometry facts are not current implementation.
- This report does not rule whether physical topology can be derived locally for rendering or
  whether Packet 96 must change.
- This report does not choose renderer ownership, Block bounds, endpoint API, protocol, NBT,
  registration, or resource-lifecycle changes; those remain ARCH-010/Architect decisions.
