# Known Issues and Risks

## Active product defects

### KI-001 — ESSM can be selectable without a runtime implementation

- **Severity:** high when the selection path becomes reachable
- **State:** open; audit package `WP-M2-AUDIT-001`
- **Risk:** player selection may silently fail because no corresponding entity/launch branch exists.
- **Rule:** do not guess whether to hide or implement it; this is a user product decision after audit.

### KI-002 — Other selectable missile types may have the same mismatch

- **Severity:** unknown until audit
- **State:** open
- **Candidates:** SM-3, SM2 Block 4, SRBOC, VLA and any additional GUI-exposed types.

### KI-003 — Console screen lighting contract is not yet authoritative

- **Severity:** visual correctness
- **State:** blocks `WP-M1-ENG-002`
- **Risk:** implementing emissive/off states from appearance alone could attach them to the wrong Tile
  state or introduce unnecessary network state.
- **Owner:** `WP-M1-ARCH-001`.

## Migration and reconstruction risks

### KI-004 — Some original Kotlin decompilation is unreliable

Loop resugaring, inline iterator conditions, default-argument masks, and failed decompilation have
already produced misleading source. Suspicious behavior requires `javap -p -c` or equivalent bytecode
evidence. In particular, missile physical parameters that pass through Kotlin synthetic default
constructors must not be copied from decompiler output without verification.

### KI-005 — Remaining render assets do not imply migrated gameplay

Thirteen OBJ assets and many MQO weapon/device assets exist, but several owning Blocks, Tiles,
entities, or business flows do not. Renderers migrate with those vertical slices. Do not create
detached display shells merely to increase asset coverage.

## Build-environment constraints

### KI-ENV-001 — JDK 25 is incompatible with this Kotlin compiler

Kotlin 1.7.0 may fail while parsing Java version `25.0.3`. Build with JDK 8. This is an environment
constraint, not a production-code regression.

### KI-ENV-002 — Legacy Forge warning noise

Kotlin multi-release JAR scanning and Forge version-check JSON warnings are documented in
`BUILD_STATUS.md`. Escalate only when startup does not reach successful Mod load or a new error appears.

## Reporting rule

Add an issue only with reproduction/evidence, affected scope, severity, and owner/next action. Remove
or close it when the accepting QA package records evidence in `COMPLETED.md`.
