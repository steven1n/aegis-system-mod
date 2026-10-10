# ADR-021 — New project identity and NeoForge 1.21.1 renewal

- **Status:** Proposed. Project planning is authorized; candidate identity and implementation are not accepted.
- **Date:** 2026-10-10
- **Owners:** User / primary project owner
- **Packages:** PRJ-RENEWAL-001, ARCH122 → ARCH123 → conditional ENG124 / independent QA125

## Context and explicit authority

USER requests a full brand/package/modid renewal project and final report. Follow-up choices:
the primary proposes names; include NeoForge1.21.1 in the project with implementation approved
separately; retain the old version and initially use new saves on the new version. This authorizes
planning only, not production rename, new repository creation, execution or remote mutation.

Accepted ADR003 protects current wire/save identifiers, ADR018 preserves uppercase OBJ source
names, and AGENTS requires JDK8 for the legacy project. A new identity and platform therefore
need an explicit target-scoped contract rather than silently rewriting those accepted decisions.

## Proposed decision (requires USER acceptance)

1. Adopt candidate Pelagos Naval Systems, modid `pelagos_naval`, root package `dev.pelagos.naval`,
   group `dev.pelagos`, entry `PelagosNavalSystems`, project `Pelagos-Naval-Systems`.
   Detailed identity inventory is in PROJECT-RENEWAL-001. Names remain proposals; no trademark,
   domain or distribution-platform availability claim. The package does not claim domain ownership.
2. Preserve legacy1.7.10 main/JDK8 and readonly ASM-Recovere. Future approved work uses a separate
   checkout/target for NeoForge1.21.1/JDK21, with exact dependencies, paths and tooling frozen before
   implementation. Do not globally relax legacy runtime/model/security rules or rename its origin.
3. New target uses new worlds and a new namespace. No old wire interoperability, old-world import,
   registry remap or NBT conversion is promised. Freeze explicit new registry/payload/state mapping
   before implementing each subsystem; old IDs and files remain unchanged on legacy main.
4. Preserve original business semantics and accepted safety boundaries using decompile_clean and
   studied documents. Only necessary new-platform glue is admitted by later exact contracts.
   This ADR does not choose a new scheduler, UYK mode ownership, packet audience, weapon behavior,
   public API or general persistence format inside a naming exercise.
5. Namespace/runtime resource paths are lowercase. Proposed new-target packaging keeps original
   uppercase model delivery files as provenance inputs and generates lowercase copies with mapping
   and hashes; user acceptance required for this target-only ADR018 adaptation. Do not alter meshes,
   UVs/normals/group names or the legacy uppercase sources to satisfy new paths.
6. Preserve equipment designations, real world models, original flat icons, original Cable item
   segment exception, smooth radar rotation, original credits/licenses and historical evidence.
   Source/asset redistribution licensing needs its own inventory before any release.
7. No new saves are created/opened, no game/server launched, no EULA accepted, no branches/repos
   renamed/removed and no push performed by this planning approval. Later execution and runtime
   handoffs need explicit scope and authority. Independent QA verifies rather than repairs production.

## Alternatives and exclusions

Global replacement on current main is rejected: changes mod identity/registry/resources and risks
current saves, injected classpaths and existing manual acceptance. Display-name-only change is
insufficient for USER's requested full identity renewal. Completing all original devices, new missiles,
logo art or redesigning the whole business architecture is not part of this planning authorization.

## Acceptance, rollout and rollback

ARCH123 must produce exact old→new mappings for packages/imports/reflection/core hooks/entry/config/
registry/payload/assets/lang/Gradle/metadata/tests/datagen plus a legacy-reference provenance allowlist.
No unused registration scaffolds may be counted as migrated business. Lock target versions and QA
commands; keep platform-independent original test criteria, adapt fixtures instead of deleting failures.
Review registration/lifecycle/network/storage contracts separately before corresponding implementation.

Only an approved implementation contract creates/changes the new target. New target production
identifiers must be consistently new; legacy tokens remain allowed in original mappings, license
attribution and immutable historical reports. Check packaged resources and native client/server boundaries.
Initial QA125 verifies bootstrap only; subsequent rendering and complete control-chain packages have
independent QA and user gates. Prior428 green and USER legacy acceptance do not qualify NeoForge.
Rollback keeps the legacy checkout/source/runtime available; it is not a reverse conversion of new saves.

## References

- `../projects/PROJECT-RENEWAL-001.md` — charter, identity table, dependencies and estimated budget.
- [NeoForge1.21.1 setup](https://docs.neoforged.net/docs/1.21.1/gettingstarted/) — Java21 target.
- [Resource locations](https://docs.neoforged.net/docs/1.21.1/misc/resourcelocation/) — lowercase paths.
- ADR002/003/006/018/019/020 — authority, legacy compatibility and retained product rules.
