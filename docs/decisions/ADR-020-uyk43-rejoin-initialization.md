# ADR-020 — UYK43 rejoin mode and connection initialization

- **Status:** Accepted — USER2026-10-10「批准」also accepts the supplemental deferred-request contract.
- **Date:** 2026-10-10
- **Owners:** User / primary Architecture
- **Affected work packages:** ARCH114 → conditional ENG115 → independent QA116

## Context

KI022 blocks ADS display and seated UYQ21 GUI after both menu rejoin and full client restart.
USER can still sit, while the queried client connection prompt appears. This supports a client/server
mirror split, but does not prove every server GUI/session guard passes or establish the actual saved
world's packet order. Do not bypass connection checks or declare the save corrupt.

ARCH114 characterizes two code mechanisms with matching endpoint coordinates and a positive
fresh-snapshot control: Packet96 drops records against default/wrong-type client Tiles, and a later
typed UYK replacement does not restore the graph. BlockUYK43 creates a None/base client Tile;
TileUYK43 has no description packet. A correctly typed server NBT instance does not imply a correctly
typed client chunk instance. The one initial server mode73 broadcast can precede watchers, while
the one client mode72 read is limited to eight blocks. That security policy remains in force.

Primary inspected local Forge1.7.10 bytecode: EntityPlayerMP sends S26 chunk data, then each Tile's
description packet if non-null, then posts ChunkWatchEvent.Watch. Base TileEntity returns null.
This establishes a suitable device-local initialization seam, not observed native packet delivery.
Original UYK mode initialization/read and connection application are the source mapping, but original
MasterPort.$$setData eagerly resolves peers and drops unavailable ones. It does not provide a retained
snapshot replay guarantee. The adaptation below must be approved, not described as literal original
code or automatically authorized by ADR012/017.

## Accepted named decision

1. Add **UYK43-only** vanilla S35 initial/late-watcher mode description using its existing `mode`
   ordinal. This is a new description-packet contract, not a new saved key. Publish only mode, never
   whole device NBT/business state. Keep existing custom72/73 IDs, directions, bytes and permissions.
2. Apply S35 mode only on the owning client thread after validating current World, packet coordinates,
   loaded BlockUYK43, non-invalid exact installed UYK43 instance, required key and valid ordinal.
   Reuse the current concrete subtype replacement path. Do not mutate during NBT parsing, change
   registry identifiers, install arbitrary classes from Packet96 strings, or force-load peers.
3. After each exact installed client UYK43 instance initializes, issue **one existing Packet99 request**
   for a current server Packet96 connection snapshot. This repairs an early snapshot lost before
   subtype installation; existing coalesced server topology-update/flush ordering remains unchanged.
   No periodic timer, new event bus, global graph search on the client, new packet, or retained/replayed
   old graph is admitted. Freeze the request seam and server cache/update ordering in ENG115 before
   dispatch; stop if that ordering cannot support the fresh request without a broader contract.
4. Qualify any touched queued client synchronization callback with its captured World and installed
   identity. Old queued work must not apply to a different World. No new nonce or mixed-session
   freshness guarantee is claimed; wire cannot identify an old packet first received in a new World.
5. Preserve UYQ21 seat/Entry/Power qualification, reciprocal graph checks, eight-block interaction/read
   limits, editing checks, Unknown state, target authority and all accepted reconnect/cleanup behavior.
   This contract addresses initialization, not weapon control, Link11 or UYK44 synchronization.

Scope is device-local UYK43 plus necessary existing client delivery qualification and tests. If
verification requires a shared phase/thread/authority change, public API/dependency change, broad
audience/security change, new saved data or expansion to other devices, stop for another decision.

## Alternatives considered

- Remove client connection check / force-open GUI: rejected; masks a missing graph and weakens safety.
- Widen Packet72 radius or restore original unrestricted read: rejected; security change unnecessary
  for watcher initialization, and does not itself repair Packet96 arriving before subtype installation.
- Retain and replay latest Packet96 after every replacement: not selected. It cannot restore a missing
  UYK mode, and stale graph bytes can reconnect a deliberately changed/removed endpoint. A separately
  bounded world/identity/invalidation cache would add unnecessary ownership and freshness questions.
- Send custom73 only when the existing PlayerLoadChunkEvent fires: not selected without a delivery
  barrier. That core hook executes at addPlayer entry, not after client chunk installation.
- Add all UYK44/device S35 snapshots now: deferred; no blanket initialization/weapon-state permission.

## Consequences / acceptance

Conditional ENG115 must freeze exact code/test paths and source-method/adaptation mappings. Prove
early96-before-mode and late-mode-before96 convergence, initial watcher without nearby72, legacy base
NBT replacement, same-mode/idempotence, current installed identity, malformed/missing ordinal,
World transition/unload, missing peers, intentional None/disconnect/reconnect, unchanged GUI/security
and Packet96/99 schemas. Do not turn a diagnostic test that asserts failure into acceptance.

Independent QA116 uses JDK8 focused and clean test assemble, actual XML/log/exit/artifact hashes,
scope review and common-side classloading checks. Native/manual tests remain separate: both restart
paths, ADS display, first mount/second click GUI, no need to break UYQ21, downstream state/power,
intentional disconnect/reconnect, distant UYK43 and another save. No native PASS follows from fixtures.

## Compatibility, rollout and rollback

No GameRegistry/NBT persistence/enum/cable metadata/custom discriminator or existing packet payload
changes; no migration, rewiring or save copying. S35 mode delivery is explicitly new, so matching
new client/server builds are required for this qualification; old/new mixed behavior is not promised.
Rollback removes the new initialization adaptation and may restore the original reported failure;
no save data reversal is required. Existing resources/models/icons/rotation remain unchanged.

This proposal does not authorize game/server launch, EULA, world operations, remote push, resets,
historical worktree cleanup or protected cfg/mcmod edits. Architecture approval is not bug acceptance.

## Evidence

- [ARCH114 diagnosis](../reports/architecture/WP-M2-ARCH-114-ads-rejoin-diagnosis.md).
- `src/test/kotlin/mil/usn/asm/diagnostics/KI022RejoinDiagnosticTest.kt` — characterization, not repair.
- `BlockUYK43.createNewTileEntity`, `TileUYK43.onUpdate/readFromNBT`, `RUYKMode.onMessage`,
  `CableStateCodec.apply`, `CableConnectionSyncClient.receive`, `TickEventManager` request/flush.
- Read-only archive `decompile_clean/asm/machineI/uyk43/TileUYK43.kt`,
  `decompile_clean/asm/network/tileSync/RUYKMode.kt`,
  `decompile_clean/asm/cable/serializer/ConnectionHandlerClient.kt`, `MasterPort.kt` and
  original ASM.jar `MasterPort.$$setData` bytecode; missing peers return without retaining coordinates.
- Local Forge1.7.10-10.13.4.1614 bytecode `EntityPlayerMP.onUpdate/func_147097_b`,
  `PlayerManager$PlayerInstance.sendTileToAllPlayersWatchingChunk`, `TileEntity.getDescriptionPacket`.

No USER acceptance of ADR020 or ENG115/QA116 repair evidence exists at proposal time.

## USER execution instruction and feasibility stop — 2026-10-10

The preceding paragraph is the proposal-time historical record. After the primary explicitly
presented UYK43 initial mode synchronization plus one fresh connection request and asked approval,
USER replied「定时于今天三点钟修复」. This authorizes executing the explained two-adaptation scope
at the scheduled03:00 continuation, not any wider protocol/security/lifecycle decision or game/push.

During exact ENG115 freeze, primary found existing `ServerPacketRateLimits.allowCableSnapshot`
permits one Packet99 every40 ticks. The world-load request can consume admission before UYK
mode installation; every later one-shot request within that interval is rejected with no retry.
Also current Packet99 invokes `sendTo` inside the queued server action, before `updateCable`,
rather than the existing post-update `flushRequests`. This is not yet a reliable fresh-graph barrier.
ARCH114-R2 independently characterizes these gaps before production code. No repair is implemented.

Per decision3's explicit stop condition, ENG115 remains blocked: a guaranteed follow-up may require
a world-bound coalesced delayed request/retry contract or a separately proved watcher ordering
contract. Such an addition is not silently admitted by the one-request initialization proposal.
Keep existing40tick limit, all wire/security and tick owners unchanged until the user chooses.

### Supplemental request contract — ACCEPTED 2026-10-10

Prefer server-owned deferred admission rather than a client countdown: client ticks/world time are
not a reliable measure of server40tick cooldown under pause/lag. A once-delayed client request can
still be rejected; no acknowledgement exists to prove acceptance. Do not solve this by reducing
the limiter or fabricating a successful reply.

Proposed addition: an authenticated Packet99 received during cooldown keeps at most **one pending
refresh per currently connected player and captured World**. Repeated requests coalesce, not queue
unbounded replies. Only the existing server END flush, after its current Cable rebuild/publish,
may send the newest snapshot when the unchanged server40tick limiter admits it. Do not retain
old snapshot bytes or promise a client receipt belongs to a particular request. Scope the new
pending-state bounds and exact player/World identity checks; explicitly clear at disconnect,
world unload and server stop. No new packet IDs/payloads, interaction authority, client topology
search, NBT/registry changes, extra thread/event bus or client periodic polling.

This changes rejected-request semantics to bounded deferred delivery and introduces pending-state
cleanup obligations. It was not authorized by the preceding one-shot request approval; USER now
replies「批准」after that explicit supplemental request. Freeze exact source/test/cleanup paths
before ENG115, then independent QA116. Existing unsolicited graph/watch96 broadcasts are not retroactively claimed
to obey Packet99's rate cap. Actual affected-save timings and native acceptance remain unobserved.

The accepted change is only cooldown rejection→one bounded pending refresh plus existing post-rebuild
END delivery and world/player/stop cleanup. Existing40tick interval, custom packet IDs/directions/
bodies, reach/edit/session guards, NBT/registry, UYK44/weapon/Link11 scope, threads/event buses and
client-only presentation remain unchanged. Source contract is
[ENG115](../reports/architecture/WP-M2-ENG-115-contract.md). Architecture approval is not runtime
acceptance, game/save/push authorization or permission to consume usage resets.

## Implementation and independent automatic qualification — 2026-10-10

ENG115 source d53be61 (8 production/4test paths), authorreport61d12d6+1c3d0bb andindependent
QA116909dd9c+289e45c integratedlocally516abcb. IndependentJDK8focused43/full89suites424 PASS;
root checkedsource equality/resources/XML/logs andauthor-vs-QAexpandedJARentrydiff0. Initial
author424/1Nora legacypublicreceiveorder regressionwasfixedwithoutalteringoldtest andhistory
retained. This qualifies the frozen source/headless contract only. Realchunk/Netty/S35/Anvil/
ADSdisplay/GUI/rejoin/fullrestart/dedicated/performance andUSERproductacceptance remainNOTRUN.
KI022PENDINGNATIVE, no newgame/save/push authority; originalcatalog35/50 andsixextensionsunchanged.
