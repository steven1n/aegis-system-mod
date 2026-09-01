# ADR-007 — Stage the evidence-confirmed original creative catalog

- **Status:** Accepted
- **Date:** 2026-09-01
- **Owners:** User / Chief Architect
- **Affected work packages:** WP-M2-ARCH-023, WP-M2-ARCH-024, future CAT-ENG-ITEMS and CAT-ENG-PROP packages

## Context

The original Mod exposed 46 logical creative-catalog entries: 33 concrete Blocks and 13
missile/canister Items. The rewrite currently exposes nine logical entries. The user has prioritized
restoring evidence-confirmed original catalog Items and placeable devices before completing every
business runtime.

That direction is a narrow exception to the existing rule against detached render shells. It does not
authorize an asset-only Block, an invented registration, a generic empty Tile, fake gameplay, or a
partial stateful device. It also creates permanent Item, Block, and Tile registry surfaces governed by
ADR-003.

`WP-M2-BO-022` proves the original catalog and registration identities. `WP-M2-ARCH-023` separates the
safe first stage from entries that require more lifecycle or business evidence. Original source and
bytecode further confirm that BMD_L/BMD_R own rotating Tile state and therefore are not part of the
direct placeable-prop manifest.

## Decision

The catalog is restored in bounded, serialized batches under the following contract.

### Namespace and identity

- All new registrations use the current Mod namespace `asm` and the exact local registry paths below.
- Existing registrations do not change. In particular, current `asm:Cable` is not renamed to the
  original `CableBlock` path.
- Case, punctuation, and hyphens in Item/Block paths and Tile IDs are compatibility contracts.
- No temporary registry path, temporary Tile ID, generic prop Block, or generic display-only Tile is
  permitted.

### Tier B1 Item manifest

The following eleven Items are authorized as original catalog identities. Each uses the current
`MissileItemKind` identity shown, its exact unlocalized name, the evidenced original 2D icon, the ASM
creative tab, and maximum stack size one.

| Canonical registry name | Type identity | Unlocalized name | Item icon |
| --- | --- | --- | --- |
| `asm:Item_SM-2` | `MissileTypeSM2` | `Item_SM-2` | `asm:sm2` |
| `asm:Used_Mk.13_canister` | `CanisterType13` | `Item_Used_Canister13` | `asm:used_canister` |
| `asm:Item_TcTM` | `MissileTypeTcTM` | `Item_TcTM` | `asm:tctm` |
| `asm:Used_Mk.14_canister` | `CanisterType14` | `Item_Used_Canister14` | `asm:used_canister` |
| `asm:Item_ASR` | `MissileTypeVla` | `Item_ASR` | `asm:vla` |
| `asm:Used_Mk.15_canister` | `CanisterType15` | `Item_Used_Canister15` | `asm:used_canister` |
| `asm:Used_Mk.25_canister` | `CanisterType25` | `Item_Used_Canister25` | `asm:used_canister` |
| `asm:Used_Mk.214_canister` | `CanisterType214` | `Item_Used_Canister214` | `asm:used_canister` |
| `asm:Item_SM3` | `MissileTypeSm3` | `Item_SM-3` | `asm:sm3` |
| `asm:Used_Mk.21_canister` | `CanisterType21` | `Item_Used_Canister21` | `asm:used_canister` |
| `asm:Item_SM2_Block4` | `MissileTypeSm2Block4` | `Item_SM-2_Block4` | `asm:sm2_block4` |

These Items are business-inert in this stage. Registration does not authorize item-use behavior,
VLS consumption, entity spawning, guidance, GUI, packets, or custom NBT. Later business slices must
reuse these exact Item identities rather than replace them.

### Tier B2 Block/Tile manifest

The following six devices are authorized as presentation-complete, placeable business-stage props.
The registered Block and Tile are the final canonical owners that later business packages extend.

| Device | Canonical Block registry name | Canonical Tile ID | Original item texture |
| --- | --- | --- | --- |
| ClearBoard | `asm:Clearboard` | `TileClearBoard` | `asm:cic_clearboard` |
| NOLQ-2 | `asm:NOLQ2` | `TileNOLQ2` | `asm:nolq_2` |
| NORQ-1 | `asm:NORQ` | `TileNORQ1` | `asm:norq_1` |
| ORQ1 | `asm:ORQ1` | `TileORQ1` | `asm:orq1` |
| STR antenna | `asm:STRBlock` | `TileSTR` | `asm:str_antenna` |
| TACAN | `asm:TACAN` | `TileTACAN` | `asm:tacan` |

For each device, the first slice includes the exact bytecode-confirmed placement metadata/facing,
Block/Tile construction, collision and selection, survival/creative break/drop, save/reload identity,
render bounds, client TESR/model binding, original shipped world model/texture, original Block-item
icon, and resource-reload safety.

The Tile is device-specific and must own evidenced installed identity, render bounds, and structural
state. It is not an empty Tile or a disposable placeholder. Dormant original fields may retain their
evidenced defaults, but this stage adds no custom persistent key or simulated business behavior.

Each Block exposes only its evidenced physical Cable compatibility so Cable geometry can join
visually. A Tier B2 Tile does not become a `CableDevice`, own ports, join Packet 96 state, or claim
logical communication until an accepted business slice restores the real port contract. Physical
adjacency cannot manufacture a logical connection.

### Presentation and lifecycle boundaries

- World presentation uses only the shipped original model and texture with evidence-confirmed groups,
  transforms, metadata, and render bounds. No generated/substitute model, invented animation, or
  replacement texture is authorized.
- Inventory, hand, hotbar, and dropped Block items use the original Block icon. No new MQO item
  renderer is authorized.
- Registration remains in the existing `preInit` registry phase. Client TESR binding/model preload
  remains behind `ASMClientProxy` during `init`. No lifecycle phase or side authority changes.
- Server placement and break own world mutation. Clients receive vanilla Block/Tile synchronization.
- No custom Packet, custom NBT key, entity registration, GUI ID, event subscription, ticking service,
  global cache, or new public capability is authorized by this ADR.

### Future business upgrades

Later business slices reuse every canonical Item, Block registry name, and Tile ID in this ADR. They
must not replace a prop-era Block/Tile with a differently named temporary or final registration.

If a later accepted slice adds optional Tile NBT, the canonical Tile must load a prop-era save with
missing keys by applying documented safe defaults. A new Packet, NBT meaning, GUI ID, entity registry,
logical Cable port, lifecycle owner, or public API remains separately gated by ADR-002/ADR-003 and is
not pre-approved here.

### Explicit exclusions

This ADR does not authorize:

- `Item_ESSM` or `Item_SRBOC`; their original bytecode uses an empty texture name and no original item
  PNG is present, so a non-missing presentation is unresolved;
- the Tier C devices BMD_L, BMD_R, Electric, UYQ21, RadarGui/LSD, FCS-2, NORA-1, SPG-62,
  SPQ-9, USC-42, CIWS Block 1B, Mk.137 Chaff Launcher, Mk.141 Harpoon Launcher, Oto 127 mm,
  Mk45 mod2, Mk45 mod4, Mk.158 VLS, and Mk.159 VLS;
- original registered-but-hidden ANUYH3, FCS2_31, HitBox, Launcher/bullet/debug controls;
- a rename of any existing current registration;
- original namespace aliases, untouched-original-save import, or automatic world conversion.

## Alternatives considered

- **Require full business runtime before any catalog restoration:** rejected because it conflicts with
  the user's explicit catalog-first priority for evidence-confirmed entries.
- **Expose all 46 logical entries immediately:** rejected because stateful devices, missing item
  textures, and unsafe Tile lifecycles would require guesses or fake behavior.
- **Use temporary prop IDs/classes and replace them later:** rejected because temporary save identities
  would turn the later business implementation into a migration and rollback hazard.
- **Register under the original Mod namespace or add automatic remaps:** deferred. The current Mod owns
  `asm`; untouched original-world import requires a separate migration decision and evidence.
- **Use existing assets as proof of a catalog entry:** rejected. A model or texture without original
  Block/Item, creative, and registration evidence is not an authorized runtime object.

## Consequences

- The first accepted batches can restore eleven original Item entries and six original placeable
  devices without inventing their later business systems.
- Seventeen new Item/Block registry names and six Tile IDs become permanent compatibility surfaces.
- Prop-era worlds remain forward-loadable when later business code preserves the identities and safe
  defaults defined here.
- Rollback to a build without these registrations is not clean. Before downgrade, players must remove
  every admitted placed Block and remove every admitted Item/Block stack from player inventories,
  containers, storage, and dropped entities.
- Tier B2 devices may visually accept a Cable arm without participating in logical communication. QA
  must prove Packet 96 and Cable topology do not gain false device members or connections.
- Every Engineering batch requires JDK 8 focused tests plus `clean test assemble`, dedicated/common-side
  isolation, real-client creative visibility, item presentation, placement/facing, collision,
  break/drop, save/rejoin, Cable visual/logical separation, multi-instance rendering, and F3+T checks.

## Compatibility and rollout

Acceptance is additive for current rewrite worlds: existing Block/Item names, Tile IDs, Packet IDs,
NBT, metadata, Cable contracts, entities, GUI IDs, and server authority remain unchanged.

The new canonical names use `asm`, not the original Mod's namespace. An untouched original 1.5.7a
world is not automatically compatible and no missing-mapping remap is introduced. Cross-namespace
import remains a separate Proposed ADR if requested.

Engineering proceeds only as the serialized Tier B1 and Tier B2 packages named by
`WP-M2-ARCH-023`. Any manifest mismatch, required custom NBT, required ticking/global lifecycle, or
missing safe placement evidence removes that entry from the batch and returns it to architecture; an
Implementation Agent must not fill the gap by inference.

The User accepted this ADR on 2026-09-01. Only the explicitly listed Tier B1/B2 batches are unblocked;
all exclusions and later compatibility gates remain in force.

## Evidence

- `[CONFIRMED]` `docs/reports/evidence/WP-M2-BO-022-original-creative-catalog.md` records the complete
  original/current catalog, registration names, creative membership, resources, and excluded controls.
- `[CONFIRMED]` `docs/reports/architecture/WP-M2-ARCH-023-creative-catalog-restoration-contract.md`
  defines the Tier A/B/C ruling, exact Engineering/QA batches, save/lifecycle boundary, and BMD
  bytecode rejection from direct prop admission.
- `[CONFIRMED]` `src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt`, `AegisSystemMod.kt`, and
  `ASMCreativeTab.kt` establish the current `asm` registration and creative ownership.
- `[CONFIRMED]` ADR-003 makes new registry names, Tile IDs, NBT meanings, remaps, and migration behavior
  explicit compatibility contracts. ADR-004 records the existing original-namespace import boundary.
- `[UNCERTAIN]` No evidence establishes an intended non-missing original Item presentation for ESSM or
  SRBOC; both stay outside this decision.
