# WP-M2-ARCH-010 — Cable continuity and communication contract

## Status and executive ruling

**Architecture result: ACCEPTED.** The physical Cable renderer and matching world bounds may be
restored without changing Packet 96/99, NBT, GameRegistry names, save data, server authority, signal
compatibility, or the topology-update phase. The user accepted ADR-005, restoring the original default
`getCableExtendedLong(EnumFacing)` endpoint-geometry capability on `ICableConnectableTile`.

- `[CONFIRMED]` The current communication implementation already separates physical per-signal
  `CableNetwork` identity, logical Master/Slave `Connection` objects, and the Packet 96 client copy of
  the logical port graph. Missing world Cable arms do not prevent server communication.
- `[CONFIRMED]` Packet 96 has no Cable-block adjacency or geometry field and is neither necessary nor
  permitted as a render input. A client can derive Cable shape from synchronized block metadata and
  installed Tile/proxy state.
- `[CONFIRMED]` No current source or test proves a defect in the server connection algorithm for the
  migrated radar/terminal paths. What is missing is an end-to-end real-device topology test and
  runtime proof; Engineering must add that proof but must not alter port or packet production code
  unless the new test exposes a separately escalated defect.
- `[CONFIRMED]` The world-rendering, directional collision, ray and selection implementations are
  absent. A client-only `ISimpleBlockRenderingHandler` registration and common geometry helper are
  required.

`WP-M2-ENG-012` is **UNBLOCKED** under the exact implementation contract in this report; no further
product choice is required.

## Evidence

### Original geometry and connection predicate

| Conclusion | Level | Evidence |
|---|---|---|
| The world center is the cube `(0.4,0.4,0.4)–(0.6,0.6,0.6)`. | `CONFIRMED` | Archive `RenderCable.kt:70-76`; original `ASM.jar` `javap -p -c RenderCable.renderWorldBlock`, offsets 51–81. The original block constructor's fallback bound was `(0.35..0.65)`, but world render, collision, ray and selected bounds explicitly use the `0.4..0.6` center (`BlockCable.kt:75-80,113,158-168`). |
| One connected arm is produced independently for every one of the six `EnumFacing` values. The south-front canonical arm is `(0.4,0.4,0.6)–(0.6,0.6,1.0)` and is rotated to the requested facing. | `CONFIRMED` | Archive `RenderCable.kt:18,76-140`; `BlockCable.kt:86-113,117-160`; bytecode loops `EnumFacing.values()` and applies the converted canonical AABB. |
| A Cable connects visually/physically to a neighboring connectable block iff the source Cable kind and target block info share at least one `SignalKind`. | `CONFIRMED` | Archive `BlockCable.kt:320-383`; original bytecode `canConnectCableInternal`, offsets 21–139, performs set membership/`any`; `canConnectCable`, offsets 30–131, handles `BlockHitBox`. |
| Signal compatibility is White→White/Black and Gray→Gray/Black; Black carries both. White and Gray directly adjacent do not share a signal. | `CONFIRMED` | Archive `SignalKind.kt:15-22` plus `docs/cable/cable.md:9-21`; current `CableKind.kt:22-32` and per-signal grouping `CableNetwork.kt:130-149`. |
| The original renderer draws the same arm texture inside the neighboring device block for a positive endpoint extension. | `CONFIRMED` | Archive `RenderCable.kt:117-135`; bytecode offsets 339–470. The extension box is canonical `(0.4,0.4,0.0)–(0.6,0.6,length)`, rendered at the neighbor coordinate. |
| The dummy block is an unregistered, air-material icon delegate. It selects the source Cable metadata icon and does not introduce a block/item/Tile registry entry. | `CONFIRMED` | Archive `BlockCable.kt:385-431`; `IconDummyBlock.getIcon` delegates to `baseBlock` with its captured metadata. This is texture plumbing, not a persistent world block. |
| Original collision contains center plus every connected arm, and extends an arm into a neighboring device by that Tile's endpoint length. | `CONFIRMED` | Archive `BlockCable.kt:117-160`; original bytecode `func_149743_a`, offsets 112–463. |
| Original ray selection tests the center and each arm to the block face and chooses the closest hit. | `CONFIRMED` | Archive `BlockCable.kt:75-115`; bytecode `func_149731_a`, offsets 54–364. |
| Original selected bounds are one union envelope from the center to every connected block face; they do not include endpoint extension. | `CONFIRMED` | Archive `BlockCable.kt:162-235`. |
| Using the complete rendered component set for the current selected envelope, including endpoint extension, is a bounded correctness improvement so the visible/collidable extension is selectable. It must remain an outline only, never a solid collision cuboid. | `INFERENCE` / architecture decision | The promoted package requires rendered geometry, physical bounds and selection to agree. Component collision remains exact; only `getSelectedBoundingBoxFromPool` returns the union envelope. |

### Endpoint extension

| Endpoint | Original value | Level and evidence |
|---|---:|---|
| Default Cable-connectable Tile | `0.0` | `CONFIRMED`: archive `ICableConnectableTile.kt:6-17`; `ASM.jar` `ICableConnectableTile$DefaultImpls`, offsets 8–9. |
| UYK43 `UP`/`DOWN` | `0.0` | `CONFIRMED`: archive `TileUYK43.kt:104-117`; bytecode tableswitch offsets 20–100. |
| UYK43 four horizontal directions | `0.25` | `CONFIRMED`: same source/bytecode. Current `TileUYK43.kt:115-120` already retains the method but it is not part of the interface. |
| UYK44 all directions | `0.2` | `CONFIRMED`: archive `TileUYK44.kt:54-56`; bytecode offsets 8–11. Current UYK44 omitted it. |
| `TileHitBox` proxy | Delegate to linked core, otherwise `0.0` | `CONFIRMED`: archive `TileHitBox.kt:52-62`; bytecode offsets 8–41. Current ADR-004 alias validation is stricter and must be retained. |
| Migrated OPS/SPY radar Tiles | `0.0` default | `CONFIRMED`: archive `TileSurfaceRadarBase.kt:94-95` and `TileSPY1D.kt:97-98` delegate to the default; no device-specific positive value exists. |

An endpoint length is presentation/shape data only. Implementations must return a finite value in
`0.0..1.0`; the shape resolver treats a negative, non-finite, or greater-than-one result as `0.0`
and fails closed. It must never be serialized or used in the server port search.

### Current implementation and communication chain

- `[CONFIRMED]` Current `BlockCable.kt:24-40` has only a static center bound and no render type,
  directional collision, ray or selected-bounds override. `ASMClientProxy.kt:31-56` registers eight
  TESRs and no Cable block renderer.
- `[CONFIRMED]` `CableConnectionMaker` flood-fills six-neighbor Cable blocks, then assigns distinct
  `CableNetwork` identities per supported signal (`CableNetwork.kt:98-151`). An adjacent White/Gray
  pair can belong to the same raw flood-fill but is split into different signal networks.
- `[CONFIRMED]` `WorldCableConnectionResolver` connects devices only when both touch the same
  per-signal `CableNetwork`, the candidate supports that signal, its concrete type is allowed, and a
  slave-port getter exists (`CableConnectionResolver.kt:40-81`).
- `[CONFIRMED]` ADR-004 aliases resolve to one validated installed core in
  `TickEventManager.kt:270-285`. A proxy is never a `CableDevice`, port owner, topology member or
  Packet 96 record.
- `[CONFIRMED]` Server END-tick order is rebuild networks/resolvers → reset all logical links → connect
  all masters → run business phase → publish Packet 96 (`TickEventManager.kt:189-216`). Original
  ordering is the same (`ConnectionHandlerServer.kt:44-107`).
- `[CONFIRMED]` Cable placement/removal and Tile init/invalidation dirty the appropriate side
  (`BlockCable.kt:44-58`; `CableNetwork.kt:73-81`). Device registration in
  `CustomTileEntity.kt:34-45` and SPY multi-block placement/removal in `BigBlockPlacement.kt:112-151`
  also trigger convergence.
- `[CONFIRMED]` Packet 96 is a bounded, chunked server snapshot of `CableDevice` Master/Slave states,
  restored on the client by exact coordinates without topology search
  (`CableConnectionSync.kt:14-84`; `CableStateCodec.kt:11-105`; packet handler
  `CableConnectionDataPacketMessage.kt:14-45`). Packet 99 is an empty, rate-limited server request
  (`RequestCableConnectionDataMessage.kt:12-29`; `ServerPacketSecurity.kt:77,158-174`).
- `[CONFIRMED]` The migrated real radar paths have complete typed port getters:
  `TileSPY1D.kt:30-39` ↔ `TileUYK43_SPY1D.kt:40-64`, and
  `TileSurfaceRadarBase.kt:22-31` ↔ `TileUYK44SurfaceRadar.kt:11-22` ↔
  `TileUYK43_CD`. Existing `UYK43Test.kt:145-164` proves the business chain after manually binding
  ports, while `CableTest.kt:219-305` proves topology and alias resolution with test devices.
- `[INFERENCE]` The absence of a single test combining real device classes with the physical resolver
  is a proof gap, not evidence of a production defect. Weapon-mode stubs with incomplete port getters
  remain their owning M2 weapon backlog and must not be reclassified as a Cable failure.
- `[UNCERTAIN]` Packet 96 uses coordinates without a dimension field and the current server cache is
  process-global. No current reproduction proves cross-dimension client graph corruption. This is an
  existing protocol risk, not required for Cable rendering; changing it would require a separate
  ADR/protocol package and is explicitly outside `WP-M2-ENG-012`.

## Ruled contract

### One directional connection-state function

Engineering must implement one common, side-neutral function equivalent to:

```text
connectionAt(world, sourceCablePos, facing) -> Disconnected | Connected(extensionLength)
```

It is the only source of direction masks for world rendering, component collision, ray tracing,
selected envelope and endpoint extension. Its exact rules are:

1. Read the source Cable metadata at `sourceCablePos`. Metadata `0/1/2` maps to
   `White/Gray/Black`. Invalid/unknown metadata produces center-only geometry and no arms.
2. Compute the adjacent coordinate using the six Forge `EnumFacing` offsets.
3. If the adjacent block is `BlockCable`, derive its signals from its live metadata. Do **not** use
   current `BlockCable.getConnectableInfo`, which describes the block type as a whole and reports both
   signals without world metadata.
4. If the adjacent Tile is a `CableDeviceAlias`, resolve the validated installed core. On success,
   obtain target connection info from the core block at the core coordinate; on a missing/dangling/
   cross-world alias return `Disconnected`. The proxy itself remains only an access coordinate.
5. Otherwise require the adjacent block to implement `ICableConnectableBlock` and use its current
   `getConnectableInfo(adjacentPos)`. A missing Tile does not suppress an otherwise valid block-face
   arm, but yields zero endpoint extension.
6. Return `Connected` only when the source Cable's signals intersect the resolved target block's
   signals. This describes a physically compatible join, not an established Master/Slave connection.
7. Obtain extension only from the directly adjacent `ICableConnectableTile` through the restored
   default method. `TileHitBox` delegates through its validated core. Sanitize invalid lengths to
   zero. Pass the facing **from Cable toward endpoint**, matching original bytecode.

No render/collision call may inspect `CableNetwork`, `MasterPort`, `SlavePort`, Packet 96 state,
`accept`, or client business state. Conversely, server topology and business code must not inspect
render masks or endpoint lengths.

### Geometry consumers

- The disconnected center component is exactly `(0.4, 0.4, 0.4)` to `(0.6, 0.6, 0.6)`.
- Each `Connected` direction rotates the canonical arm `(0.4, 0.4, 0.6)` to
  `(0.6, 0.6, 1.0)` into that facing. A positive endpoint extension adds the adjacent-cell component
  `(0.4, 0.4, 0.0)` to `(0.6, 0.6, extensionLength)`, rotated consistently for that facing.
- `[CONFIRMED]` Original endpoint-extension rendering used the source Cable metadata to select a
  dummy block whose icon delegated to the matching Cable icon. The current implementation may use
  either a private, unregistered icon-delegating block or a strictly scoped `RenderBlocks` override
  texture. It must not register the dummy block, create an item, or add save-visible identity.
- `addCollisionBoxesToList` adds the center, each connected arm and each positive extension as
  separate AABBs after query-mask intersection. It must never replace them with their union; the
  empty corners remain non-solid.
- `collisionRayTrace` tests the same center, arms and extensions and returns the nearest hit. Any
  temporary mutable block bounds must be restored in `finally`, including an exceptional exit.
- `[INFERENCE / ACCEPTED CURRENT CONTRACT]` `getSelectedBoundingBoxFromPool` returns the enclosing
  union of the complete current components, including extension. The original selection envelope
  included connected faces but not the endpoint extension; including the extension makes current
  selection agree with the ruled single directional shape without turning the union into collision.
- The world renderer draws the center, arms and extensions from the same directional states. It must
  restore `RenderBlocks` bounds, UV-rotation fields and any override texture in `finally`; no shared
  renderer field may retain a Cable position, mask, metadata or endpoint length between calls.

### Client renderer and lifecycle ownership

- Add one client-only `ISimpleBlockRenderingHandler`. Allocate and register its dynamic render ID in
  `ASMClientProxy.callRegisterRenderer`. `BlockCable.getRenderType` may read the ID through a small
  common-side holder containing only an integer; common/server class loading must never link the
  client renderer class.
- `[CONFIRMED]` A dynamic block-render ID is neither a GameRegistry name nor persisted save data.
  Existing `Cable` and `TileCable` registration names remain unchanged.
- The handler is world-only: `shouldRender3DInInventory` is false and inventory rendering is a no-op.
  Preserve the accepted current 2D icons for all three Cable variants in hand, inventory and drops;
  do not restore the original 3D inventory renderer.
- Recompute shapes directly from the supplied `IBlockAccess` for every render. Do not retain a
  display-list or directional-mask cache and do not use Packet 96 state. Normal chunk rebuilding and
  texture-atlas reload (`F3+T`) therefore recreate visual geometry without a custom cache lifecycle.
- Cable placement, removal, metadata changes and ordinary neighbor changes must request client
  rerender for the Cable position. When a proxy receives its existing S35 Tile description packet,
  `TileHitBox.onDataPacket` must request rerender for itself and its six adjacent Cable positions so
  a newly learned core link can change visual extension. This is client presentation invalidation
  only: it must not dirty server topology, mutate NBT, send a new packet, or register another device.
- Collision, ray and selection queries read live world/Tile state and need no persistent invalidation
  cache.

## Communication ruling

```text
SERVER, logical authority
world mutations -> END-tick CableNetwork rebuild (per SignalKind)
                -> MasterPort/SlavePort resolve and accept
                -> business update
                -> Packet 96 logical graph snapshot
                -> client-side port graph

CLIENT, local presentation
Cable metadata + neighboring block/Tile + validated proxy link
                -> directional arms and endpoint extension only
```

These flows must remain separate. A visible arm proves only that the two block faces share at least
one `SignalKind`; it does not prove a usable master/slave pair, matching concrete device type, free
slave, successful `accept`, or established business communication. Conversely, Packet 96 must not
be required before Cable geometry appears. No new packet, Packet 96 field, NBT key, registry entry,
authority change or topology phase is justified by this package.

## Accepted ADR — restore endpoint extension on the Cable Tile contract

**Status: Accepted by the user.**

### Context

`[CONFIRMED]` The original public `ICableConnectableTile` contract declared
`getCableExtendedLong(EnumFacing)` with a default `0.0`. Its bytecode, UYK43/UYK44 overrides and
`TileHitBox` forwarding are exact evidence. The migrated interface omitted that member, so the
original endpoint geometry cannot be restored without changing a public Kotlin/Java interface.

### Decision proposed

Add the following read-only shape query to `ICableConnectableTile`:

```text
fun getCableExtendedLong(side: EnumFacing): Double = 0.0
```

`TileUYK43` declares its existing method as the override: horizontal faces return `0.25`, vertical
faces return `0.0`. `TileUYK44` returns `0.2` for every face. `TileHitBox` delegates to its validated,
same-world installed core and otherwise returns `0.0`. All other implementers inherit zero. The
method is presentation/collision geometry only and must not affect topology, port ownership,
serialization, registration, persistence or authority.

### Compatibility and alternatives

- The default implementation is source-compatible with current in-tree implementers. Kotlin emits a
  `DefaultImpls` path, but an independently compiled third-party implementer of the migrated
  interface could face JVM ABI compatibility risk. No supported external implementer is currently
  known. This public-API risk is why acceptance is required.
- A type switch from Cable code to UYK43/UYK44/TileHitBox is rejected: it reverses ownership and
  creates a cross-module device list inside the Cable subsystem.
- Inferring extension from a device block's global bounds is rejected: multi-part and directional
  devices do not expose a unique per-face connection depth through that API.
- Omitting endpoint extension is rejected if original continuous device geometry is required; it
  leaves the explicit objective unmet.

ADR-005 authorizes this interface restoration. No other ADR is required: the renderer ID is private
runtime state and all save/wire/registry/lifecycle authority surfaces remain unchanged.

## WP-M2-ENG-012 implementation contract

### Objective

Restore continuous Cable world geometry and prove that real device communication still converges
through the existing server-authoritative network/port/Packet 96 pipeline, without changing accepted
Cable item appearance or any persistence/protocol contract.

### Exact production scope after ADR acceptance

- `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt`
- `src/main/kotlin/mil/usn/asm/cable/CableInterfaces.kt` — only the accepted default extension method
- `src/main/kotlin/mil/usn/asm/cable/CableGeometry.kt` — new side-neutral shape resolver
- `src/main/kotlin/mil/usn/asm/cable/CableRenderType.kt` — new integer-only common holder
- `src/main/kotlin/mil/usn/asm/cable/client/CableWorldRenderer.kt` — new client-only handler
- `src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt` — renderer registration only
- `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43.kt` — mark the existing method as override
- `src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44.kt` — exact `0.2` override
- `src/main/kotlin/mil/usn/asm/block/hitBox/TileHitBox.kt` — validated delegation and client rerender

No other production file is authorized. In particular, do not modify `CableNetwork`,
`CableConnectionResolver`, `Ports`, tick-phase ordering, serializers, Packet 96/99, packet IDs,
security guards, registry names, NBT, assets, item icons, radar physics or device port definitions.

### Exact automated-test scope

- New `src/test/kotlin/mil/usn/asm/cable/CableGeometryTest.kt`.
- New `src/test/kotlin/mil/usn/asm/cable/CableCommunicationIntegrationTest.kt`.
- `CableTest.kt` only if a shared physical-world fixture must be exposed or reused.
- `BigBlockLifecycleTest.kt` only for proxy extension delegation and S35 client-render invalidation.
- `RegistryBlockTest.kt` only to assert the unchanged `Cable`/`TileCable` registration contract.

Required cases:

1. Exact center and six rotated AABBs; all 64 directional masks; component collision, nearest ray and
   union-only selection envelope.
2. All 3×3 Cable-kind adjacencies: White↔Gray disconnected; Black joins either compatible kind;
   visual compatibility must not merge separate per-signal networks.
3. Direct endpoint, valid alias, repeated alias coordinate, dangling link, wrong-world core and
   missing Tile. A proxy must never become a `CableDevice` or duplicate topology member.
4. Default `0.0`, UYK43 horizontal `0.25`/vertical `0.0`, UYK44 six-face `0.2`, proxy delegation and
   invalid-value fail-closed behavior.
5. At least one real migrated SPY↔UYK43 and one surface-radar↔UYK44 path connected through the
   physical maker/resolver rather than manual port assignment; removal and next END-tick reconnect.
6. An arm remains visible when signal-compatible but logical connection is denied by type, missing
   port getter, occupied slave or `accept`; business behavior must follow the logical link only.
7. Existing Packet 96 round-trip, stale-port clearing, audience and Packet 99 request tests remain
   unchanged; no geometry or Cable block record appears in the payload.
8. Renderer types stay client-only; dedicated-server class loading succeeds; registry names and
   three 2D item variants remain unchanged.

Run focused tests and the clean suite under JDK 8, then a whitespace check. Do not treat the known
Kotlin 1.7/JDK 25 failure as product evidence.

```text
JAVA_HOME=<JDK_8> ./gradlew test --tests '*CableGeometryTest' --tests '*CableCommunicationIntegrationTest'
JAVA_HOME=<JDK_8> ./gradlew clean test
git diff --check
```

## WP-M2-QA-013 acceptance matrix

| Gate | Required observation |
|---|---|
| Basic world shape | Each of White/Gray/Black renders center-only when isolated, then correct X/Y/Z straight arms and every single facing. |
| Junctions | Corner, T, four-, five- and six-way junctions have no missing face, duplicate arm, z-fighting seam or solid union corner. |
| Mixed kinds | All 3×3 neighbor pairs follow `SignalKind` intersection; White↔Gray does not visually join; Black joins compatible faces. |
| Direct devices | UYK43 extends `0.25` horizontally and zero vertically; UYK44 extends `0.2` on all six faces; radar/SPY defaults stay zero. |
| SPY proxy | Representative V5/V6 proxy faces visually/collidably join one validated core; dangling proxy fails closed; Packet 96 contains only the core device. |
| Physical geometry | Entity collision covers center, connected arms and positive extension only; empty union corners remain traversable; ray hit and outline agree with the ruled shape. |
| Break/reconnect | Breaking/replacing Cable, endpoint, proxy or core removes/recreates geometry and logical links after the normal server END cycle with no ghost arm or stale business link. |
| Visual is not authority | Disabled/occupied/missing-port/type-rejected endpoints may retain a compatible arm but cannot communicate; QA records this as correct separation, not a visual bug. |
| Save/rejoin/chunk | Save/reload, chunk unload/reload, client rejoin and Packet 99 resync restore logical graphs; visual shape remains derivable before/independent of Packet 96 ordering. |
| Multi-side | Dedicated server with two clients shows the same world shape; no client renderer class is loaded on the server. |
| Resource reload/items | `F3+T` rebuilds correct Cable geometry; hand, inventory and dropped items retain the accepted 2D icon for metadata 0/1/2. |
| Regression | Existing UYK43/UYK44/SPY/OPS rendering, Packet 96 security/audience tests and the current 193-test baseline remain green under JDK 8. |

QA must preserve focused test output, clean-suite output and screenshots for isolated, six-way,
mixed-kind, UYK43/UYK44 and proxy cases. Attribute failures to geometry, client invalidation or logical
connection phase before escalation; QA does not repair code.

## Architecture gates and unresolved questions

1. **Resolved:** the user accepted ADR-005 and the public
   `ICableConnectableTile.getCableExtendedLong` default method.
2. Packet 96's lack of a dimension field remains `[UNCERTAIN]`. If a cross-dimension reproduction is
   produced, open a separate protocol/authority ADR; it is not a reason to delay local Cable geometry.
3. No other product decision is unresolved. Existing server authority, SignalKind meaning,
   Master/Slave lifecycle, Packet 96 semantics, registry/NBT compatibility and 2D item presentation
   are retained.

## Files and verification

- Changed by this architecture package: only
  `docs/reports/architecture/WP-M2-ARCH-010-cable-contract.md`.
- Production, tests, assets, specifications, ADR ledger and `docs/tasks/ACTIVE.md` were not changed.
- Archive/source searches, model/API inspection and every cited `javap -p -c` invocation completed
  with exit code `0`. Forge 1.7.10 renderer method/signature inspection completed with exit code `0`.
- No Gradle build was run; this was a documentation-only architecture investigation.
- Worktree: shared `/Users/akiyama/IdeaProjects/Aegis-System-Mod`; branch `main`; inspected HEAD
  `706518da138e4d320ce8c5b9b4d7065288b31529`, equal to `origin/main` at start. No commit, merge or
  push was performed.
