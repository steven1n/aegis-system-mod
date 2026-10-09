# WP-M2-ARCH-097-A — Exact original CIWS bullet source recovery

**Status:** Bounded source evidence COMPLETE, 2026-10-09. This is evidence for the primary ARCH-097 contract, not an accepted ADR, a production source transplant, or a Mod/runtime result. Repository outputs are this report and the exact helper/map retained under `docs/reports/evidence/ciws-source-recovery097/`. The untouched active checkout also contains user-owned staged cfg deletion and sounds/mcmod edits.

## Provenance and result

The disappeared ARCH-063 scratch helper was recovered by reading only its matching output in the exact same-chat session `/Users/akiyama/.codex/sessions/2026/08/30/rollout-2026-08-30T09-30-47-01a0504a-61de-7ff1-873e-4d857b3a50aa.jsonl` (event ordinal 15714). Its fresh file hash **exactly** matches ARCH-063's recorded `af88def3…ff90b0`. The helper was compiled with Azul JDK 8 and rerun against the exact original bullet class. The normalized class, 64-row map, original-class CFR Java, normalized CFR Java, and Java-mode Vineflower Java **all exactly match their historical hashes**. No source was patched to obtain those matches.

| Exact artifact | SHA-256 / observed result |
| --- | --- |
| `/Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar` | `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8` |
| Original JAR `EntityBulletCIWS.class` entry / extracted scratch file | `d36f5c00407076103ccdd61c65e63b7073da33e2ee21960786d68d8ea961ffb4` |
| Original `CallSite_ASM.java` / incomplete clean bullet Kotlin | `588f93999bd75eda0473ceedf1c6ba8b0bde38cbe858f6b456c459318d2641fd` / `7bdfc1ff5c275076f7fa2618e11ea5108f88e850517e6f4f4419d61b923281ef` |
| Retained [NormalizeBullet.java](../evidence/ciws-source-recovery097/NormalizeBullet.java) / scratch JDK8 `.class` | `af88def32f82fddfed753cabff1cfa00a7e86b43f5d77b3fa9c6c3b8dbff90b0` / `8110b763f9cd9023c2b070e5ec298870a4d3e13607e24e582ca3d052519cc9cb` |
| Scratch `EntityBulletCIWS.normalized.class` / retained [complete occurrence map](../evidence/ciws-source-recovery097/occurrences.tsv) | `8f3039b9de6faed1b6504a9da4fa821f393f5478a4ec759a446635f54a83cb4f` / `a54e3e6e3a16a5fc3596523a2fe2f0d07b1f253208335d0ea7d4bda7a4e29de4` |
| CFR 0.152 JAR / original single-class Java / normalized Java | `f686e8f3ded377d7bc87d216a90e9e9512df4156e75b06c655a16648ae8765b2` / `4242bc1cc0dc4c4fa9b8917e77a164de6bdd98a8a70c4d671b37225591e499ef` / `27856a012c9a8758eadebf4fcba03ed58400faef820141e54e3156663a9b3539` |
| Vineflower 1.12.0 JAR / [Java-mode recovered source](/tmp/wp-m2-arch-097-a.Hk89VLYp/vineflower-java/EntityBulletCIWS.java) | `1dfcfe974395734fa467ce620661c7623d05ba83670de0529b1fbd63ff548b9d` / `3875999c3cb7b1b378f2ddc09e398cab67ac8660619f109e30ba7d631ae4eb3d` |

Scratch root: `/tmp/wp-m2-arch-097-a.Hk89VLYp/`. It contains the original and normalized class, JDK8 `original.javap-{c,v}.txt`, `normalized.javap-{c,v}.txt`, `base.javap-{c,v}.txt`, `handler.javap-v.txt`, CFR outputs/logs, Vineflower output/log, and a **separate** diagnostic `VerifyBullet.java`. The exact helper and occurrence map are now retained in the active repository; the class/decompiler/diagnostic scratch files can disappear, and their hashes/reproduction commands are recorded here. Retained helper/map compare byte for byte with scratch (`cmp` exit 0), and TSV has one header plus 64 data rows.

## Mechanical callsite and shape proof

**CONFIRMED, successful-linkage scope.** The original `CallSite_ASM.m` method overload invokes `findVirtual` for flag 0 and `findStatic` for flag 1, compares exact handle and site types, and otherwise retries `publicLookup`; it never calls `asType`. The recovered normalizer checks the original JDK8 `javap -v` Bootstrap order, owner/name/descriptors/flag, receiver plus argument and return stack types, declaration availability/nonprivacy/staticness, and owner interface status in the original JAR or cached JDK8/Forge/Kotlin declarations. All 43 indexed targets #0–42 and all **64 physical** bullet callsites pass. The emitted replacements are 26 `invokestatic`, 31 `invokevirtual`, and 7 `invokeinterface`; zero `invokedynamic` remain. All site descriptors match the corresponding direct call stack without an adapter, under successful linkage. Failure-path exception identity/wrapping and actual Forge linkage were **NOT RUN** and are not asserted equivalent.

The complete TSV records, per physical occurrence, bootstrap ID, method and instruction index, flag, owner/name/lookup and site descriptors, opcode/interface bit, declaration owner/access, and development mapping where needed. Per-method physical counts: `func_70088_a` 3; `func_70071_h_` 49; `explode` 1; `func_70106_y` 1; `func_70014_b` 2; `func_70037_a` 3; `chunkLoaderInit` 5. Original class has 15 methods/8 fields. The helper changes only `InvokeDynamicInsnNode` to the justified `MethodInsnNode`, then compares pre/post serialized class/field metadata and every method's access, descriptor, signature, declared exceptions, annotations/parameters, max stack/locals, instructions, constant operands, labels/jump targets, exception regions, frames, and local/line structure. That includes arithmetic, Kotlin/Java null-check calls, NBT keys, side conditions, and all existing exits. It writes with `ClassWriter(0)`, not frame/logic recomputation. Its result is:

```text
PASS class=com/gitlab/minecraft_defense_force/asm/weapon/ciwsBlock1B/bulletCIWS/EntityBulletCIWS methods=15 fields=8 indexedTargets=43 physicalSites=64 remainingIndy=0 methodShapeRoundtrip=PASS
```

Additionally, an independent **diagnostic only** ASM 9.8 `Analyzer(new BasicVerifier())` run on both original and normalized classes passes all 15 methods. It does not load Forge/game classes, establish class-hierarchy assignability at runtime, or prove linkage/game equivalence. The producer helper and its output hash were not changed for this check.

## Fresh readable method/branch map

Offsets below are from the **original** `original.javap-c.txt`, not normalized positions. The independently readable Vineflower Java is corroboration at the listed lines. The incomplete clean bullet Kotlin has no usable firing constructor or `onUpdate`; original bytecode controls on disagreement.

| Original method/offset | CONFIRMED recovered path and source coordinate |
| --- | --- |
| World constructor 0–61; firing constructor 0–465 | Java lines 383–465: pre-super World/shooter checks, `loadedChunks` empty, `power=.5`, default `limit=40`, size `.02`; firing muzzle at Tile center plus gun height, normalized speed, `pitch=rad+random*.003-.0015`, **yaw** `rad+random*.003-.015`, `limit=Limit+3`. World ctor render weight 10 versus firing 4. The exact negative yaw shift is not a symmetric spread correction. |
| `func_70071_h_` 0–295 | Java 122–155: inherited update and conditional angle initialization, start/end vectors, block trace and truncation of end vector at a block hit. |
| 296–560 | Java 155–192: forward eligible-entity iterator in swept AABB enlarged by 1, each hitbox enlarged `.2`; nearest segment intercept can replace block MOP. Creative-player MOP is discarded. No shooter/friendly prefilter is present. |
| 560–904 | Java 194–243: block hit explodes/dies; for entity hit exclude Enderman and another CIWS bullet, move to hit point minus `.01*motion`, calculate `ceil(sqrt(v²)*power)` plus `Random.nextInt(base/2+2)`. At original 726–766 both damage-source branches merge on stack into local 15 before `attackEntityFrom`; Java lines 213–223 show the proper null-shooter `causeThrownDamage` versus `DamageSourceBulletCIWS`. Only living-target hurt-count bookkeeping is side guarded; damage and explosion are not. Original 845–852 post-damage Enderman branch is a no-op. |
| 904–1079 | Java 245–264: horizontal collision explodes/dies; otherwise move, detect floored chunk-coordinate transition, iterate old `loadedChunks` to unforce, clear, and force new chunk if ticket exists. No internal `loadedChunks.add` occurs, so bounded old-chunk cleanup cannot be inferred. |
| 1079–1496 | Java 266–323: motion-based angle wrap/interpolation, water condition `i=0..3` **four bubbles** (original offsets 1367–1448), burning check, then post-increment age/death at `age>=limit` without explosion. |
| `explode`, `func_70106_y`, NBT, ticket | Java 326–380: `.25f` smoking World explosion without side guard; ticket release on death; NBT writes only `power`, conditionally reads numeric key 2, no base NBT call. Server entity init requests ENTITY ticket and calls `chunkLoaderInit`; nonnull ticket binds and forces, but constructor-position timing, failure/restore and repeated release remain game/lifecycle questions. |
| Inherited `EntityWeaponBase.firstUpdate(int)` 0–81 | Original base `base.javap-c.txt`: save motion, scale by `num/3`, virtual bullet update at offset 59, restore motion at 64–78. CIWS Tile's firing sequence invokes **3/2/1**, so those are immediate real collision/effect updates, not visual-only offsets. No `finally` restoration on exception. This base method was not normalized. |

**READABLE versus COMPILED.** CFR 0.152 on the normalized class still emits a null damage-source temporary and `void l` bubble-loop variable; those Java branches are rejected despite decompiler exit 0. Java-mode Vineflower renders the stack merge and four bubbles coherently. Both Java decompilers put Kotlin-generated null checks before `super(world)` in constructors, which Java source cannot compile as written. The generated Java was **NOT COMPILED**, and no new Kotlin adaptation or production bullet was written. Any later Kotlin transplant must preserve the original pre-base null-check semantics to the extent Java/Kotlin construction permits, record that adaptation, and separately decide the original ungated effects, ticket hazards, save/sync, entity registration, and all ARCH-096 product gates. Readability alone does not admit implementation.

## Executable reproduction and verification

Run in `/Users/akiyama/IdeaProjects/ASM-Recovere`; all output paths below are new scratch, never archive edits:

```sh
S=/tmp/wp-m2-arch-097-a.Hk89VLYp
A=/Users/akiyama/IdeaProjects/ASM-Recovere
E=/Users/akiyama/IdeaProjects/Aegis-System-Mod/docs/reports/evidence/ciws-source-recovery097
J8=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin
ASM_CORE=/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.ow2.asm/asm/9.3/8e6300ef51c1d801a7ed62d07cd221aca3a90640/asm-9.3.jar
ASM_TREE=/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.ow2.asm/asm-tree/9.3/78d2ecd61318b5a58cd04fb237636c0e86b77d97/asm-tree-9.3.jar
FORGE=/Users/akiyama/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/forgeBin-1.7.10-10.13.4.1614-1.7.10.jar
MERGED=/Users/akiyama/.gradle/caches/minecraft/net/minecraft/minecraft_merged/1.7.10/minecraft_merged-1.7.10.jar
KOTLIN=/Users/akiyama/.gradle/caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib/1.7.0/a5f42c684ad9003160ef0d0f693ecf0ba7b13549/kotlin-stdlib-1.7.0.jar
SRG=/Users/akiyama/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/srgs/srg-mcp.srg
RT=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/jre/lib/rt.jar
mkdir -p "$S/cfr-original" "$S/cfr-normalized" "$S/vineflower-java"
unzip -p "$A/original/ASM.jar" com/gitlab/minecraft_defense_force/asm/weapon/ciwsBlock1B/bulletCIWS/EntityBulletCIWS.class > "$S/EntityBulletCIWS.original.class"
"$J8/javap" -p -c -v "$S/EntityBulletCIWS.original.class" > "$S/original.javap-v.txt"
"$J8/javap" -p -c "$S/EntityBulletCIWS.original.class" > "$S/original.javap-c.txt"
"$J8/javac" -d "$S" -cp "$ASM_CORE:$ASM_TREE" "$E/NormalizeBullet.java"
"$J8/java" -cp "$S:$ASM_CORE:$ASM_TREE" NormalizeBullet "$S/EntityBulletCIWS.original.class" "$S/EntityBulletCIWS.normalized.class" "$S/occurrences.tsv" "$S/original.javap-v.txt" "$SRG" "$A/original/ASM.jar" "$FORGE" "$MERGED" "$KOTLIN" "$RT"
cmp "$E/occurrences.tsv" "$S/occurrences.tsv"
"$J8/javap" -p -c -v "$S/EntityBulletCIWS.normalized.class" > "$S/normalized.javap-v.txt"
"$J8/javap" -p -c "$S/EntityBulletCIWS.normalized.class" > "$S/normalized.javap-c.txt"
"$J8/javap" -classpath "$A/original/ASM.jar" -p -c -v com.gitlab.minecraft_defense_force.asm.weapon.base.EntityWeaponBase > "$S/base.javap-v.txt"
"$J8/javap" -classpath "$A/original/ASM.jar" -p -c com.gitlab.minecraft_defense_force.asm.weapon.base.EntityWeaponBase > "$S/base.javap-c.txt"
"$J8/javap" -classpath "$A/original/ASM.jar" -p -c -v com.gitlab.minecraft_defense_force.asm.CallSite_ASM > "$S/handler.javap-v.txt"
"$J8/java" -jar "$A/tool/cfr.jar" "$S/EntityBulletCIWS.original.class" --outputdir "$S/cfr-original"
"$J8/java" -jar "$A/tool/cfr.jar" "$S/EntityBulletCIWS.normalized.class" --outputdir "$S/cfr-normalized"
/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin/java -jar "$A/tool/vineflower.jar" --no-kt-enable "$S/EntityBulletCIWS.normalized.class" "$S/vineflower-java"
```

The retained helper's SHA must equal the recorded hash before running, and `cmp` must confirm the fresh map matches the retained map. JDK8 extraction, `javap` original/normalized/base/handler, `javac`, normalizer and single-class CFR original/normalized all exited **0**. Existing Java 25 ran **only standalone Vineflower Java mode**, exit **0**; it did not build/run Kotlin or the Mod. The separate JDK8 ASM 9.8 BasicVerifier compile and both class analyses exited **0**. JDK8 `rg -c invokedynamic original.javap-c.txt` reports 64; normalized search has no match (expected search exit 1). Exact repeated output hashes above confirm byte-for-byte recovery, not a guessed equivalent.

Original class, normalized class, base and handler `javap` files and full generated Java are in scratch. Original `original.javap-c.txt` hash is `eaeae6886bc285228dab4384b1cb1d653bdaa93a8087a2de5a7f836b1ce319b7`; base `base.javap-v.txt` is `4072c38531cca534bd90dd85491353c2ba0d72ad2bb22ba09bd3c70cc3582091`. Source compilation, production Kotlin adaptation, Mod build/tests, original/game execution, Forge ticket lifecycle, failure-path linkage, native effects, dedicated server, and performance are **NOT RUN**. The primary alone owns proposed ADR/contract decisions and review/integration.
