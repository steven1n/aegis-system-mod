# Rendering and Asset Specification

## Current supported path

ASTER activeassetrevision nowformalREV6 (source83c8434/QA1136ba09aa), twoexactrootWhite meshes;
samev/vt/pose/bounds,onlysixgroup winding correction. Source/independent28/410PASS,nativepending.
Existingdisplay-collision/unitbase unchanged;0.015clearanceexperiment notactive. REV5 inputhash
notes elsewhere are historical and retained inprovenance, notcurrentmodel-file hash requirements.

ADR019 admits six clearly-labelled visual display Blocks for ASTER15/30 and currentSM2/SM3/
Tomahawk, solely by explicitUSER request. Textureless render uses neutral world lighting and
must isolate texture/active-unit/color/material/matrix state; exact-ground upright modelpose and
renderAABB derive from samegeometry, physicalunitbase separate. SameOBJ/cache, no item3D or
weapon business. Source36a06bd/QA109 independent27/409 locallyintegrated; old58OBJ unchanged,
twoexactASTERwhiteinputs added(total60). USER2026-10-09「通过」accepts sixdisplayhandoff overall,
QA110 oneentry/save/normalexit andlimitedstaticimages recorded; per-stepGL/F3T/rejoin/perf NOTRUN.

ADR018 implemented migration supersedes model-format/path rules only: uppercase exact-case OBJ
paths from `docs/model-migration/names.json`, current textures/namespace unchanged. CPU OBJ
adapter must retain exported per-corner normals, raw runtime UV (OBJ V flips once in Double),
group names including `$body`, block units and winding. Same GL list/cache/reload owners;
no Forge Face flat-normal/UV-inset substitution. Source1b51036/independentQA106 locallyintegrated,
28focused/405full/bitwise45-model parity PASS; nativevisual/GL/rotation/F3T/performance NOT RUN.
Below device-specific original MQO names remain historical provenance; current58 name mapping
is docs/model-migration/names.json. No runtime MQO parser/model files remain.

- UTF-8 OBJ is parsed into CPU-side groups, vertices, triangles, UVs, and normals.
- Converted vertices are already in Minecraft block units; runtime does not scale them again.
- Original UTF-8/Windows-31J MQO decoding is retained only in the offline conversion tool.
- `CustomModelLoader` caches parsed models by `ResourceLocation`.
- Display lists compile lazily on the render thread and are deleted on resource reload.
- `DirectionModelParallelLoad` isolates GL state, applies block direction, binds one normalized `asm:`
  texture, and delegates group rendering.

## Current device contract

World TESRs are registered for UYK43, UYK44, OPS-20, OPS-24B, OPS-28, SPS-49 and SPY-1D V5/V6.
OPS-28 and SPS-49 render moving groups with partial-tick shortest-arc interpolation. SPS-49 retains
its original scale. Render bounding boxes cover the actual multi-block visual extent.
ClearBoard Tier B2 is accepted as ENG-031 / QA-032; its bounded contract is below. Independent
automation and the later overall user product acceptance (2026-10-05) are separate evidence.

Handheld, inventory, and dropped block items use their original presentation. They use original
texture icons unless a specific accepted ADR records an evidence-backed original custom item
renderer. A new 3D MQO item renderer is out of scope unless the user explicitly changes this product
decision and the visual acceptance plan. ADR-006 is the Cable-only exception: metadata 0/1/2 use the
original small fixed `RenderBlocks` Cable segment in item contexts; this is not an MQO item model and
does not authorize item-render changes for other blocks.

## Thread and GL rules

CIWS R3 restoresworldplatform/projectile MQOparts andtexture withactualbusinesspath; noitem3D.
Originalobj0fixed/obj1yaw/obj2pitch1.5958pivot/obj3gunAng, nosecondmetadatawholeturn; flatblock
andammo icons unchanged. Original104attemptedfireparticlecalls/per-callsettings/randomness,
flare/dpy/scale/brightness/icon dynamics retained. Currentfire0..3provider avoidsoldsprites after
F3T; localSmokeatlas/DarkSmokeadditivebatch flush/GLsave-ownemit/draw/restore/callerrestart in
finally preservevanillabatch contract, notglobalEffectRenderer APIrewrite. Independentstatic13
binaryassetchecks+approvedJSON/source pass; GL/F3T/audio/visual/performance NOTRUN. SeeADR017,
frozenENG098+localparticlebatchdisposition andQA099-R3; runtimequalification stillrequired.

Accepted ADR-015 (2026-10-08) restores USC-42 presentation only with its functional local
endpoint/relay/power/status slice. Existing usc_42.mqo/wgb.png renderAll uses metadata facing,
not the device's raw yaw/pitch/power. Original flat asm:usc_42 icon, unit collision/drop and
render-only AABB (-.5,0,-.5)→(1.5,2,1.5); no animation/emission/item3D/assets/common loader change.
Registry preInit/client init boundaries stay unchanged. Implementation/QA/native evidence pending.

- Parsing may be CPU work, but no background thread calls OpenGL.
- Renderer methods push/pop matrix and relevant attribute state even when rendering throws.
- Do not leave color, texture, culling, blend, lighting, matrix, or display-list state leaking to other
  renderers.
- Resource reload disposes existing GL objects before cache clear/rebuild.
- Client rendering reads domain state; it does not mutate authoritative gameplay state.

## Asset rules

- Keep lowercase namespace/texture paths; model paths use exact ADR018 uppercase designation
  names. Historical MQO Windows material paths are provenance, never direct resource lookup.
- Case-sensitive file existence is part of acceptance.
- New assets require parse/decode audit count updates and a license/provenance check.
- ADR018 models use the source-faithful local OBJ adapter; unrelated Forge native OBJ is unchanged.
- Do not add render-only shells before the owning runtime Block/Tile/entity exists.

## Console visual-state contract (WP-M1-ARCH-001)

### Evidence basis and group ownership

The group names below are exact and case-insensitively matched by the loader. `[CONFIRMED]` Direct
asset parsing proves that `uyk_43.mqo` contains exactly `obj1`, `obj2`, and that `uyk_44.mqo` contains
exactly `obj1`, `obj2`, `obj3`; `ModelLoaderTest` audits those required sets. The original `ASM.jar`
bytecode proves which groups are rendered normally and which receive fixed light/material emission.
Human-readable group labels are necessarily `[INFERENCE]` because the MQO objects have only generic
names.

| Model/group | Geometry and visual role | Render rule |
|---|---|---|
| UYK43 `obj1` | `[CONFIRMED]` Full-height cabinet/body geometry; `[INFERENCE]` non-screen chassis and controls. | `[CONFIRMED]` Always render once with normal world/TESR lighting and `uyk4443.png`. |
| UYK43 `obj2` | `[CONFIRMED]` Upper front geometry (approximately y=111..146 cm, z=35..40 cm) sampling the display/keypad atlas; `[INFERENCE]` illuminated display/control face. | `[CONFIRMED]` Always render the geometry. Select normal light or the conditional emissive pass below; never hide it. |
| UYK44 `obj1` | `[CONFIRMED]` Main cabinet volume sampling one neutral atlas texel; `[INFERENCE]` structural core/back and sides. | `[CONFIRMED]` Always render normally. |
| UYK44 `obj2` | `[CONFIRMED]` Full-height front housing/trim sampling the neutral left side of the atlas; `[INFERENCE]` non-screen front enclosure. | `[CONFIRMED]` Always render normally. |
| UYK44 `obj3` | `[CONFIRMED]` Upper front geometry (approximately y=41..74 cm, z=32..35 cm) sampling nearly the full display/keypad atlas; `[INFERENCE]` illuminated display/control face. | `[CONFIRMED]` Always render the geometry. Use the emissive pass after client Tile initialization, independent of mode and connection. |

No group is a hidden/visible variant and there is no alternate screen texture. `[CONFIRMED]` Both
models bind the same `textures/models/uyk4443.png`; original behavior is a combination of fixed
lightmap coordinates and OpenGL material emission on the screen group. It does not switch texture,
toggle blending, multiply the model color, or omit geometry. An "off" screen therefore remains
visible under ordinary world lighting rather than becoming black or disappearing.

### Authoritative visual-state table

"Client-ready" means the Tile has a world and `CustomTileEntity.isInited` is true. This deliberately
keeps the first render before state requests conservative.

| Tile state | UYK43 `obj1` | UYK43 `obj2` | Evidence/decision |
|---|---|---|---|
| Missing/wrong Tile instance | not rendered | not rendered | `[CONFIRMED]` Current TESR type guard. |
| No world, not initialized, or otherwise unknown | normal | normal/off | `[INFERENCE]` Safe fallback: do not emit light before client state is usable. |
| `mode == None` | normal | normal/off | `[CONFIRMED]` Original bytecode. Invalid mode ordinals also decode to `None`. |
| `mode == SPY1`, Tile is not `TileUYK43_SPY1D` | normal | normal/off | `[CONFIRMED]` Original runtime type guard; mismatch is a transitional/invalid state. |
| `mode == SPY1`, `power == false` | normal | normal/off | `[CONFIRMED]` Original bytecode. |
| `mode == SPY1`, `power == true` and client-ready | normal | emissive: packed light `200`, emission RGBA `(0.5, 0.5, 0.5, 1.0)` | `[CONFIRMED]` Original bytecode. |
| Any other configured UYK43 mode and client-ready | normal | same emissive pass | `[CONFIRMED]` Original bytecode; connection state is not consulted. |

| Tile state | UYK44 `obj1`/`obj2` | UYK44 `obj3` | Evidence/decision |
|---|---|---|---|
| Missing/wrong Tile instance | not rendered | not rendered | `[CONFIRMED]` Current TESR type guard. |
| No world or not initialized | normal | normal/off | `[INFERENCE]` Safe fallback before the Tile lifecycle is ready. |
| Any initialized mode, including `None` and simple placeholder modes | normal | emissive: packed light `200`, emission RGBA `(0.8, 0.8, 0.8, 1.0)` | `[CONFIRMED]` Original bytecode has no mode, power, or connection branch. |

`[CONFIRMED]` UYK44 has no power field in its visual contract. `[CONFIRMED]` Cable connection state is
not a direct visual input for either console. In particular, UYK43 SPY-1D must read its authoritative
`power` property, not infer power from `isOperational`, connected radar count, or Packet 96 topology.
Other UYK43 modes remain emissive even when disconnected because that is the original behavior.

### Authority and synchronization

- `[CONFIRMED]` The server remains authoritative for mode and power under ADR-002.
- `[CONFIRMED]` UYK43/UYK44 clients request mode with existing Packet 72 (`RUYKMode`); the server
  replies with existing Packet 73 or 74, and client handlers replace/update the Tile on the client
  Minecraft thread.
- `[CONFIRMED]` SPY-1D power is already persisted under NBT key `power` and already synchronized by
  Packet 69 (`PowerMessage`), with Packet 71 (`RPowerMessage`) as the existing read request.
- `[CONFIRMED]` The active `TileUYK43_SPY1D` has a client-side `power` field and accepts Packet 69,
  but currently does not send Packet 71 during initial client Tile initialization. Therefore a client
  joining or loading a chunk after the last power change is not guaranteed to own the current value.
- `[CONFIRMED]` Implementation must restore the original client initialization request by sending one
  existing `RPowerMessage(this)` from `TileUYK43_SPY1D.initEntity()` on the remote world after calling
  `super.initEntity()`. Until the reply, the default `false` value produces the safe off state.
- `[CONFIRMED]` Existing `ServerPacketGuard` accepts Tile reads only within 64 squared blocks (8 blocks
  from the center). A client that initializes the Tile outside that radius can have its one-shot
  Packet 71 request rejected and remain safely off until a later authoritative Packet 69 broadcast.
  `[UNCERTAIN]` The normal visual impact outside interaction range has not been runtime-measured. This
  package does not authorize a wider read policy or a retry loop; either would require a separately
  bounded security/performance decision from the CEO.
- `[CONFIRMED]` No new packet, discriminator, payload field, NBT key, registry name, public API,
  persistent render flag, or cable-derived state is required or permitted.

### Fixed-light pass and GL restoration

`[CONFIRMED]` Packed light `200` means lightmap coordinates `(200f, 0f)`, using the 1.7.10 packed-light
split `(value & 0xffff, value ushr 16)`. Do not reinterpret it as `(200f, 200f)` or replace it with
full-bright `0x00F000F0`; visual modernization is outside this fidelity package.

The implementation must provide `modelLoader/FixedLightPass.kt` as one internal, client-only fixed-
light helper for the two UYK models, defaulting to packed light 200. The separately accepted ClearBoard
contract below adds its only other device caller and permits explicit packed light 160.
`[INFERENCE]` This is the smallest way to preserve
exception-safe GL ownership without changing the public model-loader API or other device renderers.
The helper and its callers must:

1. capture `OpenGlHelper.lastBrightnessX/Y` before the screen pass;
2. push at least `GL_LIGHTING_BIT`, `GL_CURRENT_BIT`, `GL_TEXTURE_BIT`, `GL_ENABLE_BIT`, and
   `GL_COLOR_BUFFER_BIT` before changing material/light state;
3. set `GL_FRONT_AND_BACK` / `GL_EMISSION` to the model-specific value and set the lightmap texture
   coordinates to the exact packed-light split;
4. render only the named screen group while retaining the already-bound `uyk4443.png`, white color,
   existing blend/cull/texture enable state, and current matrix;
5. in `finally`, restore the captured lightmap coordinates and pop the attribute state. Material
   emission must therefore be restored even when group rendering throws; explicit reset to black is
   allowed but not a substitute for exception-safe restoration;
6. leave matrix depth, active texture/binding, color, lighting/material, blend, cull, texture-enable,
   and `OpenGlHelper.lastBrightnessX/Y` exactly as observed on entry.

The existing outer `DirectionModelParallelLoad.render` matrix/attribute guard remains in force. This
package does not authorize changes to that shared base, display-list cache lifecycle, model assets,
textures, or renderers for any other device.

### Required implementation and QA evidence

- `[CONFIRMED]` Focused tests must cover the UYK43 decision table, UYK44 initialized/uninitialized
  rule, exact packed-light split `200 -> (200f, 0f)`, and the exact asset group sets already audited by
  `ModelLoaderTest`.
- `[INFERENCE]` GL state restoration and actual emission require runtime observation because unit tests
  do not create a trustworthy Forge/OpenGL context. QA must observe the accepted state matrix in a
  low-light scene, including joining/loading while SPY-1D is already powered, then reload resources.
- `[CONFIRMED]` Existing handheld, inventory, and dropped UYK item icons are not part of the TESR screen
  pass and must remain unchanged.

## ClearBoard Tier B2 accepted contract (ENG-031 / ARCH-029 / ARCH-030)

- `[CONFIRMED]` Canonical `asm:Clearboard` / `TileClearBoard` uses existing preInit registration and
  client init binding. The real placeable Tile owns original culling bounds; no business runtime,
  logical Cable ports, custom NBT, Tile ticking, GUI or invented behavior is added.
- `[CONFIRMED]` Original models are `cic_clearboard_01.mqo`, `_02.mqo`, `_03.mqo`, with shared
  `uyq_21_on.png`. Their exact groups are obj1/obj2/obj3. Valid metadata 0..11 selects index
  `metadata >> 2`; malformed 12..15 has no new fallback. Read live metadata for both facing and index,
  preserving the accepted KI-008 correction.
- `[CONFIRMED]` Pass order is obj1 ordinary, obj3 packed light 160, obj2 packed light 200 with material
  emission RGBA (.8,.8,.8,1). `[INFERENCE]` Explicit zero emission for obj3 is the accepted safe
  normalization; original first-call ambient emission remains UNCERTAIN. Fixed-light passes restore
  incoming attributes/lightmap on success or exceptions. UYK callers remain at default 200.
- `[CONFIRMED]` Device-local rendering reuses the unchanged internal direction guard; all three models
  preload via `CustomModelLoader`, then each render retrieves the selected model from that cache.
  No retained model array survives F3+T, no shared loader API/cache owner changes, and no item model
  is created. Block items retain the original `asm:cic_clearboard` texture icon.
- `[CONFIRMED]` Physical Gray/Black Cable arms may join based on original Gray signal declaration;
  White is not compatible. This is not logical connectivity or simulated power/communication.
- Unit/scope/asset tests and source audit are automated evidence. The product owner returned
  `成功 继续` after the eight-item runtime handoff on 2026-10-05; this is overall user acceptance,
  not eight individually recorded observations by QA. Instrumented WorldServer queue/TileTicks
  behavior and post-EULA dedicated-world startup remain NOT RUN. See ENG-031 and QA-032 reports.

## Passive EW Tier B2 accepted contract (ENG-034 / QA-035)

- Integrated source `3192bbd` restores canonical NOLQ2/TileNOLQ2, NORQ/TileNORQ1 and ORQ1/TileORQ1;
  original Block icons are `asm:nolq_2`, `asm:norq_1`, `asm:orq1`. No item renderer or asset changes.
- Original MQOs are `nolq_2_ecm.mqo` (obj1), `norq_1.mqo` ($body) and `orq_1.mqo` (obj1), sharing
  `textures/models/wgb.png`. RenderAll uses normal lighting, without invented emission or animation.
- Existing DirectionModelParallelLoad provides current live metadata, exception-safe transform,
  texture binding and reload-safe cache access. No retained per-device model survives reload.
- Original render-only bounds remain distinct from inherited unit collision/selection. White/Black
  physical Cable compatibility is presentation only; Gray-only arms do not join. No logical ports.
- User approved the named single placement update and existing dirty notification in ARCH-033;
  canUpdate=false prevents Tile ticking. Structural vanilla S35 does not persist enabled/channel.
- Independent JDK 8 focused/full automation passes (21/21, 218/218). The user returned `通过 继续`
  on 2026-10-05 after the runtime handoff; this is overall product acceptance, not per-item independent
  visual measurements. Actual WorldServer queue/vanilla TileTicks and post-EULA dedicated world
  remain NOT RUN; no new client launch or log is claimed by the acceptance record.

## Navigation antennas Tier B2 accepted contract (ENG-037 / QA-038)

- Integrated source `575faf6` adds canonical `STRBlock` / `TileSTR` and `TACAN` / `TileTACAN`,
  using original `asm:str_antenna` / `asm:tacan` Block icons. No item renderer or asset changes.
- Original world models are `str_antenna.mqo` (obj1 + obj2) and `tacan.mqo` (obj1), both rendering
  whole models normally with `textures/models/wgb.png`. No emission, rotation or channel branch.
- Unchanged DirectionModelParallelLoad provides live metadata, transform isolation and reload-aware
  lookup. Exact STR render AABB is `(-.655,0,-.655) → (.655,3,.655)`; TACAN is
  `(-.3,0,-.3) → (1.3,4,1.3)`. These are not physical collision/selection bounds; unit bounds remain.
- User `保留` on 2026-10-05 approves ARCH-036's named single placement schedule then existing
  dirty notification, not Tile ticking or new logical Cable membership. White/Black joins are physical
  only; Gray-only does not join. Both channels remain dormant and unpersisted.
- STR preserves original structural S35 action 1; TACAN preserves inherited null. Do not invent
  a common synchronization override. Neither adds custom NBT or an ASM packet.
- Implementation and separate independent QA-038 JDK8 focused/full pass 22/22 and 222/222.
  User `验证通过` on 2026-10-06 records overall product acceptance after runtime handoff, not
  independently observed or individually measured visuals. Real WorldServer queue/TileTicks and
  post-EULA dedicated world remain NOT RUN. No extra client launch or test run is claimed.

## BMD_L/BMD_R admitted presentation boundary (ADR-008)

ENG-044 b0929e7 and independent QA-045 f672043 are integrated with separate self/independent
focused26/26 and full229/229 automated PASS; overall USER `通过` on2026-10-06 records product
acceptance, not individual QA visual measurements. Historical independent NOT RUN matrix and
raw S35/queue/TileTicks/dedicated-world limits stay explicit in QA-045; no new client run is inferred.
Original left bmd_antenna_left.mqo(obj2), right
bmd_antenna_right_uhf.mqo(obj1) use whole-model/wgb normal-light rendering, no emission or angle
branch. Use unchanged DirectionModelParallelLoad/cache/reload path and original flat bmd_l/bmd_r
item icons, not a 3D item renderer. Both expanded render AABBs are(-.3,0,-.3)→(1.3,2.75,1.3),
distinct from unit collision/selection. Raw mutable/persisted angle does not make these models spin
or create a radar/communication capability. Existing OPS28/SPS49 interpolation remains untouched.

## NORA presentation boundary (ADR-009; integrated, user runtime pending)

Original whole nora_1.mqo/wgb world path and flat asm:nora_1 Block icon, no emission/visible motion/
item3D. Device-owned render AABB(-.5,0,-.5)→(1.5,2.1,1.5), ordinary unit physical bounds. Reuse
unchanged DirectionModelParallelLoad live metadata/exception-safe GL/reload-aware lookup behind
client init binding/preload. Real connected runtime must accompany renderer; no isolated shell.
USER accepts named architecture2026-10-06, not new game/visual acceptance. ENG053 source7ded50b/
independent QA054e9d62b1 are integrated, focused35/full244 PASS; live model/icon/facing/F3T and
other-device manual visual regressions still NOT RUN. No17-device visual PASS inferred from tests.

Subsequent USER `通过验收 继续`2026-10-06 accepts QA055 four-part handoff overall;17 accepted
TESRs/catalog29/46, not individually agent-observed visuals. Independent old NOT RUN rows retained.

## UYQ21 admitted world presentation (ADR011; automated candidate, runtime pending)

Integrated64ccc40 binds real UYQ21 to original uyq_21.mqo and on/off model textures, normal obj2
then obj3 at light200/emission(0,.6,.9,1); requested original obj1 is absent, no fabricated group.
Use unchanged live-metadata/transform/reload/FixedLightPass owners. Original flat cic_fire_control
item icon remains, no MQO item model. Expanded render AABB is not unit Block collision. Five original/
current/packaged assets match; native appearance/GL/F3T/other-device visual regression stays NOT RUN.
Far first-loaded state can remain OFF under existing71 range; verified window-open state snapshot
does not claim a general far-view world fix. Candidate18TESRs is not18 live observed visuals.

## Acceptance matrix (automated versus runtime)

UYQ21 QA071 overall USER `通过`2026-10-07 accepts the bounded model/icon/facing/F3T handoff;
no individually measured or agent-observed GL/visual results supplied. Initial candidate limitations
above describe the automatic-only phase; multiplayer/packet timing/performance remain unqualified.

| Area | Automated | Runtime |
|---|---|---|
| OBJ syntax/geometry/groups | all58OBJ parse, expected groups present;45source models match bitwise | newOBJ native startup/visual matrix NOT RUN |
| Textures | all declared model PNGs decode | no missing-texture fallback |
| Orientation/scale | transform helper tests where practical | four directions and model bounds observed |
| Rotation | normalization/wrap tests | motion is smooth and stops/starts with accepted state |
| Reload | cache lifecycle tests where practical | reload emits no GL error or stale geometry |
| Item views | registration/non-regression review | original texture icons visible in inventory/hand/drop |
