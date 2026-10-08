# ADR-013 — C&D local radar observation view with explicit unknown state

2026-10-08 limited supersession: USER `继续` after named ADR014 handoff accepts only the
NORMAL CD powered-SPY loaded-projection addition with qualified69 receipt/reset/one-nearby71.
ADR014 supersedes this document's exclusion of that one row, not other status/business, radar
100/76 semantics, serverpolicy/wire/NBT/lifecycle or last-received/correlation limits. Original
radar-only admission and verification remain historical evidence, not rewritten as SPY results.

- **Status:** Accepted — USER `同意 继续`2026-10-07 after named radar-only/Unknown/LastObserved handoff
- **Date:**2026-10-07
- **Owners:** User / primary Architecture
- **Affected work:** ARCH078 evidence/ARCH079 synthesis; reserved ENG080/independent QA081

## Context and evidence

USER accepts QA077 selectors/Gray relay then asks continuation. Original CDElement has six lines:
SPG count, powered-SPY metadata BitSet, USC42 enabled/presence, VLS warning, Radar warning and
GunFCS warning. ARCH078 maps exact source/getter/consumer/bytecode. Current source lacks accepted
SPG/USC42/VLS/naval-gun routes. Existing CD100→76 read/reply supplies a real local radar Boolean,
but `_radarEnabledCli` startsfalse and has no receipt marker. Current mode container subscribes
otherdata, not this status; send-on-change does not guarantee an initialfalse response.

Original CD SPY data differs from the accepted SPY-mode child: NormalNetworkData.getSpy1DAng
returns empty if terminal missing/unpowered, otherwise metadata BitSet. Current terminal power
defaultsfalse and69/71 has no receipt marker; far initial71 may be denied. A loaded graph alone
cannot turn that false into confirmedOFF or a confirmed emptyCDset. Do not reuse the unpowered-
agnostic SPY-mode display as an allegedly original CD row. That needs a later qualified power path.

Original Radar warning reads context-dependent `getRadarEnabled`; current100/76 reads the
accepted `getThisRadarEnabled()` local connected Surface/SPY power consumer. Original ACTS/
Link11 aggregate semantics are not claimed equivalent. This proposal explicitly admits only a
local loaded-source observation, not full original network/operating/weapon status parity.

## Decision

1. Admit **radar-only read-only C&D child**, original200×160 at(170,30). Keep original
   `Please Connect Radar by Cable!!` warning at child(0,60), color16734810, gated by a received
   local observationfalse. A receivedtrue hides it. Clarify this is the original powered-radar
   warning predicate over the supported local source, not a physical Cable-arm detector.
2. Add private/module-internal **Unknown / LastObserved(value, appliedClientTick)** state on the
   exact live TileUYK43_CD. DefaultUnknown; no marker or nullablevalue normalized into false/OFF.
   Unknown gets neutral pending/unavailable text, no red warning. LastObserved includes an explicit
   local/last-received limitation and reception-age wording, not current/fresh/session-correlated.
3. Initiate one existing100 read per exact CD child entry/open/newinstalledCD; no poller/timer or
   unbounded retry. Existing server read guard/range/audience and getThisRadarEnabled unchanged.
   Missing/denied response remainsUnknown. Existing change-driven76 observations may update cache.
4. Packet76 records observation only on the owning client thread for valid loaded NORMAL current
   CD. Capture only the safe receipt-world reference before queueing; resolve/capture the loaded
   Tile on the client thread and recheck installed identity before apply. Reject cross-world and
   post-capture replacement using existing context conventions; no off-thread/lazy Tile lookup.
   Preserve legacy Boolean/updateLI/markDirty effects
   for valid applies, current bytes/IDs/side/audience. No packet/window/generation nonce added.
5. Tile-owned primitive observation is transient, excluded from NBT. Clear with constructor/
   readFromNBT/replacement/invalidate/chunk-unload as appropriate; delegate unchanged parent hooks.
   No extra Cable registration, new tick/event owner, world subscription, global map or strong
   world-reference cache. GUI re-resolves current Tile/actor/world rather than retaining olddata.
6. Explicit **partial-presentation exception**: leave SPG/USC42/VLS/GunFCS and CD powered-SPY row
   unavailable/not restored, never fake0/false/disconnected. Keep accepted SPY-mode child and
   selectors intact. No LINK/ACTS/PPI/launch/operating controls or unsupported endpoint enabling.
   This is local radar observation only, not completion of the six-line original C&D page.

Required new module-internal receipt access/queued client apply qualification/lifecycle reset and
partial UI are named adaptations requiring user acceptance before source. No public domain API,
registry/entity, enum, NBT/key meaning, packet discriminator/side/payload/security policy, server
authority or shared Cable algorithm change. Any additional source/phase/bounds change returns to
primary rather than hidden inside a status label.

## Correlation and freshness limitation (must remain visible)

100/76 lacks request ID, window nonce, server sample time and Tile generation. A packet first
received after reopen or same-coordinate replacement can still carry an older sample; identity
checks only reject world changes since receipt and Tile changes since its first safe client-thread
capture, not unknown prior sampling history or replacement before that first Tile lookup.
LastObserved means received/applied in this client context, not proved sampled for this open or
current generation. Age is client application age, not server sample/network transit age.
Old observation may remain across reopening only with last-received wording; replacement/unload
startsUnknown. Clock reversal or invalidcontext must not produce a misleading negative age/fresh label.

If USER requires a fresh response correlated to this particular open, stop: that requires a
separate status protocol/nonce decision and is not admitted by this packet-preserving option.
No broader read radius, automatic far-power backfill, private backend status guess or extra retries.

## Alternatives

- Full six-line page immediately: rejected; real SPG/USC/VLS/gun data and powered-SPY confirmation
  absent. Blank/defaultlocal collections are not recovered original business.
- Show `_radarEnabledCli=false` immediately: rejected; indistinguishable from neverreceived/stale.
- Fresh correlated new schema: stronger but separate user/API/wire/security admission, deferred.
- Direct reuse ENG075 SPY BitSet for CD: rejected; it omits original terminal-power gate.
- Global observer/status service or periodic polling: unnecessary ownership/performance expansion.
- Preserve current not-restored child: safe option if USER declines the explicit observation limit.

## Future scope / verification

Proposed source paths (not writer-authorized until accepted/frozen contract):
`gui/TileModeSelectionGui.kt`, optional GUI-local formatter in existing `gui/UYKModeSelectionState.kt`,
`machineI/uyk43/TileUYK43_CD.kt` and `network/tileSync/RadarEnabledMessage.kt` under
`src/main/kotlin/mil/usn/asm`. Server100/registration/guards/packetpolicy/codec/commonlife/ports/
endpoints/fonts/resources read-only. Exact next contract names tests before ENG080 dispatch.

Tests require initialUnknown, receivedtrue/false, missing response, source warning condition/local
consumer, same-world loadedidentity, queued context/Tile change, clock/reopen/sample limitation,
modeChild entry100 once, no poll/refresh send, transientNBT/reset and no phase/registration change.
Original warning source mapping verified; failedGun predicate interpretation was corrected by
bytecode153–182: any(!isConectedGunFCS()), emptyfalse; no gun behavior admitted here.

JDK8 focused tests then clean test assemble, XML/tasks/JAR/source/package/scope checks; distinct
QA after freeze and separately authorized GUI/world/user handoff. Prior289-test/user acceptance
retained; newbuild/game results NOT RUN.33/50/35 unchanged; no remote push or world edits.

## Evidence references

- `docs/reports/architecture/WP-M2-ARCH-078-cd-status-source-contract.md`
- `docs/reports/architecture/WP-M2-ARCH-079-cd-observation-ruling.md`
- Archive UYK43GUI.CDElement/two lambda sources and matched notes, exact originalASM.jar SHA256
  66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8.
- Original NormalNetworkData.getSpy1DAng JDK8 bytecode28–60 proves power gate; CDElement
  radar negation57–70; gun predicate153–182 and calleegetTileFCSBase0–14 independently checked.
- Current RequestRadarEnabledMessage100/RadarEnabledMessage76/TileUYK43_CD getThisRadarEnabled,
  onUpdate fielddefaults/send-on-change and TileModeContainer subscription paths, source92ceec9.

USER `同意 继续`2026-10-07 accepts the named local radar-only/Unknown/last-received limited view.
ENG080 frozen source contract follows, then distinct QA081. Client-thread capture clarification
preserves ADR002: World.getTileEntity can lazily create a Tile, so never use it on Netty for a false
pre-queue identity promise. No new wire/generation/nonce guarantee, product/game acceptance or push.
