# WP-M2-ENG-105 — Primary combined-source validation

Date2026-10-09. Owner: primary integration/verification phase, not independent QA106.

## Frozen source and ownership

Asset author cf258c0435a93dca452982d98fa8a7e2d53a4e0b and runtime author
a20bfd08cff8256242e58350fa6868962eacc359 combined by primary merge
1b51036b6d3dc831efb4723b76aff573cb88a6ea in the isolated runtime worktree.
Both authors requested GPT-6 Sol/high. Runtime author quota-interrupted after its clean source
freeze; no source work was lost and no reset was used. USER `继续` authorized continuation;
primary completed combined validation without production edits. Runtime author report's pending
full-gate notes are historical and superseded only by this measured follow-up.

ADR018 records USER format/naming decisions and model-only adapter scope. Production delta
contains only modelLoader and caller *Model.kt paths. No business/Packet/NBT/registry/icon/texture/
GL-event owner changes. Source mapping is in105A/B reports; raw Material metadata retained in
conversion-manifest, no invented MTL or texture. Empty cartridge obj6 preserved by author fix.

## Primary verification

- Full58 input/output hashes matched pinned baseline/manifest;13 existing OBJ rename bytes identical.
- Exact58 name mapping and case-independent uniqueness; all23 expanded current model paths exist
  with exact case.45 exported models:119groups,62692vertices,91999triangles.
- Reviewed current OBJ parser and original wrapper adaptation; display-list keyed by group index,
  per-corner GL normal/UV, same cache/reload/dispose owner. No global Forge OBJ suffix interception.
- OPS28/SPS49/CIWS/UYK diff shows only model path/type changes, same transforms/group/light passes.
- JDK8 focused command: `./gradlew test --no-daemon --tests 'mil.usn.asm.modelLoader.*'
  --tests 'mil.usn.asm.machineI.cicClearBoard.ClearBoardCatalogTest'
  --tests 'mil.usn.asm.weapon.ciwsBlock1B.CIWSPresentationTest'`.
  Session71718 exit0,22s,12tasks3executed9up-to-date; XML5suites28tests,0skip/failure/error,
  preserved `/tmp/wp-m2-eng-105-focused.b109Ma/xml` before clean.
- Explicit AzulJDK8.0.502 JAVA_HOME/bin `./gradlew clean test assemble --no-daemon`:
  session35373 exit0,1m54s,20tasks15executed5up-to-date. XML83suites405tests,
  0skip/failure/error, preserved `/tmp/wp-m2-eng-105-full.8ZwRuu/xml`.
- Runtime JAR has58 OBJ,0 MQO,0 Mqo/Metasequoia classes; offline tools not packaged.
  Dev SHA256 d94fcd4d107ba9d690339f895c7b0dfc428fe80f12c12a8ba9f0a7732818f43f;
  reobf069c830d1e85ae5ee5629c73965981a7a52a09968cd11b54c7e328fcac1380bc;
  sourcesc8cfa2c1c3da64514bb5841c9405f621ad315623490f96ae218b33b95784ddcc.
- Clean candidate Git and diffcheck pass. Main cfg staged deletion/mcmod bytes unchanged;
  soundJSON608899f0...845c unchanged. Archive read-only, no game/save/server/EULA/push/reset.

## Next gate / limitations

QA106 distinct requested GPT-6 Luna/high verifies exact1b51036 in a fresh worktree. It must compare
runtime-parsed triangle corner position/UV/normal against pinned original parser, not trust author
roundtrip/count checks alone. No independent result yet, no main source integration.
No native visual/GL/rotation/F3T/audio/common-side server world/performance acceptance;
fullgreen is not zero-warning acceptance. Model conversion adds no new device business/catalog.
KI-022 remains registered and uninvestigated. Await independent disposition before integration.
