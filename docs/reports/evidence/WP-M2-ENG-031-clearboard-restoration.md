# WP-M2-ENG-031 — ClearBoard original-source restoration

## Status

ACCEPTED — SELF-VERIFICATION, INDEPENDENT AUTOMATED QA AND OVERALL USER PRODUCT PASS (2026-10-05).
The product owner returned `成功 继续` after the eight-item runtime handoff. Instrumented scheduler/
TileTicks evidence remains separately NOT RUN. Implementation is frozen at `be81242fdb69de7239841c6b1a9a47f453778ac2`
in `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-031`, branch `codex/wp-m2-eng-031`, base
`e211108`. The primary owner integrated the identical 11 scoped files on main at
`ad3b8355f93c0f5f8b1373c7f978cc08624db925`; scoped `git diff --exit-code be81242 -- <allowlist>`
returned 0 before commit. This integration is now accepted for the catalog product slice, without
claiming a separately instrumented scheduler or post-EULA dedicated-world pass.
Primary owner owns this report and integration; implementation subagent uses `gpt-6-sol/high`.

## Source and studied-document map

Archive paths below are relative to `/Users/akiyama/IdeaProjects/ASM-Recovere`.

| Restored behavior | Original source and studied note | Contract |
|---|---|---|
| Block construction/name/tab/icon | `decompile_clean/asm/machineI/cicClearBoard/BlockClearBoard.kt:22,76-83`; `reading_material/machineI__cicClearBoard/BlockClearBoard.md` | Iron BlockContainer, `ClearBoard`, ASM tab, normalized `asm:cic_clearboard` |
| Physical Cable compatibility | Same Block source `:31-33` and note | Gray declaration only, no logical device/ports |
| Placement metadata and schedule | Same Block source `:35-50` and note | `floor((yaw*4f/360f).toDouble()+2.5)&3`, plus `nextInt(3)<<2`; flag 2, then one inherited schedule request |
| Activation and Tile factory | Same Block source `:26-29,52-62` and note | Empty hand/other item true, Cable item false; constructs real Tile |
| Non-opaque/non-normal render flags | Same Block source `:64-74` and note | false/false/-1; unit collision and drop inherited, not derived from model bounds |
| Tile bounds and lifecycle | `decompile_clean/asm/machineI/cicClearBoard/TileClearBoard.kt:9-14`; matching `TileClearBoard.md` | Render AABB only: `(x-1,y-.5,z-1)` to `(x+2,y+1.05,z+2)`; no business/custom NBT |
| Three assets/texture/model index | `decompile_clean/asm/machineI/cicClearBoard/ClearBoardModel.kt:19-41`; matching `ClearBoardModel.md` | Three original models, `uyq_21_on.png`, index `metadata>>2` without clamp |
| Render pass values/order | Same model source `:32-41` and note | obj1 ordinary, obj3 packed160, obj2 packed200/emission .8 |
| TESR and preload | `decompile_clean/asm/machineI/cicClearBoard/ClearBoardRenderer.kt:12-20`; matching `ClearBoardRenderer.md` | Real installed Tile world rendering and original model preload responsibility |
| Registry/save identity | `decompile_clean/asm/ModAegisSystem.kt:296,386`; BO-027/ADR-007 | Exact local `Clearboard` and `TileClearBoard`, existing current `asm` namespace |

Focused notes have limited detail; they are used together with exact source, BO-027/028 and the
accepted ARCH-029 contract, not as standalone proof. Primary owner rechecked original Block/model
bytecode with JDK 8 `javap -p -c` on `original/ASM.jar`: placement call order, random bound/shift,
activation return and group/light/emission values are CONFIRMED. Decompiled activation omits its
return; bytecode explicitly returns `canLaunch`, resolving that defect.

## Accepted compatibility adaptations

- SRG names map to current MCP methods; packages/resources use the accepted current namespace.
  Existing registry/proxy manifests own preInit/init integration; no new lifecycle phase or API.
- `TileClearBoard.canUpdate() = false`: accepted ARCH-029 compatibility glue for the current
  recurring `CustomTileEntity` base. No init-dependent rendering, custom NBT or business work added.
- The shared fixed-light helper gains a packed-light argument defaulting to 200. Existing UYK callers
  remain unchanged. The obj3 zero-emission normalization is INFERENCE expressly accepted by ARCH-029;
  original incoming emission before obj3 remains UNCERTAIN, not relabeled as bytecode proof.
- The current shared direction base preloads one model and has a final method. Primary-owner
  disposition recorded in ACTIVE allows the device model to reuse its existing internal transform
  guard and cache directly, preload all three, and fetch each render rather than retain stale model
  objects after reload. Shared base/cache/lifecycle ownership is unchanged.
- Live metadata lookup for direction and variant preserves accepted KI-008 instance isolation;
  original Tile cached metadata is not intentionally reintroduced.
- Original `CMath.RANDOM` is an unseeded `java.util.Random`; current CMath lacks that member. A local
  single Random preserves `nextInt(3)` behavior without expanding the math API. Identical original
  cross-device global RNG sequence is not claimed.

## Asset provenance (primary-owner independent check)

The five existing active-repository assets have matching SHA-256 to the exact original JAR entries
under `assets/aegissystemmod/`. No asset edit or generated substitute is needed.

| Path under `src/main/resources/assets/asm/` | SHA-256 |
|---|---|
| `models/cic_clearboard_01.mqo` | `2a9cfd831d03be21d87423b124cc467d152cdda13a73c2aa6a853f06ee3b5832` |
| `models/cic_clearboard_02.mqo` | `92f8930b429e7fce0c4a0d74f626c6a8396b1d928c95e698aac2f8e13fbf1688` |
| `models/cic_clearboard_03.mqo` | `55f9f4505b487d8918caea1d37af50852cd86dd9e89a48aba3a50867a91b9aca` |
| `textures/models/uyq_21_on.png` | `abaffbcf4a982fb9249f851c23ff9ecc5848b9d866c71989c2a200cd0990bb6c` |
| `textures/blocks/cic_clearboard.png` | `f7b079e6195328c789b3a819ee4a6053fc8df65647322d8f1e9991d39826482e` |

## Verification and handoff

Implementation environment: Azul/Zulu JDK 8 `1.8.0_502`, Gradle 7.6.6, Kotlin 1.7.0 and
Forge/Minecraft 1.7.10-10.13.4.1614. Commands ran in the isolated implementation worktree:

| Verification | Exit | Result |
|---|---|---|
| Java 8 `compileKotlin --no-daemon` | 0 | Production compile PASS |
| Focused `ClearBoardCatalogTest`, `RegistryBlockTest`, `ModelLoaderTest`, `FixedLightPassTest` | 0 | 24/24 PASS |
| `JAVA_HOME=$(/usr/libexec/java_home -v 1.8) ./gradlew clean test assemble --no-daemon` | 0 | 20 actionable tasks: 15 executed, 5 up-to-date; reobf/shadow/assemble PASS |
| Generated test XML | 0 | 38 suites, 214 tests, 0 failures/errors/skips; primary owner independently counted |
| `git diff --cached --check` and primary-owner integration `git diff --check` | 0 | PASS |

Focused placement invokes the production method 72 times over cardinal, negative and wrapped yaw,
observes all three random variants and verifies flag 2 followed by one inherited delay-10 request.
Activation invokes both the original helper and actual Block callback with empty/Cable/other held
item. Unit physical boxes, damage/quantity and ItemBlock metadata remain distinct from Tile culling.
All 12 valid indices and all three asset group sets are covered; malformed index fallback is absent.
No custom Tile update/NBT method or logical Cable device is declared. Lighting split tests retain
200 and add 160; tests do not claim actual OpenGL state observation.

Implementation artifact hashes under `build/libs/`:

| Artifact | SHA-256 |
|---|---|
| `Aegis-System-Mod-0.0-dev.jar` | `77110f6b570c98df342896a683b175ede705c0d2125951683bc2f7fd92faa4bf` |
| `Aegis-System-Mod-0.0-sources.jar` | `4700640888776871d392461b5333c9a93fa9c47022fe682c1aa1280f0010650b` |
| `Aegis-System-Mod-0.0.jar` | `865c68f3e5d8741607d5e5987de1cbb620c0a1b1fab9b100f9bb63b94c1ca4f7` |

Primary-owner source review removed two unnecessary deviations before freeze: null arguments retain
the original NPE behavior rather than `requireNotNull`'s IllegalArgumentException; physical Cable info
is constructed per call as in original source rather than cached as an optimization.

Changed files: four new ClearBoard production files; ClearBoard-only registry/proxy entries;
FixedLightPass packed-light parameter; new ClearBoardCatalogTest; scoped RegistryBlockTest,
ModelLoaderTest and FixedLightPassTest additions. Exactly the ENG-031 eleven-file allowlist changed.
No assets, other devices, shared direction base, topology, Packet/NBT or accepted ADR changed.

Independent `WP-M2-QA-032` passed against integrated candidate `ad3b835`: focused 24/24 and full
214/214, 38 suites, zero failures/errors/skips. Report source commit `d86293d` is integrated in
`docs/reports/evidence/WP-M2-QA-032.md`. Server discovery exited 0 at `eula=false` after identifying
four Mods; it did not reach completed Mod initialization/registration or a ticking world. Compiled
common-class reference scans found no client-only references; this is not a full server runtime pass.
At the independent QA phase, visuals, world activation/collision/drop, save/rejoin, low-light GL
isolation and F3+T were PENDING MANUAL. The later primary-owner client run and overall user acceptance
are attributed separately in the QA-032 addendum; no per-item observations by the subagent are invented.
The recorded scheduler test proves call order/count/delay in a test World, not a real WorldServer
queue dispatch or observed vanilla `TileTicks` save; that instrumentation remains separately pending.

### Final test-package handoff (primary-owner packaging verification)

The server probe's `:jar` task replaced the QA assembly output with a development JAR, as disclosed
in the independent report. The primary owner reran Java 8 `./gradlew assemble --no-daemon` in the
unchanged QA worktree: exit 0, 17 actionable tasks (3 executed, 14 up-to-date); `reobf`, `shadowModJar`
and `copyShadowedJar` completed. No production/test/resource file changed and no test pass was
inferred from this packaging-only command.

Historical pre-client handoff:
`/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-032/build/libs/Aegis-System-Mod-0.0.jar`,
SHA-256 `09836e5c6bc821143e484c765d1112a38e3c0fe8ee97d2729fd868219cc503d9`.
ZIP entries contain all four ClearBoard classes and relocated
`mil/usn/asm/libs/kotlin/jvm/internal/Intrinsics.class`. JDK 8 `javap` confirms the Block placement,
activation and Tile-factory overrides are reobfuscated SRG methods (`func_149689_a`, `func_149727_a`,
`func_149915_a`), not development-only MCP overrides. This final handoff hash is distinct from the
independent report's historical pre-probe assembly hash; no whole-JAR equality is asserted.

The later `runClient` again regenerated the development JAR. After normal exit, the primary owner
reran the same JDK 8 assembly (exit 0; 17 tasks, 3 executed/14 up-to-date), then rechecked the four
classes, relocated Kotlin and SRG overrides. Current final packaged JAR at the same path is SHA-256
`25ba054c47c9128d2411035831de5622fbd012c8c236ddb88e92a19e328db589`. This packaging run did not
rerun tests. Do not attribute the user's game test to this packaged hash: the client used the frozen
candidate's development classpath; its functional code remains `ad3b835`.

## User runtime handoff (OVERALL USER ACCEPTED)

Use the independently verified candidate in a disposable test world. Do not downgrade an existing
world containing the new canonical Block/Item to a build without ClearBoard registration.

1. ASM creative tab: Clearboard appears once; existing devices and eleven Tier B1 Items remain.
2. Inventory, hotbar, first/third-person hand and dropped item retain the original flat icon.
3. Place different-facing instances together; previous devices do not change facing when another is
   placed, removed, or revisited. Observe all three original visual variants and four facings.
4. Empty hand and a non-Cable item open no GUI and perform no business action. Cable use is allowed
   to proceed because activation returns false for the Cable ItemBlock; this is not a launch action.
5. Block selection/collision covers the single core cube, not its expanded render bounds. Ordinary
   survival break drops one metadata-0 Block item when normal drop rules allow it; creative break
   remains vanilla. No custom multi-block collision was authorized for ClearBoard.
6. Gray/Black Cable may join physically; White Cable is not Gray-compatible. Physical adjacency does
   not add a logical device, port, power consumer, weapon or Packet 96 member.
7. Save/rejoin and chunk reload retain the placed variant/facing and the real world model.
8. In low light, inspect the original fixed-light groups; neighboring UYK devices must not inherit
   ClearBoard emission/color. F3+T rebuilds models safely, with item icons and multi-instance facing
   unchanged and no new texture/model/GL errors.

Record PASS/FAIL per item. A general gameplay PASS does not by itself claim instrumented scheduler,
WorldServer dispatch or pre-dispatch `TileTicks` observation.

On 2026-10-05 the product owner responded `成功 继续` to this checklist. This is overall product
acceptance; no eight individual PASS/FAIL measurements were supplied. The primary-owner launch
independently establishes Mod initialization, integrated-world handshake/entry and normal shutdown,
not direct visual observation of every checklist item. Retain the scheduler/TileTicks and
post-EULA dedicated-world instrumentation gaps as NOT RUN, not blockers invented from a user PASS.

User-owned staged access-transformer deletion and unstaged `sounds.json`/`mcmod.info` changes are
excluded from task commits and isolated builds. No archive edits or remote push are authorized here.
