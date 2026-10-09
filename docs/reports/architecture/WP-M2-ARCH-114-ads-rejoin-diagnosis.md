# WP-M2-ARCH-114 — ADS/C&D save-rejoin diagnosis

**Disposition:** reproducible client initialization/snapshot-order defect confirmed; exact historical event order in the affected save remains unobserved. This is an architecture proposal, not implementation authorization. No production changes or game/save operations were made.

## Finding

**CONFIRMED mechanism:** Packet 96 is applied immediately against the client cable devices currently installed. `CableStateCodec.apply` disconnects the present graph, then restores records only when a coordinate resolves to a live device with the exact expected class and compatible ports. If a UYK43 position is still the base `TileUYK43` when a snapshot containing ADS/CD is applied, those edge records cannot be restored. A later mode replacement does not request or replay Packet 96. A new matching snapshot does restore the route; the diagnostic test proves that positive control with exact matching coordinates and a separately asserted intact server route.

**CONFIRMED normal chunk-start condition:** `BlockUYK43.createNewTileEntity` creates a base `TileUYK43()` whose default mode is `None`. The base Tile has no `getDescriptionPacket` override, and Forge 1.7.10 `PlayerInstance.sendTileToAllPlayersWatchingChunk` sends a Tile description only when `getDescriptionPacket()` is non-null. The normal S21/S26 chunk payload supplies block state/metadata, not the saved server Tile NBT. Therefore a newly watched client chunk is not guaranteed to receive the saved UYK mode or concrete ADS/CD subtype from chunk data.

**CONFIRMED current synchronization gap:** server `TileUYK43.onUpdate` sends `UYKModeSetMessage` to players watching the chunk only on its first server update. That first update can precede a player becoming a watcher. A fresh client base Tile sends one `RUYKMode` request on its first update, but the current `TILE_READ` policy uses an 8-block maximum (`ServerPacketGuard.canReadTile`). A distant client can therefore remain at mode `None`. The client request is one-shot; no periodic retry or rejoin-specific mode synchronization is present. Separately, `TickEventManager.onPlayerLoadChunk` requests a Packet 99 cable snapshot from a CoreMod hook at the start of `PlayerInstance.addPlayer`, before chunk packets. This creates a plausible ordering in which Packet 96 is applied before the client mode state is initialized.

Together these are the strongest source-supported explanation for the reported rejoin behavior: server saved Tile state can be concrete while the newly loaded client mirror is base `None`; the one-shot mode pathways do not guarantee convergence for late or distant watchers; and a Packet 96 snapshot applied against base mirrors is not replayed after a later replacement. This also explains why both menu rejoin and full client restart can repeat the symptom. The diagnostic does **not** claim the affected user was beyond 8 blocks or establish exact packet order in their session.

## Historical symptom and limits

The user reports both main-menu rejoin and full client restart fail, seat mounting still succeeds, the client prints “Please Connect UYK43 C&D and ADS or WCS by Cable!!”, and rebuilding UYQ21 does not open its GUI. `BlockUYQ21` prints that message only on the client when its local `tileCD` route is null. The server-side path separately performs seat/session checks. This is consistent with a client mirror failing while server behavior is partly available, but the existing log does not prove that the server graph survived or show which click side failed. The saved-world/server graph, actual watcher distance, packet order, and ADS display state remain **UNCERTAIN** without runtime instrumentation/manual evidence.

The read-only `latest.log` (SHA-256 `c4ceef3da58b708c5aeb50d97738ca1186f66829537d48a37ce8cb4940cce12b`) contains two `New World` entries and repeated prompt lines. It does not log mode/snapshot delivery, actual client Tile classes, server graph resolution, or GUI authorization. No save was copied, migrated, opened, or changed.

## Why retained Packet 96 alone is insufficient

A client-world-bound decoded-snapshot cache could address the narrow ordering case where a correct mode arrives after Packet 96. It cannot initialize the normal chunk-created base Tile when the first server mode broadcast preceded watcher registration and the one-shot distant Packet 72 request is denied. It also creates a stale-replay hazard: replaying an old full graph after a player intentionally changes a UYK to `None`, rewires a peer, or receives a newer topology could reattach obsolete edges. A generic cache/replay contract is not original ASM behavior: original `MasterPort.$$setData` bytecode eagerly looks up the target Tile, validates port/type, returns when unavailable, and constructs the connection immediately; it retains no target coordinates for later replay.

## Bounded architecture candidate; requires ADR/user gate

No existing accepted ADR was identified as authorizing a new client mode-initialization lifecycle. The root architecture owner is preparing a proposed narrow ADR for KI02243 and will stop before production implementation pending user approval. Do not treat this report, the diagnostic test, or green focused tests as approval.

Preferred candidate for that ADR: publish the existing UYK mode ordinal in a device-local vanilla S35 description packet when a UYK chunk is sent to a watcher. Validate the client world, position, expected block, exact currently installed base Tile, valid ordinal, and client-thread ownership; then install the concrete subtype through the existing mode-replacement path. Once the subtype is actually installed and registered on the client, send **one** existing Packet 99 request so the server supplies a fresh authoritative cable snapshot after mode/topology initialization. Keep the scope to UYK43/ADS/C&D for KI022; do not expand to UYK44 without evidence. Preserve the 8-block Packet 72 guard, server GUI/session/range checks, existing Packet 96 semantics, and all NBT/registry identities.

This is a new initialization contract and must be reviewed as such. A narrower existing-wire alternative is to use Forge `ChunkWatchEvent.Watch` after chunk data/descriptions to send the existing 73/74 mode message, then ensure a fresh Packet 96 reaches the client only after queued mode replacement. Its ordering and coverage still need proof; the current early custom PlayerLoadChunk request is not equivalent. Adding S35 plus one fresh 99 appears to avoid retaining/replaying stale graph bytes, but remains a proposal until the ADR resolves the event/thread/phase contract and compatibility questions.

Do not widen Packet 72 access distance, add periodic unrestricted requests, silently replay stale snapshots, bypass server GUI permission, or change protocol/NBT/registry as an implementation shortcut.

## Evidence map

| Evidence | Result |
| --- | --- |
| `src/main/kotlin/mil/usn/asm/machineI/uyk43/BlockUYK43.kt:69` | Client chunk factory returns base `TileUYK43()` (default mode `None`). |
| `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43.kt:20` | Default `initialMode` is `UYK43Type.None`. |
| `TileUYK43.kt:37–47` | First server update sends the mode to current chunk watchers once; first client update issues one `RUYKMode` request. |
| `TileUYK43.kt:71–79` | NBT mode read queues a base-tile subtype replacement when runtime class differs. |
| `TileUYK43.kt:87–101` | Pending NBT replacement installs the concrete Tile and marks topology dirty; no Packet 96 request/replay occurs there. |
| `src/main/kotlin/mil/usn/asm/network/ServerPacketSecurity.kt:67–68,109–114` | `R_UYK_MODE` is `TILE_READ`; read reach is capped at squared distance 64 (8 blocks). |
| `src/main/kotlin/mil/usn/asm/network/tileSync/RUYKMode.kt:24–35` | Server response is sent only after the guard and successful target Tile lookup. |
| `src/main/kotlin/mil/usn/asm/network/tileSync/UYKModeSetMessage.kt:50–54` | Client handler queues the current mode setter; no cable snapshot refresh follows it. |
| `src/main/kotlin/mil/usn/asm/TickEventManager.kt:100–104` | Client world load sends one Packet 99 request. |
| `TickEventManager.kt:107–108` | Custom player-load-chunk event requests a server cable snapshot. CoreMod hook is at `PlayerInstance.addPlayer` entry, before normal chunk send. |
| `src/main/kotlin/mil/usn/asm/cable/serializer/CableStateCodec.kt:53–80` | Packet 96 apply clears current graph, uses live current devices, and skips unavailable/wrong-class/no-port endpoints. |
| `src/main/kotlin/mil/usn/asm/network/tileSync/CableConnectionDataPacketMessage.kt` and `CableConnectionSync.kt:71–79` | Packet 96 is applied immediately to current client state; decoded payload is not retained for a future mode install. |
| `src/main/kotlin/mil/usn/asm/machineI/uyq21/TileUYQ21.kt:59–72` | `tileCD` is resolved through the selected route and current live connections. |
| `src/main/kotlin/mil/usn/asm/machineI/uyq21/BlockUYQ21.kt:42–52` | Prompt is client-side on null route; server-side seat and GUI paths are separate. |
| `src/main/kotlin/mil/usn/asm/gui/UYQ21PowerContainer.kt:39+` | Existing server interaction checks remain authoritative and unchanged. |

Forge 1.7.10 bytecode checked with Azul JDK 8: `PlayerInstance.sendTileToAllPlayersWatchingChunk` asks each Tile for `getDescriptionPacket()` and sends only non-null packets. Parent architecture review also verified `EntityPlayerMP.onUpdate` sends the bulk chunk packet, then Tile descriptions, then posts `ChunkWatchEvent.Watch`. Base Minecraft `TileEntity.getDescriptionPacket()` is null. These are Forge/Minecraft event facts, not runtime observations of the affected save.

Original ASM source/method mapping was checked in the read-only `ASM-Recovere/decompile_clean` tree for `CustomTileEntity`, `TickEventManager`, `TileCable`, UYK43 base/ADS/CD, UYQ21, and `RUYKMode`; suspicious method semantics were checked against `original/ASM.jar` bytecode. `ASM.jar` SHA-256: `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`. Original `RUYKMode` has no reconstructed 8-block guard; that does not authorize changing current security policy. Original eager edge resolution is not evidence for deferred replay.

## Diagnostic coverage and verification

`src/test/kotlin/mil/usn/asm/diagnostics/KI022RejoinDiagnosticTest.kt` has two bounded mechanism checks:

1. Builds and verifies an authoritative server graph at `(0,64,0)`, `(2,64,0)`, `(4,64,0)`, encodes it, and applies it against client base UYK Tiles at the **same coordinates**. It verifies no client route after the early snapshot, verifies installed replacement types, then verifies the exact same snapshot positively restores `clientConsole.tileCD === restoredCd`. This covers the legacy/base-Tile NBT replacement/snapshot ordering mechanism.
2. Calls the actual `BlockUYK43.createNewTileEntity` and verifies the normal client factory creates mode `None` with no Tile description packet. This is source-backed chunk-factory characterization; it does not simulate all Forge networking, watcher distance, or packet timing.

The focused tests characterize mechanisms, not acceptance. Existing coverage does not establish the affected save’s server graph, Forge live packet order for that save, actual distant-user range, rendered ADS output, or GUI outcome. Manual acceptance (only after approved implementation) must separately inspect client and server route, ADS display, seat mount, both UYQ interactions, target power row, rejoin and full restart, save/rejoin again, and a fresh-world control. No game launch was performed here.

**Verification:**

- Java: explicit Azul `1.8.0_502`, `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.
- Focused Gradle command: `./gradlew test --tests mil.usn.asm.diagnostics.KI022RejoinDiagnosticTest --tests mil.usn.asm.cable.serializer.CableStateCodecTest --tests mil.usn.asm.machineI.uyq21.UYQ21RuntimeTest --tests mil.usn.asm.machineI.uyk43.UYK43ModeLifecycleTest --tests mil.usn.asm.network.UYQ21PowerSecurityTest --no-daemon` — **PASS**, exit 0; XML totals: diagnostic 2, codec 9, UYQ runtime 8, UYK lifecycle 4, power security 8 (31 total; zero failures/errors/skips).
- Original ASM and Forge `javap -p -c` investigations used the same Azul JDK 8; original ASM mapping command completed exit 0.
- Full suite, `assemble`, game/client launch, EULA, and manual acceptance: **NOT RUN**.
