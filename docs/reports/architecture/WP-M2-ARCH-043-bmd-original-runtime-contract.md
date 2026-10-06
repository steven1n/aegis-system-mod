# WP-M2-ARCH-043 — BMD_L/BMD_R source-faithful runtime contract

## Disposition and authority

**ACCEPTED CONTRACT, USER `继续` AFTER NAMED ADR-008 HANDOFF**, 2026-10-06.
User `同意 继续` accepts BMD-first contract preparation after ARCH-042; it does not accept an
unseen registry/NBT/lifecycle ADR. The subsequent USER `继续`, after presentation/link of ADR-008,
accepts that exact named decision and clears ENG-044 admission. This is architecture acceptance,
not product/runtime acceptance; original proposal evidence below is retained. Engineering and
independent QA remain separate, with no authority for another Tier C device or remote push.

Baseline main `d97140e`; archive clean main `5b34b25`. Original ASM.jar SHA-256:
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
Both accepted BMD entries are still absent; accepted catalog stays26/46 logical entries /28 stacks.

## Evidence correction — validate is not a Block cache refresh

`[CONFIRMED]` Earlier BO-040/ARCH-042 correctly found the invoke-special symbol but incorrectly
called `func_145829_t` updateContainingBlockInfo. The version-matched `srg-mcp.srg` row19249 maps
it to **TileEntity.validate()**; row9686 maps **func_145836_u** to updateContainingBlockInfo.
Original CustomTileEntity.func_145829_t delegates to vanilla validate. Forge TileEntity.validate
sets `tileEntityInvalid=false`; updateContainingBlockInfo instead clears Block/metadata caches.
These are not interchangeable. The earlier reports receive an attributed correction, not a silent
new code change. It does not change their18-entry evidence scope or any accepted runtime result.

Verified Forge artifact:
`/Users/akiyama/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/forgeBin-1.7.10-10.13.4.1614-1.7.10.jar`,
SHA-256 `2507fd54ec59ffa40712205274dac2dedc0579b8a3112daeb8e2e76e4d5b584c`.
Mappings are in its sibling `srgs/srg-mcp.srg`; current bytecode was directly inspected, not just
inherited from BO-028. Missing NBT float/Boolean behavior also comes from this artifact, not guesses.

## Exact original source ↔ study ↔ candidate ownership

Archive source paths below are relative to `ASM-Recovere/decompile_clean/asm`; notes relative to
`ASM-Recovere/reading_material`. All nine BMD source/notes were read. Original rotation-base notes
are absent; the method study below fills the missing map in this active report without editing archive.

| Source / methods | Studied document | Candidate owner / consequence |
| --- | --- | --- |
| machineO/bmd/TileBMD.kt:8–12, interface/base | machineO__bmd/TileBMD.md | New machineO/bmd/TileBMD.kt; White physical interface, no logical ports |
| machineO/bmdL/BlockBMDL.kt:19–75, constructor/getInfo/placed/break/factory/render flags | machineO__bmdL/BlockBMDL.md | BlockBMDL.kt; exact rock material, names, metadata and one-shot callbacks |
| machineO/bmdRUHF/BlockBMDR.kt:19–75, same named callbacks | machineO__bmdRUHF/BlockBMDR.md | BlockBMDR.kt; separate original identity/icon, same verified callback order |
| machineO/bmdL/TileBMDL.kt:13–29, info/init/render AABB; JAR constructor omitted by text | machineO__bmdL/TileBMDL.md | TileBMDL.kt; 18f construction, init dirty→validate, original AABB |
| machineO/bmdRUHF/TileBMDR.kt:13–29, same methods and omitted constructor | machineO__bmdRUHF/TileBMDR.md | TileBMDR.kt; same complete state, separate class |
| machineO/bmdL/BMDLModel.kt:19–36, load/render/renderB | machineO__bmdL/BMDLModel.md | BMDLModel.kt; whole left MQO/wgb, no angle-dependent animation |
| machineO/bmdRUHF/BMDRModel.kt:19–36, load/render/renderB | machineO__bmdRUHF/BMDRModel.md | BMDRModel.kt; whole right MQO/wgb |
| machineO/bmdL/BMDLRenderer.kt:11–20, TESR/load | machineO__bmdL/BMDLRenderer.md | BMDLRenderer.kt; current generic renderer/loading adaptation |
| machineO/bmdRUHF/BMDRRenderer.kt:11–20, TESR/load | machineO__bmdRUHF/BMDRRenderer.md | BMDRRenderer.kt; same boundary |
| roateModelBase/RotateModelTileBase.kt:8–25, fields/setters | No direct note; this report and network__tileSync/RotateONOFFMessage.md | Reuse existing RotateModelTileBase fields, not its commented-out packet calls |
| roateModelBase/RotateModelTile.kt:10–46, angle/update/read/write/description/onDataPacket | No direct note; deliberate method study below | Transplant into BMD-owned TileBMD, not shared normalized RotateModelTile |
| toolStruct/CustomTileEntity: tryInitEntity/update/validate, original JAR | Original source plus BO-028 inherited API report | Current final updateEntity/tryInitEntity/onUpdate seam, no shared base edit |
| ModAegisSystem.kt:301–302,407–408; ASMClientProxy.kt:186–187 | BO-022/BO-040 | Exactly two RegistryBlock/proxy additions in existing phases |

## Method study and technical ruling

### Construction, raw angle and current ancestry

`[CONFIRMED]` Both JAR child constructors offsets5–11 set angleSPD=18f; base constructor offsets4–15
initializes speed9f then rotateONOFF=true, and raw JVM angle starts0f. Source/note omission must not
silently create9f child defaults. Original RotateModelTile update offsets0–44 calls superclass
update, then enabled check, raw subtraction and <=0 reset to360f. Its angle setter stores the
input verbatim. BootstrapMethods #0/#1 resolve getRotateONOFF/getAngleSPD, removing ambiguity from
obfuscated invocation names. Trace: initial0→360→342→324;18 with speed18→360; disabled holds angle.

`[INFERENCE — PROPOSED]` Current RotateModelTile normalizes every set and steps/interpolates accepted
surface radars. Instead of changing this shared contract or losing original360 representation,
new TileBMD derives from existing RotateModelTileBase, implements ICableConnectableTile and owns
the transplanted raw-angle/update/NBT/S35 bodies. This reuses current speed/on-off capability and
installed lifecycle; it intentionally skips only the current normalized angle implementation.
No existing subtype/API/consumer is changed. BMD has no current registration or saved temporary
class to migrate. The adapter is necessary current-architecture glue, not independent new math.

### NBT, description packet and side authority

`[CONFIRMED]` Original RotateModelTile read offsets13–53 calls unguarded getFloat(angle),
getFloat(angleSPD), getBoolean(rotateONOFF), then assigns fields. Write offsets13–53 writes two
Float keys and one Boolean plus superclass id/x/y/z. No version/power/channel/target fields.
Forge getFloat returns0f for absent/non-numeric tags; getBoolean delegates getByte, absent→0→false.
Bootstrap #3/#5 resolves these exact SRG getters; mappings rows12677/9494 resolve their MCP names.
Thus constructor defaults (0/18/true) and empty-NBT load (0/0/false) differ. Missing-key retention
would be new behavior. Retain original getters/coercion and raw values; don't silently sanitize.

`[CONFIRMED]` Description packet allocates compound, calls writeToNBT and constructs vanilla S35
with action1, coords and that compound. onDataPacket extracts compound then reads it. No original
per-update markDirty or packet send exists in raw angle update. `canUpdate=true` comes from vanilla;
original has no server-only guard, so both sides step local state. Proposed adaptation keeps server
saves authoritative and permits only client-local replica progression, with no client action/caller
or gameplay consumer. Initial vanilla snapshot/application and save/rejoin need real runtime QA;
the proposal does not promise tick-for-tick phase equality or add sync traffic to achieve it.

### Installed init, Block schedule, physical Cable and cleanup

`[CONFIRMED]` Both init bytecode offsets0–12: TickEventManager.setUpdate (Bootstrap1) then
invoke-special TileBMD.func_145829_t, resolved through CustomTileEntity to vanilla validate.
Original tryInitEntity guards one init; current final updateEntity already performs that guard
before onUpdate. Preserve child init dirty→super.validate once, and one BMD step in onUpdate.
Do not call updateEntity/tryInitEntity again from BMD onUpdate; do not substitute cache refresh.
Only the explicit init-time validate invocation is counted; Forge may separately validate at install/
revalidation. A test asserting just one total validate call throughout Tile life would be incorrect.

Both Block callbacks bytecode confirm float multiply/divide before widening to double and adding2.5,
floor and &3; write metadata flag2→scheduleBlockUpdate(this,tickRate(world))→setUpdate. Block.tickRate
is10; inherited updateTick empty, server scheduler/possible vanilla TileTicks is separate from Tile
ticking. Both break callbacks call superclass BlockContainer.breakBlock→setUpdateAuto(isRemote).
Keep original Material.rock: SRG field_151576_e→rock, not field_151573_f→iron. Defaults for collision/
selection/drops follow inspected vanilla Block/BlockContainer/ItemBlock evidence from BO-028;
no BMD override/proxy exists. Real harvest and queue behavior remain runtime checks.

`[CONFIRMED]` TileBMD is ICableConnectableTile, not ICableUpdateTile; no PortsContainer, CableDevice,
global registration or forced-chunk reference. White physical info and default endpoint extension0
do not create logical communication, Packet96 membership or a UYK43 BMD-mode link. No new Tile
invalidate/onChunkUnload registration hook needed; ordinary Forge removal owns local object life.

### Packet70 caller inventory and static models

`[CONFIRMED]` Targeted whole clean-source calls to setRotateONOFFCli/Ser are in shared base,
surface-radar/CIWS/naval-gun/radar-weapon paths, not BMD-specific code or a BMD GUI. Current Packet70
is reserved, inactive; no BMD consumer needs its unsafe original handler. This is a source inventory,
not proof about arbitrary external mods/reflection. Proposed slice keeps it inactive, no toggle and
no claim to restore an unrelated public external protocol. Future evidence-backed control must go
through its own compatibility/security decision.

Original model render bytecode binds wgb then calls renderB; BootstrapMethods #8 in both models
resolves IModelCustom.renderAll(). No angle getter or rotating transform occurs in BMD model methods
or their renderers. Shared DirectionModelParallelLoad applies placement facing only. The accepted
current live-metadata/state-restoration/reload-aware renderer is reused unchanged; the earlier
SPY multi-instance fix is not reversed. Raw state does not authorize a new visible animation.

## Original asset identity (no writes)

All five current files compare byte-for-byte to streamed original JAR entries under
assets/aegissystemmod with cmp exit0. Resources stay under current assets/asm, unmodified.

| Current relative asset | SHA-256 | Required objects |
| --- | --- | --- |
| models/bmd_antenna_left.mqo | 14b574684ab4b3f50169d4aff78e460d226b5502ad396998f7060e13a1a6bd55 | obj2 |
| models/bmd_antenna_right_uhf.mqo | 57a97e129ad37a9c24138403b12558ce303a6388ef1dcfdfe0653cce9ac660c3 | obj1 |
| textures/models/wgb.png | dbbf10747c8ec7caf2b4d05100cb960b51e4de4f8ea09e8576ea2945973a1bc0 | shared texture |
| textures/blocks/bmd_l.png | 651dd68e9377b86890e5b5adb00fe4c652ae369acdb93b77ae58b281c845ca2e | original item icon |
| textures/blocks/bmd_r.png | f96f4f8b14b181e9f1f9cedd81ef5b2385668e9328d8375e0c300720ba951173 | original item icon |

Both original expanded render bounds are (-.3,0,-.3)→(1.3,2.75,1.3) relative to installed Tile.
Neither these bounds nor MQO extents enlarge collision/selection; ordinary unit Block bounds stay.
World whole-model/wgb rendering is distinct from inventory/hand/drop flat icons. No emissive pass,
3D item renderer, new asset, spin, logical port, sensor physics or Packet70 activation is admitted.

## Frozen admitted Engineering boundary — WP-M2-ENG-044

- **ID:** WP-M2-ENG-044 — admitted after USER `继续` accepts presented ADR-008/ARCH-043.
- **OWNER ROLE:** primary Implementation or one scoped Sol/Luna implementation subagent; single writer.
- **SUBSYSTEM:** BMD pair original-complete local runtime only.
- **OBJECTIVE:** restore the exact two Blocks/Tiles and original mutable state/save/S35/static models.
- **READ FIRST:** startup/local rules, accepted ADR008/ARCH043, BO040 corrected mapping, all exact
  source/note/JAR inputs above, current lifecycle/rotation/render/registry/proxy tests.
- **SCOPE:** exactly fourteen paths: nine new source files
  machineO/bmd/TileBMD.kt; machineO/bmdL/{BlockBMDL,TileBMDL,BMDLModel,BMDLRenderer}.kt;
  machineO/bmdRUHF/{BlockBMDR,TileBMDR,BMDRModel,BMDRRenderer}.kt;
  existing registry/RegistryBlock.kt and proxy/ASMClientProxy.kt (manifest/bind/preload only);
  new test machineO/bmd/BmdCatalogTest.kt; existing registry/RegistryBlockTest.kt and
  modelLoader/ModelLoaderTest.kt (BMD cases/groups/manifest expectations only).
  Source paths start src/main/kotlin/mil/usn/asm; test paths src/test/kotlin/mil/usn/asm.
  Use a clean implementation worktree from accepted architecture main, never copy user dirty assets.
- **DO NOT CHANGE:** resources/archive/docs by subagent, shared rotation/lifecycle/Packet/Cable code,
  other device/state/GUI/API, ADR007, Packet70, namespace aliases, accepted radars or item renderers.
- **ACCEPTANCE CRITERIA:** original names/material/facing/one-shot schedule/break order; fresh and
  missing-key defaults/raw angle trace/NBT/S35; once-only init→validate and one update per tick;
  White physical-only, no topology member; exact bounds/assets/groups/static render and original
  icons; save/reload/packaged common-side evidence; accepted regression suite preserved.
- **VERIFY:** JDK8 focused BmdCatalogTest/RegistryBlockTest/ModelLoaderTest, then
  ./gradlew clean test assemble --no-daemon; XML totals, exact fourteen-path audit and source map,
  packaged SRG onDataPacket/NBT/Block overrides/common-side isolation and JAR SHA256. Tests must
  assert rock≠iron, 18→360 and empty read0/0/false, S35 apply-before-next-step values, no double-init.
  No actual runtime PASS from stubs; pass separate manual matrix to QA.
- **REPORT:** frozen SHA/base/worktree, class/method map/glue, paths/tests/XML/hash, each criterion
  PASS/FAIL/NOT RUN and risks; exact-path local source commit, no merge/push or new agent by subagent.

## Independent proposed QA — WP-M2-QA-045

- **ID:** WP-M2-QA-045 — BLOCKED by frozen accepted-contract ENG-044.
- **OWNER ROLE:** distinct scoped QA author, Sol/Luna effort selected on dispatch; not implementer.
- **SUBSYSTEM:** BMD pair plus accepted regression baseline.
- **OBJECTIVE:** independently verify/freeze evidence; diagnose only, no production repairs.
- **READ FIRST:** startup/local docs, ADR008/ARCH043/ENG044, exact original/JAR/mapping/assets above.
- **SCOPE:** clean independent candidate worktree, generated build output, one report
  docs/reports/evidence/WP-M2-QA-045.md; no shared ledger mutation.
- **DO NOT CHANGE:** production/tests/assets/archive/shared docs, EULA consent, Packet/NBT/protocol;
  no unapproved fixes/merge/push/child-agent dispatch.
- **ACCEPTANCE CRITERIA:** independent source/fourteen-path/material/mapping/raw-state review;
  focused/full JDK8 XML/packaging/common-side pass; actual game observations or explicitly pending
  checks; initial S35/save/rejoin/chunk reload and no logical Cable membership; no regression of
  OPS28/SPS49 interpolation or multi-instance facing/F3T. Product acceptance remains USER.
- **VERIFY:** focused then clean test assemble in JDK8; source/bytecode/SRG/assets/class-reference
  checks and final post-launch reassembly/hash where launch tasks replace JAR. Manual: both entries,
  original icon contexts/models, all facings/two orientations, unit collision/drop, White/Black
  joins versus Gray exclusion, no ports/Packet96 member, save/rejoin/chunk unload/F3T, initialized
  S35 state snapshot and one server Tile step. Static models must not rotate with angle. Dedicated
  discovery is not post-EULA world PASS. Queue/TileTicks only PASS with real instrumentation.
- **REPORT:** exact candidate/environment/commands/XML/hash/source findings and per-check evidence;
  manual NOT RUN/PENDING USER separate from previous overall acceptance or isolated NBT tests.

## Incidental accepted-device source-fidelity issue (not fixed here)

`[CONFIRMED]` Current BlockSTR.kt uses Material.iron; original BlockSTR.kt:19 uses field_151576_e,
mapped rock (row4969), whereas iron is field_151573_f (row3757). This source mismatch was discovered
while checking whether a current device template can be copied for BMD. It does not revoke user's
STR/TACAN product acceptance or prove a reproduced runtime defect. Record a separate material-map
audit candidate; do not fix STR or assume other devices match/mismatch without their own checks.
BMD construction must use exact mapped rock and explicit tests, not this template assumption.

## Verification performed / limitations

Direct source/notes/current-code reads; JDK8 javap -p -c/-v original child constructors/init, rotation
fields/step/NBT/S35/Bootstrap, CustomTileEntity validate/init, both Block callbacks and both model
render/Bootstrap; Forge TileEntity validate/cache-refresh/canUpdate, NBTTagCompound getters and
Block.tickRate; SRG rows and five cmp/hash checks all succeeded after exact paths were resolved.
One relative original JAR path under active cwd failed (class not found) and was rerun with absolute
archive JAR successfully. One incorrect report filename was resolved by rg. These are inspection
path errors, not production defects. Java -version confirms Azul1.8.0_502. No Gradle build/tests,
game/client/server launch, actual scheduler delivery, manual acceptance or original-save import.
No independent QA is claimed for this primary review. Whitespace/scope/resource checks recorded
at local doc freeze; protected staged cfg deletion/sounds/mcmod preserved. No remote push.

Final document checks: tracked diffcheck exit0; both new documents' no-index whitespace checks
produce no diagnostics (exit1 means new content differs from /dev/null). Nine named documentation
paths only are frozen for a local commit, excluding the user's staged cfg deletion. Protected
sounds SHA256 remains608899f0ac6bf34474245886a4b18067664cf307fc08e30ab0fc8c89ff84845c,
mcmod SHA256 remainsa4d128a0e1976e6851864284780c37c8fda8002e78c12ad6e3aac5e49041c1ef.
Archive main5b34b25 remains clean. No new implementation worktree or historical peer task was created.

## USER decision required

**Resolved:** subsequent USER `继续` accepts the already presented named ADR-008 contract on
2026-10-06. The prior proposal/reviewer text below is retained as history; ENG-044 is now admitted,
QA-045 depends on its frozen candidate, and no runtime result or product acceptance is inferred.

### Focused zero-write architecture review

Separate scoped `tier_c_sensor_audit`, actual gpt-6-sol/high, reviewed ADR-008/this contract and
current base/Tile ancestry plus original JDK8 bytecode/mappings. No concrete source/ancestry blocker
was found. It requested the explicit-init-time validate precision above, adopted by primary.
It changed zero files and ran no build/game/delivery tests. This is a bounded architecture review,
not independent implementation QA, not a USER decision or authority to mark ADR Accepted.

Historical acceptance question: **ADR-008 as proposed**: exact two identities; original device-owned raw state with
18f fresh speed, reset360 and missing-key0/0/false; S35/once-only validate/Tile ticking and original
one-shot Block update; static real world models, flat item icons, physical-only White Cable;
unchanged shared radar fixes and inactive Packet70. Acceptance admits only ENG-044 and later QA-045,
not other Tier C devices or incidental STR repair. The subsequent acceptance resolved this gate;
current ENG-044/QA-045 state and exact owners/worktrees are in ACTIVE.md.
