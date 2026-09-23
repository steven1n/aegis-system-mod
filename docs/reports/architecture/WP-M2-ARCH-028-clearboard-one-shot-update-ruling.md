# WP-M2-ARCH-028 — ClearBoard one-shot Block update ruling

**Ruling status:** Evidence review complete; ClearBoard Engineering is **BLOCKED pending USER/CEO decision** on the Tier B2 tick boundary.

**Checkout:** `codex/wp-m2-arch-028`, based on `73b47d3d69db1fa1a2c3775c9a2646aeb8ea1fe1`.

## Conclusion

Original `BlockClearBoard.func_149689_a` writes placement metadata and then schedules one vanilla Block update. This is not a TileEntity tick, recurring service, or global tick owner. It is also not literally a no-op at scheduling time: the server World may queue one update for ten world ticks later (priority 0), and a pending entry can be serialized in the vanilla chunk `TileTicks` list. When dispatched, however, the callback resolves to the inherited `Block.updateTick`, whose implementation is empty; ClearBoard declares no override. The callback therefore has no mod/game-state effect evidenced here.

Faithfully retaining the call conflicts with the adopted Tier B2 contract's unqualified tick wording: `WP-M2-ARCH-023` says Tier B2 forbids ticking, and `CAT-ENG-PROP-1` accepts no tick. ADR-007 itself specifically forbids a ticking service. This one-shot vanilla Block update is not a TileEntity tick or a service, but the evidence does not authorize interpreting the CAT contract narrowly or treating the queue/save effect as nonexistent. Omitting it avoids the scheduled update and any corresponding vanilla `TileTicks` entry, but is a confirmed difference from original placement bytecode. **Do not implement either choice until USER/CEO resolves this boundary.** No ADR was created or amended; ADR-007 remains accepted and unchanged.

## Evidence

- **CONFIRMED — Original call and ordering.** Archive source and note: `ASM-Recovere/decompile_clean/asm/machineI/cicClearBoard/BlockClearBoard.kt:35-50` and `ASM-Recovere/reading_material/machineI__cicClearBoard/BlockClearBoard.md`, placement method. `javap -p -c -v` on `ASM-Recovere/original/ASM.jar` class `com.gitlab.minecraft_defense_force.asm.machineI.cicClearBoard.BlockClearBoard` confirms `World.func_72921_c(x,y,z,metadata,2)` is invoked first, followed by `World.func_147464_a(x,y,z,this,tickRate(world))`. Bootstrap arguments identify `func_72921_c`, `func_149738_a`, and `func_147464_a`; MCP mappings name these `setBlockMetadataWithNotify`, `Block.tickRate`, and `World.scheduleBlockUpdate`. The method has no `isRemote` branch.
- **CONFIRMED — Accepted BO-027 cross-check.** The source map integrated on active `main` at `c81f9b2`, `docs/reports/evidence/WP-M2-BO-027-tier-b2-clearboard-source-map.md:21-22,47-50`, independently confirms the placement/bootstrap mapping and correctly leaves inherited scheduled-callback behavior open pending mapped superclass evidence. This ruling resolves that open question with the Forge/Minecraft 1.7.10 Block/WorldServer bytecode listed below; BO-027 is corroboration, not implementation authorization.
- **CONFIRMED — Delay and priority.** The original Block has no `tickRate` override (`javap -p` method inventory). Forge/Minecraft 1.7.10 `Block.tickRate(World)` returns `10`. `WorldServer.scheduleBlockUpdate(x,y,z,block,delay)` delegates to `scheduleBlockUpdateWithPriority(...,delay,0)`. In the normal deferred path, WorldServer inserts a `NextTickListEntry` due at world total time plus the delay, with priority 0. Its immediate-update branch may dispatch the callback synchronously when engine conditions allow; the target callback is still empty.
- **CONFIRMED — Side dispatch.** The original placement method itself has no side guard. The base `World.scheduleBlockUpdate` implementation is empty; `WorldServer` overrides it with the queueing implementation. `WorldClient` extends `World` and declares no scheduling override. Thus the scheduling side effect is on a server `WorldServer`, not a duplicate client queue. This does not claim that this review independently traced every caller of `onBlockPlacedBy`.
- **CONFIRMED — Callback target.** `BlockClearBoard` source and original-class `javap -p` list no `updateTick` override. In Forge/Minecraft 1.7.10 `Block.updateTick(World,int,int,int,Random)` immediately returns, and default `Block.tickRate(World)` returns 10. WorldServer's scheduled-update dispatch invokes `Block.updateTick` after the scheduled time if the block at the coordinates is still the scheduled Block.
- **CONFIRMED — Save representation.** Forge/Minecraft 1.7.10 `AnvilChunkLoader.writeChunkToNBT` obtains pending updates through `World.getPendingBlockUpdates` and writes their coordinates, remaining time, priority, and Block identity to the vanilla chunk `TileTicks` list. A ClearBoard entry can therefore affect a save made before dispatch; this uses vanilla scheduling persistence, not a new ClearBoard/custom NBT key or schema.
- **INFERENCE — Gameplay effect of callback.** Because the only applicable `updateTick` body is the inherited empty Block method, dispatch does not change ClearBoard metadata, Tile state, rendering, or Cable state. Queue creation/removal and possible vanilla `TileTicks` serialization remain real engine-visible differences if the call is omitted.
- **UNCERTAIN — Contract interpretation.** The accepted ADR forbids a ticking service; the adopted Tier B2/CAT contract uses broader “ticking” / “no tick” language. Neither text states whether a one-shot vanilla scheduled Block update is prohibited or whether the restriction means no Tile ticking/recurring device work. That interpretation is the sole blocker; no bytecode ambiguity remains for the disputed call.

## ADR and compatibility ruling

ADR-007, “Staged Original Creative Catalog,” remains **Accepted** and unchanged. Its own lifecycle clause bars a ticking service; the adopted `WP-M2-ARCH-023` / `CAT-ENG-PROP-1` contract says no ticking/no tick. The placement call adds no custom persistence field, protocol surface, registration, Tile ticker, or global owner, but does schedule a vanilla Block update. This report cannot decide whether that falls outside the adopted no-tick wording or create an exception. No Proposed ADR was created because this package is report-only and explicitly requires stopping for USER/CEO direction; if the decision changes the accepted boundary, commission a separate ADR/contract follow-up before implementation.

The decision is between:

1. **Interpret the restriction as no Tile/recurring ticking:** explicitly classify this one-shot vanilla Block update as outside the Tier B2 tick restriction, and preserve exactly one original `scheduleBlockUpdate` call after metadata write, with delay from inherited `tickRate(world)` (=10) and WorldServer default priority 0. No `updateTick` override or other ticking behavior is added. Confirm that its vanilla queue and possible `TileTicks` save entry are in scope. If that interpretation changes the accepted contract, issue an ADR/contract follow-up first.
2. **Keep the strict no-tick boundary:** omit the scheduling call and accept the bounded difference that no pending Block update / associated `TileTicks` entry is created. The metadata write and its flag remain unchanged.

## Engineering and QA handoff

**Engineering is blocked; no production or test file is authorized by this ruling.** After USER/CEO chooses an option, issue a follow-up Engineering package that applies only that choice to ClearBoard's placement method. The disputed behavior belongs only in the canonical ClearBoard Block placement path; it must not be moved to `TileClearBoard`, a global handler, a recurring tick, or a custom persistence/protocol path. Keep the existing metadata formula, flag `2`, Block/Tile identities, and all other ADR-007 restrictions unchanged. The full ClearBoard implementation scope remains governed by its separate accepted contracts.

**Conditional QA contract:**

- With option 1, verify placement writes metadata before exactly one server-side scheduled update request using delay 10 / default priority 0; client placement does not enqueue a second server-style update. Verify the inherited callback runs once after the eligible delay (or through the engine immediate path), changes no metadata/Tile/render/Cable state, and leaves no recurring work. Save/reload before dispatch and verify any pending record is only the vanilla `TileTicks` entry and is consumed once.
- With option 2, verify placement performs no ClearBoard scheduled-update request and creates no ClearBoard `TileTicks` entry; metadata replication, model variant/facing, save/reload identity, and Cable separation continue to pass.
- Either option must retain no custom Tile ticking, custom NBT, packet, GUI, new registration, or global tick owner. QA must not start until Engineering is dispatched and integrated.

## Verification and scope

- Original artifact: `ASM-Recovere/original/ASM.jar`, SHA-256 `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
- Forge/Minecraft evidence: Forge 1.7.10-10.13.4.1614 `forgeBin-1.7.10-10.13.4.1614-1.7.10.jar`, SHA-256 `fc244a6af72d8433bd38cd4eaa51e2cd48a6cc2c417936ec23730e59aac9c60d`; methods inspected with `javap -p -c`, mapping cross-check at `srgs/srg-mcp.srg`.
- ADR boundary cross-check: `docs/decisions/ADR-007-staged-original-creative-catalog.md` and `docs/reports/architecture/WP-M2-ARCH-023-creative-catalog-restoration-contract.md`.
- `git diff --check`: required at commit time. No production build was run; this is a documentation-only ruling.
- Only this report is in scope. No source, test, asset/resource, ADR, shared task document, or user-owned file is changed. No merge or push is authorized.
