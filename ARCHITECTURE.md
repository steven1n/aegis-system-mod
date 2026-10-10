# Aegis System Mod — Current Architecture

## Scope

This document describes the implemented rewrite, not the full original mod. Proposed changes belong
in an ADR before this document is changed. Reverse-engineering evidence lives in `ASM-Recovere`.

## KI022 cold-loaded Cable metadata repair — locally integrated, native retest pending

ARCH118 verified the original `TileCable.cableKind` lambda calls Forge `getBlockMetadata()`;
constructor/NBT/chunk attachment leave the raw Tile cache at -1. The rewrite's raw-field read
therefore classified saved Black2 cables as White, removing Gray control routes in the affected
save's logical production-graph reproduction. ENG119 source `c8deeeda` restores that accessor for
World-attached Tiles only, preserving detached precedence and no-World/invalid White fallbacks.
The original permanent lazy cache is not transplanted. No new API, wire, NBT, registry, topology
phase/thread, GUI/seat/Power authority or resource changes are authorized by this repair.
Independent QA120 `b008a53` qualifies JDK8 focused45/full428; source and reports are in local main.
QA117 USER FAIL on prior d53 remains history. Same-save native rejoin/GUI acceptance for c8 is
NOT RUN; this verified mechanism is not a captured live-graph diagnosis or native acceptance.

## KI022 UYK43 initialization repair — earlier scoped automatic qualification

AcceptedADR020+USER2026-10-10「批准」supplement implementedinsource d53be61, locallyintegrated
516abcb withdistinctQA116289e45c. UYK43-only action0 S35 exports existingmodeInt; strictclient
World/coords/loadedBlock/exactTile/type/ordinal/own-threadqueue, concreteinstallation/init then
one99 perinstance. Server99 coalescesoneidentityplayer/capturedWorld slot, retainsduringunchanged
40server-tickcooldown andsendslatestcache fromexistingpost-rebuildENDflush. Closedchannel/world
change/unload/stop clearpending; existingwatch/graphbroadcasts remainseparate.96World/loadedlive
peer checks andunloadfragmentreset, no oldgraphreplay. Oldpublicreceive signature/accumulation-
firstcompat retained; no customwire/NBT/registry/ordinal/radius/GUIseatPower/otherdevice/resource/
sharedphase/thread changes. IndependentJDK8focused43/full424 source/headless PASS; actualNetty/
S35/chunk/Anvil/ADS/GUI/two-restartcases/dedicated/multiplayer/performanceNOTRUN. No USERruntime
acceptance ornonce/mixed-build/wholecross-dimensiongraph qualification. Subsequent QA117 USER FAIL
showed this initialization change alone did not solve the reported issue; see Cable repair above.

## User-requested missile visual displays (ADR-019; locally integrated, USER accepted)

Asset correction follow-up: USER-supplied formal REV6 rootWhite source83c8434 and independent
QA1136ba09aa integrated367bbfc/aed4aec;28focused/410full andoutward-facet regressions PASS.
OnlytwoASTER meshresources/test/provenance/report changed; samegeometrybounds/UV/pose/registry/
metadata/collision/render APIs. OldREV5 useracceptance below stays historical; newREV6native
appearance pending. KI024unit-base collision stillopen,0.015offsetexperiment notadmitted.

USER asks supplied ASTER15/30 plus existingSM2/SM3/Tomahawk as separate creative/placeable
displayBlocks. Six newdisplay identities/shareddisplayTile, no weapon behavior/Cable/power/GUI/
Packet/customNBT; ordinary metadata carries facing. White source meshes retain bytes, display
poses are explicitly new upright grounded exhibits, not original flight renderers. Same OBJcache,
separateclientTESR/init binding, no sharedphase changes. This explicit exception is not original
catalog restoration:35/50 remains, sixextensions separate. Source36a06bd/currentrulecandidate
7dac6cb and independentQA109 report5b76c9d locallyintegratede1cd5b3/86a0231;27focused/409full
JDK8/source/package PASS. Asset60OBJ includes twoexactuserwhiteinputs, old58immutable.
USER「通过」2026-10-09 accepts scoped displayhandoff overall; QA110 records normalclientexit,
runtime identity and limitedstaticimage observations. GranularGL/F3T/placement/save-rejoin/
performance tests remain unattributed/NOTRUN; no blanketacceptance ofallold-deviceOBJ orweapons.

## OBJ format migration (ADR-018; locally integrated, independent automatic PASS)

USER2026-10-09 directs true OBJ conversion and full game migration, uppercase model filenames
UYK_43/SPY_1D_V5, retained missile letters. ADR018 freezes58 exact names and minimal CPU OBJ/
existing GL-list/cache adaptation because native Forge drops per-corner normals and rejects $groups.
No gameplay/registry/wire/NBT/side/Forge-phase changes or new item models. Model-only API type
adaptation is scoped; lifecycle, original groups/UV/normal/units/rotation/lightpasses remain.
Implemented candidate1b51036 (cf258c0 assets/a20bfd0 runtime) integratedc679c1f with independent
QA106 reportsf4b661b/4b5c517.58OBJ/0MQO and no runtime MQO handler/classes; all23 mesh paths
use exact naming.45 models'119groups/91999triangles match original per-corner data bitwise;
independent focused28/full405 JDK8/source/package PASS. ExistingGL caches/transform/lightpasses
and externaltextures retain owners; no globalForgeOBJ override. Offline tool holds baselineparser
only outside game package. Native visual/rotation/F3T/GL/performance NOT RUN, no USER product PASS.
Archived original MQO remains read-only/recoverable; acceptedcatalog35/50 unchanged; KI022 open.

## Local CIWS — USER accepted repaired handoff; separate ADS rejoin defect open

USER「验收通过」2026-10-09 accepts the repaired local CIWS slice overall (finalsource c61baca,
independent17/397, QA103). Accepted coverage35/50 logical entries,37 stacks,20 TESR; no new
architecture admission or per-check native proof. The simultaneous ADS–C&D reload/ UYQ21 GUI
report is KI-022, pending independent reproduction/diagnosis, not silently fixed or dismissed.
Earlier pending/count paragraphs below describe historical handoffs and are superseded by this
acceptance only; original failures and unmeasured internal/runtime checks remain retained.

Runtime correction: QA100 observed a real layer-2 Smoke tick crash on R3. ENG101 `c61baca`
restores the omitted original `setParticleTextureIndex` override (direct `%16` / `/16` fields),
without changing accepted particle behavior or architecture. Independent QA102 17 focused / 397
full PASS is locally integrated; actual replay/GL/user acceptance remains pending. Old R3's
395-green result did not exercise this inheritance precondition and is not runtime acceptance.

Finalsourcea33fdd3 andreportffc3ee6 locallyintegrated5a745ce/a624720; independentJDK8focused49/
full395 pass, primarysource/evidence/scope review. ActualtypedWCS/Whiteplatform/ADS-onlyPower,
localoriginalaim/ammo/triples/projectile/serverimpact/boundedtickets/cleanup/S35/effects/models
are implemented underADR017, notdisplay-onlyregistry. CanonicalCIWS_Block1B/TileCIWSBlock1B/
BulletCIWSid1; sharedEntityRadar/AutoWeapon/OPS/SPS/USC algorithms untouched. CIWS-owned
originalmethod transplants and necessarysafety/clientbatch adapters are source-mapped inENG098.
Candidate35/50/37stacks/20TESR isnotproductacceptance; accepted34/50/36/19 unchanged. Original
autonomousfiring maytargetneutral/friendlyeligibleentities anddoesnotrequirecontinuousCable or
aim-ready gate. Fullservervolley/tickets/Netty/S35/Anvil/GL/audio/F3T/multiplayer/dedicated/
performance NOTRUN; old06bad9e394-green sourceaudio rejection retained. Do not launchgame/push
or restoreotherweapons withoutseparatenextauthority; runtimehandoff afteruserauthorization.

## Accepted local CIWS architecture admission (historical pre-implementation record)

USER `我接受adr017`2026-10-09 admits one complete local Single CIWS under the frozen ENG098
contract, then independent QA099. Existing ADS-only seated Power entry reaches downstream
CD/WCS/typedUYK44CIWS; original autonomous fire/ammo/impact/presentation plus named server,
bounded-ticket, transient-projectile restore and initial/late-viewer sync adaptations are admitted.
Shared radar/AutoWeapon/rotation/USC/OPS/SPS algorithms and radio-only ADR016 remain unchanged.
Admission is not implemented architecture or product PASS; no new runtime/catalog/test count.
Current source9f3315f and34/50/36/19 accepted product stay intact until complete candidate QA.

## Current NORMAL radio-only Link11 candidate (ADR-016)

USER `通过验收`2026-10-08 accepts this implemented handoff overall; ENG094/QA095-R1 COMPLETE,
34/50/36/19 unchanged. Supersedes pending-user labels below, not historical nativeNOTRUN evidence.
Next ARCH096 investigates originalCIWS fullroute admission; ADR011 limitedPower/ADR016 radio-only
acceptance does not authorize fullweapon sharing/business.

Final source9f3315f and independent QA095-R1 report179fd6d/factual-coordinate clarificationfba459b
are locally integrated atfbf862b. Distinct QA23/132 focused and71/375 full JDK8/source/package PASS;
native/user runtime remains pending. Earlier684adc/371green candidate was rejected for originalGUI
shape; oldreport65bba7f/artifact retained, three-file authorR1 independently repeated. Current
accepted34/50 logical/36stacks/19TESR unchanged; this slice adds no devices/PPI/weapon business.

Internal World-identity Link11 owns bounded public channels/loaded waiting and effective membership;
current0/1/2 NBT keeps private restore intent until installed reconciliation. Exact enrolledLINK
window→CD/DataLINK11/USC capability controls original80/83, with80 explicit wire mapping and81/82
page-local notices. Open gathers qualified member sensors into one unchanged radar access/producer;
Join never scans the shared picture. CD owns access-change listeners and each mode container owns
its exact subscriber handle. Quiescence and existing CD/World/server owners retire sharing without
retargeting weapons/resetting globaltrackcounter; dirty topology defers/suppresses, not fake loss.
Original WCSB/NGuiButton geometry restored with only necessary hosted status-row accommodation.
No69–71/96/50–51 wire, registry, sensor algorithms, resources or shared Forge-phase changes.

Normal DataLINK11 FML/global initialization, native GUI/font/GL/input/resize, real Netty/Anvil/S35/
save/rejoin/TileTicks/multiplayer/dedicated/performance NOT RUN. Source/headless tests and static
common-side packaging are not native behavior or packet/window/Tile-generation freshness proof.
No nonce/correlation claim, PPI/recording/ACTS/crossdimension/weapon expansion or remote push.
Historical admission/acceptance notes below retain their original evidence context.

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
| Passive catalog | `machineI.cicClearBoard`, `machineO.nolQ2/norq1/orq1/strAntena/tacan` | Six accepted canonical placeable Tiles; original presentation, physical Gray (ClearBoard) / White declaration only; no business runtime/logical ports/custom NBT/Tile ticking; STR/TACAN product accepted 2026-10-06 |
| BMD local runtime | `machineO.bmd/bmdL/bmdRUHF` | Integrated b0929e7, independent QA-045 automated PASS plus overall USER product ACCEPT2026-10-06; original local ticking/raw NBT/S35, physical White only, static original models; no BMD sensor/weapon business |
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

- OBJ parsing is CPU-only; OpenGL display lists are created lazily on the render thread.
- Resource reload disposes display lists before reparsing/rebuilding.
- Direction-aware TESRs own world rendering for twelve accepted devices, including ClearBoard
  (ENG-031 / QA-032) and the EW trio at `3192bbd` (ENG-034 / QA-035). Independent automation and
  overall user product acceptance on 2026-10-05 are separately attributed; this is not twelve
  complete business runtimes or instrumented scheduler proof. Two additional STR/TACAN TESRs at
  `575faf6` have independent automated PASS (22/22, 222/222) and overall user product acceptance
  on 2026-10-06. Fourteen accepted TESRs do not mean fourteen complete business runtimes.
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

## Accepted BMD local-runtime boundary (ADR-008; automated PASS, USER product ACCEPT)

USER `继续` after the named ADR-008 handoff accepts only BMD_L/BMD_R original local runtime.
Source b0929e7 and report-only QA-045 f672043 are integrated: new machineO/bmd, bmdL and bmdRUHF
classes, two registry/proxy additions and focused tests. Separate Sol/high self/QA focused26/26,
full229/229 and source/packaging/common-side PASS. Subsequent USER `通过` records overall product
acceptance on2026-10-06, not individually measured/agent-observed visuals or instrumentation.
Accepted catalog28/46 logical entries/30 stacks;16 TESRs are not full ballistic sensors/business
runtimes. Raw server/S35/queue/TileTicks and post-EULA dedicated world remain NOT RUN.

The device-owned TileBMD derives from unchanged RotateModelTileBase, transplanting raw angle
step/NBT/S35 instead of altering accepted normalized/interpolated OPS28/SPS49 state. Exact original
rock material, identities, constructor0/18/true versus NBT missing0/0/false, <=0 reset360,
one explicit init-time dirty→validate and per-Tile update, original one-shot Block schedule/break
and physical White-only contract are admitted. No logical Cable, Packet70, GUI/sensor business,
visible spin, resources, temporary names or migration. See ADR-008 and ARCH-043 for exact boundary.

## NORA normal-route boundary (ADR-009; integrated, USER product ACCEPT)

USER `接受`2026-10-06 accepts normal White NORA→SatelliteTR→Gray C&D live-peer/presence only,
new asm:NoraBlock/Tile_Nora, normalTileNora/normalNoraEnabled readonly dependency, original installed
lifecycle/structural S35 and ordered Packet96 device records. Matching NORA-enabled builds only;
no claim current version checks enforce exact matching, no new handshake/codec/security change.
ARCH052 freezes current base-owned single registration/unregistration and child dirty/parent-mode
ordering. Source7ded50b/report-only independent QAe9d62b1 are integrated; separate focused35/35/
full244/244 PASS, installed physical resolver/codec fixtures and original/package checks. No satellite
data/GUI/ACTS/LSD migration, custom NBT, client topology search, world import or asset edits.
USER `通过验收 继续`2026-10-06 accepts QA055 handoff overall; accepted29/46/31 stacks/17 TESRs.
Client logs show startup/world rejoin/save/normal shutdown, not per-check visual instrumentation.
Raw normal getter/Packet96-mode ordering/S35/queue/TileTicks/post-EULA world remain NOT RUN,
not claimed by unit fixture PASS or aggregate user acceptance. No fabricated satellite business.

## Original catalog correction / ammunition slice (ADR-010; integrated, USER product ACCEPT)

BO057 source/JAR tab/subitem/registration reconciliation confirms50original logical entries/
52stacks, not historical46:3 ammo +LauncherItem were omitted. Current29entries/31stacks accepted,
not new Item product acceptance; ADR007's existing11Item/6prop manifest remains unchanged.
USER `接受`2026-10-06 accepts ADR010's corrected50-entry original target and only3 source-complete
plain ammo identities/flaticons/31-20-22 limits. ARCH059 freezes6source/test paths for ENG060 then
independent QA061, separate internal plain Item manifest; old11typed Missile list/API unchanged.
Source c78950a/report-only independent QA b095fd3 are integrated, exact6source/test paths with
separate self/QA focused28/28/full248/248 and original/package checks PASS. USER `通过 继续`
2026-10-06 accepts QA0624-part handoff overall; accepted32/50logical/34stacks. Logs prove3newItem
injections/oneworldentry/save/normalexit, not per-check agent-observed visuals/rejoin/F3T/NBT.
No firing/recipe/resource or phase/side owner change; original Constructor/static fixtures and
aggregate user acceptance do not supply internal instrumentation or a CIWS sourcewriter contract.
LauncherItem has separate NBT/fire-request/icon gates; hidden2debugItems/3Blocks stay excluded.
ARCH056/058 CIWS autonomous projectile/authority/ticket/sync/audio source study is not production
admission. No weapon/renderer shell or placeholder projectile is authorized by corrected counts.

## Accepted UYQ21 Power slice (ADR011; integrated, USER product ACCEPT)

USER `接受`2026-10-07 admits only original Control/Tile_Fire/Seat4, ADS-selected limited Entry/
Power and existing loaded radar control. Explicit transient seat/68 arrival and exact-UYQ69/71
state/authority adapters, stable GUI2/8/9/10, device-owned bounded NORMAL graph and matching-build
support follow ADR011 and frozen ENG068 contract. Final64ccc40 and independent QA069e23e315
are integrated atfed3411 after primary source/fixture/XML/hash review; independent focused71/71,
full52suites281/281 PASS. USER `通过`2026-10-07 accepts QA071's five-part handoff overall;
ENG068/QA069/QA071 COMPLETE, accepted33/50logical/35stacks,20registeredBlocks/18TESRs, not full
weapon business. Startup/worldentry/save/normalshutdown logged; no separately measured native
GUI/seat/GL or packet-timing proof inferred. Multiplayer/two-rider/late-arrival/dedicated/performance
remain NOT RUN. WCS-only Power link, launch/ACTS/new distant status and broad power-interface
unification remain excluded. No main dirty-resource build or remote push.

## Original UYK selector/relay slice (ADR012; integrated, USER product ACCEPT)

Current UYK source-fidelity investigation2026-10-07: ARCH072/073 complete22-mode evidence;
USER `确认`2026-10-07 accepts ARCH074/ADR012 original Gray SurfaceRadar relay/paired Tile
Gray+White capability/manual old White rewiring and added direct Power removal. ENG07592ceec9 and
independent QA076ac2d73c integrated locally,81focused/289full PASS. USER QA077 `验收通过 请继续`
2026-10-07 accepts the scoped handoff overall; ENG075/QA076/QA077 COMPLETE. Startup/world/save/
normalexit logged, not individually measured UI/GL/rewiring/rotation. Multiplayer/dedicated/timing/
performance remain unobserved. First selectors/SPY BitSet/radar chain only; full CD/LINK/ACTS
business/status needs separate authority/freshness evidence. ARCH078 reviewed COMPLETE; ARCH079 /
USER `同意 继续`2026-10-07 accepts ADR013 local radar-only Unknown/LastObserved marker/reset/
partialUI. ENG080ef07d48/QA081084aca5 integratedlocalmain, independent65/305 automatic PASS;
native/user runtime pending, notfullproduct COMPLETE. Server/bytes/NBT/commonlife/graph/assets
unchanged; no current/fresh/generation/correlation guarantee fromlastreceived localBool.
CDSPY originalpower gate needs69/71 qualifiedreceipt, not directSPY-mode reuse. No newwire/NBT/
serverpolicy/globalowner or fullotherstatus admission;33/50/35 unchanged, no resource mixing/push.

2026-10-08 attribution/next gate: USER `验收完毕` supplies prior080/081 overall acceptance
feedback; exacttestedruntimeidentity not captured and retainedrunner stillprevious0ef09f9,
not a newprimary game observation. ARCH082 COMPLETE evidence; ProposedADR014 powered-SPY
receipt/reset/loadedview/one-nearby71 extension awaits USER, no architecture change admitted.
Current96 cannotprove empty/complete clientgraph or correlate it to69; ordinary71 targetrange8
and last-received limitation retained. Conditional ENG083/QA084 BLOCKED; no source/build/game/push.

## Accepted C&D powered-SPY observation boundary (ADR014; integrated, USER product ACCEPT)

USER `继续`2026-10-08 after named ADR014 handoff accepts the NORMAL C&D powered-SPY extension:
exact-SPY transient69 receipt/reset, loaded reciprocal facing projection and one nearby71 read,
last-received/clientage/loaded-only/Unknown limits. ENG083 frozen4production/5test maximum then
distinct QA084. Finalsource52f31b1/report09c8798 integrated, independent67/319 PASS; initial
QA criterion3orderfinding correctedbytwofileauthorR1, historypreserved. Source/fixture/bytecode
pass isnot nativeGUI/world/transport/product acceptance; those remainpending. Serverpolicy/bytes/NBT/
registry/96/commonlife/detection/assets unchanged. No newcomplete/fresh correlated state promise.

MarkerownedbyexactSPY only, primitivebool/tick/noNBT; setterclearspriorreceipt. NORMAL client69
safe-loaded/currentworld/installedmodequalification retainsvalidlegacypower/dirty/blockupdate,
thenrecordreceipt. Dirtycallbackfailure leavesUnknown andpreservesexceptionbehavior. GUI uses
currentreciprocalloadedpeers/liveworldmetadata/BitSet, notnumericcount orserverinventory. One
nearby71entryevaluation/weakterminalkeys, consumedout-of-range/noapproachretry; current8-block
serverguard unchanged. Radar100/76/warning170,90, selectors/SPY-mode/models/icons/rotation retained.
No LINK/ACTS/USC/SPG/VLS/gun/weapon/fullCD business by thissource slice;33/50/35 unchanged.

USER QA085 `通过`2026-10-08 accepts thishandoffoverall; ENG083/QA084/QA085 COMPLETE. Logged
clientstartup/existingworld/protocol2/save/normalexit separatefromaggregateproductacceptance.
No individuallymeasured nativeGUI/GL/transport/Anvil/S35/multiplayer/dedicated/performance
inferred; independentNOTRUN historyretained. No newarchitecture/protocol/registry/business
fromPASS; next evidence-first minimumrouteaudit scheduledonce11:10, no automaticpush/game.

ADR-015 accepted on 2026-10-08 by USER `同意`: admit only USC-42 installed local state,
White→DataLINK11→Gray LINK→Gray C&D routing, existing authenticated UYQ power control and
qualified local observation. Named identity/NBT/64 CLIENT/96 finite LINK record/whitelist/
device-local lifecycle and Unknown/static-text adaptation are scoped by the frozen ENG-089 contract.
Original static world model, confirmed NBT quirk and AND tick sync stay source-faithful.
Wireless 80–83/channel/track sharing remain excluded. This is architecture admission, not an
implemented result or new tests/product acceptance; prior 319/33-of-50/35/18 baseline remains.

## Testing seams (verification ownership)

ADR-016 accepted by USER `同意`2026-10-08: NORMAL sameWorld public radio-only sharing,
original80 wire/currentNBT adapter, dedicated enrolled LINK→exactCD capability, bounded atomic
membership, quiescence and access/lifecycle/requiredGUI adaptations. Frozen ENG-094 contract
names raw saved intent versus effective membership and precise source/API/restore/retirement
ownership; one author then independent QA-095. No source or new product/runtime PASS at admission.
This supersedes only ADR-015's wireless exclusion for this named slice; other local contracts stay.

Next Link11 ARCH-091/092/093 evidence complete2026-10-08. Proposed ADR-016 requires new user
authority for sameWorld radio-only shared pool, explicit80 wire/currentsave adapter, dedicated
LINK→CD capability, quiescence and access/lifecycle/bounds/UI rules. No wireless source admission
or new tests/product count from audit. Current accepted localUSC source7dfa8ed remains unchanged.

USER `验收通过 继续还原`2026-10-08 accepts ADR-015's implemented local USC slice overall;
ENG-089/QA-090 COMPLETE, accepted34/50/36/19. Previous automatic108/341 is retained separately.
No new candidate game was launched in this chat; exact user-tested runtime identity and per-check
native/internal measurements are not captured. Historical NOT RUN instrumentation remains.
This continuation starts read-only Link11 channel/track/GUI/protocol audit, not implementation:
ADR-015's wireless exclusion, new policy/API/lifecycle/NBT/protocol gates still require a new decision.

ADR-015 source7dfa8ed and final distinct QA6a79772 are locally integrated (90f9f4c).
Device-local raw state plus unchanged RotateModelTileBase, exact three-leg local ports and current
authorized UYQ whitelist/qualified view implement the admitted boundary. Independent108/341 PASS,
not native/product acceptance. Canonical asm:USC-42/TileUSC42 and new CLIENT64/finite LINK record
require matching new builds; no enforcement/old-build guarantee. Added support layout repaired
after initial independent340-green source rejection, with glyph/row regression and history retained.
Accepted product33/50/35/18 unchanged, candidate34/50/36/19 pending user. Normal Forge DataLINK
startup/global publication and native GUI/Netty/Anvil/dedicated/performance remain NOT RUN.
No shared lifecycle/codec/69–71 policy/radius/assets/other device changes or wireless restoration.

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
