# ADR-012 — Original UYK radar relay and selector restoration

- **Status:** Accepted — USER `确认`2026-10-07 after explicit Gray relay/old White rewiring/direct Power removal handoff
- **Date:**2026-10-07
- **Owners:** User / primary Architecture
- **Affected work:** ARCH072/073/074; reserved ENG075 and independent QA076

## Context

USER requests original device/Cable communication and UYK43/UYK44 GUI/selected state before
CIWS. Source/JDK8 audit finds two differences that cannot be silently changed: original
SurfaceRadar→C&D master searches Gray with Gray+White Tile capability, but currently accepted
source64ccc40 searches White with White-only Tile info; current simplified UYK43 GUI also adds
a direct Power button absent from original. Prior user acceptance of those candidates is retained.
Original radio constructors default to deselectable via mask6; clicking selected mode again requests
None. Current selectors lack this and selected highlight. Original roots400×220/grids/SPY BitSet
are reconstructable, but full CD/LINK/ACTS child data and all weapon services are not.

## Decision

1. Restore **only SurfaceRadar mode** to original Gray cdPort and Gray+White Tile signal info in
   its one existing source file. Preserve White radar→bridge, Gray SPY/CD/ADS/UYQ links and Black
   dual signal. No block-wide all-mode change, permissive dual master, new port slots or wire records.
2. Existing White-only bridge→C&D wiring is no longer supported by this original-faithful build.
   User manually changes that segment to Gray/Black. No automatic saved Cable edits/remaps/copy/
   deletion or migration key; no claim that unchanged NBT means unchanged communication behavior.
3. Restore original 400×220 black selector layouts, original8/12 buttons/widgets/pushed palette,
   initial/installed-mode refresh and selected click-again→None using existing73/74 messages.
   Use current guarded server containers/GUI IDs9/10. Do not copy original UYK44 client mutation;
   reconcile from installed state, no send from programmatic refresh. No new request/nonce or
   security policy/packet schema. Invalid/replaced Tiles cannot become fake operational statuses.
4. Source-exact GUI: remove current non-original generic direct Power button. USER confirms removal;
   power control remains through accepted seated UYQ21 ADS→C&D loaded-target route. No retained
   direct-power compatibility exception or new shortcut is admitted.
5. First child is the original SPY metadata BitSet line from client-loaded live peer snapshot,
   not numeric count/authoritative server inventory or a new common API. Original CD/LINK/ACTS
   children and Toast/PPI/weapon actions remain deferred with truthful restoration-scope notice.
   Keep existing enum choices/ordinals; mode selection is not a promise of missing business.

No new mode business, registry/entity, NBT/key meaning, lifecycle owner/thread, public domain API,
packet ID/side/bytes/security policy or shared Cable algorithm changes. If verification finds a
server74 ordering/lifecycle or state-freshness defect, stop for its own bounded contract; do not
smuggle that fix into GUI source. Other accepted safety/seat/reconnect/rotation/icon fixes stay.

## Alternatives

- Retain White relay as a clearly documented rewrite compatibility exception: avoids old wiring
  break but is not original signal behavior. USER must select this if desired.
- Accept both Gray and White masters: rejected as unsupported original behavior and new topology/
  port/codec policy. Do not solve saved-world compatibility with an invented fallback.
- Retain direct Power button separately: possible only as named UI exception, not original GUI.
- Port every original mode/page/port at once: rejected; many current endpoints/status APIs absent,
  and new finite records/client authority would violate accepted scoped contracts.

## Consequences / verification

Original physical/logical signal and selector semantics restored in a small reviewable slice;
old White inter-terminal wiring and direct Power convenience change. Documentation must give
the new connection matrix, visible supported scope and preserved historical evidence.
Future source/test paths and exact JDK8 focused/full commands are frozen by ARCH074 before
dispatch. Verify installed physical graph/C&D actual radar and authorized Power consumer, not
arms alone; mode→None cleanup, reconnect/NBT, 96 record shape/order/clear, selected/rejected/
replaced refresh and BitSet faces; independent QA then authorized manual GUI/world/icon/rotation.
No implementation/build/game result exists for this proposal; coverage stays33/50/35.

## Compatibility, rollout and rollback

Matching new client/server builds only; unchanged packet bytes do not prove mixed-build topology
interpretation compatible. Preserve current version/negotiation boundary; no new handshake here.
Registry/enum/NBT/Cable metadata unchanged, no migration performed by the agent. Existing saved
White Cable remains White and may disconnect only the corrected relay segment; Gray/Black replacement
is the user's action. Rollback source restores prior White/White-only behavior and simplified GUI,
but new Gray-only relay wiring may then require manual rewire. Keep worlds under user control.
Preserve base-owned registration/reset/connect/business and accepted device-local one-shot cleanup;
no bulk Cable refactor or protected resource changes. No remote push without separate user request.

This decision would supersede **only** the White SurfaceRadar relay behavior preserved/verified in
ADR011's current source and fixtures; it does not reopen its seat/Power/security/NBT/GUI-ID limits
or rewrite old PASS outcomes. ADR002/003/005/006/007/009 remain in force.

## Evidence

- `docs/reports/architecture/WP-M2-ARCH-072-uyk-gui-source-contract.md`
- `docs/reports/architecture/WP-M2-ARCH-073-uyk-cable-communication-audit.md`
- `docs/reports/architecture/WP-M2-ARCH-074-uyk-restoration-ruling.md`
- Original archive `decompile_clean/asm/gui/{UYK43GUI,UYK44GUI}.kt`, radio/nested sources and
  matching `reading_material`; original constructor callback/default-mask JDK8 bytecode.
- Original SurfaceRadar constructor: Gray offset29; original TileUYK44.info→BlockUYK44 Gray+White.
  Current `machineI/uyk44/TileUYK44SurfaceRadar.kt` contains White master/White-only info.
- Original SPY child/getSpy1DAng is metadata BitSet (JDK8 lambda bootstrap/getter/helper verified),
  original SurfaceRadarBase White at18, SPY array Gray at23. No behavior inferred from labels alone.

General USER `继续` admitted investigation; subsequent USER `确认`2026-10-07 accepts the explicit
Gray/Gray+White relay, manual old White wiring consequence and direct Power removal after named
handoff. ARCH074 now freezes ENG075 implementation followed by independent QA076. Architecture
acceptance is not new build/product/game acceptance or remote push authorization.
