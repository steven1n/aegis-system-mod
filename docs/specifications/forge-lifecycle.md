# Forge Lifecycle Specification

## Startup order

`AegisSystemMod.preInit` performs, in order:

1. logger registration;
2. configuration load;
3. network message registration;
4. Block and TileEntity registration.

`AegisSystemMod.init` performs:

1. admitted Seat entity registration (RegistryEntity, original mod-local ID4; ADR011);
2. GUI handler registration;
3. FML and Forge event-bus registration;
4. client renderer/model registration through the sided proxy;
5. remaining proxy initialization.

Do not move a service to another phase merely for code organization. A phase change is an architecture
gate because registry timing, resource manager availability, and dedicated-server classloading differ.

## Side boundaries

- Common code must load on dedicated servers without resolving client classes.
- Rendering, Minecraft client caches, OpenGL, and `@SideOnly(CLIENT)` behavior remain behind the client
  proxy or client-only types.
- A TileEntity constructor does not own a valid world/position. Use `initEntity()` after installation.

## Tick and world boundaries

- Cable topology updates are coalesced and executed at the appropriate tick phase.
- Client and server queued actions remain separated.
- World unload removes every registered object belonging to that world.
- Server stop clears global server-world state, including Link11 references.
- Resource reload is a client resource boundary, not a server lifecycle event.

## Change acceptance

CIWS ADR017/ENG098-R3a33fdd3 restoresdevice-localownedlifecycle only, independentlysource/
automatedqualified; nativeordering NOTRUN. Forgechunkcallback registersduringexistinginit,
entityBulletid1 duringexistinginitRegistryEntity (Seat4 unchanged), clientrenderers/icons behind
ASMClientProxy. BulletentityInit doesnotrequest/force beforepositioning; servervolley admits
typed tickets aftermuzzleposition andboundedexplicitload. NormalactiveWorld release checks exact
ticket identity; WorldUnloadLOWEST afterForgeHIGHEST onlyclearslocalstate, serverStopped likewise.
Orderedrestore callback filters exactCIWSentitytickets andlocallyretires withoutAPI callsbefore
ticketmap insertion; no guessedshooter/age/newNBT. NBTload suppressesworld/networkeffects and
defersinstalledsync; clientS35 checksbefore/aftersingleexistinginit. No sharedphase/threads/global
renderer rewrite or futureweapon lifecycle permission. Livequota/save/volley/partialcases untested.

Accepted ADR-016 permits only Link11 ownedCD reconciliation/retirement plus existingWorldunload/
serverstop hook calls, not sharedCable barriers/threads/events/phases. NBT stores current0/1/2
raw restore intent; effective membership gates producer/replies. Exactrecorded bindings/World
members/waiting clear on mode/invalidate/chunk/unload/stop, replacement identities protected.
Oneproducer and weapon quiescence before local workflow; no new globalviewer/timer owner.
FrozenENG094 specifies call order; fixtures are not actualForge/Netty/Anvil runtime proof.

Accepted ADR-015 (2026-10-08) admits USC-42 and its DataLINK11/LINK route only. ENG-089 freezes
constructor-only state, base-owned single initial Cable registration, USC dirty→client71→validate,
child-before-parent DataLINK11 initialization and delegated mode replacement. Owned disconnect/
receipt clear, parent invalidate and exact-instance chunk unregister are device-local adaptations;
no shared phase/event/tick owner changes. Original local rotation tick remains USC-owned.
Implementation, independent fixtures and native lifecycle evidence are separate gates.

ADR011 UYQ candidate64ccc40 uses only common Forge StartTracking/world unload plus client FML END/
Forge unload owners for existing68. Base deferred Tile install remains sole initial Cable owner;
UYQ chunk unload explicitly retires/clears/disconnects/unregisters because base lacks that hook.
Its business-phase mode loss preserves immediate mode/S35 state and reissues one device-private
dirty notice on next installed server onUpdate, clearing it on issue/retirement. No shared phase,
timer, new thread or saved field. Independent singleton/cleanup fixtures pass at281; real Forge
world/entity/packet scheduling and dedicated initialization were NOT RUN in automatic QA.
USER QA071 `通过`2026-10-07 accepts the handoff overall; startup/world/save/normalexit logged,
not measured Forge scheduling/late-arrival/dedicated proof. Those internal checks remain NOT RUN.

Any new event bus subscription documents bus, side, event phase, owner, cleanup, and test seam. Any new
global registry documents scope and reset event. Forge startup/runtime smoke testing is required for
changes that classloading or unit tests cannot prove.
