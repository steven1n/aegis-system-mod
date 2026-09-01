# WP-M2-ARCH-014 — Cable 2D item icon repair

## Ruling

**ACCEPTED REPAIR — no ADR required.** `KI-009` is a local Forge `ItemBlock` icon-dispatch defect
exposed by the accepted world-only Cable renderer boundary. The smallest safe repair is an override
in `ItemBlockCable`:

```text
getIconFromDamage(damage) -> BlockCable.getIcon(0, getMetadata(damage))
```

It retains the existing 2D paths for inventory, first-person/third-person held items, and dropped
items. Do not change `CableWorldRenderer`, `CableRenderType`, `ASMClientProxy`, `RegistryBlock`,
textures, metadata meanings, or the accepted `shouldRender3DInInventory(false)` decision. Do not
restore the archive's 3D inventory renderer.

## Confirmed evidence

| Finding | Evidence |
|---|---|
| Current Cable handler: dynamic render ID, no-op inventory method, `shouldRender3DInInventory=false`. | `CableWorldRenderer.kt:16,55,57`; `ASMClientProxy.kt:37-38`. |
| Custom IDs enter the full 3D block-item route only if `RenderingRegistry.renderItemAsFull3DBlock(id)` finds a handler that returns true. | Forge 1.7.10 `RenderingRegistry.java:121-131`; `javap -p -c RenderingRegistry`. |
| `RenderBlocks.renderItemIn3d` delegates non-vanilla IDs to that Forge predicate; GUI, held-item, and dropped-item renderers branch on it before `renderBlockAsItem`. | `javap -p -c blm` (`RenderBlocks`) offsets 0-208; `bny` (`RenderItem`) GUI/drop branches; `bly` (`ItemRenderer`) held-item branch. |
| The normal GUI stack-icon path calls `Item.getIconFromDamage(stack.damage)`. The held-item render-pass path defaults to the same damage lookup. | `javap -p -c adb` (`Item`): `getIconIndex`, `getIconFromDamageForRenderPass`, `getIcon(ItemStack,int)`. |
| Inherited `ItemBlock.getIconFromDamage` first returns one cached `blockIcon`; only without it does it query Block side 1. It never passes damage to either query. | `javap -p -c abh` (`ItemBlock`), `getIconFromDamage`, offsets 0-22. |
| `ItemBlock.registerIcons` initializes that cache from the Block texture name. `BlockCable` sets its name to `asm:cable_0`, while separately registering all three icons and selecting by metadata in `getIcon`. | `javap -p -c abh`, `registerIcons`; `BlockCable.kt:29-30,121-126`; `cable_0.png`, `_1.png`, `_2.png`. |
| `ItemBlockCable` preserves subtype damage and name but has no icon override. Its unchanged registration uses the same item class. | `BlockCable.kt:129-137`; `RegistryBlock.kt:108`. |
| The archive used 3D Cable inventory rendering and had no item icon override. That history is not an allowed fix because the accepted current rule is 2D icons. | Archive `RenderCable.kt:55-69,171-175`, `ItemBlockCable.kt`; `rendering.md:19-20`; ADR-005:39-41. |

### Causal chain

```text
dynamic Cable render ID
  -> handler says “not a full 3D item”
  -> GUI / hand / drop use normal Item icon lookup
  -> inherited ItemBlock returns its cached blockIcon
  -> BlockCable cached texture name is asm:cable_0
  -> metadata 1 and 2 cannot select cable_1 / cable_2
```

This is `[CONFIRMED]`. The handler's no-op `renderInventoryBlock` is not called on the current 2D
branch and is not the defect. The current project registers no `IItemRenderer`; this is not a GL,
world-renderer UV, render-ID registration, texture-resource, or packet/lifecycle problem.

## Exact item-path contract

| Context | 2D path | Required result |
|---|---|---|
| Inventory, hotbar, creative | `ItemStack.getIconIndex` → `ItemBlockCable.getIconFromDamage` | damage 0/1/2 selects `cable_0/1/2`. |
| First- and third-person hand | `Item.getIcon(stack, pass)` → default render-pass lookup → same override | Identical `cable_0/1/2`; never call 3D block rendering. |
| Dropped `EntityItem` | `RenderItem` 2D fallback uses the stack icon after its 3D predicate is false | Identical `cable_0/1/2`; never call the world handler. |

`getMetadata(damage)` remains the normalization point. Invalid damages must be clamped exactly as
today before querying the Block. The override is client texture selection only: it may not mutate
the stack, world, Tile, topology, NBT, or server state.

## WP-M2-ENG-016 implementation contract

### Authorized scope

- `src/main/kotlin/mil/usn/asm/cable/BlockCable.kt`: add the client-side
  `ItemBlockCable.getIconFromDamage(damage)` override using the exact ruled delegation. Keep
  `getMetadata`, subtype names, and `BlockCable.getIcon` behavior unchanged.
- New `src/test/kotlin/mil/usn/asm/cable/CableItemIconTest.kt`: inject three distinct stub `IIcon`
  values through the existing registered-icon seam, then assert identity for damage 0, 1, and 2 and
  the existing invalid-damage clamp. The test must prove it bypasses `ItemBlock`'s one cached icon.

### Explicitly forbidden

- `CableWorldRenderer.kt`, `CableRenderType.kt`, `ASMClientProxy.kt`, `RegistryBlock.kt`, Cable
  topology/ports, Packet 96/99, NBT, registry names, models, and texture assets.
- Any `IItemRenderer`, 3D inventory method, `shouldRender3DInInventory(true)`, or change to world
  Cable components/collision/selection/communication.
- Any lifecycle, client/server authority, or public-contract change.

### Automated verification

Run under JDK 8:

```text
JAVA_HOME=<JDK_8> ./gradlew test --tests '*CableItemIconTest' --tests '*CableGeometryTest' --tests '*RegistryBlockTest'
JAVA_HOME=<JDK_8> ./gradlew clean test assemble --no-daemon
git diff --check
```

Focused tests must prove metadata-specific icon delegation and unchanged geometry/registration. The
clean suite must preserve client-only renderer isolation; a dedicated-server smoke must not load
`CableWorldRenderer` or an item-renderer class.

## WP-M2-QA-017 matrix

| Check | Pass condition |
|---|---|
| Inventory, hotbar, creative | White, Gray, Black show `cable_0`, `cable_1`, `cable_2` as flat icons. |
| First- and third-person hand | The same three distinct flat icons; no 3D Cable geometry or rotation. |
| Dropped stack | Each metadata variant retains its matching flat icon. |
| `F3+T` | The three correct icons survive atlas reload without a missing-texture fallback. |
| World regression | Mixed kinds, a junction, and UYK43/UYK44/SPY endpoints retain accepted geometry, collision, and communication. |
| Dedicated server | Startup/smoke succeeds without client renderer or item-renderer class loading. |

Automated tests cannot prove atlas pixels in all three runtime contexts. QA must record those visual
checks. If a wrong icon persists after the explicit override, preserve a screenshot and stack damage,
then escalate; do not add a speculative 3D renderer.

## Architecture status and verification

- **ADR:** not required. This is a local override enforcing an accepted presentation rule; it changes
  no public API, dependency, protocol, persistence, registry, lifecycle, or authority surface.
- **World rendering:** unblocked and unchanged. `renderInventoryBlock` remains irrelevant to the 2D
  branch and must remain a no-op.
- **Unresolved product decision:** none. Engineering implementation and QA visual evidence are the
  only remaining gates.
- Changed by this package: only this report. Forge source/bytecode inspection and all cited `javap`
  commands completed successfully. No client or production build was run.
- Worktree: shared `/Users/akiyama/IdeaProjects/Aegis-System-Mod`, branch `main`, HEAD
  `a9c31449a182f7b2f793de12802a7f764b43cc0c` at final verification (ahead of `origin/main` from
  prior integrated work). No production file was edited,
  staged, committed, merged, or pushed by this package.
