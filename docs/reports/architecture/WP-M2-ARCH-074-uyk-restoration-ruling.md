# WP-M2-ARCH-074 — Original UYK communication and GUI restoration ruling

- **Date:**2026-10-07
- **Status:** COMPLETE architecture — USER `确认`2026-10-07 accepts ADR012, frozen ENG075 follows
- **Owner:** primary Architecture/integration; source writer receives ENG075 contract only
- **Inputs:** ARCH072 GUI/source report and ARCH073 communication/source report, reviewed in full;
  main787d1a6/source64ccc40, accepted ADR002/003/005/006/007/009/011, startup/local/spec rules.

USER requests original Cable/device communication, UYK43/UYK44 GUI and selected state, then
`继续`. This admits the evidence-first restoration investigation, not silent replacement of a
previously accepted communication contract. This package is not a claim of complete UYK business.

## Findings accepted as evidence

1. Original9 UYK43/13 UYK44 modes including None are accounted by name. Current enums/mode
   ordinals and corresponding incomplete downstream behavior must not be silently renamed.
2. Original roots400×220, black; UYK43 eight60×20 modes at(20,10+25n), child200×160 at(170,30).
   UYK44 twelve60×20 modes at x20/90/160 and y10/40/70/100. No independent None button.
3. Both original radio constructors use mask6. JDK8 default-mask and callback bytecode proves
   selected-mode click-again unpushes and requests None. Programmatic refresh emits no request.
   Current simplified GUI has no mode highlight/reconciliation or None cancellation.
4. Original SPY child prints a metadata-indexed BitSet, not a count. Duplicate facing metadata
   collapses; current loaded connectedRadars can supply the GUI projection without domain API.
   C&D's original SPY status is also a BitSet, but its SPG/USC42/VLS/GunFCS/status getter set is
   absent or incomplete in current runtime; full status panel is not a zero-dependency drawing job.
5. Original UYK44 pre-mutates the client Tile before sending mode. Do not copy that behavior:
   ADR002 requires installed confirmed state, current authenticated window/guards/main-thread flow.
   Preserve72 mode-read,73/74 mode-set,69/71 power and96/99 topology bytes/sides/policies.
6. Primary independently checked original SurfaceRadar constructor: Gray at bytecode29 and
   MasterPort arguments45–57. Current SurfaceRadar.cdPort is White and info White-only. Original
   TileUYK44.info derives BlockUYK44 Gray+White. Restore both surfaces together or do neither.
7. Radar→UYK44 SurfaceRadar is White (original radar constructor18); bridge→C&D original Gray;
   SPY→UYK43 SPY and SPY→C&D are Gray; C&D→ADS→UYQ21 are Gray. Black carries both signals.
   Old White-only bridge→C&D layouts would lose that logical link under Gray restoration; this is
   an evidence-backed consequence to test, not an observed saved-world failure this turn.
8. Current direct SPY-terminal Power button is not in original UYK43GUI. Removing it changes an
   accepted player interaction, even though the ADR011 seated UYQ21 Power route is now available.

Primary corrected ARCH072's initial mistaken mode-read ID71 to72; author revised before freeze.
Primary also corrected its initial count interpretation to BitSet; author verified the original
lambda metadata bootstrap/bit-setting helper. Final reports retain correct semantics. References
are evidence, never permission to weaken accepted guards or to fabricate missing status/controls.

## Accepted named product decision — ADR012

- Restore original Gray SurfaceRadar→C&D and SurfaceRadar Tile Gray+White capability, confined to
  that existing mode. Keep radar→bridge White. Existing White-only inter-terminal Cable needs the
  user's manual replacement with Gray or Black; no automatic world edit/migration/dual-color master.
- Restore source-shaped original selectors and remove the non-original generic direct Power
  button. Power remains in accepted seated ADS→C&D UYQ21 route. If user wants the old button,
  record an explicit compatibility exception instead; do not describe it as original GUI fidelity.
- Retain current enum choices only as existing selectors, with truthful restoration-scope notice;
  no new downstream service/control or hidden enum/ordinal changes. LINK/ACTS/CD business pages
  are later evidence-led slices, not working forms in this first delivery.

USER `确认`2026-10-07 accepts the first two decisions: Gray restoration/manual old White rewiring
and direct Power removal. Frozen ENG075 is the only new source admission. ADR011 historical White
fixture/user acceptance stays true; do not rewrite it as Gray verification. No game/EULA/push.

## First implementation scope (ENG075 frozen contract)

Exact writer allowlist is now frozen in `WP-M2-ENG-075-contract.md`; production paths:

- `src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt`: original roots/grid/widgets, installed
  mode highlight, selected click None, update/replace/invalid lifecycle-safe presentation, original
  SPY BitSet line. Preserve server containers/current router class names and IDs. No cached client
  Tile mutation, no C2S callback from refresh, no connection/data authority in GUI.
- `src/main/kotlin/mil/usn/asm/gui/UYKModeSelectionState.kt`: internal bounded GUI-local pure
  layout/radio/BitSet adapter only, if needed for meaningful tests; source/method mapping mandatory.
- `src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44SurfaceRadar.kt`: only Gray cdPort plus
  original Gray+White signal info. Do not broaden all UYK44 modes or change geometry calculation.

Proposed test paths (freeze after final choice/source review): new
`src/test/kotlin/mil/usn/asm/gui/UYKModeSelectionGuiTest.kt`;
existing `cable/CableCommunicationIntegrationTest.kt`, `cable/CableGeometryTest.kt`,
`cable/serializer/CableStateCodecTest.kt`, `machineI/uyk43/UYK43Test.kt`,
`machineI/uyk43/NormalPowerGraphTest.kt`, `machineI/uyk43/UYK43ModeLifecycleTest.kt`,
`machineI/uyk44/UYK44Test.kt`, `network/UYQ21PowerSecurityTest.kt` under `src/test/kotlin/mil/usn/asm`.
Do not update an expectation merely to make a new source pass: explicit Gray/White divergence,
old evidence, actual installed typed graph and business assertions must identify the decision.
Any additional production path is an architecture return, not an implicit scope extension.

## Verification and ownership gates

Implementation serial in clean codex worktree, then distinct Sol/high QA076 freezes source and
writes only its report. Root owns all shared docs/decisions/integration. No historical peer tasks.
Do not build dirty main or use JDK25. Future exact focused command:

```text
JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
PATH=<JAVA_HOME>/bin:<existing PATH>
./gradlew test --tests '*UYKModeSelectionGuiTest' --tests '*UYK43Test' --tests '*UYK44Test' --tests '*UYK43ModeLifecycleTest' --tests '*CableCommunicationIntegrationTest' --tests '*CableGeometryTest' --tests '*CableStateCodecTest' --tests '*NormalPowerGraphTest' --tests '*UYQ21PowerSecurityTest' --tests '*NetworkSecurityTest' --no-daemon
./gradlew clean test assemble --no-daemon
```

Require exact XML/test totals/exits/tasks/source/JAR/assets/package/common-side and diff checks.
New tests cover original8/12 coordinates/palette/None/deduped BitSet, installed confirmation/
rejection/replacement/refresh-no-send; Gray accepted and White-only rejected relay, White sensor,
Black continuity, wrong kind/class/slot, both-side old peer cleanup, mode→None, cut/rejoin/NBT,
96 finite shapes/order/clear and actual C&D antenna/power/authorized-target use. Synthetic graph
results do not prove native GUI or actual world scheduling.

Later separately authorized game matrix: four facings/two consoles, initial/reopen/confirmed mode
highlight/click-again None, correct cable colors and real sensor/control outcome, disconnect/
replacement/save-rejoin, scoped known statuses, 2D icons/F3T/OPS28/SPS49 smoothness. Multiplayer/
late arrival/dedicated/performance need actual separate evidence. Never label all22 business modes
functional from this slice. CD status unknown is not false/OFF. No invented duplicate Power control.

## Deferred next slices

Exact CD status: original getter/NormalNetworkData semantics, client loaded/unknown/freshness and
existing100→76 status request/reply. That transport exists, but no current receipt identity/status
freshness marker distinguishes defaultfalse from a confirmed reply; do not promise status accuracy
without scoped evidence and authority review. LINK needs real USC42/Link11 state plus authorized
actions; ACTS needs WCS peer/data; weapon bridges need actual endpoints and their owner runtime.
Do not enable original finite missing ports silently: Packet96 record content would also change.

## Current evidence / safety

OriginalASM.jar SHA25666f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8,
primary/agents JDK8 javap source/mask/constructor checks exit0. Primary22-row reconciliation,
source-path/protected-hash and documentation whitespace checks passed at evidence integration.
No new tests/build/game; inherited independent281/source64ccc40 remains baseline,
accepted33/50/35 unchanged. User staged cfg deletion/sounds/mcmod hashes and archive preserved;
no commit containing resources, EULA/world manipulation/remote push or new source writer.
