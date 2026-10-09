# WP-M2-QA-099-R3 — Independent CIWS complete-runtime QA

**Result:** Candidate `a33fdd3775a01ed06356c65463b6c9f7b882472a` passes this independent source review and both requested local JDK 8 automated gates. This is not native/game acceptance or promotion to product acceptance. Native checks listed below remain NOT RUN.

**Owner role:** Independent read-only QA. **Requested model/effort:** `gpt-6-luna/high` (requested configuration, not an assertion of independently exposed runtime identity).

## Frozen identity and scope

- QA worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-099-r3`, detached at the exact candidate SHA above, parent `06bad9e0b507fe0d1189ae8192a037d43011325b`.
- The candidate was clean before verification. Its parent-to-candidate delta is exactly three files: `PositionSoundMessage.kt`, its owned `CIWSMessageTest.kt`, and the ENG-098 author report. This matches the authorized R3 correction. QA changed no production, test, resource, archive, contract, or shared-board files. After verification the only tracked addition is this report.
- Candidate source SHA-256: `PositionSoundMessage.kt` `ca4a5d5d5672882491e48910fc7702874714a4c2e5ef4588dcd882b2662e943b`. Frozen R1 contract SHA-256 `99c141b1fafffc5be6f7357ded8a4bfcf13c53482d9d018bcb9f5130a4b03005`; local particle disposition `1bf10efb78f0feb52e1222c1e9643c5fe66e895de1074eff9da1d023384f838e`; ARCH-097 primary/A/B `6c806326b8678ed3f11d2da9bcc1839fc2201a3c37eba626fee59f00d87ba815`, `f936f5210e5536ef1a6f288541e44a15fd6b6967f74271a8db9fc79888d9f70e`, `bb6cf2133bb748c7e0a40d6a73900cdb3c9315fdfcedd62f3f53a97a25c36809`.
- Original archive remained read-only. `original/ASM.jar` SHA-256 is `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`; original `EntityBulletCIWS.class` SHA-256 is `d36f5c00407076103ccdd61c65e63b7073da33e2ee21960786d68d8ea961ffb4`. Retained normalized bullet/map evidence was reviewed as structural source evidence, not compiled-original or runtime equivalence.
- The previous independent R2 report and rejection remain intact in `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-099/docs/reports/evidence/WP-M2-QA-099-ciws-complete-runtime.md`. R3 addresses that report's criterion-10 source finding; this report does not amend the old result.

## Independent verification

Only Azul JDK `1.8.0_502` was used (`Zulu 8.96.0.19`, VM `25.502-b07`).

| Gate | Result |
|---|---|
| Focused CIWS/network/GUI/graph/registry/material/codec command | Exit 0; 15 XML suites, 49 tests, 0 skipped, 0 failures, 0 errors. XML copied before clean to `/tmp/wp-m2-qa099-r3.EJeH82/focused/`. |
| `./gradlew clean test assemble --no-daemon` | Exit 0; 20 actionable tasks (15 executed, 5 up-to-date); 82 XML suites, 395 tests, 0 skipped, 0 failures, 0 errors. `reobf`, `shadowModJar`, `copyShadowedJar`, and `assemble` completed. |
| `git diff --check` | Exit 0 before and after gates; candidate SHA and reviewed contract hashes stayed unchanged. |

Focused command:

```sh
./gradlew test --no-daemon --tests 'mil.usn.asm.weapon.ciwsBlock1B.*' --tests 'mil.usn.asm.network.CIWSMessageTest' --tests 'mil.usn.asm.gui.CIWSPowerGuiTest' --tests 'mil.usn.asm.machineI.uyk43.NormalPowerGraphTest' --tests 'mil.usn.asm.registry.RegistryBlockTest' --tests 'mil.usn.asm.registry.MaterialProvenanceTest' --tests 'mil.usn.asm.cable.serializer.CableStateCodecTest'
```

Full command:

```sh
./gradlew clean test assemble --no-daemon
```

Independent build artifact SHA-256 values: dev JAR `55fec04e89c030d807ce75b8970d3f80fc139cad81616820f7ef0abfd80e934b`; reobfuscated JAR `1f4d6152cc02c3c264c4359a03a6749efa6806a305631decf4e5168757623d6e`; sources JAR `31ad06ef5f62d2841a16c47f8f11d32524483788fcfb3ba8dc9095023dc23cfd`. ZIP-level reproducibility with the author's archives was not expected. The reobfuscated artifact contains the CIWS entity and SRG-named Minecraft calls. `ASMProxy` bytecode contains no direct `net/minecraft/client`, `CIWSFireParticles`, or `ASMClientProxy` reference. This verifies static packaging boundaries, not dedicated-server startup.

R1's initial 390-test/four-legacy-assertion failure is preserved. The separate registry/lazy-WCS-port workaround remains rejected, reverted, and obsolete-green history; final canonical manifest/static WCS ports and the three R1-authorized existing test expectation updates are present. The 395-test total includes the inherited baseline and is not 395 CIWS tests. No CI service job ran.

## Contract classification

`SOURCE` means source/original-bytecode/API review; `AUTOMATED` means local fixtures and gates; `NATIVE` means actually observed Forge/game behavior. Rows retain the evidence limits even when tests pass.

| # | SOURCE | AUTOMATED | NATIVE | Independent result and limit |
|---:|---|---|---|---|
| 1. Typed local graph and exact power whitelist | PASS | PASS | NOT RUN | Actual reciprocal Gray/White ports, typed CIWS bridge, exact target whitelist and unchanged graph/session limits reviewed. NormalPowerGraph and Packet96 bridge fixtures pass; real Cable placement/session not observed. |
| 2. Ammo and original target selection | PASS | PARTIAL PASS | NOT RUN | Original loaded-entity eligibility/risk/intercept and neutral/friendly eligibility remain; no new hostile-only, Cable, or aim-ready firing gate. Ammo 50/item, 1550 cap, ceil partial consumption and risk arithmetic fixtures pass; autonomous selection in a live World is not exercised. |
| 3. Rotation and six-key NBT quirks | PASS | PASS | NOT RUN | Six original keys, fresh speed 5.75 versus absent-key zero, positive metadata remainder, yaw-load quirk, non-pass-180 clamp and original AND sync condition reviewed; headless fixtures pass. Native save/reload not observed. |
| 4. Volley and projectile behavior | PASS | PARTIAL PASS | NOT RUN | Source retains interleaved spawn→firstUpdate 3/2/1, `num/3` first-step factor, asymmetric spread, swept nearest-hit path, original damage/explosion/wet/expiry semantics and server authority. Ordering/arithmetic and exception motion-restoration fixtures pass; collision/damage/explosion are not observed. |
| 5. Registry identity | PASS | PASS | NOT RUN | Canonical block/Tile and mod-local entity ID 1, unchanged Seat ID 4 and tracking configuration reviewed; registry fixtures pass. Forge ID clamp not observed. |
| 6. Ticket and sweep admission | PASS | PARTIAL PASS | NOT RUN | Source review confirms positioned admission, one ticket/bullet, 25 pair cap, 128/512 World and 256/1024 server budgets, Forge quota/depth checks, fail-closed exact ticket-table identity reflection, explicit admitted loads, and old-only-first replacement. Policy/geometry fixtures pass; actual Forge quota, force and chunk IO are unobserved. External event-added Explosion entities remain outside the stated guarantee. |
| 7. Three reservations and partial callback failure | PASS by source inspection | NOT RUN for the required full scenario | NOT RUN | Three pair reservations are published before force/load events and firing effects. The fixture does not run a live server volley, actual ticket acquisition, or partial-spawn callback. No runtime or seam result is promoted to that coverage. |
| 8. Death, unload, stop, ordered restore | PASS | NOT RUN for Forge lifecycle | NOT RUN | Normal release, LOWEST local-only unload, local-only server stop and exact CIWS ENTITY restore filtering reviewed. No Forge lifecycle/save/rejoin execution. |
| 9. S35 and tile messages | PASS | PASS for bounded headless fixtures | NOT RUN | Six-key snapshot and exact installed/current-World checks around one-shot initialization; 64 preserves USC, 67/70/75 remain CLIENT-only, no SERVER70, 69/71 policy and 96 common codec remain unchanged. Native initial/late S35 ordering not observed. |
| 10. Packet 3 audio | PASS | PASS for codec and queued-dispatch seam only | NOT RUN | R3 removes the unauthorized source `blockExists` gate. Original bytecode/decompile mapping directly invokes client `World.playRecord`; Forge `World.playRecord` dispatches to `IWorldAccess` without a chunk check, whereas `blockExists` rejects absent chunks. R3 retains CLIENT/remote/current-World, queued END-thread, three-event allowlist, Y=0..255 and bounded single-gzip validation. The new test proves the seam accepts an unloaded source and rejects wrong side, changed World and invalid Y; it does not run `onMessage`, Forge audience delivery, native thread timing or audible playback. |
| 11. Model, particle, GL and assets | PASS | PASS for static asset/presentation fixtures | NOT RUN | Original model groups/pivot/icon and particle emission/source dynamics reviewed; local batch cleanup path inspected. Exactly 13 binary assets byte-compare equal to original: two MQOs, three OGGs, `wgb.png`, projectile `bullet.png`, `ciws_block1b.png`, ammo icon `textures/items/bullet_ciws.png`, and four `fire0..3.png`. Approved `sounds.json` is a distinct 14th resource and matches SHA `608899f0ac6bf34474245886a4b18067664cf307fc08e30ab0fc8c89ff84845c`; no resources differ from the approved sound baseline. GL, F3T, visual parity and audio remain unobserved. |
| 12. Source map and qualification | PASS | PASS for requested gates | NOT RUN | Original method/document→device-local method/glue map checked against clean source, reading material, ARCH-096/097, ADR-017 and original bytecode. Corrected map says RPower71 request / Power69 response. Exact candidate gates passed, but no native or CI qualification is implied. |

The R3 audio correction is source-admitted: the server retains its original 500-block packet audience and client playback no longer invents a loaded-source-chunk prerequisite for `playRecord`. The source seam's test-world `blockExists == false` is not a native low-render-distance listener test. Native audibility remains NOT RUN.

## Preserved limits and disposition

Native GUI/input, real Netty delivery, S35 late viewer, Anvil/save/rejoin, Forge ticket quota/chunk IO, live server volley and partial callback, GL/F3T, sound playback, multiplayer, dedicated-server startup and performance are all **NOT RUN**. The fixture coverage for codec, graph, ticket geometry, volley ordering, and dispatch seam is narrower than those runtime scenarios. No game/server was launched, and no EULA or world data was accessed.

**Disposition:** Independent source and requested automated gates PASS for frozen R3 `a33fdd3`; native/product acceptance remains unqualified. Preserve the earlier R2 criterion-10 rejection, initial 390/four-failure evidence, and obsolete workaround history. This QA result alone does not authorize integration, catalog advancement, or promotion of the accepted product count.
