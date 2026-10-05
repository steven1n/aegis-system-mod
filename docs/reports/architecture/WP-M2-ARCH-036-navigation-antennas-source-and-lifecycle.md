# WP-M2-ARCH-036 — STR / TACAN source and lifecycle admission

## Disposition

**ACCEPTED — named user lifecycle approval recorded; ENG-037 admitted.** Primary owner performed
this read-only phase on 2026-10-05 after EW acceptance (`通过 继续`). ARCH-023 explicitly excludes
STR/TACAN from ARCH-033's scheduler exception. Generic continuation is not permission to override
that boundary; original placement calls cannot be silently omitted either. ADR-007 already admits
the exact catalog identities, not this newly reviewed exception. No code/test/registration changed.

The preceding conflict describes the original audit gate. On 2026-10-05 the user replied `保留`
to the explicit STR/TACAN proposal: preserve their original single placement schedule and existing
dirty notification, with no recurrence, communication business or custom persistence. ARCH-023 now
records this named exception. This decision admits ENG-037, not Tier C or another lifecycle owner.

No peer or subagent was dispatched; this is not independent QA. Primary runtime is inherited and
cannot be changed through subagent dispatch. Future optional agents remain Sol/Luna under AGENTS.

## Exact evidence map

Archive root `/Users/akiyama/IdeaProjects/ASM-Recovere`; active root
`/Users/akiyama/IdeaProjects/Aegis-System-Mod`. All eight sources and eight matching studied notes
were read completely. Short notes sometimes enumerate methods only; source and bytecode confirm
bodies, not a note title alone.

| Device | Clean `.kt` sources | Same-name studied `.md` notes |
|---|---|---|
| STR | `decompile_clean/asm/machineO/strAntena/{BlockSTR,TileSTR,STRModel,STRRenderer}.kt` | `reading_material/machineO__strAntena/`, same four names |
| TACAN | `decompile_clean/asm/machineO/tacan/{BlockTACAN,TileTACAN,TACANModel,TACANRenderer}.kt` | `reading_material/machineO__tacan/`, same four names |

Original `ModAegisSystem.kt:311,312,417,418` confirms registry/Tile identities; original
`toolStruct/CustomTileEntity.kt` establishes inherited behavior. ARCH-033 provides existing
manager/proxy seam evidence, not authority to generalize scheduling. Current registry/proxy/model/
Tile/Cable seams were reviewed. No current device class family is installed; older BO-022 stub
labels are historical, not present Tile ownership. Original `original/ASM.jar` SHA-256:
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.

## Confirmed device contracts

| Property | STR | TACAN |
|---|---|---|
| Block registry / Tile ID | `asm:STRBlock` / `TileSTR` | `asm:TACAN` / `TileTACAN` |
| Unlocalized name | `STR-antenna` | `TACAN` |
| Normalized original icon | `asm:str_antenna` | `asm:tacan` |
| World MQO / groups | `models/str_antenna.mqo`, obj1 + obj2 | `models/tacan.mqo`, obj1 |
| Texture / rendering | `textures/models/wgb.png`; renderAll once, normal lighting | same |
| Render-only local AABB | `(-.655,0,-.655) → (.655,3,.655)` | `(-.3,0,-.3) → (1.3,4,1.3)` |
| Original fields | enabled=true immutable; channel=1, repeated ±40 wrap | same |
| Physical signal | White; White/Black compatible, Gray-only not | same |
| Device description packet | S35 action 1, inherited Tile NBT/read | none; inherited null |

**CONFIRMED:** source and original Block/Tile/Model bytecode agree; actual MQO group names were
counted. Blocks are iron BlockContainer singletons, ASM tab, nonopaque/nonnormal/render type -1,
real Tile factories and hasTileEntity=true. No activation/bounds/collision/drop/tickRate/updateTick
override exists. Physical unit bounds and ordinary damage-zero ItemBlock/drop are inherited, not
tall visual bounds. Do not invent multiblock/proxies or recenter STR's original render AABB.

Both original setters repeatedly add 40 while negative and subtract 40 while >=40, confirmed by
bytecode; constructors set channel=1 and enabled=true. Neither device nor original base overrides
NBT read/write. Both channels stay dormant, unpersisted and unsynchronized; no GUI/logical ports,
power simulation or communication is admitted by this presentation slice.

STR `func_145844_m` writes inherited Tile NBT and creates S35 action 1; onDataPacket reads its
compound. Original BootstrapMethods resolves `func_145841_b`, `func_148857_g`, `func_145839_a`;
preserve original non-null network/packet arguments. TACAN declares neither method, and original
CustomTileEntity has no description-packet override. Version-matched TileEntity bytecode returns
null. Do not copy STR/NORQ's S35 into TACAN. This is bounded API evidence, not whole-JAR equivalence.

Model Bootstrap #7 for both resolves renderAll. No variant/animation/emission/state branch exists.
Existing direction/cache guards supply necessary current compatibility: live metadata (KI-008),
reload-safe model lookup and exception-safe GL isolation, with no shared API/cache change.

## Placement sequence and authority gate

Both original `func_149689_a` methods perform exactly:

1. `floor((yaw * 4f / 360f).toDouble() + 2.5) & 3` (float arithmetic before conversion).
2. Metadata write with flag 2.
3. One `World.scheduleBlockUpdate(x,y,z,this,tickRate(world))`.
4. One existing `TickEventManager.setUpdate()` notification.

**CONFIRMED:** separate JDK 8 `javap -p -c/-v` inspections of both Blocks show facing offsets 0–32,
metadata 51, tickRate 68, schedule 73, dirty notification 81. Each Bootstrap table resolves #3
`func_72921_c`, #4 `func_149738_a`, #5 `func_147464_a`, #6 setUpdate; targets are not guessed from
descriptor shape. Version-matched Block bytecode confirms delay 10 and empty inherited updateTick.
BO-028's accepted bounded class-level evidence supplies WorldServer priority-0 forwarding, without
claiming whole-JAR equivalence. Possible vanilla pending TileTicks is a scheduler save effect, not
a new device NBT key. Real queue dispatch/save/reload instrumentation was NOT RUN.

Current dirty notification marks the existing owner only, with no logical device/member insertion,
new tick phase, graph algorithm or protocol change. Both new Tiles require `canUpdate=false` because
the current base otherwise ticks business/init hooks. No recurrence/service is necessary.

**Requested user ruling:** retain the exact single placement schedule, including vanilla pending
queue/possible TileTicks, followed by existing dirty notification for STR/TACAN only. No continuous
Tile ticking, custom updateTick, device tick registration, new manager/ports/custom Packet/NBT or
business runtime. This does not admit Tier C or future devices. After approval, amend only the named
ARCH-023 boundary and promote ENG-037 → QA-038; ADR-007's prohibitions remain unchanged.

## Admitted implementation / QA scope (ENG-037 / QA-038)

Exactly thirteen paths, admitted by the named user approval above:

- Eight new files under active `src/main/kotlin/mil/usn/asm/machineO/`:
  `strAntena/{BlockSTR,TileSTR,STRModel,STRRenderer}.kt` and
  `tacan/{BlockTACAN,TileTACAN,TACANModel,TACANRenderer}.kt`.
- Exact two additions only in `registry/RegistryBlock.kt` and `proxy/ASMClientProxy.kt`.
- New `src/test/kotlin/mil/usn/asm/machineO/NavigationAntennaCatalogTest.kt`; bounded additions
  only in RegistryBlockTest.kt / ModelLoaderTest.kt. No other source/test/resource/archive edits.

Verify exact identity/icons/tab/factory; four facings/negative/wrapped/boundary yaw; metadata →
single delay-10 schedule → dirty flags, no logical members; unit physical bounds/drop versus exact
render AABBs; channels/defaults/original loops/no persisted fields; STR S35 structural roundtrip
versus TACAN null; non-ticking/common-side isolation, actual model groups and packaged SRG methods.
JDK 8 focused tests then `clean test assemble --no-daemon`, XML/exits/tasks/package hashes/path audit.
Independent QA starts only after implementation freeze, in a clean worktree.

Manual: both creative entries/original 2D icons; world models/four facings/multiple instances;
White/Black physical joins but not Gray-only; unit collision/selection/drop; save/rejoin/chunk reload;
F3+T and adjacent accepted-device regression. Real queue/TileTicks and post-EULA dedicated world
remain separate NOT RUN unless directly observed. No STR/TACAN build/runtime PASS exists yet.

## Asset provenance / verification

Five existing active assets match original JAR `assets/aegissystemmod/` bytes (`cmp`, exit 0 each).
No replacement or new resource is needed:

| Active `assets/asm/` path | SHA-256 |
|---|---|
| `models/str_antenna.mqo` | `c595a03bf533ea0f9c89fec9f81b1e4193129f13502936f43504e89ab535021e` |
| `models/tacan.mqo` | `76808e29d5bd5ed508a35866cba7d602436393d757e3af89b10f3298ef91dc98` |
| `textures/models/wgb.png` | `dbbf10747c8ec7caf2b4d05100cb960b51e4de4f8ea09e8576ea2945973a1bc0` |
| `textures/blocks/str_antenna.png` | `51acfd45806ed37f02cad8c3563f079251463330d3deaa51970801ac5d462cdc` |
| `textures/blocks/tacan.png` | `9f417e83325af4414a78083a6e8bdc6c21af3157edb895271d277237b67b8612` |

Original javap and bounded inherited TileEntity/Block checks exited 0; eight sources/eight notes/
five assets inventoried. Current-device negative lookup is expected, not a compiler defect. No
new tests ran: EW 218/218 is prior independent evidence, not this audit's result. Protected resource
hashes/staged cfg deletion unchanged; archive clean, no archive commit or remote push.

## Later implementation evidence — 2026-10-06

The preceding no-build statements describe this read-only architecture phase, not the later current
candidate. ENG-037 source `575faf6` and report-only independent QA-038 `bf78b70` were subsequently
fast-forward integrated to main. Separate implementation/QA JDK8 focused 22/22 and full 222/222
pass; exact path/source/package/common-side audits pass. Product runtime remains PENDING MANUAL;
real queue/TileTicks and post-EULA dedicated world remain NOT RUN. No audit evidence is promoted
to runtime proof. See ENG-037 / QA-038 reports and BUILD_STATUS for current package identity.
