# WP-M2-ARCH-029 — ClearBoard Tier B2 lifecycle, interaction, and rendering contract

**Ruling:** ACCEPTED FOR ENGINEERING within the existing ADR-007 catalog boundary. The user's fixed Option 1 governs: preserve the single original scheduled Block update after placement metadata is written. It is not a TileEntity tick, recurring device work, or a ticking service. Do not reopen this choice.

**Checkout:** branch codex/wp-m2-arch-029, worktree /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-arch-029, based on d601e143e20c711a3f7ec55f344c57bd00845b6. This report is the only authorized output. No production, test, resource, archive, ADR, ACTIVE, or other package file is authorized here.

## Architecture summary

- ClearBoard remains a passive Tier B2 prop. It has the original physical Cable signal declaration only; it is not a CableDevice, has no logical ports, and must not join Packet 96 topology.
- The Tile must not tick. Because current CustomTileEntity.updateEntity calls tryInitEntity and onUpdate every Tile tick, the ClearBoard Tile must override canUpdate to return false. It has no initialization-dependent rendering or business state; do not implement onUpdate, a global ticker, or ICableUpdateTile.
- Preserve the original metadata write followed by exactly one scheduleBlockUpdate call in the placement path. Keep the call after metadata, use the inherited tickRate (10), and do not add an updateTick override, repeat scheduling, Tile tick, or service. Forge's WorldClient scheduling path is a no-op; WorldServer owns the queued update at default priority 0. A pending update and its possible vanilla TileTicks save entry are accepted by the user's Option 1 decision.
- Reuse the accepted canonical identities: Block registry name asm:Clearboard, Tile ID TileClearBoard, and original item icon asm:cic_clearboard. ADR-007 stays Accepted and unchanged. No new ADR, Packet, custom NBT, registry name, migration, GUI, public API, or lifecycle owner is required.

## CONFIRMED evidence and rulings

### Placement, metadata, activation, and Tile lifecycle

- **CONFIRMED — Placement order and encoding.** Archive source is ASM-Recovere/decompile_clean/asm/machineI/cicClearBoard/BlockClearBoard.kt:35-50, with the matching ASM-Recovere/reading_material/machineI__cicClearBoard/BlockClearBoard.md placement note; source map is docs/reports/evidence/WP-M2-BO-027-tier-b2-clearboard-source-map.md:21-22. Original ASM.jar javap -p -c -v confirms the method writes metadata with notification flag 2, then calls World.scheduleBlockUpdate with this Block and tickRate(world). The facing expression is floor(yaw * 4 / 360 + 2.5) & 3; the independent visual variant is Random.nextInt(3) << 2. Valid placement metadata is therefore 0..11: four facings and three model variants.
- **CONFIRMED — Direction mapping.** Preserve the current shared mapping: low bits 0 → SOUTH / 0 degrees; 1 → EAST / 270 degrees; 2 → NORTH / 180 degrees; 3 → WEST / 90 degrees. Do not alter placement math or rotate model assets.
- **CONFIRMED — Scheduled Block update.** WP-M2-ARCH-028 and Forge/Minecraft 1.7.10 bytecode establish inherited Block.tickRate = 10, WorldServer default priority 0, the base World/WorldClient no-op schedule path, and empty inherited Block.updateTick. The original Block has no updateTick override. Exactly one original scheduling request remains part of placement under the user's fixed Option 1; it has no evidenced ClearBoard state effect when dispatched and is not recurring.
- **CONFIRMED — Activation result.** The original bytecode returns canLaunch(currentHeldItem); this resolves the return omitted by the decompiler's Kotlin rendering at BlockClearBoard.kt:52-58. Empty hand returns true; an ItemBlockCable returns false; any other held item returns true. The method does not launch, mutate state, open a GUI, or create an entity. Keep this boolean behavior and do not infer weapon functionality from the helper name.
- **CONFIRMED — Original Tile.** Archive TileClearBoard.kt:9-14 and reading note ASM-Recovere/reading_material/machineI__cicClearBoard/TileClearBoard.md establish no business fields or custom NBT methods; its only override is the client render bounding box. The original CustomTileEntity update hook invokes one-shot tryInitEntity and its base initEntity is empty for this Tile. The current shared CustomTileEntity instead invokes tryInitEntity and onUpdate from updateEntity every tick; Forge TileEntity.canUpdate defaults true. Therefore the current ClearBoard adaptation must use canUpdate = false and add no custom tick work; this does not affect its model, which does not depend on isInited.
- **CONFIRMED — Cable boundary.** Original BlockClearBoard advertises SignalKind.Gray through ICableConnectableBlock. The Tile does not implement CableDevice. Preserve only physical Cable presentation; do not create logical ports, topology membership, or a duplicate network node.

### Inherited Block, collision, item, and persistence behavior

- **CONFIRMED — Version-matched inheritance.** The inspected target is Forge/Minecraft 1.7.10-10.13.4.1614 forgeBin. Original BlockClearBoard extends BlockContainer and declares non-opaque, non-normal rendering and render type -1, but no custom bounds, collision, selection, drop, or dropped-damage override (archive BlockClearBoard.kt:64-74; WP-M2-BO-027:25).
- **CONFIRMED — Physical boxes.** Block(Material) initializes unit bounds. Inherited getCollisionBoundingBoxFromPool and getSelectedBoundingBoxFromPool use those Block bounds; isCollidable defaults true. BlockContainer adds no collision/selection override. Thus both physical collision and selection are the core unit cube. TileClearBoard's larger AABB, from x-1/y-0.5/z-1 through x+2/y+1.05/z+2, is render culling only and must not be reused as collision or selection geometry.
- **CONFIRMED — Drop and item metadata.** Inherited Block behavior drops one Item.getItemFromBlock(this); damageDropped returns 0; inherited Item.getMetadata returns 0; default ItemBlock icon comes from the Block texture. The placed block's onBlockPlacedBy path then writes its random facing/variant metadata. The dropped item does not preserve the visual variant, and creative enumeration remains the inherited single metadata-0 entry. Preserve the original 2D icon; do not add an MQO item renderer.
- **CONFIRMED — Persistence.** The existing Block registry name and Tile ID are the save identity. Block metadata is vanilla chunk state. The original Tile adds no custom NBT fields; current Tier B2 ClearBoard adds none. Do not add a custom key or migration. This is reuse of the accepted ADR-007 identity, not a claim of arbitrary legacy-world import beyond that contract.

### Model and GL contract

- **CONFIRMED — Assets and variant selection.** Original ClearBoardModel loads models/cic_clearboard_01.mqo, _02.mqo, and _03.mqo; it selects index metadata >> 2 and binds textures/models/uyq_21_on.png. Each actual MQO contains generic groups obj1, obj2, and obj3. No semantic name should be invented from those identifiers. Evidence: archive ClearBoardModel.kt:19-29 and :32-41, reading note ASM-Recovere/reading_material/machineI__cicClearBoard/ClearBoardModel.md, and asset audit in WP-M2-BO-027:27-28.
- **CONFIRMED — Pass order and explicit values.** The original order is obj1 with ordinary rendering; obj3 at packed light 160; then material emission RGBA (0.8, 0.8, 0.8, 1.0) and obj2 at packed light 200; then emission is reset to black. No alternate off texture or group visibility switch is used.
- **UNCERTAIN — obj3 incoming emission.** The original method does not explicitly set emission before obj3. It relies on ambient GL material state (normally black after its own preceding render/reset); exact first-call inherited emission is not established by that method. The safe current adaptation should explicitly render obj3 with emission 0 and packed light 160, then obj2 with emission 0.8 and packed light 200, restoring prior GL/lightmap state after each pass. Treat the zero-emission normalization as an implementation inference, not original-bytecode proof.
- **CONFIRMED — Current helper boundary.** FixedLightPass is internal and currently protects lighting/current/texture/enable/color/transform attributes and saved lightmap coordinates, but fixes lightmap to 200. Reuse it rather than duplicating unsafe GL code: add an internal packed-light argument defaulting to 200, preserving existing UYK calls, and test the 160 split. This does not change public model-loader API or device ownership. Keep the outer DirectionModelParallelLoad transform guard and named-group model calls; do not change renderer framework, other models, item views, or assets in this package.
- **CONFIRMED — Malformed metadata.** Values 12..15 produce model index 3, while the original array has only indices 0..2 and is indexed directly; this fails with an array-bounds exception. The original code provides no fallback. Do not silently clamp, substitute a model, or alter valid placement behavior. Recovery semantics are out of scope unless the user separately requests them.

## Engineering contract for the General Contractor to dispatch

The accepted CAT-ENG-PROP-1 file set remains the base. Because its current authorization does not include the fixed-light helper, the follow-up Engineering package must explicitly add only the helper and its focused test listed below. The Architect does not edit ACTIVE.md or expand the package outside this exact list.

Authorized production files:

- New src/main/kotlin/mil/usn/asm/machineI/cicClearBoard/BlockClearBoard.kt
- New src/main/kotlin/mil/usn/asm/machineI/cicClearBoard/TileClearBoard.kt
- New src/main/kotlin/mil/usn/asm/machineI/cicClearBoard/ClearBoardModel.kt
- New src/main/kotlin/mil/usn/asm/machineI/cicClearBoard/ClearBoardRenderer.kt
- Bounded ClearBoard entries only in src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt and src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt
- The packed-light parameter only in src/main/kotlin/mil/usn/asm/modelLoader/FixedLightPass.kt; retain default 200 and all existing UYK behavior.

Authorized tests:

- New src/test/kotlin/mil/usn/asm/machineI/cicClearBoard/ClearBoardCatalogTest.kt
- ClearBoard-only assertions in src/test/kotlin/mil/usn/asm/registry/RegistryBlockTest.kt and src/test/kotlin/mil/usn/asm/modelLoader/ModelLoaderTest.kt
- Add packed-light-160 coverage to existing src/test/kotlin/mil/usn/asm/modelLoader/FixedLightPassTest.kt; retain the 200 assertion.

Do not change any other production/test file, Block/Tile identity, Cable topology, packet/NBT, model/texture asset, item icon, other renderer, or shared catalog entry. No custom Tile ticking; Tile canUpdate must be false. Preserve the one scheduled Block update after metadata exactly once on the authoritative server path, with no custom updateTick or recurrence.

## QA contract for the CEO-assigned ClearBoard Tier B2 QA package

- Run with JDK 8: ./gradlew clean test assemble --no-daemon; also run git diff --check and report test totals and artifact identity.
- Automated: exact registry/Tile identity and icon; original activation truth table; valid metadata/facing and all three variant indices; group sets in all three MQOs; packed-light splits 160 → (160,0) and 200 → (200,0); obj2 emission contract; unit collision and selection bounds; one dropped Block item with damage 0; Tile canUpdate false; no custom NBT, Packet, logical Cable device, or recurring schedule.
- Runtime: place all 12 valid metadata combinations and at least two differently oriented instances together; inspect world model/texture/group order in low light; verify 2D item icon in inventory, hand, hotbar, and dropped item; activation with empty hand, Cable ItemBlock, and another item; unit collision/selection; break/drop; save/rejoin and chunk unload/reload; F3+T. Confirm physical Gray Cable presentation without logical topology.
- Option 1 runtime acceptance: observe exactly one server-side placement update request after the metadata write, inherited delay 10/default priority 0, no client-side duplicate queue, callback no-op, no recurrence, and possible pre-dispatch vanilla TileTicks persistence/consumption. Do not treat this as Tile ticking or fail solely because the vanilla pending entry is saved.
- Manual Forge client visuals and GL isolation are PENDING MANUAL until observed. Unit tests or startup/handshake do not prove those visuals.

## ADR, unresolved items, and verification

ADR-002, ADR-003, and ADR-007 remain unchanged; no Proposed ADR is needed. The only explicit evidence uncertainty is the incoming emission before original obj3 rendering; the safe adaptation above is labeled inference. Malformed metadata recovery remains out of scope and requires a separate user decision if desired. There is no remaining decision blocking the bounded Tier B2 implementation under fixed Option 1.

No production build was run for this architecture-only package. Required verification before commit: git diff --check; git status must show only this ruling report. Do not merge or push. No production, test, resource, archive, ADR, ACTIVE, or user-owned file is changed.
