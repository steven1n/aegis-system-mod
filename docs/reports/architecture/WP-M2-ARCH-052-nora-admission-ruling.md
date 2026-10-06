# WP-M2-ARCH-052 — NORA normal-route admission proposal

## Disposition — BLOCKED USER, 2026-10-06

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
