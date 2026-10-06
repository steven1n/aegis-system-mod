# WP-M2-BO-047 — Registered Block original Material mapping

**Status:** source/JAR/SRG audit complete; implementation ruling remains with the primary owner

**Baseline:** main `d5d5943`

**Scope:** 17 `RegistryBlock.blockRegistrations` entries plus separately registered Cable; 16 device
Blocks + Cable are visible controls, and HitBox is the hidden control.

**Method:** read-only current/archive source and JAR inspection; JDK 8 `javap -p -c`; no build or
runtime claims.

**Input JAR SHA-256:** original `ASM.jar`:
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`; Forge 1.7.10-10.13.4.1614
binary JAR: `2507fd54ec59ffa40712205274dac2dedc0579b8a3112daeb8e2e76e4d5b584c`.

## Result

All 18 registered names/classes are accounted for. Twelve have a confirmed constructor Material
source mismatch: five passive machineO devices, four radar devices, both SPY-1D variants, and the
hidden HitBox. Six match: ClearBoard, UYK-43, UYK-44, BMD-L, BMD-R, and Cable. This is a source
fidelity result, not a reproduced gameplay defect; prior user acceptance of devices remains intact.

`RegistryBlock.kt:81-99` contains 17 entries. `RegistryBlock.kt:132` separately registers Cable.
The hidden HitBox uses its own `ItemBlockHitBox`. Current `BlockHitBox.kt:24` sets the
`minecraft:iron_block` fallback icon, independently of the Block's Material. This records current
accepted code/history; ADR-007 excludes HitBox and does not specify that icon. The icon is outside
this finding.

## Mapping evidence

The version-matched Forge SRG file is
`/Users/akiyama/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/srgs/srg-mcp.srg`:

| SRG row | MCP field | Material |
|---|---|---|
| 3757 | `field_151573_f` | `Material.iron` |
| 4969 | `field_151576_e` | `Material.rock` |

For each original class below, JDK 8 `javap -p -c` on
`/Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar` confirms the private instance
constructor loads the stated Material at bytecode offset 1 and passes it at offset 4 to its parent
constructor. For SPY V5/V6, offset 11 invokes `BigBlockContainer.<init>(Material)`. Static
initializers instantiate the singleton and set registry-facing names/icons/tabs; they do not replace
the constructor Material. The `decompile_clean` constructor declaration/value agrees with the JAR
for all 18 classes; no source/JAR Material discrepancy was found. Matching studied notes are listed
per class for traceability.

| Current registry name | Current Block class / Material | Original class and source evidence | Matching studied note | Original/JAR Material | Result |
|---|---|---|---|---|---|
| `Clearboard` | `machineI.cicClearBoard.BlockClearBoard` — iron (`BlockClearBoard.kt:19`) | `machineI/cicClearBoard/BlockClearBoard.kt:22` | `machineI__cicClearBoard/BlockClearBoard.md` | `BlockClearBoard`, offset 1 `field_151573_f` | Match |
| `UYK-43` | `machineI.uyk43.BlockUYK43` — iron (`BlockUYK43.kt:19`) | `machineI/uyk43/BlockUYK43.kt:22` | `machineI__uyk43/BlockUYK43.md` | `BlockUYK43`, offset 1 `field_151573_f` | Match |
| `UYK-44` | `machineI.uyk44.BlockUYK44` — iron (`BlockUYK44.kt:19`) | `machineI/uyk44/BlockUYK44.kt:21` | `machineI__uyk44/BlockUYK44.md` | `BlockUYK44`, offset 1 `field_151573_f` | Match |
| `OPS20` | `radar.ops20.BlockOPS20` — iron (`BlockOPS20.kt:20`) | `radar/ops20/BlockOPS20.kt:19` | `radar__ops20/BlockOPS20.md` | `BlockOPS20`, offset 1 `field_151576_e` | **Mismatch** |
| `OPS24B` | `radar.ops24b.BlockOPS24b` — iron (`BlockOPS24B.kt:20`) | `radar/ops24b/BlockOPS24B.kt:19` | `radar__ops24b/BlockOPS24B.md` | `BlockOPS24B`, offset 1 `field_151576_e` | **Mismatch** |
| `OPS28Block` | `radar.ops28.BlockOPS28` — iron (`BlockOPS28.kt:20`) | `radar/ops28/BlockOPS28.kt:18` | `radar__ops28/BlockOPS28.md` | `BlockOPS28`, offset 1 `field_151576_e` | **Mismatch** |
| `SPS49Block` | `radar.sps49.BlockSPS49` — iron (`BlockSPS49.kt:20`) | `radar/sps49/BlockSPS49.kt:18` | `radar__sps49/BlockSPS49.md` | `BlockSPS49`, offset 1 `field_151576_e` | **Mismatch** |
| `SPY1D_V5` | `radar.spy1d_V5.BlockSPY1DV5` — inherited iron (`block/hitbox/BigBlockContainer.kt:15`) | `radar/spy1d_V5/BlockSPY1DV5.kt:160-167` (passes rock to `BigBlockContainer`) | `radar__spy1d_V5/BlockSPY1DV5.md` | `BlockSPY1DV5`, offset 1 `field_151576_e`; offset 11 calls `BigBlockContainer.<init>(Material)` | **Mismatch** |
| `SPY1D_V6` | `radar.spy1d_V6.BlockSPY1DV6` — inherited iron (`block/hitbox/BigBlockContainer.kt:15`) | `radar/spy1d_V6/BlockSPY1DV6.kt:165-172` (passes rock to `BigBlockContainer`) | `radar__spy1d_V6/BlockSPY1DV6.md` | `BlockSPY1DV6`, offset 1 `field_151576_e`; offset 11 calls `BigBlockContainer.<init>(Material)` | **Mismatch** |
| `NOLQ2` | `machineO.nolQ2.BlockNOLQ2` — iron (`BlockNOLQ2.kt:17`) | `machineO/nolQ2/BlockNOLQ2.kt:19` | `machineO__nolQ2/BlockNOLQ2.md` | `BlockNOLQ2`, offset 1 `field_151576_e` | **Mismatch** |
| `NORQ` | `machineO.norq1.BlockNORQ1` — iron (`BlockNORQ1.kt:17`) | `machineO/norq1/BlockNORQ1.kt:19` | `machineO__norq1/BlockNORQ1.md` | `BlockNORQ1`, offset 1 `field_151576_e` | **Mismatch** |
| `ORQ1` | `machineO.orq1.BlockORQ1` — iron (`BlockORQ1.kt:17`) | `machineO/orq1/BlockORQ1.kt:19` | `machineO__orq1/BlockORQ1.md` | `BlockORQ1`, offset 1 `field_151576_e` | **Mismatch** |
| `STRBlock` | `machineO.strAntena.BlockSTR` — iron (`BlockSTR.kt:17`) | `machineO/strAntena/BlockSTR.kt:19` | `machineO__strAntena/BlockSTR.md` | `BlockSTR`, offset 1 `field_151576_e` | **Mismatch** |
| `TACAN` | `machineO.tacan.BlockTACAN` — iron (`BlockTACAN.kt:17`) | `machineO/tacan/BlockTACAN.kt:19` | `machineO__tacan/BlockTACAN.md` | `BlockTACAN`, offset 1 `field_151576_e` | **Mismatch** |
| `BMDLBlock` | `machineO.bmdL.BlockBMDL` — rock (`BlockBMDL.kt:18`) | `machineO/bmdL/BlockBMDL.kt:19` | `machineO__bmdL/BlockBMDL.md` | `BlockBMDL`, offset 1 `field_151576_e` | Match |
| `BMDRBlock` | `machineO.bmdRUHF.BlockBMDR` — rock (`BlockBMDR.kt:18`) | `machineO/bmdRUHF/BlockBMDR.kt:19` | `machineO__bmdRUHF/BlockBMDR.md` | `BlockBMDR`, offset 1 `field_151576_e` | Match |
| `HitBoxBlock` (hidden) | `block.hitbox.BlockHitBox` — iron (`BlockHitBox.kt:17`) | `block/hitBox/BlockHitBox.kt:29` | `block__hitBox/BlockHitBox.md` | `BlockHitBox`, offset 1 `field_151576_e` | **Mismatch** |
| `Cable` (separate registration) | `cable.BlockCable` — iron (`BlockCable.kt:25`) | `block/cable/BlockCable.kt:38` | `block__cable/BlockCable.md` | `BlockCable`, offset 1 `field_151573_f` | Match |

In each table row, the “Original class and source evidence” path is relative to
`ASM-Recovere/decompile_clean/asm/`; the “Matching studied note” path is relative to
`ASM-Recovere/reading_material/`; and current Block source paths in the second column are relative
to `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/`. Registry names are from
`RegistryBlock.kt:82-98,132`; the corresponding JAR class names use the same package/class path
under `com/gitlab/minecraft_defense_force/asm/`.

## Confirmed mismatches and impact boundary

The 12 mismatches are `OPS20`, `OPS24B`, `OPS28Block`, `SPS49Block`, `SPY1D_V5`, `SPY1D_V6`,
`NOLQ2`, `NORQ`, `ORQ1`, `STRBlock`, `TACAN`, and hidden `HitBoxBlock`. Their original constructor
passes `Material.rock`, while current code passes `Material.iron`; SPY variants inherit the latter
from the shared `BigBlockContainer` constructor. No field number or class name was treated as the
material name; each row is corroborated by the exact SRG map.

Forge JDK 8 bytecode shows both rock and iron call `setRequiresTool()` and inherit the same
`Material.isSolid()`, `getCanBlockGrass()`, and `blocksMovement()` defaults. The constructor
Material map colors differ (`MapColor.stoneColor` for rock and `MapColor.ironColor` for iron). Thus
the confirmed observable difference is Material identity/map color and any code that tests that
identity; this evidence does not establish a harvest, sound, or other gameplay failure. Those
runtime effects were **NOT RUN**. No constructor Material reassignment was found in these class
initializers.

No accepted ADR explicitly chooses iron for these twelve Blocks. ADR-008's original-rock ruling for
BMD-L/R is corroborated and those two current Blocks match. ADR-007 excludes hidden HitBox; the
current `BlockHitBox.kt:24` iron-block texture fallback remains separate from its physical Material
and is not changed by this report. No accepted decision or prior user acceptance is revoked.

## Candidate follow-up and verification

The primary owner should issue a narrow implementation ruling before any repair. If admitted, the
candidate source scope is exactly the ten directly mismatched Block files plus
`block/hitbox/BigBlockContainer.kt` (which supplies both SPY variants' constructor Material). A
focused test should assert the expected `Material` identity for all 18 entries reached through the
actual registry manifest, including inherited SPY material and separate Cable registration; it
must not change the HitBox item icon or any registry, lifecycle, NBT, Packet, authority, or device
acceptance contract. The audit did not create or run that test. Game interaction checks remain a
separate runtime/QA question after implementation admission.

## Verification record

- `RegistryBlock.kt` inspected at `81-99` and `120-133`: 17 manifest entries; Cable separately
  registered; HitBox uses the dedicated item class. Result: **PASS, 18 unique registered names**.
- JDK 8 `javap -p -c` run on all 18 original classes from `original/ASM.jar`; constructors' field
  loads recorded at offset 1. Result: **PASS, 18 classfiles found and inspected**.
- SHA-256 recorded for original `ASM.jar` and the version-matched Forge binary JAR, as listed above.
- JDK 8 `javap -p -c net.minecraft.block.material.Material` on the version-matched Forge JAR;
  rock/iron initializer and base methods inspected. Result: **PASS**.
- `rg -n 'field_151576_e|field_151573_f'` against version-matched `srg-mcp.srg`. Result: **PASS**,
  rows 4969 and 3757 as tabulated.
- Repository baseline was `d5d5943`; pre-existing dirty files were present in `ACTIVE.md` and three
  resources and were left untouched.
- Build, tests, game launch, and runtime material interactions: **NOT RUN** (report-only scope).
- Report whitespace check: `git diff --no-index --check /dev/null docs/reports/evidence/WP-M2-BO-047-material-source-map.md`. Result: **PASS, no whitespace diagnostics**; raw no-index status 1 denotes the expected new-file difference.

**Acceptance:** evidence inventory complete; repair is not admitted by this evidence package alone.

**Changed file:** this report only.

**Unresolved:** primary-owner disposition of the twelve confirmed source mismatches; runtime impact
remains unobserved.
