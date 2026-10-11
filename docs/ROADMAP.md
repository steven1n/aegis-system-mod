# Delivery Roadmap

## Status vocabulary

- `COMPLETE`: accepted with evidence.
- `CURRENT`: the milestone receiving new work.
- `NEXT`: ordered but not admitted to active implementation.
- `FUTURE`: direction only; requires later decomposition.

## P3 — New identity + NeoForge 1.21.1 renewal (`CURRENT` isolated environment bootstrap)

2026-10-11 USER authorizes IdeaProjects local environment setup only. ADR022/ENG131 creates
Naval-Systems-Renewal with neutral provisional identity, fixed modern tools and project-local IDEA
settings; verify build separately. Brand/ADR021/ARCH123 and business migration remain gated.
ENG131 now COMPLETE: new source/configdaf4169/reportIDEc70d9b8, author JDK21 clean build and
3environmenttests PASS; major65 and packaged metadata/stdlib confirmed. Native/IDEGUI/independent
QA remain NOTRUN. This is a local environment milestone, not restored gameplay or final branding.
Old main/resources/saves and archive remain unchanged. The next paragraph is the earlier planning
snapshot; its no-new-engineering status is superseded only by this bounded environment step.

USER2026-10-10 requests full product/package/modid renewal and explicitly includes NeoForge1.21.1
with separate execution approval; retain legacy and use new saves first. ARCH122 charter complete:
`projects/PROJECT-RENEWAL-001.md`; ADR021 Proposed. Pelagos Naval Systems/pelagos_naval/
dev.pelagos.naval is the recommended candidate, not adopted. No current source, resources, Gradle,
remote or saves renamed. This planning priority does not qualify or implement a new platform.
Gate order: USER brand/ADR → ARCH123 exact identity/contracts → ENG124 bootstrap/QA125 →
ENG126 rendering/QA127 → ENG128 Cable/ADS/CD/UYQ complete chain/QA129 → ARCH130 reestimate.
Old1.7.10/JDK8 remains runtime reference. NeoForge target JDK21 is scoped to a future approved
new engineering contract, not a global rule change. Full old-save import/new weapon business excluded.
Budget remains static70–120person-days for current-feature parity including contingency, not a deadline.
Do not erase original credits/evidence or silently override ADR003/018; see charter and proposed ADR.

## M0 — Minimum playable runtime (`COMPLETE`)

Delivered: Forge lifecycle and registration, Cable world topology and synchronization, radar detection
and tracks, UYK43/UYK44 mode runtime, WCS/launching-item minimum loop, NBT persistence, packet
security, world cleanup, and repeatable client/server smoke runs.

Acceptance evidence: commits through `10a1d69`; details in `docs/tasks/COMPLETED.md`.

## M1 — Rendering and visual-state fidelity (`COMPLETE`)

Already delivered:

- safe MQO import, Forge adapter, CPU cache, render-thread display lists, and reload disposal;
- real world models/textures for UYK43, UYK44 and six radars;
- direction transforms, SPS-49 scale, OPS-28/SPS-49 rotating parts and smooth interpolation;
- original texture icons retained for handheld, inventory, and dropped items.

Accepted milestone outcome:

- define and implement evidence-backed powered/off/emissive console screen states;
- create a reproducible visual regression scene covering world models, original item icons, rotation,
  and resource reload;
- keep runtime logs free of new model, texture, display-list, and OpenGL failures.

M1 does not include detached render shells for devices whose Block/Tile/runtime is not migrated.

Acceptance evidence: JDK 8 `clean test assemble` passed 173/173 tests at integrated repair
`d8613e0`; the user completed the clean-worktree runtime matrix for UYK43/UYK44 visual states,
Packet 71 rejoin convergence, resource reload, original 2D item icons, GL isolation, and independent
OPS-28/SPS-49 smooth start/stop. Details are in `docs/reports/evidence/WP-M1-QA-003.md`.

## M2 — Player-triggered correctness defects (legacy maintenance baseline)

USER2026-10-10 returns priority to serious functional defects. ARCH114 investigated KI022
ADS–C&D reload / UYQ21 GUI failure; both menu rejoin and full restart reported, seat still mounts.
ARCH114/114-R2 ledtoADR020original+supplement, USER「批准」admitscoalesceddeferred99/cleanup.
ENG115d53be61+distinctQA116289e45c locallyintegrated516abcb; independentJDK8focused43/full
89suites424 pass, rootresource/scope/source/expandedJARentryparityreview. UYK43S35modeinit plus
onefresh99 perinstalledinstance andserver40tickpost-rebuildpendingreply implemented. Actualuser-
save ordering/native wire were not captured; QA117 subsequently received USER FAIL for that build.
ARCH118 then verified cold-loaded Cable raw metadata -1 incorrectly selects White instead of saved
Black2. ENG119 `c8deeeda` restores the original Forge getter; independent QA120 `b008a53` focused45/
full91suites428 passed and source/reports are in local main. KI022 remains PENDING NATIVE RETEST,
not USER product complete. Next is separately authorized same-save menu rejoin/full restart and
ADS/UYQ21 GUI acceptance, not new restoration. Do not bypass guards, replay old graphs, auto-change
saves or infer game/push/reset permission. Actual Netty/S35/Anvil/multiplayer/performance stay untested.
Displaycollision KI024 and future modeling remain separate; no game/push permission inferred.

ASTERsourcecorrection83c8434/independentQA11328/410 locallyintegrated367bbfc/aed4aec. Exacttwo
formalROOTwhite files; no changedorigin/UV/pose/prod/collision. KI023native复验pending, KI024full
displayselection/collision needs separatearchitecture/implementationauthority;0.015testunadmitted.

USER2026-10-09 requests suppliedASTER15/30 plusSM2/SM3/Tomahawk visualdisplayBlocks. ADR019
explicitnonbusiness/no-shell exception onlysixexhibits;source36a06bd/candidate7dac6cb with
independentQA10927/409 locallyintegratede1cd5b3/86a0231. Sixextensions/60OBJ notoriginalcatalog
progress;35/50 retained. USER「通过」2026-10-09 accepts sixexhibits overall; ENG108/QA109/QA110
COMPLETE withscope/attribution limits. Per-stepGL/F3T/rejoin/perf remainsunmeasured; no nextbatch
orKI022fix automaticallystarted, olderbroadOBJmatrix separate.

USER2026-10-09 names UYK_43/SPY_1D_V5, retains missile letters, directs full OBJ game migration.
ARCH104/ADR018 implemented ENG105 source1b51036, independently QA10628/405 and all45 corner
parity/package PASS; locallyintegrated c679c1f/f4b661b/4b5c517.58OBJ/0MQO, runtime23paths.
Nativevisual/GL/rotation/F3T/performance awaitUSER, notproductCOMPLETE. No newbusiness/3D item
icons or KI022 repair; acceptedcatalog35/50 unchanged, remainingmodelassets stillnotbusiness.

USER「验收通过」2026-10-09 accepts local CIWS and original Smoke repair ENG101/QA102/QA103
overall; independent17 focused/397 full JDK8 PASS remains distinct from user feedback.
Accepted catalog35/50 (37 stacks,20 TESR). New P1 KI-022 records ADS–C&D save-rejoin display
failure and UYQ21 replacement unable to restore GUI entry; diagnosis/implementation not started.
This request only registers the defect; no next restoration batch or automatic repair is authorized.

- Restore the original creative-tab catalog before filling the remaining device/item business
  runtimes. Admission is evidence-first: original clean decompilation, bytecode and researched
  documentation define names, variants and behavior; current rewrite code may only preserve
  compatibility or add bounded safety.
- Remove or implement selectable weapon types whose runtime entity does not exist, beginning with
  ESSM.
- Audit every selectable missile/weapon list against registered runtime implementations.
- Close remaining confirmed decompilation defects that can affect reachable gameplay.

Gate: M1 acceptance, unless a player-data or crash severity issue promotes an M2 item.

Promoted correction accepted on 2026-08-31: SPY-1D V5/V6 surface placement, original component
collision/proxy ownership, and multi-instance visual-direction isolation passed at `13e9ad2` with
193/193 JDK 8 tests and user runtime acceptance. This does not admit any audited weapon entry;
weapon work still requires a bounded product choice and architecture package.

Promoted correction accepted on 2026-09-01: topology-derived Cable-to-Cable/device geometry,
component collision/selection, real endpoint communication, reconnect/save/rejoin behavior and the
original fixed Cable item segment passed at `fb30461` with 205/205 JDK 8 tests and product-owner
runtime acceptance. Packet 96/99, NBT, registry, server-authority and signal contracts remain intact.

Priority decision on 2026-09-01: complete the original creative inventory catalog and staged
registration plan before resuming weapon-runtime gap filling. This does not authorize invented
registry names, detached render shells, fake business behavior or new item models. Whether an
original device may be placeable before its business runtime is restored is gated by the active
catalog/architecture packages and explicit product acceptance.

Catalog progress accepted through 2026-10-05: eleven Tier B1 Items at `771e437`, ClearBoard
Tier B2 at `ad3b835`, and NOLQ-2/NORQ-1/ORQ1 at `3192bbd` (ENG-034 / QA-035 independent JDK 8
218/218, overall user product acceptance `通过 继续`). Accepted coverage is 24 of the 46
evidenced logical creative entries, or 26 stacks including Cable variants, not complete business
runtimes. STR/TACAN source `575faf6` and independent QA-038 report `bf78b70` are now integrated:
JDK8 focused 22/22 and full 222/222 PASS, followed by overall user `验证通过` acceptance on
2026-10-06. Accepted manifests expose 26/46 logical entries (28 stacks); all eleven Tier B1 Items
and six Tier B2 devices are accepted. Next work needs a bounded Tier C source/runtime/dependency
audit before choosing the first complete slice; no Tier C implementation is admitted yet.
ARCH-036 and user `保留` named lifecycle approval are complete;
real scheduler/TileTicks and post-EULA dedicated world remain NOT RUN. The user previously approved
ARCH-033's named one-shot placement schedule and existing Cable dirty notification on 2026-10-05;
ARCH-023 now records the bounded exception. No recurring ticking or business runtime is admitted.
No silent omission or automatic generalization is authorized. STR/TACAN follow their own evidence
review; Tier C and missing ESSM/SRBOC icons remain separately gated.

### 2026-10-06 Tier C audit handoff (current M2 catalog priority)

BO-039/040/041 and ARCH-042 completed source/runtime/dependency evidence review for all 18
remaining Tier C Blocks. No new creative entry or production change is accepted. Proposed first
contract: BMD_L/BMD_R, ARCH-043 BLOCKED USER for named registry/save/sync/tick admission, with
original static models and no invented communication or visible rotation. ENG-044/QA-045 remain
unadmitted candidates. Electric has unmatched GUI/link provenance, naval guns/FCS/UYQ21 require
a coupled complete route, and original Mk137/Mk141/VLS gaps require explicit decisions rather
than automatic fixes. The exact 18-entry grouping/order/gates and proposed package chain are in
`docs/reports/architecture/WP-M2-ARCH-042-tier-c-restoration-sequencing.md`. ADR-007 stays unchanged.

User `同意 继续` authorizes preparation of BMD-first ARCH-043 on 2026-10-06. Its exact raw-state/
save/sync/lifecycle/source mapping is now documented with Proposed ADR-008. The final named decision
is not accepted yet; code/creative coverage is unchanged. Shared accepted radar logic and ADR-007
remain untouched. Original validate mapping correction and separate STR material evidence are
recorded without silently changing production code. ENG-044/QA-045 still await named admission.

Subsequent USER `继续` directly after the named ADR-008 handoff accepts the presented contract on
2026-10-06. ARCH-043 is complete; only BMD ENG-044 is admitted, in an independent source worktree,
followed by separate frozen-source QA-045. Current catalog product acceptance remains26/46 until
the new runtime slice is tested and accepted. No other Tier C or STR material fix is included.

BMD source b0929e7 and independent report f672043 are now integrated: separate self/QA JDK8
focused26/26, full229/229 and source/package audits PASS. QA discovery stops before complete
mod/world initialization at eula=false; no client launch or actual game acceptance is inferred.
ENG-044/QA-045 stay QA/PENDING USER for the bounded runtime handoff. Candidate28/46 logical
entries/30 stacks are distinct from accepted26/46/28 stacks. Remaining16 Tier C and2 icon-gated
Items are still unadmitted; no next restoration package runs before this handoff or user direction.

User `通过 清理git的分支 把最新的分支合并到main去` on2026-10-06 closes ENG-044/QA-045
with overall product acceptance; accepted catalog now28/46 logical entries/30 stacks, not full
business runtimes. Prior independent runtime NOT RUN matrix and raw S35/queue/dedicated limits
remain retained. Latest source/report were already in main; OPS-046 confirms this and cleans8
fully merged clean local branch refs, leaving all worktree data and23 independent/dirty branches.
No new feature work, client/test run or remote push is authorized by this maintenance request.

### Current continuation — original constants complete, NORA decision pending

BO047/ARCH049/ENG050/QA051 restored12 proven Material mismatches through11 constructor owners
at1bdd738, independently verified21/21 focused and230/230 full JDK8 tests, integrated with report
d88f3b5. This is scoped source/automated acceptance, not new observed game interaction. Coverage
stays28/46 logical entries/30 stacks; accepted visuals/icons/rotation/geometry and resources unchanged.

Next smallest proposed slice: NORA-1→UYK44 SatelliteTR→C&D normal connected-peer presence.
ARCH048 verifies the original route; ARCH052 / ADR009 is Proposed/BLOCKED USER for canonical
registry, readonly API/dependency, installed lifecycle and ordered Packet96 port record content,
with matching-build-only support proposed. No satellite transmission/GUI is invented. Evidence
completion alone does not admit NORA code, change ADR007, or expose a renderer-only shell.
Remaining16 Tier C devices and ESSM/SRBOC missing icons retain separate bounded gates.

USER `接受` after named ADR009 handoff accepts only NORA's normal connected-presence and exact
compatibility boundary on2026-10-06. ARCH052 child/base lifecycle adaptation and ENG05314 paths
frozen; ENG053 starts then distinct QA054. No new product/runtime acceptance or catalog advance,
and all other Tier C/missing-icon gates remain. No game launch or remote push inferred.

NORA ENG053 source7ded50b and independent QA054 reporte9d62b1 are integrated with separate
focused35/35/full244/244 JDK8 PASS. Candidate29/46/31 stacks/17 TESRs; accepted28/46/30 stacks
unchanged until user runtime handoff. ENG053/QA054 remain QA/PENDING USER, live join/Packet96-mode
ordering/visuals unmeasured. Other15 Tier C and2 icon-gated Items remain unadmitted; next package
waits for this handoff/user direction, not automatic continuation from green tests. No game/push.

USER `通过验收 继续`2026-10-06 accepts NORA QA055 handoff overall; ENG053/QA054/QA055
COMPLETE, accepted29/46 logical entries/31 stacks/17 TESRs. Client2 world entries/save/normal exit
are logged, not per-check visual or raw Packet96/getter/S35/TileTicks/dedicated instrumentation.
Next ARCH056 investigates CIWS full autonomous target/ammo/bullet/impact route as ARCH042 ordered.
No CIWS implementation is admitted before exact registry/API/NBT/Packet/lifecycle decisions;
other15 Tier C/2 icon-gated Items remain unadmitted, no automatic push or invented shell.

### Evidence correction / catalog-first next proposal

BO057 complete original registration/constructor/tab/subitem bytecode reconciliation confirms50
logical entries/52 stacks; historical46 missed3 ammo and LauncherItem. Accepted current29/31 stacks
unchanged, old46-based reports preserved as historical and ADR007 admitted scopes unchanged.
Original remaining21 =15 devices +6 Items (3Ammo +LauncherItem +ESSM/SRBOC). No new identity is
admitted just by corrected membership. LauncherItem has real NBT/fire-request and no constructor
icon; it is not a safe fourth no-op Item or a silently hidden debug Item.

ARCH056/058 full CIWS source study identifies autonomous local firing, unsafe original effect-side
and ticket/sync/audio gates plus incomplete clean/CFR bullet source. It is not an implementation
candidate yet. Primary ARCH059/Proposed ADR010 therefore recommends3 source-complete ammo Items
as catalog-first next slice: original identities/flaticons/31-20-22 limits, no new use/firing.
Named user acceptance required for exact new Item registry surface/count-context correction before
Engineering and independent QA. No generic weapon shell or altered original fire prerequisite.

USER `接受` after named ADR010 handoff2026-10-06 accepts count-context correction50/52 and exact
3plainAmmo registration/constructor slice. ARCH059 COMPLETE, ENG060 starts in clean independent
worktree then distinct QA061 on frozen source. Accepted current29/50/31 stacks; candidate32/50/
34 after implementation remains pending game acceptance. No CIWS/Launcher/fire/recipe/resources/
Packet/NBT/phase changes, no automatic game/EULA/remote push. Other gates unaffected.

Ammo ENG060 source c78950a and report-only independent QA061 b095fd3 are fast-forward integrated:
separate self/QA JDK8 focused28/28/full248/248, original4ctor/staticregistry/package/2PNG checks PASS.
Candidate32/50logical/34stacks vs accepted29/50/31. Both packages QA/PENDING USER RUNTIME,
not COMPLETE; actual creative/order/maxstacks/2Dicons/inertuse/save-rejoin/F3T NOT RUN. No game,
next-device implementation or remote push; current19Blocks/17TESRs/weapon gates unchanged.

USER `通过 继续` after QA0624-part game handoff2026-10-06 closes ENG060/QA061/QA062 with
overall product acceptance; accepted32/50logical/34stacks. Source c78950a unchanged; logs prove
3newItem injections/worldentry/save/normalexit, not separately supplied visual/rejoin/NBT/F3T
measurements or new fulltests. Other15devices +Launcher/ESSM/SRBOC remain unadmitted.
Next ARCH063 attempts scratch invocation normalization +singleclass independent decompilation to
recover CIWS bullet's original missing readable method. No production/source-security changes or
new CIWS admission; original behaviors stay studied separately from future necessary safe adaptations.

ARCH063 completes scratch-only invocation normalization/Java-decompiler readability study while
keeping originalbranch/fields/arithmetic/nullchecks unchanged. Recoveredwholeclass remains
noncompiled, not aCIWS sourcewriter admission. ARCH064 identifies real originalUYQ21power entry,
missing currentcontrol route and numericPowerGUI-ID conflict with acceptedUYK43. Next implementation
awaited USER direction: original-control-first coupled route or expressly permitted local exception.
USER `1`2026-10-06 selects original-control-first. ARCH065/066 evidence is complete and primary
reviewed; ARCH067 synthesizes Proposed ADR011, BLOCKED USER for exact new surfaces. Recommended
first slice is ADS-only original Missile Power affordance in an explicitly limited Entry, actual
seat and connected loaded SPY/surface targets. WCS-only Gun generic Power link is not proven;
do not claim CIWS power readiness. Direction choice is not production admission. No local
CIWS power switch, console-ID renumbering or unapproved protocol/save/lifecycle change.
Catalog32/50/34stacks remains; no new source/build/game/push.

USER `接受`2026-10-07 accepts named ADR011, clearing ENG068's exact coupled installed
UYQ21/seat/ADS/radar Power contract, then distinct QA069. No full launch page or CIWS/distant
protocol admitted; architecture acceptance does not advance product32/50/34 or authorize game/push.

ENG068 source64ccc40/QA069 report e23e315 now integrated atfed3411, same source/resources as
verified candidate. Independent71focused/281full PASS, direct96 inner codec and both-way one-shot
reconnect fixtures PASS; initial271/277 phases retained. QA/PENDING USER RUNTIME for actual native
seat/Entry/Power/remote device state/world/rejoin/F3T checks. Candidate33/50/35 versus accepted
32/50/34, no next weapon/device writer. User resources/index unchanged; no push or game authorized.

USER `要` then `通过`2026-10-07 authorizes QA071 client handoff and accepts the UYQ21 ADS-only
Power slice overall. ENG068/QA069/QA071 COMPLETE; accepted33/50logical/35stacks,18TESRs. Retained
clean runner logs startup/oneworldentry/save/normalexit, runClientexit0; post-exit JDK8 assemble
exit0 is packaging only, not a new281-test run or per-check agent-observed visual/GUI proof.
Other14devices +LauncherItem/ESSM/SRBOC (17logical entries) remain gated. Next proposed work is
bounded CIWS source/authority/sync/ticket/audio admission review before any implementation;
acceptance alone does not admit CIWS, launch pages, WCS-only Power or push. Multiplayer/two-rider/
late-arrival/dedicated/performance remain NOT RUN.

Priority override2026-10-07: USER requests original Cable/device communication, UYK43/UYK44 GUI
and selection state then `继续`. ARCH072/073 evidence COMPLETE; ARCH074/ADR012 BLOCKED USER
for original Gray relay/old White wiring and direct Power removal/retention. These take
precedence over proposed CIWS admission review. First target is existing SPY/SurfaceRadar→C&D→ADS→
UYQ21 chain plus original radio/deselect/state/layout, not a whole Cable rewrite or all unimplemented
mode business. Preserve accepted geometry/icons/safety and original source/notes/bytecode mapping.
Exact source contract follows evidence; new protocol/NBT/API/lifecycle/unsupported actions remain
gated. Removal versus compatibility retention of the current non-original direct Power button
requires explicit product choice. Coverage33/50/35/source281-test baseline unchanged; no game/push.

USER `确认`2026-10-07 accepts ADR012's named original Gray relay/manual old White rewire and
extra direct Power removal. ARCH074 COMPLETE; first frozen ENG0753production/10tests, then QA076.
Original selectors/None/highlight/SPY BitSet and existing radar-chain fidelity only; remaining
CD/LINK/ACTS/status/weapon gates unchanged. No product count advance/new build/game/push from approval.

ENG07592ceec9/independent QA076ac2d73c integrated locally: exact6source/test paths, independent
JDK8 focused81/full53suites289 PASS. Original selectors/None/loaded SPYBitSet and Gray relay only;
ENG075/QA076 QA/PENDING USER RUNTIME,33/50/35 unchanged. Real GUI/input/window/GL/saved-world/
multiplayer/dedicated/performance not measured. Old White-only relay must be manually rewired
Gray/Black by user; no world migration or push. Other pages/devices/weapon gates unchanged.

USER `验收通过 请继续`2026-10-07 accepts QA077 original-selector/Gray-relay handoff overall;
ENG075/QA076/QA077 COMPLETE,33/50/35 unchanged. Logs entry/save/normalexit and package-only
post-exit JDK8 assembly, not independently observed per-check UI/GL/rewiring. Next ARCH078 reads
original CD six-line status/getters and current100/76 freshness, no next source admission. CD/LINK/
ACTS fullpages/business, missing weapons and server/multiplayer/performance qualification gated.

ARCH078 evidence COMPLETE: six CD lines mapped, original powered-SPY gate prevents unqualified
SPY-mode BitSet reuse. ARCH079/Proposed ADR013 BLOCKED USER for radar-only localUnknown/
LastObserved100/76 view; transientreceipt/reset/partialUI acceptance needed, not fresh/correlated
state guarantee. Allotherstatus/routes and qualifiedSPY power deferred. No source/game/push.

USER `同意 继续`2026-10-07 accepts ADR013 radar-only localUnknown/LastObserved, existing100/76,
transientreceipt/reset/partialUI. ENG080 exactscope ACTIVE→independentQA081; no new product count/
game/push or fullsixline/qualifiedCDSPY/status protocol admission. Existing289/userbaseline intact.

ENG080ef07d48/QA081084aca5 nowintegrated: independentJDK8 focused65/full56suites305 PASS;
lastreceived localradar child/Unknown/one-read/reset only. Both QA/PENDING USER RUNTIME;
33/50/35 unchanged, no fullCDSPY/otherbusiness/freshcorrelation/nativegame/push fromgreentests.

### 2026-10-08 one-shot continuation — powered-SPY admission pending

USER `验收完毕` is retained as ENG080/QA081 overall acceptance feedback, not a newly observed
game run or exact runtimeidentity proof; retainedrunner is stillprevious0ef09f9. ARCH082 complete
originalsource/studiednotes/JDK8 gate and actual69/71/96 evidence. ProposedADR014 would add only
NORMAL C&D ConnectedSPY with last-received power gate and client-loaded facingBitSet; defaultfalse,
absentterminal/unresolvedgraph notfakeOFF/empty, no server-complete/fresh correlated promise.
Conditional ENG083/QA084 BLOCKED USER, exact4production/5test maximum; no sourcewriter/game/push.
Existing8-block ordinary71 read and originalassets/security/NBT/graph/life/33/50/35 retained.
LINK/USC42, SPG/VLS/guns/ACTS/PPI andweapon paths remain separate later admissions.

Admission update2026-10-08: USER `继续` accepts the presented ADR014 boundary. Only ENG083
powered-SPY local view/receipt/reset/one-nearby71 is admitted, followed by independent QA084.
Frozen contract requires JDK8 and305 baseline; no product/game/catalog advance or remote push.

ENG08352f31b1/finalindependent QA084-R1 report09c8798 nowintegrated locally. DistinctQA67focused/
full59suites319 PASS; first6c3349c criterion3REJECT despite318green preserved, callbackorder
fixedonlytwo paths then independently repeated. PoweredSPY originalrow/qualified69/loadedBitSet/
one-nearby71/reset only; QA/PENDING USER RUNTIME for nativeGUI/world/transport/rejoin/GL/textfit.
No game/push/fullCD/otherbusiness orcatalogadvance;33/50/35 unchanged. Nextstep authorizedclean
candidate gamehandoff, not new LINK/USC/weapon sourcewriter before userdirection.

USER `通过` afterQA0852026-10-08 accepts poweredSPY localviewoverall, closingENG083/QA084/QA085.
Source52f31b1/independent67/319 andcliententry/save/normalexit separatefromunmeasuredinternals;
33/50/35 unchanged. Nextone-shot11:10 auditpreferentially investigatesoriginalLINK→USC42/CD
connected/powerstate minimumroute, notalreadyadmittedregistry/NBT/Packet/Link11/GUI implementation.

11:10source-firstARCH086/087/088 reviewedCOMPLETE2026-10-08. ProposedADR015 recommendsUSC
originallocalstate/placeable/fullWhite→GrayCD path/authenticatedpower/qualifiedlocalstatus
beforefullwirelessLink11. Newidentity/NBT/64/96finitecontent/whitelist/lifetime/view gate remains
BLOCKED USER; conditionalENG089/QA090 notREADY. Originalstaticmodel/knownnumericquirk retained,
no guessedanimation orfakeDisable. No currentcode/newbuild/game/push;33/50/35 unchanged.

ADR-015 admission update (2026-10-08): USER `同意` approves only the named local USC-42
installed/connected/power/status outcome. Frozen ENG-089 is READY; independent QA-090 waits
for source freeze. Wireless services and other Tier C/weapon entries remain later decisions.
Current accepted coverage remains 33/50 / 35 stacks / 18 TESR; no new runtime acceptance or push.

ADR-015 source7dfa8ed/final QA6a79772 integrated locally at90f9f4c: independent108 focused/
341 full PASS; initial340-green layout rejection retained, author two-file repair independently
repeated. USC local endpoint/power/status only. ENG-089/QA-090 QA/PENDING USER RUNTIME,
candidate34/50/36/19 versus accepted33/50/35/18. Next is authorized clean client handoff, not
automatic wireless/weapon/next-device work, game/world operations or push.

USER `验收通过 继续还原`2026-10-08 accepts USC local slice overall; ENG-089/QA-090 COMPLETE,
accepted34/50/36 stacks/19 TESR. Automatic108/341 and unmeasured native/runtime identity remain
separate evidence; no new candidate game log invented. Next ARCH-091/092 investigate original
wireless Link11 channel/track ownership and GUI/wire authority, then primary ARCH-093 proposal.
No new protocol/policy/save/lifecycle/track identity/wireless implementation is pre-admitted.

ARCH-091/092/093 review COMPLETE: proposed radio-only two-C&D shared-radar/one-producer outcome,
original80 mapping/currentsave compatibility, quiescence and LINK capability/lifecycle gates in
Proposed ADR-016. ENG-094/QA-095 BLOCKED USER; no wireless build/source/game/product result.
Current34/50/36/19 unchanged. Full weapons/PPI/recording/crossdimension/ACTS remain separate.

USER `同意`2026-10-08 accepts ADR-016 radio-only scope. ENG-094 frozen25source/16test maximum
paths READY then independent QA-095; not permission to port full weapons/PPI/recording/ACTS.
Prior341/user34/50/36/19 remains, no new build/game/push/product acceptance from this decision.

ENG094 final9f3315f / independentQA095-R1 finalreportfba459b locally integrated atfbf862b:
distinct JDK8 focused23/132/full71/375 and8source/automaticrows PASS. Earlier684adc/371green
GUIshape rejection preserved and three-fileR1 independently repeated. SameWorld radio-only
Open/Join/Single/sharedradar/exactviewers/restore/cleanup and minimumoriginalGUI are implemented,
not PPI/recording/ACTS/crossdimension/weapons/newdevice coverage. ENG094/QA095-R1 QA/PENDING
USER RUNTIME;34/50/36/19 unchanged. Next is separately authorized clean game handoff for two
USC chains/channel/retirement/restore, not another feature writer or remote push. NativeGUI/Netty/
Anvil/normalFML/globalphase/multiplayer/dedicated/performance NOT RUN, no invented game log.

## M3 — Weapon and missile runtime (`FUTURE`)

BoundedCIWS pilotR3a33fdd3 isnowlocalmain withindependentQA099-R3source+JDK8 49focused/395full
PASS. Newcandidate35/50/37/20 vsaccepted34/50/36/19; ENG098/QA099-R3 QA/PENDING USER RUNTIME,
notfullM3orweaponprogram COMPLETE. ExistingADS-onlyPower/downstreamWCS route, originalautonomous
ammunition/triples/projectiles/presentation andnamedbounds implemented. Nextauthorizedgamehandoff
mustobserve actualfire/hit/cleanup/GUI/save/rejoin/F3T/audio; servervolley/quota/partialcallback/
multiplayer/dedicated/performance stillunmeasured. Noautomaticnext12devices/3Items/push/worldwork.

2026-10-09 USER accepts ADR017: boundedlocalcompleteCIWS pilot admitted, ENG098 READY under
fixed32production/12testpath contract, independentQA099 only afterfrozen completecandidate.
Current milestone remainsM2; this isnot blanketM3/otherweapon/wirelessscope or newruntimePASS.
No source yet;34/50/36/19/old375 unchanged. Agentquota-card automaticuse disabled separately.

Oct9 ARCH097 completes exact CIWS source recovery and ProposedADR017 localcomplete-runtime
contract preparation. Historicalhelper/map/class/source hashes reproduced, helper/map retained;
exactsafechunkloading/serverauthority/IDs/NBT/messages/S35/localownership/exceptions named for
USER decision. This is boundedM3 pilot preparation under currentM2, not blanket M3 admission.
ENG098/QA099 blocked pending AcceptedADR/frozen source;34/50/36/19 andold375 unchanged.
USER separatelyapproved existing9soundnamespacefixesalone5fa91c6; no nativeaudioPASS implied.

Oct9 07:00 ARCH096 evidence completed: smallestproposednextfullCIWS route uses existingADS-only
Powerwindow anddownstreamCD/WCS/typedCIWS, noGunpage orradio weaponexpansion. Originalautonomous
fire/neutral-target/sourcequirks plusnewregistry/NBT/entity/sync/serverauthority/ticket/audio gates
explicit; ARCH097/ENG098/QA099 conditional pendingUSER. NoCIWS code/build/productcount advance;
old375/34/50/36/19 retained, one-shot ends afterdecisionhandoff, notdaily work.

USER `通过验收`2026-10-08 closes radio-only ENG094/QA095-R1 at9f3315f/mainbb5a9c1 overall;
132/375 and nativeNOTRUN retained,34/50/36/19 unchanged. One-shotOct9 07:00 continues ARCH096
originalCIWS communication/control/fullruntime admission review, not broad M3 source approval.
New registry/protocol/save/effects/thread/sound or major product decisions require separate ruling.

- Restore VLS, HML, naval gun, CIWS and missile entity paths in bounded vertical slices.
- Restore associated packet IDs, GUIs, persistence, renderers, and effects with each owning runtime.
- Validate disputed missile parameters against bytecode evidence before implementation.

## M4 — Additional consoles, sensors, and UI (`FUTURE`)

- Migrate `machineI_other`, `machineO`, LSD recording/playback, radar PPI UI, toast framework, and
  remaining device types.
- Treat display-only original devices explicitly as props; do not invent gameplay without a decision.

## M5 — Hardening and extensions (`FUTURE`)

- Performance profiling and optional model pre-baking.
- Recording keyframes and bounded reverse playback.
- IR/thermal guidance, energy/fuel accounting, and other user-approved extensions.

## Milestone admission rule

The primary project owner moves work from `BACKLOG.md` to `ACTIVE.md` only when dependencies,
architecture questions, file ownership, acceptance criteria, and verification are explicit. A future
idea is not permission for an Implementation Agent to begin speculative work.
