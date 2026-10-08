# WP-M2-ARCH-086 — USC-42 original device and local-runtime contract

**Status:** static source/JAR audit complete; architecture proposal only. **Baseline:** source
`5ad9a85` with inherited 319-test evidence; this report ran no build or game. No implementation or
registration is admitted. **Labels:** `CONFIRMED` = inspected clean source and, for suspicious
semantics, original JDK 8 bytecode; `INFERENCE` = proposed bounded integration boundary;
`UNCERTAIN` = unresolved or outside this audit.

## Finding

`CONFIRMED` Original USC-42 is a placeable White-signal physical Cable endpoint, with a real
`TileUSC42` that owns a logical master connection to the UYK-44 DataLINK11 Tile, a local rotation
state inherited from `RotateModelTile2`, and user-controlled persisted power. It has no device mode
field or mode-setting method. It is not a
renderer-only prop. Its own `doSomethingPhase()` is the empty interface default: no local business
tick, telemetry producer, or Link11 packet is implemented there. The UYK-43 LINK path derives
connected/powered state through the chain USC-42 → UYK-44 DataLINK11 → UYK-43 LINK; in non-Single
mode it refuses Link11 setting when the USC Tile is absent or off and shows the original warning.
This confirms a configuration gate, not an operational wireless Link11 delivery path.

`CONFIRMED` Current `machineO.usc42.TileUSC42` is only an empty `CustomTileEntity, CableDevice`
stub with `info = CableConnectableInfo(setOf())`. It is not in `RegistryBlock`, has no current USC
Block/Tile registration, and `ASMClientProxy` binds no USC renderer. The current UYK-44 DataLINK11
type references the stub, but that reference alone gives no compatible active port, physical White
signal, device power, or Link11 outcome. Original model, block-icon, and shared model-texture assets
are already present in the current resources with hashes matching the unpacked original copies; that
does not confer registration or behavior.

## Original source, notes, and binary map

Paths in the first two columns are relative to `ASM-Recovere/decompile_clean/asm/` and
`ASM-Recovere/reading_material/` respectively.

| Concern | Source and studied note | Confirmed behavior / confidence |
|---|---|---|
| Block identity and placement | `machineO/usc42/BlockUSC42.kt:19-70`; `machineO__usc42/BlockUSC42.md:4-62` | `BlockContainer(Material.rock)`; display name `USC-42`, original icon/resource key `aegissystemmod:usc_42`; `getInfo` declares physical `SignalKind.White`; placement stores facing metadata `(floor(yaw*4/360 + 2.5) & 3)`, schedules the block update, and calls `TickEventManager.setUpdate()`. Every metadata has a Tile. Normal-cube and opaque declarations both return false; render type is `-1`. No custom collision/selection-box override and no activation or break override in this Block. `CONFIRMED`. |
| Tile identity / endpoints / render bounds | `machineO/usc42/TileUSC42.kt:23-95`, synthetic `TileUSC42$uykPort$1.kt`; `machineO__usc42/TileUSC42.md:4-29`; `machineI/uyk44/TileUYK44DataLINK11.kt:13-17` ↔ `machineI__uyk44/TileUYK44DataLINK11.md`; `machineI/uyk43/TileUYK43_LINK.kt:32-107` ↔ `machineI__uyk43/TileUYK43_LINK.md` | Extends `roateModelBase.RotateModelTile2`, implements `ICableUpdateTile` and `IPowerControlledByUser`; has `PortsContainer` and `MasterPort<TileUSC42, TileUYK44DataLINK11>` for White. Synthetic property callback resolves to `TileUYK44DataLINK11.usc42Port`, confirmed by class `BootstrapMethods` in original JAR. `TileUYK43_LINK.tileUSC42/usc42Enabled/setLink11Setting` traverse the DataLINK11 endpoint, check actual Tile presence and power, and block a non-Single setting if absent/off. `powerCategory=Network`; inherited `canChangePower()` defaults true; inherited power name derives from the installed Block's unlocalized name. `communicationMaxRange=2.209E9` is declared, but this audit found no use in local tick or renderer; do not treat it as an enforced range or wire format. Client render AABB is `(x-.5,y,z-.5) → (x+1.5,y+2,z+1.5)`, distinct from inherited Block collision/selection bounds; no Block collision/selection override was found. `CONFIRMED`. |
| Local lifecycle | `TileUSC42.initEntity`, `func_145843_s`, `doSomethingPhase`; `toolStruct/CustomTileEntity.kt`; `cable/ICableUpdateTile.kt`; `cable/serializer/ConnectionHandlerServer.kt` | Original inherited regular Tile update calls one-shot `tryInitEntity()` (`isInited` guard), so USC init runs once after placement/load. Init explicitly registers the Tile in Cable tick bookkeeping and requests cable recomputation, asks for a power snapshot only on a remote/client world, then calls `func_145829_t`. `CustomTileEntity.func_145829_t` delegates to vanilla `TileEntity.validate()` (version-matched SRG row 19249); it is not `updateContainingBlockInfo` or an init/cache-refresh helper. Invalidate unregisters it, requests automatic update on the corresponding side, then calls superclass invalidation. The inherited Tile update calls `RotateModelTile2.func_145845_h`; separately, `doSomethingPhase` delegates to the interface's empty default. Cable graph phases are not a local continuous power/business simulation. `CONFIRMED`. |
| Rotation state and NBT | `roateModelBase/RotateModelTile2.kt` (no matching `reading_material` notes exist; this method study is supplied here); inherited `RotateModelTileBase.kt` | No explicit USC constructor: JVM defaults `power=false`, `angYaw/angPitch/tangYaw/tangPitch=0`; base defaults `angleSPD=9.0f`, `rotateONOFF=true`; `isUpdate=true`; completion flags start false. The `RotateModelTile2.func_145845_h` JDK8 bytecode runs `tryInitEntity`, and while rotation is on advances yaw/pitch toward target by `angleSPD`, with optional shortest-yaw path and optional `IYawRange`/`IPitchRange` wrapping; it normalizes angles. Its tick sends Packet 64 only under the exact conjunction `pitchDelta != 0.0 && yawDelta != 0.0`; a pitch-only or yaw-only tick does not send. `setTYP` separately calls `sendSyncMsg()` on each invocation. NBT keys are `tangYaw` double, `tangPitch` double, `angleSPD` float, `rotateONOFF` boolean. **Bytecode confirms a suspicious load assignment:** after reading `tangYaw`, it assigns that value to `angPitch`; it then reads `tangPitch` and overwrites `angPitch` with that value. It never restores `angYaw` from `tangYaw`, so a fresh loaded Tile retains constructor `angYaw=0`. This is confirmed bytecode behavior; whether it is intended or a bug is `UNCERTAIN` and must be decided before any compatibility adaptation. USC then reads/writes `power` boolean. Missing keys load `tangYaw/tangPitch=0`, `angleSPD=0`, `rotateONOFF=false`, and `power=false` through NBTTag getters, replacing the constructor defaults. `CONFIRMED` actual behavior; intent is `UNCERTAIN`. |
| Power persistence and GUI route | `TileUSC42.func_145839_a/func_145841_b`; `gui/UYQ21PowerGui.kt` ↔ `gui/UYQ21PowerGui.md`; `machineI/uyk43/TileUYK43_CD.getListPower()` | USC's power is saved under `power` and restored after superclass NBT load. Original UYQ21 Power GUI creates controls from CD `listPower`; Normal mode walks CD cable ports and filters `IPowerControlledByUser`, while ACTS mode adds the ACTS network's USC Tile explicitly. A click requests `PowerMessage`; this is a reachable generic power-control surface when that route supplies the Tile, not a standalone USC GUI. Current GUI/route does not restore this original connected-device outcome. `CONFIRMED`. |
| Power packets | `network/tileSync/{PowerMessage,RPowerMessage}.kt`, notes under `network__tileSync/` | Packet 69 carries the TileEntity header plus one Boolean. Original registration is SERVER and CLIENT. The server handler applies `IPower.setPower`, marks dirty when the resulting value matches, may return a failure toast, then sends authoritative state to all clients; client handler applies receipt. Packet 71 is a header-only request, registered SERVER and CLIENT; the server returns packet 69 with current state. `initEntity` is the USC caller for 71. This original route has no accepted current security policy compatibility claim; any current use must obey active policy and ADR gates. `CONFIRMED`. |
| Angle packet | `network/tileSync/AngPitchYawMessage.kt`, `network__tileSync/AngPitchYawMessage.md`; `RotateModelTile2.setTYP/sendSyncMsg` | Packet 64 carries Tile header plus two doubles `(pitch,yaw)`, registered CLIENT only. Generic inherited `setTYP` and movement tick are the producer; send is server-to-loading-players. Handler applies targets to a resolved `RotateModelTile2`. USC declares no local `setTYP` caller or UI. No server-bound 64 path is evidenced. `CONFIRMED`. |
| Model / renderer | `machineO/usc42/{USC42Model,USC42Renderer}.kt`; matching `machineO__usc42/` notes | `USC42Model` loads `models/usc_42.mqo`, binds `textures/models/wgb.png`, calls `renderAll`; renderer binds/loads for `TileUSC42`. The shared `DirectionModelParallelLoad` transforms only using block metadata facing. Neither USC42Model nor this shared direction transform reads `angYaw`, `angPitch`, target angles, power, or rotation state. Thus the model does not visibly consume yaw/pitch: do not promise local aiming or spinning. `CONFIRMED`. |
| Registration/bootstrap | `ModAegisSystem.kt:294-333, 383-434`; `ASMClientProxy.kt:151-213`; `network/PacketHandlerASM.kt:89-92,126-133` | Original block registry name `USC-42`, Tile ID `TileUSC42`, client TESR/model registration. Block object is statically initialized with original creative tab and icon. Original mod ID annotation is case-sensitive `AegisSystemMod`; `aegissystemmod` is the source asset domain. `CONFIRMED`. |

Original binary: `ASM-Recovere/original/ASM.jar`, SHA-256
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
Original asset hashes: `usc_42.mqo`
`53392cdca3d4cf69d0a5c39af06a9c63453d85f5bfa2b2c5f294db02895aff1a`, block icon
`usc_42.png` `b4a2ab81442ee60e58ba315b8d66deda0b33a5b3c98a95af2c84f56ce647aff1`, model texture
`wgb.png` `dbbf10747c8ec7caf2b4d05100cb960b51e4de4f8ea09e8576ea2945973a1bc0`. Current resource
copies hash identically. Original JAR class map includes BlockUSC42, TileUSC42, synthetic
`TileUSC42$uykPort$1`, USC42Model, USC42Renderer, RotateModelTile2, all three sync messages,
ModAegisSystem and ASMClientProxy.

## Current owners and architecture gates

`CONFIRMED` Active implementation has an empty USC Tile stub only. Available but insufficient owners
include `RegistryBlock`'s manifest and preInit registration mechanism, `ASMClientProxy`'s client
binding/loading path, `TileUYK44DataLINK11`'s type-level port placeholder, current Cable graph and
cleanup, generic Power 69/71 handlers and security policies, and the current one-angle
`RotateModelTile`/`RotateModelTileBase`. No active `RotateModelTile2`, USC Block, USC renderer, USC
model loader registration, USC power Tile, USC NBT adapter, or USC tests exist. Current exact model
and icon files are present under `src/main/resources/assets/asm/`.

The current `tileentity/CustomTileEntity.tryInitEntity()` registers every `ICableUpdateTile` before
calling its `initEntity()`, and current `invalidate()` unregisters it. Original USC does both
operations explicitly in its own `initEntity`/`func_145843_s`; transplanting those calls unchanged
would overlap current base ownership and must be decided before implementation. Original
`func_145829_t` is a separate vanilla `validate()` call, not Cable registration or cache refresh.
Do not add a current explicit validate call merely to imitate the old name; any lifecycle adaptation
must be owned by the accepted USC contract and checked for duplicate registration / invalidation.
`CONFIRMED` source mapping; adaptation is `INFERENCE` and remains gated.

Existing current packet policies allow Power 69 mutation with `POWER_CHANGE` (26-byte maximum
payload) and RPower 71 tile reads (25-byte maximum payload); `ServerPacketGuard` requires a loaded
block within 64 squared distance of the player-to-block center for tile reads/mutations. This is not
a preapproval to broaden eligibility or make USC power globally writable. Current 69/71 handlers
accept current `IPower`/specific UYQ21
targets, while the USC stub implements neither. Power 69 additionally requires edit permission, a
matching open Tile-bound GUI container/action capability, and container interaction; policies
dispatch game-state work to the main thread. Packet 64 remains reserved in the discriminator map but
has no active registration/handler. Existing power GUI/session paths are bounded and cannot be
assumed to admit USC without explicit owner/security review. `CONFIRMED`.

`INFERENCE` A complete source-faithful outcome requires a real installed Block and one canonical
Tile; the White physical declaration and logical master/slave endpoint must be distinct from actual
powered Link11 business. The Tile needs a device-owned rotation/state adapter or explicit accepted
shared-base decision, exact persistence/default and sync semantics, and lifecycle cleanup. The
existing 69/71 may be reusable only after the current target whitelist, distance/action policy,
main-thread dispatch, GUI/session ownership, loaded Tile validation, and packet audiences are ruled.
The active `RotateModelTile` is not a substitute for original two-axis state. Model reuse should stay
metadata-only unless source evidence/user decision adds another visible outcome.

Before implementation, architecture/user must decide and record: current block registry identity and
rollback/save compatibility under `asm` (original `USC-42`/`TileUSC42` strings are evidence, not
current names); whether custom `power`, `tangYaw`, `tangPitch`, `angleSPD`, and `rotateONOFF` NBT is
accepted; whether power is controllable via a CD/UYQ session and which policy accepts it; ownership
and server/client initialization/cleanup phases; and whether generic Packet 64 is activated for USC
despite the model not using yaw/pitch. ADR-003 and local networking/lifecycle/rendering rules keep
these gates explicit. ADR-002 keeps power authoritative on the server; ADR-007 prevents treating the
original catalog/asset path as permission for a detached shell; ADR-011's accepted Power/session
scope is UYQ21-specific and does not automatically admit USC; ADR-014's accepted C&D observation
does not supply a USC status source. No decision here reopens OPS-28/SPS-49/common rotation or makes
the device creative-visible.

## Conditional minimum implementation and verification scope

Only after primary architecture review and any required user/ADR rulings, a bounded Engineering
package could conditionally include:

- USC-owned Block/Tile plus exact current registry registration; original block presentation and
  client TESR/model binding only as part of the same placed-device vertical slice;
- one USC-owned Cable-compatible power/master Tile contract, UYK-44 DataLINK11 endpoint hookup,
  server-side source-of-truth state, chosen NBT keys/defaults, and balanced init/invalidate/world
  cleanup;
- only the explicitly admitted existing power GUI/69/71 path and policy integration; no new packet,
  channel, range, or remote Link11 business inferred here;
- focused tests for registry uniqueness and absence, constructor/NBT defaults and round-trip,
  physical White versus logical port identity, valid/missing/replaced/invalid Tile cleanup, packet
  side/policy/bounds/main-thread behavior, and renderer/model registration plus metadata-only
  transform. Update model group/resource parsing tests only if groups/assets change (no asset change
  is supported by this audit).

Conditional independent QA should freeze the exact candidate and separately check the focused/full
JDK 8 suite, packaging/client-only class boundaries, real two-instance placement/facing/collision vs
render AABB, physical White Cable contact vs logical UYK-44 route, powered/off and join/load state,
GUI permission/range, chunk unload/reload, break/replacement cleanup, save/rejoin and resource reload.
Native GUI/GL, live packet delivery, server queue/TileTicks and dedicated-world outcomes remain
`NOT RUN` until directly observed. Do not reuse inherited 319/319 as a fresh candidate result.

## Verification record and limits

Read-only source/note/current-owner inventories and the following JDK 8 commands exited 0:

```text
javap -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.machineO.usc42.TileUSC42 com.gitlab.minecraft_defense_force.asm.machineO.usc42.BlockUSC42
javap -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.roateModelBase.RotateModelTile2
javap -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.network.tileSync.AngPitchYawMessage com.gitlab.minecraft_defense_force.asm.network.tileSync.PowerMessage com.gitlab.minecraft_defense_force.asm.network.tileSync.RPowerMessage
javap -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.roateModelBase.RotateModelTile2 com.gitlab.minecraft_defense_force.asm.toolStruct.CustomTileEntity
javap -classpath original/ASM.jar -p -c -v com.gitlab.minecraft_defense_force.asm.machineO.usc42.TileUSC42$uykPort$1 com.gitlab.minecraft_defense_force.asm.ModAegisSystem com.gitlab.minecraft_defense_force.asm.ASMClientProxy
jar tf original/ASM.jar | rg 'machineO/usc42|roateModelBase/RotateModelTile2|network/tileSync/(AngPitchYawMessage|PowerMessage|RPowerMessage)|ModAegisSystem|ASMClientProxy|usc_42\\.mqo|usc_42\\.png'
shasum -a 256 original/ASM.jar unpacked/assets/aegissystemmod/models/usc_42.mqo unpacked/assets/aegissystemmod/textures/blocks/usc_42.png unpacked/assets/aegissystemmod/textures/models/wgb.png
```

The `javap` inspection covered the RotateModelTile2 constructor, per-tick method, NBT read/write,
`sendSyncMsg`, and the invokedynamic bootstrap mapping for `getUsc42Port`; this resolves source
assignment-order and synthetic-callback uncertainty. Archive source query for a `RotateModelTile2`
note had no match (expected exit 1); the method evidence is included above rather than editing the
archive. Current copied asset `shasum` and current source/test inventory checks exited 0; no source
was changed. Precision follow-up reran source inspection and the listed JDK8 `javap` command (exit
0): source condition is `var23 != 0.0 && var10000 != 0.0`; bytecode offsets 652–663 independently
compare the pitch delta and yaw delta, each branching past `sendSyncMsg` when that delta is zero.
This confirms no packet-64 tick send for a single-axis change. The same bytecode shows
`CustomTileEntity.func_145829_t` invokes vanilla `TileEntity.func_145829_t`; active ARCH-043's
version-matched SRG row 19249 maps it to `TileEntity.validate()` (and row 9686 maps
`func_145836_u` to `updateContainingBlockInfo`). Current `CustomTileEntity` source separately
registers Cable-update Tiles in `tryInitEntity` and unregisters them in `invalidate`; preserving the
original explicit calls atop that base is an architecture choice, not an automatic transplant.

No new 319-test, build, game, visual, live packet, save/rejoin, dedicated-server, or runtime PASS is
claimed. Report whitespace check: `git diff --no-index --check /dev/null
docs/reports/architecture/WP-M2-ARCH-086-usc42-device-source-contract.md` returned exit 1 because
the new report differs from `/dev/null`; it emitted no whitespace diagnostics. The only written path
is this report. No commit.
