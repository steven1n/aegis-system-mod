# Active Work Packages

## Current milestone

`M1 — Rendering and visual-state fidelity`

## Dependency flow

```text
WP-M1-ARCH-001
      ↓
WP-M1-ENG-002
      ↓
WP-M1-QA-003

WP-M2-AUDIT-001 may run in parallel as read-only research.
```

Only `WP-M1-ARCH-001` and `WP-M2-AUDIT-001` are ready for immediate assignment. Implementation of
console visual states is blocked until the state/lighting contract is accepted.

## WP-M1-ARCH-001 — Define console visual-state contract

- **Status:** READY
- **Owner role:** Chief Architect / evidence researcher
- **Subsystem:** UYK43/UYK44 rendering
- **Dependencies:** none
- **Parallel group:** research

### OBJECTIVE

Determine, from original source/bytecode evidence and current runtime state, which UYK43/UYK44 model
groups change lighting or visibility, what state drives them, and how that state reaches the client.

### READ FIRST

- `AGENTS.md`, `ARCHITECTURE.md`, `docs/specifications/rendering.md`
- companion `ASM-Recovere/docs/machineI/uyk43/tile-uyk43-cd-01.md`
- companion `ASM-Recovere/docs/machineI/uyk44/tile-uyk44-modules.md`
- current `UYK43Model`, `UYK44Model`, Tile types, and existing sync messages

### SCOPE

- `docs/specifications/rendering.md`
- `docs/decisions/` only if a new client-visible state/protocol/lifecycle decision is required
- read-only inspection elsewhere

### DO NOT CHANGE

- Kotlin production code
- packet IDs or payloads
- NBT schema
- model assets or textures
- original item icon behavior

### ACCEPTANCE CRITERIA

1. Each relevant MQO group and texture/light behavior is identified or explicitly marked unknown.
2. The authoritative runtime state and client synchronization path are named.
3. Any required protocol/API change is escalated as a proposed ADR rather than assumed.
4. `WP-M1-ENG-002` can be assigned without asking an Implementation Agent to infer behavior.

### VERIFY

Cross-check documented group names against the shipped MQO asset and current model tests. No build is
required unless a verification helper is added (which is outside this package).

## WP-M1-ENG-002 — Implement accepted console visual states

- **Status:** BLOCKED
- **Owner role:** Engineering Lead / Implementation
- **Subsystem:** UYK43/UYK44 client rendering
- **Dependencies:** `WP-M1-ARCH-001`
- **Parallel group:** none

### OBJECTIVE

Implement only the accepted powered/off/emissive behavior without changing item rendering or domain
authority.

### SCOPE

Will be finalized by the General Contractor after `WP-M1-ARCH-001`; expected scope is UYK model/
renderer files, focused client state access, and rendering tests.

### DO NOT CHANGE

- handheld/inventory/dropped item icons
- unrelated device renderers
- packet protocol, NBT, public APIs, or model assets unless an accepted ADR explicitly authorizes it

### ACCEPTANCE CRITERIA

To be copied from the accepted architecture contract before assignment.

### VERIFY

JDK 8 focused tests plus `./gradlew test --no-daemon`; full assemble and runtime verification belong
to QA.

## WP-M1-QA-003 — Visual regression and resource reload acceptance

- **Status:** BLOCKED
- **Owner role:** QA
- **Subsystem:** client rendering/runtime
- **Dependencies:** `WP-M1-ENG-002`
- **Parallel group:** none

### OBJECTIVE

Verify the accepted world model states, smooth radar motion, original item icons, and resource-reload
lifecycle in a reproducible test world.

### SCOPE

- test/report documentation and test fixtures explicitly approved by the General Contractor
- diagnosis only if acceptance fails

### DO NOT CHANGE

- production implementation while acting as QA
- world/protocol/persistence architecture

### ACCEPTANCE CRITERIA

1. JDK 8 clean test/assemble succeeds.
2. Client enters the integration world and completes the Mod handshake.
3. Required on/off states, icons, orientation and rotation are observed.
4. Resource reload produces no new model/OpenGL error and stale display lists are not reused.
5. `BUILD_STATUS.md` records commands, commit, result, and known environmental noise.

### VERIFY

```bash
./gradlew clean test assemble --no-daemon
./gradlew runClient --no-daemon
```

## WP-M2-AUDIT-001 — Audit selectable weapons against runtime implementations

- **Status:** READY
- **Owner role:** Back Office / Engineering Lead (read-only)
- **Subsystem:** GUI, enums, weapon/missile registration
- **Dependencies:** none
- **Parallel group:** research

### OBJECTIVE

Produce an evidence-backed table of every player-selectable weapon type and whether a registered
runtime entity/launch path exists. Do not implement fixes.

### SCOPE

- read-only repository search
- `docs/reports/KNOWN_ISSUES.md` for findings
- `docs/tasks/BACKLOG.md` for bounded follow-up packages

### DO NOT CHANGE

- Kotlin production code
- selection lists, enums, packet IDs, or entity behavior

### ACCEPTANCE CRITERIA

The table distinguishes implemented, unreachable, selectable-but-missing, and uncertain types and
provides exact source/evidence references.

### VERIFY

Repository search plus focused tests only if needed to prove reachability; report commands and exit
status without full logs.
