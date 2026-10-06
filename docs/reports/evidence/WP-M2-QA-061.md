# WP-M2-QA-061 — Independent original ammunition catalog verification

**Result:** Automated/static QA PASS for the frozen source candidate; game observation and user product acceptance NOT RUN/PENDING. 2026-10-06. Distinct QA reviewer, not the ENG-060 source author. This is diagnosis only; no production repair.

## Frozen input and scope

- Worktree `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-061`, branch `codex/wp-m2-qa-061`, HEAD `c78950ab94835575f118ffa6c8388f9fbc1cffc6`, base `1f857b34518edb0b4d149de51bb546debdcd8346`. Initial worktree clean. The exact base..HEAD diff has only the six frozen files below; `git diff --check base..HEAD` exits 0.
- Source: `src/main/kotlin/mil/usn/asm/registry/RegistryItem.kt`; `src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/bulletCIWS/ItemBulletCIWS.kt`; `src/main/kotlin/mil/usn/asm/weapon/mk455inchGun/bullet5inch/ItemBullet5inch.kt`; `src/main/kotlin/mil/usn/asm/weapon/otoM127mm/bullet127/ItemBullet127mm.kt`.
- Tests: `src/test/kotlin/mil/usn/asm/registry/CreativeCatalogItemTest.kt`; `src/test/kotlin/mil/usn/asm/registry/OriginalAmmoCatalogTest.kt`. No resource, Block, Tile, entity, GUI, Packet, NBT, lifecycle, enum, launcher, debug Item, or other source path changed in the frozen diff.
- JDK: Azul OpenJDK `1.8.0_502-b07`, `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`, its `bin` prepended to `PATH`. Original archive JAR SHA-256 `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`; CFR 0.152 tool SHA-256 `f686e8f3ded377d7bc87d216a90e9e9512df4156e75b06c655a16648ae8765b2`.

Read active AGENTS/architecture/roadmap/ACTIVE/build status/known issues, ADR-003/007/010, lifecycle specification, BO-057, ARCH-059, the primary ENG-060 report, and archive AGENTS/migration before verification. ENG-060's self-result was treated as baseline only.

## Independent source and package findings

| Gate | Evidence and conclusion |
|---|---|
| Original class and method | **PASS / CONFIRMED.** Clean archive declarations for `ItemBulletCIWS`, `ItemBullet5inch`, `ItemBullet127mm` each directly extend `net.minecraft.item.Item`; their bodies are incomplete. Independent JDK 8 `javap -p -c` on the original JAR lists only each constructor. CFR files at `/tmp/aegis-ammo-source.KxGsv0/` recover the same four setter calls; original bytecode gives unlocalized name at offsets 5–11, texture at 12–18, ASM tab at 19–29, stack limit at 30–36. SRG mapping rows `19957/20018/19305/17294` identify `setUnlocalizedName`/`setTextureName`/`setCreativeTab`/`setMaxStackSize`. The CFR missing Minecraft-class header does not affect this bytecode-backed constructor mapping. |
| Three fields and order | **PASS.** Source and final JAR `javap -p -c` use those four calls in that order: `ItemBulletCIWS` / `asm:bullet_ciws` / ASM tab / 31; `Item_Bullet_5inch` / `asm:bullet_127mm` / ASM tab / 20; `Item_Bullet_127` / `asm:bullet_127mm` / ASM tab / 22. The original namespace `AegisSystemMod` changes only to current `asm`. All three packaged classes still directly extend `Item`, declare constructor only, and show no custom use/NBT/loading/firing method. |
| Registration and old contract | **PASS.** `RegistryItem.itemRegistrations` retains the old `ItemRegistration(String, MissileItem)` record, eleven entries, exact old order and kinds. A separate `AmmoItemRegistration(String, Item)` list appends `Bullet_CIWS`, `Bullet_5inch`, `Bullet_127mm` after the old eleven in `registerAll`; final JAR contains both record signatures and the two registration loops. Fourteen names are unique. Existing `AegisSystemMod.preInit` call site and phase are unchanged. Original `ModAegisSystem.preInit` places these three in this relative order. There is no ESSM/SRBOC/Launcher/debug or Block/Tile exposure in this diff. |
| Test quality | **PASS.** The new test asserts the three exact registry names/order/concrete classes, fields, assets, direct `Item` superclass, and empty declared-method set. The extended old test keeps the pre-existing eleven kind/name/texture/tab/limit checks, adds an explicit old eleven registry-name table and list-size assertion, and checks fourteen combined unique names. Its `zip` checks cannot silently truncate because both manifest lengths are separately asserted. No old assertion was removed or weakened. Static/fixture tests do not prove creative GUI rendering or in-world behavior. |
| Resources and common side | **PASS at static/package level.** Both current PNGs compare byte-for-byte with the original JAR entries; both final-JAR PNGs compare byte-for-byte with current and original. The final JAR contains both assets and three classes. `javap -p -v` of the three final classes finds no `net/minecraft/client`, LWJGL, or `SideOnly` reference. This is a class-reference check, not a dedicated-server launch. |

The original four-call source-method mapping follows ADR-010/ARCH-059; the candidate does not admit a CIWS projectile, gun, launcher, ammo loader, crafting recipe, or autonomous firing path. BO-057's corrected original denominator is **50 logical entries / 52 stacks**. Existing accepted product coverage remains **29/50 / 31 stacks**; this verified source candidate would be **32/50 / 34 stacks** only after integration, and product acceptance still requires runtime handoff. Historical 46 is not used as the current denominator.

## Commands and measured outcomes

1. `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home PATH=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin:$PATH ./gradlew test --tests '*OriginalAmmoCatalogTest' --tests '*CreativeCatalogItemTest' --tests '*RegistryBlockTest' --tests '*MaterialProvenanceTest' --tests '*ModelLoaderTest' --no-daemon` — exit **0**, `BUILD SUCCESSFUL`, **12 actionable tasks: 11 executed, 1 up-to-date**. Console reports **28/28** passing tests across the five named suites; their XML headers in the subsequent clean run independently total 2 + 4 + 11 + 1 + 10 = **28**, zero failures/errors/skips. The first focused run's XML was replaced by the following `clean` run, so its own XML is not retained.
2. `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home PATH=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin:$PATH ./gradlew clean test assemble --no-daemon` — exit **0**, `BUILD SUCCESSFUL`, **20 actionable tasks: 15 executed, 5 up-to-date**. Actual `build/test-results/test/TEST-*.xml` aggregate: **46 suites, 248 tests, 0 failures, 0 errors, 0 skips**. This is QA's run, not inherited ENG-060 or older 244-test evidence.
3. Final `build/libs/Aegis-System-Mod-0.0.jar` SHA-256: `0daf54a834a3d30bbeb62a296935053100bf4b72fe1d8d9ee41f39d6d27c9994`. ENG-060's separate build hash was `1ae46611d7c3afee12f53614526f1438d03ebe1a1414e97ca9c078bf88af715c`; `unzip -v` comparison excluding ZIP date/time has identical entry names, lengths, compressed sizes, and CRC-32 values. The whole-file hash difference is consistent with differing ZIP timestamps; this report identifies QA's own final artifact rather than substituting the author's hash.
4. JDK 8 `javap -p -c` original and final three classes; `javap -p` final `ItemRegistration`, `AmmoItemRegistration`, `RegistryItem`; original/current/final `cmp` for two PNGs; exact six-file `git diff --name-only base..HEAD`; `git diff --check base..HEAD` — all expected positive checks exit **0**. Negative client-reference search returns no matches. No game/client/server process or EULA action was run.

The Gradle run emitted Kotlin warnings in previously existing code and deprecated `itemStackLimit` getters in tests, including the new ammo assertions. They did not fail compilation or tests; this QA result is not a zero-warning claim.

## Manual/product matrix

| Observation needed in a real game | State |
|---|---|
| Three ASM creative entries in CIWS → 5-inch → 127-mm order, visible names | **NOT RUN** |
| Inventory stacking at exactly 31 / 20 / 22 | **NOT RUN** |
| Original flat icons in inventory, hand, and dropped stacks; 5-inch shares 127-mm icon | **NOT RUN** |
| Inert use, no new loading/firing/crafting behavior; hidden Items remain hidden | **NOT RUN** |
| Stack save/rejoin and F3+T resource reload; no presentation/runtime regressions | **NOT RUN** |

**Disposition:** All authorized independent automated/static/package gates PASS. No code finding requires repair. Manual matrix and user product acceptance remain pending; no CIWS/Launcher/material safety admission follows from this report. No archive/reference, shared doc, source/test/resource, remote ref, or game state was changed by QA.

## Primary acceptance addendum — 2026-10-06, not independent QA game observation

USER `通过 继续` after separate QA0624-part game handoff accepts3Ammo overall. ENG060/QA061/
QA062 COMPLETE for scoped delivery; accepted32/50logical/34stacks. No per-check/independent visual/
NBT/reload measurement supplied, historical manual NOT RUN table above retained, no retroactive
agent game observation. Primary logs show3 registry injections/world entry/save/normal shutdown.
Client commandexit0/16tasks4executed12up-to-date; logSHA256
9ec327ec8708b3e14bed61ff1afd1e4b48d40697a80fc0a1841309084b80ae2c.
Post-exit primary JDK8 assemble exit0/17tasks5executed12up-to-date, package-only not new tests;
runner final JARSHA2564d250fa7eaff8ea6e07b0c895da5ba12fa9304625fa29f15af2169faabc4c310.
Independent artifact0daf54... remains untouched in QA061; no user-tested-final-regenerated-hash claim.
Source c78950a/resource/archive unchanged, no CIWS/Launcher/fire/sourcefix/EULA/remote admission.
