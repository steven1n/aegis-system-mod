# WP-M2-ARCH-066 — UYQ21 Power GUI and authenticated connected power

**Status:** architecture evidence and proposal only, 2026-10-06. No source, packet, GUI ID,
security, save, registry, or lifecycle change is authorized by this report. `CONFIRMED` means
original source plus the named original JAR bytecode, or inspected current source; `INFERENCE`
means a proposed current-architecture adaptation; `UNCERTAIN` remains a gate.

## Result and original interaction path

1. **CONFIRMED:** Original `BlockUYQ21.func_149727_a` first requires a UYQ21 with a reachable
   `tileCD`, then mounts an unoccupied `EntitySeat` on the server. A second use by that same rider
   calls `TileUYQ21.setModeWithConnecting()` and opens `GuiId.UYQ21EntryGui` (original source
   `machineI/uyq21/BlockUYQ21.kt:78-121`; JAR offsets 65-200). A different rider cannot open it
   through that branch; holding a Cable item also fails the original activation gate
   (`BlockUYQ21.kt:30-34`). `setModeWithConnecting` selects Missile for only ADS, Gun for only WCS,
   and returns false for both or neither; the caller does not inspect that return (Tile source
   377-391; JAR 0-61). This means one connected ADS→C&D route ordinarily selects a mode before
   the entry GUI factory runs. No manual mode packet is required for this one-port auto path.
2. **CONFIRMED:** Original `GuiHandler.getClientGuiElement` makes `UYQ21SelectModeGui` only for a
   null UYQ21 mode; otherwise it makes the Gun or Missile launch-set page. Its `Power` branch
   accepts only a `TileUYQ21` and constructs `UYQ21PowerGui` (source `gui/GuiHandler.kt:175-229`,
   JAR Entry offsets 165-304 and Power offsets 457-503). The original selection screen has a
   `Power On` button that sends Power69 for UYQ21, two mode buttons that send RequestMode66,
   and a powered-only `Weapon System` button that opens Power (`gui/UYQ21SelectModeGui.kt:31-81`,
   callback `UYQ21SelectModeGui$$special$$inlined$apply$lambda$6.kt`; JAR `onPowerButton`
   0-23 and callback path). The Missile launch-set page also has a Power link
   (`gui/UYQ21MissileLaunchSetGui.kt:345-350`). The Gun page has its own naval-gun buttons
   (`gui/UYQ21GunLaunchSetGui.kt:69-75`) and no evidenced `GuiId.Power` link; the common
   launch base only provides UYQ21 `Power On` (`gui/UYQ21LaunchSetGuiBase.kt:140-143,330-335`).
   Thus **a WCS-only auto-Gun route to generic Power is not proven player-reachable**. A
   both-ports/null-mode selection page has a Power link when UYQ21 is powered, but is not proof
   of the WCS-only path or a complete CIWS control outcome. An automatic Entry→Power route,
   or an Entry page
   containing only a Power link after auto mode selection, is a **new partial-presentation
   adaptation**, not an unchanged original UI. It requires an explicit user/ADR choice.
3. **CONFIRMED:** Original UYQ21 is state-only `IPower`, *not* `IPowerControlledByUser`
   (`machineI/uyq21/TileUYQ21.kt:35-49`). Its `Power On` request is therefore separate from the
   connected-target `IPowerControlledByUser` list. Current Power69's server handler accepts only
   `IPowerControlledByUser` (`network/tileSync/PowerMessage.kt:38-59`), so simply restoring the
   original `Power On` button would fail. A narrowly scoped UYQ21-local session action must be
   approved and implemented without fabricating `powerName` or `PowerCategory` for UYQ21.

## Power page semantics and evidence map

| Surface | Original evidence | Consequence for a bounded slice |
|---|---|---|
| Backend | `TileUYQ21.getTileCD` chooses ADS→C&D or WCS→C&D according to mode; null mode tests ADS then WCS (`machineI/uyq21/TileUYQ21.kt:70-128`). `RadarViewer.tileCD` is this dependency (`toolStruct/RadarViewer.kt:23-25`). | Require a live, same-world console→ADS/WCS→C&D link; no client-selected C&D. ARCH-065 owns installed port/seat details. |
| Source list | `TileUYK43_CD.getListPower` NORMAL branch walks `portContainer`, filtering `IPowerControlledByUser`; JAR offsets 36-120. ACTS branch offsets 121-317 uses ACTS network data, with disconnected fallback to NORMAL at 318-409. Clean source at `machineI/uyk43/TileUYK43_CD.kt:1758-1828` is malformed; `reading_material/machineI__uyk43/TileUYK43_CD.md` repeats it. | Expose NORMAL graph only. ACTS aggregation and fallback are known original behavior, but ACTS backend is outside this slice. Physical Cable adjacency and a global CIWS list are not membership proof. |
| Page construction | `gui/UYQ21PowerGui.kt:180-265`, JAR constructor; `ContainerRadar(player,world,tileR,tileR.tileCD)` and non-null C&D, `400×216` root, `325×155` scroll at `(40,36)`, buttons 80 wide, four columns, close `×`, radio groups for CD OperatingMode and ACTS mode, ToastContainer. | An original-like bounded screen needs layout, scroll, live power name/state, enabled indication and close. Mode/ACTS radio controls must not be actionable until their backends and packets are admitted. |
| Grouping | `UYQ21PowerGui.powerIndexMap` groups indexed members by `PowerCategory` EnumMap, chunks four per row and includes empty category rows (`gui/UYQ21PowerGui.kt:50-95`; JAR 0-353). Original categories are Radar, Network, WeaponMissile, WeaponGun, Gui (`enums/PowerCategory.kt`). | Group only supported current members, preserving category order and empty-row spacing if claiming source-like layout. No invented category or weapon controls. |
| State and action | `tick` refreshes each button from `power`, `canChangePower`, and optional `IPowerGrayOut.isPowerButtonEnabled`; labels `name:ON/OFF` (`UYQ21PowerGui.kt:97-143`). `clickPowerButton(index)` uses the captured list member, checks `canChangePower`, sends `PowerMessage(member,!member.power)` (`:173-178`; JAR 0-64; callback class `UYQ21PowerGui$$special$$inlined$apply$lambda$3` captures index and invokes it). | Index is client UI state, never a server target identifier. Refresh/disable on graph or Tile loss. Server rechecks capability, state and graph at each request. |
| Other controls | Page sends `OperatingModeMessage` to C&D and `ActsModeSet` to ACTS (`UYQ21PowerGui.kt:155-171`); BMD radio disabled without BMD port and ACTS radio disabled without enabled ACTS (`:97-129`). | These are real original features but not present as a complete current backend. An initial Power-only page may show read-only NORMAL/mode context, with the omitted controls visibly unavailable or absent by explicit user decision. |
| Server container | Original `GuiHandler.getServerGuiElement` shares radar tracks, operating mode and launching-item data for UYQ21, then returns `ContainerLaunchingItem`; `ContainerRadar.func_75134_a` unrequests radar share on close (`gui/GuiHandler.kt:30-67`, `gui/ContainerRadar.kt:9-33`; JAR server offsets 120-339 and close 0-49). | Do not reuse launch subscriptions merely for Power. A dedicated bounded container may reuse the close/unsubscribe pattern, with server-side identity binding and no launch capability. |
| Packets | Original Power69 is Tile pos/optional ACTS pos + Boolean; original handler sets IPower and broadcasts. Original RPower71 returns Power69 for a server Tile (`network/tileSync/{PowerMessage,RPowerMessage}.kt`). Current Power69/71 are registered and guarded on the owning tick (`network/tileSync/PowerMessage.kt`). | Preserve 69/71 payload, side and local behavior. Original handler's permissive remote mutation is not acceptable under ADR-002/003/current security policy. |

The required original UI primitives are `GuiContainerGuiElement`, `SimpleContainerGuiElement`,
`ScrollGuiElement`, `NGuiButton`, `NCustomGuiButtonOnOff`, `RadioButtonController`, and the
`ToastContainer` only if toast errors are exposed. Their original sources and notes live under
`decompile_clean/asm/gui/newGui/`, `.../buttons/`, and `reading_material/gui__newGui/`.
Current `gui/TileModeSelectionGui.kt` supplies a safe Forge `GuiContainer`/button/render/input
pattern but no original scroll, grouping or event DSL. Reuse its narrow container-screen pattern;
transplant only widgets the admitted production screen actually needs. Do not bulk-port launch,
PPI, toast or ACTS framework to create this screen.

## Current compatibility and actual supported backend

- **CONFIRMED:** Original JAR SHA256
  `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
  Original `GuiId.<clinit>` gives `Power` ordinal 8 / numeric ID 9 (offsets 157-174), Entry
  ordinal 2 / ID 3 (47-52), UYK43 ID 10 and UYK44 ID 11. Current `gui/GuiId.kt` uses ordinal as
  ID: Entry 2, Power 8, UYK43 9, UYK44 10. Current 9/10 are accepted working screens. **Proposed
  mapping:** retain current Entry 2 and Power 8, and preserve UYK43 9/UYK44 10 exactly. Do not
  reset the whole table or alias original Power9 to current UYK43. This is a deliberate current
  GUI compatibility ruling for Proposed ADR-011.
- **CONFIRMED:** Current `ASMGuiHandler` only instantiates UYK43/44 factories; `TileModeContainer`
  binds only those Tile classes and permits local mode/power (`gui/ASMGuiHandler.kt:19-70`,
  `gui/TileModeContainer.kt:21-61`). Current `ServerPacketGuard.canMutateTile` requires target
  within 8 blocks, edit/mine permission, an active Tile-bound container at the *same target pos*,
  its action permission, and `canInteractWith` (`network/ServerPacketSecurity.kt:95-138`). Thus
  current Power69 cannot control a remote connected target from a UYQ21 container. This is an
  intentional present safety boundary, not a reason to weaken it globally.
- **CONFIRMED — two incompatible current `IPower` types:** `toolStruct/IPower.kt:1-5` has only
  mutable `power` (used by `radar/lsd/TileLSD.kt`); `toolStruct/power/PowerCapability.kt:1-15`
  separately declares `IPower` with `power`, `powerCategory` and `powerName`, extended by
  `IPowerControlledByUser`. Current `PowerMessage.kt:14-27,47-50,62-67,74-80,86-107` imports
  the *richer* type: its outbound 69 constructor rejects a state-only Tile, C2S server mutation
  demands the controlled subtype, S2C apply demands richer `IPower`, and RPower71's constructor
  and server reply demand richer `IPower`. A server permission exception alone would still leave
  UYQ21 Power On broken at construction, client sync and 71. **Recommended narrow adaptation:**
  in the existing 69/71 implementation, use an exact `TileUYQ21` state-only read/write branch
  for all three directions and both message constructors, alongside the unchanged richer
  `IPowerControlledByUser`/`IPower` route for existing devices. The UYQ21 C2S branch remains
  console-local, rider/session-bound and separately authorized; do not make every state-only
  `toolStruct.IPower` (including LSD) player-toggleable or remotely readable. Preserve existing
  public capability interfaces and 69/71 bytes/sides. A single unified power interface would
  change device/API ownership and force new category/name semantics; that is a separate explicit
  ADR/user choice, not a hidden GUI repair. ARCH-065 must confirm UYQ21 implements the intended
  state-only current interface when its Tile is admitted.
- **CONFIRMED:** Current C&D owns `spyPort` and `surfaceRadarPorts`, and its topology can reach
  current `TileUYK43_SPY1D` and `TileSurfaceRadarBase` through their real port chains
  (`machineI/uyk43/TileUYK43_CD.kt:89-111`, `TileUYK43_SPY1D.kt:40-65`,
  `machineI/uyk44/TileUYK44SurfaceRadar.kt`, `radar/TileSurfaceRadarBase.kt:18-46`). Both terminal
  SPY and surface radar implement `IPowerControlledByUser` and category Radar. The first slice
  should admit only these actually registered/live graph endpoints, and only NORMAL mode.
  `cable/PortsContainer.kt:65-89` has a breadth-first walk needing a peer resolver, but no
  current `CD.getListPower`; a server-owned, bounded getter is required. Confirm each candidate
  is a loaded live Tile, same dimension, and actually connected by validated logical ports.
- **CONFIRMED:** Packet96 publishes server topology, but client restoration resolves each node
  through `world.getTileEntity` (`cable/serializer/CableConnectionSync.kt:67-79`). Power69 client
  updates and RPower replies also resolve a client Tile at target coordinates. Therefore a
  no-new-packet first page can list/read/toggle only endpoints that are **client loaded** as well
  as server loaded. It cannot honestly present all original distant graph members or durable
  remote status. Client Packet96/list state is a view, never authorization. If product acceptance
  requires unloaded distant members, a separate bounded server→viewer inventory/status message,
  stable new ID, schema, cleanup and ADR are necessary; no unused ID is selected here.

## Proposed narrow server contract (INFERENCE; requires ADR-011/user choice)

1. First admit the **ADS-only, auto-Missile** UYQ21→ADS→C&D player path with existing SPY/surface
   radar members. Add UYQ21-specific Entry/Power server factories and a `UYQ21PowerContainer` (or equivalent)
   bound to the exact installed UYQ21 Tile instance, world/dimension and block pos. On opening,
   validate actual same rider/seat where the admitted UYQ21 route requires it, loaded console,
   live `tileCD` via its current ADS/WCS ports, `actsMode == Normal`, edit/mine permission, and
   ≤8-block console interaction range. `canInteractWith` must recheck every condition and close
   on dismount, Tile replacement, disconnect, mode change, world unload or distance loss. No
   client-supplied C&D, graph list, index, or session token is authority. Avoid global session
   state: `player.openContainer` is the active session; close releases any subscribed viewer
   data and clears per-container rate state.
2. Add a **separate scoped authorization branch** for existing Power69 *only when* the active
   container is the authenticated UYQ21 Power session. Resolve the packet's target coordinates
   without loading chunks; reject optional ACTS address, unloaded/invalid/replaced/wrong-world
   target, absent `IPowerControlledByUser`, non-NORMAL C&D, disallowed category/type, missing
   verified C&D→target port path, `!canChangePower`, edit/mine denial at console or target,
   out-of-range console, and expired session. Bind target identity to the live Tile returned by
   the current graph, not coordinates alone. Traverse with a fixed node/edge bound and fail closed
   on overflow or unstable topology; choose the limit in the ADR with worst-case tests. Rate-limit
   per player/container on the server tick. Keep the existing `canMutateTile` branch intact for
   ordinary local 69 callers. UYQ21's own original `Power On` needs a separate exact-type,
   console-local, seated-session 69 allowance; it uses the state-only `toolStruct.IPower`, not
   generic controlled power. The outbound constructor and S2C client branch must accept this
   exact type as well, or the request/result cannot traverse the existing wire format.
3. Apply target mutation on the owning server thread, preserve current `canChangePower` failure
   behavior and actual resulting state, mark/save/update, and send authoritative Power69 to the
   requesting viewer as well as appropriate chunk watchers if the viewer can resolve that Tile.
   Do not use an optimistic client toggle. Mirror the same session+graph validation for remote
   RPower71, including its outbound constructor and response Power69 construction; leave ordinary
   nearby 71 unchanged. RPower71 must not become an arbitrary remote
   Tile read. No C2S client graph snapshot, bare target-range exemption, or new direct CIWS path.
4. Client page opens only for a live UYQ21 with a client-resolved C&D. Build a transient list
   from currently loaded client graph endpoints, grouped by original category; submit target
   coordinates through existing 69 and refresh via guarded 71/current 69 state. A lost member is
   removed/disabled; a stale click is rejected server-side. Reopen recomputes the list; no
   persistent GUI state. If live client graph refresh cannot be made reliable in the chosen
   source slice, stop and specify the new bounded inventory/status packet rather than claiming
   a complete remote screen.

No original weapon launch, Gun/Missile mode selection, OperatingMode77, ACTS14, BMD radio, or
launching-item data may appear actionable without its actual backend. Recommended first partial
entry uses the source-confirmed ADS-only auto-Missile path: retain original seat/two-use
interaction, the common launch base's UYQ21 `Power On`, and the Missile page's `Weapon System`→Power
header, with an explicit unavailable launch-body message. Because auto mode normally opens the
complete Missile launch page, this requires a named factory/presentation exception. WCS-only
auto-Gun may retain its installed mode/port runtime but must not be advertised as having generic
Power access; adding a symmetric Power link there is a separate user-approved interaction change.
The alternative is full launch-page admission before this Power path.
This decision belongs to the user/Proposed ADR-011; it is **not** implied by choosing the
original-control-first direction. If neither adaptation nor full launch page is accepted, no
player-reachable Power page can be claimed in this bounded slice.

## Exact future ownership and compatibility gates

Potential production paths, only after the named architecture ruling: `gui/GuiId.kt` (explicit
stable mapping test, no renumber), `gui/ASMGuiHandler.kt`, new UYQ21 Entry/Power screen and dedicated
container files under `gui/`, `machineI/uyq21/` owner from ARCH-065, `machineI/uyk43/TileUYK43_CD.kt`
for bounded NORMAL graph membership, `network/ServerPacketSecurity.kt` for the scoped session
policy, `network/tileSync/PowerMessage.kt` for 69/71 handlers, plus exact focused GUI/network/
graph tests. `PacketHandlerASM.kt` and `PacketId` should keep 69/71 sides and bytes unchanged;
no new registration is needed for the client-loaded minimum. The exact UYQ21 state-only 69/71
adapter belongs to the existing `PowerMessage.kt` path, with no broad `IPower` unification.
If UYQ21's mode66 is separately
admitted, register it with original side/payload and a matching bounded policy/test; it is not
needed for one-port automatic mode selection. New status protocol, ACTS/OperatingMode, or toast
packet registration must return to ADR-003 before implementation. ARCH-065 owns exact UYQ21
registry, NBT, seat, renderer and lifecycle surfaces; this report makes no independent ruling
on those.

## Acceptance and negative tests to require later

- GUI ID 2/8/9/10 routing and unknown/old-original ID 9 collision; integrated/client/common-side
  factory and dedicated-server class loading; two-use seat→Entry→Power path for only ADS;
  WCS-only/both/neither port behavior expressly shown as unsupported or separately admitted,
  another rider, empty power list, close/back/reopen/resize/scroll.
- NORMAL C&D→SPY terminal→array and C&D→UYK44 surface terminal→radar: exact original category
  order, labels/status/disabled state, live 69 toggle/reply and 71 read for a target >8 blocks
  from player but client loaded; local UYK43/44 69/71 regression. No CIWS or unsupported weapon
  button. Changing power must affect the actual powered device, not merely its label.
- Reject forged/no-container/wrong-container/wrong console/dimension/ACTS address, non-rider,
  out-of-range console, denied console or target edit, target of wrong capability/category,
  stale or replaced Tile, disconnected or physically adjacent but logically unconnected node,
  C&D/ADS/WCS mode change, unsupported ACTS, unloaded target, graph cycle/overflow, rapid replay,
  late 71, and request after close/dismount/world unload. Verify both 69 and 71 cannot read/mutate
  another network. Assert exact UYQ21 state-only Power69 C2S constructor/request, server mutation,
  S2C apply, RPower71 constructor/reply, and rejection of arbitrary state-only LSD; retain existing
  rich-interface power device tests. Observe server main-thread mutation and viewer-only status
  audience.
- Manual matrix: integrated and dedicated world after separate EULA authorization, seat mounting,
  original interaction twice, real Cable to C&D/ADS plus existing powered SPY/surface
  endpoint, power page and close, disconnect/reconnect, save/rejoin, multiple players, graph
  outside local range, client unload/reload, and no functional-looking launch/ACTS/BMD controls.
  Client loaded-target boundary and full distant-member parity remain explicit until separately
  implemented and observed.

## Verification record and unresolved decisions

Read active root/local rules, architecture, roadmap/task/build/issues, GUI/network specs,
ADR-002/003/007/010, ARCH-064 and archive rules/migration; inspected exact source and reading
notes named above. JDK 8 Azul `javap -classpath original/ASM.jar -p -c` on `GuiId`, `GuiHandler`,
`UYQ21SelectModeGui`, `UYQ21PowerGui` and click callback, `ContainerRadar`, `BlockUYQ21`,
`TileUYQ21`, `TileUYK43_CD`, and `PortsContainer$Walker` exited 0. SHA256 exited 0 and matched
the accepted original hash. No build, game, EULA, source/tests/resources, archive, shared-ledger,
ADR operation is claimed as verification. Own-file `git diff --check` exited 0; the new file is
untracked, so `git diff --no-index --check /dev/null <report>` was also run: exit 1 denotes
the expected added-file difference and produced no whitespace diagnostics. Scoped `git status`
showed only this new report for this package. Exact source excerpt and bytecode offsets above
resolve the suspicious C&D filter, mode auto-selection, page callback, ID and factory branches;
the current client-unloaded remote presentation remains a known limit.

**User/primary decisions required before source:** admit the limited ADS/Missile-header Power
presentation adaptation versus full launch pages; fix the additive current ID mapping in Proposed ADR-011;
approve exact UYQ21 state-only adapter versus separately proposed interface unification, own-power
and connected remote 69/71 session policy, graph/rate bounds and target
permission semantics; accept client-loaded-only first slice or require a new status protocol.
ARCH-065 must establish the actual installed console/seat/port contract. This ADS/radar first slice
does not prove a WCS-only generic Power route. CIWS remains a later weapon and reachability gate
and cannot be marked usable from this page proposal.
