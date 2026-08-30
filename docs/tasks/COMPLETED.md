# Accepted Milestones and Work Packages

## P0 — Minimum playable runtime

- **Accepted:** 2026-08-30
- **Code baseline:** `10a1d69`
- **Evidence:** JDK 8 155/155 tests, reobf/shadow/assemble, repeated integrated-world load/save,
  client/server handshake, Packet 96/99, Cable topology, radar detection, UYK modes and persistence.

## M1-001 — MQO model and first device-rendering milestone

- **Accepted:** 2026-08-30
- **Code baseline:** `f3687af`
- **Outcome:** strict MQO parsing, Forge adapter, CPU cache, render-thread display lists, resource
  reload disposal, and real TESRs/textures for eight migrated devices.
- **Evidence:** all 45 MQO assets parse, all 18 model textures decode, renderer group contracts pass,
  JDK 8 160/160 tests and clean assemble, repeated client world load with no new model/OpenGL error.

## M1-002 — Smooth rotating radar motion

- **Accepted:** 2026-08-30
- **Code baseline:** `aeb28bc`
- **Outcome:** partial-tick shortest-arc interpolation for OPS-28/SPS-49, normalized persisted angles,
  wrap-around regression tests; original item texture icons explicitly retained.
- **Evidence:** JDK 8 163/163 tests and clean assemble, successful client world load and Mod handshake.

## WP-M1-ARCH-001 — Console visual-state contract

- **Accepted:** 2026-08-30
- **Documentation baseline:** `6c6b11a`
- **Outcome:** bytecode- and asset-backed UYK43/UYK44 normal/emissive group rules, existing mode/power
  synchronization ownership, safe unknown-state behavior, GL restoration requirements, and complete
  Engineering/QA handoff contracts.
- **Evidence:** original `ASM.jar` `javap -p -c`, exact shipped MQO group inventory, current Packet
  69/71/72/73/74 paths and security bound, `git diff --check`; no production change or new ADR.

## WP-M1-ENG-002 — Console visual-state implementation

- **Accepted:** 2026-08-30
- **Code baseline:** `fd7851b`
- **Outcome:** UYK43/UYK44 normal and emissive group behavior, exact fixed-light values with GL-state
  restoration, and the existing one-shot SPY-1D Packet 71 initialization request.
- **Evidence:** focused and full JDK 8 tests passed; packet IDs/payloads, NBT, registrations, assets,
  item icons, and unrelated renderers were unchanged.

## WP-M1-ARCH-004 — UYK43 replacement lifecycle repair ruling

- **Accepted:** 2026-08-30
- **Documentation baseline:** `9327795`
- **Outcome:** established capture-before-replacement ordering, Forge-owned Tile lifecycle, installed
  Tile re-resolution, server authority, and unchanged protocol/NBT/registry contracts for `KI-007`.
- **Evidence:** Forge 1.7.10 lifecycle inspection, compiled setter evidence, preserved runtime stack,
  and an exact bounded Engineering scope; no new ADR was required.

## WP-M1-ENG-005 — UYK43 replacement lifecycle repair

- **Accepted:** 2026-08-30
- **Code baseline:** `d8613e0` (Engineering source commit `564afc5`)
- **Outcome:** ordinary mode changes and legacy NBT rehydration install the concrete UYK43 Tile
  without consulting the old Tile after replacement; server broadcast follows confirmed install.
- **Evidence:** JDK 8 focused gate 30/30, full gate 173/173, assemble/reobf/shadow success, and final
  clean-worktree runtime acceptance through the ordinary GUI and save/rejoin path.

## WP-M1-QA-003 — Visual regression and resource reload acceptance

- **Accepted:** 2026-08-30
- **Verified code baseline:** `d8613e0`
- **Outcome:** UYK43/UYK44 state matrix, powered SPY-1D rejoin, resource reload, original 2D item
  views, GL isolation, and independent OPS-28/SPS-49 smooth start/stop all passed.
- **Evidence:** JDK 8 `clean test assemble` passed 173/173 tests; user-performed runtime matrix is
  recorded in `docs/reports/evidence/WP-M1-QA-003.md`. The GUI's lack of a `None` button is outside
  the accepted M1 contract and is not a blocker.

## M1 — Rendering and visual-state fidelity

- **Accepted:** 2026-08-30
- **Code baseline:** `d8613e0`
- **Outcome:** real world models and textures, console visual-state fidelity, smooth OPS-28/SPS-49
  rotation, original 2D item views, safe resource reload, and no new accepted rendering/runtime
  failure in the tested integration scene.
- **Evidence:** `M1-001`, `M1-002`, `WP-M1-ARCH-001`, `WP-M1-ENG-002`, `WP-M1-ARCH-004`,
  `WP-M1-ENG-005`, and `WP-M1-QA-003` acceptance records above.

## WP-M2-AUDIT-001 — Selectable weapon/runtime audit

- **Accepted:** 2026-08-30
- **Documentation baseline:** `e962ffa`
- **Outcome:** current player reachability is separated from historical UYQ-21 selection evidence;
  runtime gaps were classified and promoted into bounded backlog candidates without choosing product
  behavior or modifying production code.
- **Evidence:** 0 `IMPLEMENTED`, 2 `SELECTABLE_BUT_MISSING`, 11 `DEFINED_NOT_REACHABLE`, 3 `PARTIAL`,
  0 `UNCERTAIN`; exact source/archive references, General Contractor correction review, and
  `git diff --check`.

This file is an acceptance ledger, not a narrative changelog. Add only packages that passed their
declared acceptance criteria.
