# WP-M2-ARCH-063 — CIWS bullet invocation normalization

**Status: evidence recovery complete; CIWS production admission remains blocked (2026-10-06).** This scoped Architect/evidence investigation changed no production, tests, resources, archive material, ADR, or shared task ledger. It did not execute the original Mod or run a game/build. The sole repository output is this report. All generated artifacts are in `/tmp/wp-m2-arch-063.8ROsZnhs/` and are diagnostic, not transplant source.

## Result and source boundary

`[CONFIRMED]` The original `EntityBulletCIWS.class` has 43 distinct `CallSite_ASM.m` Bootstrap entries (#0–42) used by **64 physical invokedynamic instructions**. Every site has an exact target method type and, for virtual targets, an exact declared receiver type. The scratch class replaces only these 64 instructions with 26 `invokestatic`, 31 `invokevirtual`, and 7 `invokeinterface` instructions. It has no remaining `invokedynamic` instruction; the old constant-pool/Bootstrap records may remain unused. The normalizer verifies matching original indexed targets, target declarations/staticness, method and field shape, annotation payloads, constants, null checks, labels/branches, exception regions, and round-trip instruction shape. It reports 15 methods and 8 fields before and after.

`[CONFIRMED]` This made the call names/types readable to decompilers. CFR 0.152 still emits invalid Java in `func_70071_h_`: its damage-source merge uses a null temporary, and its bubble loop declares `void l` then increments it. Java-mode Vineflower 1.12.0 on the same normalized class renders the damage-source merge and four-iteration bubble loop coherently and exposes both constructors and the complete `onUpdate` branch structure. Vineflower's Kotlin mode still fails to write `onUpdate`. The Java-mode output is **readable evidence, not compilable or production-ready source**: both decompilers place constructor null checks before `super(world)`, which Java source does not permit, and neither output was compiled or run. ARCH-058's bytecode offset map remains controlling where generated text is ambiguous.

## Original bootstrap proof and limits

Original `decompile_clean/asm/CallSite_ASM.java` and original JAR JDK 8 `javap -p -c -v` agree. The method overload used by this class calls `m$$1(lookup, flag, owner, methodType, name)`, compares `handle.type()` with the invokedynamic site type, retries `m$$1(publicLookup(), ...)` only if unequal, then returns `ConstantCallSite(handle)`. It never calls `asType`. The method flags are `0=findVirtual`, `1=findStatic`, `2=findSpecial`, `3=findConstructor`; this bullet uses only 0 and 1. The handler's field-getter/setter overload is not involved. The handler wraps bootstrap failures in `RuntimeException`; this exceptional linkage path is not modeled by direct calls.

`[CONFIRMED, successful-linkage scope]` For all 64 sites, the bootstrap `owner`, `name`, method descriptor, flag, and invokedynamic descriptor were checked without widening or casts: flag 0 site's first argument equals the owner type and remaining arguments/return equal the lookup method type; flag 1 site's full arguments/return equal it. Indexed order was checked against the original `javap -v` `BootstrapMethods`, not inferred solely from scan order. Original archive and cached JDK 8/Forge/Kotlin class declarations were checked for owner interface status, name/descriptor, nonprivate declaration, and staticness. SRG-to-MCP mapping was used only to confirm declarations in the cached development Forge binary (34 physical rows mapped); it did not change the emitted SRG names. A successful handler lookup has an exactly equal type and thus never takes its public-lookup retry. Replacing these sites with the corresponding direct opcode preserves the ordinary call's argument stack and virtual/interface dispatch. `[UNCERTAIN]` This is a structural proof under successful linkage, not a runtime/game or failure-path equivalence test; the original class and normalized class were not loaded/executed against Forge.

The complete 64-row evidence map is [`occurrences.tsv`](/tmp/wp-m2-arch-063.8ROsZnhs/occurrences.tsv): each row gives original Bootstrap ID, method and ASM instruction index, flag, original owner/name/lookup descriptor, site descriptor, replacement opcode/interface bit, declaration owner/access, and any development mapping. Counts by Bootstrap ID (0 through 42, in order) are:

```text
0:1  1:1  2:1  3:3  4:4  5:5  6:1  7:1  8:2  9:1
10:2 11:2 12:2 13:1 14:1 15:1 16:2 17:1 18:1 19:1
20:1 21:1 22:1 23:1 24:4 25:1 26:2 27:1 28:1 29:2
30:1 31:1 32:1 33:1 34:1 35:1 36:2 37:1 38:1 39:1
40:2 41:1 42:1
```

Physical sites by method: `func_70088_a` 3; `func_70071_h_` 49; `explode` 1; `func_70106_y` 1; `func_70014_b` 2; `func_70037_a` 3; `chunkLoaderInit` 5. This map accounts for every original `invokedynamic` in the bullet class; original JDK 8 `javap -p -c` counts 64 and normalized counts zero. The separate base-class `firstUpdate` Bootstrap #8 is not transformed here; its immediate `3/2/1` virtual update behavior remains as ARCH-058 records.

## Readability against the controlling offset map

The line numbers below refer to scratch `vineflower-java/EntityBulletCIWS.java`; offsets refer to the **original** bullet JAR bytecode in ARCH-058. The generated text is corroborating evidence, not a replacement for those offsets.

| Original offset / method | Normalized-source observation and unchanged limit |
| --- | --- |
| Constructors `0–61`, `0–465` | Lines 383–465 retain world/shooter checks, `power=.5`, `limit=40`, size `.02`, firing speed normalization, `limit=Limit+3`, and the exact asymmetric yaw `-0.015` (line 413) versus pitch `-0.0015`. Checks precede `super(world)` in generated Java; this is a source-language decompiler defect. |
| `onUpdate` `0–295` | Lines 122–155 show inherited update/angle setup, swept block trace, and block-truncated end vector. No invented side or target guard. |
| `296–560` | Lines 156–191 show forward entity iteration, nearest intercept, and creative-player hit discard. The null-cast checks remain in the output. |
| `560–904` | Lines 193–242 show Enderman/CIWS-bullet exclusion, speed × power ceiling and random addition, **both** damage-source alternatives merged into the value passed to `func_70097_a` (lines 213–223), server-only living-target hurt-count bookkeeping, then explosion/death without a server-side guard. The post-damage Enderman check remains an empty branch. Block hit also explodes/dies without a side guard. CFR still gets the damage-source local wrong; ARCH-058 original offsets `726–766` control the merge. |
| `904–1079` | Lines 244–264 show horizontal-collision explosion/death, motion, chunk transition, iterate/unforce/clear/force. No `loadedChunks.add` is present in this class; neither decompiler output nor bytecode proves a bounded prior-chunk release chain. |
| `1079–1496` | Lines 266–323 show angle wrapping/interpolation, water bubble loop `0..3` (four calls, lines 298–313), burning check, and age expiry death without explosion. CFR's invalid loop is rejected; original loop offsets control its count. |
| `explode`, `setDead`, NBT/ticket | Lines 327–380 retain ungated `.25f` smoking explosion, ticket release, only `power` NBT write/conditional read, and ticket force; the server ticket request is at lines 115–119. The two ticket-field null checks and parameter checks remain. No new NBT, cleanup, or server guard was inserted. |

`[CONFIRMED]` No transformation was made to the CIWS Tile, base class, source archive, field defaults, arithmetic, age/spread limits, NBT, ticket policy, branch targets, null-check calls, annotations, or metadata. The scratch `ClassWriter(0)` preserved existing frames instead of recomputing behavior. Its method-shape comparison includes opcodes and operands other than the proven substitutions, instruction ordering, labels and branch targets, switch/exception structures, local/stack declarations, and annotation payloads after serialization. This does not prove full JVM/game equivalence; ASM `BasicVerifier` was unavailable in the cached 9.3 core/tree set and was **NOT RUN**.

## Artifacts and verification

| Artifact | SHA-256 |
| --- | --- |
| Original archive `original/ASM.jar` | `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8` |
| Original bullet class extracted into scratch | `d36f5c00407076103ccdd61c65e63b7073da33e2ee21960786d68d8ea961ffb4` |
| Original handler source `decompile_clean/asm/CallSite_ASM.java` | `588f93999bd75eda0473ceedf1c6ba8b0bde38cbe858f6b456c459318d2641fd` |
| Scratch `NormalizeBullet.java` / JDK 8 compiled helper | `af88def32f82fddfed753cabff1cfa00a7e86b43f5d77b3fa9c6c3b8dbff90b0` / `8110b763f9cd9023c2b070e5ec298870a4d3e13607e24e582ca3d052519cc9cb` |
| Scratch normalized class / complete occurrence map | `8f3039b9de6faed1b6504a9da4fa821f393f5478a4ec759a446635f54a83cb4f` / `a54e3e6e3a16a5fc3596523a2fe2f0d07b1f253208335d0ea7d4bda7a4e29de4` |
| CFR 0.152 JAR / old raw single-class Java / normalized Java | `f686e8f3ded377d7bc87d216a90e9e9512df4156e75b06c655a16648ae8765b2` / `4242bc1cc0dc4c4fa9b8917e77a164de6bdd98a8a70c4d671b37225591e499ef` / `27856a012c9a8758eadebf4fcba03ed58400faef820141e54e3156663a9b3539` |
| Vineflower 1.12.0 JAR / Java-mode recovered source | `1dfcfe974395734fa467ce620661c7623d05ba83670de0529b1fbd63ff548b9d` / `3875999c3cb7b1b378f2ddc09e398cab67ac8660619f109e30ba7d631ae4eb3d` |

Scratch includes `original.javap-c.txt`, `original.javap-v.txt`, `normalized.javap-c.txt`, `normalized.javap-v.txt`, `handler.javap-c.txt`, `handler.javap-v.txt`, the helper source/class, map, classes, decompiler logs, and generated Java. All JDK 8 `javac`, normalizer, `javap -p -c`, `javap -p -c -v`, and single-class CFR commands exited **0**. Normalizer output: `PASS ... methods=15 fields=8 indexedTargets=43 physicalSites=64 remainingIndy=0 methodShapeRoundtrip=PASS`. Java 25 Vineflower Java mode and Kotlin mode commands both exited **0**; Kotlin mode nevertheless logs a failed `onUpdate` writer, so exit status is not source validity. An attempted JDK 8 Vineflower launch exited **1** with `UnsupportedClassVersionError` (tool class version 61); existing Java 25 was used **only for the standalone Vineflower decompiler**. No Mod, Kotlin compiler, or project build was invoked under Java 25. JDK 8 remains the original-bytecode inspection, helper, CFR, and project-build baseline. No new dependency was installed.

Reproduction command shape, with exact inputs and output paths:

```sh
J8=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin
S=/tmp/wp-m2-arch-063.8ROsZnhs
A=/Users/akiyama/IdeaProjects/ASM-Recovere
ASM_CORE=/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.ow2.asm/asm/9.3/8e6300ef51c1d801a7ed62d07cd221aca3a90640/asm-9.3.jar
ASM_TREE=/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.ow2.asm/asm-tree/9.3/78d2ecd61318b5a58cd04fb237636c0e86b77d97/asm-tree-9.3.jar
FORGE=/Users/akiyama/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/forgeBin-1.7.10-10.13.4.1614-1.7.10.jar
MERGED=/Users/akiyama/.gradle/caches/minecraft/net/minecraft/minecraft_merged/1.7.10/minecraft_merged-1.7.10.jar
KOTLIN=/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib/1.7.0/a5f42c684ad9003160ef0d0f693ecf0ba7b13549/kotlin-stdlib-1.7.0.jar
SRG=/Users/akiyama/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/srgs/srg-mcp.srg
RT=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/jre/lib/rt.jar
unzip -p "$A/original/ASM.jar" com/gitlab/minecraft_defense_force/asm/weapon/ciwsBlock1B/bulletCIWS/EntityBulletCIWS.class > "$S/EntityBulletCIWS.original.class"
"$J8/javap" -p -c -v "$S/EntityBulletCIWS.original.class" > "$S/original.javap-v.txt"
"$J8/javac" -cp "$ASM_CORE:$ASM_TREE" "$S/NormalizeBullet.java"
"$J8/java" -cp "$S:$ASM_CORE:$ASM_TREE" NormalizeBullet "$S/EntityBulletCIWS.original.class" "$S/EntityBulletCIWS.normalized.class" "$S/occurrences.tsv" "$S/original.javap-v.txt" "$SRG" "$A/original/ASM.jar" "$FORGE" "$MERGED" "$KOTLIN" "$RT"
"$J8/javap" -p -c -v "$S/EntityBulletCIWS.normalized.class" > "$S/normalized.javap-v.txt"
"$J8/java" -jar "$A/tool/cfr.jar" "$S/EntityBulletCIWS.normalized.class" --outputdir "$S/cfr-normalized"
/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin/java -jar "$A/tool/vineflower.jar" --no-kt-enable "$S/EntityBulletCIWS.normalized.class" "$S/vineflower-java"
```

The same JDK 8 `javap -p -c` and `-p -c -v` were run on original handler and both bullet classes. `rg -a -c invokedynamic` over original `javap-c` yields 64 and over normalized `javap-c` yields no match (search exit 1). The previous ARCH-058 raw CFR output was read only from its retained scratch directory. `rg -n '[[:blank:]]+$'` on this report found no trailing whitespace (exit 1); `git diff --no-index --check /dev/null <report>` emitted no whitespace diagnostics (exit 1 because this new report differs from `/dev/null`). No recovered bullet-source compilation, Mod build, game, EULA, or runtime verification occurred.

## Primary review / reproduced structural normalization

Primary read the complete291-line normalizer and original CallSite_ASM source, then reran the
helper under JDK8 into a different scratch directory `/tmp/aegis-ciws-review.jtXpmk/`. Exit0,
15methods/8fields/43indexed/64physical/0remaining/methodShapeRoundtripPASS; normalized class hash
8f3039... and occurrence map a54e3e... exactly match above. Primary inspected recovered onUpdate
collision/damage-source/particle/ticket branches and constructor constraints. This is a second
structural run, not independent source-author implementation QA, original Mod execution, BasicVerifier
or recovered-class compilation. Control-entry dependencies/GUI-ID conflict are in ARCH064.

## Production gates retained

This evidence makes the bullet's original branches easier for a future source writer to review, but it does not admit CIWS implementation. Primary/user decisions remain necessary for canonical Block/Tile/entity registration/tracking and save compatibility; autonomous local targeting and friendly-fire policy; server authority for original ungated damage/explosions; ticket budget, request failure, restore, previous-chunk tracking, unload/stop cleanup; Packet/sync/audio and client particle/resource ownership. The original base's immediate `firstUpdate(3/2/1)` effects must also be preserved or explicitly adjudicated. No guard, policy, or defect repair was selected here. ARCH-056/058 and accepted ADR-002/003/007/009/010 remain the current decision boundary; source writer is **BLOCKED** pending the named architecture/product gates.
