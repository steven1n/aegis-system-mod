# ADR-009 — NORA-1 original connected presence runtime

- **Status:** Accepted — USER `接受` on 2026-10-06 after the named ADR009 handoff
- **Date:** 2026-10-06
- **Owners:** User / primary project owner (Architecture)
- **Affected work:** ARCH-048 evidence, primary ARCH-052; future bounded NORA Engineering/QA

## Context

Catalog remains28/46 accepted logical entries. NORA is excluded from ADR-007 direct props;
ordinary `继续` authorizes investigation but not unseen new registry/logical-port/ABI decisions.
ARCH-048 original source/notes/JDK8 bytecode establishes a small complete normal-network outcome:
White NORA→UYK44SatelliteTR and Gray SatelliteTR→C&D, whose original NormalNetworkData getter
returns the live NORA peer and a non-null presence flag. It does not establish satellite payload,
range, transmission, power toggle, radar/track contribution or a new GUI. Source names/assets
cannot authorize those. Original unused private enabled=true is not the presence predicate.

## Decision (accepted)

Admit a complete **normal-route structural/presence slice only**, not an empty display prop and
not a fabricated satellite service. Preserve original Block/Tile/ports/lifecycle/save/render chain.

### Exact identities and owned presentation

- New final Block/ordinary ItemBlock path `asm:NoraBlock`, Tile ID `Tile_Nora`, device class
  `machineO.nora1.TileNORA` extended in place; no temporary class/ID or namespace alias.
- Existing TileUYK44SatelliteTR ID/mode ordinal and existing C&D registry/Tile identity unchanged.
- Original Material.rock, `Nora-1` name and `asm:nora_1` flat icon, whole nora_1.mqo/wgb world
  model, no visible motion/emission/3D item model or asset edits. Expanded Tile render AABB
  (-.5,0,-.5)→(1.5,2.1,1.5) does not enlarge inherited unit collision/selection/drop behavior.
- Existing preInit registry and client init binding/preload/reload-safe transform/cache ownership.
  Hidden support/debug entries remain hidden; source catalog can advance only after real acceptance.

### Ordered logical ports and public read-only consumer

- NORA becomes a real CableDevice with one White master, callback to SatelliteTR.norPort.
- SatelliteTR owns one Gray master callback to C&D.satellitePort and one NORA slave; physical
  Gray/White info follows existing BlockUYK44. Its serialization category order is master then
  slave; declaration/construction order must not redefine the wire order.
- C&D existing container/port order stays unchanged, including its already declared satellite slave.
- Add only two **normal-route read-only** C&D accessors, provisionally `normalTileNora` and
  `normalNoraEnabled`, mapped to original NormalNetworkData.getTileNora/getNoraEnabled. They read
  the installed peer chain (SatelliteTR.norPort.otherPeer), with no stored duplicate flag/cached
  Tile reference or world mutation. False/null follows a disconnected route after reconciliation.
  Names make this a normal-route datum, not an all-mode IASMNetworkData/ACTS implementation.
- This explicitly admits CD→NORA return-type dependency/public readonly API. No whole original
  NetworkData/ACTS framework, LSD seating/recording/GUI, active switch, new sender or fake power.
  A future data owner/UI may consume the result only under its own complete admitted scope.

### Installed lifecycle and state

- Original placement float-facing flag2→one inherited delay10 Block schedule→existing dirty
  notification; inherited empty callback, no recurrence/new manager/worker/event or forced chunk.
- Current CustomTileEntity base registers CableDevice once in installed tryInitEntity and
  unregisters once at invalidation. Child hooks must not duplicate those base calls. Preserve
  original dirty and parent-mode effects using explicit documented current-lifecycle adaptation.
  The final exact call ordering must be frozen in the Engineering contract before dispatch;
  no common base/lifecycle redesign is authorized by this proposal.
- Both peer teardown, mode replacement, chunk/world unload and server stop must remove membership/
  connections and converge presence to null/false after topology reconciliation. Client topology
  comes from authoritative snapshots, not client search. No stale strong reference may persist.
- NORA writes no new custom NBT key: vanilla id/x/y/z only. Keep original unused enabled=true
  constructor state private/dormant/unserialized, no toggle. Restore original vanilla S35 action1
  inherited structural NBT and nullable callback arguments according to exact JAR/source.
- SatelliteTR keeps existing mode NBT meaning/replacement safeguards and initial mode request/
  reply; no key/schema/namespace migration or new Packet registration.

### Packet96 compatibility boundary (accepted)

Keep existing96 CLIENT/99 SERVER IDs, byte tags, compression/bounds/policy/audience/thread/reset
logic and codec unchanged unless separately escalated. Admission **does change device port record
content**: NORA1 master; SatelliteTR1 master+1 slave. Freeze category order and simple class names.
Do not claim that an unchanged discriminator means the logical snapshot contract is unchanged.

Current old NORA/SatelliteTR have null containers: sender omits their records and receiver skips
unknown/null-container records. Thus a blanket assertion of an already proved mixed-version parser
crash would be wrong. Nevertheless, record shape is local-class-dependent and Block/Tile registration
also changes; compatibility for arbitrary old/new mixtures is unproven. Recommended first release
supports **matching NORA-enabled client/server builds only**, does not promise mixed-build operation
or automatic original-world import, and does not covertly add a version field/handshake/security change.
This is a declared support boundary, not a claim existing version checks enforce exact build identity.

Tests must show new-build connected/disconnected/removed/rejoin snapshots and master-before-slave
ordering, preserved old C&D layouts, safe null/unknown-container skip cases, client reset/accumulator
cleanup and no server-policy regression. If strict mismatched-build rejection/version negotiation
is needed, it is a separate protocol/security decision; stop instead of modifying it implicitly.

## Alternatives

- Renderer-only NORA: reject; original Tile owns ports/lifecycle and must produce an actual peer datum.
- Invent satellite packets/GUI/range: reject; not established by original evidence.
- Restore complete ACTS/LSD together: defer; separate large owners are unnecessary for normal-route
  getter, and incomplete UI must not be exposed as working functionality.
- Same-build-only structural result above: recommend as smallest complete original device slice.
- Require broad backwards-compatible/version-negotiated protocol first: valid user alternative,
  but larger scope and additional accepted ADR required before implementation.

## Compatibility, rollback and acceptance

Canonical names/IDs are permanent. Existing worlds with no NORA load normally; newly placed/stored
NORA must be removed before downgrade to builds lacking registration. Original AegisSystemMod
namespace worlds are not automatically converted. Cable peers are reconstructed, not custom-persisted.
No current registry name/Packet ID/NBT meaning or accepted SPY/radar/item fix is changed.

After USER accepts the exact outcome and support boundary, primary freezes concrete lifecycle
ordering and exact source/test ownership, creates independent implementation worktree, then distinct
QA. Required: original mapping/source/bytecode, JDK8 focused/full, packaged common-side, real physical
connected/disconnected/replace/rejoin chain, snapshots, save/drop/facing/icons/models/F3T and cleanup.
Getter/unit fixture alone is not a live-world result; explicit NOT RUN limits remain if unmeasured.

## Evidence / unresolved authority

ARCH-048 records original constructor/peer callback/default-mask/port membership, NormalNetworkData
and LSD accessor bytecode, original registration and assets. Primary separately read original getter
source/JAR plus current PortsContainer/CableStateCodec/TileUYK44/CD, confirming category order and
old null-container skip behavior. Source/JAR checks are evidence only, not this proposal's acceptance.
USER `接受` on2026-10-06 accepts the presented normal-route presence-only outcome and exact
registry/readonly API/dependency/lifecycle/port-record/matching-build support boundary. This is
architecture admission, not NORA product/game acceptance. Material repair has a separate scope.
ARCH052's acceptance addendum freezes concrete lifecycle ordering and ENG053 source/test ownership;
only that implementation followed by independent QA054 is unblocked. Other Tier C gates remain.
