# WP-M2-QA-102 — Independent CIWS Smoke override qualification

**Result:** Frozen candidate `c61baca63aac805cbc1c4f6e93a375423292e9c5` passes the bounded original-source review and requested independent JDK 8 automated gates. This does not reverse QA100's observed client crash or establish native rendering/runtime acceptance; the runtime matrix remains NOT RUN.

**Owner role:** Independent read-only QA. **Requested model/effort:** GPT-6 Luna/high as dispatched; this records the requested configuration, not an independently exposed runtime identity.

## Frozen source and evidence

- QA worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-102`, detached at exact frozen SHA `c61baca63aac805cbc1c4f6e93a375423292e9c5`, parent `a33fdd3775a01ed06356c65463b6c9f7b882472a`. It was clean before QA. The parent-to-candidate delta is exactly the ENG101 author report, `CIWSFireParticles.kt`, and its owned `CIWSPresentationTest.kt`. QA made no production, test, resource, archive, shared-ledger, or other report changes; this new report is the only QA addition.
- Reviewed source hashes: `CIWSFireParticles.kt` `f6014cd6d1f70d1763251270659865ceba3d597b5a273836527ad158bf78c35e`; `CIWSPresentationTest.kt` `ca6a27f2b0615a897c621f42c4bb65ac83f60bfe4132d22f466a22f4ed56070e`; Accepted ADR-017 `b9b6edc8b1607184d0a737356f6138dc2aed0976bbcf0e3074c89c3727b32736`.
- Original archive remains read-only. `CustomParticleSmoke.kt` SHA-256 is `b384ff097a8cc9561c3555bd02daeb46e70268f66fbc69ed69a9a308d367c87f`; original `ASM.jar` SHA-256 is `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
- QA100's actual client crash report remains the authority for the observed failure: on source `a33fdd3`, a layer-2 Smoke update threw `RuntimeException: Invalid call to Particle.setMiscTex` through vanilla `EntityFX.setParticleTextureIndex`. No launch or world action was performed in QA102.

## Original mapping and fix review

Original `CustomParticleSmoke.func_70537_b()` returns layer 2. Its `func_70536_a(int)` writes the original atlas fields directly: `field_94054_b = index % 16` and `field_94055_c = index / 16`. Independent JDK 8 `javap -p -c` on the original class confirms those operations at bytecode offsets 0–16. The original `onUpdate` selects a frame by calling this method.

Forge 1.7.10 `EntityFX.setParticleTextureIndex(int)` checks `getFXLayer() == 0` before writing those same two fields and otherwise throws `Invalid call to Particle.setMiscTex`. The candidate's nested `CIWSFireParticles.Smoke` retains layer 2 and restores a direct modulo/division override. Its source delta adds only that override; it does not catch the exception, change the layer, suppress/remove Smoke, or alter its existing `onUpdate` path. Candidate dev and reobfuscated class inspection confirms the compiled override maps to `func_70536_a(int)` while preserving `func_70537_b` and `func_70071_h_`.

## RED corroboration and GREEN regression

I independently recounted the retained pre-fix focused XML at `/tmp/wp-m2-eng-101-smoke-red.tIh8pl/TEST-mil.usn.asm.weapon.ciwsBlock1B.CIWSPresentationTest.xml`: 1 suite, 3 tests, 2 failures, 0 errors, 0 skips. The retained `/tmp/wp-m2-eng-101-smoke-red.log` records the exact vanilla exception from both the actual Smoke setter test and Smoke `onUpdate`; the unchanged asset test passes. XML SHA-256 is `31e196107484bbb3169613b0f55bbf5c21d6d0154e2ae702a66ab205c25bdbfd`; log SHA-256 is `0ec078a73a075d2e54574652a838e3271d626a9877784bca279a6666c815f5b7`. This corroborates the original RED without modifying or rerunning an old source tree.

The current owned tests construct the actual private nested Smoke using reflection. A headless `TextureManager` allocation via JDK `Unsafe` satisfies constructor shape; neither tested setter nor `onUpdate` reads it. The first test invokes the public inherited API reflectively on a layer-2 instance with index 23 and verifies x/y atlas coordinates 7/1. The second invokes Smoke's real `onUpdate`, sets `particleMaxAge` to 16, and verifies age 1 and frame coordinates 0/0. These tests exercise the candidate constructor, virtual override dispatch and update method, not only constants. They do not validate texture binding or GL.

## Independent automated gates

Only Azul JDK `1.8.0_502` was used (`Zulu 8.96.0.19`, VM `25.502-b07`).

| Gate | Independent result |
|---|---|
| `./gradlew test --no-daemon --tests 'mil.usn.asm.weapon.ciwsBlock1B.*'` | Exit 0; 9 XML suites, 17 tests, 0 skipped, 0 failures, 0 errors. Focused XML was saved before `clean` at `/tmp/wp-m2-qa-102-smoke-focused.Fry1it/xml/`. |
| `./gradlew clean test assemble --no-daemon` | Exit 0; 20 actionable tasks (15 executed, 5 up-to-date); 82 XML suites, 397 tests, 0 skipped, 0 failures, 0 errors. `reobf`, `shadowModJar`, `copyShadowedJar`, and `assemble` completed. XML copied to `/tmp/wp-m2-qa-102-smoke-full.3XuyCB/`. |
| `git diff --check` | Exit 0 before and after the gates; frozen source and test hashes remained unchanged. |

Independent artifact SHA-256: dev JAR `85b7aa1e1e2fcebf2742754f4ff81000c94b248ac65a61235ded01154a5f290c`; reobfuscated JAR `c62f1a4efadf1f51c594cc83438ee13fd6f8286a9647286d44d4f42d8df03b84`; sources JAR `4c00d8cbcc019cf2c5cb583b590198b238d833dc9dccc07c74803d6cca6cd85c`. ZIP-level hashes need not match author archives. These local artifacts and headless tests are automated/source evidence, not a game run.

## Acceptance matrix

| Criterion | Result | Evidence and boundary |
|---|---|---|
| Original override mapping | PASS | Clean archive source and original bytecode agree on layer 2 and direct `% 16` / `/ 16` field assignments. Vanilla Forge setter's layer-0 guard independently verified. |
| Pre-fix regression | PASS (RED corroborated) | Preserved XML/log reproduce both setter and actual update exceptions on the old source; retained artifacts were not modified. |
| Frozen candidate fix | PASS | Only direct coordinate override added; layer 2 and existing update remain. Compiled dev/reobf methods map to the expected MCP/SRG override. No catch, layer change, effect removal, or swallow path. |
| Actual particle regression | PASS (headless seam) | Tests construct actual Smoke, invoke inherited setter reflectively and call real Smoke `onUpdate`; verify both coordinates. `TextureManager` is an unused constructor stub for these calls. |
| Focused/full JDK 8 gates and scope | PASS | Focused 9/17 and full 82/397, zero skips/failures/errors; only two authorized code paths plus author report in source candidate; QA report only added here. |
| Native client crash replay, GL, visual parity, texture atlas, F3+T | NOT RUN | No client/game/server launched. QA100 crash remains a real prior failure and was not converted to a runtime PASS by these tests. |

**Disposition:** Frozen candidate `c61baca` passes this source and automated QA scope. Keep QA100's crash and retained New World/crash artifacts intact. Native replay/render-layer GL state, visual parity, atlas behavior, F3+T, sound, multiplayer, dedicated-server and performance checks remain pending; this report does not authorize launching or modifying those artifacts.
