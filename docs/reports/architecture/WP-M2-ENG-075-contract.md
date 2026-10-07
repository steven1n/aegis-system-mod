# WP-M2-ENG-075 — Frozen original UYK selector and radar relay contract

- **Admission:** USER `确认`2026-10-07 accepts named ADR012 after both change consequences.
- **Baseline:** main0bad1d2/source64ccc40; independent281/0/0/0 automatic and QA071 product acceptance
  inherited. New source base is the primary documentation-admission commit, recorded at dispatch.
- **Role:** initial scoped Sol/high partial source quota-interrupted; USER authorizes Luna/high
  resumption in the same worktree. Root Architecture/review/docs/integration; serial source, distinct
  Sol/high or Luna/high QA076 after freeze (root records actual dispatch). No historical peer work.
- **Worktree:** `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-075`, branch codex/wp-m2-eng-075.

## READ FIRST / original mapping

Full root startup docs, nearest GUI/network rules, gui/network/forge-lifecycle specs; accepted
ADR002/003/005/006/007/009/011/012; ARCH072/073/074 and required button contract ARCH070.
Archive AGENTS/MIGRATION and immutable originalASM.jar/hash. Exact originals:

- `decompile_clean/asm/gui/{UYK43GUI,UYK44GUI}.kt`: constructors, tick/setPerMode/onModeClicked/
  onChangeMode and callbacks; matching `reading_material/gui/{UYK43GUI,UYK44GUI}.md`.
- `gui/newGui/RadioButtonController.kt`: synthetic mask6, setValue/onButtonClick/pushButtonFor;
  `reading_material/gui__newGui/RadioButtonController.md`, originalJDK8 bytecode and ARCH072.
- Required original OnOff/NGui widgets/black-background/text/EdgeReact behavior mapped in ARCH070;
  existing client wrappers are accepted compatibility adapters, not a new general widget framework.
- `gui/UYK43GUI$SPY1DElement...lambda$1.kt`, `machineI/uyk43/TileUYK43_SPY1D.kt` getter plus
  `$spy1DAng$1` and `toolStruct/KotlinUtil.kt` bitSetFromIndices; corresponding notes. Exact original
  display is `TileUYK_SPY Connected SPY : ` plus metadata BitSet string, not list count.
- `machineI/uyk44/TileUYK44SurfaceRadar.kt` missing constructor initializer settled by original
  JDK8 constructor Gray at29/MasterPort45–57; `TileUYK44.info` delegates BlockUYK44 Gray+White.
  `radar/TileSurfaceRadarBase` White18, `TileSPY1D` Gray23, SignalKind/CableKind/NormalNetworkData
  plus matching notes and ARCH073 original/current route map. No signal inference from names.

Current dependency reads: TileModeSelectionGui/TileModeContainer/ASMGuiHandler/widgets/UYK Tiles,
CableConnectableInfo/resolver/ports/Tick/sync96/99, existing mode73/74/RUYK72/Power69/71/security,
NormalPowerGraph and current regression tests. Suspicious decompiler semantics require JDK8
javap -p -c/-v; unresolved evidence returns to root before production decisions.

## OBJECTIVE

Restore the original selectors/selected-state/cancel and SPY client-loaded facing display, with
one actual source-correct Gray surface relay in the accepted ADS→C&D→UYQ radar Power chain.
This is not all22 modes' business, CD/LINK/ACTS pages or a whole original GUI framework.

## Exact source/test file ownership

Only these three production paths may be written (helper optional):

1. `src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt`
2. `src/main/kotlin/mil/usn/asm/gui/UYKModeSelectionState.kt`
3. `src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44SurfaceRadar.kt`

Only these ten tests may be written; do not change a test expectation solely to mirror source:

1. `src/test/kotlin/mil/usn/asm/gui/UYKModeSelectionGuiTest.kt` (new)
2. `src/test/kotlin/mil/usn/asm/cable/CableCommunicationIntegrationTest.kt`
3. `src/test/kotlin/mil/usn/asm/cable/CableGeometryTest.kt`
4. `src/test/kotlin/mil/usn/asm/cable/serializer/CableStateCodecTest.kt`
5. `src/test/kotlin/mil/usn/asm/machineI/uyk43/UYK43Test.kt`
6. `src/test/kotlin/mil/usn/asm/machineI/uyk43/NormalPowerGraphTest.kt`
7. `src/test/kotlin/mil/usn/asm/machineI/uyk43/UYK43ModeLifecycleTest.kt`
8. `src/test/kotlin/mil/usn/asm/machineI/uyk44/UYK44Test.kt`
9. `src/test/kotlin/mil/usn/asm/network/UYQ21PowerSecurityTest.kt`
10. `src/test/kotlin/mil/usn/asm/machineI/uyq21/UYQ21RuntimeTest.kt`

Root owns all docs/reports/shared ledgers. Source author reports through messages only; source-only
local commit/freeze on assigned branch permitted after own tests, no merge/push. Generated ignored
build diagnostics allowed. Extra paths need root review; extra production changes stop before edit.

## Required behavior and narrow adaptations

- Roots400×220 opaque black. UYK43 original eight60×20 buttons x20/y10+25n, SPY label `SPY-1`.
  UYK44 twelve60×20 buttons x20/90/160, y10/40/70/100, exact original enum viewName/order.
  No independent None button; preserve all existing enum identities/ordinals/current choices.
- Existing OnOff textured widget/pushed palette; initial/current installed-mode highlight, selected
  click requests None and clears only after authoritative Tile state. Programmatic refresh never
  emits mode/action packets. Preserve current server windows/router GUIIDs2/8/9/10 and security.
  Do not locally assign Tile.mode or hold stale subtype across replacement. Re-resolve actual
  installed Tile on tick/action; missing/invalid/wrong-family/world boundary closes/denies safely.
  Any window/server74 ordering repair is a separate root gate, not silently in this package.
- Remove generic direct Power button/import/action from these UYK selectors. Existing accepted
  UYQ21 Power path remains untouched. No new shortcut or original unsupported launch/page control.
- SPY original child200×160 at(170,30): white metadata BitSet line at(0,0). GUI-local pure mapping
  from loaded, valid same-world installed radar peers; original metadata0..3/dedup semantics.
  Invalid/stale peers cannot fabricate a positive connection. Bound display to client-loaded
  snapshot, do not label empty/unknown as authoritative server absence or invent count/status.
  Helper must stay internal GUI-local, with exact original source plus necessary safety map.
- CD/LINK/ACTS unimplemented child/business is explicitly identified as outside this slice rather
  than drawn as functional status/forms. No fake OFF/red/green operational claim or guessed status.
  Scope notice is admitted presentation safety; existing modes remain selectable, not new service.
- SurfaceRadar mode only: Gray cdPort and Gray+White info in its one source file. Radar→bridge
  stays White; Black carries both. No all-mode capability change, dual-color master or Cable code.
  Old White-only bridge→CD Cable remains unchanged and becomes disconnected; user's manual
  rewire Gray/Black is required. Preserve metadata/NBT/registry/enum/model/icon/seat/phase/rotation.
- Existing source safety corrections/transient seats/phase reconnect/finite96 shapes unchanged.
  Matching enabled client/server builds only; no new handshake/nonce or original-world import.

## DO NOT CHANGE / stop gates

### Primary GUI-adapter precision clarification2026-10-07

Root source review confirms original GuiElement uses CommonVars.unicodeFontRenderer, TextGuiElement
left drawString is unshadowed and original OnOff centered text shadowed. Read original/current
`CommonVars.kt`, `toolStruct/UnicodeFontRenderer.kt`, `gui/newGui/{GuiElement,TextGuiElement,
GuiContainerGuiElement}.kt` and matching notes. Reuse the existing client font readonly through a
thin private source-backed button/text draw adapter inside owned TileModeSelectionGui if shared
wrapper cannot select it. No shared widget/font changes/new instance/global owner/cache/thread/
resource registration or guessed autoscale/wrap. This is original presentation dependency on an
existing client font primitive, not new entry/lifecycle ownership or a framework port.

Only the two public routed UYK43/44 constructors and ASMGuiHandler instantiate the base in-tree.
The base's constructor is a presentation adapter, not a supported third-party extension API. Root
permits an internal base constructor/private helper representation within the owned GUI file to
avoid exposing internal ModeButtonSpec; routed constructor signatures/classes/GUI IDs must stay
unchanged. Potential external subclass ABI is not asserted supported or unchanged; no domain/API/
protocol owner is altered. Publishing the helper as a new API or changing wrappers still stops.
GUI validates captured player.worldObj identity on action/tick/display; cached-world live Tiles
alone cannot authorize a new-world player. Scope notices must fit the source panel in short lines,
not long clipped false status. Every source-backed precision adaptation recorded and QA reviewed.

All other production, resources, archive/decompile_clean, docs, build config, common widgets,
TileModeContainer/ASMGuiHandler, UYK Tile lifecycle/packets/security/port APIs/shared Cable code,
domain/data/weapon/NBT/registries/accepted ADRs remain read-only. Main staged cfg deletion plus
sounds/mcmod and historical dirty worktrees preserved. No JDK25 project build, no game/EULA/world
manipulation/copy/delete/kill, no branch integration/push. QA diagnoses, not production refactoring.

## ACCEPTANCE CRITERIA

1. Exact original selector layout/button/highlight/None mapping, removal of direct Power, no sends
   from refresh/no local Tile mutation; real GuiButton input path invokes the mapped request seam.
2. Initial/confirmed/rejected/replaced/missing/wrong Tile state is explicitly tested, no wrong family
   actions. Pure helper tests alone do not prove actual callback wiring; inspect/test connection.
3. Original SPY BitSet metadata/dedup/peer-loss/source message and guarded client-loaded projection;
   no numeric count substitution or undisclosed all-mode business claim.
4. Paired Gray cdPort/Gray+White Tile info, White sensor and Black bridge accept; White-only bridge
   rejects while physical signal arm may still exist. Wrong kind/class/accept/full slot negative.
5. Installed graph fixture checks actual C&D radar antenna/power membership and existing authorized
   UYQ target route; lifecycle None/replacement old peer cleanup/reconnect and NBT behavior separate
   from declaration/synthetic connections. Old White behavior is explicit historical divergence.
6. 96 finite count/order/clear remains compatible; no added infinity bytes or registry/policy change.
   Packet73/74/69/71/security/seat/normal graph/radar/geometry tests stay intact except admitted relay.
7. JDK8 exact focused and full clean test assemble exit0; XML suites/tests/fail/errors/skips, tasks,
   JAR/source/hash/scope/package/common-side/diff evidence. Existing281 tests baseline not reduced.
8. Native GUI/GL/window/state/actual saved-world reconnect/multiplayer are NOT RUN until later user
   game scope. No new creative entry/product acceptance from green tests;33/50/35 unchanged.

## VERIFY / REPORT

```text
JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
PATH=<JAVA_HOME>/bin:<existing PATH>
./gradlew test --tests '*UYKModeSelectionGuiTest' --tests '*UYK43Test' --tests '*UYK44Test' --tests '*UYK43ModeLifecycleTest' --tests '*CableCommunicationIntegrationTest' --tests '*CableGeometryTest' --tests '*CableStateCodecTest' --tests '*NormalPowerGraphTest' --tests '*UYQ21PowerSecurityTest' --tests '*UYQ21RuntimeTest' --tests '*NetworkSecurityTest' --no-daemon
./gradlew clean test assemble --no-daemon
```

Exact test totals recount from XML, package all3 production/helper classes as applicable and unchanged
GUI/model assets; no client class reaches common Tile paths, exact13path maximum audit, gitdiffcheck.
Return summary/files/source-method-note map/adapters/commands/exits/XML/tasks/hash/criteria/risks/
architecture questions and final clean source SHA/base/worktree. No full build logs unless diagnosis
needed. Freeze then stop; primary review and independent QA076 must precede local main integration.
