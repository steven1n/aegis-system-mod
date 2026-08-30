# WP-M1-QA-003 Evidence — 2026-08-30

## Result

`BLOCKED` by `KI-007`. Automated build/test/assemble and several runtime visual checks passed, but the
ordinary UYK43 `None -> SPY1` mode change crashed the integrated server. No production code was changed
during QA.

## Build evidence

- Base: implementation `fd7851b`; QA/board HEAD `04ce6e4`
- JDK: Azul OpenJDK 8 `1.8.0_502`
- Command: `./gradlew clean test assemble --no-daemon`
- Result: exit 0; 20 tasks; 169 tests, 0 failures, 0 errors, 0 skipped
- Artifact hashes are recorded in `docs/reports/BUILD_STATUS.md`.

## Runtime evidence

- Four Mods loaded and integrated client/server protocol version 2 handshake completed.
- Night scene showed real world models, UYK43 `CD` emissive versus `None` non-emissive, initialized
  UYK44 emission, and original 2D handheld/hotbar item icons.
- Resource reload at 14:31:15 rebuilt `512x256` blocks and `256x256` items atlases; no new MQO,
  texture, OpenGL, display-list, geometry, or state-leak exception followed.
- OPS-28 chat log recorded `Radar: ON` and `Radar: OFF`; consecutive ON screenshots show changing
  antenna angle, consistent with smooth interpolation. SPS-49 remains unaccepted independently.
- Expected noise was limited to Forge ASM5 Kotlin multi-release `module-info.class` scanning, the
  legacy Forge version endpoint, OpenAL initialization, and missing sound warnings caused by excluding
  the main worktree's pre-existing user resource changes from this clean QA worktree.

Screenshot files from the QA host (not product assets):

| Scene | Local evidence path | SHA-256 |
| --- | --- | --- |
| night console/model/icon scene | `/tmp/aegis-m1-night.png` | `fa4b4d37f2e6f1ff09851db986b1bf87d888973985635cf60d9593eacab30ddd` |
| after resource reload | `/tmp/aegis-m1-after-resource-reload.png` | `c2a5957a40a083692d61342e4d15fc46522501aea3f04f50e8fdfecd44ae1ea7` |
| OPS-28 ON frame A | `/tmp/aegis-m1-ops-on-a.png` | `7d0b201279e4542f4863af7ae92daa2e52864cffd4ad66dfa0fe8d6a059502bb` |
| OPS-28 ON frame B | `/tmp/aegis-m1-ops-on-b.png` | `0ef2ee766cda366bbeb63382f413fa0420200d764f64c15e839288e08950f3a4` |
| OPS-28 ON frame C | `/tmp/aegis-m1-ops-on-c.png` | `81726301d03677503cb6f0e061333b837e9ae74bc33cea486b448592dd85009f` |

## Blocking reproduction and diagnosis

1. Start the Forge client with JDK 8 and load the copied `New World` integration scene.
2. Open an existing UYK43 in `None` mode.
3. Select `SPY1` in its normal GUI.
4. The guarded server message handler resolves the Tile and assigns `tile.mode`.
5. `TileUYK43.mode` calls `world.setTileEntity(...)`, invalidating/replacing the old Tile, then reads
   the old Tile's `blockType` while scheduling a block update. Forge receives null and crashes the
   integrated server.

Observed stack:

```text
java.lang.NullPointerException
  at net.minecraft.world.WorldServer.scheduleBlockUpdateWithPriority(WorldServer.java:444)
  at net.minecraft.world.WorldServer.scheduleBlockUpdate(WorldServer.java:409)
  at mil.usn.asm.machineI.uyk43.TileUYK43.setMode(TileUYK43.kt:30)
  at mil.usn.asm.network.tileSync.UYKModeSetMessage$Companion$onMessage$1.invoke(UYKModeSetMessage.kt:47)
```

The full crash report is preserved outside the repository at
`/tmp/aegis-m1-crash-run-20260830-142826/crash-reports/crash-2026-08-30_14.28.26-server.txt`, SHA-256
`1a58b1ef429602b5f3b166ea17d52da773260414a07c1c999281bc67593b666d`.

This is not a rendering-only failure. It crosses Forge Tile lifecycle and client/server convergence,
so QA stopped implementation and escalated it to the Architect as `WP-M1-ARCH-004`.
