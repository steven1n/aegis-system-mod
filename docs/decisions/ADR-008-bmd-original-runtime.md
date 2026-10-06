# ADR-008 — Restore the complete original BMD_L/BMD_R device-local runtime

- **Status:** Accepted — USER `继续` on 2026-10-06 in direct response to the named ADR-008 handoff
- **Date:** 2026-10-06
- **Owners:** User / primary project owner (Architecture)
- **Affected work packages:** WP-M2-ARCH-043, candidate WP-M2-ENG-044 / WP-M2-QA-045

## Context

User `同意 继续` on 2026-10-06 authorizes the BMD-first architecture order and preparation of its
contract. It is not acceptance of this previously unseen ADR. ADR-007 does not admit Tier C;
ADR-003 requires a new explicit registry/save/lifecycle decision. BO-040 and ARCH-042 establish
that original BMD Tiles own mutable angle, NBT and vanilla S35 despite static world models. They
cannot be implemented as empty Tier B presentation props, nor as invented ballistic sensors.

ARCH-043 studies the missing rotation-base documentation and resolves original bytecode/mappings.
It corrects BO-040/ARCH-042: `func_145829_t` maps to `validate`, not `updateContainingBlockInfo`.
The two default speeds of 18.0f are omitted from the child decompiler texts but present in both
original JAR constructors. No original logical port or BMD-specific rotation control caller was found.

## Decision

### Exact admission and identity

Admit only the complete original device-local BMD_L/BMD_R slice under current `asm`:

| Device | Block registry | Tile ID | Unlocalized Block name | Item icon |
| --- | --- | --- | --- | --- |
| BMD_L | `asm:BMDLBlock` | `TileBMDL` | `BMD_L` | `asm:bmd_l` |
| BMD_R | `asm:BMDRBlock` | `TileBMDR` | `BMD_R` | `asm:bmd_r` |

Keep separate final Block/Tile classes and ordinary ItemBlock identities. Do not rename existing
registrations, alter creative tab ownership, introduce temporary identities, import original
`AegisSystemMod` worlds, add aliases or create a generic display-only Tile. This is an additive
two-device Tier C contract, not a change to ADR-007's B1/B2 manifest or permission for other devices.
Both Blocks use original `Material.rock` (`field_151576_e`), not Material.iron copied from an existing
device template. Preserve original constructor properties; do not add hardness/resistance behavior.

### Device-owned angle behavior, unchanged accepted radars

New `machineO/bmd/TileBMD.kt` derives from existing `RotateModelTileBase` and
`ICableConnectableTile`, not current normalized `RotateModelTile`. It transplants original
`RotateModelTile`'s angle field, step, NBT and S35 bodies into the BMD-owned base. This inheritance
adaptation retains the existing speed/on-off capability but isolates the original state representation
from accepted OPS-28/SPS-49 interpolation. No shared rotation class, method, public API or existing
consumer is modified; no second scheduler/state cache is created.

Fresh child construction: angle=0f, speed=18f, rotateONOFF=true. On each installed Tile update,
after the current one-shot init hook, if enabled subtract speed once and reset to **360f** when
angle <=0. Do not normalize, interpolate, clamp, add a visible angle transform or create a timer.
Preserve original server ticking and client-local progression from the latest vanilla snapshot;
only the server's state owns saves. Client phase drift is not new gameplay authority and need not
be hidden by a new continuous sync stream. No consumer/control/gameplay uses client BMD state.

### Persistence and vanilla synchronization

Preserve only original BMD business keys plus vanilla Tile id/x/y/z:

| Key / type | Fresh constructor | Missing on NBT read | Persisted/synchronized meaning |
| --- | --- | --- | --- |
| `angle` / Float | 0f | 0f | Raw original angle, including 360f; no normalization |
| `angleSPD` / Float | 18f | 0f | Raw original per-update decrement |
| `rotateONOFF` / Boolean | true | false | Original update enable flag |

Read all three unconditionally via vanilla getters; the original read method overwrites constructor
defaults, so absent keys do **not** preserve 18/true. Do not add hasKey fallbacks, schema/version keys,
target/channel/power state or silent migration. Ordinary save roundtrip stores all three keys.
Original getter coercion/default semantics remain; no new numeric validation policy is invented.

Restore original `getDescriptionPacket` as vanilla S35 action1 containing writeToNBT output;
client onDataPacket reads it into the installed Tile. This is not an ASM discriminator, GUI request,
new audience or per-tick network stream. Do not add markDirty/broadcast every tick: the original step
does neither. Real save/rejoin and initial vanilla snapshot receipt require runtime QA; static
construction/NBT tests do not prove WorldServer delivery or continuous client-server phase equality.

Packet70 stays reserved/inactive and all existing Packet registrations/policies stay unchanged.
Do not port its original unsafe broadcast-before-validation handler, expose a rotation toggle or
claim restoring BMD restores every inherited original external packet capability. A later actual
BMD control route, if evidenced and requested, requires separate security/authority admission.

### Placement, installed lifecycle, physical Cable and break

Retain original float-first yaw formula, metadata flag2, one inherited delay10 Block schedule,
then existing TickEventManager.setUpdate. The scheduled callback is inherited empty, not recurring
work; pending vanilla TileTicks is a separate persistence effect from the three Tile keys.

On first installed Tile update, current final updateEntity → tryInitEntity calls each child's
initEntity once; preserve its existing dirty notification then **super.validate()**, not a cache
refresh or parent initEntity substitution. The BMD onUpdate runs once afterward. Keep canUpdate=true
and ordinary Forge Tile update ownership; no new manager/event/thread/forced-chunk owner. The
once-only claim counts the explicit init-time validate call, not Forge's separate installation/
revalidation calls; tests must not assert a single validate invocation across the whole Tile life.
Break calls original BlockContainer cleanup before setUpdateAuto(world.isRemote). No Tile-side
extra dirty notification/Cable membership, recurring Block scheduling or orphan global reference.

White physical Cable declaration and default zero endpoint extension only: White/Black arms may
join, Gray-only may not. No CableDevice, logical port/PortsContainer, Cable tick-phase registration,
Packet96 member, detection range, targets, CD/BMD-console relationship or simulated communication.

Preserve inherited unit collision/selection and ordinary survival/creative drop behavior. Expanded
render bounds are not enlarged physical collision, proxy ownership or multiblock placement.

### Presentation and loading

Original whole models `bmd_antenna_left.mqo` (obj2) and `bmd_antenna_right_uhf.mqo` (obj1), shared
`textures/models/wgb.png`, no emission or angle-dependent branch. Both render AABBs are
`(x-.3,y,z-.3) → (x+1.3,y+2.75,z+1.3)`. Use unchanged accepted live-world-metadata direction guard
and reload-aware CPU/display-list cache; no retained stale model or new shared renderer API.
Inventory/hand/drop remain original flat Block icons. Do not modify assets or add a 3D item model.

Keep Block/Tile registration in existing preInit, client TESR binding/preload in current client init.
Common classes remain dedicated-safe. No GUI/entity/Packet registration or other lifecycle changes.

## Alternatives considered

- Empty/non-ticking prop Tiles: reject; drops original mutable NBT/tick/S35 behavior and violates Tier C.
- Reuse normalized RotateModelTile directly: do not recommend; turns original 360 into0 and changes
  saved-angle semantics without a BMD need. Reverting that shared base would regress accepted radars.
- Device-owned original transplant above: recommended; source-faithful raw state and unchanged shared
  fixes, with a small explicitly mapped current-inheritance adaptation.
- Add visible rotation/radar ports or activate Packet70: reject as part of this slice; no evidenced
  device caller/product path, and the original handler conflicts with current security requirements.
- Keep all Tier C unexposed: remains valid if this Proposed contract is not accepted.

## Consequences

- Two final registry/Tile identities and three per-device NBT meanings become compatibility surfaces.
- These Tiles run original local updates even though static models do not display the angle; no
  optimization to non-ticking is silently introduced. No full ballistic-defense capability is claimed.
- Missing-key loads stop the local update flag by original semantics; normal newly saved Tiles keep
  complete state. Changing this later would require a save-default decision.
- Future integration must preserve these IDs/keys and not assume these antennas equal TileUYK43_BMD.
- Complete JDK8 focused/full build, independent QA and separately attributed real-game acceptance
  are required; no catalog count advances merely because this ADR or a code candidate exists.

## Compatibility and rollout

Existing current worlds/devices, Packet96/99 and all previous state contracts remain unchanged.
No prop-era BMD save exists in the accepted current manifest, so there is no temporary-ID migration.
The new current namespace is not an original-world import. Rolling back to a build without these
registrations requires first removing both placed devices and their stacks from inventories/storage/
drops; otherwise missing entries/data loss are expected, not a clean rollback.

The later USER `继续` responds directly to the ADR-008 acceptance/implementation handoff and is
recorded as acceptance of this already presented exact two-device decision, not just the earlier
architecture-order approval. No exact reply phrase is required; acceptance is scoped to this ADR.
ENG-044 owns exactly
fourteen production/test files listed in ARCH-043; QA-045 uses a clean independent frozen-candidate
worktree and report-only scope. No remote push without separate explicit authorization.

## Evidence

- Exact original source/studied-note/method/bytecode mapping and five resource hash comparisons:
  `docs/reports/architecture/WP-M2-ARCH-043-bmd-original-runtime-contract.md`.
- BO-040 (with attributed validate mapping correction), ARCH-042 and accepted ADR002/003/007.
- Original JAR hash `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`;
  version-matched Forge JAR hash `2507fd54ec59ffa40712205274dac2dedc0579b8a3112daeb8e2e76e4d5b584c`.
- `[CONFIRMED]` Original constructors/init/tick/NBT/S35/models and SRG/MCP validate mapping.
  `[INFERENCE]` Proposed device-owned ancestry adaptation and future integration/test boundary.
  Real BMD runtime/visual/queue/save delivery verification is `[NOT RUN]`, not an accepted product.
