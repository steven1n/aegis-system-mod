# WP-M2-ARCH-059 — Source-complete original ammunition catalog proposal

## Initial disposition — BLOCKED USER, 2026-10-06

Proposed ADR010 only. USER accepted NORA handoff and requested continuation; this authorizes source
investigation/preparation, not undisclosed new permanent Item names. No production writer starts
before named acceptance. Follow catalog-first with3 original plain ammo Items; complete CIWS stays
gated by ARCH056/058. BO057 original total50/52 is confirmed evidence; current29/31 acceptance is
unchanged, historical46 target was short by4 entries. Accepted ADR007 scopes are not silently widened.

## Deliberate source recovery / study (CONFIRMED static evidence)

Archive clean source for all3 Item classes declares only Item inheritance and omits initializer
body. Primary independently JDK8 javap-p-c'ed original constructors and method listings and used
existing CFR0.152 on exact originalASM.jar for just3 classes. Unlike the malformed projectile,
these ctor outputs contain exactly4 coherent setter calls, no unresolved CallSite or control flow.
No direct original Item-use/crafting/loading/firing/NBT method exists in these subclasses.

| Original owner/method | Exact4-call bytecode fields and recovered source | Current necessary glue |
|---|---|---|
| ciwsBlock1B/bulletCIWS/ItemBulletCIWS.<init> | ItemBulletCIWS, AegisSystemMod:bullet_ciws, ASMTabs, max31 | current mil.usn.asm package, MCP setters, asm namespace |
| mk455inchGun/bullet5inch/ItemBullet5inch.<init> | Item_Bullet_5inch, AegisSystemMod:bullet_127mm, ASMTabs, max20 | same; shared127mm icon retained |
| otoM127mm/bullet127/ItemBullet127mm.<init> | Item_Bullet_127, AegisSystemMod:bullet_127mm, ASMTabs, max22 | same; no fabricated weapon behavior |

All constructors: parent Item invocation0-1; unlocalized5-11, texture12-18, ASMTabs19-29,
maxstack30-36, return37. BO057 originals/registers3names and proves no custom enumeration/filter;
primary separately read ModAegisSystem registration block. Forge mappings: func_77655_b→
setUnlocalizedName, func_111206_d→setTextureName, func_77637_a→setCreativeTab,
func_77625_d→setMaxStackSize; exact srg-mcp.srg rows19957/20018/19305/17294 checked directly.

Recovery output `/tmp/aegis-ammo-source.KxGsv0/` mirrors original package tree. SHA256 of raw
ItemBulletCIWS.java8e427da70b970a89384583420a343399d5b2ce1764e24ade2b53131c9888c950;
ItemBullet5inch.java2dace94d408f674d430d903f3465b689ef33715f997c5ad348f2240ce5def27e;
ItemBullet127mm.java8a36663a9010e1d5d2bb40ff9b3aa33fda753036a2b11e264cba8128320ddeef.
Tool SHA256f686e8f3ded377d7bc87d216a90e9e9512df4156e75b06c655a16648ae8765b2; originalJAR
hash as ADR010/BO057. Tool process success is not production compile or Item game acceptance.

Primary cmp current asm/textures/items/bullet_ciws.png and bullet_127mm.png against original
aegissystemmod entries both exit0. Original LauncherItem.<init> bytecode0-29 assigns ASM tab/name
only, no texture; its class also declares real use/rightclick/NBT/fire-request paths. It must not
be treated as a fourth plain no-op Item. Missing-icon/launch protocol investigation separate.

## Exact source/test ownership (admitted only by acceptance addendum below)

Only these6 paths recommended after named acceptance; primary freezes dispatch then:

- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/bulletCIWS/ItemBulletCIWS.kt
- src/main/kotlin/mil/usn/asm/weapon/mk455inchGun/bullet5inch/ItemBullet5inch.kt
- src/main/kotlin/mil/usn/asm/weapon/otoM127mm/bullet127/ItemBullet127mm.kt
- src/main/kotlin/mil/usn/asm/registry/RegistryItem.kt (new separate internal3Item manifest/register
  loop only; old11 typed MissileItem record/list/signatures/order remain unchanged)
- src/test/kotlin/mil/usn/asm/registry/OriginalAmmoCatalogTest.kt (new)
- src/test/kotlin/mil/usn/asm/registry/CreativeCatalogItemTest.kt (old11 invariants preserved,
  coexistence/unique names assertions only; no test weakened to hide extra registration)

No Aegis preInit call-site/source lifecycle change needed: existing RegistryItem.registerAll owns
all admitted Item registration. No enum or fake MissileItemKind for ammo; no constructor/provider
API change beyond new internal Item list; later guns use original concrete classes/identity.
All other code/tests/resources/archive/Packet/NBT/Block/Tile/entity/GUI/crafting/source fixes excluded.

## Verification / handoff after acceptance

Separate implementation and independent QA worktrees; frozen source commit then distinct report.
JDK8 focused `./gradlew test --tests '*OriginalAmmoCatalogTest' --tests '*CreativeCatalogItemTest' --tests '*RegistryBlockTest' --tests '*MaterialProvenanceTest' --tests '*ModelLoaderTest' --no-daemon`
then `./gradlew clean test assemble --no-daemon`. XML/totals/exits/tasks/finalhash/exact6-file diff,
original4-call constructor/JAR/asset/common-side checks, old11Item identifiers/inert behavior,
unchanged current19Block/17TESR/port/packet/security/NBT/model regressions. Source/frame counts
versus current creative observed count kept distinct; manual3Item visibility/flat icons/31-20-22
limits/no new use/stack save-rejoin/F3T, no weapons/Launcher/debug exposure. Prior244-test baseline
is inherited, not new package QA. Current phase build/tests/client/server/runtime NOT RUN.

## Verification record / user choice

Primary read active rules/specs/ADRs, BO057/ARCH056/058, originals/current registry/tests/PNG assets.
JDK8 `java -jar tool/cfr.jar original/ASM.jar --jarfilter 'ItemBullet(CIWS|127mm|5inch)$' --outputdir
/tmp/aegis-ammo-source.KxGsv0 --silent true` exited0, outputs3 classes only. javap/texturecmp/hash
checks exited0; no archive cfr_rescue overwrite workflow executed. Docs diffcheck only writes.
No production/resource/archive changes, game/EULA/remote push. Ask USER to accept ADR010 count
correction and exact3-Item additive catalog slice; full CIWS safety/sync/audio/ticket choices remain
separate major architecture gates. No new fake ammo-loading or gun capability is implied.

## Named acceptance / frozen implementation boundary — 2026-10-06

USER `接受` after ADR010 handoff accepts exact new3Item names/constructors/tab/icons/maxstacks
and source-corrected50/52 target. ARCH059 COMPLETE; only ENG060 followed by independent QA061
admitted. Exact6 paths above are now frozen; source agent owns them in an independent clean
worktree, primary alone docs/integration. Root ownership/rules unchanged, no weapon/packet/NBT/
resource/lifecycle/publicAPI/enum expansion. Original clean3class + active recovered method study
and named rawCFR files are implementation inputs; if tempfiles missing, regenerate only exact3
classes with existing tool/newtempdir, never archive overwrite. Decode/header warnings do not
authorize speculative constructor behavior. QA must check compiled original4-call outcomes and
plain Item behavior plus old11typed manifest. Accepted29/50/31 stacks; candidate32/50/34 after
implementation, no game acceptance from approval. No game/EULA or remote push authorized.
