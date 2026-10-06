# WP-M2-QA-045 — Independent BMD_L/BMD_R candidate verification

## Current disposition — primary-owner acceptance addendum

**USER PRODUCT ACCEPT, 2026-10-06.** User `通过 清理git的分支 把最新的分支合并到main去`
accepts the bounded BMD handoff overall. This is user acceptance, not separate per-check measurements
or an independently observed QA game session. Source b0929e7/report f672043 were already integrated
on main830c2eb; ancestry and latest merge check returned up-to-date. Product coverage is now28/46
logical entries/30 stacks, not28 complete sensor/weapon business runtimes.

The independent phase below is retained unchanged, including its NOT RUN runtime matrix. No
new agent client launch/log, fresh automated test run, raw server/S35/queue/TileTicks instrumentation,
post-EULA dedicated-world result or claim the user tested a particular final packaged hash is
inferred from the aggregate PASS. The final QA JAR hash remains as recorded and was rechecked.
Integrated clean task branch refs were safely deleted only after same-SHA worktree detachment;
the QA worktree directory/artifacts/logs/worlds remain intact at f672043. Historical branch name
below is a phase record, not its current detached checkout state. See OPS-046 for exact cleanup.

## Independent phase result and ownership (preserved)

**Independent automated/source/package QA: PASS.** Real BMD world, visual, save/rejoin,
scheduler and user product acceptance: **NOT RUN / PENDING USER** as specified below. This
report does not advance the accepted 26/46 logical-entry baseline or claim a complete BMD
sensor/weapon business runtime.

- **Role:** distinct scoped QA subagent `bmd_qa`, actual `gpt-6-sol` / high; report and diagnosis
  only. Source author was `bmd_implementation`, not this QA author.
- **Frozen source:** `b0929e78428159a19be3f0b82ed71a0af318facb` versus admitted base
  `991bacd66b7161056764bfc0608b7ed8adc6bf0b` in clean branch `codex/wp-m2-qa-045`,
  worktree `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-045`.
- **Environment:** macOS, Azul/Zulu `1.8.0_502-b07` at
  `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`, Gradle 7.6.6,
  Kotlin 1.7.0, Forge/Minecraft 1.7.10-10.13.4.1614. Both Gradle commands set this `JAVA_HOME`
  and prepend its `bin` to `PATH`.
- **Scope:** `git diff --name-status base candidate` yielded exactly the nine new BMD classes,
  two registry/proxy edits and three tests below (14 paths); `git diff --check base candidate`
  exited 0. No resources, shared rotation, networking, Cable, other device or archive path changed.
  This QA worktree was clean before writing this report. No production/test/resource/archive/shared
  ledger edit, merge or push was made by QA.

```
src/main/kotlin/mil/usn/asm/machineO/bmd/TileBMD.kt
src/main/kotlin/mil/usn/asm/machineO/bmdL/{BlockBMDL,TileBMDL,BMDLModel,BMDLRenderer}.kt
src/main/kotlin/mil/usn/asm/machineO/bmdRUHF/{BlockBMDR,TileBMDR,BMDRModel,BMDRRenderer}.kt
src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt
src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt
src/test/kotlin/mil/usn/asm/machineO/bmd/BmdCatalogTest.kt
src/test/kotlin/mil/usn/asm/registry/RegistryBlockTest.kt
src/test/kotlin/mil/usn/asm/modelLoader/ModelLoaderTest.kt
```

## Source and compatibility audit

I read the nine exact `ASM-Recovere/decompile_clean/asm/machineO/bmd*` original classes and their
nine `reading_material/machineO__bmd*` notes, original
`roateModelBase/RotateModelTile{,Base}.kt`, original `ModAegisSystem.kt` and `ASMClientProxy.kt`,
then compared candidate source and original `ASM-Recovere/original/ASM.jar` JDK 8 bytecode.
The original JAR SHA-256 is
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
ARCH-043 and Accepted ADR-008 provide the decision boundary; the checks here are independent
inspection of the frozen implementation.

| Original source / evidence | Candidate mapping and observed result |
| --- | --- |
| `machineO/bmd/TileBMD.kt` plus original `roateModelBase/RotateModelTile.kt` update, NBT and S35 bytecode | `machineO/bmd/TileBMD.kt` derives from unchanged current `RotateModelTileBase` and physical-only `ICableConnectableTile`. Raw enabled subtraction and `<=0 → 360f` are preserved; no normalize/interpolate/extra dirty, per-tick packet or key. Unguarded getters overwrite defaults on missing NBT with `0f/0f/false`. Description packet is vanilla S35 action 1 and nullable `NetworkManager` on packet apply is allowed. **PASS.** |
| Original `TileBMDL.kt` / `TileBMDR.kt` constructors and `initEntity` bytecode | Both new child Tiles set speed `18f` (omitted from decompiler text but present in JAR offsets 5–11). Original init bytecode calls dirty then `func_145829_t`; version-matched `srg-mcp.srg` row 19249 identifies **validate**, not `updateContainingBlockInfo` (row 9686). Candidate calls `TickEventManager.setUpdate()` then `super.validate()` inside the current one-time `tryInitEntity` hook, followed by one `onUpdate`. The one-time claim concerns this explicit init invocation, not all Forge validation over Tile life. Both retain render-only AABB `(-.3,0,-.3) → (1.3,2.75,1.3)`. **PASS.** |
| Original `BlockBMDL.kt` / `BlockBMDR.kt` and Block bytecode | Both use `Material.rock`: original `field_151576_e` maps to `rock` at SRG row 4969, distinct from `field_151573_f → iron` at row 3757. Names/icons `BMD_L/asm:bmd_l` and `BMD_R/asm:bmd_r`; float-first yaw, metadata flag 2, one inherited `tickRate` schedule (10), then dirty; break calls `BlockContainer` before side-specific dirty. Physical White permits White/Black, excludes Gray; inherited unit collision/selection and ordinary drop path remain separate from render bounds. **PASS in source, bytecode and stubs; real world behavior NOT RUN.** |
| Original `BMDLModel/Renderer` and `BMDRModel/Renderer` | Matching new four classes use left `bmd_antenna_left.mqo` / right `bmd_antenna_right_uhf.mqo`, whole-model `renderAll`, common `wgb.png` and unchanged live-metadata/reload-aware direction helper. There is no angle use, new emission, visible spin or item MQO renderer. **PASS source/package; actual display NOT RUN.** |
| Original `ModAegisSystem.kt:301–302,407–408` and `ASMClientProxy.kt:186–187` | Registry adds `BMDLBlock/TileBMDL`, then `BMDRBlock/TileBMDR`; client proxy binds/preloads two TESRs in its existing init. No changed phase, Packet 70 activation, GUI or logical Cable port/Packet 96 member. **PASS source/package.** |

The five current assets matched streamed entries of original `ASM.jar` byte for byte (`cmp` exit 0
for each): left MQO SHA-256 `14b574684ab4b3f50169d4aff78e460d226b5502ad396998f7060e13a1a6bd55`,
right MQO `57a97e129ad37a9c24138403b12558ce303a6388ef1dcfdfe0653cce9ac660c3`,
shared wgb PNG `dbbf10747c8ec7caf2b4d05100cb960b51e4de4f8ea09e8576ea2945973a1bc0`,
left icon `651dd68e9377b86890e5b5adb00fe4c652ae369acdb93b77ae58b281c845ca2e`,
right icon `f96f4f8b14b181e9f1f9cedd81ef5b2385668e9328d8375e0c300720ba951173`.
Original left/right groups are `obj2`/`obj1`; focused model tests parse them. No asset was edited.

## Independent verification

| Check | Evidence and exit |
| --- | --- |
| Focused JDK 8 | `./gradlew test --tests '*BmdCatalogTest' --tests '*RegistryBlockTest' --tests '*ModelLoaderTest' --no-daemon`: exit 0; 26/26 selected methods passed (BMD 6, registry 10, model 10), 12 actionable tasks / 11 executed / 1 up-to-date. Focused XML was superseded by the subsequent `clean`. Stub tests cover facing values, call order, inherited drops/bounds, raw state, missing NBT and S35 application with null `NetworkManager`; they are not a real WorldServer or network delivery. |
| Full JDK 8 | `./gradlew clean test assemble --no-daemon`: exit 0; 41 XML suites, 229 tests, 0 failures/errors/skips; 20 actionable tasks / 15 executed / 5 up-to-date. `reobf`, `shadowModJar`, `copyShadowedJar`, `assemble` completed. Accepted OPS28/SPS49 interpolation, SPY live metadata/multi-instance and other regression tests remained green. |
| Final package | After a launcher probe, `./gradlew assemble --no-daemon`: exit 0; 17 actionable tasks / 3 executed / 14 up-to-date, **packaging-only**, not a second test run. Final `build/libs/Aegis-System-Mod-0.0.jar` SHA-256 `edd527c734ec38419921d97a65fb2a413b9672a73bd8bddf319c2e2e3d6f2dba`; ZIP integrity passed. Final dev JAR `b91ae9b9b2333b774e08c55d865683a7db49325912aa41ac9d201259bab0ba81`; sources JAR `753c2348b6156ca106f8c1c8b229de26b092ac21dc33ff1229503818bdbb8b3a`. Pre-probe release hash `93ea9900...` and post-probe/pre-reassemble hash `20720255...` are not the final package. |
| Packaged SRG/common side | JDK 8 `javap -p -c` on final release JAR confirms obfuscated `func_149689_a`, `func_149749_a`, `func_149915_a`, `func_149645_b` Block overrides; material `field_151576_e`; Tile `func_145839_a`, `func_145841_b`, `func_145844_m`, S35 `func_148857_g`, and explicit child `func_145829_t` call. Nine BMD classes and five assets are present. Manifest retains `FMLCorePluginContainsFMLMod: true` and `FMLCorePlugin: mil.usn.asm.coreMod.ASMFMLLoadingPlugin`. Packaged common BMD Block/Tile and RegistryBlock class strings have no `net/minecraft/client`, `org/lwjgl`, `cpw/mods/fml/client`, or BMD model/renderer references; only `ASMClientProxy` binds/preloads those client types. **PASS static side isolation.** |
| Fresh dedicated discovery | `./gradlew runServer --no-daemon`: Gradle exit 0, 16 actionable tasks / 5 executed / 11 up-to-date. `run/logs/latest.log` SHA-256 `9d1cedaf2d03be450e6d5d18d65843cfa0447b482717430386d285c288d307cc` records four identified mods including `asm`, then generated `run/eula.txt` remains `eula=false`. Legacy Forge scanner logs errors on Kotlin multi-release `META-INF/versions/9/module-info.class` and the Forge version check logs a JSON warning; discovery proceeds. This is **discovery only**, not mod initialization, BMD world behavior or post-EULA dedicated-server PASS. |

## Outstanding runtime and acceptance matrix

| Real-world criterion | Status |
| --- | --- |
| Both creative entries; original flat icon in hand, inventory and dropped form; two world MQOs/textures | **NOT RUN** — source/assets/tests only |
| Four facings, two adjacent orientations, multi-instance isolation and no visible angle spin | **NOT RUN** — metadata/model source and regression tests only |
| Unit collision/selection, ordinary survival/creative break and drop | **NOT RUN** — inherited/stub behavior only |
| White/Black physical arms, Gray exclusion, no logical port/Packet 96 membership in a world | **NOT RUN** — interface/registration/source and stub behavior only |
| Save/rejoin, chunk unload/reload, initial vanilla S35 snapshot/application and one server Tile step | **NOT RUN** — in-memory NBT/S35 test only |
| F3+T reload and model restoration | **NOT RUN** — shared cache path/source and model tests only |
| Real WorldServer Block queue and vanilla TileTicks dispatch/persistence/consumption | **NOT RUN** — schedule-call stub only |
| Completed dedicated world after EULA and user product acceptance | **NOT RUN / PENDING USER** — EULA remains false |

No candidate source defect was found in the scoped independent audit. The outstanding rows are
evidence limits, not claimed failures. This QA result does not authorize a client launch, EULA
acceptance, merge, push, further Tier C work or STR material repair.
