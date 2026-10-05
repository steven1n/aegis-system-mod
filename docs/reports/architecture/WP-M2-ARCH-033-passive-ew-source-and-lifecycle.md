# WP-M2-ARCH-033 — Passive EW trio source map and lifecycle gate

## Disposition

**ACCEPTED — USER APPROVAL RECORDED; implementation admitted under ENG-034.** Primary owner performed the
read-only architecture/evidence phase on 2026-10-05 after the ClearBoard product acceptance.
NOLQ-2/NORQ-1/ORQ1 are the next serialized CAT-ENG-PROP-2 batch in accepted ADR-007 / ARCH-023.
Original placement bytecode confirms that all three schedule one inherited Block update and notify
the existing Cable dirty owner. ARCH-023 explicitly limits the scheduling exception to ClearBoard.
Neither copying that exception nor deleting the original call is authorized silently.

On 2026-10-05 the user replied `可以` to the explicit narrow proposal below. This approves only
NOLQ-2/NORQ-1/ORQ1's original one-shot placement scheduling and existing Cable dirty notification,
including possible vanilla pending TileTicks. ARCH-023 is amended accordingly. No recurring work,
custom persistence, logical ports or business runtime is approved; STR/TACAN remain outside scope.

This audit was performed directly by the primary owner; no peer task or subagent was dispatched.
It is not an independent QA review and admits no new registration, model renderer or business path.

## Exact inputs and source/document map

Archive root: `/Users/akiyama/IdeaProjects/ASM-Recovere`. Active root:
`/Users/akiyama/IdeaProjects/Aegis-System-Mod`. For each device below, all four original `.kt` files
and all four matching studied `.md` notes were read. The notes sometimes list a method rather than
explain its body; original source plus bytecode, not the note alone, supplies the behavior evidence.

| Device | Exact source directory / class names | Matching note directory |
|---|---|---|
| NOLQ-2 | `decompile_clean/asm/machineO/nolQ2/{BlockNOLQ2,TileNOLQ2,NOLQ2Model,NOLQ2Renderer}.kt` | `reading_material/machineO__nolQ2/`, same four class names `.md` |
| NORQ-1 | `decompile_clean/asm/machineO/norq1/{BlockNORQ1,TileNORQ1,NORQ1Model,NORQ1Renderer}.kt` | `reading_material/machineO__norq1/`, same four class names `.md` |
| ORQ1 | `decompile_clean/asm/machineO/orq1/{BlockORQ1,TileORQ1,ORQ1Model,ORQ1Renderer}.kt` | `reading_material/machineO__orq1/`, same four class names `.md` |

Shared evidence: `decompile_clean/asm/ModAegisSystem.kt:305,307,308,411,413,414`,
`toolStruct/CustomTileEntity.kt`, `TickEventManager.kt`, `ASMCommonProxy.kt:38-40`,
`ASMClientProxy.kt:230-233`, `cable/serializer/ConnectionHandlerCommon.kt:76-78`, and
`original/ASM.jar` SHA-256 `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
BO-022 supports historical catalog admission but does not establish current implementation.
Live inventory finds no production classes/directories for these three devices and no references in
current `src/main`/`src/test`. Do not treat BO-022's older grouped stub category as an installed Tile.

## Confirmed presentation and structural facts

| Contract | NOLQ-2 | NORQ-1 | ORQ1 |
|---|---|---|---|
| Block registry / Tile ID | `asm:NOLQ2` / `TileNOLQ2` | `asm:NORQ` / `TileNORQ1` | `asm:ORQ1` / `TileORQ1` |
| Unlocalized name | `NOLQ-2,ECM` | `NORQ-1` | `ORQ1` |
| Original item icon, normalized current domain | `asm:nolq_2` | `asm:norq_1` | `asm:orq1` |
| Physical signal only | White | White | White |
| World MQO | `models/nolq_2_ecm.mqo` | `models/norq_1.mqo` | `models/orq_1.mqo` |
| World texture | `textures/models/wgb.png` | same | same |
| Render-only local AABB | `(-.5,0,-.5) → (1.5,2.3,1.5)` | `(-.1,0,-.1) → (1.2,2,1.2)` | `(-.5,0,-.5) → (1.5,2.3,1.5)` |
| Original structural/default fields | final `enabled=true` | final `enabled=true`; `netChannelNum=1` | final `enabled=true` |

All table entries are **CONFIRMED** by original source and relevant original class bytecode.
Registry constants/class pairings were independently read in original ModAegisSystem bytecode.
Block constructor uses iron BlockContainer, ASM creative tab and exact name/icon; flags are
non-normal/non-opaque/render type -1. No custom bounds, collision/drop, activation, tickRate or
updateTick override is declared. Unit physical Block bounds, vanilla activation/drop/ItemBlock and
Tile removal must be tested as inherited behavior, not inferred from the render AABB. A render
height of 2.3 is not authority to add multi-block collision/proxies.

Original `*Model.loadModels` loads exactly one MQO and binds wgb; `render(Tile*)` calls `renderAll`
once, with no device light/emission, animation or variant branch. Both method code and dynamic
BootstrapMethods confirm that dispatch. `*Renderer.func_147500_a` delegates to the device model,
and `loadModel` delegates the original preload hook. Current DirectionModelParallelLoad can provide
the existing exception-safe transform and reload-safe model lookup without changing a shared API.
Live metadata must preserve the accepted KI-008 multi-instance fix, not reintroduce Tile cache drift.

Original NORQ1 setter wraps with repeated `+40` while negative and `-40` while >=40; bytecode confirms
these loops and constructor default 1. No read/write NBT override exists in these Tiles. The field
is dormant under the accepted stage; do not introduce a channel GUI, persistent key or synchronization.
`enabled=true` is the original immutable field, not an invented power/connection status.

Original Tiles implement vanilla `getDescriptionPacket` / `onDataPacket`: write inherited Tile NBT,
construct S35PacketUpdateTileEntity with action 1, then read that NBT on receipt. Bytecode/bootstrap
targets identify `func_145841_b`, `func_148857_g`, `func_145839_a`. Neither enabled nor channel is
written by the device. Restoring this existing vanilla structural path needs no custom ASM packet ID
or new custom NBT. The current base does tick, so `canUpdate=false` is necessary bounded Tier B2 glue;
no initializer-dependent business behavior is needed by these original render methods.

## Confirmed placement sequence and the conflict

For each of `BlockNOLQ2`, `BlockNORQ1`, `BlockORQ1`, original
`func_149689_a(World,III,EntityLivingBase,ItemStack)` has the same sequence:

1. Compute `floor((yaw * 4f / 360f).toDouble() + 2.5) & 3` (float arithmetic before conversion).
2. Set that metadata using notify flag 2.
3. Call `World.func_147464_a(x,y,z,this,this.func_149738_a(world))` exactly once.
4. Call `TickEventManager.setUpdate()` exactly once and return.

**CONFIRMED:** original code offsets 0–32 compute facing; offset 51 invokes metadata Bootstrap #3;
offsets 68/73 invoke tickRate/schedule Bootstrap #4/#5; offsets 78–81 use the manager singleton and
Bootstrap #6 `setUpdate`. `javap -v` resolves the hidden invokedynamic names, not only their shapes.
No `updateTick` or `tickRate` override exists in these Blocks or BlockContainer. Version-matched
Block has `tickRate=10` and empty `updateTick`; WorldServer.scheduleBlockUpdate forwards with
priority 0. BO-028's class-level API provenance is supporting evidence, not whole-JAR equivalence.
Possible vanilla pending TileTicks persistence is an effect of preserving the server queue request;
no real queue/save instrumentation was performed in this documentation audit.

**CONFIRMED source boundary:** original manager routes setUpdate through its sided proxy; common
proxy dirties server, client proxy dirties server and client. Existing current manager.setUpdate
marks both needUpdate flags and coalesces work at its established phase; it does not register a new
device. Notification is not itself a logical port, a new recurring service or device tick owner.
The proposal below preserves the original call through this existing compatibility seam; it must
not change TickEventManager, graph algorithms, packets, audiences or server authority. A later test
must prove no new logical member/connection is introduced merely by setting a dirty flag.

**Contract conflict:** ARCH-023's ClearBoard clarification explicitly says it grants no exception to
NOLQ-2, NORQ-1 or ORQ1. Generic `继续` is not interpreted as acceptance of this newly discovered
extension. Original scheduling cannot be omitted as a supposedly harmless no-op: its pending queue
and possible vanilla save entry are different observable states even with an empty callback.

## User decision proposal (accepted 2026-10-05)

Recommended: authorize the three named devices' original single placement Block request, including
delay 10/priority 0/empty callback and possible vanilla pending TileTicks, followed by the evidenced
notification of the existing Cable dirty owner. Keep canUpdate=false; no new event bus, manager,
device update registration, ports, custom NBT, custom packets, gameplay or recurring callback.
This is a named extension only, not a general exception for STR/TACAN or Tier C.

After user acceptance, record the narrow ARCH-023 clarification and promote a bounded Engineering
package. ADR-007's ban on a ticking service/public capability/custom persistence remains intact.
If the user declines, defer these three devices; do not replace the original sequence silently.

## Engineering and QA boundary (ENG-034 / QA-035)

- Twelve device-owned Block/Tile/Model/Renderer files under active `machineO/nolQ2`, `norq1`, `orq1`.
- Exact three registry entries and client bindings/preloads in RegistryBlock and ASMClientProxy only.
- New `src/test/kotlin/mil/usn/asm/machineO/PassiveEwCatalogTest.kt`; bounded entries in
  RegistryBlockTest and ModelLoaderTest. No shared-base, Cable, network, asset or resource rewrite.
- Tests: exact identity/name/icon/creative manifest, all four facings including wrapped/negative yaw,
  metadata→single inherited scheduling→dirty notification, no tick registration/ports/custom NBT,
  structural vanilla packet behavior, dormant channel default/wrap, unit physical/render bounds
  separation, vanilla activation/drop and unchanged existing catalog/rendering.
- JDK 8 focused tests then `clean test assemble --no-daemon`; count XML and identify artifact hashes.
  Read-only QA after implementation freeze, preferably a clean worktree; no opportunistic fixes.
- Manual: creative visibility and 2D inventory/hand/drop icons, all three world models/four facings,
  coexisting instances, White/Black physical joins (not Gray-only), no logical communication claim,
  unit collision/drop, save/rejoin/chunk reload, adjacent UYK/SPY/rotating-radar regression and F3+T.
  Instrumented queue/TileTicks observations remain distinct from general product acceptance.

## Asset provenance and verification performed

Seven existing active assets compare byte-for-byte (`cmp`, exit 0 for each) with original JAR entries
under `assets/aegissystemmod/`. Current normalized assets are under `assets/asm/`:

| Asset | SHA-256 |
|---|---|
| `models/nolq_2_ecm.mqo` | `3b38fa9343d0977819dfef301248fd5f6411f993dbdd108dec96338d4e1d0b40` |
| `models/norq_1.mqo` | `a261c11bfff74376ad2d628914cec31853db5700e8a93bd0dee8b6f4ae3efedf` |
| `models/orq_1.mqo` | `acbaa4edf3dc6fc491cb415cb31dffe9e85b07f7782000cf37a1c85149179a15` |
| `textures/models/wgb.png` | `dbbf10747c8ec7caf2b4d05100cb960b51e4de4f8ea09e8576ea2945973a1bc0` |
| `textures/blocks/nolq_2.png` | `8c0c4a4ff52d375fded2aabb0bc21792b62f07d729c69ac1ed97047e2d93df05` |
| `textures/blocks/norq_1.png` | `a3f6643f5aa4528feb83514b1e39fd7855a405e54f272d32b47314de5f606384` |
| `textures/blocks/orq1.png` | `00493b89904645ea576b9f202bfb2fcdb04a7d4e9d4fd57d573ba848412b7715` |

Original `javap -p -c/-v` inspections of Blocks/Tiles/Models/registration and version-matched
Block/WorldServer completed exit 0. Source inventory found absent device paths (expected negative
lookup; no installed class inferred). Source/table count: three devices, twelve source files,
twelve notes, seven assets. No new tests or EW runtime checks ran; ClearBoard's 214/214 is prior
independent evidence, not an EW test result. Final owned-document diff check and protected-resource
hash review accompany integration. User resources and archive material are untouched. No push.
