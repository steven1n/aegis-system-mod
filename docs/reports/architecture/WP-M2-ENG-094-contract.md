# WP-M2-ENG-094 — Frozen NORMAL Link11 radio-only implementation contract

- **Status:** READY; Accepted ADR-016, USER `同意`2026-10-08.
- **ID / OWNER ROLE:** ENG-094, one scoped Implementation author, requested GPT-6 Sol/high.
- **SUBSYSTEM:** NORMAL sameWorld public Link11 channel +shared radar access/viewers.
- **Baseline:** docs1b52384; production/tests7dfa8ed, accepted34/50/36 stacks/19 TESR;
  prior independent108/341 are inherited, not new wireless tests.
- **Concurrency:** one coupled source worktree, then distinct QA-095 requested Luna/high.
  Primary alone owns docs/integration; no historical peer tasks or concurrent source writers.

## OBJECTIVE

One real two-C&D installed USC/DataLINK11/LINK chain supports Open/Join/Single, one shared
radar producer/track pool, two exact viewer subscriptions/snapshots/deltas and clean retirement.
Original source/studied methods define behavior; ADR-016 defines necessary safety/compatibility
exceptions. No button-only feature, fabricated target, PPI/recording/weapon expansion.

## READ FIRST

Root AGENTS/startup/currentboard/reports, network/gui/radar localAGENTS and network/gui/radar/
forge-lifecycle specifications; Accepted ADR-002/003/011–016, full ARCH-091/092/093 and original
source/note/JDK8 maps. WORK_PACKAGE_TEMPLATE. Archive AGENTS/MIGRATION read-only.
Exact clean inputs relative to ASM-Recovere/decompile_clean/asm:

- datalink/{Link11,Link11Channel,ILink11Member,RadarSystemInfo}.kt;
- machineI/uyk43/{TileUYK43_CD,TileUYK43_LINK}.kt, original NormalNetworkData and Link11Mode;
- network/link11/{SetLink11SettingMessage,RequestLink11Setting,ShowToastLink11ChannelNothing,
  ShowToastLink11ChannelTooFar}.kt, original PacketHandler/TileEntityMessage;
- gui/UYK43GUI LINK nested classes/callbacks, NumericKeypadGuiElement and required WCS button;
- source radar/EntityRadar and radarEntity/server/ServerEntityRadarAccess, matching studied notes;
- original81/82 templates/text. No global Toast/HUD migration.

Bytecode-check suspicious loops/masks. Existing code is not evidence for missing source behavior.
Missing notes are deliberately studied in the evidence reports, not invented or added to archive.

## Sole source ownership — maximum25 production /16 test paths

Allowed production paths under src/main/kotlin/mil/usn/asm:

1. datalink/Link11.kt
2. datalink/Link11Mode.kt
3. datalink/ILink11Member.kt
4. machineI/uyk43/TileUYK43_CD.kt
5. machineI/uyk43/TileUYK43_LINK.kt
6. network/link11/SetLink11SettingMessage.kt
7. network/link11/RequestLink11Setting.kt
8. network/link11/ShowToastLink11ChannelNothing.kt
9. network/link11/ShowToastLink11ChannelTooFar.kt
10. network/Link11ServerSession.kt
11. network/PacketHandlerASM.kt
12. network/ServerPacketSecurity.kt
13. gui/TileModeContainer.kt
14. gui/TileModeSelectionGui.kt
15. gui/UYKModeSelectionState.kt
16. gui/Link11ModePanel.kt
17. gui/NumericKeypadGuiElement.kt
18. gui/newGui/buttons/NCustomGuiButtonWCSB.kt
19. radarEntity/server/ServerEntityRadarAccess.kt
20. TickEventManager.kt
21. AegisSystemMod.kt
22. proxy/ASMProxy.kt
23. proxy/ASMClientProxy.kt
24. network/radar/RadarDataNewMessage.kt
25. network/radar/RadarDataUpdateMessage.kt

Allowed tests under src/test/kotlin/mil/usn/asm:

1. datalink/Link11StateTest.kt
2. datalink/Link11LifecycleTest.kt
3. machineI/uyk43/Link11RadarSharingTest.kt
4. machineI/uyk43/Link11PersistenceTest.kt
5. network/Link11PacketTest.kt
6. network/Link11SecurityTest.kt
7. network/Link11ClientObservationTest.kt
8. gui/Link11GuiTest.kt
9. gui/Link11SubscriberBindingTest.kt
10. network/NetworkSerializationTest.kt
11. network/NetworkSecurityTest.kt
12. gui/CDRadarObservationGuiTest.kt
13. gui/CDSpyObservationGuiTest.kt
14. machineI/uyk43/UYK43Test.kt
15. machineI/uyk43/UYK43ModeLifecycleTest.kt
16. radar/EntityRadarTest.kt

No requirement to touch all. Do not weaken old tests to hide changed physics/wire/layout behavior.
Source report is returned in chat; primary writes implementation docs. Extra paths/architecture
require primary review before edits, including new shared GUI bases or generic track/schema changes.

## Frozen state and restore rules

Current enum/NBT representations stay Single0/Open1/Join2; names/otherkeys unchanged. Original80
uses explicit Open0/Join1/Single2 codec, never current ordinal. Reject wire3/otherbadstates; no
NotConnect enum member or originalnamespace import. Keep original NORMAL21/ACTS33 and83 13/25,
81/82 empty; ACTS rejected for this slice. Bound/trailing/side validation precedes state changes.

Stored CD link11mode/channel may represent existing saved intent while restoration is pending;
membership registry is the authoritative effective state. readNBT retains current raw field parse/
write representation and clears client receipt, records a private restore intent but does not touch
World/maps/access. The first installed NORMAL server reconciliation validates that intent. Until
membership exists, packet80/GUI and producer cannot treat saved Open/Join as actual sharing.
Source save round-trip fixtures remain meaningful without requiring a World in readNBT.

Eligible savedJoin whose master is not yet loaded enters bounded waiting (sameWorld, loadedCD,
validroute/power/quiescence). Save retains the requested current mode/channel while pending;83
returns effective Single0 until promotion, not fakeJoin. Recheck all conditions at promotion.
Missing route/power before first restore keeps private intent until eligible; malformed pair/
collision/cap rejection resolves safely toSingle0, never overwrites a channel. Explicit Single/
mode change/retirement discards wait/intent. GUI notice must not pretend it knows an untransmitted
pending intent. No unbounded timer/retry/thread or saved receipt/state-service field.

## Frozen authorization and finite policies

Dedicated Link11ServerSession is implemented by the existing server TileModeContainer, not generic
mode/power/read permission. Preserve existing mode/Power behavior and GUI ids. Channel eligibility
enrolls an exact LINK/CD/bridge/USC binding on first authorized83 while that actual LINK subview is
available; can support selecting LINK in the existing window before that enrollment. An unbound80
may not enroll. After enrollment, any replacement/mode/World/route invalidity retires that binding;
reopen to bind a new set, no automatic coordinate rebind/elevation. Single cleanup may use the
captured still-installed CD after power/required downstream path is lost; never a replaced CD.

Receipt captures only safe player window/World references before queue; owning server thread checks
same container object/window/World, loaded-before-lookup, exact installed LINK/CD and required path,
NORMAL, allowEdit/canMine on LINK and addressedCD, console<=8 blocks. Open/Join also validate
bridge/USC identity/power/quiescence and target master conditions; read/cleanup don't demand power
ON but do require exact session authority. No global radius bypass, generic fallback or ACTS.

Policies:80 mutation maximum33 bytes/new LINK11_CHANGE action;83 read maximum25 bytes with
dedicated session validation in handler (not generic ServerPacketGuard.canReadTile). No broad
policy invariant rewrite; old80-free policy entries,69/71 bounds/bytes/audiences unchanged.
Each session consumes at most1 authorized mutation and1 read per5 serverticks; close/worldchange/
clock reversal fails closed and clears enrollment/rates. This is not a full network queue budget.

World-identity maps:128 channels/World,64 members/channel includingmaster,256 waiting/World.
Open1..999999, Join0..999999 (0→missingchannel failure), Single0; invalidpairs rejected. Validate
desired operation before releasing oldmembership; collision preserves priorchannel, duplicates
idempotent. Join strict squared originalrange<2.209E9(mastercenter→joininteger), sameWorld only.
Public numeric channel, no hidden listing/password/ACL. No automatic collision retry.

## Access ownership, quiescence and lifecycle order

Original shared pointer/one-master producer is transplanted, with necessary identity guards and
exact access binding. Do not merge local track maps. Open uses any qualified member's local radar
enable to gather all RadarSystemInfo and invoke existing EntityRadar.updateRadar once; Join never
produces again. Preserve Single detection/formation/IDs/IFF and local100/76/SPY/USC observations.
No EntityRadar physics/allocation algorithm change. A private group producer gate must not turn
accepted local getThisRadarEnabled/76 into a group/fresh status.

Quiescent iff no WCS connection, no liContainer entity-bound MissileTargetEntity, no listMissiles,
and no attached recorders in the relevant access. Gate Open/Join/master/wait promotions. Reconcile
on owned CD server onUpdate after parent/currentinstalled check and before radar/autoWCS work;
withdraw on newly nonquiescent/invalidroute/power before normal local workflows. Do not rewrite
launch targets, destroy missiles, mark another member's tracks lost, merge IDs or claim weapons
supported. If an escaped reference requires unapproved weapon mutation, stop and report rather
than inventing cleanup. Dormant LSD/recording UI stays unregistered and untouched.

CD owns an internal access-change subscription surface; common server mode container captures
the exact access it subscribed to and handles rebinding/removal idempotently. Access transition
unsubscribes old handle, swaps pointer, subscribes new with existing50 snapshot. Closing uses the
same stored handle. On CD retire, notify release and clear owned listeners; no global strong
container/viewer registry. Fresh local access on withdrawal; do not clear still-shared access or
reset globaltrack counter via clearRadarData. Existing50/51 shape/rate stays. Permitted edits to
those client handlers are ONLY queued receipt-World qualification and test seam for context reset,
not codecs/audiences/IDs/detection or a new snapshot protocol. No nonce/generation freshness claim.

Transition API/module additions are internal Link11 process/effective-state/reconcile/clearWorld,
CD-owned access notification/clientreceipt, dedicated session interface, and narrow common
ASMProxy81/82 notification hook to client-only active LINK panel. No common packet imports GUI/
Minecraft client classes. No new eventbus, service timer or thread. World unload uses existing
TickEventManager owner; server start/stop uses existing Link11.init owner to retire then clear.

Single/masterclose/requiredloss/modeswap/invalidate/chunk/world/server cleanup removes exact member
and waiting entries; master leaves, followers becomeSingle/freshlocal; no automatic successor.
Retirement works even if World lookup already changed, but must not remove a replacement object.
Delegate parent and Cable lifecycle exactly once; no phase/barrier redesign or extra initialregister.

## GUI and notification scope

Port only original required Start/Opening/Joining controls/random/keypad/Close/Defect from exact
source/notes, adapt to current hosted200x160 LINK child and existingselector. Local form/editing
state is not accepted channel mode; only qualified NORMAL80 supplies LastReceived. Transient
mode/channel/clientapplicationtick clears on directsetter/NBT/invalidate/chunk/replacement.
One83 perchild/CD identity enrollment evaluation, no idle/approachretry/poller. Missing receipt
Unknown, not defaultSingle. No channel directory or server-complete graph/fresh correlation claim.

81/82 restore original empty messages/text but use bounded page-local notice, not fullToast/HUD.
Main-client-thread dispatch through narrow sided proxy; no open LINK page/context→drop; never
change mode or call it request-correlated rejection. Preserve current C&D40/50/90 and all other
selectors/observations/models/icons/OPS/SPS behavior. Source-shaped button palette/input/layout
and long-number/text-fit fixtures required; native fonts/GL separately NOTRUN.

## DO NOT CHANGE

Any unlisted path/docs/ADRs/contracts/resources/archive/decompile_clean, enum order/NBT schema/
registry/GUI ids/69–71/96/50–51 wire or normal sensor/track algorithms, baseCustomTileEntity/
Cable topology/recordingUI/weapon/PPI/ACTS/globalToast. No game/server/EULA/world/migration/
remote push/merge/branchcleanup or additional agents. Preserve user cfg/sounds/mcmod work.

## ACCEPTANCE CRITERIA

1. Exact80/83/81/82 bytes/sides/strictvalidation/originalwire vscurrentNBT codec, server policies;
   no client/GUI linkage common-side, old security/69–71/96 unchanged.
2. Actual dedicated enrolled LINK window→loaded reciprocalCD/bridge/USC; queued window/world/
   identity/edit/range/mode/ACTS/rate denials, no generic mode/power/read escalation or replacement rebind.
3. Real installed two-USC chains plusWhite/Gray/Black, Open/Join/Single/atomicfailure/collision/
   duplicates/128/64/256 caps/sameWorld/strictoriginalrange/wait promotion, no map-only fake test.
4. One actual radar update/shared trackID/pool/snapshot+delta with master localOFF/memberON;
   two viewers migrate andclose exact handles, no duplicateproducer/ghostupdate/global counter reset.
5. Quiescence blocks sharedweapon effects; newly attachedWCS/nonquiet/requiredloss withdraws before
   local workflow, actual invalidation/chunk/mode/world/server cleanup and exactreplacement safety.
6. Current saved0/1/2 representation and deferred restore/wait/save/rejoin semantics tested on
   installed production seams; no readNBT globalmembership/client service or fakeactiveJoin.
7. Required original GUI/input/actions/notice and trueUnknown/LastReceived/entryrequest reset;
   no optimistic state/no unsupportedPPI/recording/wireless inventory/no protectedrow regression.
8. Every behavior mapped to original class/method/note or explicit ADR016 glue; all341 prior
   tests retained, exactpathscope/resources/contract checks, self vsindependent vsnative separated.

## VERIFY

Exact AzulJDK8: /Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home.
Set JAVA_HOME and PATH to this JDK; never JDK25. Run and record focused XML before clean full:

```sh
./gradlew test --tests '*Link11*' --tests '*USC42*' --tests '*LinkUscConnectionTest' --tests '*UYQ21PowerSecurityTest' --tests '*NetworkSecurityTest' --tests '*NetworkSerializationTest' --tests '*EntityRadarTest' --tests '*FormationRadarTest' --tests '*CDSpyObservationGuiTest' --tests '*CDRadarObservationGuiTest' --tests '*RadarEnabledMessageTest' --tests '*UYK43ModeLifecycleTest' --tests '*UYK43Test' --tests '*CableStateCodecTest' --no-daemon
./gradlew clean test assemble --no-daemon
git diff --check
```

Record actual XML suites/tests/fail/errors/skips/exits/tasks/JAR SHA, originalJDK8 bytecode/masks/
enum/source mapping, packagedSRG/common-side/registration/asset checks. Preserve failures honestly.
Tests may need headless send seams; they must invoke actual production transition/guard/producer/
restore/binding closures, not duplicate toy algorithms. Normal Forge packet init/global phases,
native GUI/Netty/Anvil/save/TileTicks/multiplayer/dedicated/performance NOTRUN until observed.

## REPORT

Return chat-only baseline/finalSHA/worktree/requestedmodel+runtimevisibility, exactchangedpaths,
source-method/studied map and each necessary adaptation, commands/exits/XML/tasks/JAR hash,
eight criterion rows, headless boundaries/nativeNOTRUN/risks/architecture questions. Commit only
allowlisted code/tests in source worktree and freeze/stop. Primary fully reviews, then QA095.
