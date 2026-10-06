# WP-M2-ARCH-049 — Original constructor Material correction ruling

## Decision

**ADMIT narrow source-fidelity repair**, primary owner2026-10-06, baseline d5d5943. User
`继续` after overall roadmap authorizes bounded M2 restoration. BO-047 independently verifies
all18 actual registered Blocks (16 device+visibleCable+hiddenHitBox),12 rock/iron mismatches,
6 matches. This is not source permission for NORA, new gameplay, geometry or a new catalog entry.

Primary read the complete corrected BO-047, independently checked STR/NOLQ2/HitBox original
constructors and Forge Material bytecode/SRG; source fields for remaining owners match the table.
Current BigBlockContainer is used only by SPY V5/V6, confirmed by active-source subclass inventory.
No accepted ADR selects iron for these12; only ADR-008 explicitly names rock and its BMD pair
already matches. ADR004's proxy geometry/ownership and existing item/visual rules stay untouched.
Hidden iron_block fallback is independent of Material; do not alter it.

## Why no new save/protocol/public-API decision is required

Original Material is a constructor argument, not a stored custom NBT field. Correcting the named
constant preserves registry/Tile IDs, class/constructor signatures, data schemas, packet IDs/payload,
port order, events/thread/authority, lifecycle callbacks and accepted rendering/placement code.
Do not add a Material parameter to the shared current base, bulk-format or change any other property.
This follows the original clean-source/JAR constant rather than a new balance choice. All original
source and studied-note row mapping is in BO-047; no guessed field name is used.

Forge JAR initializer independently confirms rock and iron both call setRequiresTool and share
solid/movement defaults; their map colors differ. Restore original rock identity/stone map color,
without promising unchanged external identity comparisons or claiming an observed mining/sound
failure. No custom hardness/resistance/tool/sound/flammability override is authorized. Actual game
interaction is a separate QA/user check; old product acceptance is not relabeled a failure.

## Frozen production scope

Exactly11 constructor-owner files; replace only the existing superclass Material.iron argument
with Material.rock. BigBlockContainer correction supplies both SPY variants, so12 actual Block
instances map to11 owners. No child SPY geometry/property/API edits needed.

- `src/main/kotlin/mil/usn/asm/machineO/nolQ2/BlockNOLQ2.kt`
- `src/main/kotlin/mil/usn/asm/machineO/norq1/BlockNORQ1.kt`
- `src/main/kotlin/mil/usn/asm/machineO/orq1/BlockORQ1.kt`
- `src/main/kotlin/mil/usn/asm/machineO/strAntena/BlockSTR.kt`
- `src/main/kotlin/mil/usn/asm/machineO/tacan/BlockTACAN.kt`
- `src/main/kotlin/mil/usn/asm/radar/ops20/BlockOPS20.kt`
- `src/main/kotlin/mil/usn/asm/radar/ops24b/BlockOPS24B.kt`
- `src/main/kotlin/mil/usn/asm/radar/ops28/BlockOPS28.kt`
- `src/main/kotlin/mil/usn/asm/radar/sps49/BlockSPS49.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/BlockHitBox.kt`
- `src/main/kotlin/mil/usn/asm/block/hitbox/BigBlockContainer.kt`

One new focused test owner:
`src/test/kotlin/mil/usn/asm/registry/MaterialProvenanceTest.kt`.

The test maps actual RegistryBlock registrations plus separate Cable to original expected Material,
covering all18, with14 rock/4 iron expected after repair. It verifies healthy ClearBoard/UYK43/UYK44/
Cable iron and BMD rock stay unchanged; hiddenHitBox remains hidden and iron_block texture fallback
unchanged. Verify no registry count/name/order changes, no extra subclass of shared BigBlockContainer,
and retain geometry/placement/rotation/item/resource regression. Do not add a generalized material
registry/service or require original JAR on every future test run; a precise provenance fixture/table
from verified original constructor evidence is sufficient.

## Engineering and independent QA gate

ENG-050 gets a clean independent worktree after this ruling and BO047 are committed; only11
one-token source edits and the new test, exactly12 paths. Source writer actual gpt-6-sol/high,
no docs/resources/archive/other edits. Run JDK8 focused MaterialProvenanceTest plus RegistryBlock,
ModelLoader, BMD and existing geometry/collision/placement/rotation tests as appropriate, then
clean test assemble. Freeze exact candidate source/map/diff/XML/tasks/artifact identity.
Primary alone records shared ledgers/source report and integrates.

Distinct QA-051 author, gpt-6-sol/high, reads exact base/diff/original source/notes/JAR independently,
writes one QA report, no fixes. Reproduce focused/full JDK8; inspect packaged Material fields for
all18 and no other source drift, healthy/control values, original assets/registry/Packet/NBT unchanged.
Actual save/rejoin/drop/mapcolor/player-facing behavior is NOT RUN unless observed separately.
No game/EULA/push/other TierC task is automatically authorized. All229/229 previous evidence is
baseline only until this candidate is independently run. Product catalog count remains28/46.

## Protected state / limits

Main staged cfg deletion and dirty sounds/mcmod remain excluded; historical dirty worktrees and
archive remain untouched. No renderer/model/texture, SPY component/proxy placement/collision,
OPS28/SPS49 smooth motion, Cable item segment or business behavior changes. No branch cleanup,
remote operation or source refactor inside this repair. If tests/code require a larger change,
stop and return to this primary architecture gate rather than expanding the package silently.
