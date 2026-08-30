# Active Work Packages

## Current milestone

`M1 — Rendering and visual-state fidelity`

## Dependency flow

```text
WP-M1-ARCH-001
      ↓
WP-M1-ENG-002
      ↓
WP-M1-QA-003 (BLOCKED)
      ↓
WP-M1-ARCH-004

WP-M2-AUDIT-001 may run in parallel as read-only research.
```

`WP-M1-ENG-002` is complete at `fd7851b`. `WP-M1-QA-003` is blocked against that commit by
`KI-007`, a reproducible UYK43 mode-replacement lifecycle crash. `WP-M1-ARCH-004` is READY for an
Architect ruling before any production fix is assigned.
`WP-M2-AUDIT-001` is complete and its accepted findings are in `docs/reports/KNOWN_ISSUES.md` and
`docs/tasks/BACKLOG.md`. The accepted console visual-state contract is in
`docs/specifications/rendering.md`; implementation and QA must not widen it.

## WP-M1-ARCH-001 — Define console visual-state contract

- **Status:** COMPLETE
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

### ARCHITECTURE CONCLUSION

- `[CONFIRMED]` UYK43 `obj1` is always normal-lit; `obj2` always remains visible and is emissive for
  every configured mode except unpowered SPY-1D. `None`, unknown/uninitialized state, and SPY-1D power
  false use the normal-lit/off pass.
- `[CONFIRMED]` UYK44 `obj1`/`obj2` are always normal-lit; initialized UYK44 `obj3` is always emissive,
  independent of mode and connection. Unknown/uninitialized state uses the normal-lit/off pass.
- `[CONFIRMED]` Original emission is fixed packed light `200` plus material emission `0.5` (UYK43) or
  `0.8` (UYK44); there is no texture swap or visibility toggle.
- `[CONFIRMED]` Existing mode and power protocols/NBT are sufficient. The implementation restores the
  missing initial SPY-1D power request using existing Packet 71; it adds no protocol or persistence.
- No ADR was created because no public API, dependency direction, protocol, persistence, registry,
  authority, thread, or lifecycle contract changes.

## WP-M1-ENG-002 — Implement accepted console visual states

- **Status:** COMPLETE
- **Owner role:** Engineering Lead / Implementation
- **Subsystem:** UYK43/UYK44 client rendering
- **Dependencies:** `WP-M1-ARCH-001`
- **Parallel group:** none

### OBJECTIVE

Implement the accepted UYK43/UYK44 world-console normal/emissive group behavior, including the
original one-shot SPY-1D client power request, with exact original light values and complete GL-state
restoration.

### READ FIRST

- `AGENTS.md`, `ARCHITECTURE.md`, `docs/specifications/rendering.md`
- `src/main/kotlin/mil/usn/asm/modelLoader/AGENTS.md`
- ADR-002 and ADR-003
- current UYK models/renderers, `TileUYK43_SPY1D`, `PowerMessage`, `RPowerMessage`, and
  `DirectionModelParallelLoad`

### SCOPE

- `src/main/kotlin/mil/usn/asm/machineI/uyk43/UYK43Model.kt`
- `src/main/kotlin/mil/usn/asm/machineI/uyk44/UYK44Model.kt`
- `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_SPY1D.kt`, only to request existing Packet 71
  once from the client `initEntity` path
- `src/main/kotlin/mil/usn/asm/modelLoader/FixedLightPass.kt` (new), containing only an internal,
  client-only helper used by the two UYK models
- `src/test/kotlin/mil/usn/asm/machineI/uyk43/UYK43VisualStateTest.kt` (new)
- `src/test/kotlin/mil/usn/asm/machineI/uyk44/UYK44VisualStateTest.kt` (new)
- `src/test/kotlin/mil/usn/asm/modelLoader/FixedLightPassTest.kt` (new)

### DO NOT CHANGE

- handheld/inventory/dropped item icons
- unrelated device renderers
- `DirectionModelParallelLoad`, `MetasequoiaObject`, display-list/cache/reload behavior, model and
  texture assets
- packet registration, IDs, sides, payloads, handlers, audiences, security policy, and NBT keys
- public APIs, cable topology/connection behavior, mode replacement, registry names, or Forge thread/
  lifecycle ownership
- renderer selection, orientation, bounding boxes, and all non-UYK rendering

### ACCEPTANCE CRITERIA

1. UYK43 renders `obj1` normally and `obj2` exactly once. `obj2` is normal/off for `None`, missing
   world, uninitialized/unknown state, SPY-1D subtype mismatch, and SPY-1D power false; it is emissive
   for initialized non-`None`/non-SPY modes and initialized powered SPY-1D.
2. UYK44 renders `obj1`/`obj2` normally and `obj3` exactly once. `obj3` is normal/off before world/
   Tile initialization and emissive for every initialized UYK44 mode, including `None`.
3. Emissive rendering uses the existing `uyk4443.png`, exact packed light `200 -> (200f, 0f)`, and
   `GL_FRONT_AND_BACK` / `GL_EMISSION` RGBA `0.5,0.5,0.5,1` for UYK43 or `0.8,0.8,0.8,1` for UYK44.
   It never hides a group, swaps texture, enables blending, or substitutes full-bright.
4. The fixed-light helper is internal/client-only and restores lightmap X/Y plus GL material,
   lighting, color, texture, blend/cull/enable, and matrix-observable state in `finally`, including
   when the render callback throws.
5. `TileUYK43_SPY1D` calls `super.initEntity()` and, only on the client, sends the existing
   `RPowerMessage(this)` once through the one-shot Tile initialization lifecycle. Packet/NBT code and
   identifiers are unchanged.
6. Focused tests cover both state tables and the exact packed-light split; existing MQO group and PNG
   audits remain green. No file outside SCOPE changes, and the pre-existing resource worktree changes
   are preserved.

### VERIFY

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
./gradlew test --tests 'mil.usn.asm.machineI.uyk43.*VisualState*' --tests 'mil.usn.asm.machineI.uyk44.*VisualState*' --tests 'mil.usn.asm.modelLoader.*' --no-daemon
./gradlew test --no-daemon
git diff --check
```

### REPORT

Return only: summary; files changed; commands and exit status; acceptance criteria result; unresolved
issues; architecture questions. Do not attach full logs or claim runtime GL verification.

### IMPLEMENTATION RESULT

- **Commit:** `fd7851b`
- JDK 8 focused visual-state/model tests and the full test task passed; `git diff --check` passed.
- Seven authorized implementation/test files changed. Packet, NBT, registry, assets, item icons, and
  unrelated renderers were not changed.
- Runtime OpenGL, reload, icon, rotation, and client synchronization acceptance remains owned by
  `WP-M1-QA-003`.

## WP-M1-QA-003 — Visual regression and resource reload acceptance

- **Status:** BLOCKED
- **Owner role:** QA
- **Subsystem:** client rendering/runtime
- **Dependencies:** `WP-M1-ENG-002`
- **Parallel group:** none

### OBJECTIVE

Verify the accepted UYK console state matrix and GL isolation in a reproducible low-light scene, then
reconfirm smooth radar motion, original item icons, and resource-reload lifecycle.

### READ FIRST

- `AGENTS.md`, `ARCHITECTURE.md`, `docs/specifications/rendering.md`
- `src/main/kotlin/mil/usn/asm/modelLoader/AGENTS.md`
- `WP-M1-ENG-002` implementation report and ADR-002/ADR-003

### SCOPE

- test/report documentation and test fixtures explicitly approved by the General Contractor
- diagnosis only if acceptance fails

### DO NOT CHANGE

- production implementation while acting as QA
- world/protocol/persistence architecture
- model/texture assets and item-render registration

### ACCEPTANCE CRITERIA

1. JDK 8 clean test/assemble succeeds and all focused visual-state/model tests pass.
2. Client enters the integration world and completes the Mod handshake. In a low-light area, capture
   the same camera angle for UYK43 `None`, configured non-SPY (for example `CD`), SPY-1D off, and
   SPY-1D on; geometry remains present in every state and only the accepted screen emission changes.
3. While remaining within the existing 8-block Tile-read policy, leave SPY-1D powered, unload/reload
   the chunk or rejoin, and confirm its screen returns to powered appearance without toggling power
   again. This is the runtime acceptance for the existing Packet 71 initialization request. Record,
   but do not repair, any farther-distance initialization result.
4. Observe UYK44 `None` and one configured mode with and without cable connection; `obj3` remains
   emissive after initialization and mode/connection does not change the appearance.
5. Place both consoles in four cardinal directions. Handheld, inventory, and dropped UYK items retain
   original 2D icons; neighboring blocks/TESRs do not inherit tint, emission, brightness, texture, or
   blend state.
6. Trigger resource reload while an emissive console is visible, then repeat the on/off observations.
   No stale geometry, missing texture/model, GL error, light/color leak, or new exception appears.
7. Reconfirm OPS-28/SPS-49 start/stop and smooth interpolation in the existing scene; this package does
   not redesign those devices.
8. `BUILD_STATUS.md` records commit, JDK/Gradle environment, commands and exit codes, test count,
   runtime steps actually executed, screenshot/scene references, and any known environmental noise.

### VERIFY

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
./gradlew clean test assemble --no-daemon
./gradlew runClient --no-daemon
git diff --check
```

### REPORT

Return only: summary; files/report artifacts changed; commands and exit status; each acceptance result;
runtime scene/screenshot references; unresolved risks; architecture questions. Diagnose failures but
do not modify production code while acting as QA.

### QA RESULT

- JDK 8 `clean test assemble` passed at implementation commit `fd7851b` with board HEAD `04ce6e4`:
  169/169 tests passed and all three JAR artifacts were produced.
- Forge loaded four Mods, the integrated client/server handshake completed, low-light console states
  and original 2D item icons were observed, and an in-client resource reload rebuilt both atlases
  without a new MQO, texture, OpenGL, or display-list failure.
- OPS-28 ON/OFF and smooth motion passed in the copied integration world. SPS-49 was not independently
  completed and is not claimed as accepted.
- UYK43 `None -> SPY1` through the ordinary GUI/server message path crashed the integrated server in
  `TileUYK43.mode`: replacing the Tile invalidates the old instance before its `blockType` is passed to
  `scheduleBlockUpdate`. This blocks the complete UYK43 state matrix and Packet 71 rejoin acceptance.
- Production Kotlin was not changed. Reproduction, hashes, screenshots, stack trace and command
  results are recorded in `docs/reports/evidence/WP-M1-QA-003.md`; active defect is `KI-007`.

## WP-M1-ARCH-004 — Rule UYK43 mode-replacement lifecycle repair

- **Status:** READY
- **Owner role:** Chief Architect
- **Subsystem:** UYK43 Tile lifecycle and mode synchronization
- **Dependencies:** failed acceptance evidence from `WP-M1-QA-003`
- **Parallel group:** none

### OBJECTIVE

Confirm the lifecycle root cause of `KI-007` and define the smallest safe repair contract for UYK43
mode replacement on both logical sides, without changing public protocol, NBT, registration, authority,
or accepted visual behavior.

### READ FIRST

- `AGENTS.md`, `ARCHITECTURE.md`, `docs/specifications/rendering.md`
- ADR-002 and ADR-003
- `docs/reports/evidence/WP-M1-QA-003.md` and `docs/reports/KNOWN_ISSUES.md` (`KI-007`)
- `TileUYK43.kt`, `UYKModeSetMessage.kt`, related mode/NBT tests and Forge Tile lifecycle code

### SCOPE

- architecture analysis and a bounded ruling in this work package or an ADR if required
- exact implementation/test file scope for a follow-up Engineering package
- read-only inspection of production Kotlin, Forge behavior, and archive evidence

### DO NOT CHANGE

- production Kotlin while acting as Architect
- packet IDs, direction, payload, audience, guard, or security policy
- NBT keys, Tile/Block registration names, save compatibility, model/assets, item rendering, or radar
  behavior
- module ownership, new dependencies, or client/server authority without an explicit ADR proposal

### ACCEPTANCE CRITERIA

1. Confirm or reject the invalidated-old-Tile / null-`blockType` root cause with source and runtime
   evidence.
2. Define the required ordering and ownership for replacement, block update scheduling, client/server
   convergence, and NBT rehydration.
3. State whether a repair is possible without changing protocol, persistence, registry, public API,
   authority, or lifecycle contract; escalate any such change as an ADR instead of assuming it.
4. Name exact authorized implementation and test files plus failure/regression cases for Engineering.
5. Define JDK 8 automated and real-client verification sufficient to unblock `WP-M1-QA-003`.

### VERIFY

Inspect the current setter/message path, Forge 1.7.10 Tile invalidation semantics, related tests and the
preserved crash stack. No production build is required unless the ruling adds a documentation-only
verification helper.

### REPORT

Return only: conclusion; evidence; lifecycle/authority contract; exact Engineering scope; required
tests/runtime checks; files changed and commit; unresolved questions requiring the user.

## WP-M2-AUDIT-001 — Audit selectable weapons against runtime implementations

- **Status:** COMPLETE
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

### AUDIT CONCLUSION

- Current rewrite classification: 0 `IMPLEMENTED`, 2 `SELECTABLE_BUT_MISSING`, 11
  `DEFINED_NOT_REACHABLE`, 3 `PARTIAL`, and 0 `UNCERTAIN`.
- Historical UYQ-21 selection entries are recorded separately and do not count as current player
  reachability.
- No production code, packet, NBT, registry, selection list, test, or asset was changed.
