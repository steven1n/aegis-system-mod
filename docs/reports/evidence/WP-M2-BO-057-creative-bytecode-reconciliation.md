# WP-M2-BO-057 — Original creative denominator bytecode reconciliation

**Status:** Evidence reconciliation complete; no production admission or ADR change. 2026-10-06.

## Finding

The BO-022 denominator is understated. The exact original JAR registers 36 Blocks and 19
standalone Item instances. Of those Blocks, 33 have the ASM creative tab and three do not. Of the
19 standalone Items, 17 have the ASM creative tab and two do not. The evidence-corrected original
catalog is therefore **50 logical entries** (33 Blocks + 17 Items), not 46. Cable supplies three
metadata stacks through its original `getSubBlocks`, so the corresponding original display list is
**52 stacks**. No original GUI was launched; “visible” below means statically confirmed membership
in the tab enumeration path, not observed screen rendering.

The four omitted creative entries are `Bullet_CIWS`, `Bullet_5inch`, `Bullet_127mm`, and
`LauncherItem`. Their constructors assign `ASMTabs`. The three registered-but-hidden Block controls
remain `anuyh3`, `FCS2-31Block`, and `HitBoxBlock`. The two registered debug Items,
`ItemDebugConnections` and `ItemDebugGetInfo`, have no ASM-tab assignment. The corrected original
denominator does not change ADR-007, the accepted current 29 logical entries / 31 stacks, or any
current identity/icon admission.

## Source authority and method

**CONFIRMED:** Primary archive input is
`ASM-Recovere/original/ASM.jar`, SHA-256
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8` (recomputed in this task).
Source comparison used `ASM-Recovere/decompile_clean/asm/ModAegisSystem.kt`, all named constructors
below, and `ASM-Recovere/reading_material/` notes where present. JDK 8 `javap -p -c` and `-p -v`
were used for registration callsites, constructors, inherited tab setters, and tab/subitem overrides.
The exact active Forge 1.7.10-10.13.4.1614 `ItemBlock` implementation was also inspected to settle
HitBox delegation. No build or game/runtime observation was performed.

Registration-count terminology matters: the source contains **36 `registerBlock` calls** and
**23 `registerItem` callsites**. Four of the latter register `ItemBlock` forms for LSD, SPY-1D V5,
SPY-1D V6, and HitBox. The 19-count used here means the 19 standalone Item objects directly
registered after construction; Cable's custom ItemBlock is supplied to `registerBlock` and is not
part of that 19. This keeps block catalog rows separate from their item representations.

## Registered Block manifest

The following is the exact `preInit` order from `ModAegisSystem.kt:294-333` and the matching JAR
method. `ASM tab` means the Block instance receives `ASMTabs` directly or through its concrete
registered subclass's original base constructor. Hidden controls are registered but do not enter
the custom tab through the normal Block/ItemBlock enumeration path.

| # | Registry name | Original Block class | ASM tab |
|---:|---|---|:---:|
| 1 | `CableBlock` | `BlockCable` | Yes; 3 metadata subitems |
| 2 | `anuyh3` | `BLockANUYH3` | No — hidden control |
| 3 | `Clearboard` | `BlockClearBoard` | Yes |
| 4 | `Electric` | `BlockElectric` | Yes |
| 5 | `Control` | `BlockUYQ21` | Yes |
| 6 | `UYK-43` | `BlockUYK43` | Yes |
| 7 | `UYK-44` | `BlockUYK44` | Yes |
| 8 | `BMDLBlock` | `BlockBMDL` | Yes |
| 9 | `BMDRBlock` | `BlockBMDR` | Yes |
| 10 | `FCS2Block` | `BlockFCS2` | Yes |
| 11 | `FCS2-31Block` | `BlockFCS2_31` | No — hidden control |
| 12 | `NOLQ2` | `BlockNOLQ2` | Yes |
| 13 | `NoraBlock` | `BlockNORA` | Yes |
| 14 | `NORQ` | `BlockNORQ1` | Yes |
| 15 | `ORQ1` | `BlockORQ1` | Yes |
| 16 | `SPG62Block` | `BlockSPG62` | Yes |
| 17 | `SPQ9Block` | `BlockSPQ9` | Yes |
| 18 | `STRBlock` | `BlockSTR` | Yes |
| 19 | `TACAN` | `BlockTACAN` | Yes |
| 20 | `USC-42` | `BlockUSC42` | Yes |
| 21 | `OPS20` | `BlockOPS20` | Yes |
| 22 | `OPS24B` | `BlockOPS24B` | Yes |
| 23 | `OPS28Block` | `BlockOPS28` | Yes |
| 24 | `SPS49Block` | `BlockSPS49` | Yes |
| 25 | `RadarGuiBlock` | `BlockLSD` | Yes; `ItemBigBlock` delegates to Block |
| 26 | `SPY1D_V6` | `BlockSPY1DV6` | Yes; `ItemBigBlock` delegates to Block |
| 27 | `SPY1D_V5` | `BlockSPY1DV5` | Yes; `ItemBigBlock` delegates to Block |
| 28 | `CIWS_Block1B` | `BlockCIWSBlock1B` | Yes |
| 29 | `CHLauncher` | `BlockCHLauncher` | Yes |
| 30 | `HMLauncher` | `BlockHMLauncher` | Yes |
| 31 | `OtoM127mm` | `BlockOtoM127mm` | Yes |
| 32 | `Mk455inchGunMod2` | `BlockMk455inchGunMod2` | Yes; inherited from `BlockMk455inchGunBase` |
| 33 | `Mk455inchGunMod4` | `BlockMk455inchGunMod4` | Yes; inherited from `BlockMk455inchGunBase` |
| 34 | `Mk158VLSBlock` | `BlockMk158VLS` | Yes; inherited from `BlockVLS` |
| 35 | `Mk159VLSBlock` | `BlockMk159VLS` | Yes; inherited from `BlockVLS` |
| 36 | `HitBoxBlock` | `BlockHitBox` | No — hidden control |

**CONFIRMED:** `BLockANUYH3` and `BlockFCS2_31` constructor paths have no call to
`Block.setCreativeTab`; their singleton initialization only constructs/registers the instances.
`BlockHitBox` likewise has no tab assignment. Its registered `ItemBlockHitBox` does not set a tab;
the Forge 1.7.10 `ItemBlock.getCreativeTab()` returns the wrapped Block's tab, and its
`getSubItems()` delegates to that Block's `getSubBlocks()`. Thus HitBox does not gain tab membership
through the wrapper. `ItemBigBlock` also inherits those methods unchanged, so the LSD and two SPY-1D
wrappers follow their Blocks' tab/subitem behavior. HitBox's false-returning placement overrides
further identify it as support/control infrastructure, but are not needed to establish tab exclusion.

## Standalone Item manifest

These 19 standalone Item objects are directly registered in `ModAegisSystem.preInit`. The first 13
inherit the ASM-tab assignment from `MissileItem.<init>`; `MissileCanisterItem` delegates to that
constructor. The four additional tab-assigned entries are the three ammunition Items and
`LauncherItem`.

| # | Registry name | Original class | Tab evidence |
|---:|---|---|---|
| 1 | `Item_SM-2` | `MissileSM2Item` | Yes — `MissileItem` base |
| 2 | `Used_Mk.13_canister` | `MissileCanister13Item` | Yes — canister → `MissileItem` base |
| 3 | `Item_TcTM` | `MissileTcTMItem` | Yes — `MissileItem` base |
| 4 | `Used_Mk.14_canister` | `MissileCanister14Item` | Yes — canister → `MissileItem` base |
| 5 | `Item_ASR` | `MissileVLAItem` | Yes — `MissileItem` base |
| 6 | `Used_Mk.15_canister` | `MissileCanister15Item` | Yes — canister → `MissileItem` base |
| 7 | `Item_ESSM` | `MissileESSMItem` | Yes — `MissileItem` base |
| 8 | `Used_Mk.25_canister` | `MissileCanister25Item` | Yes — canister → `MissileItem` base |
| 9 | `Item_SRBOC` | `MissileSRBOCItem` | Yes — `MissileItem` base |
| 10 | `Used_Mk.214_canister` | `MissileCanister214Item` | Yes — canister → `MissileItem` base |
| 11 | `Item_SM3` | `MissileSM3Item` | Yes — `MissileItem` base |
| 12 | `Used_Mk.21_canister` | `MissileCanister21Item` | Yes — canister → `MissileItem` base |
| 13 | `Item_SM2_Block4` | `MissileSM2Block4Item` | Yes — `MissileItem` base |
| 14 | `LauncherItem` | `LauncherItem` | Yes — constructor calls `Item.setCreativeTab(ASMTabs)` |
| 15 | `Bullet_CIWS` | `ItemBulletCIWS` | Yes — constructor calls `Item.setCreativeTab(ASMTabs)` |
| 16 | `Bullet_5inch` | `ItemBullet5inch` | Yes — constructor calls `Item.setCreativeTab(ASMTabs)` |
| 17 | `Bullet_127mm` | `ItemBullet127mm` | Yes — constructor calls `Item.setCreativeTab(ASMTabs)` |
| 18 | `ItemDebugConnections` | `ItemDebugConnections.INSTANCE` | No — constructor only calls `Item.<init>`; static init sets name |
| 19 | `ItemDebugGetInfo` | `ItemDebugGetInfo.INSTANCE` | No — constructor only calls `Item.<init>`; static init sets name/registry |

The bullet constructor instructions are directly visible in JAR bytecode: each calls
`Item.setCreativeTab(ASMTabs)` at offsets 20–29. `ItemBulletCIWS` then sets max stack 31; the 127 mm
and 5-inch Items set 22 and 20 respectively. Those max-stack values do not change the one-stack
creative subitem result. `LauncherItem` calls the same setter at offsets 6–15 before its unlocalized
name assignment. The two debug singleton classes have no such call in their constructors or static
initializers. JAR `ModAegisSystem.preInit` performs Block registration across offsets 165–798,
constructs the standalone item objects across 799–991, and performs direct Item registration across
1009–1398. Those bytecode callsites match the clean-source lists.

## Enumeration, inheritance, and filters

- `MissileItem.<init>(MissileType)` calls `Item.setCreativeTab(ASMTabs)` at offsets 16–26 and sets
  stack size 1 at offsets 27–32. `MissileCanisterItem.<init>` delegates to it (offsets 6–10), then
  sets the shared canister icon (12–18). The 13 registered concrete constructors all chain through
  one of these paths.
- `ASMCreativeTab` only supplies `getTabIconItem` and the label. Its JAR class has no constructor or
  override for item enumeration. The creative tab does not apply a custom exclusion predicate.
- Search of clean source found one `getSubBlocks` override: `BlockCable.func_149666_a`, which adds
  metadata 0, 1, and 2. No `Item.getSubItems` override or creative-inventory event filter was found.
  JAR method listings for `ASMCreativeTab` and the 19 standalone Item classes likewise contain no
  such override. The 36 registered Block classes were bytecode-scanned for tab setter calls;
  the four concrete gun/VLS classes with no direct call inherit the setter from
  `BlockMk455inchGunBase` or `BlockVLS`.
- Four Block entries have explicit ItemBlock registration calls (LSD, SPY-1D V6, SPY-1D V5,
  HitBox); Cable registers its custom ItemBlock through the `registerBlock` overload. Forge
  `ItemBlock.getCreativeTab()` delegates to the Block, so the three visible wrappers follow the
  Block's tab, while HitBox remains out. `ItemBigBlock` adds no tab or item-list override.
  `getSubItems()` delegates to Block `getSubBlocks()`.
- `ModAegisSystem.preInit` constructs/registers these objects; no later source/JAR creative-tab
  reassignment or custom tab filtering callsite was found. This establishes static membership only.

Therefore:

| Bucket | Logical entries | Display stacks |
|---|---:|---:|
| Creative Blocks with ASM tab | 33 | 35 (Cable's three metadata stacks instead of one) |
| Standalone Items with ASM tab | 17 | 17 |
| **Corrected original creative catalog** | **50** | **52** |
| Registered non-creative Block controls | 3 | 0 |
| Registered non-creative standalone debug Items | 2 | 0 |

## BO-022 and ADR-007 conflict

BO-022 says the six registered `LauncherItem`, bullet, and debug Items are outside the creative
inventory. The bytecode confirms that four of those six (Launcher plus three bullet/ammunition
Items) set `ASMTabs`; only the two debug Items lack the assignment. BO-022's 46-entry premise is
therefore short by four logical entries (and four display stacks). ADR-007 repeats the 46-entry
premise in its Context and Alternatives while separately excluding Launcher/bullet/debug controls.
This report flags that denominator conflict; accepted ADR-007 scope remains its eleven Item and six
prop identities, with no automatic admission of ammo/debug controls and no change to the accepted
current 29-entry/31-stack result.

The `ESSM` and `SRBOC` missing-icon exclusions, other asset uncertainties, and later business
runtime gates are unaffected. Original creative membership is not evidence that an entry is safe or
authorized for the current `asm` registry.

## Evidence labels, unresolved points, and provenance gaps

- **CONFIRMED:** JAR registration methods, constructors/static initializers, superclass calls,
  tab assignment callsites, `ASMCreativeTab` methods, Cable subitem variants, exact Forge ItemBlock
  tab/subitem delegation, and corrected static count.
- **NOT OBSERVED:** original Minecraft client startup, ASM tab screen rendering, item icon rendering,
  or in-game search/tab results. The static field and enumeration paths do not prove a successful
  original client session.
- **UNCERTAIN:** none for the static 50-entry membership result. This report does not establish
  whether each visible entry was intended as ordinary player-facing content, test content, or
  developer ammunition; intent is separate from creative membership.

Primary source files: `ASM-Recovere/decompile_clean/asm/ModAegisSystem.kt`,
`asm/missile/item/MissileItem.kt`, `asm/weapon/ciwsBlock1B/bulletCIWS/ItemBulletCIWS.kt`,
`asm/weapon/otoM127mm/bullet127/ItemBullet127mm.kt`,
`asm/weapon/mk455inchGun/bullet5inch/ItemBullet5inch.kt`, `asm/LauncherItem.kt`,
`asm/debug/ItemDebugConnections.kt`, `asm/debug/ItemDebugGetInfo.kt`,
`asm/block/cable/BlockCable.kt`, `asm/block/hitBox/BlockHitBox.kt`, and
`asm/block/hitBox/ItemBlockHitBox.kt`, and `asm/block/hitBox/ItemBigBlock.kt`. Supporting
tab/constructor notes are present for the original
classes listed in those paths except where BO-022/ARCH-056 already note source/note gaps; this report
relies on the exact JAR where source interpretation was insufficient.

## Verification record

Commands run (all exited 0 unless noted):

```text
/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin/javap -classpath /Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.ModAegisSystem
/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin/javap -classpath /Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.ASMCreativeTab com.gitlab.minecraft_defense_force.asm.missile.item.MissileItem com.gitlab.minecraft_defense_force.asm.missile.item.MissileCanisterItem com.gitlab.minecraft_defense_force.asm.weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS com.gitlab.minecraft_defense_force.asm.weapon.otoM127mm.bullet127.ItemBullet127mm com.gitlab.minecraft_defense_force.asm.weapon.mk455inchGun.bullet5inch.ItemBullet5inch com.gitlab.minecraft_defense_force.asm.LauncherItem com.gitlab.minecraft_defense_force.asm.debug.ItemDebugConnections com.gitlab.minecraft_defense_force.asm.debug.ItemDebugGetInfo com.gitlab.minecraft_defense_force.asm.block.hitBox.BlockHitBox com.gitlab.minecraft_defense_force.asm.block.hitBox.ItemBlockHitBox
/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin/javap -classpath /Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar -p -v com.gitlab.minecraft_defense_force.asm.ModAegisSystem com.gitlab.minecraft_defense_force.asm.ASMCreativeTab com.gitlab.minecraft_defense_force.asm.missile.item.MissileItem com.gitlab.minecraft_defense_force.asm.weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS com.gitlab.minecraft_defense_force.asm.weapon.otoM127mm.bullet127.ItemBullet127mm com.gitlab.minecraft_defense_force.asm.weapon.mk455inchGun.bullet5inch.ItemBullet5inch com.gitlab.minecraft_defense_force.asm.LauncherItem com.gitlab.minecraft_defense_force.asm.debug.ItemDebugConnections com.gitlab.minecraft_defense_force.asm.debug.ItemDebugGetInfo com.gitlab.minecraft_defense_force.asm.block.hitBox.BlockHitBox com.gitlab.minecraft_defense_force.asm.block.hitBox.ItemBlockHitBox com.gitlab.minecraft_defense_force.asm.block.hitBox.ItemBigBlock
/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin/javap -classpath /Users/akiyama/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/forgeBin-1.7.10-10.13.4.1614-1.7.10.jar -p -c net.minecraft.item.ItemBlock
Azul JDK8 javap -p -c for each of the 36 Block class names in the manifest table, plus `com.gitlab.minecraft_defense_force.asm.weapon.mk455inchGun.BlockMk455inchGunBase` and `com.gitlab.minecraft_defense_force.asm.weapon.vls.BlockVLS` (all class queries exited 0)
Azul JDK8 javap -p -c for each of the 13 missile/canister concrete class names in the Item manifest table (all class queries exited 0)
rg -c 'GameRegistry\.registerBlock' /Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/ModAegisSystem.kt  # 36
rg -c 'GameRegistry\.registerItem' /Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/ModAegisSystem.kt  # 23 total callsites incl. four ItemBlock registrations
rg -n 'CreativeTabs|CreativeInventory|ItemTooltipEvent|func_77637_a|func_149647_a|setCreativeTab|creativeTab|func_149666_a|func_150895_a' /Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm /Users/akiyama/IdeaProjects/ASM-Recovere/reading_material
shasum -a 256 /Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar  # 66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8
rg -n '[[:blank:]]+$' /Users/akiyama/IdeaProjects/Aegis-System-Mod/docs/reports/evidence/WP-M2-BO-057-creative-bytecode-reconciliation.md  # exit 1: no trailing whitespace matches
```

The source registration count check returned 36 Blocks and 23 Item registration callsites; the
latter comprises 19 standalone Items plus four ItemBlock wrappers called through `registerItem`.
The manifest class scan found direct ASM-tab calls on 29 of the 36 Block classes; the four
concrete gun/VLS subclasses inherit those calls from the two named bases, and the remaining three
classes are the confirmed hidden controls. The 13 missile/canister constructors all chain into
`MissileItem` directly or through `MissileCanisterItem`.
The active repository had pre-existing unrelated changes in `docs/tasks/ACTIVE.md`, resources, and
an untracked ARCH-056 report. They were preserved. No archive file, code, test, resource, shared
ledger, accepted ADR, or Git ref was changed. No build, test, game launch, EULA action, commit,
merge, or push was performed.
