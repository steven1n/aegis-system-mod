# WP-M2-ARCH-088 — Primary LINK/USC restoration boundary

- **Date:**2026-10-08, one-shot11:10 Asia/Singapore continuation.
- **Status:** COMPLETE evidence/synthesis; dependent source BLOCKED USER on ProposedADR015.
- **Owner:** primaryArchitecture/docs/integration; actual disjoint audits Luna/high ARCH086 and
  Sol/high ARCH087. No source writer or implementation QA dispatched.
- **Baseline:** main5ad9a85, committedsrc equal52f31b1; accepted33/50logical/35stacks/18TESRs.
  Independent67/319 and USER QA085 PASS are inherited, not new tests/visual evidence here.

## Reviewed evidence and primary counterchecks

Both reports were read in full, including follow-up precision corrections. Primary directlyread
original USC fourclasses, LINK/DataLINK11/callbacks/CD NORMAL getters, CDElement, rotationbase2,
64/80/83 sources and actualcurrentstubs/graph/codec/session/GUI owners. Root/local/model/network/
GUI/lifecycle specs andacceptedADR002/003/007/011–014 govern; archiveAGENTS/MIGRATION doesnot
supersede current primary-owned project or authorize new device/packet/API.

OriginalASM.jar SHA25666f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8.
Allbinary checks used Azul/Zulu1.8.0_502, never a JDK25 Mod build. Exact source/note mappings
are in ARCH086/087. Primarycounterchecks, CONFIRMED unless explicitlyINFERENCE:

- USC constructor56bytecodepositions: oneWhite master→DataLINK11; no power assignment→false.
  ParentRotateBase constructor5–14 gives9f/rotateONOFFtrue. Defaulttarget/presentangles0.
- USC init49–53 invokes func145829_t, mappedvalidate, not cache refresh. Original childCable
  register/unregister mustnot be duplicated over currentbase-owned installed lifetime.
- Rotate2NBT13–52 reallyassigns angPitch=tangYaw thenangPitch=tangPitch, neverassigns angYaw.
  Itisnot merelydecompiler damage. IntentUNCERTAIN; forfreshNBTloadedTile angYaw stays0;
  onliveNBT re-read itretainspreviousangYaw. Missingkeys0/0/0f/false/powerfalse distinctfrom9f/true.
- Rotate2tick652–663 syncs only if BOTH pitch andyaw deltasnonzero. Single-axis-only movement
  skips tickSYNC; setTYP separatelysends eachcall. No silent numeric/sync bugfix authorized.
- USCmodel renderbinds wgb andrenderAll; itneverreads two-axis angles/power. Worldmodelstatic
  exceptblockmetadatafacing, no inventedvisible aim/spin/emission/3Ditem.
- DataLINK11 callbackBootstrap1 returns LINK.getUyk44Port. LINK.getTileUSC42 bytecode0–38
  traverses DataLINK11 slave→USC; enabledgetter callsactualpower. NORMAL CD path matches it.
- CDElement.tick0–21 onlychanges USCrowvisibility frompresence. Constructor148–209 builds
  Enabled/Disable String once andwhite child(0,20). Itisnot a dynamic originalpower text.
- Original80write has twoints afterheader (ordinal thenchannel), constructor dummy notwire;
  83 isemptyreadrequest;64CLIENT-only bodydoublepitchthenyaw. Allarecurrentlyunregistered.
- OriginalJoin calls masterCD.func145835_a(join integercoords)<2.209E9, notlineardistance.
  MappedForge1614 getDistanceFrom0–57 squares mastercenter(+.5) deltas. SRG row20504 and
  ForgeBinSHA2507fd54ec59ffa40712205274dac2dedc0579b8a3112daeb8e2e76e4d5b584c checked.
  sqrt2.209E9=47000, with originalcenter/integer asymmetry. Thisfuturewireless condition is
  separatefromordinary71 8-block read; no 2.209b-block transmission or currentrange claim.

Original/source/current assets usc_42.mqo,usc_42 BlockPNG,wgb matchhashes inARCH086. Primary
independentlyhashedcurrentcopies; noresourcegeneration/edit or license substitution.

## Real route versus missing code

```text
USC42 White master → DataLINK11 White slave
                       Gray master → LINK uyk44 slave
C&D Gray master ───────────────────→ LINK cd slave
UYQ21 → ADS → C&D NORMAL graph → actual connected USC power target
```

| Surface | Currentbaseline | Needed first-slice owner |
| --- | --- | --- |
| USC42 | empty/unregistered/nonpoweredTile, assets only | realcanonicalBlock/Tile/power/localstate/lifecycle/model/icon |
| DataLINK11 | lazyport declarations, infoempty, inheritednullcontainer | realWhite slave+Gray master/getLINKslave, originalGray+White capability andinstalledcontainer |
| LINK | oneCDslave only, noUSCconsumer | originalsecond DataLINK11slave afterCDslave, module-internal/GUI-private liveconsumer |
| C&D | existinglinkmaster but noacceptedUSCview | loadedreciprocalprojection +qualifiedUSCpower observation, notfakeDisable |
| UYQPower | onlyradar targetfamilieswhitelisted | exactUSC target admission withunchangedseat/graph/identity/rates/edit/rangeguard |
| CurrentPowerGUI | rawpower Booltext andtoggle forallowedtargets | USC-onlyUnknown/disableduntilqualifiedstate; don't widenorredesign existingradarUI |
| Wireless | partialdormantmaps/fields, no80–83 actions/handlers | deferredseparatechannel/track/authority/globalcleanup contract |

Connected presence, power status andwireless Link11 service are three different outcomes.
Do not registeraUSC rendererwithoutfunctional route, infercommunicationfromCablearms orclaim
wirelessradar sharingfromthisfirstslice. The originalArchiveARCH042 fullerLink11 recommendation
is NOT the proposedfirst delivery; narrowingit requires explicit USER productchoice, notsilent
TierC→prop reclassification or ADR007 relaxation.

## Proposed product decision — INFERENCE, requires USER

Recommended firstslice: one genuinelyplaced USC42 with originalworldmodel/flat icon, original
local state/save/tick, White→DataLINK11→Gray LINK→Gray C&D route, authenticatedexistingseated
UYQ powerON/OFF andread-only C&D/LINK localconnected/observedpower view. ExcludechannelOpen/
Join/Close/Defect, wirelesstrack fusion, ACTS/recording/toasts/otherweapons. Show scope notice.

This meaningful localpoweredendpoint outcome is smallerthanfullwireless, but requires NEW
registry/save/64/96-content/whitelist/internalaccess/lifecycle/presentation acceptance inADR015.
No production canstartjustbecause319passed orthe originalassetsalreadyexist.

### Named compatibility/safety choices proposed

1. Canonicalasm:USC-42/TileUSC42, originalrock/unitphysicalbounds/fourfacings/icon; placement
   metadataflag2→oneinheriteddelay10/priority0→existingdirtynotification. Expandedrenderbounds
   (-.5,0,-.5)→(1.5,2,1.5) notcollision. No newGUI ID, recipe/proxy/entity/remap/namespace import.
2. Device-owned internal USC42RotationState composition overunchangedRotateModelTileBase (or
   anequivalentdevice-localowneronlyafterfrozenreview). Do NOT introducebroadsharedRotate2
   migration forunadmittedweapons oralterOPS28/SPS49. PreserveUSC-instantiated originalalgorithm,
   fivecustomkeys power/tangYaw/tangPitch/angleSPD/rotateONOFF andrawdefaults/NBTquirk/ANDSYNC.
   Preserveconfirmedbehavior ratherthan guessingbugintent; any yaw-load correction isanother
   deliberateuserdecision. No inventedvisible spin, angle controlUI orPacket70activation.
3. Original64CLIENT-only existingTileheader+pitchDouble+yawDouble, NORMAL29bytes/ACTS41framing.
   Activate onlyUSC clientloaded/identity/world/mainthreadtargetapply, not genericunadmitted
   FCS/SPQ/Gun targets. Rejectnonfiniteangles/trailingbytes/unloaded/invalid/wrongfamily; decode
   ACTS framingbutwithholdtrainingapply. No64SERVER/C2S capability. Preserveoriginalsendcaller/
   loadingwatchers/ANDtick/source setTYP; no inventedserverpoll/initialangle producer.
4. Exactoriginalportorder: USC oneWhite master; DataLINK11 GraymasterthenUSCslave inserialized
   categories; LINKcdSlave thenuyk44Slave. CDcontainer/order unchanged. Baseone-shot Cable
   registration/unregisterremains soleowner; device-onlydirty, explicitUSCinitvalidate and
   retire/disconnect/marker reset/chunk cleanup frozenafteracceptance, parenthooksdelegated.
   No sharedphase/eventbus/codec redesign or unapproved originalglobalLink11 calls.
5. Packet96frame/IDs/codec unchanged but finiteLINKrecordshape CHANGES one→two slaves.
   Olderclientwithrecognizedinstalledone-slaveLINK canread first0 theninterpret second0 as
   outertag→currentparser Incorrectcable recordtag0. Thisconditionalstaticparserresult isnot
   a reproducedlivehandshakefailure; mismatchedForge registrymayrejectearlier. Supportmatching
   newclient/serverbuildsonly; no currentversion enforcementguarantee ormixed-build claim.
6. ExpandonlyNormalPowerGraph.allowedTarget by exactUSC, preserve512nodes/2048edges/128targets,
   seatedworld/console/ADS/CD/target identity/edit/loadedsession and1mutation/8reads-per5tick
   rules. Existingordinary71radius8/69capabilityunchanged. No genericIPowerorACTS authorization,
   standaloneBlockclick toggle/globalreadradius or ownership bypass. Existing69/71bytes/sides/
   audiences remain; allserver guardrechecks exercised. Thisisnamedpolicy eligibility addition.
7. USC-owned privateprimitive69 observation(value, appliedClientTick), Unknown initially/NBT/
   directsetter/invalidate/chunk/replacement. NORMALvalidclientapply setter→dirty/blockupdate→
   record (retain52f31b1 repair), no markeronACTS/failedclock/failednotification. Graphabsence
   staysunknown/unavailable, notcomplete-server Disconnected; actualvalidloadedpath shows
   connected+lastreceivedON/OFF andage. USConlyPowerGUIrow/action disableduntilqualifiedstate,
   currentoriginalrequiredwidget maydisplayUnknown; existingotherrows/periodic8/5 read unchanged.
8. Intentionalpresentationexception tooriginalstaticUSCtext: use qualifiedlastreceived state
   ratherthanconstructingdefaultfalseDisable forever. Keeporiginalwhiteprefix/rowanchor
   child(0,20)=170,50 whereusable, wrapwithinchild; preserveSPY170,40/radarwarning170,90.
   Only existingnon-originalsupportannotations maymove. Addread-onlyLINK localpanel with
   originalconnected/powerpredicatesandscope notice, never channelcontrols without80–83 contract.
   Oneordinarynearby71 perpanel/loadedendpoint identity, no additionalpoller/retry; existing
   UYQ boundedreads areexisting behavior. No nonce/sampletime/96 completeness/sourcefreshness
   promise; oldreplyfirstreceivedafterreplacementcanstillbeLastReceived. No publicCD getter
   needed: prefermodule-internal/GUI-private portprojection, onlynamedreadonlyport surface.

CurrentCD NetMode/NetChannelNum/Link11maps/radarsharing/dormantfields mustNOT be rewritten or
forciblySingleonload tofake wirelessexclusion. ExistingCDport-loss reset staysunchanged; doNOT
addoriginalUSC-power channelwithdrawal/broadcast partiallywithoutcompletewirelessowner.

## Conditional packages — NOT READY, no worktree/source agent created

### WP-M2-ENG-089

- **OWNER ROLE / MODEL:** proposedscopedImplementation gpt-6-sol/high; primarydocs/integration.
- **SUBSYSTEM / OBJECTIVE:** completeoriginallocalUSC endpoint→connectedpower/status outcome,
  alladmittedparts asonecandidate, not anintermediatecatalogshell.
- **READ FIRST:** startup/local/spec/acceptedADR002003007011–014, fullARCH086087088, Proposed
  ADR015 onlyafterUSERacceptance, exactsource/notes/JAR/masks/defaults/registry/GUI mappings above.
- **SCOPE:** conditional16productionpaths under src/main/kotlin/mil/usn/asm:
  machineO/usc42/{BlockUSC42,TileUSC42,USC42Model,USC42Renderer,USC42RotationState}.kt;
  registry/RegistryBlock.kt, proxy/ASMClientProxy.kt;
  machineI/uyk44/TileUYK44DataLINK11.kt, machineI/uyk43/TileUYK43_LINK.kt,
  machineI/uyk43/NormalPowerGraph.kt;
  network/tileSync/{PowerMessage,AngPitchYawMessage}.kt, network/PacketHandlerASM.kt;
  gui/{TileModeSelectionGui,UYKModeSelectionState,UYQ21PowerGui}.kt.
  Conditional14testpaths under src/test/kotlin/mil/usn/asm:
  newmachineO/usc42/{USC42CatalogTest,USC42StateTest}.kt,
  newcable/LinkUscConnectionTest.kt,
  newnetwork/{USC42PowerObservationMessageTest,USC42AnglesMessageTest}.kt,
  newgui/USC42ObservationGuiTest.kt;
  USC-onlyassertions in registry/{RegistryBlockTest,MaterialProvenanceTest}.kt,
  modelLoader/ModelLoaderTest.kt, machineI/uyk43/NormalPowerGraphTest.kt,
  network/{UYQ21PowerSecurityTest,NetworkSecurityTest,NetworkSerializationTest}.kt,
  cable/serializer/CableStateCodecTest.kt. Max30namedpaths; actualfrozencontractcomesafterapproval.
- **DO NOT CHANGE:** anyotherfiles/docs/resources/archive/decompile_clean/CMath/sharedrotate/
  CustomTileEntity/TickEventManager/96codec/CD NetMode/radar/otherdevices/80–83/70/accepted
  contracts/userchanges. No game/EULA/world/server/push/merge/extraagents. Escalate extrapaths/
  missingevidence/API/policy/ownershipchanges ratherthan adapting silently.
- **ACCEPTANCE CRITERIA:** canonicalno-shellidentityandalloriginalmethods/glue mapping;
  localstate/quirks/NBT/64; exactphysical+reciprocallogical+businesspowerfixtures, port96 order/
  old-shape sensitivity/same-buildlimits, lifecycleclear/oneparentregistration/initvalidate;
  authenticatedUYQ+USConlyUnknown/noactionuntilqualified, actual69 notifybeforereceipt,
  near/far/clock/replacement/no-poll/privateprojection andbothscreens, nofakewirelesscontrols;
  old319/regressions/assets/common-side/protectedresources retained. Usernativegate separate.
- **VERIFY:** proposedexactAzulJDK8 focusedcommandbelow thenclean testassemble; actualXML/
  tasks/exits/SHA/ownedpaths/originalbytecode/source/assets/common-side/policy/packagedoverrides.
- **REPORT:** frozenSHA/base/worktree/files/source-method/studiedmap/necessityofglue/commands/
  exits/XML/hash/criteria/risks/manualmatrix; source-onlycommit, no mainintegration byauthor.

```sh
JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew test --tests '*USC42*' --tests '*LinkUscConnectionTest' --tests '*NormalPowerGraphTest' --tests '*UYQ21PowerSecurityTest' --tests '*NetworkSecurityTest' --tests '*NetworkSerializationTest' --tests '*RegistryBlockTest' --tests '*MaterialProvenanceTest' --tests '*ModelLoaderTest' --tests '*CableStateCodecTest' --tests '*CDSpyObservationGuiTest' --tests '*CDRadarObservationGuiTest' --tests '*RadarEnabledMessageTest' --tests '*UYK43ModeLifecycleTest' --tests '*UYK44Test' --no-daemon
./gradlew clean test assemble --no-daemon
git diff --check
```

### WP-M2-QA-090

- **OWNER ROLE / MODEL:** distinctread-onlyQA, proposedgpt-6-luna/high; primaryaccepts/integrates.
- **SUBSYSTEM / OBJECTIVE:** independentlydiagnosefullfrozenENG089 scope, source/bytecode/
  actualseams/JDK8/package, no productionrepair.
- **READ FIRST:** fullfrozenENG089/acceptedADR015/ARCH086087088/originalinputs/finalsourceSHA/
  sourceevidence, startup/local/spec/currentbaseline andallfailurehistory; author319notQAresult.
- **SCOPE:** cleanfrozen-sourceQAworktree ONLY docs/reports/evidence/WP-M2-QA-090.md plusignored
  diagnostics/build. No concurrentwriter; allcode/tests/otherreports read-only.
- **DO NOT CHANGE:** code/tests/resources/archive/shareddocs/ADRs/policy/wire/NBT; no fixes,
  game/server/EULA/world/merge/push/agents or unobservednativePASS.
- **ACCEPTANCE CRITERIA:** independentlyrepeatallENG089 criteria; distinguishcodec/fixture/
  static/source/frame fromrealengine/Netty/save/GUI/GL/47kmwireless (deferred). No skippedcontract
  defectbecausegreentests. Native/manualmultiplayer/dedicated/performance NOTRUN untilobserved.
- **VERIFY:** exactfocused/fullJDK8commands; XMLbeforeanyreplay/tasks/hash/changedpaths/
  originalmapping/common-side/SRG/asset/policy/cleanup/orderchecks, per-rowPASSFAILNOTRUN.
- **REPORT:** candidate/base/worktree/model/env/commands/exits/counts/hash/criteria/failure/
  scope/manualrisks, report-onlycommit. Primaryfullreview thenintegration; no productcountadvance.

ManualNOTRUN: oneUSCcreativeentry/fourfacing/multipleinstance/originalicons/staticmodel/unit
collision/drop; White/BlackUSCleg andGray/Blackrelay legs, wrongkindsdontcreate business; actual
UYQNetwork powerON/OFF/CD+LINK known-vsUnknown/privatepanel; near/far/open/reopen/stalereply/
missing/chunk/modeNone/replacement/permission/rate/save-rejoin/F3T/regression. OnlyafterUSERPASS
candidatecouldbe34/50logical/36stacks/19TESRs, notthatmanycomplete businessruntimes.

## Git, limits and stop condition

All48 active-repo worktrees examined; source52f31b1 andfinalQA09c8798 havezero uniquecommits
againstmain. InitialfailedQA4822362 intentionallyone uniquecommit, cleanoldQAartifact retained;
historicalARCH006dirtyrendering/BO005untrackedBO011 andotherindependentbranches untouched.
main5ad9a85 is62commitsaheadofcachedorigin/main, live read-onlyls-remote confirmed d5d5943;
archivecleanmain/remote5b34b25 withoneworktree. No fetch/push/checkout/refcleanup in thisaudit.
Protectedcfg deletionstillstaged; sounds608899f0...845c/mcmoda4d128a0...c1ef unchanged.

Verification: source/note/port/policy/type/asset/Git reads andexactJDK8javap criticalmethods/
bootstrap/hash checks. Original andmappedForgebinary inspected, notexecuted. Reports/newdocs
diffchecks, finalsrc equality andprotectedhashes requiredatcloseout. No fresh319 Gradlerun,
game/server/EULA/world/save/visual/runtimepass or production/test/resource/archivewrite here.
Source files5ad9a85 remainexactsame52f31b1; USER latestpassedpreviousscope only.

RecommendUSER accept ProposedADR015's **local USC installed/connected/power+observedstatus
first, fullwireless later**, withnamedidentity/state/64/96/whitelist/Unknown/static-text exception
andsource-faithful confirmedNBTquirk. IfUSER insteadwantsfullwireless now or yaw-load correction,
preparethatseparatedecision beforecode. Thissinglecontinuation endsatconcreteapprovalrequest.
