# Prioritized Backlog

Items here are not authorized implementation packages. The primary project owner must promote and
fully scope an item in `ACTIVE.md` before implementation or optional subagent delegation. Sections
explicitly marked completed are retained only as historical scope records and are not open candidates.

## Priority 1 — Reachable correctness

Project priority now includes PRJ-RENEWAL-001 planning. ARCH122 charter delivered; brand acceptance,
ADR021 and ARCH123 exact contract are pending. NeoForge1.21.1/new identity implementation is not
authorized by these backlog entries; old runtime/source remains protected.

2026-10-11 separately authorized environment ENG131 COMPLETE: neutral standalone local
Naval-Systems-Renewal/3environmenttests/build PASS, no brand adoption or business migration.
The ENG124 rows below still require final identity/contracts; do not re-dispatch ENG131 or infer full
ADR021 acceptance from environment creation. No remote/client/server/native acceptance yet.

| Renewal candidate | Status / dependency |
|---|---|
| BL-P3-IDENTITY-CONTRACT | BLOCKED USER: choose candidate identity/accept ADR021 → ARCH123 exact mappings |
| BL-P3-NEOFORGE-BOOTSTRAP | BLOCKED ARCH123 + execution approval: ENG124 → independent QA125 |
| BL-P3-RENDER-PARITY | BLOCKED QA125 + exact contract: ENG126 → QA127; OBJ/icon/rotation fidelity |
| BL-P3-CONTROL-CHAIN | BLOCKED QA127 + exact contract: ENG128 → QA129; real Cable/ADS/CD/UYQ behavior |
| BL-P3-FEATURE-PARITY | BLOCKED QA129: ARCH130 measured reestimate then bounded remaining current features |
| BL-P3-OLD-SAVE-IMPORT | OUT OF SCOPE: legacy retained, new target initially new saves; no migration commitment |

Existing correctness backlog below remains historical/open by its own scope; new branding does not fix it.

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-P1-ASTER-REV6 (QA/PENDING NATIVE) | 两款正式rootWhite已本地整合，六类面朝外，独立28/410通过 | KI023/ENG11283c8434/QA1136ba09aa；原点尺寸/UV/pose不变，0.015试验未采用；原生效果待复验，碰撞另KI024 |
| BL-P1-MISSILE-DISPLAY-COLLISION | KI024：让模型上部具有对应选中/碰撞能力，不仅是底座 | 源码确认六款单位底座简化；另需空间代理/生命周期/存档架构门控及用户准入；REV6资产替换不修本项 |
| BL-P1-MISSILE-VISUAL-DISPLAYS (COMPLETE) | USER「通过」2026-10-09 accepts ASTER15/30+SM2Block3B/4+SM3Block1A+Tomahawk sixexhibits | ADR019/ENG108/QA10927/409+QA110normalclientexit; scopeoverallaccept, notper-stepGL/F3T/rejoin/perf; no weaponbusiness/original35/50countadvance |
| BL-P1-OBJ-MIGRATION (QA/PENDING NATIVE) | 45MQO converted +13OBJ byte-renamed;58OBJ/0MQO,23gamepaths, adapter locallyintegrated | ADR018/source1b51036/independentQA10628/405+bitparity PASS; visual/rotation/F3T/GL/performance NOTRUN, not productCOMPLETE; no icon/registry/save/business changes |
| BL-P1-ADS-CD-REJOIN (QA/PENDING NATIVE RETEST) | QA117用户确认旧候选仍失败；ARCH118确认冷加载Black电缆被误读为White；ENG119原版getter修正及独立45/428通过已本地整合 | source c8deeeda / QA120 b008a53；保留ADR020初始化修正及旧43/424、QA117失败历史；新候选两种重进／ADS／UYQGUI未测，不提前关闭；不改存档、布线或GUI权限 |
| BL-P1-UYK-ORIGINAL-COMM-GUI | Restore original UYK43/UYK44 selection/state/layout plus source-backed Cable/device communication, before CIWS | USER priority2026-10-07; ARCH072/073 evidence→ARCH074 exact scope; preserve existing security/geometry/icons, unresolved direct Power UI choice and unsupported-mode/protocol/save/phase gates |
| BL-P1-CREATIVE-CATALOG | Restore every evidence-confirmed original item/device to the ASM creative inventory in bounded batches before filling remaining business runtimes | Requires complete original/current catalog, exact registration/save compatibility, and user/Architect ruling for placeable-but-not-yet-functional devices; no invented shells |
| BL-P1-ESSM | Resolve the historical ESSM entry before restoring any current player-selectable path, by implementing it or explicitly accepting unsupported behavior | Requires audit evidence and user product decision |
| BL-P1-SELECT | Reconcile current player-reachable weapon modes separately from historical UYQ-21 selectable lists and registered runtime support | Requires audit table; protocol changes escalate |
| BL-P1-TCTM | Resolve the historical TcTM entry before restoring a current player-selectable path, by providing a launch/entity path or explicitly accepting unsupported behavior | Requires audit evidence; launch semantics and persistence/network contract require Architect review |
| BL-P1-VLA | Resolve VLA selectable entries and the UYK44 VLA mode against a bounded runtime outcome | Requires ASW target/effect decision and Architect/User acceptance |
| BL-P1-HARPOON-TOMAHAWK | Resolve Harpoon and Tomahawk UYK44 selectable modes against bounded launcher/entity/effect paths | Requires launcher ownership, packet, NBT, and product decision; no detached mode-only implementation |
| BL-P1-GUN-SELECTION | Resolve the four historical naval-gun entries before restoring a current selectable gun GUI, against concrete platform/projectile/fire paths | Requires Gun LI protocol and gun/CIWS ownership decision |
| BL-P1-CIWS (COMPLETE scoped local slice) | ADR017 complete local CIWS source, Smoke repair and independent QA delivered; USER accepts overall QA103 handoff 2026-10-09 | Final source c61baca, independent17/397; broader weapons/wireless/ticket/performance remain separately gated; new ADS rejoin defect tracked as KI-022 |
| BL-P1-COEFF | Recover/verify failed `Coefficients` decompilation before dependent physics work | Bytecode evidence required |
| BL-P1-MATERIAL-MAP (COMPLETE) | BO047/ARCH049/ENG050/QA051 restore12 confirmed original Material values across18 registered Blocks | source1bdd738/reportd88f3b5 integrated; independent230/230 PASS, scoped primary acceptance; actual game impact NOT RUN |

### BL-P1-TIER-C — audited 2026-10-06, not admitted implementation

Latest USER `验收通过`2026-10-09 accepts repaired local CIWS overall (ENG098/ENG101/QA102/QA103).
Accepted catalog now35/50 logical entries,37 stacks,20 TESR, not35 complete business systems.
The accompanying ADS–C&D rejoin / UYQ21 GUI report is separate KI-022; its current repair/retest
status is the priority row above. Older registered-only notes are historical.
Older pending CIWS/count notes below are historical; other12 devices/3 Items remain gated.

CIWS ENG098-R3a33fdd3/independentQA099-R3ffc3ee6 nowlocallyintegrated/source+49/395PASS;
candidate35/50/37/20 awaitsproductruntime, accepted34/50/36/19 stays. LocalCIWS candidategate
isruntime now, notnewmodel-onlyadmission. Other12devices/LauncherItem/ESSM/SRBOC3Items stay
separateevidence/product/compatibility gates; no inventedicons orwirelessweaponexpansion.

2026-10-09 USER `我接受adr017` promotes only complete localCIWS to READY ENG098 under frozen
32production/12testpath contract, then QA099. Newsource stillnotstarted/productcounts unchanged.
This supersedes CIWS USER gate inoldernotes only; other12devicesafterfutureCIWS/threeItems/full
wirelessweapons remainseparate, no broadTierC/weaponadmission or missingicon substitution.

2026-10-09 ARCH097 exactsource recovery/ProposedADR017 nowprepared afterexplicitcontractprep
confirmation. No remaininglost-helper blocker: exacthelper and64-rowmap retained, originalclass/
generated hashes reproduced. Full localCIWS remains BLOCKED USER/finalfreeze;
existing9soundnamespacefixes independentlyapproved andcommitted5fa91c6, notnativeaudioPASS;
other12devices aftera futureCIWS acceptance and3missingItems not admitted. No productcountadvance.

2026-10-09 ARCH096 evidence COMPLETE: recommend complete localSingleCIWS via existingADS Power
window/downstreamCD→WCS→UYK44CIWS, not WCS-onlyGunpage/newlocaltoggle/radio weapons. Exactsource
recovery/registry/NBT/sync/authority/ticket/audio choices BLOCKEDUSER; ARCH097/ENG098/QA099
conditional inARCH096report, no sourceadmission. Current34/50/36/19 andprior375 unchanged.

USER `通过验收`2026-10-08 closes ENG094/QA095-R1 radio-only Link11 overall. Independent132/375/
source9f3315f retained;34/50/36/19 unchanged. Next ARCH096 evidence-only originalC&D/WCS/CIWS
communication/Powerentry/fullammo-projectile closure review scheduledonceOct9 07:00 Asia/Singapore.
Not new CIWS/weapon admission; other13devices/3Items/PPI/recording/fullweapons remain gated.

Latest USER `同意`2026-10-08 accepts ADR-016; ENG-094 radio-only source is READY under frozen
contract, independent QA-095 after source. Other13devices/3Items/PPI/LSD/recording/weapons/ACTS/
crossdimension remain separate. No currentcatalog/game/test/push advance from admission.

ARCH-091/092/093 now COMPLETE evidence. Proposed ADR-016 recommends next NORMAL sameWorld
public radio-only channel/shared-radar slice, with noWCS/weapon refs, original80 wire adapter/
unchangedcurrentNBT, dedicated authority and bounded cleanup. ENG-094/QA-095 BLOCKED USER.
No new catalog/device/PPI/recording/weapon scope or source change; accepted34/50/36/19 unchanged.

Latest USER `验收通过 继续还原`2026-10-08 closes USC local handoff,34/50/36/19 accepted.
Next bounded read-only Link11 ARCH-091 runtime/track ownership and ARCH-092 GUI/wire/security
audits precede primary ARCH-093. Wireless80–83/channel/track/global lifecycle/save/policy/GUI
scope still requires new named approval, not automatic continuation into production code.
Other13 devices and3 Items remain separately gated; no fake SPG/VLS/gun status or missing icon substitution.

Current USC7dfa8ed/final independent QA6a79772 integrated locally,108/341 automatic PASS.
ENG-089/QA-090 pending user native runtime, accepted33/50/35/18 unchanged, candidate34/50/36/19.
Normal DataLINK Forge startup/global publish, native cable/GUI/power/save/rejoin/F3T still NOT RUN.
Do not start full wireless Link11/next Tier C/weapon before this handoff or new user direction.
Initial source-layout rejection remains historical; no resource mixing/world operations/push.

2026-10-08 USER `同意` accepts ADR-015's named USC local connection/power/status slice.
ENG-089 is promoted under the frozen contract, then independent QA-090. Full wireless Link11,
channel/track ownership, other Tier C and missing icons stay deferred. Admission is not product PASS.

11:10one-shotARCH086/087/088 COMPLETE evidence2026-10-08. ProposedADR015 localUSC placeable/
White→Gray relay/poweredendpoint/qualifiedCD-LINK view first; fullwirelesschannel/tracksharing
deferred. ENG089/QA090 BLOCKED USER forcanonicalUSC-42/TileUSC42, fiveNBTkeys/localrawstate,
64CLIENTonly, finite96LINKextra slave/samebuild, exactUSC powerwhitelist/lifecycle/Unknown and
deliberateexceptiontooriginalstaticstaleUSCtext. ConfirmedrawNBT yaw-loadquirk/ANDsync proposed
preserved, staticmodel notgiveninventedspin. No code/build/game/push;33/50/35 unchanged.

USER QA085 `通过`2026-10-08 closes poweredSPY52f31b1/QA09c8798 overall, independent67/319 and
runtimeentry/save/normalexit retainedwithlimits. Next11:10singlecontinuation investigates
minimumoriginalLINK/USC42/CD route as nextcandidate, notREADY source. No fakepresence/power/
count or unadmitted newregistry/packet/NBT/phase;33/50/35 unchanged, no game/push fromschedule.

Final poweredSPY52f31b1/QA084-R1 09c8798 integrated2026-10-08, independent67/319 PASS;
initialQA318green/orderREJECT historyretained, authorR1 scopedtwofiles. Both QA/PENDING USER
RUNTIME, notanother sourcewriter. ActualGUI/world/save/rejoin/network/dedicated/performance
NOTRUN; strongercomplete/fresh/96/farread andLINK/USC/otherCD/weapon gates remain.33/50/35
unchanged, no game/world/push. Nextclean runtimehandoff needs user's launchdirection.

USER `继续`2026-10-08 accepts named ADR014; ENG083 exact4production/5test maximum admitted,
QA084 waits source freeze. Last-received power/loaded-only/Unknown/ordinary8-block71 retained;
no fullCD/LINK/ACTS/otherdevice/weapon/96/protocol/game/push scope from this approval.

Current continuation2026-10-08: ARCH082 read-only evidence COMPLETE; ProposedADR014 requires
USER acceptance for C&D power-qualified loaded-SPY observation, internal69 receipt/reset and
one nearby71 read. ENG083/QA084 BLOCKED, not dispatched. Rawfalse/emptyclientgraph is not
confirmedOFF/server-empty;96 completeness/freshcorrelation andfarreadpolicy remain unexpanded.
Previous080/081 USER `验收完毕` retained as overall feedback, exactruntimeidentity unverified;
retainedrunner stillprevious0ef09f9. No newcode/build/game/push;33/50/35 unchanged.

Latest ENG080ef07d48/QA081084aca5 integratedlocalmain, independent65/305 automatic PASS;
radar-only localobservation child awaitsUSER runtime, notanother sourcewriter. FullCDSPY/other
status/endpoint andfreshcorrelation gates remain;33/50/35 unchanged, no game/worldedit/push.

Latest USER `同意 继续`2026-10-07 accepts ADR013 radar-only observation; ENG0804production/
6test maximum frozen, QA081 aftersource. No current/fresh/correlated guarantee or fullCDSPY/
SPG/USC/VLS/gun/LINK/ACTS service. Othergates/33/50/35 unchanged; no game/world edits/push.

Current CD continuation: ARCH078 COMPLETE, ARCH079/ADR013 BLOCKED USER for local radar-only
Unknown/LastObserved receipt/reset and one100 request. No freshnonce/poller/fake SPG/USC/VLS/gun/
CDSPY. OriginalCDSPY needs received terminalpower; defaultfalse notconfirmedempty. No source writer.

USER QA077 `验收通过 请继续`2026-10-07 closes ENG075/QA076/QA077 scope overall.33/50/35
unchanged; next ARCH078 original CD data/getter/freshness read-only, not ready status/API/protocol
implementation. Full CD/LINK/ACTS/weapon routes and actual multiplayer/dedicated remain gated.

Latest ENG07592ceec9/QA076ac2d73c integrated localmain with81/289 automatic PASS; source original
selector/SPYBitSet/Gray relay now pending USER runtime, not another source writer. Full CD status
(100/76 unknown/freshness), LINK/ACTS/weapon endpoints remain separate gates.33/50/35 unchanged;
no game/EULA/automatic saved Cable rewire/remote push from green tests.

Latest USER `确认`2026-10-07 accepts ADR012 Gray relay/manual White rewiring and direct Power
removal. ENG075 frozen selector/SPYBitSet/existing relay scope ACTIVE, QA076 waits source; no new
catalog/product/test acceptance from approval. Other business/status/API/protocol gates unchanged.

Current priority2026-10-07: ARCH072/07322-mode evidence COMPLETE; ARCH074/Proposed ADR012 BLOCKED
USER for original Gray relay/paired Gray+White Tile info/manual old White rewiring and non-original
direct Power remove/retain. ENG075/QA076 not dispatched. Original selectors/SPY BitSet/radar chain
proposed first; full CD freshness/getters, LINK/ACTS/weapon business later gates. No code/game/push.

BO-039/040/041 reviewed by ARCH-042 account for all remaining 18 Tier C Blocks. Coverage remains
26/46 accepted logical entries (28 stacks), not complete business runtimes. The proposed next
slice is paired BMD_L/BMD_R; ARCH-043 is BLOCKED USER for exact registry, inherited angle NBT/S35,
Tile updates and original state-without-visible-spin admission. Candidate ENG-044/QA-045 are
reserved in ARCH-042 only, not READY. No ADR-007 change or production implementation occurred.

Other bounded gates: Electric seat/link/GUI provenance; UYQ21 + gun/FCS coupled supported route;
LSD multiblock/five-seat/live radar/recording/playback; NORA real peer/consumer; USC Link11/power/
rotation sync; SPG target/missile route; CIWS ammo/projectile; naval guns GunLI/ammo/entity;
VLS init/capacity/SM2-TcTM chain; Mk137 original bypass and Mk141 disabled/null original path.
Missing weapon-variant studied notes require active evidence study, not archive edits or guessed
behavior. ESSM/SRBOC icons remain unresolved and no replacement is authorized. See ARCH-042 for
the count table, original-source/bytecode findings, dependencies, future file ownership and gates.

User accepted the BMD-first contract preparation order (`同意 继续`, 2026-10-06); ARCH-043 and
Proposed ADR-008 now freeze raw state/18f/new-versus-missing-NBT defaults/vanilla S35/explicit
init-time validate/static models/rock material. Named ADR acceptance still required before ENG-044.
Focused read-only Sol/high review found no concrete contract blocker; no build or runtime QA yet.

The later USER `继续` after the named ADR-008 handoff clears only BMD ENG-044 followed by QA-045;
exact original-state/registry/lifecycle admission is accepted. Other listed gates remain pending.

ENG-044 source b0929e7/QA-045 f672043 are integrated with independent229/229 automatic PASS,
not product/game acceptance. BMD pair is pending user runtime handoff; of the18 audited Tier C,
the other16 remain unadmitted. Candidate28/46 versus accepted26/46 is explicit in BUILD_STATUS;
do not promote NORA/CIWS/STR repair or a protocol path merely because the current code compiles.

Later overall USER `通过` on2026-10-06 accepts the BMD slice: current accepted catalog28/46
logical entries/30 stacks. Remaining16 Tier C devices and2 icon-gated Items still need their own
bounded admission. Branch cleanup does not revive old rejected candidates or admit the next slice.

Current continuation2026-10-06: Material audit/correction BO047/ARCH049/ENG050/QA051 is complete
at source1bdd738/reportd88f3b5;12 original constants restored, independent230/230 PASS, no catalog
advance or new game acceptance. NORA ARCH048 evidence is complete; primary ARCH052/ADR009 is
Proposed/BLOCKED USER for the original normal C&D peer/presence route (no satellite payload/GUI),
canonical identities, readonly dependency/API, lifecycle/ordered port records and matching-build-only
support boundary. No NORA implementation is READY. Other16 Tier C and2 icon-gated Items remain.

Named USER `接受`2026-10-06 accepts ADR009 after handoff, clearing only NORA ENG053/QA054
under ARCH052 exact lifecycle and source ownership freeze. Other devices/items remain gated.
Architecture admission does not change product catalog28/46 or prove live connection/visual PASS.

ENG053 source7ded50b/independent QA054 reporte9d62b1 now integrated with self/QA35/35 focused,
244/244 full JDK8 PASS. NORA remains QA/PENDING USER RUNTIME: candidate29/46/31 stacks, accepted
28/46/30 stacks. Other15 Tier C and2 icon-gated Items remain unadmitted; no other runtime slice
begins before this handoff/user direction. Live Packet96-mode reply ordering and visuals NOT RUN.

USER `通过验收 继续`2026-10-06 closes NORA handoff: accepted29/46 logical entries/31 stacks,
not new per-check/internal instrumentation. ARCH056 CIWS read-only source/JAR/study investigation
starts next, target→aim→fire→ammo→bullet impact/cleanup complete route; no current CIWS source
or other Tier C implementation admitted. New compatibility/security/lifecycle gates require named
architecture/user disposition, no renderer-only or generic empty Tile catalog exposure.

ARCH056/058 complete source/JAR/CFR investigation leaves full CIWS gated, not READY. BO057 source-
corrected original target50/52 includes3Ammo +LauncherItem excluded by old46 report; accepted29/
31 stacks unchanged, old ADR007 scopes not expanded. Primary ARCH059/Proposed ADR010 BLOCKED USER
for3 original plain ammo Items as next catalog batch. LauncherItem NBT/fire/icon, ESSM/SRBOC and
15devices remain separately gated. No new source/QA/game/push from evidence reconciliation.

Subsequent named USER `接受`2026-10-06 accepts ADR010: only3 original plain Ammo Items are now
ENG060/QA061 admitted under ARCH059 exact6-path scope. Corrected50-entry target adopted, current
29/50/31 product acceptance unchanged; Launcher/CIWS/3otherItem/15device gates remain. No code or
runtime PASS inferred from decision, no resource/Packet/NBT/weapon change or remote push.

ENG060 c78950a / independent QA061 b095fd3 now integrated with separate28/28focused/248/248full
JDK8 PASS, no production QA fix or extra exposure.3Ammo source candidate32/50/34stacks versus
accepted29/50/31; both packages QA/PENDING USER for creative/icon/stack/save/rejoin/F3T handoff.
No next source package/game/EULA/remote push automatically admitted; CIWS/Launcher/Icon gates retained.

Later USER `通过 继续`2026-10-06 accepts3Ammo QA062 handoff overall: accepted32/50/34stacks,
not per-check/internal instrumentation. ENG060/QA061/QA062 COMPLETE, no new weapon or remote
scope. ARCH063 single bullet invocation normalization/decompiler evidence starts next; source
readiness and CIWS registry/authority/sync/ticket/resource decisions remain separate user gates.

ARCH063 scratch source-readability investigation COMPLETE; no compiledCIWS method/admission.
ARCH064 direction resolved by USER `1`2026-10-06: restore original UYQ21 Power page/C&D reachable
power graph before CIWS, no local-switch exception. ARCH065/066 prepare runtime/seat and GUI/
remote-authority contracts using existing powered targets first. Original Power9/current UYK439
collision, exact new registry/save/entity/packet/lifecycle surfaces require Proposed ADR011 before
UI code. ARCH065/066 complete reviewed evidence, ARCH067 BLOCKED USER: ADS-only restricted
Missile-header Power slice, loaded-radar targets, transient-seat and narrow two-IPower/security
glue. WCS-only Gun generic Power link not proven; no CIWS readiness or new distant status protocol.
Other CIWS authority/ticket/sync/audio gates remain. Accepted32/50/34 unchanged.

Named USER `接受`2026-10-07 accepts ADR011: ENG068 coupled Control/Seat/ADS/loaded-radar
Power implementation promoted, QA069 waits for source freeze. All other UYQ pages/CIWS/weapon/
new distant-status gates remain; no catalog product acceptance or remote push from this approval.

Later source64ccc40/independent QA069e23e315 integrated,71/281 automated PASS; coupled Control
candidate awaits USER runtime, not another source scope. No additional device admitted before
handoff/direction. Source39-path/96/reconnect evidence and logical/performance/native/nonce/71
limits remain explicit. Accepted32/50/34 unchanged, candidate33/50/35 only; no remote push.

USER `通过` after QA0712026-10-07 accepts only UYQ21 ADS/loaded-radar Power:
ENG068/QA069/QA071 COMPLETE, accepted33/50logical/35stacks. Remaining14devices and3Items
(LauncherItem/ESSM/SRBOC) unadmitted. CIWS bounded source/authority/ticket/sync/audio review is
the proposed next step, not READY implementation. No new weapon/page/protocol/resource/push
scope; multiplayer/dedicated/performance unmeasured.

### BL-P1-CABLE-VISUAL-CONTINUITY — completed 2026-09-01

Accepted through `WP-M2-ARCH-010`/`ENG-012`, ADR-005, ADR-006 and the final
`WP-M2-ARCH-018`/`ENG-020`/`QA-021` chain. The retained definition below records the delivered scope;
it is not an open backlog item. Final code baseline is `fb30461`, with 205/205 JDK 8 tests and
product-owner runtime acceptance.

#### Required coverage

1. **Cable-to-Cable join:** derive the visible center plus one arm for each connected direction
   from the current six-neighbor physical topology. Exercise disconnected, connected, and
   four-way/five-way/six-way junctions. Four-way and five-way cases are subsets of the six-way
   direction set; the historical renderer explicitly iterates all `EnumFacing` values.
2. **Cable-to-device join:** cover the endpoint segment between a cable and a neighboring
   `ICableConnectableTile`, including connected and disconnected states. The historical contract
   used `getCableExtendedLong(side)`; the current `ICableConnectableTile` interface does not
   expose that visual contract, so its replacement or preservation requires an Architect ruling.
3. **Collision and selection:** make rendered connection geometry agree with ray selection and
   collision behavior, including removal/disconnection and all six directions. Do not treat a
   render-only arm as sufficient.
4. **Client state:** use state derived from authoritative current topology. The current
   `CableConnectionSync`/Packet 96 path synchronizes cable-device port connections, while
   `CableConnectionMaker` and `WorldCableConnectionResolver` own physical six-neighbor and
   reachability semantics. Any new client data, packet payload, NBT, or discriminator requires
   an ADR/Architect approval; do not infer or alter topology to serve rendering.
5. **Lifecycle and item view:** verify resource reload leaves no stale renderer/display-list
   state, and preserve the original three metadata item variants and their inventory/hand/drop
   views. A missing current cable renderer must not be papered over by changing registration or
   item semantics without approval.

#### Evidence and current-file inventory

Current implementation/topology inputs are
`src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:20-73`,
`src/main/kotlin/mil/usn/asm/cable/CableNetwork.kt:38-154`,
`src/main/kotlin/mil/usn/asm/cable/CableConnectionResolver.kt:40-77`,
`src/main/kotlin/mil/usn/asm/cable/CableInterfaces.kt:14-24`,
`src/main/kotlin/mil/usn/asm/cable/serializer/CableConnectionSync.kt:14-76`,
`src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt:60-61`,
`src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:99-100`,
`src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt:31-56`, and
`src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43.kt:115-121`.
Relevant regression inputs are
`src/test/kotlin/mil/usn/asm/cable/CableTest.kt`,
`src/test/kotlin/mil/usn/asm/cable/serializer/CableStateCodecTest.kt`,
`src/test/kotlin/mil/usn/asm/cable/serializer/CableWireFormatTest.kt`, and
`src/test/kotlin/mil/usn/asm/network/CableConnectionPacketTest.kt`.
Historical evidence is
`/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/block/cable/RenderCable.kt`,
`/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/block/cable/BlockCable.kt`,
and `/Users/akiyama/IdeaProjects/ASM-Recovere/docs/cable/cable.md`.

#### Architect gates and QA

The Architect ruled local world derivation with no topology/protocol authority change, accepted the
read-only endpoint-extension capability, and restored the original fixed Cable item renderer as a
narrow evidence-backed exception. QA verified the automated, startup and user runtime matrix; no
cosmetic state creates or changes a Cable connection.

## Priority 2 — Runtime vertical slices

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-WPN-VLS | Restore one complete VLS vertical slice: Block/Tile, launch state, entity, packets, GUI, persistence, renderer | Missile type evidence and protocol ownership |
| BL-WPN-GUN | Restore naval gun/CIWS control loop and entities | GunLI contract and targeting acceptance |
| BL-MSL-SM3 | Add SM-3 runtime and validated flight parameters | Parameter ADR; do not infer masked constructor values |
| BL-MSL-ESSM | Add ESSM runtime and short-range maneuver behavior | Product decision and physics specification |
| BL-MSL-SM2-BLOCK4 | Add SM-2 Block 4 runtime and validate its simplified/current flight model | Parameter evidence/ADR; no enum or packet changes without approval |
| BL-MSL-SRBOC | Resolve SRBOC's defined-but-unreachable placeholder against a countermeasure runtime decision | Countermeasure ownership and effect specification |

## Priority 3 — Consoles and presentation

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-UI-PPI | Restore LSD/PPI radar GUI foundation | GUI specification and client data contract |
| BL-UI-TOAST | Restore toast framework after shared GUI primitives | `newGui` ownership decision |
| BL-DEV-IOTHER | Restore `machineI_other` devices with original interaction semantics | Per-device evidence package |
| BL-DEV-MACHINEO | Restore remaining `machineO` props/functional devices | Classify prop vs functional behavior first |
| BL-RENDER-OBJ | Add remaining OBJ/device renderers with their owning runtime | No detached render shells |

## Priority 4 — Hardening and extensions

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-PERF-MQO | Profile startup and decide whether MQO pre-baking is justified | Measurement and performance ADR |
| BL-REC-KEYFRAME | Bound reverse recording playback with periodic keyframes | Recording-format ADR/migration |
| BL-EXT-THERMAL | Add IR/thermal signature and guidance model | User-approved gameplay specification |
| BL-EXT-ENERGY | Add missile fuel/energy accounting | Physics architecture and save/network impact |

Detailed reverse-engineering evidence and older P0–P7 notes remain in the companion `ASM-Recovere`
repository. Copying an old checkbox here does not make it implementation-ready.
