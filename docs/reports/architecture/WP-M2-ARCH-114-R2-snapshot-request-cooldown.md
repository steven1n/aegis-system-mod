# WP-M2-ARCH-114-R2 — Packet 99 cooldown and snapshot-order diagnosis

**Disposition:** the proposed ADR-020 one-request-per-installed-`TileUYK43` seam is insufficient under the current per-player Packet 99 limiter. A deterministic headless fixture confirms that an initial accepted request followed by mode installation leaves the client route missing through ticks 1–39; the next eligible request at tick 40 restores it. Current server request ordering also permits a direct Packet 99 reply to use the previously published snapshot before the same tick's dirty topology rebuild. These are mechanism findings, not observation of the affected save's native packet order. No production files were changed.

## Confirmed mechanisms

### Existing 40-tick limiter can reject the initialization request

`ServerPacketRateLimits.allowCableSnapshot` is the actual gate used by registered server-bound Packet 99 (`REQUEST_CABLE_CONNECTION_DATA`, discriminator 99). It reads `EntityPlayerMP.worldObj.totalWorldTime` and records one accepted request per player every 40 server-world ticks. The request has an empty payload and the `GLOBAL_READ` policy; this diagnostic does not alter the policy, audience, payload, or interval.

The new headless fixture allocates a real `EntityPlayerMP` subclass and uses the real limiter. With a server graph at `(0,64,0)`, `(2,64,0)`, `(4,64,0)` and matching client coordinates:

1. At server world tick 0, the world-load request is accepted and its matching Packet 96 graph is applied while the client endpoints are base `TileUYK43` placeholders. The server graph resolves C&D; the client does not.
2. The placeholders consume their saved ADS/CD modes and install typed replacements. The client route remains absent because replacement does not replay the missed snapshot.
3. The real limiter rejects one installed-mode request at each tick 1 through 39. The same exact server graph snapshot applied after acceptance at tick 40 restores `clientConsole.tileCD` to the exact installed client C&D peer.

This proves the limiter conflict without relying on mismatched coordinates or a stubbed rate helper. It does not claim native packet delivery timing. The test uses the real `CableStateCodec` graph and positive control; application is the headless codec seam, not `CableConnectionSyncClient.receive` through Minecraft's live client singleton.

The current request policy is per `EntityPlayerMP`, not per Tile. If several UYK43 mode replacements request one snapshot each during the same 40-tick interval, at most the first request is admitted. A one-shot request can also be denied after an earlier world-load request. There is no retry in the proposed ADR-020 contract.

### Delayed client retry cannot be timed safely with client ticks

A local countdown of 40 client ticks is not equivalent to 40 server-world ticks. Client ticks can advance while an integrated server is paused or while the server is lagging. In the limiting case the initial request is accepted at world time 0, a UYK subtype installs, the client advances 40 ticks while world time advances fewer than 40, and its one delayed retry is still denied. Packet transit can also cause an earlier request sent before installation to be accepted after installation. The current wire carries no server-tick receipt with which the Tile can prove the limiter window has elapsed.

Thus a per-instance delayed client request is not a sufficient repair guarantee unless its timing is anchored to server time or the server retains a denied request. This is a source/timing inference, not measured native cadence.

### Current direct Packet 99 reply can precede the dirty topology rebuild

In the current rewrite, `RequestCableConnectionDataMessage.onMessage` enqueues a server action. That action checks the limiter and calls `CableConnectionSyncServer.sendTo(player)` directly. `TickEventManager.SidedParts.onSidedTick(END)` drains queued actions before calling `updateCable()`. A server topology rebuild publishes the replacement cache through `serverParts.afterUpdate = CableConnectionSyncServer::publish`. `sendTo` uses the existing cached packets when nonempty, so the action can send the previous snapshot before the same tick publishes the rebuilt graph.

The separate `CableConnectionSyncServer.request/flushRequests` path used by the existing player-load-chunk hook runs from the outer server tick handler after `serverParts.onSidedTick(END)`. That path can see the update produced earlier in the tick. It is not the direct Packet 99 request path and does not make every accepted Packet 99 reply fresh.

The second headless test exercises the actual `SidedParts` action/rebuild ordering with an `afterUpdate` publication marker and confirms an action sees version 0 while the rebuild publishes version 1 later in the same END tick. It does not inspect `CableConnectionSyncServer.cachedPackets`, invoke the Packet 99 handler, call SimpleImpl, or send a native Packet 96. The direct `sendTo` cache behavior is confirmed from current source; do not overstate this framework-order test as an end-to-end packet-order observation.

Unsolicited server-wide topology broadcasts on Packet 96 are separate from this requester path. This finding does not claim those broadcasts are rate-limited.

## Original-source and bytecode map

Archive inputs are read-only under `/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/` and original `original/ASM.jar` (SHA-256 `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`). JDK 8 `javap -p -c` was used for the uncertain control-flow and eager peer resolution.

| Original evidence | Finding |
| --- | --- |
| `machineI/uyk43/TileUYK43.kt`: `func_145845_h`, `setMode`, `func_145839_a`; matching ASM.jar methods | First client update sends one `RUYKMode`; first server update sends its current mode to present chunk watchers. `setMode` replaces the Tile and marks the cable state dirty. NBT mode replacement does not itself request a fresh cable snapshot. Bytecode confirms the method branch and replacement order. |
| `network/tileSync/RUYKMode.kt`: `onMessage`; matching ASM.jar class | The response resolves the currently addressed UYK Tile and returns its mode. Payload read/write are empty. This is not a retained Packet 96 replay mechanism. |
| `cable/serializer/ConnectionHandlerClient.kt`: `onReceive`, `doReceive`, `readDummy`; `cable/MasterPort.kt`: `$$setData`; matching ASM.jar methods | Packet records are interpreted against currently installed client Tiles. Absent, wrong-class, or unavailable endpoints consume/discard their record data. `MasterPort.$$setData` eagerly gets the target Tile, checks an admitted type and slave port, then creates a connection; bytecode returns on missing/incompatible peers and stores no deferred coordinate. |
| `TickEventManager.kt`; ASM.jar `TickEventManager$SidedParts.onSidedTick` | Original bytecode runs the server cable update before draining queued actions. This historical order differs from the current rewrite's `drainActions()` then `updateCable()`. |
| `cable/serializer/ConnectionHandlerServer.kt`: `updateCable`, `sendPackets`, `requestCableConnectionData`, `onServerTick`; `network/tileSync/RequestCableConnectionDataMessage.kt`: `onMessage`; matching ASM.jar methods | Original Packet 99 adds the player to a request set. Cable update constructs and publishes the packet list; the server tick handler sends the cached list to requested players. The original source has no current-rewrite 40-tick limiter. This does not authorize restoring original unrestricted policy. |

Current rewrite evidence is `ServerPacketSecurity.kt:ServerPacketRateLimits.allowCableSnapshot`, `RequestCableConnectionDataMessage.kt:onMessage`, `CableConnectionSync.kt:sendTo/request/flushRequests`, and `TickEventManager.kt:SidedParts.onSidedTick`, `updateCable`, `onServerTick`. The archive behavior is evidence only; accepted current ADRs and policy remain authoritative.

## Architecture disposition

ADR-020's proposed UYK43-only S35 mode state remains narrowly scoped, but its one Packet 99 request after each exact client installation cannot guarantee a fresh graph while the current limiter and direct-reply ordering remain as implemented. Existing cold-cache and watcher request paths are useful controls, not a convergence guarantee.

The smallest viable contract found in this review is a bounded, server-owned deferred refresh: an authenticated Packet 99 received during cooldown is coalesced to at most one pending refresh for the live player and captured World, then serviced at the existing server END boundary only when the unchanged 40-tick interval permits and after the current topology rebuild. It would preserve discriminator, bytes, security policy, radius limits, and rate interval, but changes reject-on-cooldown into retained pending work and adds explicit unload/disconnect/server-stop cleanup requirements. That queue/cleanup behavior is not admitted by ADR-020 as written and requires a fresh user architecture decision before implementation.

A client Tile-local retry alone is not sufficient because client ticks do not establish elapsed server world ticks; a new server tick field in S35 would also expand the current mode-only description contract. Do not widen the existing security audience, bypass Packet 72's 8-block policy, add a periodic/global retry, cache/replay old Packet 96 graph bytes, or change packet/NBT/registry semantics as an implicit fix. No change to the existing one-shot ADR-020 plan is authorized by this diagnostic.

## Verification and limits

- Java: Azul JDK `1.8.0_502` at `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.
- Focused command: `./gradlew test --tests mil.usn.asm.diagnostics.KI022SnapshotRequestCooldownTest --tests mil.usn.asm.cable.serializer.CableStateCodecTest --tests mil.usn.asm.machineI.uyq21.UYQ21RuntimeTest --tests mil.usn.asm.network.UYQ21PowerSecurityTest --no-daemon` — **PASS**, exit 0; 27 tests, zero failures/errors/skips.
- XML: `build/test-results/test/TEST-mil.usn.asm.diagnostics.KI022SnapshotRequestCooldownTest.xml` (2), `...CableStateCodecTest.xml` (9), `...UYQ21RuntimeTest.xml` (8), and `...UYQ21PowerSecurityTest.xml` (8), all zero failures/errors/skips.
- Full focused log: `/tmp/WP-M2-ARCH-114-R2-focused-final.log`, SHA-256 `07e075049651ba8bfdc43b1f3f4f1dc9e0d3ca4fc9e7ecffa7b176d191e14e05`.
- `git diff --check`: PASS.
- Native client/server packet ordering, affected-world server graph, actual watcher timing, GUI outcome, and multiplayer/dedicated-server behavior: **NOT RUN / NOT OBSERVED**. No game, full suite, assemble, save, or remote operation was performed.

**Owned output:** this report and `src/test/kotlin/mil/usn/asm/diagnostics/KI022SnapshotRequestCooldownTest.kt` only. This is not ENG115 implementation, independent QA116, or product acceptance.
