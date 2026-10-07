# WP-M2-ARCH-082 — C&D powered-SPY receipt and loaded-peer contract

- **Date:** 2026-10-08, one-shot 02:00 Asia/Singapore continuation.
- **Status:** COMPLETE evidence / dependent implementation BLOCKED USER on Proposed ADR-014.
- **Owner:** primary Architecture / Evidence; no subagent, independent implementation QA or model
  override dispatched. Primary runtime is inherited, not claimed switchable.
- **Baseline:** main `870c0c76b0bd09b64c5d65bb6e6e8672de7d0d36`; production/test tree identical
  to frozen ENG080 `ef07d48132cbb0ff2fc7c779b8ea67ab45d5ada5`.

## Authority, evidence and user acceptance attribution

Root startup documents were reread in full, including historical ACTIVE/BACKLOG/COMPLETED/build/
known-issue records; GUI/network local rules, GUI/network/lifecycle specifications, ADR002/003/
011/012/013 and ARCH078/079 govern this audit. Archive AGENTS/MIGRATION are evidence-only;
their historical peer-dispatch wording does not supersede current single-primary ownership.

USER `验收完毕` reports overall acceptance of the previous delivery. This is retained as user
feedback, not relabeled as a newly observed game run. Retained QA054 runner is clean, detached
`0ef09f94a77d0b20a93ba6a16b932c61c5886339`, still the previous selector/relay source. Its latest
log SHA256 remains `2b0d7a6587a5c355743a61c1a0bc3778f15fb2c1b70b00b97808681adb35a155`.
No ENG080 launch, per-check measurements or exact user-tested runtime identity were captured by
the primary. This does not dispute the user's acceptance; it limits attribution and release claims.
Independent QA081 focused65/full305 is inherited evidence, not rerun here. Catalog stays33/50
logical entries/35 stacks,20 registered Blocks including hidden HitBox/18 TESRs.

## Original source and studied-note mapping

Original binary `ASM-Recovere/original/ASM.jar` SHA256:
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
JDK used for disassembly is Azul/Zulu `1.8.0_502` at
`/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.

All archive paths below are relative to `/Users/akiyama/IdeaProjects/ASM-Recovere`.

| Behavior | Exact clean source / original method | Studied note / fresh bytecode evidence |
| --- | --- | --- |
| C&D text/layout | `decompile_clean/asm/gui/UYK43GUI.kt`, CDElement constructor; `UYK43GUI$CDElement$$special$$inlined$apply$lambda$2.kt` | `reading_material/gui/UYK43GUI.md` CDElement; lambda2 `invoke(): String` offsets7–38 appends `Connected SPY : ` plus CD getter's BitSet; child(0,10), white16777215 |
| NORMAL power gate | `decompile_clean/asm/toolStruct/NormalNetworkData.kt`, `spy1DAng`, source155–162 | `reading_material/toolStruct/NormalNetworkData.md` same getter; JDK8 `getSpy1DAng`28–60: missing or false→new empty BitSet; true→terminal getter. Bootstrap19=getPower,22=getSpy1DAng |
| CD data selection | `decompile_clean/asm/machineI/uyk43/TileUYK43_CD.kt`, `getAsmNetworkData`443–469, `getSpy1Dang`508–509, spyPort declaration/getter | `reading_material/machineI__uyk43/TileUYK43_CD.md`, network-data selection and folded getter; ACTS network is separate, not silently NORMAL |
| Facing projection | `decompile_clean/asm/machineI/uyk43/TileUYK43_SPY1D.kt`, `spy1DAng`97–106, four spy1dPorts; binary `$spy1DAng$1` | `reading_material/machineI__uyk43/TileUYK43_SPY1D.md`, same field/getter. JDK8 terminal getter0–20→mapNotNull/bitSetFromIndices; lambda8–36→otherPeer/metadata, Bootstrap3=`func_145832_p` |
| Set semantics | `decompile_clean/asm/toolStruct/KotlinUtil.kt`, `bitSetFromIndices`259–269 | Additional method study here: JDK8 helper9–77 builds BitSet, loops indices, sets bit true; duplicates collapse, no numeric count. Existing ARCH072/078 maps retained |
| Initial power read | same SPY source `initEntity`109–115 | Same SPY note; JDK8 init20–49 sends RPower only remotely. Original direct Cable registration is not recopied over current base-owned registration |
| Read/reply | `decompile_clean/asm/network/tileSync/RPowerMessage.kt`, Companion.onMessage28–43 | `reading_material/network__tileSync/RPowerMessage.md` read in full; JDK8 server side16–23, IPower34–38, PowerMessage reply135–158 |
| Boolean apply | `decompile_clean/asm/network/tileSync/PowerMessage.kt`, write/read/Companion.onMessage | `reading_material/network__tileSync/PowerMessage.md` read in full. Original body Boolean; existing guarded/main-thread implementation is retained, not unsafe original immediate lookup/global broadcast |
| Saved power | same SPY source write/read NBT | Same SPY note: only original `power` Boolean; no receipt field. NBT value is not proof a Packet69 was applied in this client context |

**CONFIRMED:** Original CD facing data is terminal-power-gated. The already restored SPY-mode
line deliberately is not gated that way. Reusing it directly for CD would be incorrect.
Original helper does not filter malformed metadata; proposed current GUI rejects indices outside
0..3 as unavailable instead of allocating/claiming a valid face. Live-world metadata preserves
accepted KI008 fixes, not the original potentially stale Tile metadata cache.

Original SPY setter was also inspected: it constructs its watcher message before writing the new
power field (setPower offsets25–56). No repair or transplantation of that ordering is admitted.
Current server Power69's authoritative reply behavior and current SPY propagation stay unchanged.
This is original-source evidence, not a reproduced current runtime defect.

## Current actual path audit

Current paths are under `src/main/kotlin/mil/usn/asm/` in the active repository.

1. `machineI/uyk43/TileUYK43_CD.kt`: Gray master spyPort resolves the existing terminal's cdPort.
   No new CD domain getter or common graph API is needed for a GUI-private projection.
2. `machineI/uyk43/TileUYK43_SPY1D.kt`: four existing slave ports, power defaultsfalse. Setter
   propagates power to connected arrays. NBT read uses that setter; installed init calls parent
   then existing71 once remotely. No received-power marker exists. Preserve geometry/detection/
   horizon/array-center compatibility fix, NBT and existing power propagation.
3. `network/tileSync/PowerMessage.kt` owns BOTH Power69 and RPower71 classes (no separate current
   RPowerMessage.kt). 69 is CLIENT+SERVER,71 SERVER-only in PacketHandlerASM registration; stale
   reserved-map comment is not authority for a CLIENT71 registration.
4. Outside authenticated UYQ sessions, server71 schedules, calls canReadTile and requires loaded
   target and distance squared≤64 from target center. Opening CD does not create a UYQ session
   or authorize far targets. ADR011's authenticated seated graph scope is not a general read bypass.
5. Client69 currently queues a lookup and sets any rich IPower, but only exact UYQ path tests
   receipt-world identity. New NORMAL SPY qualification must be explicit and subtype-specific,
   not a broad change to other power consumers or C2S authority.
6. `KotlinUtil.kt` currentWorld is declared non-null yet returns Minecraft.theWorld on client;
   world absence can throw. Safely capture only nullable receipt-world identity before queueing.
   World/Tile/clock lookups stay on the client thread, with blockExists before getTileEntity.
7. `cable/serializer/CableStateCodec.kt` disconnects existing graph then restores matching records
   in two phases. Target lookup may return null; unknown records are skipped. There is no retained
   per-Tile receipt/completeness flag distinguishing initially empty, server-empty and unresolved
   unloaded peer. 96 has packet assembly ID, not a power-sample/GUI/Tile-generation correlation.
8. `CableConnectionSyncClient.receive` resolves client Tiles by coordinates; queued96 has no
   receipt-world capture. This audit does NOT enlarge scope to fix shared96. View must describe
   its current installed, loaded local projection, never server-complete/fresh topology.
9. `gui/UYKModeSelectionState.kt` existing helper drops unloaded/foreign/invalid peers and uses
   cached Tile metadata. That acceptable SPY-mode helper cannot prove CD power or a complete empty
   set. Keep it unchanged for SPY; use a separate strict CD projection with live world metadata.
10. `tileentity/CustomTileEntity.kt` owns deferred one-time registration and unregister-on-invalidate;
    inherited chunk hook does not establish graph retirement. New SPY receipt reset delegates
    unchanged hooks; it is not permission to redesign common Cable/Tile lifecycle.

## Proposed minimum view — INFERENCE, requires ADR014 user acceptance

Add the original white `Connected SPY : <BitSet>` at CD child(0,10), screen-local(170,40),
while preserving existing radar warning(170,90), selectors, SPY-mode view and all original assets.
Move only non-original radar support annotations as needed to avoid overlap within the200×160
child. Native text fit/appearance is NOT RUN and must be part of later manual acceptance.

| Qualified local context | Proposed view | Claim deliberately excluded |
| --- | --- | --- |
| Missing/disabled/dangling/unloaded/wrong-world/wrong-mode CD→SPY relation | Unknown / unavailable | Not original server-confirmed missing terminal; not automatic{} |
| Live reciprocal CD↔SPY, but no qualified69 marker, clock reversed/unavailable or local setter/NBT reset invalidates receipt | Unknown power | Rawfalse/true/NBT is not a reply |
| Same live relation, last applied NORMAL69=false | `Connected SPY : {}`; explicit last-received powerOFF and application age | Does not mean no connected arrays; emptiness follows original power gate only |
| Same live relation, last applied NORMAL69=true and ≥1 valid loaded connected array | BitSet from live metadata of qualifying loaded peers; label loaded local projection +last-received power/age | Not a complete server inventory or simultaneous power/topology sample |
| true but no qualifying arrays, any retained connected peer invalid/unloaded/foreign/replaced, invalid metadata or lookup failure | Unavailable / unknown; no confirmed empty set | Missing client graph cannot prove server-empty. Null ports may still omit unloaded targets, so even nonempty result retains loaded-only scope |

Peer checks include accepted reciprocal connection/from/to identity, same remote world, installed
CD/terminal/arrays, expected SPY subtype/mode, loaded checks BEFORE lookup and metadata0..3.
Do not follow physical Cable arms, run topology search, force-load or treat power setter as a read.
The fixed four-slot projection is bounded. No new Packet96 completeness marker or shared API.

### Qualified power observation and reset

Propose private/internal `PowerObservation(value, appliedClientTick)` on exact SPY terminal,
defaultnull/Unknown, excluded from NBT. Only successful NORMAL69 on current loaded installed
remote SPY subtype records it AFTER legacy power setter succeeds. Failed clock clears old marker
while retaining valid legacy apply; failed context/replaced Tile must not mutate/qualify new state.
Every direct/local/NBT power setter clears prior receipt, even if value is unchanged, so a previous
message cannot certify a later unobserved local assignment. Record after packet setter avoids
clearing the newly qualified receipt. Construction/readNBT/invalidate/chunk-unload/replacement
clear it; unchanged parent hooks are delegated, no extra registration/unregistration/tick owner.

Specialize NORMAL SPY client69 only. ACTS-addressed legacy handling and other rich IPower/UYQ
cases retain existing behavior but never create this NORMAL observation. Server69/71, guards,
policy/audience/codec/payload/IDs and common currentWorld extension remain read-only.
Power69 apply must safely capture receipt-world only off-thread, resolve loaded Tile and capture
identity on owning client thread, re-resolve before application and qualify only that installed
instance. No retained world reference in the primitive marker or new global cache.

Same-coordinate old reply received after replacement or before first safe lookup cannot be
identified without a generation/nonce. Reopen can retain an aged observation on the same Tile;
replacement startsUnknown but a later old reply may become LastReceived. Age is application age,
not server sample/transit age. Power and graph can be independently old. UI must not say current,
fresh, synchronized, complete readiness or request-correlated.

### One bounded existing71 request, no radius extension

Retain SPY's original one-shot init read. Propose additionally at most one71 per CD-child entry /
exact installed CD+resolved terminal identity pair, cleared on child exit/close/replacement.
If the terminal arrives later while the child is open, its first valid identity may be handled
once; ordinary redraws/idle ticks do not send repeatedly. On first eligible identity evaluation,
send only if client-loaded and within existing eight-block target-centered bound. An out-of-range
identity evaluation sends nothing and requires reopen to attempt again; moving around is not an
automatic retry loop. No local power mutation, UYQ session bypass, timer, polling or retry.
Client eligibility is only a send filter; unchanged server71 remains the authority. No reply and
no prior marker→Unknown; previous marker remains only last-received with age.

## Conditional work packages — RESERVED / BLOCKED, not dispatched

### WP-M2-ENG-083

- **OWNER ROLE:** scoped Implementation; primary owns docs/integration.
- **MODEL / REASONING:** proposed gpt-6-luna/high, not an actual dispatched runtime.
- **SUBSYSTEM:** NORMAL powered-SPY local observation only.
- **OBJECTIVE:** restore one source-shaped power-gated CD facing line with truthful unknown/loaded limits.
- **READ FIRST:** all ARCH082/ADR014 inputs, accepted prior ADRs, exact original methods/notes/
  JAR evidence above; startup/local/spec rules; final bounded contract after user acceptance.
- **SCOPE:** exactly four production paths: `gui/TileModeSelectionGui.kt`,
  `gui/UYKModeSelectionState.kt`, `machineI/uyk43/TileUYK43_SPY1D.kt`,
  `network/tileSync/PowerMessage.kt` under src/main/kotlin/mil/usn/asm.
  Up to five test paths under src/test/kotlin/mil/usn/asm:
  new `gui/CDSpyObservationGuiTest.kt`, `machineI/uyk43/SPYPowerObservationStateTest.kt`,
  `network/SPYPowerObservationMessageTest.kt`; CD-only regressions in existing
  `gui/CDRadarObservationGuiTest.kt` and `gui/UYKModeSelectionGuiTest.kt`.
  Clean implementation worktree created only after user admission. No source branch exists yet.
- **DO NOT CHANGE:** all other code/tests/resources/archive/docs/accepted decisions; server69/71,
  shared96/graph/lifecycle/context, NBT keys/names/registration, ACTS/otherpower contracts/radar
  physics/icons/models/OPS28/SPS49; no merge/push/game/EULA/world or source fixes outside this map.
- **ACCEPTANCE CRITERIA:** exact source mapping and explicit safety adapters; actual packet apply
  seam/reset and actual GUI-request/projection closures tested, not standalone formatter only;
  truth table above, peer/receipt/clock/identity/lifecycle/no-poll/range/codec tests; existing305
  regressions retained, native GUI/world separate pending. Any extra path returns to architecture.
- **VERIFY:** proposed exact commands below, XML suites/tests/failures/errors/skips, tasks/exits,
  source/asset/common-side/package/scope/diff checks and final JAR SHA256. No dirty-main build.
- **REPORT:** frozenSHA/base/worktree/exactpaths, original method/note mapping, necessary glue,
  commands/exits/totals/hash/criteria/risks/manual matrix; local scoped source commit only.

```sh
JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew test --tests '*CDSpyObservationGuiTest' --tests '*SPYPowerObservationStateTest' --tests '*SPYPowerObservationMessageTest' --tests '*CDRadarObservationGuiTest' --tests '*UYKModeSelectionGuiTest' --tests '*RadarEnabledMessageTest' --tests '*NetworkSerializationTest' --tests '*NetworkSecurityTest' --tests '*UYQ21PowerSecurityTest' --tests '*CableStateCodecTest' --tests '*UYK43ModeLifecycleTest' --no-daemon
./gradlew clean test assemble --no-daemon
git diff --check
```

### WP-M2-QA-084

- **OWNER ROLE:** distinct read-only QA; proposed gpt-6-sol/high, not dispatched.
- **SUBSYSTEM / OBJECTIVE:** independently diagnose frozen ENG083 original/runtime seam/scope
  and regression evidence; no repair or auto product acceptance.
- **READ FIRST:** full input list/accepted ADR014/frozen source contract/source report/diff.
- **SCOPE:** clean exact-source QA worktree, generated build diagnostics and ONLY
  `docs/reports/evidence/WP-M2-QA-084.md`; primary shared ledgers/integration.
- **DO NOT CHANGE:** all code/tests/resources/archive/ADRs/shared docs; no source fix/refactor,
  game/EULA/world manipulation/merge/push/agents or unobserved runtime PASS.
- **ACCEPTANCE CRITERIA:** independently repeat truth-table/real applier/GUI-request/reset/codec/
  guard and peer fixture checks, source-to-bytecode/package mapping and full JDK8 baseline;
  per-row PASS/FAIL/NOT RUN with nonce/topology/range/manual limits retained.
- **VERIFY:** repeat exact ENG083 focused/full commands; record XML directly before any focused
  replay overwrites it, artifacts/tasks/exits/common-side/unchanged assets/owned-path review.
- **REPORT:** frozenSHA/base/worktree/commands/exits/totals/hash/source-map/criteria/risks and
  manual matrix; report-only commit; no source or product acceptance inferred.

Manual matrix, NOT RUN: CD initiallyUnknown; valid OFF→{} versus ON→loadedfacing set; duplicates
and multiplefacings; break/reconnect/terminalNone/replacement/peerunload/reload; >8-block no-reply
Unknown; in-range one-read/reopen; rejoin/reset; unchanged radarwarning/selector/SPY-mode/flat
icons/rotation/F3T. Multiplayer/real Netty ordering/dedicated/performance and graph completeness
remain unqualified unless separately exercised. Game launch needs separate user instruction.

## Git/worktree integration and verification record

- main `870c0c7`, origin/main confirmed read-only ls-remote=`d5d5943301c4f794831030f143659b9b6d98353c`;
  cached tracking ref agrees,53 local commits ahead before this documentation work. No fetch/push.
- All45 worktree directories inspected for HEAD/main unique-commit counts and dirty paths. New
  ENG080/QA081 tips have0 unique commits versus main (fully integrated). Historical independent
  tips/rejected candidates are preserved, not merged by names. Two historical dirty trees retained:
  ARCH006 rendering.md and BO005 untracked BO011 evidence. No ref cleanup/removal performed.
- Archive clean main `5b34b25a75af3709ae19392122dabd428d428ace`; remote main matches; one worktree.
- Main cfg deletion remains staged; sounds SHA256
  `608899f0ac6bf34474245886a4b18067664cf307fc08e30ab0fc8c89ff84845c`, mcmod SHA256
  `a4d128a0e1976e6851864284780c37c8fda8002e78c12ad6e3aac5e49041c1ef` unchanged.
- Successful evidence commands: original `shasum -a 256`; exact JDK8 java-version and
  javap-p-c/-v on NormalNetworkData, SPY terminal/getter lambda, KotlinUtil, CD text lambda and
  RPower companion; read-only source/note/registration/guard/96/GUI inspection; Git state/
  remotes/worktrees/ancestor counts and exact committed source equality. Initial file searches
  found absent guessed paths; actual current RPower is in PowerMessage.kt and PacketId in
  PacketHandlerASM.kt. No missing-file lookup was treated as a successful semantic check.
- Final owned documentation diffcheck/source equality/protected hashes are required at closeout.
  No fresh Gradle build/test, server/client startup, native GUI, world/save/EULA, archive write or
  remote push in this phase.305 is prior independent evidence only.

## Required user decision

Accept Proposed ADR014's **NORMAL C&D power-qualified loaded-SPY view**, transient exact-SPY
receipt/reset and one existing nearby71 read; retain last-received/loaded-only/not-correlated
limitations, unknown rather than fabricated{} for absent/unavailable data. This extends only
ADR013's deliberate exclusion of the CD SPY row; other status/business/packet/NBT/authority gates
remain. If a server-complete or current-window-fresh result is required, stop for a separate
protocol/graph provenance design instead. No production starts from evidence completion alone.
