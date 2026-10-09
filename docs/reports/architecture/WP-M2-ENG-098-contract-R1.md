# WP-M2-ENG-098 contract R1 — Existing assertion scope synchronization

- **Status:** Approved by primary architecture review on2026-10-09 under Accepted ADR017.
- **Authority:** No product/public API/wire/NBT/identity/lifecycle change. This revision adds only
  necessary existing test-file scope to verify the already-admitted canonical CIWS/static ports.
- **Parent contract SHA256:** 0c5092091c90e21d6c9f301aba18fce7da46694050827da635a40737f45ae409.
- **Production scope:** same32 maximum Kotlin paths; no extra production paths or semantic permission.
- **Test scope:** original12 plus the following three =15 maximum paths.
- **Owner:** same sole Implementation author/worktree, later independent QA099.

## Exact additional paths and permitted edits

1. src/test/kotlin/mil/usn/asm/registry/RegistryBlockTest.kt
   Add canonical CIWS_Block1B to authoritative manifest expectations; expected tail includes
   CIWS before hidden HitBox. Preserve all existing identities/relative ordering/constructor/
   creative/migration/uniqueness assertions. Do not hide CIWS in a separate registration outside
   RegistryBlock.blockRegistrations.
2. src/test/kotlin/mil/usn/asm/registry/MaterialProvenanceTest.kt
   Add CIWS_Block1B→Material.rock at the matching canonical position, originalconstructor evidence
   ARCH096/clean BlockCIWSBlock1B. Registry entries20→21, registry+Cable21→22, rock16→17;
   existing iron5/old material pairs remain. Do not alter production materials to keep old counts.
3. src/test/kotlin/mil/usn/asm/cable/serializer/CableStateCodecTest.kt
   Update WCS allPorts().third infinity-receiver count1→2 (UYQ21 plus CIWS).
   Keep encoded WCS existing finite-master payload exactly1 byte and common codec unchanged;
   infinity receivers themselves write no bytes. Add source-backed exact typed CIWS bridge
   snapshot/restore fixtures if needed; preserve ADS/CD/UYQ/USC/order/trailing existing guarantees.
   No lazy runtime WCS port registration just to satisfy a bare-WCS fixture.

## Evidence and disposition

The initial author full build ran390 tests and failed4 legacy assertions in these3 files.
The author briefly tried a separate CIWS registry and lazy WCS-port registration to preserve old
assertions; primary rejected both as unapproved manifest/lifecycle accommodations. Author reverted
them before quota interruption. Any green result from those workarounds is obsolete and must not
be promoted into candidate acceptance. Original/final failure evidence remains separately recorded.

Primary directly read all3 tests and currentproduction: static PortsContainer(cd,uyq21,ciws) is
restored; normal blockRegistrations includes CIWS_Block1B before HitBox. Bytecode/clean source
supports original rock material and static typed ports. These necessary assertion updates do not
require a new USER product decision, and do not relax production semantics or previouslyaccepted
guards. Existing375 tests stay present; expect changes only to new-feature shape expectations.

## Required repeat and freeze

Read this revision with original contract and Accepted ADR017. Implement allowed assertion updates
with apply_patch, retain focused XML before clean, then rerun JDK8 focused including these3 classes
and clean test assemble on FINAL source. Record exact candidateSHA/report/XML/suites/counts/
fail/errors/skips/exits/tasks/JARhashes/diffcheck/scope and original source/glue mapping.
Source/event/GL/packet/ticket failures remain implementation blockers even if all tests turn green;
no fake allcriteria PASS from arithmetic/constants-only fixtures. Native evidence remains NOT RUN.

No resource/archive/other test/production/contract changes, remote/game/server/EULA/world/auto-reset
permissions are added. Parent contract and original evidence reports stay immutable.
