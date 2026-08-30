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
