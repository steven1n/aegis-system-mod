# WP-M2-ENG-080 — C&D local radar observation candidate

- **Date:**2026-10-07, ADR013 architecture USERaccepted, no new game/product result.
- **Source:**ef07d48132cbb0ff2fc7c779b8ea67ab45d5ada5, parent0b554a5c1f2673d5b5c5b4c645b921f4b863bed8;
  clean codex/wp-m2-eng-080 worktree `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-080`.
- **Author:** scoped Luna/high Implementation; root Architecture/source review/docs/integration;
  separate Luna/high QA081 repeats after freeze. Source-only commit, no merge/push by author.
- **Scope:** exactly4production/3newtests, maximum4/6 contract respected. Self65focused/305full
  automatic PASS; independent QA08165/305 PASS integrated locally; USER runtime pending.33/50/35 unchanged.

## Source and compatibility map

| Active path | Original behavior/evidence | Admitted glue |
| --- | --- | --- |
| gui/TileModeSelectionGui.kt | original UYK43GUI.CDElement200×160@(170,30), radar-warning child(0,60), negatedgetRadarEnabled, color16734810; ARCH078 JDK8 tick57–70/constructor plus notes | partial local-only child; Unknown neutral, LastReceived ON/OFF and clientapplicationage; originalwarning at170,90 onlyobservedfalse; one100 on NORMAL CDentry, notpoll/draw; readonlyexistingUnicodefont |
| gui/UYKModeSelectionState.kt | original CDchild/controller tick ownership and getter-driven display, existing100 read in originalnetwork source and ARCH078/ADR013 | internal entryTracker/dispatch closure perexactinstance/reopen plus safeage arithmetic; client-only, no globalobserver |
| machineI/uyk43/TileUYK43_CD.kt | existing original/client _radarEnabledCli consumer/getRadarEnabled, constructor/NBT/Tile lifetime; accepted source lifecycle | primitive nullableimmutable RadarObservation(enabled,appliedClientTick), moduleinternal access, NORMAL-only remote record; constructor/NBT/invalidate/chunk/replacement reset with parentdelegation; notNBT orservertruth |
| network/tileSync/RadarEnabledMessage.kt | original76 Boolean read/write/client apply; original100 emptybody→radar getter; existing queue/side/legacyfields source; ARCH078/ADR013 | only nullableWorldreference beforequeue, loaded-target lookup/apply insideclientthread, repeatedliveidentity/worldchecks, safeclock/unavailable reset; validlegacyBoolean/updateLI/dirty retained, ACTSlegacy noNORMALmarker |

Paths under `src/main/kotlin/mil/usn/asm`; current server100/guard/registration/policy/body/header/
codec/commonlife/graph/ports/enum/registry/renderer/font/resources unchanged. Source is transplanted
display/Boolean paths plus exactly admitted minimal receipt/UI/lifecycle safety adaptation, not a
new status backend or original fullnetwork getter equivalence. OriginalASM.jar/hash/JDK8 method
maps/source/notes recorded in ARCH078/079 and frozen ENG080 contract.

Three newtests: `gui/CDRadarObservationGuiTest.kt`,
`machineI/uyk43/CDRadarObservationStateTest.kt`, `network/RadarEnabledMessageTest.kt` under
`src/test/kotlin/mil/usn/asm`. They execute productionentrydispatcher, age/state logic, loaded
resolver and76 applier with fakeWorlds/closures, plus source-string presentation checks. They do
not execute nativeGUI init/draw/input, Netty/serverwindow/transport or Anvil save/rejoin.

## Actual result and limits

Local CD radar child now distinguishes neverreceived from receivedfalse. Oneexisting100 read
onentry/reopen/newinstance, nonewhileidle; request denial/missingreply remainsUnknown. Valid76
NORMAL observations update existingBoolean and transientmarker; truehideswarning, falseprints
originalwarning. Timestampis clientapplication tick, notserver sampleage. Reopenmaydisplayprior
observation onlyas lastreceived. No fresh/session/generation/correlation guarantee inunchangedwire.

Only receiptWorldreference capturedoff-thread; World.getTileEntity can lazily mutate so lookup
staysonclientthread. Worldchange/unloaded/invalid/wrongtype/post-safecapture replacement denies
apply; pre-capture samecoordsreplacement cannot beidentified from wire and observation remains
explicitly uncorrelated. Nullable/throwingworldprovider safe, no chunksforced. Missingclock on a
valid NORMAL reply preserveslegacyBoolean/updateLI/dirty butclearsoldmarker toUnknown (never
labels anoldertrue as lastreceived afterunstampedfalse). ACTS mayretainlegacyapply but gets no
NORMALmarker/view. Constructor/load/invalidate/chunk reset no extraCable owner orsharedphase.

C&D poweredSPY/SPG/USC42/VLS/gun/LINK/ACTS/PPI/weapon/operating data notrestored/guessed. Existing
SPY-mode un-gatedBitSet/selectors/None/highlight/Grayrelay/seatedUYQ Power unaffected. Localradar
warning is about observedsupportedpower, notphysicalCablearms/allnetwork readiness.

## Author verification / primary review

ExactAzulJDK8 1.8.0_502 binfirstJAVA_HOME/PATH, contract9focusedpatterns exit0:65cases0fail/errors/
skips. Finalclean testassembleexit0:56XMLsuites305cases0/0/0,20tasks15executed5up-to-date.
Old289 +16newcases. Primary directlyrecounted finalXML andhashed JAR:
`build/libs/Aegis-System-Mod-0.0.jar` SHA256
58a6e854cb5a15fb52ce6cef1c492131ee3ff34c394f3f6f1d8bf5b2818d9320.
RequiredGUI/state/CD/76 classes andunchangedwidgets assetpresent; commonCD has no GUI references.
Finalexact7paths andclean sourcebranch/diffcheck verified. Existingwarnings remain; nozerowarningclaim.

Historical authordiagnostics: firstcompile duplicateNBT override/import mistake corrected; duplicate
fixtureTile mapping andACTS fixtureworld assumption corrected. Primaryreview addedNORMAL gates,
real loaded-only resolver, nullable/throwingWorldboundary and truthfulrejection handling. A build
compiled before finalunstampedmarker fix thenrannewtest andfailed oldbytecode; finalstable focused/
clean rerun65/305 is authoritative, notthemixed in-flight result. No oldcandidate/mainworld bug inferred.

Primary readall4source/3tests, verified originalwarning geometry/predicate, entryandactualapplier
wiring, markerreset/context limits. Independent QA081 report13d4afa plus chronologyupdate084aca5
reviewed and fast-forward integrated, exactsource equality toef07d48 exit0; report-only deltas.
IndependentJDK8 focused9suites65/0/0/0 and cleanfull56suites305/0/0/0 exit0,20tasks15executed/
5up-to-date. QA thenreplayedfocused, overwritingcurrent XML with9/65; full56/305 was directly
measured before replay, not primarycurrentXML recount. Primary verified current65 andfinalJAR
SHA25661f0ea1bb10433e08b0fe1f575eee6418e7dc367066c9b65a90adaf67a04f517 andsixassetcmp checks.
Author/QA separate artifactidentities, no deterministicJAR equality. No dirtymain build/game/push.

## Pending user/runtime

NativeGUI/Unicode appearance/hover/textfit/Unknown-frame/reopen/window/real100 reply/order/GL,
actualworld save/rejoin/chunk lifecycle/multiplayer/dedicated/performance NOT RUN. Separate
authorizeduserhandoff required, notautomatically launched by architecture acceptance. Marker
NBTfixtures are not Anvil migrationproof; callbackclosures aren't fullGUI transport evidence.
Current accepted33/50logical/35stacks/18TESRs and QA077 acceptance remain intact. Protectedmain
cfg stageddeletion/sounds/mcmod andimmutablearchive preserved; no game/EULA/worldedit/push.
