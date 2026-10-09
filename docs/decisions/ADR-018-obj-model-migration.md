# ADR-018 — Source-faithful OBJ model-format migration

Status: Accepted format/product direction by USER 2026-10-09 (`UYK_43.obj`, `SPY_1D_V5.obj`,
retain missile variant letters, directly migrate OBJ); bounded technical disposition by primary.

## Scope and naming

Convert all45 active MQO assets to true OBJ; rename13 existing OBJ without discarding variants.
The frozen58-entry mapping is `docs/model-migration/names.json`. Uppercase device/designation and
version tokens, lowercase extension; missile `_block` suffix retains variant letters (1A/3B).
No artificial extra number/Block0. Keep descriptive identity for unnamed devices/canisters/rounds;
SPG_62 is converted MQO, SPG_62_LEGACY preserves the separate old OBJ. Do not merge either.
Exact case-sensitive model ResourceLocations use USER's uppercase filenames; namespace and all
existing textures remain lowercase. This narrow exception supersedes only model-path lowercase
and MQO-format references in older presentation contracts, not registration names or item icons.

## Evidence-based loader adaptation

Current parser emits block-unit vertices, reversed fan triangles, per-corner UV and shading/facet
normals. Conversion exports exactly that rendered geometry, not newly baked author transforms.
Existing OPS/SPS/CIWS/UI groups, transforms, light passes and textures remain unchanged.
Existing source data remains recoverable from pinned Git baseline and immutable ASM-Recovere.

JDK8 javap of Forge1614 `obj.Face.addFaceForRender` sets one faceNormal, ignores vertexNormals,
and applies .0005 UV inset. WavefrontObject group regex allows only word/digit/dot names, not
original `$body`. Thus native direct rendering cannot preserve current normals/UV/group semantics.
Primary admits a minimal CPU OBJ mesh parser plus adaptation of the existing GL display-list
wrapper/cache, retaining per-corner normals/UV exactly, existing thread/reload/disposal owners.
This replaces the specification's native-OBJ default for these assets; no background service,
new event owner or generic material/shader framework. No common server reference to client GL.
Do not register an `obj` handler into global AdvancedModelLoader: that would replace Forge's
handler for other Mods. Existing ASM callers use CustomModelLoader directly; remove old MQO
registration and keep the OBJ adapter/cache owned by ASM only. Unrelated Forge native OBJ stays.
Model-only API types may be renamed/adapted across their existing model callers; no domain API,
protocol, NBT, registry, GUI, physics, Cable, power, collision or lifecycle behavior changes.
Keep MQO parser only in offline migration tools if needed, not game runtime or packaged assets.

## Materials and verification

Current renderers bind existing texture resources externally, including dynamic on/off textures.
Do not replace that binding with guessed MQO Windows paths or mandatory MTL. Preserve materials
as source metadata where relevant; absent legacy MTL does not justify fake PNG/material creation.
Conversion tool must reproduce all45 models from pinned original Git bytes, record input/output
hashes and compare groups/vertices/triangles/UV/normals against the pre-migration parser.
13 existing OBJ renames preserve bytes; no overwrites, case collisions or silent model replacement.
QA must check58OBJ/noMQO resources,23 runtime mesh paths, strict OBJ parsing including groups/
indices/normals, unchanged texture/icon bytes, source ownership, JDK8 focused/full assemble and
packaging. Author green is not independent QA. Native appearance/rotation/F3T/GL stays pending
user runtime acceptance; this decision does not authorize launching game/server or pushing.
KI-022 remains separately registered; no unrelated repair or save/EULA/reset/resource changes.
