# WP-M2-ENG-083 — Frozen powered-SPY observation implementation contract

- **Status:** READY after USER `继续`2026-10-08 accepts named ADR014 handoff.
- **OWNER ROLE:** scoped Implementation, gpt-6-luna/high; primary owns evidence/docs/integration.
- **SUBSYSTEM:** NORMAL CD child→SPY terminal power receipt→loaded facing BitSet.
- **OBJECTIVE:** one source-faithful power-gated CD SPY row with truthful Unknown/local loaded limits.
- **Base:** admission docs commit descending from main09d40a8; source same as ef07d48 at admission.
- **SCOPE:** exactly the nine maximum Kotlin paths listed below; no docs write by source agent.

## READ FIRST

Read root AGENTS, ARCHITECTURE, ROADMAP, current ACTIVE/build/known-issue, BACKLOG/COMPLETED;
nearest GUI/network rules, GUI/network/forge-lifecycle specs and WORK_PACKAGE_TEMPLATE.
Accepted ADR002/003/011/012/013/014, full ARCH078/079/082, prior ENG080 source/independentQA081.
Archive AGENTS/MIGRATION and exact decompile_clean/studied-note/JAR mapping in ARCH082, especially
NormalNetworkData.spy1DAng, CD.getSpy1Dang/data selection, UYK43GUI.CDElement/lambda2,
SPY fourport/facing/power/init/NBT, Power69/RPower71 and KotlinUtil.bitSetFromIndices.
OriginalASM.jar hash66f2b772...30bd8; JDK8 bytecode for uncertain control flow, not names/assets.
All current candidate owners and tests must be read before edits. No field/subtype/lookup assumptions.

## Exact file ownership

Production paths under `src/main/kotlin/mil/usn/asm/`:

1. `gui/TileModeSelectionGui.kt`: CD-only original row/support annotations, one71 entry dispatch;
   accepted original radarwarning(170,90), modes/SPY-mode widget behavior stays unchanged.
2. `gui/UYKModeSelectionState.kt`: CD-private strict installed reciprocal peer projection and
   request tracker/formatter/seams, no public domain accessor or shared graph change. Keep existing
   ungated SPY-mode facing helper behavior unchanged.
3. `machineI/uyk43/TileUYK43_SPY1D.kt`: private/internal primitive PowerObservation(value,tick),
   record/clear/reset only; preserve power setter's existing radar propagation after clearing marker.
   Parent init/one71/NBT/key/runtime/registration/detection/physics unchanged.
4. `network/tileSync/PowerMessage.kt`: only69 client dispatch/normal loaded lookup/exact-SPY
   qualified apply/internal test seam. BOTH69 and71 classes live here; server69/71 and71 code
   unchanged, no byte/constructor/policy/audience/registration edit. Other valid loaded IPower/UYQ
   setter/dirty/block-update effects retained, ACTS legacy behavior with no NORMAL observation.

Test paths under `src/test/kotlin/mil/usn/asm/`:

5. new `gui/CDSpyObservationGuiTest.kt`.
6. new `machineI/uyk43/SPYPowerObservationStateTest.kt`.
7. new `network/SPYPowerObservationMessageTest.kt`.
8. CD-only regressions in existing `gui/CDRadarObservationGuiTest.kt`.
9. CD-specific coexistence/guard regressions in existing `gui/UYKModeSelectionGuiTest.kt`.

Existing test's broad substring PowerMessage check may also match RPowerMessage. If necessary
replace only that assertion with an equivalent exact Power69 import/constructor/action prohibition,
preserving tests that the non-original generic Power control stays absent. Do not weaken unrelated
selectors/SPY-mode fidelity tests. No test outside these five paths or production test-only API.

## Frozen behaviors / ACCEPTANCE CRITERIA

1. **Original mapping:** Connected SPY white at child(0,10)=screen-local170,40, BitSet indices not
   numericcount and original terminal-power gate. Every transplanted method maps to exact source/
   studied doc/JAR; new safety glue maps to ADR014. No independent UI enhancement/refactor.
2. **Unknown/empty/projection:** re-resolve valid NORMAL installed CD and SPY1 reciprocal accepted
   logical relation in the same remote world; missing/unloaded/replaced/wrongmode/disabled relation
   Unknown/unavailable, not{}. No qualifiedmarker/clockreverse/error remainsUnknown. Qualified
   false→{} by powergate regardless arraycount, labeled last-receivedOFF/age; true→nonempty
   qualifying loaded peer BitSet. Truewithnopeers or any retained peer invalid/unloaded/foreign/
   replaced/badmetadata/error→unavailable, notconfirmedempty. Null ports can conceal remote
   targets, so nonempty also says loadedlocalprojection/notservercomplete. Use live worldmetadata
   0..3, preserve KI008 and four-slot bounded iteration; no physical Cable search/force load.
3. **Actual69 apply:** capture safe nullable receipt-world only off-thread. On queued client thread
   NORMAL position uses loaded gate BEFORE initial Tile lookup, then exact SPY mode/live world/
   installedidentity recheck before setter. Apply existing power propagation/dirty/block-update
   once, then record primitive receipt on successful NORMAL SPY only. Failed context must not
   mutate/qualify; failed clock retains valid legacy power apply but markerUnknown. ACTS never
   records NORMAL marker. Other valid loaded power/UYQ paths retain behavior; test real production
   dispatch calls the seam, not a disconnected helper. Safe loaded shared lookup is ADR014
   necessary subtype-discovery glue; server guards/71/other device contracts untouched.
4. **Reset:** constructorUnknown; every direct power setter (even unchangedvalue) clears receipt,
   record occurs only AFTER successful packet setter. readNBT/invalidate/chunkunload/replacement
   clears, unchangedparenthooks delegated. Saved power unchanged, marker neverNBT. No common
   registration/phase change, extra unregister/dirty notice, world/global map or event/tick owner.
5. **One71:** tracker owns only GUI context, no marker-held World. At mostone perCD-entry/resolved
   installedterminal identity evaluation; late firstvalidpeer may be evaluated once. Out-of-range
   pair is consumed WITHOUTsend; approaching doesnotretry untilreopen. Same missing/disconnect/
   reconnect pair doesnotidle-send. Childexit/close/CDreplacement clearscontext; new terminal
   identity starts its own evaluation. Existing originalSPY init71 unchanged. Client targetcenter
   distanceSquared≤64/loaded precheck is just sendfilter, server unchangedauthority. No poller/
   timer/retry/cachedglobalset; no optimistic power mutation or UYQ session shortcut.
6. **Presentation/correlation:** lastreceivedpower/applicationage and loaded-only notice visible;
   no current/fresh/complete/simultaneous/windowcorrelated claim.69/71 lacknonce/generation/time,
   96 independent; oldsample firstarrivingafterreplacement cannotbeidentified. SameTile reopen
   mayretain agedreceipt; invalidclock doesnotdisplay negative/freshage. Keep accepted radar
   warning exact170,90/color16734810, radar76Unknown/one100 and SPY-mode untouched. Non-original
   support annotations maymove within200×160 only to avoid overlap; actual textfit nativeNOTRUN.
7. **Regression/scope:** fourproduction/up tofive namedtests only, originalassets/fonts/icons/
   OPS28/SPS49 unchanged;305 baseline retained. Dedicated-safe commonTile/network code addsno
   clientGui/Minecraft dependency to SPY model/state. New GUI helpers remain CLIENT-only.
   Independent QA after source freeze; nativeGUI/world/realNetty/save/multiplayer/dedicated/perf
   NOTRUN by unit/static tests. No productCOMPLETE/newcatalogcount from source completion.

## DO NOT CHANGE

Any other path, docs/sharedledgers/archive/decompile_clean/resources/userchanges; server69/71,
packetbytes/header/framing/side/ID/guard/policy/audience, Packet96 codec/snapshot ownership,
publicdomain APIs/NBT/registration/lifecycle/threads/sharedCable/contexts, radar physics/model
rendering/icons/OPS28SPS49/GUI IDs/othermode/weapon/LINK/ACTS business. No broadhelper/generalization,
speculative refinements, source merge/push/game/EULA/world/saves, peer/further subagent dispatch.
New uncertainty/scope/gatedcontract changes return to primary BEFORE implementation.

## VERIFY

Exact JDK8 viaJAVA_HOME/bin-firstPATH:

```sh
JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
java -version
./gradlew test --tests '*CDSpyObservationGuiTest' --tests '*SPYPowerObservationStateTest' --tests '*SPYPowerObservationMessageTest' --tests '*CDRadarObservationGuiTest' --tests '*UYKModeSelectionGuiTest' --tests '*RadarEnabledMessageTest' --tests '*NetworkSerializationTest' --tests '*NetworkSecurityTest' --tests '*UYQ21PowerSecurityTest' --tests '*CableStateCodecTest' --tests '*UYK43ModeLifecycleTest' --no-daemon
./gradlew clean test assemble --no-daemon
git diff --check
```

Measure focused/full XML before later replay overwrites it: suites/tests/failures/errors/skips,
commandexits/tasks, finalJAR SHA256 and packagedclass/common-side/SRG/unchangedasset checks.
Test actualGui request closures/safehandler seam/realinstalledlogical peers, setter/NBT/reset,
double dispatch/nonSPY/ACTS/invalidworld/load/identity/clock; serialization69 normal14bytes/
71 normal13bytes/currentguards unchanged. No dependencyinstall or JDK25 build diagnosis.

## REPORT

Only final summary/sourceSHA/base/worktree/nine-or-fewer paths, method/source/note/glue map,
commands/exits/XML/tasktotals/finalJARhash/criteriaPASSFAILNOTRUN, risks/manual checklist and
architecturequestions. Primary writes ENG083 evidence report/shared docs. Sourceagent maycommit
ONLY its named source/testpaths locally thenfreeze; no docs/merge/push. Distinct QA084 starts
on exact frozenSHA, not parallel with source writes.
