# WP-M2-QA-021 — Original Cable item-segment renderer QA

## Verdict

**ACCEPT.** The functional candidate `fb30461` passes the JDK 8 automated and focused renderer gates,
both common/server and client startup smoke checks are clean within their limits, and the product
owner accepted the final in-game Cable item presentation on 2026-09-01. The previously accepted
world Cable, communication, save/rejoin and F3+T evidence remains valid.

## Candidate, integration, and environment

- Functional commit: `fb30461d8eff3c954029c347af61fd4cc0ae6a31`
- Integration/document baseline: `4365dabd1c9316b86cc84113445f7ae42cadae97`
- QA worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-021`
- Branch: `codex/wp-m2-qa-021`
- JVM: Azul Zulu OpenJDK `1.8.0_502`
- Gradle 7.6.6; Forge/Minecraft 1.7.10-10.13.4.1614; Kotlin 1.7.0
- Main worktree user files (`AegisSystemMod_at.cfg`, `sounds.json`, `mcmod.info`) were not touched.

## Commands and exits

| Command | Exit | Result |
|---|---:|---|
| Focused `CableItemSegmentRendererTest`, `CableGeometryTest`, `RegistryBlockTest` | 0 | PASS; 16/16 test cases |
| `./gradlew clean test assemble --no-daemon` | 0 | PASS; 205/205 tests, 0 failures/errors/skips |
| `./gradlew runServer --no-daemon` | 0 | Forge identified 4 mods; stopped because fresh worktree EULA was not accepted |
| `./gradlew runClient --no-daemon` | 143 | Reached Aegis initialization and 4-mod load; QA terminated GUI after audit |
| `git diff --check` | 0 | PASS |

Build output was captured in `/tmp/aegis-m2-qa-021-build.log`; focused output in
`/tmp/aegis-m2-qa-021-focused.log`. Local artifact SHA-256 values:

```text
ba4a5972e6097cb8238c291de742a4e87f18ad3d66f35e8398c23a3ed9c00f86  Aegis-System-Mod-0.0-dev.jar
786da81d8b2c6d7545dcd0b0eb6ec2181e6aeb7d5e26b861bccffba59201939a  Aegis-System-Mod-0.0-sources.jar
2df6e97e17b04646af5843224cd0bb0451c8895583f19ef125c60fe4a370750d  Aegis-System-Mod-0.0.jar
```

## Acceptance matrix

- **PASS:** `CableItemSegmentRendererTest` verifies the dynamic render ID, `shouldRender3DInInventory`
  behavior, and exact segment bounds `(0.0, 0.4, 0.375)`–`(1.0, 0.65, 0.625)`.
- **PASS:** Existing CableGeometry/communication coverage remains green, including 64 directional
  masks, mixed signal kinds, endpoint extension, collision/ray/selection, proxy aliases and logical
  reconnect behavior.
- **PASS:** All 205 automated tests and assembly stages pass.
- **PASS:** Dedicated-server/common smoke reached Forge's 4-mod discovery without a client renderer
  or LWJGL linkage failure. EULA prevented a full server tick/session.
- **PASS:** Client log shows `AegisSystemMod initialization complete` and `Forge Mod Loader has
  successfully loaded 4 mods` in the QA worktree `run/logs/latest.log`.
- **PASS:** Fresh client log contains no Cable missing texture, GL stack, Tessellator, display-list,
  Tile, or registry failure. Kotlin multi-release ASM, Forge JSON, OpenAL, and absent sound files
  remain known environmental noise.
- **PASS — product owner:** the final in-game item presentation was accepted after the rejected flat
  material-tile candidate was replaced by the original fixed Cable segment. This is the release
  decision for metadata 0/1/2 item contexts.
- **CARRIED FORWARD (not re-run):** User-accepted world junction, endpoint, collision, communication,
  break/reconnect, save/rejoin and F3+T behavior from `83c1daa`/`WP-M2-QA-013`; candidate changes
  only the client item callback, but this QA did not re-prove those observations.

## Final release decision

The user returned `可以了` and explicitly authorized merge/push after the final candidate. Combined
with the independent automated and startup evidence above, `WP-M2-QA-021` is complete and the Cable
continuity/item-presentation package is accepted for `main`.

## Minimal user runtime matrix

1. Inspect Cable metadata 0/1/2 in inventory, hotbar, first-person hand, third-person hand and as a
   dropped stack. Each must show one small fixed segment, not a full flat material square, with the
   corresponding White/Gray/Black texture.
2. Trigger F3+T while Cable and an unrelated item are visible; confirm both render normally afterward,
   with no tint, blend, UV, bounds, matrix or texture-state leak.
3. In the accepted Cable test world, spot-check mixed-kind junctions, UYK43/UYK44/SPY endpoint joins,
   component collision/selection, reconnect, save/rejoin and actual communication.
4. Review the post-test log for new missing-resource, GL/Tessellator/display-list, Tile/NBT or registry
   errors.

No shared task-board document was changed by the QA Agent; the General Contractor recorded final
acceptance after the product-owner decision.
