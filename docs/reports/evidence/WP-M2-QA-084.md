# WP-M2-QA-084-R1 — Independent repaired powered-SPY observation verification

- **Role/status:** distinct read-only QA (`gpt-6-sol/high`), not source author; R1 **automated/source PASS**, native product/runtime **NOT RUN**. Primary owns acceptance, ledgers, and integration.
- **Repaired candidate:** `52f31b1cfa74f2928c4300a2724f652e97273b29` on `codex/wp-m2-qa-084-r1` at `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-084-r1`; original source base `0c74565b35018fd358ce34a45102dc1734de82e5`; repair base `6c3349c0c01b89e50925ad4e40f9ed3af2333d19`.
- **Frozen contract:** `docs/reports/architecture/WP-M2-ENG-083-contract.md` SHA256 `b72de2651d60bfda03879ab0bb5300f4b14f8baf7355aacb6752c85a361f2ea8`, Accepted ADR014. No contract revision or source writer overlapped this repeat.

## Preserved first-candidate result

Initial candidate `6c3349c0c01b89e50925ad4e40f9ed3af2333d19` **FAILED criterion 3** because `recordPowerObservation` ran before `markChanged` (dirty/block update). Its separate, immutable QA report was committed as `4822362ac821c97dad1ecbe48fb6fd1317050b5e` in `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-084/docs/reports/evidence/WP-M2-QA-084.md`. That initial independent run measured focused **11 suites/66 tests** and full **59 suites/318 tests**, all zero failures/errors/skips, with final JAR SHA256 `ecd5b466fbc7b1c88ac6a8fe1fb58ba2488250dc8766e9ab97d74ec7955a17d8`. Green tests did not erase the source-order failure. The old QA worktree, report, commit and JAR were read-only in R1; the old JAR hash and report commit were reconfirmed.

## Source scope and original mapping

`6c3349c..52f31b1` changes **only two Kotlin paths**: production `src/main/kotlin/mil/usn/asm/network/tileSync/PowerMessage.kt` moves `markChanged(first)` between successful setter and conditional `recordPowerObservation`; `src/test/kotlin/mil/usn/asm/network/SPYPowerObservationMessageTest.kt` adds one regression that invokes the production apply seam, throws `IllegalStateException` in the changed-notification callback, observes the unchanged propagated power, and requires the setter-cleared receipt to stay null. With original base `0c74565..52f31b1`, the exact candidate remains four production/five test Kotlin paths. No resource, policy, registry, packet ID/side/payload, server 69, 71, 96, 100/76, NBT, common lifecycle or other path changed in R1. `git diff --check 6c3349c..52f31b1` passed.

The first QA report's complete source/note map was checked against R1 and still applies: original `decompile_clean/asm/gui/UYK43GUI.kt` CDElement/lambda2 and `reading_material/gui/UYK43GUI.md` give the white `Connected SPY : <BitSet>` at child `(0,10)` / screen `(170,40)`; original `NormalNetworkData.spy1DAng` and its studied note/JDK8 `getSpy1DAng` bytecode offsets 28–60 gate terminal power and return a new empty BitSet when absent/OFF. Original CD `getSpy1Dang` selects that data; original SPY terminal `spy1DAng` uses four ports and peer metadata, and original `KotlinUtil.bitSetFromIndices` sets/deduplicates indices. Original SPY `initEntity`/setter/NBT, `RPowerMessage` and `PowerMessage` map the retained 71 read, Boolean 69, propagation and saved `power`. Exact archive `ASM-Recovere/original/ASM.jar` SHA256 was independently reconfirmed as `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`; the same clean-source/studied-note/JDK8 evidence and ADR014 client safety glue remain in force. No original unsafe immediate apply/broadcast was transplanted.

## Independent R1 gates, in order

Azul/Zulu `1.8.0_502-b07` was confirmed by `java -version`; both Gradle runs used `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home` with its `bin` first in `PATH`. No dependency was installed.

| Command / check | R1 direct result |
| --- | --- |
| Exact frozen 11-pattern `./gradlew test --tests '*CDSpyObservationGuiTest' --tests '*SPYPowerObservationStateTest' --tests '*SPYPowerObservationMessageTest' --tests '*CDRadarObservationGuiTest' --tests '*UYKModeSelectionGuiTest' --tests '*RadarEnabledMessageTest' --tests '*NetworkSerializationTest' --tests '*NetworkSecurityTest' --tests '*UYQ21PowerSecurityTest' --tests '*CableStateCodecTest' --tests '*UYK43ModeLifecycleTest' --no-daemon` | exit 0; XML counted **before** full run: **11 suites/67 tests/0 failures/0 errors/0 skips**; 12 actionable tasks, 11 executed, 1 up-to-date. New callback-failure test PASSED. |
| `./gradlew clean test assemble --no-daemon` | exit 0; direct final XML: **59 suites/319 tests/0 failures/0 errors/0 skips**; 20 actionable tasks, 15 executed, 5 up-to-date. This is a fresh R1 repeat, not the author's 319 or old QA's 318. No focused replay followed this count. |
| Final JAR | `build/libs/Aegis-System-Mod-0.0.jar` SHA256 `e26468f737f72b75cd6a8e0a935f595d3135a4e4560787118cd09dd3e5afe42f`. Build-specific bytes are recorded without a deterministic-byte claim. |
| Git/source/resource | `git diff --check` exit 0; exactly the original nine candidate Kotlin paths versus base, exactly two R1 paths versus `6c3349c`, no tracked worktree changes after build, resource diff empty. |

The same pre-existing generated/other-module Kotlin warnings and legacy ForgeGradle/deprecation notices appeared; no warning points into the changed production path. This is not a zero-warning claim.

Final JAR inventory contains the changed GUI state/tracker, SPY observation, Power69/RPower71 classes, `assets/asm/textures/gui/widgets2.png`, `mcmod.info`, and `META-INF/AegisSystemMod_at.cfg`. Packaged SPY `javap -p/-v` confirms `func_145843_s()` invalidate, `onChunkUnload()`, and NBT `func_145839_a`/`func_145841_b` overrides calling parent, with no GUI/Minecraft-client/LWJGL symbol in the common SPY class. Packaged Power companion contains both normal and ACTS legacy apply seams without GUI dependency. Its R1 bytecode invokes the `markChanged` callback at offset **865**, then conditionally calls `recordPowerObservation` at **910**; the exception table does not catch the callback. No `.srg`, `.tsrg`, `.tiny` or mapping artifact was generated; absence is not a compile failure. Packet registration remains 69 CLIENT+SERVER and 71 SERVER; the unchanged guards/71 code remain authoritative. Existing serialization fixtures still confirm NORMAL 69/71 **14/13 bytes**. Resources/assets and policy paths are unchanged.

## Seven frozen criteria

| Criterion | R1 verdict and evidence level |
| --- | --- |
| 1. Original mapping | **PASS** source, studied notes and original JDK8 bytecode: white BitSet row at `(170,40)`, terminal power gate, radar warning `(170,90)`/`16734810`; new glue is ADR014 scoped. |
| 2. Unknown/empty/projection | **PASS** unchanged focused fixtures/source: no qualified receipt or bad context/clock/peer gives Unknown; received OFF gives `{}` from power gate; ON with valid installed loaded peers gives deduplicated live-metadata BitSet; ON with no/invalid retained peers is unavailable. Null ports mean only loaded-local projection, never complete server inventory. `installLogical` avoids real FML; fixture global unload is not an isolated per-peer unload proof. |
| 3. Actual 69 apply and repaired order | **PASS** source, fixture and packaged bytecode: nullable receipt-world captured before client queue; loaded position gate precedes lookup; live same-world identity/mode recheck precedes setter. Setter propagation succeeds, changed notification runs once, **then** exact NORMAL SPY receipt records if tick available. Injected callback `IllegalStateException` propagates and leaves marker Unknown; the test calls the same seam used by production handler. Valid loaded rich-IPower/UYQ and ACTS legacy effects remain; ACTS makes no NORMAL marker. Real Netty scheduling is NOT RUN. |
| 4. Reset | **PASS** unchanged fixture/source: constructor null; every direct setter including same-value clears, NBT load invokes setter; invalidate/chunk unload delegate parent and clear; replacement is a new Tile; marker has no World/NBT/registration owner. |
| 5. One 71 | **PASS** unchanged fixture/source: GUI entry/installed terminal identity is evaluated once, out-of-range consumed without send/retry, reconnect of consumed identity stays quiet, close/child exit/replacement clears GUI context. Target-center `distanceSquared<=64` is only a client filter; server guard unchanged. Live request/reply NOT RUN. |
| 6. Presentation/correlation | **PASS for source wording; native visual NOT RUN.** Last-received power/client application age and loaded-only limitation remain, accepted radar 100/76 and SPY-mode/selectors untouched. 69/71 lacks nonce/sample time and 96 has no power-topology correlation; no fresh/current/complete/window promise. Text fit/GL/input require native check. |
| 7. Regression/scope | **PASS for automated/source/package evidence; runtime NOT RUN.** Four production/five test paths total, two R1 paths, 319/319 full tests, unchanged resources/server 69/71/bytes/policy, packaged common-side classes; no catalog or product-completion inference. |

No further source defect was established within this repeat. Manual **NOT RUN** matrix remains: native initially Unknown; actual OFF→`{}` and ON→loaded facings/duplicates; disconnect/reconnect/None/replacement/peer unload/reload, reopen, near/far/no-reply, save/rejoin; radar warning/selector/SPY-mode, icons/OPS28/SPS49/F3+T, text fit/window/input/GL. Real Cable/Forge tick/world/S35/Anvil, transport ordering, multiplayer, dedicated server and performance are unobserved. Old 69 replies first resolved after replacement can still appear as LastReceived, power and 96 topology are not simultaneous, and application age is not server/transit age. No game, EULA, save/world, merge or push operation occurred in QA.

## Primary-attributed subsequent user acceptance (not independent QA measurements)

USER QA085 `通过`2026-10-08 accepts boundedC&D radar/poweredSPY handoffoverall. Primaryclean
runner7f7c3de/source52f31b1 logs startup/4Mods/existingworld/protocol2/save/normalexit,
session29595exit0. No individually supplied orindependentQA-observednative/transport/Anvil/S35/
multiplayer/dedicated/performance results areinferred. OriginalNOTRUN matrix andinitial4822362
FAIL retained;67/319 remain actualindependentautomaticruns, not newtests fromproductPASS.
Primaryadded thisacceptance attributiononlytomaincopy; frozenQA084-R1 worktree/reportcommit09c8798
andindependentrelease e26468...42f remainunchanged. No sourcefix/resource/push byQA.
