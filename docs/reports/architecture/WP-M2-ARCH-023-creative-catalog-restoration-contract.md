# WP-M2-ARCH-023 — Staged creative-catalog restoration contract

## Status and ruling

**Ruling: CONDITIONAL ACCEPT.** The user's catalog-first direction is accepted as a narrow product
exception to the earlier ban on detached render shells: an entry may be restored before its business
runtime only when the original JAR/source directly proves the concrete Block or Item, creative-tab
membership, registration identity, and the minimum safe placement/Tile presentation lifecycle.
Assets or names alone still authorize nothing.

Implementation remains blocked by ADR-003 because every new Item/Block registry name and Tile ID is a
permanent save surface. One focused catalog-staging ADR must be proposed and accepted before the first
Engineering package. The ADR must contain the exact manifests in this report, retain the current
`asm` namespace, explicitly decline automatic original-world namespace import, and record the
display-first exception. No Packet, custom NBT, entity registration, public API, event phase, or
authority change is required for the directly admitted batches.

This report was prepared from the architecture worktree based at `4f2d652`, the active package text on
main `62b8fe8`, and the completed BO inventory at commit `534da48`:
`docs/reports/evidence/WP-M2-BO-022-original-creative-catalog.md`. The BO commit was read directly; it
was not merged into this worktree.

## Evidence summary

- `[CONFIRMED]` Original source plus `ModAegisSystem` bytecode prove 36 Block registrations and 19
  standalone Item registrations. Creative assignment resolves to 33 concrete Blocks and 13
  missile/canister Items: 46 logical catalog entries. Cable metadata 0/1/2 creates 48 visible stacks
  when the three Cable sub-items are counted separately.
- `[CONFIRMED]` The current catalog has nine logical visible entries: Cable, UYK-43, UYK-44, OPS20,
  OPS24B, OPS28, SPS49, SPY-1D V5, and SPY-1D V6. Cable contributes three stacks, so the current tab has
  11 ASM stacks before search/filter effects.
- `[CONFIRMED]` Every current user-facing registered Block already uses `AegisSystemMod.ASMTabs`.
  `HitBoxBlock` is intentionally hidden. There is no currently registered user-facing entry that can
  be repaired merely by adding `setCreativeTab`.
- `[CONFIRMED]` Original `BLockANUYH3`, `BlockFCS2_31`, and `HitBoxBlock` were registered but were not
  original creative entries. `LauncherItem`, three bullet Items, and two debug Items were also
  registered but not placed in the original creative tab. They are controls, not missing catalog
  rows.
- `[CONFIRMED]` The original/current resource sets contain the evidenced models and textures for the
  admitted prop batches and item icons for SM-2, TcTM, VLA, SM-3, SM-2 Block 4, and the shared used
  canister. The original JAR contains no ESSM or SRBOC item PNG; bytecode sets an empty texture name for
  both Items.
- `[CONFIRMED]` The original mod ID/registry namespace and the rewrite's namespace differ. Registering
  a path such as `Item_SM-2` now creates `asm:Item_SM-2`; it does not make an untouched original
  `AegisSystemMod` save load automatically. ADR-004 already treats original-world import as a separate
  migration decision.
- `[INFERENCE]` The six directly admitted prop devices below have a bounded presentation lifecycle:
  their archive Blocks, Tiles, placement metadata, static/directional TESRs, render bounds, item icons,
  and registrations exist; their presentation can be restored without inventing GUI, inventory,
  weapon, entity, packet, or custom persistent state.
- `[UNCERTAIN]` No evidence establishes an intended non-missing item presentation for ESSM or SRBOC.
  Implementation must not choose a substitute icon.

## Admission tiers

### Tier A — existing registrations

`[CONFIRMED]` No production change is authorized. The nine current user-facing entries are already
visible and `HitBoxBlock` must remain hidden. Tier A is a regression baseline, not an Engineering
package.

The current canonical names remain unchanged, including `asm:Cable`; do not rename it to original
`CableBlock`. The additional UYK mode Tile registrations are not independent creative items.

### Tier B1 — standalone original Items, business later

`[CONFIRMED]` The following eleven Items may be restored together after the registry ADR is accepted.
They are inert catalog identities for now: max stack size 1, original type identity, original
unlocalized name, original 2D icon, and no use action, entity spawn, inventory consumption, custom NBT,
or packet behavior.

| Registry path | Type identity | Unlocalized name | Icon |
| --- | --- | --- | --- |
| `Item_SM-2` | `MissileTypeSM2` | `Item_SM-2` | `asm:sm2` |
| `Used_Mk.13_canister` | `CanisterType13` | `Item_Used_Canister13` | `asm:used_canister` |
| `Item_TcTM` | `MissileTypeTcTM` | `Item_TcTM` | `asm:tctm` |
| `Used_Mk.14_canister` | `CanisterType14` | `Item_Used_Canister14` | `asm:used_canister` |
| `Item_ASR` | `MissileTypeVla` | `Item_ASR` | `asm:vla` |
| `Used_Mk.15_canister` | `CanisterType15` | `Item_Used_Canister15` | `asm:used_canister` |
| `Used_Mk.25_canister` | `CanisterType25` | `Item_Used_Canister25` | `asm:used_canister` |
| `Used_Mk.214_canister` | `CanisterType214` | `Item_Used_Canister214` | `asm:used_canister` |
| `Item_SM3` | `MissileTypeSm3` | `Item_SM-3` | `asm:sm3` |
| `Used_Mk.21_canister` | `CanisterType21` | `Item_Used_Canister21` | `asm:used_canister` |
| `Item_SM2_Block4` | `MissileTypeSm2Block4` | `Item_SM-2_Block4` | `asm:sm2_block4` |

`[CONFIRMED]` `Item_ESSM` and `Item_SRBOC` remain blocked. Their registry/type/name evidence is valid,
but their original item texture is an empty string and no original PNG exists. Registering them now
would knowingly publish a missing-texture presentation; selecting another icon would invent behavior.

### Tier B2 — placeable presentation-complete props

The following six original devices may be restored before business completion after the registry
ADR, in the three serialized batches below. “Prop” is a migration stage, not a second Block or Tile
type. The first implementation must create the final canonical Block and Tile class/ID; later business
packages extend that same owner and load old prop-era saves with defaults.

| Device | Block path | Tile ID | Admission basis |
| --- | --- | --- | --- |
| ClearBoard | `Clearboard` | `TileClearBoard` | `[CONFIRMED]` bounded Tile/render bounds; placement metadata owns original orientation plus visual variant; activation has no state mutation. |
| NOLQ-2 | `NOLQ2` | `TileNOLQ2` | `[CONFIRMED]` Block/Tile/TESR and local render state; no evidenced GUI, inventory, entity, or custom persistent business state. |
| NORQ-1 | `NORQ` | `TileNORQ1` | `[INFERENCE]` default channel field is dormant in this stage; Block/Tile/TESR and placement are directly evidenced. |
| ORQ1 | `ORQ1` | `TileORQ1` | `[CONFIRMED]` Block/Tile/TESR and local render state; no evidenced interactive slice is required for placement. |
| STR antenna | `STRBlock` | `TileSTR` | `[INFERENCE]` default channel field is dormant in this stage; Block/Tile/TESR and placement are directly evidenced. |
| TACAN | `TACAN` | `TileTACAN` | `[INFERENCE]` default channel field is dormant in this stage; Block/Tile/TESR and placement are directly evidenced. |

Each Tier B2 Block must implement the evidenced physical `ICableConnectableBlock` signal so the
accepted Cable renderer can join visually. A prop Tile must not implement `CableDevice`, own
`PortsContainer`, register for Cable update phases, or enter Packet 96 state unless its exact original
logical ports are restored in a later complete slice. Physical adjacency must not manufacture a
logical connection.

Tier B2 expressly forbids generic `TileDisplayOnly`, temporary registry names, empty Tile subclasses,
invented activation messages, fake power/connection flags, custom Tile ticking, recurring device work,
global managers, GUI routes, containers, entities, custom packets, custom NBT, and business simulation.
The named one-shot scheduled Block updates under CAT-ENG-PROP-1/2/3 are not Tile ticking
or a ticking service and do not grant any other Tier B2 device a tick exception. All other Tier B2
devices remain subject to the prohibition on custom Tile ticking, recurring device work, global tick
managers, and business simulation. The device-specific Tile must at minimum own its evidenced installed
identity, render bounds, direction/visual metadata access, and any directly proven non-business
lifecycle hook.

### Tier C — complete vertical slice before exposure

`[CONFIRMED]` The following entries cannot be safely truncated to presentation-only Tiles because the
original installed Tile/Block owns mutable server state, seats, GUI, inventories, ports, target data,
multiblock ownership, ticking, or entity launch behavior. They stay absent until a separate
architecture package defines and a complete Engineering/QA vertical slice accepts the behavior:

- operator/UI: Electric, UYQ21, and RadarGui/LSD;
- sensor/fire-control/data: BMD_L, BMD_R, FCS-2, NORA-1, SPG-62, SPQ-9, and USC-42;
- weapons: CIWS Block 1B, Mk.137 Chaff Launcher, Mk.141 Harpoon Launcher, Oto 127 mm, Mk45 mod2,
  Mk45 mod4, Mk.158 VLS, and Mk.159 VLS.

Current empty `CableDevice` stubs for FCS-2, NORA-1, SPQ-9, USC-42, and Mk.141 are not safe Tiles and
must not be used to satisfy placement. The presence of a model, texture, auxiliary UYK Tile, abstract
weapon Tile, or entity stub does not lower a Tier C gate.

## Registry, save, lifecycle, and presentation contract

1. **Registry identity.** Existing names never change. Each new path is the exact original local path
   listed in BO-022 and this report, under the current `asm` mod namespace. Case, punctuation, and
   hyphens are contractual. Tile IDs are exact original IDs. No aliases or missing-mapping remaps are
   added unless a later migration ADR names source and target.
2. **Metadata.** Preserve each Block's bytecode-confirmed placement mapping. Do not apply one global
   facing formula. ClearBoard's orientation/visual-variant bits require focused bytecode tests. Item
   metadata is zero except already accepted Cable metadata 0/1/2.
3. **NBT.** Tier B adds no custom NBT keys. Vanilla Tile `id/x/y/z` and Block metadata are sufficient.
   If a device cannot render, break, or reload safely without business NBT, that device is reclassified
   to Tier C. Future optional keys must default safely for prop-era saves and require an ADR when their
   meaning becomes a compatibility contract.
4. **Placement and break.** Server placement owns Block/metadata/Tile installation. Client state arrives
   through vanilla block/Tile synchronization. A normal break yields exactly one canonical Block item;
   creative break yields none. No inventory or business drops exist in Tier B. Oversized/multiblock
   placement is Tier C unless its exact proxy/rollback contract is separately accepted.
5. **Rendering.** The canonical world renderer uses the shipped original MQO/texture and exact original
   groups/transforms after bytecode/source cross-check. Item, inventory, hand, and drop presentation is
   the original Block icon. No new MQO item renderer, generated model, substitute texture, or invented
   animation is authorized. Client renderer classes and model preload remain in `ASMClientProxy`; common
   classes must load on a dedicated server without LWJGL/client linkage.
6. **GL/resources.** New TESRs use the accepted `DirectionModelParallelLoad`/fixed-pass boundaries where
   applicable, restore matrix/attributes/texture/color/light state, and dispose display lists on F3+T.
   Model parsing stays CPU-only; OpenGL work stays on the render thread.
7. **Authority.** Tier B presentation reads local world metadata and Tile structural state only. It
   never mutates authoritative gameplay. No new event bus, tick owner, Packet ID/payload/audience,
   entity registration, GUI ID, server policy, or global cache is authorized.
8. **Upgrade/rollback.** A future business slice reuses the same registry and Tile IDs and accepts
   missing new NBT keys as defaults. Downgrading a world containing newly placed catalog devices to a
   build without those registrations is not clean; players must remove them before downgrade. This
   consequence must appear in the ADR and release notes.
9. **Original saves.** This work preserves local path evidence but does not import the original mod's
   namespace. Original-world conversion, namespace aliases, and cross-mod-ID Tile migration remain a
   separate blocked decision.

## Exact staged Engineering contracts

All Engineering packages below are blocked until the catalog-staging ADR is Accepted. They run
serially because `AegisSystemMod.kt`, `RegistryBlock.kt`, and `ASMClientProxy.kt` are shared integration
points. A package may not absorb the next batch merely because its files are nearby.

### CAT-ENG-ITEMS — eleven standalone Items

**Objective:** register exactly the eleven Tier B1 Items with original identity and 2D presentation.

**Authorized production files:**

- new `src/main/kotlin/mil/usn/asm/registry/RegistryItem.kt`;
- new `src/main/kotlin/mil/usn/asm/missile/item/MissileItem.kt`;
- new `src/main/kotlin/mil/usn/asm/missile/item/MissileCatalogItems.kt`;
- `src/main/kotlin/mil/usn/asm/AegisSystemMod.kt`, only to call item registration in `preInit` after
  Packet registration and before/alongside Block registration without changing phase order.

**Authorized tests:** new `src/test/kotlin/mil/usn/asm/registry/RegistryItemTest.kt` and
`src/test/kotlin/mil/usn/asm/registry/CreativeCatalogItemTest.kt`.

**Do not change:** enums, entities, launchers, VLS, GUI, packets, NBT, resources, languages, Blocks,
Tile registrations, or `Item_ESSM`/`Item_SRBOC`.

**Acceptance:** exact manifest/order/names; unique names; all eleven use `ASMTabs`, max stack 1, exact
type and icon; all item contexts remain flat original icons; no use side effects; dedicated-server
classloading and JDK 8 full gate pass.

### CAT-ENG-PROP-1 — ClearBoard

**Objective:** restore placeable ClearBoard presentation/lifecycle only.

**Authorized production files:** new device-owned `Block`, `Tile`, `Model`, and `Renderer` files under
`machineI/cicClearBoard`; plus only the exact manifest/binding additions in `RegistryBlock.kt` and
`ASMClientProxy.kt`.

**Authorized tests:** new `ClearBoardCatalogTest.kt`; focused additions to `RegistryBlockTest.kt` and
`ModelLoaderTest.kt` only for the admitted registration/assets.

**Acceptance:** exact Block/Tile IDs; four-facing placement and ClearBoard visual variants match
bytecode; physical Cable kind matches archive evidence without logical ports; exact bounds/drop/reload;
original world/item presentation; no activation side effect, custom NBT, packet, GUI, custom Tile tick,
recurring work, business simulation, or global owner; preserve the single original scheduled Block
update only as specified below; JDK 8 full gate passes.

#### ClearBoard-only scheduled Block update — accepted USER Option 1

On 2026-09-23 the user selected Option 1: preserve exactly one original server-side scheduled Block
update after ClearBoard placement metadata is written. This clarification is limited to ClearBoard and
is grounded in `BlockClearBoard.func_149689_a` in
`ASM-Recovere/decompile_clean/asm/machineI/cicClearBoard/BlockClearBoard.kt:35-50`, its studied note
`ASM-Recovere/reading_material/machineI__cicClearBoard/BlockClearBoard.md`, the bytecode/mapping audit
in `docs/reports/evidence/WP-M2-BO-027-tier-b2-clearboard-source-map.md:21-22`, and the resolved
`docs/reports/architecture/WP-M2-ARCH-028-clearboard-one-shot-update-ruling.md:13-26`. The accepted
implementation boundary is also recorded in
`docs/reports/architecture/WP-M2-ARCH-029-clearboard-tier-b2-contract-ruling.md:3,9-12`.

The confirmed original order is: write placement metadata with notification flag 2, then call
`World.scheduleBlockUpdate(x, y, z, this, this.tickRate(world))`. ClearBoard inherits
`Block.tickRate(World) = 10`; `WorldServer` queues the update with default priority 0. The base
`World`/client scheduling path is a no-op. ClearBoard declares no `updateTick`; the inherited
`Block.updateTick` callback is empty. Preserve the one server-side queue entry and accept both its
vanilla pending-update queue state and possible serialization in the vanilla chunk `TileTicks` list.
This save effect is vanilla scheduler persistence, not a ClearBoard NBT key or migration.

This is one-shot vanilla Block scheduling, not a Tile tick, recurring device work, a global tick
manager, or a ticking service. Do not add a ClearBoard `updateTick` override, another schedule call,
Tile ticking, recurrence, global service, protocol behavior, or custom persistence. This narrow
ClearBoard clarification itself does not grant another device an exception. The separate user-approved
ARCH-033 ruling admits only NOLQ-2/NORQ-1/ORQ1; the later, separately user-approved ARCH-036
ruling admits STR/TACAN under CAT-ENG-PROP-3. Other devices remain gated.
ADR-007 remains Accepted and unchanged (see its presentation/lifecycle
boundary): it prohibits a ticking service and does not assign a tick owner; the accepted ClearBoard
one-shot Block update introduces neither.

### CAT-ENG-PROP-2 — passive EW trio

**Objective:** restore placeable NOLQ-2, NORQ-1, and ORQ1 presentation/lifecycle only.

**Named lifecycle ruling (user `可以`, 2026-10-05; ARCH-033):** preserve each original placement
sequence: float-based four-facing metadata with notify flag 2, exactly one inherited delay-10 Block
schedule (server priority 0, empty callback, possible vanilla pending TileTicks), then exactly one
call through existing `TickEventManager.setUpdate()`. The dirty notification is not device membership
or logical communication. Keep Tile `canUpdate=false`; no updateTick override, recurrence, new
manager/event bus, Cable algorithm change, custom NBT or custom ASM packet. Original vanilla S35
inherited structural NBT may be restored; NORQ1 channel stays dormant. This is not permission for
STR/TACAN, Tier C or another lifecycle owner. ADR-007 remains unchanged.

**Authorized production files:** new device-owned `Block`, `Tile`, `Model`, and `Renderer` files under
`machineO/nolQ2`, `machineO/norq1`, and `machineO/orq1`; exact additions only in `RegistryBlock.kt` and
`ASMClientProxy.kt`.

**Authorized tests:** new `PassiveEwCatalogTest.kt`; focused additions to `RegistryBlockTest.kt` and
`ModelLoaderTest.kt` for these three entries only.

**Acceptance:** exact names/Tile IDs/facings/bounds; `netChannelNum=1` remains dormant and is not
persisted or synchronized in this stage; physical Cable presentation only; no logical ports or
business state; original icons/models; save/rejoin and JDK 8 full gate pass.

### CAT-ENG-PROP-3 — STR and TACAN

**Objective:** restore placeable STR antenna and TACAN presentation/lifecycle only.

**Named lifecycle ruling (user `保留`, 2026-10-05; ARCH-036):** preserve each original sequence:
float-facing metadata flag 2 → one inherited delay-10 Block schedule (server priority 0, empty
callback, possible vanilla pending TileTicks) → one existing TickEventManager dirty notification.
Keep canUpdate=false, no recurrence/updateTick override, new manager, ports, custom Packet/NBT or
business runtime. STR restores original structural vanilla S35 action 1; TACAN keeps inherited
null descriptionPacket. Both original channel fields stay dormant/unpersisted/unsynchronized.
This is an exception for these two named devices only, not Tier C or a future owner. ADR-007 remains
unchanged. Original render AABBs do not authorize enlarged physical collision or a new item model.

**Authorized production files:** new device-owned `Block`, `Tile`, `Model`, and `Renderer` files under
`machineO/strAntena` and `machineO/tacan`; exact additions only in `RegistryBlock.kt` and
`ASMClientProxy.kt`.

**Authorized tests:** new `NavigationAntennaCatalogTest.kt`; focused additions to
`RegistryBlockTest.kt` and `ModelLoaderTest.kt` for these two entries only.

**Acceptance:** exact names/Tile IDs/facings/render bounds; default channel remains dormant; physical
Cable presentation only; no logical network/business claim; original icons/models; save/rejoin,
multi-instance orientation, F3+T, dedicated-server isolation, and JDK 8 full gate pass.

## Tier C architecture and QA handoff

No Tier C Engineering package is unblocked by this report. The CEO should promote these architecture
packages separately before assigning code:

1. `CAT-ARCH-OPERATOR`: Electric and UYQ21, with seats, activation, GUI IDs, power, ports, NBT and
   cleanup resolved; LSD remains its own `CAT-ARCH-LSD` because it is multiblock and owns recording.
2. `CAT-ARCH-BMD`: BMD_L/BMD_R rotation ownership and Cable lifecycle;
   `CAT-ARCH-FIRE-CONTROL`: FCS-2 and SPQ-9; `CAT-ARCH-DATALINK`: NORA-1 and USC-42;
   `CAT-ARCH-SPG62`: SPG-62 target state and tick lifecycle.
3. `CAT-ARCH-CIWS`, `CAT-ARCH-NAVAL-GUNS`, and `CAT-ARCH-LAUNCHERS-VLS`: each defines inventory,
   ammunition, entity registration, server launch authority, packets/NBT, GUI, multiblock placement,
   renderer/effects, break/drop, and save compatibility before creative exposure.

Each later Engineering package owns only the exact device group named by its accepted architecture
contract. Each corresponding QA package must independently run the JDK 8 gate and the complete
runtime path; a model screenshot is not acceptance of a server business slice.

## QA contracts for admitted batches

For every admitted Engineering batch, QA verifies:

- Azul/OpenJDK 8 `./gradlew clean test assemble --no-daemon`; baseline must not lose existing tests;
- exact creative order and absence of HitBox/ANUYH3/FCS2_31/bullet/debug controls;
- inventory, hotbar, first-/third-person hand, and dropped-item presentation;
- all evidenced metadata/facing combinations, two differently oriented instances at once, collision,
  selection, break/drop, save/quit/rejoin, and chunk unload/reload;
- Cable arm rendering against each supported signal, while Packet 96/logical topology contains no
  prop device and no false communication path;
- F3+T resource reload, no new missing model/texture/display-list/GL-state diagnostic, and no stale
  transform between instances;
- integrated-client startup and dedicated/common-side smoke with no client class linkage;
- downgrade warning documented; no claim of untouched original-save import.

Tier B1 additionally verifies all eleven exact icons/types and confirms right-click/use causes no
world, entity, NBT, GUI, or packet mutation. Tier B2 additionally verifies that activation is inert,
no Tile ticks or global registrations occur, and reloaded Tiles keep the correct class, metadata,
bounds, and renderer.

## ADR and decisions

### ADR required

Yes. A Proposed catalog-staging ADR is required before Engineering because the plan adds Item/Block
registry paths and Tile IDs and deliberately narrows the accepted render-shell policy. It should be
accepted as an additive decision alongside ADR-003, not by rewriting ADR-003. It must not authorize
Packets, custom NBT, entities, GUI IDs, original-world remaps, temporary registry names, or Tier C
business truncation.

### Decisions already made

- `[CONFIRMED]` Catalog-first placement is authorized for evidence-confirmed original registrations;
  business may follow in later packages.
- `[CONFIRMED]` Asset-only entries and invented models/Tiles/functions remain forbidden.
- `[CONFIRMED]` Original-hidden support/debug registrations stay hidden.
- `[CONFIRMED]` Existing current registry names and accepted Cable/item behavior stay unchanged.

### Questions requiring USER decision

1. Accept or reject the Proposed catalog-staging ADR with canonical new names under `asm`, no automatic
   untouched-original-save import, and the documented downgrade limitation.
2. Choose the ESSM/SRBOC item policy: keep both blocked until genuine original/provenanced icons are
   supplied (recommended), or explicitly accept their original missing-texture presentation. A
   substitute/shared icon is not an architect-authorized option without a new visual decision.
3. If “all original devices” was intended to include original registered-but-hidden ANUYH3, FCS2_31,
   HitBox, Launcher/bullet/debug controls, explicitly expand scope. The current ruling preserves the
   evidence-confirmed original creative catalog and therefore excludes them.

## Verification and repository state

- Inspected current registration/creative/proxy/tests, lifecycle/rendering/GUI/network specifications,
  ADR-001..006, original registration/creative constructors, device Tiles/renderers/resources, and
  original `ModAegisSystem`/Item bytecode.
- Used `javap -p -c` on every proposed Tier B2 Block/Tile and rejected BMD_L/BMD_R from the direct prop
  batch after bytecode confirmed their `RotateModelTile` ownership, `angleSPD=18`, and installed Cable
  lifecycle; those devices now require `CAT-ARCH-BMD`.
- Read the complete BO-022 catalog at commit `534da48` and reconciled 46 logical entries, nine current
  visible entries, 19 current unregistered stubs, 14 archive-only complete entries, and four
  archive-only partial entries.
- No production Kotlin, test, resource, task board, ADR, specification, archive file, or user-owned
  resource was changed by this package.
- Required final checks: `git diff --check`, owned-file status audit, and report-only commit.
