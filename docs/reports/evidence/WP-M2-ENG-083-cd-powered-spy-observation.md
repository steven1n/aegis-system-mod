# WP-M2-ENG-083 — Powered-SPY local observation implementation

- **Date:**2026-10-08; Accepted ADR014 by USER `继续` after named scope handoff.
- **Status:** COMPLETE — USER QA085 `通过`2026-10-08 overall; source52f31b1/QA09c8798/319PASS.
  Initial6c3349cQA REJECT andunmeasuredinternals retained, not individuallyproved nativechecks.
- **Author:** scoped `cd_spy_implementation`, gpt-6-luna/high; primary owns this report/integration.
- **Initial source:**`6c3349c0c01b89e50925ad4e40f9ed3af2333d19`, base
  `0c74565b35018fd358ce34a45102dc1734de82e5`, clean codex/wp-m2-eng-083 at
  `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-083`.
- **Final source / integration:**`52f31b1cfa74f2928c4300a2724f652e97273b29`, report-only
  independentQA `09c879857036daefb2c3ade0a9285c111c490c5d`, bothmain ancestors; sourceworktree
  nowclean52f31b1. Initial6c3349c remains sourcehistory, notcurrentcandidate.
- **Frozen contract SHA256:**b72de2651d60bfda03879ab0bb5300f4b14f8baf7355aacb6752c85a361f2ea8.

## Exact scope and source mapping

Four production and five test paths under src/main/kotlin/mil/usn/asm and src/test/kotlin/mil/usn/asm:

| Path | Behavior / exact original map / necessary adapter |
| --- | --- |
| gui/TileModeSelectionGui.kt | Original UYK43GUI.CDElement/lambda2 white ConnectedSPY child(0,10)=170,40; existing radar warning170,90/color16734810 retained. New admitted last-received/loaded-only/Unknown annotations and existing-font200px word wrapping are safety/view glue, not original widgets or native-fit proof. Existing71 read request callback and original100 retained; modes/SPY-mode/power controls unchanged |
| gui/UYKModeSelectionState.kt | NormalNetworkData.getSpy1DAng power gate, SPY fourport/getter lambda/KotlinUtil.bitSetFromIndices→BitSet. Added qualifiedreceipt/reciprocalloadedidentity/live worldmetadata0..3 projection, Unknown for incomplete evidence and one nearby71 perentry/terminal. WeakHashMap keys use concreteTile identity equality and do not strongly retain retired instances. No globalcache/newcommonAPI |
| machineI/uyk43/TileUYK43_SPY1D.kt | Original power setter/init/NBT source/notes preserved; added internal primitive PowerObservation(Boolean,Long) only. Setter always clears oldmarker before existing propagation; packetrecords AFTER setter. Invalidate/chunkunload delegateparent andclear; NBT read reaches existingsetter. Marker notNBT; no physics/array-center compatibility fix/lifecycle registration change |
| network/tileSync/PowerMessage.kt | Original Power69 Boolean andRPower71 read/reply/current acceptedserver authority unchanged. NORMAL client loaded gate and receiptworld/mainthread/installedidentity/exactSPYmode apply, recordonlyNORMAL SPY. ValidUYQ/richIPower effects andACTS legacyapply preserved with admitted internal seams/error handling. No PacketId/registration/serverguard/bytes/71 codechange |
| gui/CDSpyObservationGuiTest.kt | New truth-table/loadedreciprocal/live metadata/clock/foreign/replacement/request-near/far/noidle/reconnect/reopen checks; GUI/width wiring assertions are source inspection, not native screen |
| machineI/uyk43/SPYPowerObservationStateTest.kt | New transient/default/directsamevalue setter/NBT/invalidate/chunkunload reset; writeNBT absence source check, not real Anvil save |
| network/SPYPowerObservationMessageTest.kt | New actual production apply seam truefalse/loaded/replacement/wrongmode/foreign/server/null/error/clock/ACTS/UYQ/array cases;69/71 normal14/13byte framing; source callback wiring, not liveNetty dispatch |
| gui/CDRadarObservationGuiTest.kt | Existing radar annotation/layout assertions updated for admitted support positions/wrapping; radar warning/receiptcondition/100 semantics unchanged |
| gui/UYKModeSelectionGuiTest.kt | Exact Power69 prohibition replaces overbroad substring matchingRPowerMessage; existing readonly71 sender asserted. All mode/SPY/None/security/geometry checks retained |

ARCH082 gives exact original source/studied-note/bytecode references and hash. OriginalASM.jar
66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8. CONFIRMED gate28–60 and
Bootstrap19/22; SPY getter/lambda/BitSet helper confirmsmetadata/set/deduplication, notcount.
Current annotation/reset/qualification are explicitly accepted ADR014 adapters. No original setter
pre-field watcher ordering or other unadmitted original runtime is transplanted here.

## Primary review and evidence level

Primary read all four production diffs and five tests, exact nine-path audit and unchanged server69/
entire71 code. Requested pre-freeze corrections: weak terminal bookkeeping/positive≤64 NaN-safe
range check, exactwrongmode rejection, source-handler/GUI seam wiring, isolated invalidmetadata,
foreign/null/failedlookup/UYQ negatives and short/wrapped support text. Author retained file ownership.
No production/test edits by primary. Initial primary source review did not catch the notification/
receipt order discrepancy; independent QA below supersedes any provisional source acceptance.

Fixtures use existing UYQTestWorld.installLogical for connected arrays/CD, avoiding real FML request
side effects of install(). They resolve installed logical objects but do not run real Forge tick/
Netty/Game GUI/Anvil/GL. Source assertions prove callbacks call the tested seams, not native dispatch.
Whole-world unloaded fixture rejects early CD too; it is not an isolated actual per-peer chunk proof.
Bytecode/common-side/source/package checks cannot supply dedicated-world or visual acceptance.

## Self-verification

Author used exact Azul/Zulu1.8.0_502 JAVA_HOME/bin-firstPATH and frozen contract commands.

| Gate | Measured self result |
| --- | --- |
| Focused11patterns | exit0,11suites/66tests/0failures/errors/skips |
| clean test assemble --no-daemon | exit0,59suites/318tests/0failures/errors/skips;20tasks15executed5up-to-date |
| git diff --check | exit0; sourceonly nine authorized paths; worktreeclean atfreeze |
| Primary current XML recount |59/318/0/0/0; no focusedreplay afterfull, not substituted inherited305 |
| Primary artifact recount |SHA2566db6fbfaa143cfb53437ab4db471e1b90b57b9edac2fca775de833a35210ad6c |

59/318 preserves305 baseline plus13 new tests. Command completions are author-reported, XML/hash
directly reread by primary. Independent QA084 must reproduce before main source integration.
Author reported initial pre-freeze compile typoTileUYK21 (fixedTileUYQ21) and fixture install-time
FML request issue (corrected tests toexistinginstallLogical). These are self-phase diagnostics,
not accepted-source game failures or JDK25 diagnosis. Do not hide them as zero-warning/build-first-pass.

Author packaged changed classes/RPower/widgets2/mcmod/unchangedaccess-transformer; SPY Tile
javap common-side references inspected. No generated SRG map artifact is emitted by this current
build; qualify actual packaged override descriptors rather than inventing a mapping file. No
resource/registration/mapping path changed. Legacy warnings retained; no zero-warning claim.

Primary independently checked six packaged assets (UYK43/44 MQOs, widgets2, console model texture,
UYK43/44 Block icons) by source and ZIP-entry SHA256: all match. JDK8 packaged SPY javap shows
the expected SRG invalidate/readNBT/writeNBT (`func_145843_s`, `func_145839_a`, `func_145841_b`)
and Forge onChunkUnload overrides; constant-pool client/GUI/LWJGL reference search has no matches
(rg exit1 means absence here). This is static isolation/override evidence, not executed dedicated-
server or real chunk/save qualification. Source artifact was read only and not regenerated.

## Criteria and unresolved runtime gates

Initial self/static/fixture assessment passed, but independentQA084 FAILS criterion3 despite
66/318 automaticPASS. Its frozenreport4822362 (cleanQAworktree) shows recordPowerObservation
before markChanged(first), contrary setter→dirty/block-update→receipt. Primarydirectlyread the
report and59/318XML; independentJARhash ecd5b466fbc7b1c88ac6a8fe1fb58ba2488250dc8766e9ab97d74ec7955a17d8.
This is staticcontract evidence, not a reproduced nativegame failure. Sameauthor owns targetedR1
twofilefix/test; noQA productionrepair. OldsourceGit/QA report/independentartifact preserved;
author's initialJARpath was regenerated by repairbuild, so its oldhash is historical only.

### R1 repair and current source freeze

Finalsource52f31b1cfa74f2928c4300a2724f652e97273b29 follows6c3349c; onlyPowerMessage.kt and
SPYPowerObservationMessageTest.kt changed. One production call moved: setter→markChanged→record.
New regression's throwing notification sees clearedmarker and propagatesexistingexception while
noqualifiedreceipt remains. No new recovery/policy/exception semantics or otherpath repair.
AuthorJDK8 focused11suites67/0/0/0 exit0,12tasks3executed9up-to-date; cleanfull59suites319/
0/0/0 exit0,20tasks15executed5up-to-date. Primary directlyrecountedcurrent59/319XML/hash/read
twofilediff; contracthashb72de265 unchanged, sourceworktreeclean. FinalsourceJAR SHA256
78570982872f21d8e11223004396482da86f5821c59a19250812fd72e43116b6. Full319=305+14newcases.
Fresh QA084-R1 in clean separateworktree52f31b1 independentlyPASS focused67/full319;
oldinitialQA0844822362/JAR ecd5b466... unchanged. Report09c8798 and finalsourceintegrated locally;
native/user pending, no game/push. Final independent evidence follows.

### Final independent integration

DistinctSol/high QA084-R1 report09c879857036daefb2c3ade0a9285c111c490c5d, candidate52f31b1,
JDK8 focused11suites67/0/0/0 andcleanfull59suites319/0/0/0 exit0/20tasks15executed5up-to-date.
Primaryreadentirefinalreport/recountedcurrentXML/hash, comparedsource/report paths, sixpacked
assets and exactmain source equality after fastforward. QA finalJAR SHA256
e26468f737f72b75cd6a8e0a935f595d3135a4e4560787118cd09dd3e5afe42f. No focusedreplay, independent
buildidentity not assumedidenticaltoauthor. QA bytecode callbackoffset865 precedesreceipt910;
callbackexception notcaught, newproductionseam regressionPASS. AllsevenscopedcriteriaPASS;
nativechecks NOTRUN, no productCOMPLETE. InitialfailedQA report/commit4822362 remains in oldclean
QAworktree and notmain-ancestor; finalreport preservesitsfacts, no historicalbranch wholesalemerge.

Defaultfalse/noqualifiedreply→Unknown. Qualifiedfalse→{} via originalpowergate, not arrayabsence.
Qualifiedtrue→nonempty loadedmetadataBitSet; absent/incomplete/staleidentity/clock/context→unavailable,
never fabricated server-empty. Originalradarwarning and unchanged100/76 remain separate observations.
One nearby71/no idle/retry/out-of-range identity consumption; existingSPY init71 and C2S guard intact.

69/71 lacks nonce/generation/sampletime;96 lacks completeness/correlatedpower sample. Lastreceived
applicationage is not server/transitage or currentwindow response. Oldsample firstreceived/resolved
afterreplacement can still apply tocurrentTile; no stronger generation/freshness guarantee claimed.
GUI weakcontext clearedclose/childexit/CDreplacement; primitive marker hasno worldreference/NBT.
Old/invalid peers are unavailable, not an opportunity for new96/globalgraph repair.

NOT RUN: nativeGUI/input/textfit/screenresize/GL, actual nearby71/server reply/Netty transport,
realCable/world/rejoin/Anvil/S35/multiplayer/dedicated/performance. Manual matrix after independent
QA: initialUnknown, actualterminalOFFempty/ONfaces/duplicates, close/reopen/in-range/far/no reply,
disconnect/reconnect/None/replacement/peer-unload/reload/rejoin, radarwarning/selector/SPY-mode/
originalicons/OPS28SPS49/F3T. Game launch/remote push requires separate user authorization.
Catalog remains33/50logical/35stacks,20registeredBlocks/18TESRs. No productCOMPLETE from318 tests.

## Safety / handoff

Sourcebranch contains exactly nineKotlin paths, no docs/resources/archive or user edits. Main's
cfg deletion remainsstaged; sounds/mcmod hashes unchanged. Primarydocs are separate, source built
onlycleanworktree, oldrunner/saves/artifacts untouched. No game/EULA/worldcopy/termination/push.
IndependentQA084 initiallyrejected6c3349c; authorrepairedonlytwofiles, distinctQA084-R1 accepted
52f31b1 automatic/source evidence. Finalreport09c8798/main sourceequality checked; initialhistory
preserved. Any future gamefailure getsa boundedrepair, never opportunisticQA fixes.

## Subsequent USER product acceptance

QA085 handoffUSER `通过`2026-10-08 accepts thissliceoverall. Realcleanrunner7f7c3de/source52
startup/4Mods/existingworld/protocol2/save/normalexit, session29595exit0 separatelylogged. User
didnot supplyindividualGUI/face/nearfar/transport/GL/Anvil measurements. OldNOTRUN evidence
remainsattributed; productPASS not retroactiveinstrumentation.319 independenttests inherited,
notrerunbyuserfeedback.33/50/35 stable; protectedresources/archive preserved, no push.
