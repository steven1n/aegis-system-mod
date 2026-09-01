# WP-M2-BO-015 — Cable item icon and Forge call-path inventory

## Scope and evidence labels

This is a mechanical inventory for CTO/Engineering. It makes no architecture or product decision.
`CONFIRMED` means directly present in current source, Git object, or Forge bytecode/API output;
`INFERENCE` means a call relationship reconstructed from those direct facts; `UNCERTAIN` means
the available source/bytecode does not establish the claim.

Compared points:

- pre-continuity baseline: `706518d` (`docs(m2): accept SPY repair and require evidence-first restoration`);
- `83c1daa` (`fix(cable): align SPY visual signal with topology`), whose ancestry includes
  `cd0c1ee` (`feat(cable): restore continuous world connections`);
- current main at inspection: `b5a79d27cb6400d0598a0ba8b4d3096f0c295eb0`;
- archive source under `/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/`.

## Texture inventory

| Metadata | Current path | SHA-256 | Git blob at 706518d / 83c1daa / current | Result |
|---:|---|---|---|---|
| 0 White | `src/main/resources/assets/asm/textures/blocks/cable_0.png` | `11e01710dfb4bcd5084b15d36ca33a3b81cb60db453876b30d33ef8356a36121` | `7816799ef142d7c6b44adab2106a417a257f6af5` / same / same | CONFIRMED unchanged |
| 1 Gray | `src/main/resources/assets/asm/textures/blocks/cable_1.png` | `e09dba954fe5ae85fd223cb514ad36bf50a13f8f486b8f39eda1692068b4da19` | `c19e0319cd2f0aa58d40de1a21b79700127dabbe` / same / same | CONFIRMED unchanged |
| 2 Black | `src/main/resources/assets/asm/textures/blocks/cable_2.png` | `b4aeeb255ea59e05b6dd1dd558952989cbfa3dcfc35d9cca4d30c62260f679c8` | `b74d5c9ff94bdd3ec4ce73bf1bde6ef503e991a4` / same / same | CONFIRMED unchanged |

Current icon registration is `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:65-72`:
`registerBlockIcons` registers `asm:cable_0`, `asm:cable_1`, and `asm:cable_2`; `getIcon` selects
by metadata. `getSubBlocks` at `BlockCable.kt:60-63` exposes exactly three `ItemStack` variants.

## ItemBlock metadata and icon call paths

| Concern | Current source | Archive source | Finding |
|---|---|---|---|
| Item subtype enablement | `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:75-78` sets `hasSubtypes = true` | `/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/block/cable/ItemBlockCable.kt:8-20` calls the equivalent `func_77627_a(true)` | CONFIRMED equivalent |
| Damage → metadata | `BlockCable.kt:80` clamps to `0..CableKind.lastIndex` | archive `ItemBlockCable.kt:8-11` returns the supplied damage unchanged | CONFIRMED current adds safe clamping; no metadata meaning changed for 0/1/2 |
| Item unlocalized name | `BlockCable.kt:82-83` appends clamped item damage | archive `ItemBlockCable.kt:13-15` appends `ItemStack` damage | CONFIRMED equivalent for valid metadata |
| Creative inventory entries | `BlockCable.kt:60-63` creates one stack per `CableKind` | archive `BlockCable.kt:67-73` adds stacks 0, 1, 2 | CONFIRMED three variants |
| Item icon provider | ItemBlock delegates to block; `BlockCable.getIcon` at `BlockCable.kt:70-72` | archive `BlockCable.kt:259-294` supplies metadata icons | CONFIRMED icon path |
| Handheld/inventory/drop policy | Current architecture requires original texture icons | `ARCHITECTURE.md:62-64`; `docs/specifications/rendering.md:31-39`; ADR-005 decision section | CONFIRMED accepted 2D rule; no current evidence authorizes a 3D item renderer |

## Forge world-render and item-render call paths

### Current world path

| Call point | Evidence | Role |
|---|---|---|
| Block render ID | `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:46-47` returns `CableRenderType.id`; `CableRenderType.kt:1-6` owns mutable ID | Block-to-renderer discriminator |
| ID allocation/binding | `src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt:34-39` calls `RenderingRegistry.getNextAvailableRenderId()` then `registerBlockHandler(CableWorldRenderer())` | Client-only Forge binding |
| Renderer ID | `src/main/kotlin/mil/usn/asm/cable/client/CableWorldRenderer.kt:15,55-57` implements `ISimpleBlockRenderingHandler` and returns same ID | Forge dispatch target |
| World geometry | `CableWorldRenderer.kt:18-53` calls `CableGeometry.shapeAt`, renders center/arms, and endpoint extensions | World-only 3D block geometry; item method is intentionally no-op |
| Geometry/collision source | `src/main/kotlin/mil/usn/asm/cable/CableGeometry.kt:14-151`; Block methods `BlockCable.kt:49-88` | Shared local shape, collision boxes, selection envelope and ray trace |
| Texture for endpoint component | `CableWorldRenderer.kt:89-92` `IconDelegatingCableBlock.getIcon` delegates to Cable metadata icon | Unregistered helper only; not an item or world identity |

### Forge API bytecode entry points

`javap -p` against Forge 1.7.10 `forgeBin-1.7.10-10.13.4.1614-1.7.10.jar` confirmed:

| Forge class/API | Confirmed methods |
|---|---|
| `cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler` | `renderInventoryBlock(Block,int,int,RenderBlocks)`, `renderWorldBlock(IBlockAccess,int,int,int,Block,int,RenderBlocks)`, `shouldRender3DInInventory(int)`, `getRenderId()` |
| `cpw.mods.fml.client.registry.RenderingRegistry` | `registerBlockHandler(ISimpleBlockRenderingHandler)`, `registerBlockHandler(int,ISimpleBlockRenderingHandler)`, `getNextAvailableRenderId()`, `renderWorldBlock(...)`, `renderInventoryBlock(...)`, `renderItemAsFull3DBlock(int)` |
| `net.minecraft.client.renderer.entity.RenderItem` | `renderItemIntoGUI(...)`, `doRender(EntityItem,...)`, `renderIcon(...)` |
| `net.minecraft.client.renderer.ItemRenderer` | `renderItem(EntityLivingBase,ItemStack,int)`, `renderItem(...,IItemRenderer$ItemRenderType)`, `renderItemInFirstPerson(float)` |
| `net.minecraft.client.renderer.RenderBlocks` | `renderBlockByRenderType(...)`, `renderStandardBlock(...)`, `setRenderBounds(...)` |

The Forge API confirms three relevant custom-render consumption points: (1) the Block's render ID,
(2) `RenderingRegistry`'s ID-to-handler dispatch, and (3) the handler's world/inventory methods.
The current Cable handler implements world rendering but `renderInventoryBlock` is a no-op and
`shouldRender3DInInventory` is false (`CableWorldRenderer.kt:16,55`). Therefore the item path remains
the normal `ItemBlock`/icon path; no current evidence shows `RenderItem` or `ItemRenderer` invoking
`CableWorldRenderer` for a Cable item.

## Original 3D renderer versus accepted current item rule

| Aspect | Original archive | Current accepted behavior |
|---|---|---|
| World Cable geometry | `.../decompile_clean/asm/block/cable/RenderCable.kt:64-145` renders center, six-direction arms, and endpoint extension | `CableWorldRenderer.kt:18-53` renders equivalent world-only geometry from `CableGeometry` |
| Inventory renderer | Archive `RenderCable.kt:64-68` calls `renderCable(...)` for the custom ID, producing a 3D inventory block | Current `CableWorldRenderer.kt:16` is no-op; `shouldRender3DInInventory` is false at line 55 |
| Item/hand/drop rendering | Archive `ItemBlockCable` keeps subtype metadata; custom renderer was available through Forge inventory dispatch | Current item uses `ItemBlockCable` subtype metadata and block icons; architecture/rendering rules require original 2D icons |
| Texture source | Archive `BlockCable.kt:259-294` registers three icons and archive renderer uses block/dummy-block icons | Current `BlockCable.kt:65-72` registers same three logical paths; current endpoint helper delegates icons only for world geometry |
| Renderer state | Archive renderer mutates `RenderBlocks` UV rotation and resets it per arm (`RenderCable.kt:88-162`) | Current renderer snapshots/restores bounds, UV rotations and override texture (`CableWorldRenderer.kt:28-52,94-118`) |

The difference is therefore intentional and bounded: current world Cable geometry is custom 3D,
while current inventory/hand/drop Cable presentation is the accepted 2D icon path. This inventory
does not decide whether that product rule should change.

## Git change comparison

| Point | Cable item/icon facts | Custom render facts |
|---|---|---|
| `706518d` | `BlockCable.kt:60-83` already had three metadata variants, icon registration and subtype ItemBlock behavior; all three texture blobs were present | No `CableGeometry`, `CableWorldRenderer`, `CableRenderType`, Cable `getRenderType`, or client block-handler registration; center bounds were `0.35..0.65` |
| `83c1daa` ancestry | Same three texture blobs; no asset change in `git diff 706518d 83c1daa` | `git diff 706518d 83c1daa` shows `BlockCable` geometry methods, `CableGeometry`, `CableRenderType`, `CableWorldRenderer`, `ICableConnectableTile` extension member, and `ASMClientProxy` binding added through the continuity commits |
| Current `b5a79d2` | Same texture hashes/paths and three metadata item variants | Same continuity renderer path plus ADR-005/alias integration; no item 3D renderer path added |

## Root-cause candidates (no ruling)

1. If a Cable item appears blank or unexpectedly 3D, the evidence points first to metadata-to-icon
   dispatch (`ItemBlockCable.getMetadata` → `BlockCable.getIcon`), Forge `RenderItem`/`ItemRenderer`
   selection, or an asset lookup mismatch. The three current PNG hashes and icon paths are stable
   across the compared commits.
2. If world Cable geometry is absent, the relevant call path is client-only
   `ASMClientProxy.callRegisterRenderer` → `RenderingRegistry.registerBlockHandler` →
   `CableWorldRenderer.renderWorldBlock`; `706518d` lacks this path, while current main contains it.
3. If inventory rendering unexpectedly invokes the custom handler, that would conflict with current
   `renderInventoryBlock = Unit` and `shouldRender3DInInventory = false`; this is a verification
   candidate, not a confirmed defect.
4. No evidence in this inventory supports changing texture files, metadata meanings, registry names,
   or the accepted 2D item rule.

## Uncertainties

- The available Forge `javap` API output establishes public entry points, not every internal caller
  branch in obfuscated Minecraft rendering code; exact runtime dispatch order for a specific GUI,
  hand, or dropped-item context is `UNCERTAIN` without a client trace.
- Archive `RenderCable` is decompiled historical source. Its inventory 3D behavior is directly
  represented in that source, but archive bytecode was not used to adjudicate unrelated control flow.
- This report does not perform runtime/client verification and does not claim visual output beyond
  the source and API call paths listed above.

## Files changed and verification

Only this report was created:

`docs/reports/evidence/WP-M2-BO-015-cable-item-icon-inventory.md`

User-owned resource changes in the active repository were not opened, modified, added, or staged
by this package. No production code, tests, assets, shared task documents, ADRs, or archive files
were changed. No build or client command was run.

Commands and results:

```text
git show / git diff / rg / nl -ba source and archive searches       exit 0
sha256sum three current Cable PNGs                              exit 0
javap -p Forge RenderItem/ItemRenderer/RenderBlocks/RenderingRegistry exit 0
git diff --check -- docs/reports/evidence/WP-M2-BO-015-cable-item-icon-inventory.md
  exit 0 for the new report's tracked-diff check; no whitespace diagnostic
git status --short -- user resource paths                             exit 0; pre-existing statuses unchanged
```

The report remains uncommitted and unpushed, as required.
