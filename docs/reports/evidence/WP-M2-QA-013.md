# WP-M2-QA-013 — Cable continuity QA evidence

## Verdict

**BLOCKED ON USER RUNTIME.** The integrated candidate passes the JDK 8 automated gate and
client startup smoke check. No real-world Cable geometry, collision, save/rejoin, multiplayer,
or end-to-end GUI interaction was executed by QA, so the package cannot be accepted.

## Candidate and environment

- Commit tested: `83c1daa9e0a43c782e2dcac4b2a2e562cec60850`
- Worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-013`
- Branch: `codex/wp-m2-qa-013`
- Worktree status: clean before this report; no production/resource changes made
- JVM: Azul Zulu OpenJDK `1.8.0_502`
- Minecraft/Forge: 1.7.10 / Forge 10.13.4.1614

The main worktree's pre-existing resource changes (`AegisSystemMod_at.cfg`, `sounds.json`,
and `mcmod.info`) were not touched.

## Commands and results

| Command | Exit | Result |
|---|---:|---|
| `./gradlew clean test assemble --no-daemon` | 0 | PASS; 204 tests, 0 failures, 0 errors, 0 skipped |
| `git diff --check 706518d..83c1daa` | 0 | PASS |
| `./gradlew runClient --no-daemon` | 143 | Client reached startup; QA terminated the long-running GUI after audit |

The build log is `/tmp/aegis-m2-qa-013-build.log`. `reobf`, `shadowModJar`,
`copyShadowedJar`, and `assemble` completed successfully. Artifact SHA-256 values:

```text
c5971e6d6d2fffbf406236cd15b26dab79d8c089e7a6218a5dc2c6ad2c4b9a54  Aegis-System-Mod-0.0-dev.jar
f805253ac6a1aefece37c6d30d819b1c5cec57fb9671cee0f20fabd43a994f49  Aegis-System-Mod-0.0-sources.jar
fce1adfc86ffdbd083c06be1d9da6521eb62bdffc0f5ba94741693beb2f0616d  Aegis-System-Mod-0.0.jar
```

## Automated acceptance

- **PASS:** JDK 8 and clean build gate.
- **PASS:** CableGeometry tests cover all 64 directional masks, center/arm dimensions,
  White/Gray/Black signal compatibility, endpoint extension sanitization, UYK43/44 values,
  SPY-1D proxy Gray-only joins, collision/ray/selection consistency, and empty junction corners.
- **PASS:** CableCommunicationIntegration tests cover SPY/ UYK43 and surface-radar/UYK44
  physical resolution, reconnect, and rejection of logical connections by device type.
- **PASS:** Client startup log shows `AegisSystemMod initialization complete` at line 397 and
  `Forge Mod Loader has successfully loaded 4 mods` at line 400 in `run/logs/latest.log`.
- **PASS:** No Cable, metadata, Tile, registry, GL-stack, display-list, or missing-texture
  diagnostic was found in the fresh client log.
- **KNOWN NOISE:** The splash `Loading screen debug info`, Kotlin multi-release ASM scan,
  Forge version-check JSON, OpenAL device, and historical missing-sound warnings are classified
  environmental noise and are not candidate failures.

## Runtime coverage not performed

1. Cable-to-Cable continuity in all six directions and multi-way junction visuals.
2. Cable-to-device and Cable-to-proxy endpoint extension in world rendering.
3. Physical collision, ray selection, empty-corner behavior, and selection outline in a live world.
4. White/Gray/Black placement, break, reconnect, and incompatible-neighbor behavior.
5. UYK43/ UYK44 endpoint continuity and SPY-1D V5/V6 proxy behavior in-world.
6. Save/rejoin and chunk unload/reload preservation.
7. Integrated/dedicated server communication and multiplayer client authority.
8. F3+T resource reload, neighboring-renderer isolation, and original 2D item/hand/drop icons.

## Short user runtime matrix

1. Place Cable blocks in all six directions and all White/Gray/Black combinations; expect only
   signal-compatible arms and no solid empty corners.
2. Connect Cable to UYK43, UYK44, and both SPY-1D proxy sides; expect continuous endpoint geometry
   with UYK43 horizontal `0.25`, vertical `0.0`, and UYK44 `0.2` extensions.
3. Test collision, ray hit, and selection outline on each component; expect matching component
   shapes and no collision in envelope-only empty space.
4. Break and replace Cable/core/proxy endpoints in survival and creative; expect correct drops,
   no orphan proxies, and clean reconnect.
5. Save/rejoin and unload/reload the chunk; expect links, geometry, and capabilities to persist.
6. Verify actual device communication from near/far proxy and dedicated/integrated clients.
7. Trigger F3+T with Cable and devices visible; expect unchanged geometry, icons, and GL state.

No shared task-board documents were updated. This report is the only file changed by QA.

## User runtime result

The user subsequently completed the short matrix in the clean QA client. The log confirms two world
entries, protocol version 2 client/server handshakes, save/rejoin and a clean client shutdown.

- **PASS:** world Cable junction geometry and signal-kind combinations
- **PASS:** UYK43, UYK44 and SPY-1D endpoint continuity
- **PASS:** component collision/ray behavior
- **PASS:** actual device communication and break/reconnect
- **PASS:** save/rejoin and F3+T behavior
- **FAIL:** accepted 2D Cable item presentation

The final package verdict is **REJECT** on the single item-render defect `KI-009`; all other runtime
results are retained as accepted regression evidence.
