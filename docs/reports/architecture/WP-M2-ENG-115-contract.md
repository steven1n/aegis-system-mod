# WP-M2-ENG-115 — Frozen KI022 initialization and deferred refresh contract

- **Status:** READY after USER2026-10-10「批准」ADR020 supplement.
- **Owner role / model:** one scoped Implementation author GPT-6 Sol/high, separate worktree;
  primary owns contract/ledgers/integration. Distinct QA116 follows frozen candidate.
- **Subsystem / objective:** restore UYK43 ADS/CD client initialization and latest server connection
  delivery after rejoin, without changing saved state or weakening GUI/Power authority.
- **Dependencies:** ARCH114/ARCH114-R2 evidence, accepted ADR020 original+supplement.

## READ FIRST

Root rules/architecture/roadmap/board/build/issues; local network rules and networking/Forge specs;
ADR002/003/011/012/016/017/020; ARCH114 and ARCH114-R2 full reports. Read-only archive original
`decompile_clean/asm/machineI/uyk43/TileUYK43.kt` first update/mode/NBT, `UYKModeSetMessage` and
`RUYKMode`; `cable/serializer/ConnectionHandlerServer.kt` request set/cache/update/flush,
`ConnectionHandlerClient.kt` current typed record apply and `MasterPort.$$setData` eager resolution;
`network/tileSync/RequestCableConnectionDataMessage.kt`, `TickEventManager.kt` and `CustomTileEntity`.
Use original ASM.jar/Forge1614 bytecode for uncertain control flow; do not change archive inputs.

## Exact file ownership — sole implementation author

Production, under `src/main/kotlin/mil/usn/asm/`:

1. `machineI/uyk43/TileUYK43.kt` — mode-only S35, installed client one-shot99; original72 path stays.
2. NEW `machineI/uyk43/UYK43ClientSync.kt` — internal client-only S35 validation/thread/World seam.
3. `network/tileSync/UYKModeSetMessage.kt` — client queued World/live-installed qualification only;
   preserve server path, custom payload and existing admitted ACTS behavior. No changed enum decode.
4. `network/tileSync/CableConnectionDataPacketMessage.kt` — capture client receipt World/queue qualification;
   no framing/size/side changes.
5. `network/tileSync/RequestCableConnectionDataMessage.kt` — capture authenticated player+World,
   queue only captured-current receipt into the deferred99 owner, not direct pre-rebuild reply.
6. `cable/serializer/CableConnectionSync.kt` — existing server owner: bounded pending99 and
   existing post-update flush, qualified current snapshot; client World-qualified apply/reset.
7. NEW `cable/serializer/CableSnapshotRequests.kt` — optional internal bounded state helper owned
   by the existing server sync object, not a new global service/phase/thread/event subscription.
8. `AegisSystemMod.kt` — only pending/server cache cleanup call in existing serverStopped handler.

Tests, under `src/test/kotlin/mil/usn/asm/`:

9. NEW `machineI/uyk43/UYK43RejoinInitializationTest.kt`.
10. NEW `cable/serializer/CableSnapshotRequestsTest.kt`.
11. NEW `network/CableSnapshotReceiptTest.kt`.
12. `diagnostics/KI022RejoinDiagnosticTest.kt` — update null-description assertion to newly admitted
    mode-only description; preserve old mechanism/history and do not label direct codec failure acceptance.

13. NEW `docs/reports/engineering/WP-M2-ENG-115-ads-rejoin-repair.md` — original map/adaptations/results.

New helpers/test seams must be internal/private and keep their current side/module owner. No public
domain API changes. If another path is required, stop for primary contract amendment before writing.

## Implementation ordering and bounds

- `getDescriptionPacket`: S35 action0 at current tile coordinates with ONLY Int `mode`; no whole
  NBT/power/CD business export. Existing saved keys/id and ordinal meaning unchanged.
- S35 reception: require correct typed key/valid ordinal/action/coordinates, current remote World,
  loaded BlockUYK43, non-invalid exact installed source; copy packet input before queued apply.
  Run on existing client thread handoff, recheck World/identity before replacement. Use current mode
  installation path; no network/world mutation from constructor/readNBT and no forced peer loading.
- One existing99 per successfully installed/initialized client UYK43 instance. Same-mode redundant
  packets cannot issue repeated requests; replacement/legacy init gets its one request only when live.
  Internal test hooks may replace transport, not production initialization/security decisions.
- Custom73 client applies sequentially on owning thread against the live installed tile after World
  qualification. Do not accidentally drop a valid later mode merely because an earlier queued mode
  replaced the tile; wire has no instance nonce. S35 itself is source-instance-bound. No claim of
  stronger late-arrival/nonce/current-generation protection than unchanged framing can establish.
- Packet96 callback captures its World before queueing and cannot feed an old World's fragments into
  a new World accumulator. Resolve only loaded live exact Tiles/ports; no old decoded graph replay.
- Packet99 has no Tile target. Authenticate with server context, capture receipt player/World,
  validate current connected player at queued admission and every flush. Bound pending state to
  at most one refresh per live player/captured World; repeat requests coalesce with no per-packet list.
- Do not call the40tick rate helper during drain and then discard rejected request. Keep it pending
  and use the UNCHANGED `ServerPacketRateLimits.allowCableSnapshot` at the existing post-update
  `flushRequests` boundary; when permitted send current post-rebuild cached snapshot then retire slot.
  No delayed client timer, retry loop, new wire field or reduced interval. Keep original existing
  unsolicited graph/watch snapshots outside this99 rate assertion; do not broaden their audience.
- Pending requests cannot retain disconnected/dimension-changed players or unloaded worlds. Cleanup
  via existing END flush live checks, existing worldUnload callback and existing serverStopped call;
  clear every owned pending/cache reference on stop. No event-bus/tick phase redesign.
- Keep server snapshot encoding/global legacy format/content and codec algorithms unchanged. This
  does not newly qualify cross-dimension graph payloads or mixed-build behavior.

## DO NOT CHANGE

Packet IDs/registration/directions/custom bodies/codec bounds, ordinary72 eight-block read,
rate interval/policy manifest, generic public APIs/dependency directions, NBT/save/registry/enum,
server Cable reset→connect→business/phase/thread, UYK44/Link11/CIWS/other weapons, GUI/seat/Power
admission/Unknown, models/resources/icons/rotation, archive, user cfg/mcmod/sounds, saves/EULA,
remote state, resets or historical trees. No game/server launch, save copy/rewire or push.

## ACCEPTANCE CRITERIA / VERIFY

1. Mode-only S35 covers all valid UYK43 ordinals; missing/wrongtype/invalid/action/coords/retired/
   wrongWorld/changed Block rejected, same-mode idempotence, legacy base subtype restoration.
2. Before-fix sequence RED established from ARCH114/114-R2; new pipeline proves early96-before-mode
   and reverse order converge to exact client ADS/CD/UYQ route, including out-of72-radius watcher.
   Use matching coordinates, independently asserted server route and real production helpers.
3. Initial99 admitted at0, mode-init99 during1..39 retained; unchanged helper permits40, only latest
   post-rebuild graph sent, repeated requests remain one pending. Test actual encoded reply/apply,
   not only a publication marker; verify intentional None/disconnect/reconnect doesn't replay old graph.
4. Old queued World/retired S35 identities reject; incomplete96 clears on unload. Pending live-player/
   World change/disconnect/unload/server-stop cleanup and slot/cardinality/rate regressions pass.
5. Existing wire/gzip/typed port/schema/security/GUI/session/receipt tests and common-side loading
   unaffected. All internal fixture shortcuts identified separately from native evidence.

JDK8 only (`.../azul-1.8.0_502/Contents/Home`). Focused command:

```sh
./gradlew test --tests mil.usn.asm.machineI.uyk43.UYK43RejoinInitializationTest --tests mil.usn.asm.cable.serializer.CableSnapshotRequestsTest --tests mil.usn.asm.network.CableSnapshotReceiptTest --tests mil.usn.asm.diagnostics.KI022RejoinDiagnosticTest --tests mil.usn.asm.diagnostics.KI022SnapshotRequestCooldownTest --tests mil.usn.asm.cable.serializer.CableStateCodecTest --tests mil.usn.asm.machineI.uyk43.UYK43ModeLifecycleTest --tests mil.usn.asm.machineI.uyq21.UYQ21RuntimeTest --tests mil.usn.asm.network.UYQ21PowerSecurityTest --no-daemon
./gradlew clean test assemble --no-daemon
```

Preserve focused logs/XML before clean; count final XML, record exit/tasks/JDK/JAR hashes and scoped
diffcheck. Author self-check is not independent QA. Do not claim native rejoin/GUI/Netty/S35/Anvil,
dedicated server or performance from logical Worlds, injected transport or classloader fixtures.

## REPORT / QA116

Source SHA/owned paths/exact original method-document map/necessary approved adaptations, criterion
matrix, actual logs/XML/counts/exits/package hashes, failed-test history/limits. Commit only owned
paths; primary reviews and integrates after distinct QA116 fresh clean frozen-source verification.
Manual acceptance later: both restart paths, ADS display, mount/second interaction GUI with no UYQ
replacement, downstream state/Power, distant terminal, None/disconnect/reconnect and another save.
