# WP-M2-ENG-080 — Frozen C&D local radar observation contract

- **Admission:** USER `同意 继续`2026-10-07 accepts ADR013 radar-only/Unknown/LastObserved scope.
- **Baseline:** main08458b4/source92ceec9, independent53suites289 and USER QA077 acceptance;
  dispatch base is the primary admission-document commit recorded at source worktree creation.
- **Owner:** scoped Luna/high Implementation; primary Architecture/review/docs/integration;
  separate Luna/high QA081 after source freeze. Serial, no historical peer tasks or child dispatch.
- **Worktree:** `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-080`, codex/wp-m2-eng-080.

## READ FIRST / exact source evidence

Read complete root startup/local GUI/network rules, GUI/network/Forge specs, accepted ADR002/003/
011/012/013, ARCH078/079 and previous ENG075/QA076/QA077. Archive AGENTS/MIGRATION then exact:

- `decompile_clean/asm/gui/UYK43GUI.kt` CDElement constructor/tick, both CD lambda files and
  matched `reading_material/gui/UYK43GUI.md`: child200×160 at(170,30), original Radar warning
  `Please Connect Radar by Cable!!` at(0,60), color16734810, visible on negated radar-enabled.
- `machineI/uyk43/TileUYK43_CD.kt`, `toolStruct/{IASMNetworkData,NormalNetworkData}.kt` and notes:
  original radar getter context versus current local getThisRadarEnabled; original CDSPY powered
  gate (don't directly reuse un-gated SPY-mode child) and unavailable SPG/USC/VLS/gun consumers.
- `network/tileSync/{RequestRadarEnabledMessage,RadarEnabledMessage}.kt` and matched notes,
  originalASM.jar/hash and JDK8 callbacks/body/default/side evidence in ARCH078. Current100 server
  guard/thread/requester reply,76 client Boolean apply/send-on-change field and container subscriptions.
- Existing font/widget/text mappings ARCH070/072/ENG075; original GuiElement/TextGuiElement/
  CommonVars/UnicodeFontRenderer. Use accepted read-only Unicode font and existing GUI geometry.

Original source defines business/display predicates; new nullable receipt representation is exactly
ADR013's necessary compatibility/safety glue. No invented endpoint, status/power business or new UI
actions. Suspicious decompiler semantics JDK8 javap; unresolved semantics escalate before edit.

## OBJECTIVE

One truthful C&D local radar observation child: Unknown before valid76 application, explicit last
received Boolean/client-application age after it, original warning only for observedfalse. Existing
server local getter remains authority; this is not full six-line original CD/network status.

## Exact write ownership (max4production/6tests)

Only these production paths (GUI helper optional):

1. `src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt`
2. `src/main/kotlin/mil/usn/asm/gui/UYKModeSelectionState.kt`
3. `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_CD.kt`
4. `src/main/kotlin/mil/usn/asm/network/tileSync/RadarEnabledMessage.kt`

Only these test paths:

1. `src/test/kotlin/mil/usn/asm/gui/UYKModeSelectionGuiTest.kt`
2. `src/test/kotlin/mil/usn/asm/gui/CDRadarObservationGuiTest.kt` (new)
3. `src/test/kotlin/mil/usn/asm/machineI/uyk43/CDRadarObservationStateTest.kt` (new)
4. `src/test/kotlin/mil/usn/asm/network/RadarEnabledMessageTest.kt` (new)
5. `src/test/kotlin/mil/usn/asm/network/NetworkSecurityTest.kt`
6. `src/test/kotlin/mil/usn/asm/machineI/uyk43/UYK43Test.kt`

Root owns all docs/shared ledgers/evidence report. Generated ignored build diagnostics allowed;
source-only local commit/freeze on assigned branch permitted after self verification. Extra paths
need root review, extra production/wire/API/phase/ownership edits stop before implementation.

## Required marker, apply and lifecycle semantics

- TileCD owns private/module-internal nullable immutable observation(value, appliedClientTick).
  DefaultUnknown, no global map/observer/worldref/token or new public domain interface. Reading
  raw `_radarEnabledCli=false` never substitutes for receivedfalse. Server constructors/world-null
  state safe; marker writes occur only on owning client thread/remote live NORMAL CD.
- Clear marker on constructor/readNBT/invalidate/chunk unload/replacement; delegate parent hooks
  unchanged. No extra Cable register/unregister/schedule/tick owner. Existing source NBT keys/
  enum/mode/S35 and authoritative fields remain unchanged; observation not serialized/restored.
- Packet76 body/framing/side unchanged: normal14bytes (13header+Boolean), ACTS maximum26 existing
  framing remains.100 body empty normal13/maximum25; server code/guard/readrange/audience untouched.
  Capture only safe receipt-world reference before queueing. ALL loadedTile/world tick lookup and
  mutation happens inside client-thread action. No Netty World.getTileEntity/getChunk/mutation.
- Resolve exact live loaded current CD, same receipt/currentworld and installed identity before
  marker/legacy Boolean/updateLI/markDirty apply. Deny invalid/missing/unloaded/wrong-family and
  world switch. Guard replacement since safe main-thread capture; do not falsely claim generation
  matching if replacement occurs before first lookup or packet first arrives after replacement.
- NORMAL-only observation; out-of-scope ACTS cannot acquire this marker. Preserve valid legacy
  Boolean effects where current existing behavior resolves an ACTS target; no ACTS data/GUI feature
  or accepted resolver expansion. If impossible without another source path, return to root.
- Late76 after close/reopen may update the same live Tile's LastObserved; packet has no request/
  window/generation/sampletime. Never call it fresh/correlated/current. Age is client application
  age, not server sample age; clock reversal/overflow/invalidcontext yields neutralUnknown safely.
  Reopen may retain old observation only with visible last-received/age/limits. New/unloaded/
  replaced Tile startsUnknown. No hidden expiration/freshness promise or periodic status polling.

## GUI / source-shaped partial child

- Only C&D radar child; keep original200×160 offset(170,30). Unknown gets neutral pending/unknown
  and no red warning. LastObservedfalse displays exact original warning at(0,60), color16734810;
  LastObservedtrue hides warning. Include short local/last-received wording and age/limitation
  that fits source panel using existing readonly Unicode font, not invented wrap/autoscale/framework.
- One existing100 request per exact CD child entry/open/installed-instance change, not every frame.
  Current sameworld/actor/liveTile guards retained. Leaving CD/reopen establishes a new UI entry;
  controlled one-shot tracker clears appropriately on view/close without global subscriber/cache.
  No packet from drawing/programmatic mode highlight refresh other than this explicit entry action.
- Preserve all accepted selectors/None/hover/labels/SPY-mode BitSet/Grayrelay/Powerroute behavior.
  CD powered-SPY row remains out; do not display zero/empty or restore it by copying SPY-mode line.
  SPG/USC42/VLS/gun/LINK/ACTS/PPI/weapon/operating controls explicitly unavailable/not restored.
- Current76 supplies accepted local getThisRadarEnabled result, not proof of original Link11/ACTS
  aggregate getter parity. Wording must say local supported radar observation, not full CD readiness
  or physical Cable connectivity. No client-side authoritative toggle or new power shortcut.

## DO NOT CHANGE / evidence gates

Everything outside allowlist: resources/archive/decompile_clean/buildcfg/docs/other code/public
domain APIs, server100/PacketHandler/security/codec/commonTile/Tick/Cable/registries/ports/font/
widgets/source geometry/rotation/accepted fixes. User cfg stageddeletion/sounds/mcmod and saved
world preserved. No game/EULA/worldcopy/edit/kill, merge/push, subagents or zero-warning claim.
QA diagnoses only, no source/test repair during QA scope. Missing source evidence or a needed new
surface returns to root, never guessed to make the GUI appear functional.

## ACCEPTANCE CRITERIA / VERIFY

1. Original warning/font/position/predicate mapping, exact local/Unknown/last-received UI limitation.
2. Initial/no-reply remainsUnknown; receivedtrue/false distinguish, falsewarning only after receipt;
   no fake0 or non-admitted CDSPY/business fields, no source changes outside boundary.
3. Concrete one100-per-entry/instance/reopen transition through GUI callback seam, no draw/poll
   spam; existing readguard/refusal untouched, marker not proof of correlated server reply.
4. Validclient apply preserves rawBoolean/updateLI/markDirty; loaded/currentworld/instance/side/
   malformed/trailing/ACTS/world-transition/replacement/queued-boundary negatives directly tested.
   Test actual production applier/callback seams, not an unused shadow helper/source regex alone.
5. Transient marker constructors/NBT/replacement/invalidate/chunk/unload/reset/clock safe; parent
   lifecycle/registration/phase/mode topology unchanged. Shared singletons/test worlds cleaned.
6. Existing289 tests remain covered, exact9focused patterns then fullclean assemble JDK8 exit0;
   XMLsuites/tests/fail/errors/skips, taskcounts/hash/source/scope/package/common-side/diff recorded.
7. Report separates fake installedWorld/closure/codec/source evidence from native GUI/window/GL/
   transport/Anvil persistence/dedicated/multiplayer/performance NOT RUN.33/50/35 stays unchanged.

```text
JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
PATH=<JAVA_HOME>/bin:<existing PATH>
./gradlew test --tests '*CDRadarObservationGuiTest' --tests '*CDRadarObservationStateTest' --tests '*RadarEnabledMessageTest' --tests '*UYKModeSelectionGuiTest' --tests '*UYK43Test' --tests '*UYK43ModeLifecycleTest' --tests '*NetworkSecurityTest' --tests '*CableStateCodecTest' --tests '*UYQ21PowerSecurityTest' --no-daemon
./gradlew clean test assemble --no-daemon
```

## REPORT / freeze

Messages only: summary/exactfiles/originalclass-method-note map/alladapters/commands/exits/XML/
tasks/JARhash/package/criteria/risks and finalclean sourceSHA/base/worktree. No doc edits or full
logs unless diagnosis needed. Freeze then stop for primary fullreview and independent QA081;
root integrates only after scoped automatic acceptance, later user runtime separately authorized.
