# WP-M2-BO-019 — Original Cable item-renderer evidence

## Finding

The original Cable had two distinct client paths. Its inventory block presentation was a custom
`ISimpleBlockRenderingHandler` path that rendered a small three-dimensional square/cross-shaped
Cable block. Its handheld and dropped-item paths enter the same Forge full-3D decision and therefore
also reach that handler when the original handler is registered. This is not the same as a flat
`ItemStack` icon quad. The current rewrite intentionally uses the accepted 2D icon contract instead:
the current handler is world-only, its inventory method is a no-op, and its
`shouldRender3DInInventory` result is `false`; the current `ItemBlockCable.getIconFromDamage` maps
metadata to the Cable icon array.

Labels in this report mean: `CONFIRMED` is directly shown by current source, archive source, or
`javap -p -c`; `INFERENCE` is a call-path conclusion from confirmed branches; `UNCERTAIN` means the
available evidence does not establish the claim.

## Original Cable renderer

| Concern | Evidence | Result |
|---|---|---|
| Handler type and entry point | Archive `decompile_clean/asm/block/cable/RenderCable.kt:17`, class `com.gitlab.minecraft_defense_force.asm.block.cable.RenderCable` implements `ISimpleBlockRenderingHandler`; `renderInventoryBlock(Block, int metadata, int modelId, RenderBlocks)` is at `:64-68`. | **CONFIRMED** |
| Render-ID guard | `RenderCable.kt:64-67` compares `modelId` with `getRenderId()` and calls `renderCable` only on equality; `RenderCable.kt:175-177` returns `ModAegisSystem.Companion.getCableRenderId()`. | **CONFIRMED** |
| Exact inventory render arguments | `RenderCable.kt:65-66` calls `renderCable(block, renderer, metadata, 0.4F, 1.0F, 0.25F, 0.25F, false)`. Thus center/vertical start is `0.4`, total vertical extent is `1.0`, two horizontal widths are `0.25`, and axis swap is disabled. | **CONFIRMED** |
| Bounds and faces | `RenderCable.kt:23-61` sets bounds from the passed dimensions, translates by `(-0.5,-0.5,-0.5)`, draws all six faces, obtains each face icon through `renderer.getBlockIconFromSideAndMetadata(block, side 0..5, metadata)`, then translates back and resets bounds to `0..1`. | **CONFIRMED** |
| Material/texture metadata | Archive `decompile_clean/asm/block/cable/BlockCable.kt:259-268` registers exactly `aegissystemmod:cable_0`, `_1`, `_2`; `:271-280` returns `textures[type]` (fallback branch `textures[0]`) for block side/meta lookup. | **CONFIRMED**, with the archive source's `type <= textures.length` boundary retained as historical source evidence only. |
| Bytecode confirmation of inventory call | `javap -p -c -classpath original/ASM.jar com.gitlab.minecraft_defense_force.asm.block.cable.RenderCable` shows at bytecode offsets `17-43` the model-ID comparison and `renderCable` invocation with constants `0.4f`, `1.0f`, `0.25f`, `0.25f`, `false`. | **CONFIRMED** |
| 3D inventory flag | The same bytecode shows `shouldRender3DInInventory(int)` at offsets `0: iconst_1; 1: ireturn`. Archive source is `RenderCable.kt:171-173`. | **CONFIRMED** |
| Registration | Archive `decompile_clean/asm/ModAegisSystem.kt:446-453` allocates `CableRenderId` with `RenderingRegistry.getNextAvailableRenderId()` and registers `RenderingRegistry.registerBlockHandler(RenderCable())` on the client side. | **CONFIRMED** |

## Forge 1.7.10 call chain by context

| Context | Confirmed bytecode path | Cable consequence |
|---|---|---|
| Inventory GUI | `RenderItem.renderItemIntoGUI(FontRenderer, TextureManager, ItemStack, int, int, boolean)` in Forge 1.7.10 `javap -p -c` first calls `ItemStack.getItemDamage()` and `ItemStack.getIconIndex()` (offsets `0-10`), then tests `ItemStack.getItemSpriteNumber()` and `Block.getRenderType()` through `RenderBlocks.renderItemIn3d()` (offsets `12-31`). `RenderBlocks.renderItemIn3d(int)` delegates at offsets `204-208` to `FMLRenderAccessLibrary.renderItemAsFull3DBlock(int)`, which delegates to `RenderingRegistry.renderItemAsFull3DBlock(int)`. That method calls the registered handler's `shouldRender3DInInventory` (offsets `143-161`). On true, `RenderItem` calls `RenderBlocks.renderBlockAsItem`; its custom-render branch calls `FMLRenderAccessLibrary.renderInventoryBlock` at `RenderBlocks` bytecode offsets `3049-3056`, which delegates to `RenderingRegistry.renderInventoryBlock`. | **Original:** `true` selects the handler and reaches `RenderCable.renderInventoryBlock`; **current:** `false` selects the normal icon branch. **CONFIRMED** for each bytecode edge; the combined result is **INFERENCE**. |
| Hotbar / GUI icon branch | `ItemStack.getIconIndex()` bytecode is `getItem()` followed by `Item.getIconIndex(ItemStack)` (offsets `151-157` of `ItemStack`). `ItemBlock.getIconFromDamage(int)` bytecode ignores its integer argument and returns cached `field_150938_b`, otherwise `field_150939_a.getBlockTextureFromSide(1)` (offsets `38-50` of `ItemBlock`). | A flat ItemBlock icon is damage-independent unless the Item subclass overrides the icon method. The current override does; the original `ItemBlockCable` did not. **CONFIRMED**. |
| First-person hand | `ItemRenderer.renderItem(EntityLivingBase, ItemStack, int, ItemRenderType)` checks Forge `MinecraftForgeClient.getItemRenderer` first (offsets `65-108`), then checks ItemBlock plus `RenderBlocks.renderItemIn3d` (offsets `108-140`). The true branch calls `RenderBlocks.renderBlockAsItem` with `ItemStack.getItemDamage`; the false branch calls `EntityLivingBase.getItemIcon` and `ItemRenderer.renderItemIn2D` (offsets `204-367`). | No Cable-specific `IItemRenderer` registration was found. Original handler `true` therefore routes through custom block-as-item rendering; current handler `false` routes through the icon/2D branch. **CONFIRMED** edges; combined original/current context result **INFERENCE**. |
| Dropped item | `RenderItem.doRender(EntityItem,...)` checks ItemBlock and `RenderBlocks.renderItemIn3d` at bytecode offsets `220-253`; the true branch invokes block-as-item rendering. The false branch obtains `ItemStack.getIconIndex()` at offsets `797-803` and invokes `renderDroppedItem`, whose implementation calls `ItemRenderer.renderItemIn2D` at offsets `411-414`. | Original custom handler is selected by its `true` flag; current rewrite uses the normal icon path. **CONFIRMED** edges; combined context result **INFERENCE**. |
| Custom item renderer alternative | Forge `MinecraftForgeClient.registerItemRenderer(Item, IItemRenderer)` stores an item renderer by item identity; `getItemRenderer` returns it only if `handleRenderType` accepts the requested type. Search of current Cable registration found only `RenderingRegistry.registerBlockHandler(CableWorldRenderer())`, not `registerItemRenderer`. | No Cable custom `IItemRenderer` evidence in the current rewrite. **CONFIRMED** search result. |

The Forge bytecode establishes why `shouldRender3DInInventory` is relevant even though the method is
on `ISimpleBlockRenderingHandler`: `RenderBlocks.renderItemIn3d` delegates the custom render-ID
decision to `RenderingRegistry`, and `RenderBlocks.renderBlockAsItem` delegates the matching
custom render type to `renderInventoryBlock`.

## Original `ItemBlockCable` versus current rewrite

| Aspect | Original archive | Current rewrite | Assessment |
|---|---|---|---|
| Subtypes | `decompile_clean/asm/block/cable/ItemBlockCable.kt:8-21` enables subtypes with `func_77627_a(true)`; bytecode constructor offsets `12-17` calls the same method. | `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:129-132` sets `hasSubtypes = true`. | **CONFIRMED equivalent** |
| Damage to placed metadata | Original `ItemBlockCable.kt:8-11` returns the supplied damage from `func_77647_b`. | Current `BlockCable.kt:134` clamps to `0..CableKind.values().lastIndex`. | **CONFIRMED difference**, compatible for valid 0/1/2 variants. |
| Item name | Original `ItemBlockCable.kt:13-15` appends `ItemStack` damage. | Current `BlockCable.kt:139-140` appends clamped damage. | **CONFIRMED equivalent for valid variants** |
| Item icon override | Archive `ItemBlockCable` public bytecode methods are only `func_77647_b`, `func_77667_c`, and constructor (`javap -p`); no `getIconFromDamage` override exists. | Current `BlockCable.kt:136-137` overrides `getIconFromDamage` and returns `BlockCable.getIcon(0, getMetadata(damage))`. | **CONFIRMED difference** |
| Block icon table | Original `BlockCable.kt:259-294` and bytecode methods `func_149651_a`/`func_149691_a` provide three metadata icons. | Current `BlockCable.kt:119-126` registers `asm:cable_0..2` and selects by metadata. | **CONFIRMED logical correspondence** |
| Inventory handler | Original `RenderCable.kt:64-68` renders custom geometry; `shouldRender3DInInventory` is true. | Current `CableWorldRenderer.kt:16` is `Unit`, and `:55` returns false. | **CONFIRMED intentional path difference** |
| World handler | Original `RenderCable.kt:70-144` renders center, connected arms, endpoint extension and resets UV state. | Current `CableWorldRenderer.kt:18-53` renders topology-derived center/arms/extensions; `ASMClientProxy.kt:34-38` assigns the render ID and registers the handler. | **CONFIRMED current world registration/path; visual equivalence beyond listed geometry is not claimed** |

## Answer to the “small square display icon” question

The original `RenderCable.renderInventoryBlock` is not a flat icon callback. It is a custom block
inventory renderer with a compact, square/cross-like three-dimensional geometry and all six block
faces. Therefore the historical small square visual is consistent with the original renderer's
inventory presentation, not evidence that the original `ItemBlockCable` selected a different flat
icon per damage. **CONFIRMED** from the exact renderer constants and six-face calls; the descriptive
visual label “small square” is **INFERENCE** from those geometry bounds, not a screenshot or runtime
capture.

The current rewrite's small inventory/hotbar/hand/drop representation is a different, explicitly
accepted product path: `ItemBlockCable.getIconFromDamage` now supplies a metadata-specific 2D icon,
while `CableWorldRenderer` declines inventory 3D rendering. It can preserve the compact square
appearance of the texture, but it is not renderer-identical to the original custom inventory path.

## Uncertainties and limits

- **UNCERTAIN:** No original client runtime capture or rendered PNG was available in this package;
  the exact perceived pixel silhouette, lighting, and scale of the historical “small square” view
  cannot be proven from bytecode alone.
- **UNCERTAIN:** The archive decompiler's historical `type <= textures.length` boundary in
  `BlockCable.kt:271-293` is suspicious at the upper edge; this report does not reinterpret it, and
  valid Cable metadata 0/1/2 is sufficient for the renderer evidence.
- **CONFIRMED:** No claim is made that original 3D hand/drop output had a separate Cable model or
  an `IItemRenderer`; the evidence shows the Forge block-render decision and no Cable item-renderer
  registration. A separate custom-handler dispatch trace beyond the `RenderBlocks`/Forge bytecode
  edges would require a client runtime trace.

## Files changed and verification

Only the following file was created:

`/Users/akiyama/IdeaProjects/Aegis-System-Mod/docs/reports/evidence/WP-M2-BO-019-original-cable-item-render.md`

No production Kotlin, tests, resources, ACTIVE/ROADMAP/ADR files, or archive files were changed.

Commands and exit status:

```text
sed/nl/rg archive and current Cable sources                         exit 0
javap -p -c original/ASM.jar RenderCable/ItemBlockCable/BlockCable  exit 0
javap -p -c Forge 1.7.10 ItemBlock/ItemStack/RenderItem/ItemRenderer/RenderBlocks/RenderingRegistry/FMLRenderAccessLibrary  exit 0
git status --short --untracked-files=all (active repository)       exit 0; pre-existing resource statuses unchanged
git diff --check -- docs/reports/evidence/WP-M2-BO-019-original-cable-item-render.md
                                                                     exit 0; no whitespace diagnostic
```

The report is uncommitted and unpushed, as requested. No build or test was run.
