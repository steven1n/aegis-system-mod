# WP-M2-QA-051 — Independent Material provenance and regression verification

## Disposition

**Automated/source/package PASS; game interaction NOT RUN.** This is a separate scoped QA review of
the frozen ENG-050 source, not an implementation or a new product acceptance. The candidate restores
the original constructor Material for 12 registered Block instances through 11 one-argument edits.
The accepted catalog remains 28/46 logical entries and 30 stacks.

- **Candidate:** `1bdd7386a30a967a4228d8e3c7013d77ca3d495d`; comparison base
  `56ac83740b99ebbdeec23d4ea3af2ebf5babeecf`.
- **QA checkout:** `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-051`, branch
  `codex/wp-m2-qa-051`; HEAD was the candidate before this report-only commit.
- **Ownership:** scoped QA, `gpt-6-sol` / high. Only this report is written; source, tests, resources,
  archive, and shared status documents are unchanged by QA.
- **Environment:** Zulu JDK `1.8.0_502-b07` at
  `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`, selected by
  `JAVA_HOME` and `PATH`; Gradle 7.6.6, Forge 1.7.10-10.13.4.1614, Kotlin 1.7.0.

## Exact change and provenance

`git diff --name-status BASE CANDIDATE` contains exactly 12 paths: 11 production owners, each with
one `Material.iron` → `Material.rock` superclass-constructor argument substitution (one line removed,
one added), plus the new 62-line `MaterialProvenanceTest.kt`. No registry, resource, Packet, NBT,
geometry, placement, rotation, model, icon, or lifecycle path is in the frozen diff. `git diff
--check BASE CANDIDATE` passed. The new test enumerates actual `RegistryBlock.blockRegistrations`
plus separate Cable, checks exact name/order/uniqueness, all 18 identities, 14 rock/4 iron, both
SPY subclasses, and hidden HitBox tab-null/`minecraft:iron_block` fallback.

Original evidence: `/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/` class
constructors, corresponding `reading_material/` Block notes, and all 18 original constructors in
`original/ASM.jar` inspected with JDK 8 `javap -p -c`. The original JAR SHA-256 is
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
The version-matched Forge binary JAR SHA-256 is
`2507fd54ec59ffa40712205274dac2dedc0579b8a3112daeb8e2e76e4d5b584c`.
Forge `srg-mcp.srg:3757,4969` maps `field_151573_f` to `Material.iron` and
`field_151576_e` to `Material.rock`; field numbers were not interpreted from their labels.
Original bytecode loads the mapped field at offset 1 and passes it to the parent constructor at
offset 4 (SPY original invokes `BigBlockContainer(Material)` at offset 11). The decompiled source,
studied notes, and JAR agree for all rows. The candidate package uses those same SRG fields.

| Actual registry name | Original constructor | Candidate packaged constructor outcome | Result |
| --- | --- | --- | --- |
| `Clearboard` | iron `151573_f` | iron `151573_f` | unchanged control |
| `UYK-43` | iron `151573_f` | iron `151573_f` | unchanged control |
| `UYK-44` | iron `151573_f` | iron `151573_f` | unchanged control |
| `OPS20` | rock `151576_e` | rock `151576_e` | corrected |
| `OPS24B` | rock `151576_e` | rock `151576_e` | corrected |
| `OPS28Block` | rock `151576_e` | rock `151576_e` | corrected |
| `SPS49Block` | rock `151576_e` | rock `151576_e` | corrected |
| `SPY1D_V5` | rock `151576_e` | rock `151576_e` via `BigBlockContainer` | corrected inherited |
| `SPY1D_V6` | rock `151576_e` | rock `151576_e` via `BigBlockContainer` | corrected inherited |
| `NOLQ2` | rock `151576_e` | rock `151576_e` | corrected |
| `NORQ` | rock `151576_e` | rock `151576_e` | corrected |
| `ORQ1` | rock `151576_e` | rock `151576_e` | corrected |
| `STRBlock` | rock `151576_e` | rock `151576_e` | corrected |
| `TACAN` | rock `151576_e` | rock `151576_e` | corrected |
| `BMDLBlock` | rock `151576_e` | rock `151576_e` | unchanged control |
| `BMDRBlock` | rock `151576_e` | rock `151576_e` | unchanged control |
| `HitBoxBlock` (hidden) | rock `151576_e` | rock `151576_e` | corrected |
| `Cable` (separate) | iron `151573_f` | iron `151573_f` | unchanged control |

The packaged SPY classes have no direct Material load: each invokes the packaged
`BigBlockContainer(BigBlockGeometry.Structure)` constructor, which loads `field_151576_e` and
invokes `BlockContainer(Material)`. Source subclass inventory shows only V5 and V6 as production
children. Packaged `BlockHitBox` still contains `minecraft:iron_block` in its static icon setup;
the passing test also verifies its creative tab is null. This texture name is independent of the
restored physical Material.

## Independent verification

| Check | Result |
| --- | --- |
| `./gradlew test --tests '*MaterialProvenanceTest' --tests '*RegistryBlockTest' --tests '*ModelLoaderTest' --no-daemon` | Exit 0; 21/21 tests PASS; 12 actionable tasks, 11 executed/1 up-to-date. |
| `./gradlew clean test assemble --no-daemon` | Exit 0; `BUILD SUCCESSFUL`; 20 actionable tasks, 15 executed/5 up-to-date. |
| Full JUnit XML (`build/test-results/test/TEST-*.xml`) | 42 suites, 230 tests, 0 failures, 0 errors, 0 skips. |
| Source/JAR/SRG/package audit | 18/18 original rows and candidate packaged outcomes match; 17 manifest entries plus separately registered Cable; expected 14 rock/4 iron. |
| Candidate diff and whitespace | Exact 12 paths; 11 one-argument production edits; `git diff --check` PASS. |

The full XML includes passing `BigBlockCollisionDispatchTest`, `BigBlockGeometryTest`,
`BigBlockPlacementTest`, `SPY1DPlacementContractTest`, Cable geometry/communication/wire/item
segment suites, `RotateModelTileTest`, `BmdCatalogTest`, `ModelLoaderTest`, registry/catalog,
network security/serialization, and UYK visual/state suites. These are automated regression
results, not direct observations of a running world. Earlier ENG-050 self-check totals and the
previous 229-test baseline were not substituted for this QA run.

Final assembled artifact: `build/libs/Aegis-System-Mod-0.0.jar`, SHA-256
`d4a525f3240617c3242c25c615f76bd43a7595b8a2f94eda11df8f4193f10f49`.
The final JAR was inspected after the full assemble; this hash identifies this QA checkout's
package, not a claim of byte-identical output from another worktree or time.

## Limits and manual matrix

| Behavior | Status | Reason |
| --- | --- | --- |
| Material identity and original constructor mapping | **PASS** | Original source/notes/JAR/SRG, candidate package, and actual-registry unit assertion agree. |
| Original-shaped map color potential | **CONFIRMED source/Forge implication; NOT RUN in game** | Rock and iron have different constructor map colors. No in-world map sample was observed. |
| Mining/harvest, sound, breaking, drops, save/rejoin, and other player interaction | **NOT RUN** | No client/server or world launch was in QA scope; no gameplay failure is inferred from prior identity mismatch. |
| Live SPY placement/proxy collision, visual rotation, Cable contact, item appearance, and F3+T | **NOT RUN manually** | Focused/full automated suites pass; no new gameplay or visual session was observed. |
| Dedicated-world initialization and raw packet/Tile scheduler behavior | **NOT RUN** | Not exercised by this constant-only package. |

No blocking source or automated regression finding. Remaining risk is any external code or
game behavior that explicitly branches on Material identity; the correction changes that identity
to the original value. Real player interaction and map appearance require a separate observed run
if product acceptance demands them. No fix or broader architecture change is proposed here.
