# WP-M2-ENG-068 — Accepted UYQ21 connected Power implementation freeze

USER `接受`2026-10-07 accepts ADR011. This contract freezes one coupled source candidate; it is
not runtime acceptance. Catalog remains accepted32/50/34. Primary owns integration and shared docs.
One Sol/high Implementation subagent owns only the source/tests below in a new clean worktree.
Implement sequentially: installed runtime/seat diagnostics → runtime/seat/model → GUI/remote power →
focused/full tests. Do not integrate or expose a showcase-only intermediate into main.

## ID / OWNER ROLE / SUBSYSTEM / OBJECTIVE

- **ID:** WP-M2-ENG-068
- **OWNER ROLE:** scoped Implementation `uyq_implementation`; primary reviews, distinct QA069 follows
- **MODEL / REASONING:** gpt-6-sol / high
- **SUBSYSTEM:** UYQ21 ADS→C&D NORMAL→loaded current radar Power, real seat/model/icon
- **OBJECTIVE:** one player-reachable, server-authoritative Power chain satisfying accepted ADR011,
  no fake launch controls, unproved WCS-only Power link or production resource changes

## READ FIRST

Root startup documents and WORK_PACKAGE_TEMPLATE; local GUI/network/modelLoader AGENTS;
Forge lifecycle/rendering/networking/GUI specifications; ADR002/003/007/009/010/accepted011;
full ARCH065/066 maps. Archive AGENTS/MIGRATION; exact original clean sources and matching notes:

- machineI/uyq21 BlockUYQ21/TileUYQ21/UYQ21Mode/UYQ21Model/UYQ21Renderer and ADS/WCS callbacks;
- block/seat/EntitySeat (no independent study exists; ARCH065 method map and JAR fill that gap),
  toolStruct/ISeat/RadarViewer/CustomTileEntity, network/tileSync/MSetSeat/PowerMessage/RPowerMessage;
- machineI/uyk43 ADS/WCS ports and CD.getListPower NORMAL, cable PortsContainer/Walker/port helpers;
- gui UYQ21SelectModeGui, UYQ21MissileLaunchSetGui header/callback, UYQ21LaunchSetGuiBase Power On,
  UYQ21PowerGui grouping/layout/click/tick/close, GuiHandler/GuiId/ContainerRadar close pattern;
- only required gui/newGui buttons NGuiButton/NCustomGuiButtonOnOff/NCustomGuiButtonPower and
  ScrollGuiElement/SimpleContainerGuiElement layout/input/draw dependencies; matching studied notes;
- original ModAegisSystem preInit/init identities, ASMClientProxy/PacketHandlerASM registrations;
  ASM.jar verified hash. Use JDK8 javap to settle malformed source/default masks/loops.

Current installed base/TickEventManager/proxy/registry/power interfaces/router/guard/codec/ports,
model/reload/FixedLightPass and real World/Entity test fixtures. No guessing from names/assets.

## SCOPE / exact source ownership

Paths below are relative to the implementation worktree; one author only, no primary source writes
while author active. Required new/device files:

- src/main/kotlin/mil/usn/asm/machineI/uyq21/BlockUYQ21.kt
- src/main/kotlin/mil/usn/asm/machineI/uyq21/TileUYQ21.kt
- src/main/kotlin/mil/usn/asm/machineI/uyq21/UYQ21Mode.kt
- src/main/kotlin/mil/usn/asm/machineI/uyq21/UYQ21Model.kt
- src/main/kotlin/mil/usn/asm/machineI/uyq21/UYQ21Renderer.kt
- src/main/kotlin/mil/usn/asm/block/seat/EntitySeat.kt (canonical existing stub only)
- src/main/kotlin/mil/usn/asm/block/seat/SeatLifecycle.kt (common server tracking/unload glue)
- src/main/kotlin/mil/usn/asm/block/seat/client/SeatClientSync.kt (bounded pending68 owner)
- src/main/kotlin/mil/usn/asm/toolStruct/ISeat.kt (compatible single-seat default accessors only)
- src/main/kotlin/mil/usn/asm/registry/RegistryEntity.kt (Seat4 manifest/init registration only)
- src/main/kotlin/mil/usn/asm/network/tileSync/MSetSeat.kt
- src/main/kotlin/mil/usn/asm/gui/UYQ21EntryGui.kt
- src/main/kotlin/mil/usn/asm/gui/UYQ21PowerGui.kt
- src/main/kotlin/mil/usn/asm/gui/UYQ21PowerContainer.kt (one authenticated Entry/Power session)
- src/main/kotlin/mil/usn/asm/gui/UYQ21PowerLayout.kt (source grouping/layout pure internal seam)
- src/main/kotlin/mil/usn/asm/gui/newGui/buttons/NGuiButton.kt
- src/main/kotlin/mil/usn/asm/gui/newGui/buttons/NCustomGuiButtonOnOff.kt
- src/main/kotlin/mil/usn/asm/gui/newGui/buttons/NCustomGuiButtonPower.kt
- src/main/kotlin/mil/usn/asm/gui/newGui/ScrollGuiElement.kt
- src/main/kotlin/mil/usn/asm/machineI/uyk43/NormalPowerGraph.kt (bounded original NORMAL walk/filter)

Bounded additions only to existing paths:

- src/main/kotlin/mil/usn/asm/AegisSystemMod.kt (RegistryEntity and common SeatLifecycle init only)
- src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt (Control/Tile_Fire row, old relative order unchanged)
- src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt (UYQ bind/preload and SeatClientSync event init/reset)
- src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_ADS.kt (separate UYQ infinity receiver only)
- src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_WCS.kt (same, no weapon ports)
- src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_CD.kt (device-owned NORMAL power query only)
- src/main/kotlin/mil/usn/asm/gui/ASMGuiHandler.kt (Entry2/Power8 factories only)
- src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt (68 CLIENT registration only, reserved table unchanged)
- src/main/kotlin/mil/usn/asm/network/tileSync/PowerMessage.kt (narrow exact-UYQ state adapter + scoped69/71)
- src/main/kotlin/mil/usn/asm/network/ServerPacketSecurity.kt (dedicated UYQ session policy/manifest wording only;
  retain existing local guards/values/capabilities)

New focused tests:

- src/test/kotlin/mil/usn/asm/machineI/uyq21/UYQ21RuntimeTest.kt
- src/test/kotlin/mil/usn/asm/block/seat/SeatLifecycleTest.kt
- src/test/kotlin/mil/usn/asm/network/UYQ21SeatPacketTest.kt
- src/test/kotlin/mil/usn/asm/network/UYQ21PowerSecurityTest.kt
- src/test/kotlin/mil/usn/asm/gui/UYQ21PowerGuiTest.kt
- src/test/kotlin/mil/usn/asm/machineI/uyk43/NormalPowerGraphTest.kt

Bounded additive/regression count assertions only in existing tests RegistryBlockTest,
MaterialProvenanceTest, ModelLoaderTest, NetworkSecurityTest, CableStateCodecTest at their existing
registry/modelLoader/network/cable/serializer directories. Preserve all old checks, no blanket skip.
No dependency/build-script edits. Optional authorized files unused by actual minimal design stay absent;
report exact final path count, never claim all paths changed. Need other files? Stop/request scoped ruling.

## DO NOT CHANGE

All other source/tests/docs/resources/archive; cfg deletion/sounds/mcmod or retained saves/worktrees;
legacy entity.EntitySeat, LSD, RadarViewer/power capability interfaces, shared Tile/Tick/Cable codecs/
model/GL/rotation infrastructure. No NBT keys beyond original Tile power/mode, owner-save repair,
mode66/operating77/ACTS/status/launch protocol, new namespace/remap/entity/projectile/icon/audio,
full GUI framework/PPI/toast/weapon pages, localCIWS switch, globaldistance relaxation or mixed-build
guarantee. No game/EULA/merge/push/other agents. Original unclear behavior returns to primary.

## ACCEPTANCE CRITERIA / concrete current glue

1. Exact original methods/notes/JAR offsets and every compatibility adaptation mapped in report.
   First diagnostic fixtures validate both vanilla seat-save suppression methods, original entity
   tracking clamp and Forge StartTracking hook as named in ADR011 before installed implementation.
2. Original Control/Tile_Fire/Seat4 identities, iron/tab/flat icon, four facing formula and offsets,
   unit physical collision versus original render AABB, one schedule/dirty call. Correct Tile defaults,
   power/mode-only save and mode-only S35 action0; invalid mode null/error. No load-time broadcast.
3. One installed positioned/spawned transient seat before mount; two-use original interaction,
   rider exclusion/Cable/disconnect behavior, original riding/invisibility/collision/damage methods.
   Suppress both optional and mounted save; dismount/remove/clear on break, invalidate, chunk/world
   unload, replacement; no orphan/duplicate or unspawned first-click seat. Base owns registration once.
   Keep indexed ISeat method compatible with LSD; add default nullable seat/owner getters if needed,
   not required new methods on unrelated stubs. Narrow UYQ handler only, no generic seat authority.
4. 68 CLIENT same ordered ints/header, -1 only for this slice, NORMAL length21/maxACTS33 framing
   but reject ACTS. Bind actual world/Tile/entity; pending max256/100ticks, clear on all boundaries,
   reject stale/replaced owners and wrong entity position/association. Common Forge StartTracking
   sends only existing68 to tracking player; client pending tick on FML END and unload cleanup on
   Forge bus via client proxy, no common-side client class loading. No global server seat map.
5. UYQ two masters ADS/WCS; distinct zero-byte infinity receivers, old finite records/codec unchanged.
   Preserve original null/dual/mode semantics; first complete Power path ADS-only auto Missile.
   Existing radar membership proven through actual installed logical/physical-resolver fixtures,
   reciprocal live peer identity, no forced chunks/client authority/physical-adjacency substitute.
6. Original loaded-target Power query/grouping/layout/labels/buttons/scroll/close, actual self PowerOn
   and WeaponSystem link, truthful omitted launch/ACTS controls and unsupported entry explanation.
   Concrete Tile C&D getter, no broad RadarViewer API; transplant only required widget behavior with
   narrowly documented Forge adapter/input/draw glue, no independent UI redesign.
7. Entry/Power server containers bind player/session/console/seat/ADS/CD/target Tile identities,
   validate NORMAL/Missile/rider/edit/mine/load/world/range8, fail/close on loss. Bind target identity
   at session capture, reject same-coordinate replacement until reopen. Empty/new/departed targets
   stay authoritative; no client index/list is authentication. Power view requires powered console;
   the initial unpowered Entry permits only own true PowerOn. The same authenticated container
   gains the admitted remote Power capability only while server console power is true; local view
   state never grants permission. Entry UI itself sends no remote-target action.
8. Exact-UYQ state-only69 outbound/server/client and71 outbound/reply adapters, existing rich API
   unchanged; arbitrary state-only LSD remains rejected. Remote69/71 only valid Power session/current
   graph/allowed SPY terminal+array/surface family, console+target permission/capability, loaded same
   world/noACTS/rate, server thread; normal old nearby guards unchanged. Requester gets actual state,
   watchers kept narrow; no optimistic client mutation. Source-aware graph512 nodes/2048 edges/list128,
   mutation1/5ticks/read8/5ticks, fail closed on overflow and stale topology. Visible denial/limit may
   use existing vanilla chat plus client page status, not a new ASM status packet. Rate bound error
   notices as well. Container close clears rates/list; no weapon/track/LI subscriptions.
9. Reuse reload-safe live metadata/transform/cache/FixedLightPass unchanged; original on/off textures,
   existing obj2 and obj3 emission(0,.6,.9,1)/light200. Original requested missing obj1 stays absent,
   no fabricated geometry or new items/models. Dedicated/common source must remain client-safe.
10. Full old248 regression plus new actual fixtures; codec/SRG/package/original asset/hash checks,
    no unrelated resources/files, no manual PASS. Candidate stays unintegrated until full chain and
    primary review/independent QA; no hollow Control exposure into main.

## VERIFY

Azul JDK8 `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home` via
JAVA_HOME and bin-first PATH. Original ASM.jar javap and named local forgeBin diagnostics, then:

`./gradlew test --tests '*UYQ21*' --tests '*SeatLifecycleTest' --tests '*NormalPowerGraphTest' --tests '*NetworkSecurityTest' --tests '*CableStateCodecTest' --tests '*RegistryBlockTest' --tests '*MaterialProvenanceTest' --tests '*ModelLoaderTest' --no-daemon`

`./gradlew clean test assemble --no-daemon`

Report actual XML suites/tests/fail/errors/skips, task results, final JAR SHA256, compiled MCP/SRG
overrides, original/current model+2textures+icon bytecmp, unique registries/entityID and Packet68 side,
69/71 unchangedbytes/oldguard tests/96 record order, common-side and event cleanup checks; diffcheck/
exact paths. No Mod/Kotlin under JDK25, no build on protected main. Independent QA repeats later.
Actual visuals/seat/save/rejoin/network ordering/multiplayer/GL/F3T remain NOT RUN until observed.

## Primary GUI window clarification — 2026-10-07, within accepted ADR011

Original KotlinUtil.openGui simply calls player.openGui; original server GuiHandler returns the
same ContainerLaunchingItem type for Entry/Power routes. Primary inspected exact Forge1614
FMLNetworkHandler.java69-95: only EntityPlayerMP branch opens/assigns an authoritative window;
client branch opens a local screen. JDK8 GuiContainer.onGuiClosed calls client container close.
Treating a client-only Power screen as a new authenticated server session would be incorrect.

Freeze one UYQ21PowerContainer/window opened on server through Entry2. Entry/Power are local
views of that same GuiContainer, with original button/layout/callback intent and back behavior;
do not client-open a second Forge GUI or close/recreate the server container on local page switch.
Remote authorization uses this actual seated powered server session/current graph/target identities,
not a client view flag. Stable Power8 server factory may open the same validated session directly
when called legitimately by the server, but no new request transport is admitted. Initial unpowered
session denies remote Power, allows only own true PowerOn; powered session remains subject to
every accepted guard. WCS/both/unavailable explanation can use existing vanilla chat when server
factory refuses an unsupported actionable session. Real close/Escape releases the single session.

This clarifies private window/view implementation and existing admitted Power capability, not a
new packet/API/product exception. No generic OpenGUI request exists; Packet5 is CLIENT SendChat,
not a GUI request. Do not activate another ASM or vanilla C2S action merely to switch views.
Require a single window/container identity test across view/back, and late/missing-session denial.

Primary exact-mapping review2026-10-07 also requires original virtual rider.getYOffset() (Bootstrap7/
func70033W), not getMountedYOffset or the same-named public yOffset field. Player override differs;
test three distinct values and compiled virtual call. Seat association on the client accepts exact
source pose or exact Forge floor(pos*32)/32 spawn pose with rounding epsilon, never a broad nearby
entity. Use live metadata for four-facing offsets. Pending missing chunks remain bounded and never
force-loaded; capture receipt-world identity before68 dispatch. These specify already admitted
source/Forge compatibility criteria, not a new save/payload or product exception.

Reviewed ARCH070 adds exact original widget map without scope expansion: backgroundinteger0 means
opaque black (only-1 skips background); source-scaled controls and colors/textures/scroll drag/clip.
NGui/OnOff labels use shadow=true because Kotlin defaultmask16 replaces placeholderfalse;
Power direct nondefault call uses shadow=false. Forward EdgeReact loops are JAR-proved. New source
must use these actual semantics, not empty renamed vanilla wrappers or an invented panel palette.

Primary viewer-state clarification2026-10-07: on successful authenticated server Entry/Power
factory opening, send one existing Power69(console, actualpower) only to that opener, after full
container validation. Rejected routes send no state; no new C2S caller, periodic retry, global
broadcast or nearby71-radius change. This adapts original authoritative Power sync to the admitted
window's requester audience. Far first-load world rendering remains an explicit inherited71 range
limit until a valid window open/later authoritative update; do not claim a general rejoin fix.

Chunk boundary clarification: installed UYQ onChunkUnload must retire/dismount seat, disconnect its
owned reciprocal ports, unregister from existing tick owner and mark its side dirty. Base has no
chunk-unload unregister hook; leaving an old registered Tile for a raw world lookup can reload it.
No shared base/resolver change or duplicate init/validate registration. Repeated teardown callbacks
must be safe; prove no retained UYQ member or unloaded-chunk lookup in the new device path.

## REPORT

Primary reconnect ruling2026-10-07: a real singleton-phase fixture proves current TickEventManager
clears a dirty request raised inside doSomethingPhase. After losing Gun/Missile peer, original
mode-null setter enables the opposite master, but no connect phase runs again without another
world edit. Permit only a UYQ device-private one-shot pending dirty flag: next valid installed
server Tile onUpdate reissues existing setUpdateAuto(false) once, then clears it. Keep immediate
mode/null/accept/S35 semantics, existing base install owner and all common phase code unchanged.
Clear pending on invalidation/chunk/world retirement. Symmetric fixtures must prove opposite
route reconnection without an unrelated edit and no recurring update. This is necessary current-
phase compatibility for the already admitted original reconnect contract, not a new tick manager,
NBT/API/packet/phase or WCS GUI feature. Production scope adds no path: TileUYQ21 only.

Frozen source SHA/base/worktree/paths, exact source/method/note maps and named ADR glue, diagnostic/
test commands/exits/XML/tasks/JAR/hash/common-side findings, PASS/FAIL/NOT RUN and actual limits.
Local exact-path source commit(s) only, then stop source writing for review/independent QA069.
Do not edit shared docs or accept user product gates. Primary writes source evidence report on main.
