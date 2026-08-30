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

This file is an acceptance ledger, not a narrative changelog. Add only packages that passed their
declared acceptance criteria.
