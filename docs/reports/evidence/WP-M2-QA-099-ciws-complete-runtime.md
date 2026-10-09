# WP-M2-QA-099 — Independent CIWS complete-runtime QA

**Status:** Candidate `06bad9e0b507fe0d1189ae8192a037d43011325b` is **REJECTED SOURCE** for contract criterion 10. The source and tests remain frozen and unchanged. Do not integrate this candidate; retain the report and prior failure history while R3 is prepared separately.

**Owner role:** Independent, read-only QA. **Requested model/effort:** `gpt-6-luna/high` (requested configuration, not an independently exposed runtime assertion).

## Identity, scope, and evidence

- QA worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-099`, detached at `06bad9e0b507fe0d1189ae8192a037d43011325b`, parent `a4004e92a3e8ea6c86d43ab780c60ee9e34cae95`.
- Source SHA and `git diff --check` were confirmed before and after verification. The source tree had no tracked or untracked changes before this report. No production, test, resource, archive, board, ADR, or contract file was edited.
- The R2 parent-to-candidate delta is exactly the original power-row caption getter, its owned catalog assertion, and the engineering report. The getter now derives `CIWSBlock1B` from the installed block's unlocalized name after the five-character prefix. The projectile death-sender remains the separate original `CIWS` label.
- Frozen evidence hashes match the ENG-098 snapshot: contract R1 `99c141b1fafffc5be6f7357ded8a4bfcf13c53482d9d018bcb9f5130a4b03005`; local particle disposition `1bf10efb78f0feb52e1222c1e9643c5fe66e895de1074eff9da1d023384f838e`; ARCH-097 primary/A/B `6c806326b8678ed3f11d2da9bcc1839fc2201a3c37eba626fee59f00d87ba815`, `f936f5210e5536ef1a6f288541e44a15fd6b6967f74271a8db9fc79888d9f70e`, `bb6cf2133bb748c7e0a40d6a73900cdb3c9315fdfcedd62f3f53a97a25c36809`.
- Original archive `ASM-Recovere` was clean and unchanged. `original/ASM.jar` is `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`; original `EntityBulletCIWS.class` is `d36f5c00407076103ccdd61c65e63b7073da33e2ee21960786d68d8ea961ffb4`. Retained `NormalizeBullet.java` and `occurrences.tsv` hashes match `af88def32f82fddfed753cabff1cfa00a7e86b43f5d77b3fa9c6c3b8dbff90b0` and `a54e3e6e3a16a5fc3596523a2fe2f0d07b1f253208335d0ea7d4bda7a4e29de4`. Original JAR method signatures and bytecode were checked with `javap`; ARCH-058 supplies the exact failed-projectile method/offset analysis. The normalized Java remains structural evidence, not compiled-original or runtime-equivalence proof.
- The source-to-method table in the ENG-098 author report was compared with the original clean sources, the matching `reading_material`, ARCH-096/097, ADR-017, and original bytecode. One packet-number wording error is recorded under criterion 12 below.
- Twelve binary CIWS assets (the three OGGs, two MQOs, block/item/projectile textures, and four `fire0..3` PNGs) byte-compare equal to their original archive assets. The thirteenth checked resource, `assets/asm/sounds.json`, matches the approved `5fa91c6` baseline; no resource path differs between that baseline and this candidate. The sound resource-domain change is therefore inherited authorization, not an ENG-098 source edit.
- Reobfuscated artifact bytecode contains the expected SRG calls, including `World.func_147471_g`, `WorldServer.func_72838_d`, `TileEntity.func_145839_a/func_145841_b`, projectile damage/explosion, and Entity update methods. Common `ASMProxy`, registry, Tile, and ticket classes have no direct client class references; client rendering/particles are in the client proxy boundary. `AegisSystemMod` carries the expected `@SidedProxy` client class name as annotation metadata.

## Verification

Only Azul JDK `1.8.0_502` was used (`OpenJDK 64-Bit Server VM 25.502-b07`). Both commands ran from this exact candidate worktree.

| Gate | Result |
|---|---|
| Focused: CIWS package, `CIWSMessageTest`, `CIWSPowerGuiTest`, `NormalPowerGraphTest`, `RegistryBlockTest`, `MaterialProvenanceTest`, and `CableStateCodecTest` | Exit 0; 15 XML suites, 48 tests, 0 skipped, 0 failures, 0 errors. XML preserved in ignored `build/qa099/focused-results/`. |
| `./gradlew clean test assemble --no-daemon` | Exit 0; 20 actionable tasks (15 executed, 5 up-to-date); 82 XML suites, 394 tests, 0 skipped, 0 failures, 0 errors. `reobf`, `shadowModJar`, and `assemble` completed. |
| `git diff --check` | Exit 0 before and after the gates. Candidate source SHA remained exact. |

Commands run:

```sh
./gradlew test --no-daemon --tests 'mil.usn.asm.weapon.ciwsBlock1B.*' --tests 'mil.usn.asm.network.CIWSMessageTest' --tests 'mil.usn.asm.gui.CIWSPowerGuiTest' --tests 'mil.usn.asm.machineI.uyk43.NormalPowerGraphTest' --tests 'mil.usn.asm.registry.RegistryBlockTest' --tests 'mil.usn.asm.registry.MaterialProvenanceTest' --tests 'mil.usn.asm.cable.serializer.CableStateCodecTest'
./gradlew clean test assemble --no-daemon
```

Independent local artifact SHA-256 values: dev JAR `26856645cc16fd5fe22d24a96a385e3e91a4b5abf7c39e1abbbcdbd01f1d4c1a`; reobfuscated JAR `f43346c0a8fededeec120650c3c5b3783efb12e34239e4d304d0a456cce90356`; sources JAR `c8d20539f1df602b9f9786a9053fb61cbb7d0bd9adb6faea394cbb5d69b851b5`. These packaging hashes differ from the author's hashes; ZIP byte identity was not expected. Compilation emitted existing project warnings and two warnings in `CIWSFireParticles.kt` that assignments to `ownBatchOpen` at lines 231 and 242 are never used; the gates still exited 0.

The full 394-test result includes the inherited 375-test baseline and is not 394 CIWS tests. No CI service job was run. The retained initial 390-test/four-legacy-assertion failure is not erased or relabeled: R1's three existing-test expectation updates are present, and the separate registry/lazy-WCS workaround remains rejected, reverted, and obsolete-green history.

## Contract classification

`SOURCE` is independent source/bytecode review; `AUTOMATED` is this local JDK 8 gate and its fixtures; `NATIVE` means observed Forge/game runtime. These are deliberately separate evidence channels.

| # | SOURCE | AUTOMATED | NATIVE | Independent finding |
|---:|---|---|---|---|
| 1. Typed local graph and exact power whitelist | PASS | PASS | NOT RUN | Static reciprocal Gray/White ports, exact CIWS target whitelist, unchanged graph bounds and ADS-only guards reviewed. `NormalPowerGraphTest` and the Packet96 bridge fixture pass. No real Cable placement/session observed. |
| 2. Ammo and original target selection | PASS | PASS for ammo/risk fixtures; full selection NOT RUN | NOT RUN | Source retains loaded-entity eligibility, neutral/friendly eligibility, intercept/risk limits and no new Cable/aim-ready gate. The tests cover 50/1550/ceil ammo and risk arithmetic, not autonomous target selection in a world. |
| 3. Rotation and six-key NBT quirks | PASS | PASS | NOT RUN | Device-local rotation retains positive remainder, six original keys, missing-speed zero, original yaw-load quirk, and power-load side-effect deferral. Metadata/NBT fixtures pass; native save/reload is unobserved. |
| 4. Volley and projectile behavior | PASS | PASS for arithmetic/first-update seams; full volley NOT RUN | NOT RUN | Source order is spawn→firstUpdate 3/2/1; `firstStepFactor` is `num/3`; server owns damage/explosion; spread, impact and expiry semantics were checked against bytecode. Fixtures do not observe live collision/damage. |
| 5. Registry identity | PASS | PASS | NOT RUN | Canonical block/Tile and entity ID 1 are present; seat ID 4 is unchanged. Registry fixtures pass. Native Forge ID-clamp behavior was not observed. |
| 6. Ticket and sweep admission | PASS | PASS for policy/geometry fixtures | NOT RUN | Source has 1 ticket/bullet, 25-pair cap, 128/512 World and 256/1024 server budgets, depth/quota checks, exact ticket-table identity fail-closed reflection, admission-before-query/load, and old-only-first replacement. Fixture proves limits only, not real Forge quota/chunk IO. |
| 7. Three reservations and partial callback failure | PASS by source inspection | NOT RUN for full server volley/ticket/partial callback | NOT RUN | All three pair reservations are established before force/load passes. `CIWSVolleyTest` covers first-update motion restoration on exception, but does not exercise a server volley, ticket acquisition, or partial-spawn callback. The author's `NOT RUN` remains the correct status for that scenario. |
| 8. Death, unload, stop, and ordered restore | PASS | NOT RUN | NOT RUN | Normal release, LOWEST local-only world unload, local-only stop, and exact CIWS ENTITY restore filtering were reviewed. The ticket fixtures do not execute native Forge lifecycle ordering. |
| 9. S35 and tile messages | PASS | PASS for headless fixtures | NOT RUN | Six-key snapshot and client current-World/installed-tile checks before and after one-shot initialization are present. 64 preserves USC; 67/70/75 are client-only; no SERVER70; 69/71 contracts and 96 common codec remain bounded. Native S35 ordering/late viewer is not proven. |
| 10. Packet 3 audio | **FAIL** | PASS for codec only; handler gate NOT exercised | NOT RUN | See the source blocker below: the candidate adds a loaded-source-chunk requirement absent from the original handler and not admitted by ADR-017. The 500-block send audience remains in source, but some intended recipients can be suppressed locally. |
| 11. Model, particle, GL, and assets | PASS | PASS for static asset/presentation fixtures | NOT RUN | Source model groups/pivot/icon and 104 particle-call dynamics were reviewed; batch cleanup includes success/throw paths. All 13 resource checks pass as described above. Native GL, F3T, audio, and visual parity are not observed. |
| 12. Source map and qualification | **FAIL: report correction required** | PASS: local gates | NOT RUN | The author map labels the initialization request “RPower69”; code and packet registration use `RPowerMessage` / ID 71, while Power69 is the response. This is an author-report mapping error, not a production-code mismatch. CI was not run; inherited 375 tests are not CIWS qualification. |

## Source blocker: packet 3 loaded-chunk suppression

In [`PositionSoundMessage.kt`](../../../src/main/kotlin/mil/usn/asm/network/other/PositionSoundMessage.kt), `onMessage` captures and rechecks the current client World and queues `playCIWSSound`, but line 117 additionally returns when `!receiptWorld.blockExists(message.x, message.y, message.z)`. The sending path in `TileCIWSBlock1B.sendSound` still uses the accepted 500-block audience, and `ASMClientProxy.playCIWSSound` calls `World.playRecord`.

The original archive handler directly calls client `World.playRecord` for the decoded coordinates; it does not look up a block or require a loaded source chunk. Exact Forge 1.7.10 bytecode in the candidate's `forgeBin-1.7.10-10.13.4.1614-1.7.10.jar` confirms:

- `World.blockExists(III)Z` checks Y bounds and delegates to `chunkExists(II)Z`; `World.chunkExists` delegates to `IChunkProvider.chunkExists(II)Z`. It does not load the chunk, but it rejects coordinates in an unloaded client chunk.
- `World.playRecord(String,III)V` dispatches to its `IWorldAccess` list without a chunk-existence check. Client `RenderGlobal.playRecord` creates/stops the positioned record and invokes the sound handler without checking `World.blockExists`.

Therefore this extra guard changes the original sound path: a low-render-distance recipient can receive the packet within the server's 500-block radius while the source chunk is absent client-side, then skip playback. No contract evidence makes loaded-source suppression necessary. Criterion 10 is SOURCE FAIL even though serialization tests pass. Native audibility remains NOT RUN. This report does not alter the candidate; the source owner can address it in R3, followed by fresh independent QA.

## Runtime limits and handoff

Native GUI/input, Netty delivery, S35 late viewer, Anvil/save/rejoin, real Forge ticket/quota/chunk IO, server volley/partial callback, GL/F3T, sound playback, multiplayer, dedicated-server startup, and performance were all **NOT RUN**. No game or server was launched; no EULA or save data was accessed. The accepted product count remains 34/50 logical entries, 36 stacks, and 19 TESRs; this QA does not promote it or turn automated greens into product acceptance.

**Acceptance:** reject `06bad9e` for integration on criterion 10. Preserve the independent evidence, accepted history, failed initial outcome, and obsolete workaround outcome. R3 must be a new frozen source input and receive its own distinct QA worktree/report.
