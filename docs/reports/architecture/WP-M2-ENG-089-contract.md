# WP-M2-ENG-089 — Frozen USC-42 local route implementation contract

- **Admission:** USER `同意`, 2026-10-08, accepts the full named ADR-015 proposal.
- **Baseline:** documentation `ec116f6`; committed production/tests equal `52f31b1`.
- **OWNER ROLE:** scoped Implementation; proposed GPT-6 Sol / high. Primary owns docs/integration.
- **SUBSYSTEM:** USC-42 → DataLINK11 → LINK → C&D → existing seated UYQ Power.
- **Status:** READY; source agent starts only from the admission commit carrying this contract.
- **Concurrency:** one coupled implementation owner, then distinct frozen-source QA-090. No peers.

## OBJECTIVE

Restore one real original placeable USC-42 endpoint with complete local physical/logical connection,
authenticated ON/OFF and honest C&D/LINK observation. Not a renderer shell or wireless Link11 service.

## READ FIRST

Root AGENTS/ARCHITECTURE/ROADMAP/current task and build/issue reports; network/gui/modelLoader
local AGENTS; forge-lifecycle/networking/gui/rendering specifications; Accepted ADR-002/003/007,
011/012/013/014/015. WORK_PACKAGE_TEMPLATE and full ARCH-086/087/088 evidence reports.

Archive is read-only. Exact inputs relative to `ASM-Recovere/decompile_clean/asm/`:

- machineO/usc42/{BlockUSC42,TileUSC42,USC42Model,USC42Renderer}.kt and USC port callback;
- roateModelBase/{RotateModelTile2,RotateModelTileBase}.kt and source math helpers used by USC;
- machineI/uyk44/TileUYK44DataLINK11.kt and its callback; machineI/uyk43/TileUYK43_LINK.kt;
- toolStruct/NormalNetworkData.kt and CD getter/Power-list methods; gui/UYK43GUI.kt USC/LINK
  consumers; gui/UYQ21PowerGui.kt and required widgets;
- network/tileSync/{AngPitchYawMessage,PowerMessage,RPowerMessage}.kt; ModAegisSystem.kt,
  ASMClientProxy.kt; matching reading_material notes as mapped in ARCH-086/087.

Original JAR and mapped Forge methods/masks must resolve suspicious decompiler semantics.
No RotateModelTile2 studied note exists; ARCH-086/088 provide the deliberately studied method
and bytecode evidence. Do not invent a nonexistent document or use rewrite stubs as authority.

## SCOPE / sole source file ownership

Exactly these 16 permitted production paths under `src/main/kotlin/mil/usn/asm/`:

1. machineO/usc42/BlockUSC42.kt
2. machineO/usc42/TileUSC42.kt
3. machineO/usc42/USC42Model.kt
4. machineO/usc42/USC42Renderer.kt
5. machineO/usc42/USC42RotationState.kt
6. registry/RegistryBlock.kt
7. proxy/ASMClientProxy.kt
8. machineI/uyk44/TileUYK44DataLINK11.kt
9. machineI/uyk43/TileUYK43_LINK.kt
10. machineI/uyk43/NormalPowerGraph.kt
11. network/tileSync/PowerMessage.kt
12. network/tileSync/AngPitchYawMessage.kt
13. network/PacketHandlerASM.kt
14. gui/TileModeSelectionGui.kt
15. gui/UYKModeSelectionState.kt
16. gui/UYQ21PowerGui.kt

Exactly these 14 permitted test paths under `src/test/kotlin/mil/usn/asm/`:

1. machineO/usc42/USC42CatalogTest.kt
2. machineO/usc42/USC42StateTest.kt
3. cable/LinkUscConnectionTest.kt
4. network/USC42PowerObservationMessageTest.kt
5. network/USC42AnglesMessageTest.kt
6. gui/USC42ObservationGuiTest.kt
7. registry/RegistryBlockTest.kt
8. registry/MaterialProvenanceTest.kt
9. modelLoader/ModelLoaderTest.kt
10. machineI/uyk43/NormalPowerGraphTest.kt
11. network/UYQ21PowerSecurityTest.kt
12. network/NetworkSecurityTest.kt
13. network/NetworkSerializationTest.kt
14. cable/serializer/CableStateCodecTest.kt

No requirement to touch all 30; every changed behavior needs source-method/studied-note mapping
or an explicitly named ADR-015 necessary adaptation. Extra paths require primary architecture review.
Source author reports in the chat, not a shared document; primary records the report separately.

## Frozen lifecycle / access disposition

- Constructors own finite ports/local primitives only. No world lookup, sends or Cable registration.
- CustomTileEntity.tryInitEntity remains the sole initial register. USC init requests dirty, sends
  one original client 71 when remote, then invokes inherited validate as the original USC did.
  Do not add a second initial register, shared tick owner or angle initializer/poller.
- DataLINK11 init requests side-aware dirty BEFORE super.initEntity; parent can install pending
  mode replacement, so no child work follows. LINK init requests dirty and delegates parent hooks;
  retain inherited mode/NBT behavior rather than suppressing it with a new no-op lifecycle.
- Invalidations clear USC observation, disconnect only owned ports, delegate super.invalidate
  (sole normal unregister), then side-aware dirty when a world exists. Chunk unload clears owned
  state/connections, unregisters the exact instance if initialized (base has no chunk hook),
  requests side-aware dirty, then delegates super.onChunkUnload. No global positional unregister.
  Repeated release must be safe and must not remove a replacement instance or its connections.
- USC readFromNBT delegates parent, restores exact rotation/power keys and original dirty behavior;
  no receipt survives a read. Preserve confirmed angPitch-double-assignment/angYaw-unchanged,
  missing-key defaults and both-axis tick-sync. Do not invent saved retired/receipt/graph fields.
- For LINK/DataLINK11 pending mode replacement, use existing parent ownership/order and never
  operate/send/status-publish through a mismatched or replaced Tile. Actual production parent
  delegation and installed fixtures must be tested, not just manually assembled port objects.
- New LINK uyk44Port is a read-only val (original finite slave); original peers/callbacks define
  routing. Device-local rotation/receipt APIs and GUI projection/format/request helpers stay
  private/internal except existing required interfaces. No public CD domain getter is needed.
- GUI validates all reciprocal endpoints, loaded same-world/current installed identity and
  required NORMAL/mode context. Missing graph is Unknown/unavailable, never confirmed OFF/absence.
- Packet 69 USC recording happens ONLY after successful setter and dirty/block-update callbacks.
  Failed notification must leave Unknown while preserving existing failure behavior. No ACTS marker.
- Packet 64 is CLIENT-only exact USC, two finite Doubles, unchanged header framing, strict trailing
  rejection; resolve/apply on client thread with loaded/world/object checks. Original server
  watchers and local source producers only. No SERVER registration or new C2S power capability.

## DO NOT CHANGE

All other paths, resources, archive/decompile_clean, shared docs/ADRs/contracts, public bases,
CustomTileEntity/TickEventManager/rotation/CMath/96 codec/69–71 policy/radius/bytes/audiences,
CD NetMode/NetChannelNum/Link11 maps/radar sharing, 70/80–83, other device behavior, GUI IDs,
worlds/config/EULA. No game/server/remote push/merge, branch cleanup or further agent dispatch.
Never mix protected cfg deletion/sounds.json/mcmod.info into this candidate.

## ACCEPTANCE CRITERIA

1. Canonical asm:USC-42 / TileUSC42, original rock/name/icon/unit bounds/four-facings/placement,
   render AABB/static metadata-only full model; unchanged flat icons/resources and old devices.
2. Source-complete USC state with five raw keys, fresh vs absent defaults, original NBT quirk,
   AND tick sync, setTYP sync and no invented animation/control producer. Packet 64 actual schema,
   side/validation/queued loaded apply/watcher behavior and no common-side client class linkage.
3. Actual installed White USC ↔ DataLINK11, Gray DataLINK11 ↔ LINK and Gray CD ↔ LINK logical
   route, Black alternatives, wrong-signal rejection; existing power graph includes exact USC.
   Full production resolver/reset/connect/business and unlink/reconnect/mode/replace/unload fixtures.
4. Packet 96 original category order: USC one master; DataLINK11 master then slave; LINK cd slave
   then uyk44 slave. Actual populated serialization/restoration fixture, stale release, old one-slot
   sensitivity and matching-build-only limit; no codec/ID/framing negotiation change.
5. Existing authenticated UYQ authority tested for USC positive and denied path: seat/console/
   world/ADS/CD/target identity/edit/range/load/captured-target/session/rate/graph bounds. All old
   radar behavior remains; no generic IPower eligibility, ACTS, fake local switch or broader 71.
6. USC Unknown/reset/NORMAL69 notification-before-receipt; C&D/LINK original local predicates
   and explicit last-received/application-age/loaded-only limits; one nearby entry 71 per loaded
   identity, no idle/approach retry. USC PowerGUI Unknown disables toggle until qualified; old
   rows/rates unchanged. Native labels preserve SPY/radar positions and no unsupported radio actions.
7. Old 319 tests/regressions retained; no unapproved path or resource change. Self-check evidence
   distinguished from independent QA. Native GUI/GL/Netty/Anvil/multiplayer/dedicated/performance
   remain NOT RUN until actually observed; no product count advance from architecture/automation.

## VERIFY

Exact environment and focused/full commands are the block in ARCH-088; JDK 8 path:
`/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.
Run focused first, record XML before clean full test/assemble overwrites it. Record actual
commands/exit/tasks/XML failures/errors/skips/JAR SHA256 and path diff/whitespace.
Audit original source/JDK8 bytecode, packaged SRG overrides/common-side references and model/icon
hashes. No game/server/EULA step. QA repeats independently after the source SHA is frozen.

## REPORT

Return summary, baseline/candidate SHA/worktree/model/effort, exact files changed, every original
method/note mapping and necessary glue, commands/exits/XML/task/JAR hashes, numbered criterion
results, NOT RUN manual matrix, unresolved risks and architecture questions. Commit only owned
source/test paths in the independent worktree, then stop writes pending primary review/QA.

This admission does not alter prior ARCH-086/087/088 evidence records or their historical blocked
states. Current accepted product remains 33/50 logical entries, 35 stacks, 18 TESR.
