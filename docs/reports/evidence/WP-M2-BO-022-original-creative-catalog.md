# WP-M2-BO-022 — Original creative-tab catalog and current migration comparison

## Finding

The clean original registration contains 36 block registrations and 19 item
registrations.  The original creative tab contains 33 concrete block instances
and 13 missile/canister items: **46 catalog entries**.  The current rewrite
registers 9 visible block entries, one hidden `HitBoxBlock` control entry, and
16 additional Tile registrations.  It has no current missile-item registry or
concrete missile entity registry.

The current visible catalog is therefore not a migrated copy of the original
catalog.  It is a smaller, coherent subset: `Cable`, `UYK-43`, `UYK-44`,
`OPS20`, `OPS24B`, `OPS28Block`, `SPS49Block`, `SPY1D_V5`, and `SPY1D_V6`.
Original models, textures, class names, or enum values are recorded below as
evidence only; none is treated as proof of current runtime availability.

This report is an evidence inventory, not a recommendation to expose or hide
an entry.  It does not authorize new registry names, NBT/packet formats,
detached display shells, or changes to topology semantics.

## Method and state labels

The current comparison checks, separately, block/item registration, Tile
registration, client renderer/model registration, and observable business
state in the current rewrite.  The archive comparison checks original creative
tab calls, original registration, Tile/renderer wiring, and the original item
or entity evidence.  Archive evidence is historical and does not supersede
current ADRs or current product decisions.

State labels in the catalog mean:

* `CURRENT_VISIBLE`: currently registered and placed in the current creative
  tab path, with a current Block/Tile and client presentation path.
* `CURRENT_HIDDEN`: registered current control/support entry, deliberately not
  counted as a creative catalog item by the current source.
* `CURRENT_UNREGISTERED_STUB`: a current Tile or generic weapon abstraction is
  present, but there is no current catalog Block/item registration for the
  original entry and no complete current presentation/business path.
* `ARCHIVE_ONLY_COMPLETE`: the archive shows a complete original item or
  block/Tile/renderer/registration vertical slice at the evidence layer, but
  no current migrated catalog path was found.
* `ARCHIVE_ONLY_PARTIAL`: the archive shows a creative item/type/resource
  definition, but the original runtime evidence is incomplete (normally no
  corresponding entity registration/renderer).

“Complete” in the two archive labels means complete or incomplete at the
original evidence layer listed in this report.  It does not mean implemented
in the current rewrite or that every original gameplay behavior has been
verified.

## Evidence key

| Key | Exact evidence |
| --- | --- |
| A1 | Archive registration: `ASM-Recovere/decompile_clean/asm/ModAegisSystem.kt:294-333` (36 `GameRegistry.registerBlock` calls), `:334-367` (19 `GameRegistry.registerItem` calls), `:373-382` (entity registration), and `:383-434` (Tile registration). |
| A2 | Archive creative-tab calls: each concrete source returned by `rg -l 'func_149647_a\\(' ASM-Recovere/decompile_clean/asm`; the calls are in the block constructors. `BlockFCS2_31.kt` has no such call. `BlockMk455inchGunBase.kt` and `BlockVLS.kt` are abstract bases whose creative call is inherited by their two concrete registered subclasses each. |
| A3 | Archive missile item base: `ASM-Recovere/decompile_clean/asm/missile/item/MissileItem.kt:8-19` calls `func_77637_a(ModAegisSystem.ASMTabs)` and sets stack size 1; `MissileCanisterItem.kt:6-11` sets `aegissystemmod:used_canister`. Concrete item/type mapping is in `ASM-Recovere/decompile_clean/asm/enums/MissileType.kt:167-172`. |
| A4 | Archive client Block/Tile presentation: `ASM-Recovere/decompile_clean/asm/ASMClientProxy.kt:151-174` defines the bind/load helper; `:177-213` binds the original device and weapon Tile renderers; `:214-218` begins entity renderer registration. |
| A5 | Current block manifest: `src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:65-94` lists 9 primary blocks, `HitBoxBlock`, and 16 additional Tiles; `:96-110` registers them and registers Cable as `Cable`. |
| A6 | Current creative tab: `src/main/kotlin/mil/usn/asm/AegisSystemMod.kt:41-42` creates the single tab; `src/main/kotlin/mil/usn/asm/ASMCreativeTab.kt:10-15` supplies the UYK-43 icon. Current visible Block classes call `setCreativeTab` in their constructors; `BlockHitBox` does not. |
| A7 | Current client presentation: `src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt:34-62` registers the Cable block handler and binds/loads only UYK-43, UYK-44, OPS20, OPS24B, OPS28, SPS49, SPY-1D V5, and SPY-1D V6. |
| A8 | Current missile/runtime boundary: `src/main/kotlin/mil/usn/asm/weapon/MissileId.kt:3`, `src/main/kotlin/mil/usn/asm/missile/entity/EntityMissile.kt:1-17`, `src/main/kotlin/mil/usn/asm/weapon/TileAutoWeapon.kt:4-13`, `src/main/kotlin/mil/usn/asm/weapon/TileNavalGun.kt:4-10`, `src/main/kotlin/mil/usn/asm/weapon/vls/TileVLS.kt:4`, and `src/main/kotlin/mil/usn/asm/weapon/mk141HMLauncher/TileHMLauncher.kt:4-10`. These are identifiers/generic or placeholder Tiles, not a current concrete missile-item/entity catalog. |
| A9 | Archive original entity evidence: `ASM-Recovere/decompile_clean/asm/ModAegisSystem.kt:373-382` registers `EntitySM2`, `EntitySRBOC`, and `EntityTcTM`; no VLA, ESSM, SM3, or SM2 Block 4 entity is registered. Entity renderers are registered in `ASMClientProxy.kt:214-218` and the corresponding `Render*.kt` files. |
| A10 | Archive item resources: `ASM-Recovere/unpacked/assets/aegissystemmod/textures/items/` contains `sm2.png`, `tctm.png`, `sm3.png`, `vla.png`, `sm2_block4.png`, `used_canister.png`, `bullet_ciws.png`, and `bullet_127mm.png`; no `essm.png` or `srboc.png` was found. |
| C1 | Current model/resource inventory is not runtime evidence: current resource files include many original device/weapon models and item textures, while current `ASMClientProxy` binds only the eight migrated device renderers plus Cable (A7). |
| C2 | Current placement/Tile/business evidence for the migrated path: `src/main/kotlin/mil/usn/asm/machineI/uyk43/BlockUYK43.kt:19-69` shows Block, creative assignment, placement metadata, activation, collision/selection, and Tile creation; `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43.kt:17-79` shows mode synchronization, packet calls, and NBT mode persistence; `src/main/kotlin/mil/usn/asm/radar/TileSurfaceRadarBase.kt:18-85` shows cable ports, power/tick behavior, packet synchronization, and NBT hooks for the current surface-radar family. |
| C3 | Current Cable placement/presentation evidence: `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:25-100` shows creative assignment, Tile creation, dynamic collision/selection/ray trace, and placement update; `src/main/kotlin/mil/usn/asm/cable/client/CableWorldRenderer.kt:48-87` derives world geometry from topology and handles inventory rendering. |

## Complete original creative catalog

The “original creative evidence” column gives the original display name and
source class.  “Original runtime evidence” records the concrete registration
and the relevant Tile/entity/renderer evidence.  Current status is based on
the current rewrite, not on archive availability.

| # | Original creative entry (display name; class) | Original runtime evidence | Current corresponding path | Current state | Evidence |
| ---: | --- | --- | --- | --- | --- |
| 1 | Cable; `BlockCable` | `CableBlock` + `ItemBlockCable`; `TileCable`; `RenderCable`/block handler | `BlockCable` + `ItemBlockCable`, registered as `Cable`; `TileCable`; `CableWorldRenderer` | `CURRENT_VISIBLE` | A1, A4, A5, A7 |
| 2 | ClearBoard; `BlockClearBoard` | `Clearboard`; `TileClearBoard`; `ClearBoardRenderer` | No current Block, Tile, or renderer | `ARCHIVE_ONLY_COMPLETE` | A1, A2, A4 |
| 3 | electric; `BlockElectric` | `Electric`; `TileElectric`; `ElectricRenderer` | No current Block, Tile, or renderer | `ARCHIVE_ONLY_COMPLETE` | A1, A2, A4 |
| 4 | UYQ21 / fire; `BlockUYQ21` | `Control`; `Tile_Fire`/`TileUYQ21`; `UYQ21Renderer` | No current UYQ21 Block/Tile/renderer; current UYK modes are not this catalog entry | `ARCHIVE_ONLY_COMPLETE` | A1, A2, A4, A8 |
| 5 | UYK-43; `BlockUYK43` | `UYK-43`; `TileUYK43`; `UYK43Renderer` | `UYK-43`; `TileUYK43`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 6 | UYK-44; `BlockUYK44` | `UYK-44`; `TileSimpleUYK44`; `UYK44Renderer` | `UYK-44`; `TileSimpleUYK44`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 7 | BMD_L; `BlockBMDL` | `BMDLBlock`; `TileBMDL`; `BMDLRenderer` | `TileUYK43_BMD` is an auxiliary current mode only; no `BlockBMDL`, item, or BMDL renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A5, A8 |
| 8 | BMD_R; `BlockBMDR` | `BMDRBlock`; `TileBMDR`; `BMDRRenderer` | No current `BlockBMDR`/item; no current BMDR Tile or renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 9 | FCS-2; `BlockFCS2` | `FCS2Block`; `TileFCS2`; `FCS2Renderer` | current `TileFCS2` only; no current Block/item/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 10 | NOLQ-2,ECM; `BlockNOLQ2` | `NOLQ2`; `TileNOLQ2`; `NOLQ2Renderer` | No current Block/item/Tile/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4 |
| 11 | Nora-1; `BlockNORA` | `NoraBlock`; `Tile_Nora`; `NORARenderer` | current `TileNORA` only; no current Block/item/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 12 | NORQ-1; `BlockNORQ1` | `NORQ`; `TileNORQ1`; `NORQ1Renderer` | No current Block/item/Tile/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4 |
| 13 | ORQ1; `BlockORQ1` | `ORQ1`; `TileORQ1`; `ORQ1Renderer` | No current Block/item/Tile/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4 |
| 14 | SPG-62; `BlockSPG62` | `SPG62Block`; `TileSPG62`; `SPG62Renderer` | No current Block/item/Tile/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4 |
| 15 | SPQ-9; `BlockSPQ9` | `SPQ9Block`; `TileSPQ9`; `SPQ9Renderer` | current `TileSPQ9` only; no current Block/item/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 16 | STR-antenna; `BlockSTR` | `STRBlock`; `TileSTR`; `STRRenderer` | No current Block/item/Tile/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4 |
| 17 | TACAN; `BlockTACAN` | `TACAN`; `TileTACAN`; `TACANRenderer` | No current Block/item/Tile/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4 |
| 18 | USC-42; `BlockUSC42` | `USC-42`; `TileUSC42`; `USC42Renderer` | current `TileUSC42` only; no current Block/item/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 19 | RadarGui; `BlockLSD` | `RadarGuiBlock` + explicit `ItemBigBlock`; `TileRadarGui`; `LSDRenderer`; recording controller evidence in `TileLSD` | current `TileLSD` exists, but no current Block/item/renderer or current catalog entry | `ARCHIVE_ONLY_COMPLETE` | A1, A2, A4, A8 |
| 20 | OPS20; `BlockOPS20` | `OPS20`; `TileOPS20`; `OPS20Renderer` | `OPS20`; `TileOPS20`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 21 | OPS24B; `BlockOPS24B` | `OPS24B`; `TileOPS24B`; `OPS24BRenderer` | `OPS24B`; `TileOPS24b`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 22 | OPS28; `BlockOPS28` | `OPS28Block`; `TileOPS28`; `OPS28Renderer` | `OPS28Block`; `TileOPS28`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 23 | SPS49; `BlockSPS49` | `SPS49Block`; `TileSPS49`; `SPS49Renderer` | `SPS49Block`; `TileSPS49`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 24 | SPY-1D(V)5; `BlockSPY1DV5` | `SPY1D_V5` + explicit `ItemBigBlock`; `Tile_SYP1D_V5`; `SPY1DV5Renderer` | `SPY1D_V5` + `ItemBigBlock`; `Tile_SYP1D_V5`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 25 | SPY-1D(V)6; `BlockSPY1DV6` | `SPY1D_V6` + explicit `ItemBigBlock`; `Tile_SYP1D_V6`; `SPY1DV6Renderer` | `SPY1D_V6` + `ItemBigBlock`; `Tile_SYP1D_V6`; current renderer/model binding | `CURRENT_VISIBLE` | A1, A2, A5, A6, A7 |
| 26 | CIWSBlock1B; `BlockCIWSBlock1B` | `CIWS_Block1B`; `TileCIWSBlock1B`; `CIWSBlock1BRenderer`; `EntityBulletCIWS` and `Bullet_CIWS` | current `TileUYK44CIWS` is an auxiliary UYK-44 mode and `EntityBulletCIWS` exists, but no current CIWS Block/item/renderer/catalog entry | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A5, A8 |
| 27 | Mk.137 ChaffLauncher; `BlockCHLauncher` | `CHLauncher`; `TileCHLauncher`; `CHLauncherRenderer`; `EntitySRBOC`/`Item_SRBOC` evidence | No current CH Block/Tile/renderer/item; only archive SRBOC entity/item evidence remains | `ARCHIVE_ONLY_COMPLETE` | A1, A2, A4, A9 |
| 28 | Mk.141; `BlockHMLauncher` | `HMLauncher`; `TileHMLauncher`; `HMLauncherRenderer` | current generic `TileHMLauncher` only; no current Block/item/renderer | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 29 | OtoMelara127mmGun; `BlockOtoM127mm` | `OtoM127mm`; `TileOtoM127mm`; `OtoM127mmRenderer`; `EntityBullet127mm`/`Bullet_127mm` | current `EntityBullet127mm` exists, but no current Oto Block/Tile/renderer/item/catalog entry | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 30 | Mk45_mod2; concrete `BlockMk455inchGunMod2` | `Mk455inchGunMod2`; `TileMk455inchGunMod2`; `Mk455inchGunMod2Renderer`; `Bullet_5inch`/entity evidence | current generic `TileNavalGun` only; no current Mk45 Block/item/renderer/catalog entry | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 31 | Mk45_mod4; concrete `BlockMk455inchGunMod4` | `Mk455inchGunMod4`; `TileMk455inchGunMod4`; `Mk455inchGunMod4Renderer`; `Bullet_5inch`/entity evidence | current generic `TileNavalGun` only; no current Mk45 Block/item/renderer/catalog entry | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A8 |
| 32 | Mk.158VLS; concrete `BlockMk158VLS` | `Mk158VLSBlock`; `TileMk158VLS`; `Mk158VLSRenderer`; canister item registrations | current generic `TileVLS` and auxiliary `TileUYK44MissileVLS`; no current VLS Block/item/renderer/catalog entry | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A5, A8 |
| 33 | Mk.159VLS; concrete `BlockMk159VLS` | `Mk159VLSBlock`; `TileMk159VLS`; `Mk159VLSRenderer`; canister item registrations | current generic `TileVLS` and auxiliary `TileUYK44MissileVLS`; no current VLS Block/item/renderer/catalog entry | `CURRENT_UNREGISTERED_STUB` | A1, A2, A4, A5, A8 |
| 34 | `Item_SM-2`; `MissileSM2Item` | `MissileItem` creative call; `MissileType.SM2`; item registration; `EntitySM2` id 0/name `SM-2`; `RenderSM2` | no current item, missile type, entity registration, renderer, or launch path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A9 |
| 35 | `Item_TcTM`; `MissileTcTMItem` | `MissileItem` creative call; `MissileType.TcTM`; item registration; `EntityTcTM` id 7/name `TcTM`; `RenderTcTM` | no current item, missile type, entity registration, renderer, or launch path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A9 |
| 36 | `Item_ASR`; `MissileVLAItem` | `MissileItem` creative call; `MissileType.VLA`; item registration; `vla.png`; no VLA entity registration or renderer | no current item, missile type, entity registration, renderer, or launch path | `ARCHIVE_ONLY_PARTIAL` | A1, A3, A9, A10 |
| 37 | `Item_ESSM`; `MissileESSMItem` | `MissileItem` creative call; `MissileType.ESSM`; item registration; no ESSM entity/renderer; no `essm.png` in unpacked archive item resources | no current item, missile type, entity registration, renderer, or launch path | `ARCHIVE_ONLY_PARTIAL` | A1, A3, A9, A10 |
| 38 | `Item_SRBOC`; `MissileSRBOCItem` | `MissileItem` creative call; `MissileType.SRBOC`; item registration; `EntitySRBOC` id 5/name `SRBOC`; `RenderSRBOC` | no current item, missile type, entity registration, renderer, or launch path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A9 |
| 39 | `Item_SM3`; `MissileSM3Item` | `MissileItem` creative call; `MissileType.SM3`; item registration; `sm3.png`; no SM3 entity/renderer | no current item, missile type, entity registration, renderer, or launch path | `ARCHIVE_ONLY_PARTIAL` | A1, A3, A9, A10 |
| 40 | `Item_SM2_Block4`; `MissileSM2Block4Item` | `MissileItem` creative call; `MissileType.SM2Block4`; item registration; `sm2_block4.png`; no Block 4 entity/renderer | no current item, missile type, entity registration, renderer, or launch path | `ARCHIVE_ONLY_PARTIAL` | A1, A3, A9, A10 |
| 41 | `Used_Mk.13_canister`; `MissileCanister13Item` | `MissileCanisterItem` creative call; `MissileType.CANI13`; item registration; shared `used_canister.png`; used as VLS ammunition in archive type mapping | no current item or VLS item-consumption path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A10 |
| 42 | `Used_Mk.14_canister`; `MissileCanister14Item` | `MissileCanisterItem` creative call; `MissileType.CANI14`; item registration; shared `used_canister.png` | no current item or VLS item-consumption path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A10 |
| 43 | `Used_Mk.15_canister`; `MissileCanister15Item` | `MissileCanisterItem` creative call; `MissileType.CANI15`; item registration; shared `used_canister.png` | no current item or VLS item-consumption path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A10 |
| 44 | `Used_Mk.25_canister`; `MissileCanister25Item` | `MissileCanisterItem` creative call; `MissileType.CANI25`; item registration; shared `used_canister.png` | no current item or VLS item-consumption path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A10 |
| 45 | `Used_Mk.214_canister`; `MissileCanister214Item` | `MissileCanisterItem` creative call; `MissileType.CANI214`; item registration; shared `used_canister.png` | no current item or VLS item-consumption path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A10 |
| 46 | `Used_Mk.21_canister`; `MissileCanister21Item` | `MissileCanisterItem` creative call; `MissileType.CANI21`; item registration; shared `used_canister.png` | no current item or VLS item-consumption path | `ARCHIVE_ONLY_COMPLETE` | A1, A3, A10 |

## Count reconciliation and non-catalog controls

| Current/archive bucket | Count | Entries |
| --- | ---: | --- |
| `CURRENT_VISIBLE` | 9 | Cable, UYK-43, UYK-44, OPS20, OPS24B, OPS28, SPS49, SPY-1D V5, SPY-1D V6 |
| `CURRENT_UNREGISTERED_STUB` | 19 | BMD_L, BMD_R, FCS-2, NOLQ-2, Nora-1, NORQ-1, ORQ1, SPG-62, SPQ-9, STR, TACAN, USC-42, CIWS, Mk.141, Oto 127 mm, Mk45 mod2, Mk45 mod4, Mk.158 VLS, Mk.159 VLS |
| `ARCHIVE_ONLY_COMPLETE` | 14 | ClearBoard, electric, UYQ21, RadarGui/LSD, Mk.137 ChaffLauncher, SM-2, TcTM, SRBOC, and six canisters |
| `ARCHIVE_ONLY_PARTIAL` | 4 | VLA, ESSM, SM3, SM2 Block 4 |
| **Original creative catalog total** | **46** | 33 concrete Blocks + 13 Missile/Canister items |

Two archive registrations are intentionally outside the creative catalog
count: `BLockANUYH3` is registered but does not call `func_149647_a`, and
`BlockFCS2_31` is registered but does not call it either.  The third
non-catalog archive registration is `HitBoxBlock`, whose explicit item is a
control/support entry rather than an original creative entry.  In the current
rewrite, `HitBoxBlock` is registered in
`src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:74,100-103` but its
`BlockHitBox` has no creative-tab assignment; this is a current control, not a
missing catalog row.

The six archive bullet/debug items (`LauncherItem`, `Bullet_CIWS`,
`Bullet_5inch`, `Bullet_127mm`, `ItemDebugConnections`, and
`ItemDebugGetInfo`) are also registered but are not in the original creative
tab inventory used for this report.  They must not be silently counted as
catalog entries.

## Resource and presentation findings

The archive has model/texture evidence for the 33 original Block entries and
item texture evidence for the missile/canister items listed in A10.  Current
resources still contain many of these original names, including device
models, weapon models, and missile item textures.  This is an asset inventory
only: `ASMClientProxy.callRegisterRenderer()` currently binds and loads only
the eight migrated device renderers and `CableWorldRenderer` (A7).  In
particular:

* `TileUYK43_*` and `TileUYK44*` auxiliary registrations are mode/support
  Tiles, not current replacements for the original catalog Blocks.
* The current generic `TileNavalGun`, `TileVLS`, and `TileHMLauncher` classes
  are not concrete original weapon catalog entries and do not establish a
  current Block/item/renderer/business chain.
* Archive `MissileSM2Item`, `MissileTcTMItem`, and `MissileSRBOCItem` have
  entity and renderer evidence; VLA, ESSM, SM3, and SM2 Block 4 do not.
* The absence of `essm.png` and `srboc.png` from the unpacked archive item
  directory is a resource finding, not proof that all historical runtime
  behavior is absent.  It does make an item-only restoration ambiguous.

For the current nine visible entries, the additional layers are not inferred
from their names: the current Block sources provide creative assignment,
placement, activation, collision/selection, and Tile creation (C2/C3); the
current Tile sources provide the observed cable/business, packet, and NBT
hooks where implemented (C2); and the current proxy provides their client
renderer/model binding (A7).  For every other catalog row, the table's
“current corresponding path” explicitly records which of those layers was not
found.  No current `RegistryItem` or concrete missile entity registry was
found, so archive item presentation cannot be promoted to a current item
catalog by resource presence alone.

## Dependencies and Architect/CTO gates

Any future restoration package should select a bounded vertical slice and
must keep the layers separate:

1. **Registry identity gate:** decide whether archive names such as
   `CableBlock`, `RadarGuiBlock`, `Mk158VLSBlock`, and `Item_SM-2` are preserved,
   remapped, or intentionally not migrated.  The current Cable name is
   `Cable`; the current missing-mapping remap covers only the two early
   `tile.UYK-*` names (`AegisSystemMod.kt:56-70`).
2. **Block/device gate:** for archive-only Blocks, choose whether the first
   migration unit includes Block, Tile, placement/collision, Tile NBT, GUI,
   cable ports, server business, client renderer, and resource reload
   coverage.  A creative-tab entry by itself is not an acceptable substitute.
3. **Weapon gate:** for CIWS, naval guns, chaff, Harpoon-adjacent UYK modes,
   and VLS, define the authoritative current launcher/ammunition contract
   before exposing items.  Existing current bullet entities and auxiliary UYK
   Tiles do not supply the missing original launcher path.
4. **Missile gate:** decide whether canisters are first-class current items or
   only ammunition payloads.  For launchable missiles, require the entity,
   registration, renderer, guidance/launch business, network messages, and
   NBT/persistence contracts to be audited together.  Do not infer those
   contracts from `MissileType` names or archive item classes.
5. **Resource gate:** resolve the missing/ambiguous ESSM and SRBOC item
   texture evidence and verify model loading under the current resource domain
   before any catalog exposure decision.
6. **QA gate:** test creative-tab visibility, placement and break/reload,
   Tile persistence, client renderer/model load, cable/device interaction,
   launcher ammunition acceptance, entity spawn/replication, and save/load
   for each admitted vertical slice.  Tests should assert behavior, not merely
   class or resource existence.

Questions requiring Architect/CTO decision:

* Is the intended first milestone a faithful 46-entry creative catalog, or a
  staged catalog whose entries are admitted only with a current vertical
  runtime slice?
* Should the original registry identifiers be preserved for world compatibility
  before adding creative entries, especially the current `Cable` versus
  archive `CableBlock` mismatch?
* Are the six used-canister items allowed as item-only catalog entries, or must
  each wait for the current VLS/ammunition consumption contract?
* Is archive-only `UYQ21`, `RadarGui`, and the legacy fire-control/sensor
  devices in scope for migration, or should this report remain the baseline
  catalog without a product visibility decision?
* Which missile entity/guidance/network/NBT contract is authoritative for VLA,
  ESSM, SM3, and SM2 Block 4, for which the archive lacks registered entities?

## Candidate work-package boundaries

These are research-backed candidate boundaries only; they are not admitted
tasks and do not authorize implementation:

* **CAT-01 — Current visible catalog contract:** document and test the nine
  currently visible entries, registry aliases, original-item view, model
  reload, placement/collision, Tile persistence, and the current creative-tab
  acceptance contract.  No new entry.
* **CAT-02 — Device vertical slices:** restore one Architect-approved group of
  archive-complete device Blocks (Block + Tile + placement/collision + cable
  ports + server business + GUI/network/NBT + renderer/resources + QA) without
  a detached cosmetic shell.  Candidate groups may be split by subsystem.
* **CAT-03 — Naval-gun/CIWS vertical slice:** audit and, if separately
  authorized, migrate CIWS, Oto 127 mm, Mk45 mod2/mod4, and their ammunition
  entities as a set.  The package must resolve current entity registration,
  launcher business, packets/NBT, client renderer, and QA before creative
  exposure.
* **CAT-04 — VLS and canister contract:** audit Mk158/Mk159, the six canister
  items, and VLS ammunition consumption together.  Preserve the boundary
  between a canister item and a launched missile entity; require registry and
  save compatibility decisions before code changes.
* **CAT-05 — Missile runtime evidence:** independently resolve the missing
  VLA/ESSM/SM3/SM2 Block 4 entity, renderer, guidance, network, and NBT
  evidence, including the ESSM/SRBOC resource ambiguity.  No creative-tab
  exposure is implied by completion of the audit.

## Verification and integration record

Commands run for this package:

| Command | Exit status | Purpose |
| --- | ---: | --- |
| `rg -n "registerTileEntityRendererAndModel|TileUYQ21|TileCIWSBlock1B|TileMk158VLS|TileMk159VLS|TileCHLauncher|TileHMLauncher" ASM-Recovere/decompile_clean/asm/ASMClientProxy.kt Aegis-System-Mod-wp-m2-bo-022/src/main/kotlin/.../ASMClientProxy.kt` | 0 | Confirm original and current renderer boundaries. |
| `find ASM-Recovere/unpacked/assets/aegissystemmod/textures/items -maxdepth 1 -type f -print \| sort` | 0 | Inventory archive item textures; ESSM/SRBOC item textures absent. |
| `sed`/`rg` targeted reads of `ModAegisSystem.kt`, `ASMClientProxy.kt`, `MissileItem.kt`, `MissileCanisterItem.kt`, `MissileType.kt`, current `RegistryBlock.kt`, creative tab, proxy, and weapon/missile sources | 0 | Verify exact registration, creative, Tile, entity, and current runtime evidence. |
| `git diff --check` | 0 | Documentation whitespace check after report creation. |
| `git diff --stat -- docs/reports/evidence/WP-M2-BO-022-original-creative-catalog.md` | 0 | Confirm report-only diff before commit. |

No build or test was run; this package is a read-only evidence inventory and
the acceptance criteria did not require a build.

Files changed in this package: exactly one file,
`docs/reports/evidence/WP-M2-BO-022-original-creative-catalog.md`.

Branch/worktree: `codex/wp-m2-bo-022` at
`/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-bo-022`.

Integration status: report committed on the independent package branch only;
not merged or pushed.  The CEO/integration owner may review and integrate the
single documentation commit after verifying that the target branch has no
unrelated changes.
