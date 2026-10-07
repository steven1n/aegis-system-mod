# WP-M2-ENG-075 — Original UYK selectors and Gray surface relay candidate

## Current acceptance update — 2026-10-07

USER QA077 `验收通过 请继续` accepts scoped handoff overall; ENG075/QA076/QA077 COMPLETE.
Source92ceec9/independent81/289 unchanged; startup/save/normalexit/post-exit package separately
recorded inQA077, not per-check visual/GL/rewiring observations.33/50/35 unchanged, no push.
Earlier candidate record and automatic/runtime limits below remain historical.

## Frozen candidate / provenance

- **Date:**2026-10-07; USER `确认` accepts ADR012 architecture, not new product/runtime results.
- **Source:**92ceec9c4c45ab271530694b11537543de5d15fe on codex/wp-m2-eng-075, clean worktree
  `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-075`; parent9c1b77e625c3a4f1023a3475407afc5192de17a1.
- **Scope:** exactly6paths,3production/3tests; frozen13path maximum respected. No shared widget/
  container/router/packet/policy/lifecycle/Cable algorithm/registry/NBT/resource change.
- **Authors:** initial Sol/high partial source interrupted by quota before tests/commit; USER
  requests continuation, Luna/high resumes same worktree without resetting. Root reviews/source
  mapping/architecture/docs/integration; distinct Luna/high QA076 repeats after this freeze.
- **Disposition:** source92ceec9 and independent reportac2d73c fast-forward integrated to local
  main; independent81/289 PASS / USER RUNTIME PENDING. No product COMPLETE or all22-mode business
  acceptance, game launch or remote push. Source author's self-check remains separately attributed.

## Exact changed files and original source map

| Active path under src | Original method / studied evidence | Admitted adaptation |
| --- | --- | --- |
| main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt | archive gui/UYK43GUI/UYK44GUI constructors, callbacks/tick; gui/newGui radio/OnOff/NGui/Text/GuiElement/GuiContainer; corresponding notes, ARCH072/070 JDK8 map | 400×220 black roots and original8/12 grids/widgets; private source-shaped Unicode OnOff renderer, readonly existing CommonVars font; guarded existing Forge input/window and server-confirmed state rather than original UYK44 client mutation; remove added direct Power |
| main/kotlin/mil/usn/asm/gui/UYKModeSelectionState.kt | original RadioButtonController mask6/onButtonClick/setValue; original SPY getSpy1DAng/lambda and KotlinUtil.bitSetFromIndices; ARCH072 | internal client-only layout/request/refresh/loaded-peer projection seams; ModeNone on selected click, no send on refresh; actor/world/installed-family checks, malformed metadata ignored; BitSet not count |
| main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44SurfaceRadar.kt | original missing initializer settled by JDK8 constructor Gray29/MasterPort45–57; original TileUYK44.info→BlockUYK44 Gray+White, ARCH073/Accepted ADR012 | only cdPort Gray and Tile infoGray+White; existing White sensor leg/ports/order unchanged, no dual-master fallback/world migration |
| test/kotlin/mil/usn/asm/gui/UYKModeSelectionGuiTest.kt | independent literal8/12 layout/enum expectations and above selector/BitSet maps | real GuiButton ID/helper callback closure and installed testWorld peers; source-text wiring audit, not native GuiContainer input/GL or live packet proof |
| test/kotlin/mil/usn/asm/cable/CableCommunicationIntegrationTest.kt | original/current sensorWhite/relayGray/Black signal and typed port maps, ARCH073 | real migrated classes/physical Cable maker/resolver fixture; Gray/White/Black and old White rejection, no Cable at device position; retained White sensor positive case |
| test/kotlin/mil/usn/asm/machineI/uyk43/NormalPowerGraphTest.kt | existing installed graph/current original peer consumers and mode replacement, accepted framework phase/identity contract | installed surfaceGray+sensorWhite→C&D power/antenna list and target collection; SPY→None invalid old Tile/peer cleanup then explicit replacement reconnect; client logical cap fixtures use actual Gray master signal |

Every production behavior starts from immutable clean source/studied notes and JDK8 evidence in
ARCH072/073/070; no independent GUI redesign/domain or new weapon/status behavior. GUI-local
private button/font adapter does not alter shared widget/font owners or resource caches. Public
routed UYK43/44 constructors remain stable; base presentation adapter constructor parameters differ,
unsupported external subclass ABI is not asserted unchanged. Root precision review recorded this
boundary in ENG075 contract; no domain public API/protocol ownership changes.

## Result and compatibility

UYK43 original8buttons/sidebar/200×160 SPY child, UYK44 original12buttons/3×4 grid. No independent
None button: clicking selected mode requests None through existing73/74, highlight reflects live
installed state. Actor/world/unloaded/missing/invalid/wrong-family/replacement checks bound the
screen; refresh does not send or locally write Tile.mode. Existing2/8/9/10 router/windows/policies
and69/71 power/96/99 topology stay intact. Direct Power button is removed by explicit user choice;
use existing seated UYQ21 ADS→C&D loaded-target route instead.

SPY line displays actual loaded valid connected metadata positions as a BitSet, collapsing duplicate
facings. Empty client snapshot is not proof of server-wide disconnection; `Loaded peers only`
notice retains that limit. CD/LINK/ACTS pages say not restored; no fake operational OFF/green
status. Other existing modes remain selectors, not complete downstream weapon/data services.

New wiring: surface radar—White/Black—UYK44(SurfaceRadar)—Gray/Black—C&D—Gray/Black—ADS—Gray/Black—UYQ21.
SPY array→UYK43(SPY1)→C&D remains Gray/Black. Old White-only bridge→C&D segment physically may
still join under Gray+White capability but its logical Gray master rejects it; user must manually
rewire Gray/Black. Agent makes no world/Cable metadata copy/delete/replacement/migration. Matching
new client/server builds only; unchanged bytes do not prove mixed-build topology compatibility.

## Author verification / primary recount

Exact AzulJDK8 1.8.0_502 bin-first JAVA_HOME/PATH; contract11focused-pattern command exit0,
final11suites81/0fail/errors/skips reported beforeclean. Earlier focused78 with one source-audit
comparison-vs-assignment false failure, then80 PASS, and added None fixture's invalid-old-identity
assumption failure are historical author diagnostics; corrected final fixture verifies actual
replacement behavior. No production defect is inferred from those erroneous test assumptions.

Final `./gradlew clean test assemble --no-daemon` exit0,20tasks15executed5up-to-date,
53XMLsuites289tests/0fail/errors/skips (old281 +8); root directly recounted XML and artifact after
freeze. JAR `build/libs/Aegis-System-Mod-0.0.jar` SHA256
78830b89b8afd2ec839764a6058b7a94cebd34eac63214e91dc4e7edb92a1f93. Required GUI/helper/relay
classes and unchanged widgets/model assets packaged; exact path/whitespace/clean status checked.
This source author's artifact is separate from later QA output; no reproducible ZIP hash claim.

Primary reviewed all sixfinal code/test paths and constructor/scope/font/authority mapping, including
correction of physical fixture's overlapping cable atdevice coordinate, real installed antenna
assertion and contradictory White synthetic master bindings. Current source matches admitted scope.
Primary requested independent QA check of regex escaping; QA confirms actual Kotlin regex matches
assignment and excludes ==, preview over-escaping was serialization only (not a production finding).

## Evidence boundaries / pending acceptance

Final independent QA076 Luna/high focused11suites81/0/0/0 and clean full53suites289/0/0/0
exit0;20tasks15executed5up-to-date. Primary read full report, independently recounted final XML,
hashed JAR, reviewed report-only commit ac2d73cdf896295681a1e6727910b79168d4c363 and source equality.
QA JAR SHA256f39d9d0f6bd17af191a6f45d123f5ba280c5eaf9e52d0aceb2dbf2234395cf5b, distinct
from author's artifact. Six packaged GUI/model/icon assets byte-equal to current originals via
primary cmp checks; no deterministic ZIP equality/user-tested packaged hash claim. Main fast-forward
preserved staged cfg deletion and exact sounds/mcmod hashes, no stash/index reset/resource mixing.

- GUI tests execute real GuiButton/helper dispatch closures, state predicates and loaded fakeWorld
  resolver; source-text checks prove inspected wiring only. They do not run native screen init/
  draw/input/server rejection/ack timing or a live packet transport/window.
- Installed testWorld phase and real class/physical resolver prove scoped graph and C&D consumer;
  no real Forge scheduler, actual Anvil world save/rejoin or crowded-world load measured. Fixture
  old White kind preservation is not a native saved-world migration result.
- Glyph appearance/hover/text fit/Unicode draw, resize, model/item/F3T/OPS28/SPS49 and actual seated
  UYQ remote control still require separately authorized manual client acceptance. Multiplayer/
  dedicated/large-world performance NOT RUN. No EULA/game/remote push.
- Accepted catalog remains33/50logical/35stacks/18TESRs. This changes an existing source slice,
  not a new entry or full UYK/weapon/runtime restoration. Automatic gate passed; native handoff pending.
- Protected main staged cfg deletion/sounds/mcmod hashes and archive retained; no user resource
  edits folded into source. Root owns shared docs and eventual integration only.
