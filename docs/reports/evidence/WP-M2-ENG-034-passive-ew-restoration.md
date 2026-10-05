# WP-M2-ENG-034 — Passive EW trio restoration evidence

## Disposition

Implementation frozen at `3192bbd9f2467dabacbb90c39ad251f5f1497e93` in isolated worktree
`Aegis-System-Mod-wp-m2-eng-034`, branch
`codex/wp-m2-eng-034`, base `992061e`. Scoped subagent uses `gpt-6-sol` / high; primary owner alone
owns this report, shared ledgers and integration. Independent QA-035 focused 21/21 and full 218/218
pass. Primary owner fast-forward integrated the exact source commit to main without resource changes;
the user returned `通过 继续` on 2026-10-05, giving overall product acceptance. Final independent
package identity is in QA-035; this user statement is not independent per-item visual evidence.

## Authority and provenance

User replied `可以` on 2026-10-05 to the explicit ARCH-033 proposal. ARCH-023 records the named
exception: preserve metadata flag 2 → one inherited Block schedule → existing Cable dirty
notification only for NOLQ-2/NORQ-1/ORQ1. No recurrence, logical ports, custom Packet/NBT or business
runtime. Original sources and studied notes were read completely by the primary owner; suspicious
placement/packet/channel behavior was checked against original bytecode, as recorded in ARCH-033.

Archive root: `/Users/akiyama/IdeaProjects/ASM-Recovere`. Original `ASM.jar` SHA-256:
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.

| Current device classes | Exact clean-source inputs | Exact studied-document inputs |
|---|---|---|
| `nolQ2/BlockNOLQ2,TileNOLQ2,NOLQ2Model,NOLQ2Renderer` | `decompile_clean/asm/machineO/nolQ2/`, same four names `.kt` | `reading_material/machineO__nolQ2/`, same four names `.md` |
| `norq1/BlockNORQ1,TileNORQ1,NORQ1Model,NORQ1Renderer` | `decompile_clean/asm/machineO/norq1/`, same four names `.kt` | `reading_material/machineO__norq1/`, same four names `.md` |
| `orq1/BlockORQ1,TileORQ1,ORQ1Model,ORQ1Renderer` | `decompile_clean/asm/machineO/orq1/`, same four names `.kt` | `reading_material/machineO__orq1/`, same four names `.md` |

Per-method mapping: Block constructor/singleton → names/tab/icons; `getInfo` → White physical
declaration; `func_149689_a` → facing/metadata/schedule/dirty; `hasTileEntity`, `func_149915_a`,
`func_149686_d`, `func_149662_c`, `func_149645_b` → construction/render flags. Tile constructor →
enabled/channel defaults; NORQ1 channel setter → original repeated ±40 wrap; getRenderBoundingBox →
render-only AABB; `func_145844_m`/onDataPacket → inherited structural vanilla S35 action 1. Model
loadModels/render → exact MQO/wgb binding and whole renderAll. Renderer `func_147500_a`/loadModel →
client model delegation/preload. Notes sometimes only enumerate short methods; code plus bytecode,
not note titles alone, confirms their bodies. Original ModAegisSystem registration methods confirm
`NOLQ2`, `NORQ`, `ORQ1` and `TileNOLQ2`, `TileNORQ1`, `TileORQ1`.

## Compatibility adaptations to review

- Current `mil.usn.asm` packages and normalized `asm:` domain; exact original local identities retained.
- SRG/decompiler syntax adapted to current Kotlin/Forge names; no guessed control flow.
- Original getInfo(world,x,y,z) uses current `ICableConnectableBlock.getConnectableInfo(Vec3I)` seam.
- `canUpdate=false` prevents current CustomTileEntity business/init ticking; no new lifecycle owner.
- Existing DirectionModelParallelLoad/cache/GL guard replaces obsolete retained IModelCustom fields;
  fetches live world metadata on every render, preserving accepted KI-008 fix and resource reload.
- Existing client type guard/preload API may adapt original delegation; no new shared API or asset.
- Existing TickEventManager notification seam stays unchanged; flags are not logical membership.

Primary-owner final diff review confirms these bounded adaptations; original non-null NetworkManager
argument is preserved. Inherited BlockContainer.hasTileEntity remains true and is tested. No production
file outside the allowlist or resources changed. The source/registry/proxy diff contains no additional
API, Cable algorithm, persistence or rendering-base change.

## Verification and integration

- **Source scope:** exactly seventeen authorized paths, 545 insertions / one deletion. Twelve new
  device classes, RegistryBlock/ASMClientProxy and three test files. Worktree is clean after commit.
- **Environment:** Azul/Zulu JDK 8 `1.8.0_502`; explicit JAVA_HOME and PATH, Gradle 7.6.6 / Kotlin 1.7.0.
- **Initial focused run:** 20/21; wrong test expectation `obj1` for original NORQ MQO group `$body`.
  Actual resource bytes verified; corrected assertion only, no asset or production fix.
- **Final focused command:** `./gradlew test --tests '*PassiveEwCatalogTest' --tests '*RegistryBlockTest'
  --tests '*ModelLoaderTest' --no-daemon`, exit 0, 21/21.
- **Full command:** `./gradlew clean test assemble --no-daemon`, exit 0; 20 tasks, 15 executed / five
  up-to-date; 39 XML suites / 218 tests / zero failures, errors or skipped. Root independently read
  generated XML totals and package hashes, but this does not replace the separate QA-035 build.
- **Checks:** `git diff --check` PASS, exact seventeen-path audit PASS, seven asset hashes still match
  original-JAR comparison in ARCH-033. Dedicated/common runtime checks belong to QA-035.

| Implementation-worktree artifact | SHA-256 |
|---|---|
| `Aegis-System-Mod-0.0-dev.jar` | `8f9f285ec3e782ad89a68ae31fc02fe962828e3f2c0b004757f4a6ab57996066` |
| `Aegis-System-Mod-0.0-sources.jar` | `c3a40eec4b799833ea42e483e7014e91e8183a06b4c15aabcaa1b77c3e84928a` |
| `Aegis-System-Mod-0.0.jar` | `efe0d77373472b737f733ce7f20144bf58bb56c70c52f196e5680f16968057e3` |

Automated self-check and separate independent QA criteria PASS. Overall user product ACCEPT on
2026-10-05; instrumented real scheduler/TileTicks NOT RUN. Source SHA on
main is unchanged from the frozen candidate; later documentation commits do not modify these paths.

## Manual product handoff — overall USER ACCEPT, 2026-10-05

The checklist below was supplied for the candidate handoff. The user replied `通过 继续`; this
records overall acceptance rather than separately measured results for each item. QA did not observe
these visuals and no new client launch/runtime log is asserted here.

1. Three creative entries; original 2D inventory/hotbar/hand/drop icons.
2. Three original world models/texture; all four facings and multiple coexisting instances.
3. White/Black Cable physical arms join; Gray-only Cable does not. No logical EW communication claim.
4. Original unit collision/selection and ordinary damage-zero drop; no visual-height hitbox invention.
5. Save/rejoin and chunk reload preserve identity/facing; F3+T retains models/textures.
6. Neighbor UYK/SPY orientation/light isolation and OPS-28/SPS-49 smooth rotation remain unchanged.

Real WorldServer queue/vanilla TileTicks instrumentation and completed post-EULA dedicated-world
startup are separately NOT RUN unless directly observed. General user PASS does not prove these.

## Safety

Protected main-worktree changes remain staged deletion of `AegisSystemMod_at.cfg` and unstaged
`sounds.json` / `mcmod.info`; no resource or archive write is authorized. Accepted catalog remains
24/46 logical entries (26 stacks), not 24 complete business runtimes, after overall user product
acceptance. No remote push.
