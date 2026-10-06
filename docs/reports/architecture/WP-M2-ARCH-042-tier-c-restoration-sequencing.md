# WP-M2-ARCH-042 — Remaining Tier C restoration sequencing

## Review status

**COMPLETE — EVIDENCE SYNTHESIS, NOT IMPLEMENTATION ACCEPTANCE**, 2026-10-06.
This is the one-shot 04:00 Asia/Singapore continuation,
not a recurring development run. No Tier C implementation is admitted by this document. ADR-007
remains Accepted and unchanged; its explicit Tier C exclusions require separate architecture admission.

## Baseline and evidence boundaries

- Active repository: `/Users/akiyama/IdeaProjects/Aegis-System-Mod`, main `e408e2d` at audit start.
- Archive: `/Users/akiyama/IdeaProjects/ASM-Recovere`, clean main `5b34b25`; read-only evidence.
- Original `original/ASM.jar` SHA-256:
  `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
- Accepted catalog: 26/46 logical entries, 28 stacks (Cable contributes three); this is not 26
  complete business runtimes. Remaining: 18 Tier C Blocks plus ESSM/SRBOC Items with unresolved icons.
- STR/TACAN source `575faf6`, QA report `bf78b70`, passive EW source `3192bbd` and QA `8ac51a2`
  are main ancestors (individual `merge-base --is-ancestor` checks exit 0).
- ClearBoard source branch `be81242` and QA branch `d86293d` are not main ancestors (exit 1), but
  this is not missing integration: main `ad3b835` is an ancestor, its production/test tree matches
  `be81242` (`git diff --stat be81242 ad3b835 -- src/main/kotlin src/test/kotlin` empty). The QA-032
  report is present on main with separately attributed later acceptance additions. Do not merge old
  branch histories just to make ancestor tests green.
- Live remote checks: active origin/main `4f2d6522b8b60250937a43362ee2ee15b34a56ca`; archive
  origin/main `5b34b25a75af3709ae19392122dabd428d428ace`. Active main starts 45 commits ahead.
  This run has no remote-push authorization.

## Git protection and concurrent ownership

Main's protected staged deletion is `src/main/resources/META-INF/AegisSystemMod_at.cfg`.
Unstaged user files and audit-start SHA-256 values:

- `src/main/resources/assets/asm/sounds.json`:
  `608899f0ac6bf34474245886a4b18067664cf307fc08e30ab0fc8c89ff84845c`.
- `src/main/resources/mcmod.info`:
  `a4d128a0e1976e6851864284780c37c8fda8002e78c12ad6e3aac5e49041c1ef`.

All active-repository worktrees were inspected. Besides main's protected resources/new audit docs,
the historical ARCH-006 worktree has an unstaged rendering specification and BO-005 worktree has an
untracked BO-011 report. Neither is touched, integrated, archived or cleaned here. Latest ENG-037 /
QA-038 worktrees were clean. Archive has one clean worktree.

BO-039/040/041 are independent GPT-6 Sol/high subagents in a shared checkout; each owns exactly one
different report, with no source/resource/shared-ledger writes, commits or child delegation. The
primary owner alone reviews evidence and edits shared task/status documentation. No implementation
agent or historical same-level task is running for this continuation.

## Review inputs

The primary reread root AGENTS, ARCHITECTURE, ROADMAP, ACTIVE, BACKLOG, COMPLETED, BUILD_STATUS,
KNOWN_ISSUES, all four relevant local AGENTS, lifecycle/rendering/networking/gui/radar specifications,
ADR-002/003/007, ARCH-023, BO-022 and WORK_PACKAGE_TEMPLATE; archive AGENTS/MIGRATION also reread.
Group source/runtime reports:

- BO-039: Electric, UYQ21, RadarGui/LSD (3).
- BO-040: BMD_L, BMD_R, FCS-2, NORA-1, SPG-62, SPQ-9, USC-42 (7).
- BO-041: CIWS, Mk.137, Mk.141, Oto127mm, Mk45 mod2/mod4, Mk.158/Mk.159 VLS (8).

The primary independently read Electric Block/Tile plus studied Tile note; all seven sensor Tile
roots and their BMD/rotation/fire-control bases; BMD Block/model/renderer source and studied notes;
original RotateONOFFMessage and studied note; current rotation bases, UYK BMD/SatelliteTR/DataLINK11,
Tile stubs, Cable interfaces, registry/security manifest, Link11 and CustomTileEntity. Audit report
coverage remains evidence review, not actual gameplay verification.

## Primary bytecode findings

`[CONFIRMED]` JDK8 `javap -p -c` of original TileBMDL proves constructor `angleSPD=18.0f`, which is
missing from the clean-source TileBMDL text and its short studied note. `initEntity` invokes
`TileBMD.func_145829_t` (**validate**, corrected by ARCH-043), not `super.initEntity`. Original RotateModelTile
bytecode confirms three NBT keys (`angle`, `angleSPD`, `rotateONOFF`), subtract-then-reset-to-360
update behavior and vanilla S35 action 1. Current shared rotation logic is accepted normalized,
shortest-arc interpolation for OPS-28/SPS-49 and must not be reverted to reproduce another Tile.

`[CONFIRMED]` BMDL/BMDR model/renderer source renders the whole model without an angle branch.
Inherited mutable rotation state is not evidence of visibly spinning BMD geometry, nor does it
establish a logical Cable port or a new BMD sensor range. Source evidence must not invent either.

`[CONFIRMED]` Original RotateONOFFMessage is discriminator 70 on SERVER and CLIENT, not 91
(91 is the original registration source line). Its original handler sends all before validation;
current shared setters have these calls commented out and Packet 70 is reserved, not active.
Directly copying the unsafe original handler conflicts with current security/authority rules.
Activating it is a separate architecture/security gate, not an automatic catalog prerequisite.

## Final sequencing and disposition

Primary correction 2026-10-06 (ARCH-043): the original init invocation's previously recorded MCP
label was wrong. SRG row19249 maps func_145829_t to validate; updateContainingBlockInfo is
func_145836_u. Original CustomTileEntity and Forge bytecode confirm the distinction. This is an
evidence correction, not a code fix or a new acceptance claim. User `同意 继续` subsequently
authorizes the BMD-first contract preparation; the exact new ADR-008 remains Proposed until accepted.

The three reports account for **3 + 7 + 8 = 18 distinct Tier C Blocks**, with all original Block/Tile
IDs and client bindings, reachable/stub distinctions, source/studied-note mapping and explicit
uncertainties. This meets the audit goal; it does not meet implementation/runtime acceptance.
Known original failures were investigated rather than rewritten into invented capabilities.

| Candidate boundary | Entries | Minimum connected outcome / remaining gate |
| --- | ---: | --- |
| BMD pair | 2 | Original placement, physical Cable declaration, mutable angle tick/NBT/S35 and real models; no original logical port or visible angle-driven spin. Decide complete-original-behavior admission and device-local versus accepted shared angle semantics. |
| Electric | 1 | Seat spawn/mount/sync/cleanup and evidenced screen/link outcome. Original GUI dispatch expects UYQ21, and link producer is not found; do not invent either. |
| UYQ21 | 1 | ADS/WCS/CD route, seat/power/mode and at least one supported target/launch GUI mode; other unsupported modes cannot appear functional. |
| RadarGui/LSD | 1 | Exact multiblock/proxy placement, five seats, ADS/CD live radar, secure recording/playback/file lifetime and GUI; failed original lambdas require more study. |
| NORA-1 | 1 | White master peer → UYK44 SatelliteTR → CD with original, observable structural/data outcome; current peer is port-only. No invented satellite transmission. |
| USC-42 | 1 | Powered USC → UYK44 DataLINK11 → UYK43 LINK/CD route, real Link11 result and cleanup; Packet64/rotation-base/NBT/security gates. |
| FCS-2 + SPQ-9 | 2 | GunFCS target assignment and actual gun route; original live-server-target clearing must be explicitly preserved or repaired, not silently corrected. |
| SPG-62 | 1 | MissileFCS → WCS → CD, up-to-six target terms, averaging/aim and missile callback/cleanup; bytecode resolves inverted decompiler loop but not missing current missile path. |
| CIWS | 1 | Powered connected target acquisition → three-round fire → registered bullet impact/cleanup, actual ammo consumption and save/sync. |
| Oto + Mk45 mod2/mod4 | 3 | GunLI/UI + appropriate FCS + ammo/projectile/cartridge chain; shared fire semantics and variant studied-note gaps must close. |
| Mk.137 + Mk.141 | 2 | Separate product choices for original direct-click/always-false gates and null launcher path; SRBOC icon remains blocked. No invented Harpoon entity. |
| Mk.158 + Mk.159 VLS | 2 | Inventory/modules/cell GUI → supported SM2/TcTM launch/replication/canister replacement and ticket cleanup; original shared32 versus Mk15864 geometry mismatch is unresolved. |
| **Total** | **18** | **All remain unexposed.** |

### Architecture choice and order

Recommend **BMD pair architecture first**, not Electric implementation first. BO-039's Electric
recommendation is source-local, not an admitted working GUI/link slice. BO-040 shows the BMD pair
has no original port/GUI/weapon/entity dependency; its meaningful burden is actual original mutable
state, placement, persistence and synchronization. Admission must recognize that full original BMD
behavior does not include a new rotating visual or a invented ballistic-sensor output. This is a
proposed separate Tier C contract, not reclassification as Tier B or relaxation of ADR-007.

Before BMD implementation, USER/architecture must accept exact registry paths
`asm:BMDLBlock` / `asm:BMDRBlock`, Tile IDs `TileBMDL` / `TileBMDR`, the three original NBT keys,
vanilla S35 action1, 18-degree state updates and original placement schedule/dirty notification.
Original angle reset-to360 versus current accepted shared normalization must be resolved explicitly
in the device contract; no change to OPS-28/SPS-49 or common interpolation is permitted. Packet70
remains inactive unless a separately proven caller and secure authority route are admitted.
Common base ancestry/adapter ownership, missing-key defaults and duplicate init/update avoidance
must be settled in that contract before Engineering, not guessed by an implementer.

After that, independently investigate NORA's smallest real outcome and CIWS's complete autonomous
route. USC needs data-link/power/rotation admission; LSD needs seat/recording/multiblock admission.
Naval guns, FCS/SPQ and UYQ21 have a **coupled acceptance boundary**, not a fake circular sequence
of independently exposed half-devices: choose one complete gun/FCS/control route, prepare shared
infrastructure without public exposure, then accept the route before adding variants. VLS/SPG
depend on a supported missile chain; Mk158 capacity and Mk137/Mk141 original gaps require explicit
decisions. There is no permission to replace ESSM/SRBOC icons or support original-save namespaces.

Only independent read-only investigations can continue in parallel now. Implementations serialize
shared RegistryBlock/proxy/network/GUI integration unless worktree/file contracts explicitly split
them; QA starts against a frozen candidate and never refactors production code. No implementation
is READY, and no implementation QA package is running for these audits.

### Proposed minimum BMD work-package chain (not admitted)

**WP-M2-ARCH-043 — BMD full-original behavior contract**

- **OWNER ROLE:** primary owner, Architecture; USER owns admission and major decisions.
- **SUBSYSTEM:** BMD_L/BMD_R only.
- **OBJECTIVE:** settle the above registry/save/lifecycle/state-vs-visual boundary; produce a focused
  Proposed additive ADR and exact Engineering/QA contract, then obtain acceptance.
- **READ FIRST:** AGENTS/startup docs, local rendering/networking/radar rules, ADR002/003/007,
  ARCH023/042, BO040, original BMD/rotation Block/Tile/model/renderer sources and notes/bytecode.
- **SCOPE:** ACTIVE and a new
  `docs/reports/architecture/WP-M2-ARCH-043-bmd-original-runtime-contract.md`; if needed
  `docs/decisions/ADR-008-bmd-original-runtime.md` as Proposed only. No automatic Accepted status.
- **DO NOT CHANGE:** code/tests/resources/archive, existing ADR007/Packet IDs/NBT owners/shared
  rotation, OPS28/SPS49, other Tier C devices, user resources, remote refs.
- **ACCEPTANCE CRITERIA:** full original state and presentation explained; missing studied base
  evidence filled in the active report; exact NBT defaults/angle representation and side authority;
  no invented port/spin/range; named lifecycle and registry admission explicitly accepted by USER.
- **VERIFY:** exact constructor/init/tick/NBT/S35/Block callbacks via JDK8 javap/source/notes,
  inspect base/packet caller inventory, diffcheck; no runtime PASS from static inspection.
- **REPORT:** contract, Proposed/Accepted distinction, user choice, exact paths/defaults and
  production ownership; Engineering stays BLOCKED until acceptance. Current state: **BLOCKED USER**.

**WP-M2-ENG-044 — Paired BMD restoration (candidate ID reserved, not ACTIVE)**

- **OWNER ROLE:** primary implementation or scoped Sol/Luna implementation subagent after acceptance.
- **SUBSYSTEM:** BMD pair, dependent on accepted ARCH043/ADR.
- **OBJECTIVE:** transplant the admitted complete original Block/Tile/state/TESR slice, not a prop shell.
- **READ FIRST:** startup/local docs, accepted ARCH043/ADR, BO040 and exact original source/study map.
- **SCOPE:** new device-owned Block/Tile/Model/Renderer under `machineO/bmdL` and `machineO/bmdRUHF`,
  admitted shared `machineO/bmd/TileBMD.kt`, exact RegistryBlock/proxy additions; focused
  `machineO/bmd/BmdCatalogTest.kt`, RegistryBlockTest and ModelLoaderTest additions. Final exact file
  ownership and base strategy must be frozen by ARCH043 before dispatch; independent ENG worktree.
- **DO NOT CHANGE:** existing shared rotation/interpolation, packets, other devices, resources/icons,
  archive, lifecycle owner or compatibility surfaces not explicitly admitted.
- **ACCEPTANCE CRITERIA:** exact two identities/icons/models/facings/state/defaults/S35; one canonical
  installed Tile per device, no logical Cable member/port or invented GUI; accepted tick/save/reload/
  break cleanup, multi-instance/render isolation and source map; no regression of accepted radars.
- **VERIFY:** focused JDK8 tests then clean test assemble, exact path/source/bytecode scope, packaged
  common-side isolation and frozen artifact identity. Actual game matrix handed to independent QA.
- **REPORT:** exact SHA/base/worktree/map/glue/tests/hash and PASS/FAIL/NOT RUN; scoped local commit
  only after authorization; no merge/push by subagent. **BLOCKED, not dispatched.**

**WP-M2-QA-045 — Independent BMD acceptance (candidate ID reserved, not ACTIVE)**

- **OWNER ROLE:** independent scoped QA, never the implementation author.
- **SUBSYSTEM:** frozen ENG044 and accepted regression baseline.
- **OBJECTIVE:** verify source fidelity/full slice and diagnose without production fixes.
- **READ FIRST:** startup/local/accepted ARCH043/ADR, ENG044, BO040 exact source/bytecode/study map.
- **SCOPE:** clean independent QA worktree, generated build output and one named QA report only.
- **DO NOT CHANGE:** production/tests/resources/archive/shared ledgers, EULA consent or remote refs.
- **ACCEPTANCE CRITERIA:** focused/full JDK8 and exact packaging/common-side PASS; separately observed
  game placement/facings/items/models/Cable physical-only/save/rejoin/chunk unload/break/F3T,
  NBT/state sync and OPS28/SPS49 regression; no claimed visible BMD spinning requirement.
- **VERIFY:** clean test assemble with XML totals/artifact hash; two differently oriented instances;
  observe server state/client join synchronization, no duplicate init/update/orphan topology; real
  queue/TileTicks and dedicated-world checks remain NOT RUN unless actually instrumented/run.
- **REPORT:** frozen SHA/environment/scope/commands/XML/hash and independently attributed matrix;
  user overall acceptance separate from observed checks. **BLOCKED by ENG044, not dispatched.**

### Other gate outcomes requiring user/architecture disposition

- Electric's unmatched GUI entry and missing C&D link producer: investigate provenance or defer;
  neither a new screen nor invented power/link behavior is authorized.
- FCS original live-target clearing is verified through `javap -v` bootstrap `WeaponEntityData.isDead`
  and control-flow offsets14–75. Faithful bug preservation and intentional repair are different
  product choices. Do not import a broken server target flow and label it working fire-control.
- Mk141's disabled/null original path and Mk137's direct bypass cannot become operational weapons
  merely by transplant; choose source-faithful disabled behavior or separately authorized repair.
- VLS init/module semantics, Mk158 capacity, unsupported missile types and original missing-entity
  paths remain evidence/compatibility gates. Missing variant notes require exact method study in
  active evidence reports; archive reference files remain immutable.

The primary spotchecked original registration `ModAegisSystem.kt:297–331,373–425`, Electric model
and original GUI dispatch, Mk141 `canLaunch` and null target-launch bytecode, Mk41 base/ Mk158 cell
source, and FCS dead-target bytecode in addition to the BMD inspections above. Reports were reviewed
for namespace versus resource-domain confusion, omitted model groups and suspicious invokedynamic
semantics; those corrections were made by their report owners before integration.

## Verification record

Read-only targeted source/note/bytecode and Git checks were run. `javap` used Azul JDK8 at
`/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`; original JAR hash and
remote refs were inspected, and exact latest-package integration versus copied-source history was
distinguished. Some guessed inventory paths did not exist; exact paths were subsequently resolved
with `rg --files` (not evidence of a production defect).

Fresh full build, client launch, dedicated world, per-device manual runtime, GL and scheduler/TileTicks
instrumentation: **NOT RUN** for this documentation-only audit. Previous independent 222/222 JDK8
tests and overall user STR/TACAN acceptance are inherited baseline evidence only, not this run's QA.
No source/test/resource/archive edits, EULA acceptance, merge, or remote push.

Primary final checks: all seven weapon studied-note directories reconcile to 29 actual files;
main `git diff --check` exits0. Each of the four new reports passed
`git diff --no-index --check /dev/null <report>` with no whitespace diagnostics (exit1 means new
content differs from `/dev/null`, not a whitespace failure). Only ten owned documentation paths
are authorized for the local audit commit. The user's staged cfg deletion is excluded by explicit
path-only commit; sounds/mcmod hashes and the remaining staged deletion are rechecked afterward.
