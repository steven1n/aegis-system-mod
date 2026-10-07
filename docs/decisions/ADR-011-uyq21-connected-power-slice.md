# ADR-011 — Original UYQ21 console and bounded connected radar power slice

2026-10-07 limited supersession: USER accepts ADR012 Gray SurfaceRadar→C&D relay and paired
Gray+White Tile capability/manual old White wiring adjustment. This changes the relay behavior
verified by this ADR's implementation fixtures, not its seat/Power/security/save/window limits.
Historical White candidate/user acceptance remains attributed; no old results rewritten as Gray.

- **Status:** Accepted — USER `接受`2026-10-07 after the named ADR011 handoff
- **Date:** 2026-10-06
- **Owners:** User / primary project owner (Architecture)
- **Affected work:** ARCH064 direction; ARCH065/066 evidence; ARCH067 synthesis; future bounded Engineering/independent QA

## Context

USER chose original-control-first before CIWS, not a new local CIWS switch. Original BlockUYQ21
mounts a real seat, then the same rider's second interaction selects a connected mode and opens
Entry. ADS-only selects Missile; WCS-only selects Gun. The original Missile page and null-mode
selection page link to generic Power, but a WCS-only Gun-page generic Power link is not proven.
Port connectivity alone does not prove a complete player interaction path.

The original generic Power page lists C&D NORMAL `portContainer.walk()` members implementing
`IPowerControlledByUser`, not a global CIWS list. Current UYQ21 runtime/seat/GUI is absent; current
GUI IDs differ from original and current Power69 requires a nearby same-target GUI capability.
Two current IPower interfaces also differ: `toolStruct.IPower` is original state-only, whereas
`toolStruct.power.IPower` requires name/category and is imported by Power69/71. Original UYQ21
must not gain fabricated category/name just to pass those casts.

ARCH065/066 establish original identities, state, ports, seat, UI callbacks, current gaps and
limits. All checks are source/bytecode evidence, not a new Mod build or game acceptance. Catalog
remains accepted32/50 logical entries/34 stacks. This proposal admits one actual control outcome,
not a presentation-only Tier C shell or a complete original fire-control console.

## Proposed product boundary

Restore a placed UYQ21 with original model/icon, four facings, power/mode state, server-owned seat,
and the original two-interaction starting sequence. First working route is **ADS-only → C&D NORMAL
→ currently supported powered radar endpoints**. Keep original ADS/WCS port and mode semantics;
manual mode selection, Gun launch, Missile launch, ACTS, PPI, BMD/operating-mode controls, recording,
toast and CIWS remain outside this slice.

**Explicit partial-presentation exception:** for ADS-selected Missile, Entry presents only the
original common launch base's `Power On` and Missile page's `Weapon System`→Power affordance,
with a visible statement that launch functions are not restored. Do not substitute a fake launch
body, invent a local Block toggle, or automatically redirect Entry to Power. Power keeps original
400×216 layout, scroll, category order/four-column rows, name:ON/OFF state and close/back behavior,
using only required transplanted widgets. Omit the unadmitted operating/ACTS/BMD radio actions
with an explicit scope notice. WCS-only, both-port/null-mode and disconnected entries show a
truthful unavailable-route explanation and no actionable weapon or generic Power link. They must
not be advertised as CIWS control. Restoring more routes needs a separately evidenced package.

The first Power page can display/control only **client-loaded and server-loaded** supported targets.
Packet96 resolves client nodes via live client Tiles; current Power69 S2C needs a client Tile too.
The page states this loaded-target limit. Unloaded endpoints are absent, not reported as OFF or
disconnected on the server. No new inventory/status protocol is admitted. Full distant parity
is a future decision, not a promise of this slice.

## Identities, save and installed state

| Surface | Proposed admitted contract |
| --- | --- |
| Block / Tile | canonical `asm:Control` / `Tile_Fire`, original BlockUYQ21 / TileUYQ21; original iron material, unlocalized `fire`, flat `asm:cic_fire_control` icon, ASM tab |
| Seat entity | one canonical `block.seat.EntitySeat`, original registered name `Seat`, mod-local ID4, original tracking30000000/frequencyInteger.MAX_VALUE/velocityfalse; register in init, no projectile entities |
| GUI mapping | preserve current Entry2/Power8/UYK439/UYK4410; no original Power9 alias, table reset or accepted-console renumber |
| Tile NBT | only original custom `power` Boolean and `mode` Int; missing false/0, IDs0=null/1=Missile/2=Gun; scale6000/centerORIGIN/seat/ports not custom-saved |
| Description | original S35 action0, mode-only; power continues through69/71, no hidden S35 schema expansion |
| Geometry | original metadata yaw formula and original four seat offsets; vanilla unit Block collision distinct from expanded Tile render AABB |

Keep valid original mode semantics. Malformed out-of-range NBT mode safely becomes null and is
reported; this is an explicit invalid-input adaptation, not an assertion the original did so.
Constructors do not access world. Base deferred installation owns the single Cable registration;
do not duplicate it in child init/validate. Preserve placement's one inherited Block schedule and
dirty notification. Register Block/Tile through existing preInit registry, a current-phase adaptation
from the original Tile registration in init; original Seat registration stays init before worlds.
No early namespace import, original-world remap or temporary registry alias is admitted.

## Explicit seat safety adaptations

Original seat custom write sets `blockX` three times and read is empty. It has no recoverable owner
locator. Do not "repair" that into invented blockY/Z save keys. Proposed seats are **transient**:
the installed server Tile owns exactly one positioned/spawned seat; chunk/world reload recreates
it, and riding is not preserved across reload. Suppress both vanilla `writeToNBTOptional` and
`writeMountToNBT` so a mounted seat is not indirectly serialized inside a player's Riding tag.
No new seat/owner NBT. Original malformed custom method remains documented reference, not a
promised save contract. World-only ownerless or mismatched seats expire/remove; no world import.

Use one installed creation path from Tile tick and Block interaction, position/spawn before mount,
and repair a dead seat only after retiring the old one. This explicitly avoids the original first-
click fallback's unpositioned/unspawned seat. Break, invalidate, chunk/world unload and replacement
dismount/release on the owning server thread and clear references. Retain original size, invisibility,
no-clip, rider offset/interaction, invulnerability and periodic invalid-owner check. No visual seat
model, stand-alone Seat Item, speculative movement or base Tile refactor.

Packet68 is CLIENT-only, existing TileEntityMessage header then ordered int seatId/entityId,
single-seat seatId=-1. Normal payload21 bytes (header13+8); ACTS-addressed maximum33 bytes exists
in framing but is rejected by this NORMAL-only handler. Main-thread apply checks current world,
exact live UYQ21 and EntitySeat, association identity and replacement. A missing Tile/entity may
wait in a client-world-bound pending map, capped256 entries and100 client ticks; clear on apply,
expiry, replacement and world unload, fail closed on overflow. These caps are proposed compatibility
policy, not original constants. Re-send existing68 for a live owned Seat on Forge StartTracking;
no new C2S seat request or unconditional world broadcast. This addresses join/arrival order without
changing packet bytes. Instrument late join, cross-chunk seat offset and packet ordering before PASS.

## Graph ownership and network authority

Add exactly two UYQ masters, ADS then WCS, and distinct UYQ infinity receivers on existing ADS/WCS.
Do not move/retype existing finite ports or ADS LSD receivers. Infinity receivers emit no Packet96
bytes; the new Tile record adds two ordered masters. Preserve96/99 framing/tags/codec/two-phase
restore; matching UYQ-enabled client/server builds only, no invented negotiation/mixed-build guarantee.
Provide device-owned C&D NORMAL power traversal using validated live logical peers, not physical
Cable adjacency or a client list. Do not unify all Cable interfaces or implement missing weapon ports.

Keep Power69/RPower71 discriminator, registered sides and payload bytes. Add an internal exact-
UYQ21 state-only adapter across outbound construction, server mutation/read and S2C apply/reply;
existing rich IPower callers remain unchanged. No generic authorization of state-only LSD, invented
power category, broad interface unification or global target-radius relaxation. Original UYQ own
`Power On` is allowed only with true requested by its authenticated local Entry session. It is not
inserted into C&D's generic controlled-target list.

New Entry/Power containers bind the exact installed console, world, position, rider/seat and resolved
ADS/C&D instances. Server validates loaded identities, NORMAL/ADS-selected mode, same rider,
≤8-block console range and edit/mine permission. Close or fail on dismount, range/world/Tile/mode/
graph loss; `player.openContainer` is authority, not a new client token/global session map.

Only a valid Power container may remotely read71 or mutate69 a currently connected supported
`IPowerControlledByUser` target. Whitelist current SPY terminal, SPY array and surface radar families;
reject optional ACTS address, unloaded/invalid/replaced/wrong-world target, denied console/target
edit, missing verified path or capability/`canChangePower`. Recheck after server-thread dispatch.
Target identity must still match the authorized session entry, not merely reused coordinates.
Existing local69/71 guards/permissions remain intact and regression-tested.

Proposed quantitative safety policy: logical traversal512 distinct nodes/2048 examined edges,
Power list128 targets, mutations at most1 per5 server ticks per active container, status reads at
most8 per5 ticks. Fail closed with a visible limit/state error on overflow, not a silently truncated
apparently complete list; never force-load chunks. These are new bounded compatibility choices,
not recovered original behavior. Close clears rate/list state. Reply with actual server Power69 to
the requester plus needed target watchers; no optimistic client mutation or repeated unchanged
global broadcast. Reject stale requests after close, disconnect, Tile replacement or dimension change.

## Future file ownership and delivery gates

Future source scope (not dispatched): new `machineI/uyq21/{BlockUYQ21,TileUYQ21,UYQ21Mode,
UYQ21Model,UYQ21Renderer}.kt`; existing RegistryBlock/ASMClientProxy; canonical block/seat/EntitySeat,
ISeat, new narrow Seat lifecycle/sync owner and RegistryEntity init call; ADS/WCS receivers and
C&D graph getter; new Entry/Power screens/container and only required original gui/newGui widgets;
ASMGuiHandler, PowerMessage, ServerPacketSecurity, new MSetSeat and PacketHandlerASM registration;
exact focused registry/Tile/seat/graph/GUI/packet tests. Existing RadarViewer's two-method surface
can be implemented by UYQ21; prefer its concrete C&D getter for this page rather than silently
expanding the unrelated LSD interface. Legacy `entity.EntitySeat` stub stays unregistered/untouched.

After named USER acceptance, freeze exact paths/source-method mapping and helper ownership into
bounded packages. First validate Forge transient-save/seat-event seams in diagnostics, then serial
installed runtime/seat and GUI/security implementation, then an independent frozen-source QA.
Every behavior maps to decompile_clean/studied evidence; every new glue item maps to this decision.
Unproven behavior, scope expansion, unboundedness or accepted-ADR conflicts stop implementation.
No showcase-only Control registration may reach an acceptance candidate without usable Power chain.

Require JDK8 focused checks then clean test assemble, XML totals, JAR hash/package/client-only
checks, old248-test baseline and existing console/radar/Cable regressions. Later QA exercises
malformed68, world transitions, spawn-before-mount, duplicate/orphan cleanup, missing/malformed NBT,
S35, unchanged96 records, authenticated69/71 negative cases including replaced targets/rate/cycles/
overflow, self-power adapter and arbitrary-LSD rejection. Manual two consoles/four directions/
two riders, actual Cable/ADS/C&D/SPY/surface radar, >8-block loaded target control, unload/rejoin/
break-while-ridden, icons/F3T/OPS28/SPS49 smoothness and absent launch controls remain NOT RUN.
Dedicated world/EULA and game launch require their separate scope. No result is pre-accepted.

## Compatibility, alternatives and rollback

This is an additive ADR007 Tier C admission only for a real limited Control outcome. No CIWS,
Launcher, ESSM/SRBOC icon replacement, new recipes/projectiles/audio or protected resource edits.
Candidate33/50 logical/35 stacks is possible only after implementation and user product acceptance;
current accepted32/50/34 remains. Remove new Control blocks/items from worlds before rollback to
a build without the registry; transient seats are removed by their owner, Tile power/mode remains
ordinary save state. Back up acceptance worlds; do not copy/delete retained user saves silently.

Alternatives: full Missile/Gun launch pages are much broader than the useful Power slice and need
unadmitted weapon/security dependencies; direct Block/local-CIWS toggle is not original and USER
did not choose it; symmetric Gun Power link lacks original evidence; a new distant status protocol
is deferred; generic power-interface refactor or repaired seat-owner NBT would enlarge this contract.

## Evidence and current verification

ARCH065/066 named reports and original/studied path maps; original ASM.jar SHA256
66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8. Independent scoped Sol/high
evidence checks used JDK8 javap; primary reviewed reports, inspected original/current methods and
independently inspected Missile header bytecode. No restored class was built or run this turn.

Primary also checked local Forge1614 mapped forgeBin SHA256
2507fd54ec59ffa40712205274dac2dedc0579b8a3112daeb8e2e76e4d5b584c with JDK8 javap: Entity's
`writeToNBTOptional` and `writeMountToNBT` independently reach custom write; Riding serialization
uses the latter. EntityTracker's four-argument add clamps registration range to entityViewDistance
(offset0-12); preserving the original Seat registration constant is not an assertion of unlimited
effective tracking or performance PASS. EntityTrackerEntry calls Forge start-tracking hook at
offset744 after send paths; source PlayerEvent.StartTracking exists. Static hook inspection is not
delivery-order/runtime proof. New transient/arrival policy remains explicitly proposed, not original.

Architecture acceptance and product/runtime acceptance are separate. USER `接受`2026-10-07
accepts this exact ADS-side limited Entry/Power outcome and the explicitly named identity/save/
seat/arrival/graph/GUI/authority/type/safety adaptations. ENG068 receives the frozen source contract,
then distinct QA069. Accepted product coverage remains32/50/34 until runtime acceptance. No CIWS,
other weapon/page, new distant-status protocol, protected asset change, game/EULA or remote push.

Implementation clarification2026-10-07 (ENG068 contract): use one authenticated server
UYQ21PowerContainer/window for local Entry/Power views. Initial unpowered session permits only own
true PowerOn; powered session can authorize admitted graph targets under every existing condition.
Displayed page is never server authority. This follows original shared UYQ container ownership and
avoids a client-only GUI pretending to create a server session; no new C2S GUI/action transport.

Installed-phase clarification2026-10-07: source/real singleton-phase fixture confirms an active
framework dirty request inside the UYQ business phase is cleared at that barrier. Preserve the
admitted original mode-reset/reconnect outcome with only one device-local deferred dirty notice
on the next installed server onUpdate; no common owner/phase redesign, new task/timer/NBT/packet,
mode semantics or WCS UI. ENG068 contract records exact teardown and symmetric regression gates.
