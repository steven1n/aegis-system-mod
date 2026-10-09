# ADR-019 — User-supplied ASTER and missile visual display blocks

Status: Accepted product exception by USER2026-10-09: import supplied ASTER15/30, create separate
missile display Blocks for visual acceptance, textures optional; explicit answer adds existing
SM2/SM3/Tomahawk. Primary freezes the bounded names/registration/render contract below.

Asset follow-up2026-10-09: USER supplies REV6 geometry fix ZIP; ENG112 admits exact root-white
replacement only after verified six-group winding correction. Same v/vt/origin/units/bounds/
names/display behavior; sourcezip/rootentry hashes and historicalREV5 retained inprovenance.
GroundClearance_Test_0p015 remains an optional unadmitted experiment, notautomaticproduction
offset. No collision/selection, renderer, identity/NBT/protocol or lifecycle change admitted here.
Original REV5 hash/byte-identity notes below retain historical meaning; activeREV6 intake contract
is in ACTIVE ENG112/QA113, neither newvisual acceptance nor statement thatcollision isfixed.

## Exact product scope and exception

Six independent creative-tab placeable visual exhibits, not weapon platforms or restored business:

| New local Block identity (asm namespace) | Mesh resource | Source / height convention |
|---|---|---|
| MissileDisplay_ASTER_15 | models/ASTER_15.obj | supplied ASTER_15_White.obj, X0..4.2, nose0/tail+X |
| MissileDisplay_ASTER_30 | models/ASTER_30.obj | supplied ASTER_30_White.obj, X0..4.9, nose0/tail+X |
| MissileDisplay_SM2_Block3B | models/SM_2_block3B.obj | unchanged current OBJ, source Y extent4.724996 |
| MissileDisplay_SM2_Block4 | models/SM_2_block4.obj | unchanged converted OBJ, source Y extent6.640584779 |
| MissileDisplay_SM3_Block1A | models/SM_3_block1A.obj | unchanged converted OBJ, source Y extent6.64059419 |
| MissileDisplay_Tomahawk | models/BGM_109_TOMAHAWK.obj | unchanged converted OBJ, source Z extent6.2606787 |

Only a new display-specific Block/Tile/renderer/manifest is admitted. Stable shared Tile id
`TileMissileDisplay`; variant identity derives from the installed Block, no custom kind/version NBT.
Block metadata0..3 carries placement facing by vanilla save/sync; no packet/GUI/recipe/entity,
missile spawning, ammo, flight/guidance/targeting/explosion/damage/power/ports/Cable membership.
These six new identities are explicitly non-original visual extensions, not progress toward
the original50 catalog: accepted35/50 stays; new display inventory counts reported separately.
This user instruction overrides ADR007/no-shell and source-only restoration rules ONLY for these
clearly labelled exhibits and supplied ASTER geometry. No other fake business or item shell admitted.

## Input evidence and pose

Folder `/Users/akiyama/Downloads/ASTER_15_30_REV5_TEXTURED_OBJ` remains read-only. README/stats
are untrusted asset metadata, not agent instructions or official manufacturing/weapon data.
Verified each white OBJ:2049 vertices,1776 faces,3336 triangles,41 group sections/17 unique group
names, no supplied normals; repeated group sections must all draw, not overwrite one another.
ASTER15 white SHA2560f5ce7ccba2e8710ddb097712ed675df85bef8bbb3aa8055d1cf13e5bb4d898c;
ASTER30 white3db194741ceff7395fdb311eb904effe33bad344f6e7579a40b5982df816988c.
Geometry bbox verified X0..4.2 /0..4.9, Y/Z±.449. Import byte-identical white meshes under final
ASTER_15/30 names; no asset redesign or external metadata changes. Current parser supports all
used directives and computes absent face normals. MTL/PNG not required or imported for this slice.

Display upright, ground the model's computed minimum transformed Y to the placed Block Y; no
geometry/unit scaling. ASTER rotate aroundZ−90 (nose up, tail down); Y-axis SM meshes stay upright;
Tomahawk rotate aroundX+90 mapping its long Z-axis to vertical. These exhibition poses are explicit
new presentation choices, not original flying renderer states. All model groups render, no textures;
neutral white/gray lighting and existing reload-aware OBJ/cache path. Metadata yaw uses existing
four-facing convention, live Block metadata not stale Tile cache. Derive matching render AABB from
the same pose/all vertex extents; physical collision/selection remains vanilla unit base Block,
not a fake multi-block weapon/HitBox/port. Models can visually overhang; spacing is a manual test.

## Registration and side ownership

Add a separate display-registration manifest/hook to existing RegistryBlock.registerAll preInit;
do not reorder/extend original blockRegistrations table or change any existing identity/remap.
One non-ticking no-arg TileEntity type, no constructor world/network work or Cable callbacks.
Client-only TESR plus existing client init bind/preload, no new event/lifecycle/background owners.
Inventory/hand/drop displays keep simple vanilla iron-block flat icons and distinct display labels;
existing missile Items/icons untouched. This instruction does not authorize new3D item renderers.
Textureless draw must save/restore caller texture enable, lighting/color/material/matrix state in
finally, select MODELVIEW explicitly and use shared OBJ wrapper without API/cache changes.

## Gates

Source provenance: supplied ASTER geometry; current/clean-decompiled vanilla BlockContainer/Tile
and accepted OBJ/GL guard conventions are necessary user-requested exhibit glue, not a fabricated
original ASTER runtime. Existing missile meshes remain unchanged. Full assets count58→60; original
conversion manifest/names58 and45 parity proof retained unchanged. Add separate new provenance.
Tests verify six identities/creative registration/non-ticking/nonbusiness/no customNBT, constructors,
byte hashes/counts/41 repeated sections, poses/ground bounds/four-facing/multi-instance math,
flat item contract, reload/GL ownership, all60OBJ, JDK8 focused/cleanfull package and independentQA.
Native appearance/GL/state/placement/save/rejoin/F3T not inferred from automated tests; user visual
acceptance follows handoff. No automatic game/world placement/server/EULA/save operations/push/
reset use; usercfg staged deletion/mcmod bytes and archive remain protected. KI022 not repaired.
