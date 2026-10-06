# WP-M2-ARCH-052 — NORA normal-route admission proposal

## Initial disposition — BLOCKED USER, 2026-10-06

Primary reviewed complete ARCH048 report and original getter/JAR evidence, current ports,
CableStateCodec, C&D, UYK44 and installed lifecycle ownership. ADR009 is Proposed, not Accepted.
Evidence permits a small original normal-route peer/presence outcome; it does not permit satellite
data transmission, range, power controls, targets, a GUI or a renderer-only prop.

## Confirmed outcome and new authority

Original White NORA master reaches SatelliteTR.norPort, SatelliteTR Gray master reaches C&D's
existing satellite slave. Original NormalNetworkData getter returns that live NORA; enabled means
peer non-null, not the unused private TileNORA flag. Port default-mask membership and master-before-
slave categories are verified. Current null-container stubs omit/skip records; no blanket parser
crash for old/new builds is reproduced or claimed.

Proposed new canonical asm:NoraBlock/Tile_Nora, real ports, original placement/dirty/S35 lifecycle
adaptation and two explicit normal-only C&D readonly accessors require named acceptance. Snapshot
record content changes despite unchanged96/99 IDs/codec/security. Recommend matching NORA-enabled
client/server builds only; current version metadata does not prove strict mismatch enforcement.
No automatic original-namespace world import or missing satellite business is promised.

Root invariant remains one installed Cable registration/unregistration via current base lifecycle,
without duplicate child calls or common base redesign. Exact child dirty/callback ordering and
production/test ownership must be frozen after user acceptance and before Engineering dispatch.
This report neither chooses undocumented ordering inside production nor grants a new common API.

## Future verification, not current evidence

After named acceptance: separate clean implementation worktree, original source/method/document
mapping for every behavior, JDK8 focused/full and common-side packaging, then distinct QA. Cover
real physical White/Gray connection, disconnect/replacement/teardown/rejoin presence, ordered
snapshots/null-container skips/client reset, original save/drop/facing/icon/world model/F3T.
Getter fixture is not a live-world acceptance result; unobserved rows stay NOT RUN.

Current evidence is read-only source/bytecode/contract review and documentation checks, not a NORA
build/runtime PASS. Catalog remains28/46 logical entries/30 stacks. No NORA source, resources,
archive, accepted ADR007, game/EULA or remote state changed. User decision requested: accept the
normal-route presence-only outcome and full registry/API/lifecycle/snapshot/same-build boundary
in ADR009, or choose broader version negotiation under a separate architecture scope.

## Acceptance and frozen current-lifecycle adaptation — 2026-10-06

USER `接受` directly after named ADR009 handoff accepts its exact scope. Architecture admission
COMPLETE; ENG053 only is cleared, independent QA054 after source freeze. No product PASS inferred.

- NORA constructor declares eager White master callback to SatelliteTR.norPort and one current
  explicit PortsContainer. SatelliteTR eager slave and Gray master callback to CD.satellitePort
  enter one explicit container; allPorts remains master then slave. Common port machinery unchanged.
- Installed tryInitEntity owns sole Cable registration before child init; NORA child init marks both
  topology sides dirty via original setUpdate, no duplicate register. Empty inherited parent init
  need not be called. No canUpdate=false: installed updateEntity drives one-time init, no business tick.
- NORA invalidate captures nullable world side, then calls super.invalidate (sole unregister,
  current unregister marks dirty when removed, then vanilla invalid), then explicit side-selected
  dirty notification if world exists. This is necessary local adaptation of original unregister→
  unconditional dirty→parent invalid: no duplicate unregister; coalesced dirty flag's extra timing
  after vanilla invalid is explicitly documented, no immediate topology work or thread change.
- SatelliteTR child init marks world side dirty, then super.initEntity retains existing pending-mode
  replacement and mode request/reply. Sole registration/unregistration remain inherited. If parent
  replaces the instance during init, inherited invalidation removes the old instance; no child work
  may follow parent init and re-register an invalid Tile. No common UYK44/base edit admitted.
- Connection reset/reconciliation owns removal of stale peers; no new cache/manager/serializer or
  direct client search. Tests must exercise installed/removed identities, mode replacement and world
  removal/reset. Any failure requiring infrastructure edits returns to primary architecture first.
- C&D normalTileNora/normalNoraEnabled read only the normal installed port chain, without copying
  the dormant enabled flag, changing ACTS selection or caching a Tile. Names explicitly exclude a
  claim to represent selected all-mode IASMNetworkData. Existing CD port category/order unchanged.
- Append NoraBlock/Tile_Nora after BMDRBlock before hidden HitBox; existing relative order preserved.
  Existing assets only, original unit bounds/facing/schedule/S35 and accepted renderer/cache adapter.

Exact ENG053 production/test files and independent QA054 scope are in ACTIVE. Ordinary ItemBlock,
current simple class names and existing binding/preload phases preserved. Original enabled=true
retained private/dormant; no custom NBT key, toggle or satellite business. Same-build support only,
no secretly enforced version check. Real world/visual/network delivery remain future manual evidence.
