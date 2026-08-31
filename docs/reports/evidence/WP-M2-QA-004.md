# WP-M2-QA-004 — SPY-1D placement and collision acceptance

## Verdict

- **Result:** ACCEPT
- **Date:** 2026-08-31
- **Verified code baseline:** `13e9ad2`
- **QA branch/worktree:** `codex/wp-m2-qa-004` /
  `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-004`
- **Environment:** Azul OpenJDK 8 `1.8.0_502`, Gradle 7.6.6, ForgeGradle 1.2,
  Minecraft/Forge 1.7.10-10.13.4.1614, Kotlin 1.7.0

## Automated evidence

`./gradlew clean test assemble --no-daemon` completed successfully on JDK 8 with 193 tests,
0 failures, 0 errors, and 0 skips. Reobfuscation, shadow packaging, and final assembly completed.

Artifact SHA-256 values:

- dev JAR: `525a4f597ebb12aac60f71aa6e300c09fb1a8f8c9fa43e5378992c4d0ac90680`
- sources JAR: `edbf4a49b8082cacfdf3ab6e78eb18d5f24309cb98386206578f4d3567c819c1`
- reobfuscated Mod JAR: `73f27c4d20735ad1e6275f7dda061622162a928e2a873b88b115fd59eeec1bd6`

Focused coverage executes the original V5/V6 AABB and proxy inventories, all four placement
facings, the `+2` core anchor, placement preflight and rollback, component-only collision dispatch,
proxy S35/NBT links, hidden proxy registration, Cable alias canonicalization, and live-world render
metadata isolation. The final total is 193 tests.

## Client and integration evidence

The JDK 8 Forge client:

- completed AegisSystemMod/CoreMod initialization and loaded four Mods;
- entered the integration world and completed repeated protocol version 2 client/server handshakes;
- no longer requested `MISSING_ICON_BLOCK_179_HitBoxBlock.png` after the hidden proxy received an
  explicit existing vanilla atlas entry;
- produced no new accepted GL stack, proxy Tile, registry, NBT, or model-load exception.

The Forge ASM5 Kotlin multi-release scan messages and legacy Forge version-check JSON exception are
the already documented development-environment noise. Historical missing sound warnings are outside
this package and correspond to user-owned resource work that was not included in these commits.

## Runtime failure and repair history

1. The first Engineering candidate compiled but used the wrong collision method name and treated the
   selection envelope as a solid collision box. It was rejected before integration and repaired to
   override MCP `addCollisionBoxesToList` with component-only collision.
2. Client QA found the newly registered internal `HitBoxBlock` requested a missing synthetic icon.
   `b31012a` assigns the invisible, hidden proxy an existing vanilla atlas entry without adding an
   item renderer or resource asset.
3. The user found that placing another SPY-1D could intermittently change an existing device's visual
   direction while its collision direction stayed correct. `2d04fa1` hardened MODELVIEW ownership;
   this alone did not resolve the reproduction and was not treated as acceptance evidence.
4. Forge bytecode confirmed `TileEntity.getBlockMetadata()` is cached, whereas the collision path
   reads live world metadata. `13e9ad2` makes direction rendering read the Tile's live world block
   metadata, falling back to the Tile cache only while detached and never mutating it.
5. The user repeated the multi-device runtime test against the final candidate and returned
   `PASS`, describing the result as perfect. This is the product-owner runtime acceptance; no video
   or per-frame capture was supplied.

## Preserved contracts

- Existing SPY core registry names and NBT remain unchanged; the accepted shared proxy identifiers
  remain `asm:HitBoxBlock` and `TileHitBox` with `cx/cy/cz` linkage.
- Packet IDs, directions, payloads, radar physics, Cable topology semantics, model/texture assets,
  and server authority are unchanged.
- OPS-28 and SPS-49 retain their independent smooth rotation behavior.
- Handheld, inventory, and dropped items retain the original 2D texture-icon path; no 3D item model
  was added.
- The main worktree's user-owned resource deletion/modifications were preserved and excluded from
  every package commit.

## Release recommendation

`WP-M2-QA-004` and the promoted SPY-1D correction are accepted at `13e9ad2`. This does not admit the
separate M2 weapon-entry backlog or the deferred Cable visual-continuity package.
