# SPY-1D V5/V6 multi-block placement and collision contract

This specification is the architecture output of `WP-M2-ARCH-002`. Engineering remains blocked until
the Proposed ADR named below is accepted. Labels mean: `CONFIRMED` is directly established by current
code, original bytecode, or the checked-in MQO; `INFERENCE` is the bounded conclusion from those facts;
`UNCERTAIN` is not authorized for implementation.

## Ruling

- **CONFIRMED:** V5 and V6 are multi-block structures. Their core Block owns metadata, Tile state,
  rendering, activation, power, and the single item/drop. Remote occupied cells require a proxy Block
  and proxy Tile which point back to that core.
- **CONFIRMED:** Current ordinary `ItemBlock` leaves the core at the ordinary clicked/adjacent cell.
  Both original geometries have `minY = -2`; therefore the visible/collision volume extends two blocks
  below that cell. The original `ItemBigBlock` instead adds `+2` to the core Y coordinate.
- **CONFIRMED:** A core-only oversized AABB cannot restore remote collision, selection, or ray tracing.
  Minecraft asks only Blocks in the queried cells to contribute collision; an air cell cannot delegate
  to a distant core. Proxies are therefore required, not an optional optimization.
- **DECISION (Proposed ADR-004):** Restore a single generic proxy Block/Tile and custom `ItemBigBlock`,
  with transactional server-owned placement, ownership-checked cleanup, the original local geometry,
  and unchanged V5/V6 registry names, metadata meanings, assets, radar behavior, and item icons.

## Facing, metadata, rendering, and anchor

**CONFIRMED:** The source geometry faces SOUTH. Metadata and accepted renderer angles are:

| metadata | facing | renderer angle | point transform from SOUTH `(x,z)` |
|---:|---|---:|---|
| 0 | SOUTH | 0 degrees | `(x,z)` |
| 1 | EAST | 270 degrees | `(1-z,x)` |
| 2 | NORTH | 180 degrees | `(1-x,1-z)` |
| 3 | WEST | 90 degrees | `(z,1-x)` |

Each transformed AABB is min/max normalized after transformation, then translated by the core world
coordinate. Existing world metadata is never remapped.

**CONFIRMED:** Original placement metadata is
`floor(((rotationYaw + 225) * 4 / 360) + 2.5) & 3`. Current V5/V6 omit `+225`, so new placements are
rotated relative to the original. Engineering restores the original expression for new placements only.

**CONFIRMED:** After vanilla clicked-cell replacement/side adjustment, add this facing-specific vector
to obtain the core coordinate:

| variant | NORTH | SOUTH | EAST | WEST |
|---|---|---|---|---|
| V5 | `(-1,+2,-1)` | `(+1,+2,+1)` | `(-1,+2,+1)` | `(+1,+2,-1)` |
| V6 | `(-2,+2,-2)` | `(+2,+2,+2)` | `(-2,+2,+2)` | `(+2,+2,-2)` |

The `+2` makes local `minY=-2` stand on the placement surface. Placement is invalid if any resulting
occupied cell lies outside Y `0..255`.

## Exact local AABB inventory

**CONFIRMED:** Constructor bytecode and the archived source agree on all values and counts. Coordinates
below are SOUTH-local `(minX,minY,minZ; maxX,maxY,maxZ)`. Reversed source endpoints in V5 boxes 19 and
22 are intentional input and must be normalized, not rejected.

### V5 — 43 boxes

```text
01 (-1,-2,-1; 1.5,3,1.5)       02 (-1,-2,1.5; .5,3,3)
03 (1.5,-2,-1; 3,3,.5)         04 (0,3,2; .5,4,2.5)
05 (0,3,2.5; .5,4,3)           06 (.5,3,2; 1,4,2.5)
07 (1,3,1; 1.5,4,1.5)          08 (2,3,.5; 2.5,4,1)
09 (2.5,3,0; 3,4,.5)           10 (2,3,0; 2.5,4,.5)
11 (.5,2.5,1.5; 1,3,2.5)       12 (1.5,2.5,.5; 2.5,3,1)
13 (-1,2.5,3; -.5,4,4)         14 (3,2.5,-1; 4,4,-.5)
15 (-.5,2.5,3; 0,4,3.5)        16 (1,2.5,1.5; 1.5,4,2)
17 (1.5,2.5,1; 2,4,1.5)        18 (3,2.5,-.5; 3.5,4,0)
19 (4,1,-1; 3,2.5,0)           20 (.5,1,1.5; 1.5,2.5,2.5)
21 (1.5,1,.5; 2.5,2.5,1.5)     22 (-1,1,4; 0,2.5,3)
23 (3,1,0; 3.5,2.5,.5)         24 (2.5,1,.5; 3,2.5,1)
25 (1.5,1,1.5; 2,2.5,2)        26 (.5,1,2.5; 1,2.5,3)
27 (0,1,3; .5,2.5,3.5)         28 (-1,-.5,3; .5,1,4)
29 (.5,-.5,1.5; 1.5,1,3)       30 (1.5,-.5,.5; 3,1,1.5)
31 (3,-.5,-1; 4,1,.5)          32 (.5,-.5,3; 1,1,3.5)
33 (2,-.5,1.5; 2.5,1,2)        34 (1.5,-.5,1.5; 2,1,2)
35 (1.5,-.5,2; 2,1,2.5)        36 (3,-.5,.5; 3.5,1,1)
37 (-1,-2,3; 1,-.5,4)          38 (3,-2,-1; 4,-.5,1)
39 (.5,-2,1.5; 3,-.5,2)        40 (1.5,-2,.5; 2,-.5,3)
41 (1,-1,3; 1.5,-.5,3.5)       42 (2,-1,2; 2.5,-.5,2.5)
43 (3,-1,1; 3.5,-.5,1.5)
```

### V6 — 48 boxes

```text
01 (-2,-2,-2; 1,3,1)           02 (-2,-2,1; 0,3,2)
03 (-2,-2,2; -1,3,3)           04 (2,-2,-2; 3,3,-1)
05 (1,-2,-2; 2,3,0)            06 (-2,2.5,3; -1.5,4,4)
07 (-1.5,2.5,3; -1,4,3.5)      08 (-1,2.5,2; -.5,4,3)
09 (-.5,2.5,2; 0,4,2.5)        10 (0,2.5,1; .5,4,2)
11 (.5,2.5,1; 1,4,1.5)         12 (1,2.5,.5; 1.5,4,1)
13 (1,2.5,0; 2,4,.5)           14 (2,2.5,-.5; 2.5,4,0)
15 (2,2.5,-1; 3,4,-.5)         16 (3,2.5,-1.5; 3.5,4,-1)
17 (3,2.5,-2; 4,4,-1.5)        18 (-2,1,3; -1,2.5,4)
19 (-1,1,2; 0,2.5,3)           20 (0,1,1; 1,2.5,2)
21 (1,1,0; 2,2.5,1)            22 (2,1,-1; 3,2.5,0)
23 (3,1,-2; 4,2.5,-1)          24 (-1,1,3; -.5,2.5,3.5)
25 (0,1,2; .5,2.5,2.5)         26 (1,1,1; 1.5,2.5,1.5)
27 (2,1,0; 2.5,2.5,.5)         28 (3,1,-1; 3.5,2.5,-.5)
29 (-2,-.5,3; -.5,1,4)         30 (-1,-.5,2; .5,1,3)
31 (0,-.5,1; 1.5,1,2)          32 (1,-.5,0; 2,1,1.5)
33 (2,-.5,-1; 3,1,.5)          34 (3,-.5,-2; 4,1,-.5)
35 (-.5,-.5,3; 0,1,3.5)        36 (.5,-.5,2; 1,1,2.5)
37 (2,-.5,.5; 2.5,1,1)         38 (3,-.5,-.5; 3.5,1,0)
39 (-2,-2,3; 0,-.5,4)          40 (-1,-2,2; 1,-.5,3)
41 (0,-2,1; 2,-.5,2)           42 (2,-2,-1; 3,-.5,1)
43 (3,-2,-2; 4,-.5,0)          44 (1,-2,0; 2,-.5,1)
45 (0,-1,3; .5,-.5,3.5)        46 (1,-1,2; 1.5,-.5,2.5)
47 (2,-1,1; 2.5,-.5,1.5)       48 (3,-1,0; 3.5,-.5,.5)
```

## Selection envelope and occupied proxy cells

**CONFIRMED:** The selection envelope is V5 `(-1,-2,-1; 4,4,4)` and V6
`(-2,-2,-2; 4,4,4)`, transformed exactly like the component boxes and translated to the core.
Per-facing local envelopes are:

| variant | SOUTH | NORTH | EAST | WEST |
|---|---|---|---|---|
| V5 | `(-1,-2,-1;4,4,4)` | `(-3,-2,-3;2,4,2)` | `(-3,-2,-1;2,4,4)` | `(-1,-2,-3;4,4,2)` |
| V6 | `(-2,-2,-2;4,4,4)` | `(-3,-2,-3;3,4,3)` | `(-3,-2,-2;3,4,4)` | `(-2,-2,-3;4,4,3)` |

**CONFIRMED:** For every normalized component AABB, occupied cells are the integer Cartesian product
`floor(min)` through `ceil(max)-1`; union all products and remove core `(0,0,0)`. V5 has exactly 102
proxy cells per facing; V6 has exactly 139. The following is the complete SOUTH inventory, compacted as
`z : x-range(s)` for each Y. Other facings are the exact bijections `N=(-x,y,-z)`,
`E=(-z,y,x)`, `W=(z,y,-x)` applied to every listed SOUTH cell.

### V5 SOUTH — 102 proxy cells

```text
y=-2  z=-1:-1..3; z=0:-1..3; z=1:-1..2; z=2:-1..1; z=3:-1..0
y=-1  z=-1:-1..3; z=0:-1..3; z=1:-1..3; z=2:-1..2; z=3:-1..1
y= 0  z=-1:-1..3; z=0:-1|1..3; z=1:-1..2; z=2:-1..1; z=3:-1..0
y= 1  z=-1:-1..3; z=0:-1..3; z=1:-1..2; z=2:-1..1; z=3:-1..0
y= 2  z=-1:-1..3; z=0:-1..3; z=1:-1..2; z=2:-1..1; z=3:-1..0
y= 3  z=-1:3; z=0:2; z=1:1; z=2:0; z=3:-1
```

### V6 SOUTH — 139 proxy cells

```text
y=-2  z=-2:-2..3; z=-1:-2..3; z=0:-2..2; z=1:-2..1; z=2:-2..0; z=3:-2..-1
y=-1  z=-2:-2..3; z=-1:-2..3; z=0:-2..3; z=1:-2..2; z=2:-2..1; z=3:-2..0
y= 0  z=-2:-2..3; z=-1:-2..3; z=0:-2..-1|1..2; z=1:-2..1; z=2:-2..0; z=3:-2..-1
y= 1  z=-2:-2..3; z=-1:-2..3; z=0:-2..2; z=1:-2..1; z=2:-2..0; z=3:-2..-1
y= 2  z=-2:-2..3; z=-1:-2..3; z=0:-2..2; z=1:-2..1; z=2:-2..0; z=3:-2..-1
y= 3  z=-2:3; z=-1:2; z=0:1; z=1:0; z=2:-1; z=3:-2
```

**CONFIRMED:** Parsed MQO vertex bounds are V5 `(-1.5,-2,-1.5)..(3.5,4,3.5)` and V6
`(-2.5,-2,-2.5)..(3.5,4,3.5)` after the loader's `/100` conversion. The TESR translates by
`(+0.5,0,+0.5)`, yielding exactly the SOUTH selection envelopes above.

## Placement transaction and side ownership

The following is the accepted implementation contract if ADR-004 is accepted:

1. **CONFIRMED/DECISION:** The custom item preserves vanilla replacement/side adjustment, then computes
   metadata, core offset, world boxes, and occupied cells. It inherits the core Block icon and does not
   add a 3D item renderer.
2. **DECISION:** The server is the only mutation authority. The client may return handled for hand
   animation but must not install or remove blocks. Normal Block/Tile chunk updates and the proxy Tile's
   vanilla S35 description packet synchronize clients; no SimpleImpl packet is added.
3. **CONFIRMED/DECISION:** Before mutation, reject zero stack, invalid side, any Y outside `0..255`, any
   cell the player cannot edit, any non-replaceable/otherwise unplaceable cell, and any exact component
   AABB colliding with an entity. Check every occupied cell, not only the core.
4. **DECISION:** Snapshot every replaceable cell that may be overwritten. Install the core with final
   metadata and then all proxies. Every proxy Tile must be created and linked before success is exposed.
   If any write, Tile creation, or callback fails, remove all new structure cells, restore snapshots,
   leave the stack unchanged, and emit no drop. Only a complete transaction plays sound/decrements one.
5. **DECISION:** Do not force-load distant chunks. The footprint is local, but placement must fail before
   mutation if every touched chunk is not available to the server.
6. **CONFIRMED:** Forge 1.7.10 replaces the Block before invoking old `breakBlock`, while the old Tile is
   still readable during that callback and is removed afterward. Core cleanup must therefore use the
   callback's old metadata and the old core coordinate, not query the new Block for orientation.

The original item performed the same obstruction/entity preflight but its proxy installation was not
transactional. **INFERENCE:** retaining that partial-write failure mode would permit orphan proxies and
is not safe in the rewrite; rollback is the smallest justified hardening and does not change successful
placement behavior.

## Proxy ownership, interaction, collision, cleanup, and Cable boundary

- **CONFIRMED/DECISION:** Register one invisible, non-opaque, non-normal proxy Block with a no-arg Tile.
  Its Tile persists absolute core coordinates using exactly three integer keys: `cx`, `cy`, `cz`, and
  sends the same values in its vanilla S35 description packet. Missing/incomplete keys mean unlinked;
  they must never default to a destructive `(0,0,0)` target.
- **DECISION:** A proxy may act only when the target is V5/V6, its metadata-derived occupied set contains
  this proxy cell, and this cell's Tile points to that target. Invalid/orphan state fails closed: no
  collision delegation to an arbitrary block, no arbitrary destruction, and no item drop.
- **CONFIRMED/DECISION:** Core and valid proxies contribute the core's rotated component boxes to
  `addCollisionBoxesToList`; Minecraft's search AABB filters them. Core and valid proxies return the
  rotated full selection envelope. Proxy activation and pick-block delegate to the owning core.
- **DECISION:** Breaking the core removes only proxies whose Tile links back to that exact core. Breaking
  a valid proxy destroys the owning core once; core cleanup then removes all siblings. Cleanup is
  idempotent under Forge's replacement-before-`breakBlock` order. Proxies drop nothing. The core drops
  exactly one ordinary V5/V6 item; creative behavior remains vanilla.
- **CONFIRMED:** All six cells adjacent to each core belong to both variants' proxy set. A non-Cable proxy
  would make the core unreachable by physical cable after faithful proxy restoration.
- **DECISION (ADR-004):** A valid proxy Tile forwards Cable capability to the same core Tile but never
  becomes a second device, port, or network member. This restores the original access-surface behavior
  without changing Cable traversal code, signal kinds, or core power semantics. Invalid proxies expose
  no Cable capability. No file under `mil/usn/asm/cable` is in Engineering scope.

## Registry, save, and rollout contract

- **CONFIRMED:** Current canonical core registrations remain `asm:SPY1D_V5` / tile
  `Tile_SYP1D_V5` and `asm:SPY1D_V6` / tile `Tile_SYP1D_V6`. No core registry or NBT field changes.
- **CONFIRMED:** Original local registration strings were `SPY1D_V5`, `SPY1D_V6`, `HitBoxBlock`, and
  `TileHitBox`; V5/V6 used an explicitly registered `ItemBigBlock`, and the proxy used an inert explicit
  item. The original mod id was `AegisSystemMod`, while the rewrite mod id is `asm`.
- **DECISION (ADR-004):** Add canonical current `asm:HitBoxBlock` and Tile id `TileHitBox`; change only
  the item classes bound to the existing V5/V6 block registry names. Do not change their names or icons.
- **DECISION:** Existing rewrite saves containing core-only V5/V6 continue to load with unchanged
  metadata/state but are not auto-expanded: automatic proxy creation could overwrite builds added in
  the formerly-air footprint. They gain full structure behavior after break/replacement.
- **DECISION:** Newly placed structures and restored original-format proxy Tiles save/reload normally.
  Downgrading to a build without `asm:HitBoxBlock` is not clean; remove affected structures before
  rollback. Engineering must not add a silent world scan or core NBT migration.
- **UNCERTAIN / OUT OF SCOPE:** Direct import of an original 1.5.7a world also needs namespace remapping
  from `AegisSystemMod:*` to `asm:*` for the core and proxy entries. That broader migration is not
  currently implemented or authorized and requires a separate evidence/migration package.

## Exact Engineering contract — WP-M2-ENG-003

### Objective

After ADR-004 acceptance, implement exactly this geometry, server-owned transactional placement,
proxy collision/selection/interaction, lifecycle cleanup, Cable forwarding, and compatibility behavior.

### Authorized production files

Create only:

- `src/main/kotlin/mil/usn/asm/block/hitbox/BigBlockGeometry.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/BigBlockContainer.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/BigBlockPlacement.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/ItemBigBlock.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/BlockHitBox.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/ItemBlockHitBox.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/TileHitBox.kt`

Modify only:

- `src/main/kotlin/mil/usn/asm/radar/spy1d_V5/BlockSPY1DV5.kt`
- `src/main/kotlin/mil/usn/asm/radar/spy1d_V6/BlockSPY1DV6.kt`
- `src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt`

`BigBlockGeometry` owns the immutable tables and pure rotation/cell computation;
`BigBlockPlacement` owns preflight/transaction/rollback; `BigBlockContainer` owns core collision,
selection, and cleanup; proxy classes own only validated delegation. Reflection-instantiated Item/Tile
constructors must remain Java/Forge compatible.

### Authorized tests

Create only:

- `src/test/kotlin/mil/usn/asm/block/hitbox/BigBlockGeometryTest.kt`
- `src/test/kotlin/mil/usn/asm/block/hitbox/BigBlockPlacementTest.kt`
- `src/test/kotlin/mil/usn/asm/block/hitbox/BigBlockLifecycleTest.kt`
- `src/test/kotlin/mil/usn/asm/block/hitbox/BigBlockTestWorld.kt`

Modify only:

- `src/test/kotlin/mil/usn/asm/registry/RegistryBlockTest.kt`
- `src/test/kotlin/mil/usn/asm/radar/SPY1DPlacementContractTest.kt` if it exists at implementation
  start; otherwise create it at that exact path.

### Do not change

No Cable package file, packet, core/proxy names beyond ADR-004, core NBT, asset, renderer/model transform,
radar range/physics/power logic, other Block/Tile placement, item icon, or automatic legacy-world scan.

### Automated acceptance (JDK 8)

- Assert all 43/48 boxes exactly; rotation results and selection envelopes for four metadata values;
  102/139 proxy cells for each facing; clicked-cell-to-core offsets and original yaw/meta quadrants.
- Assert obstruction for every occupied cell, entity collision for every component box, build-height and
  permission rejection, and that failed placement changes no cell, Tile, stack, sound, or drop.
- Inject failure at core write, proxy write, and proxy Tile-link stages; assert complete snapshot restore.
- Assert successful placement creates one core plus exactly 102/139 owned proxies, consumes one item,
  and does not create a custom packet.
- Assert core break and every representative proxy break yield one core drop, zero proxy drops, no
  siblings/orphans, no recursion, and never destroy an unrelated/repointed core.
- Assert `cx/cy/cz` round trip and S35 round trip, missing-key fail-closed behavior, save/reload ownership,
  unchanged core registry/tile names, new proxy names, custom V5/V6 item class, inert proxy item, and
  inherited `asm:spy` item icon behavior.
- Assert a Cable touching a valid proxy resolves the same single core device; orphan proxy resolves none;
  existing core Cable behavior and all Cable topology tests remain unchanged.

Run with JDK 8:

```text
./gradlew clean test assemble --no-daemon
git diff --check
```

## QA contract — WP-M2-QA-004

On the integrated ADR-accepted candidate and JDK 8, verify in a real client/server world:

- V5 and V6, all four player quadrants: model base rests on the clicked surface and visual facing agrees
  with metadata; selection covers the whole structure.
- Walk/fly/entity collision samples at base, diagonal arms, upper tips, and remote cells for both variants;
  no collision outside component boxes even inside the selection envelope.
- Obstruct one low, high, and remote proxy cell and intersect one component with an entity; each placement
  is rejected without item loss or partial blocks.
- Break the core and a near/far proxy in survival and creative; exactly one core item where vanilla
  survival permits, no proxy item, no orphan proxy, and no unrelated block destruction.
- Save/quit/rejoin and server restart preserve a newly placed structure, proxy linkage, selection,
  collision, activation, rendering, power, and one-device Cable connectivity.
- Load a pre-change core-only save: it must load without crash/data rewrite and remain untouched until
  deliberately broken/replaced. Confirm original 2D inventory/hand/drop icons and non-SPY behavior.
- Review logs for missing mappings, missing Tile ids, recursion, invalid Tile casts, partial rollback,
  forced chunk loads, or client-side mutation. A namespace-import claim for original 1.5.7a worlds is
  not accepted under this package.

QA returns `ACCEPT` only when the automated build and entire runtime matrix pass; otherwise it reports
`REJECT` with the failing owner or `BLOCKED` for environment-only inability to run JDK 8/client tests.

## Evidence index

- Current: V5/V6 Blocks, renderers/models, `RegistryBlock`, MQO assets, Forge 1.7.10
  `World`, `Chunk`, `ItemBlock`, and `BlockContainer` bytecode.
- Archive source: `radar/spy1d_V5/BlockSPY1DV5.kt`, `radar/spy1d_V6/BlockSPY1DV6.kt`, and
  `block/hitBox/{ItemBigBlock,BigBlockInternal,BlockHitBox,ItemBlockHitBox,TileHitBox}.kt`.
- Original bytecode: the same classes plus `ModAegisSystem` from `ASM-Recovere/original/ASM.jar`,
  inspected with `javap -p -c`; suspicious obstruction early returns, registration strings/item classes,
  metadata formula, NBT keys, lifecycle delegation, and constructor geometry were bytecode-confirmed.
