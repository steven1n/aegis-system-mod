# Prioritized Backlog

Items here are not authorized implementation packages. The General Contractor must promote and fully
scope an item in `ACTIVE.md` before delegation.

## Priority 1 — Reachable correctness

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-P1-ESSM | Prevent selectable ESSM from silently failing, by removal or implementation | Requires `WP-M2-AUDIT-001` and user product decision |
| BL-P1-SELECT | Reconcile every selectable weapon list with registered runtime support | Requires audit table; protocol changes escalate |
| BL-P1-COEFF | Recover/verify failed `Coefficients` decompilation before dependent physics work | Bytecode evidence required |

## Priority 2 — Runtime vertical slices

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-WPN-VLS | Restore one complete VLS vertical slice: Block/Tile, launch state, entity, packets, GUI, persistence, renderer | Missile type evidence and protocol ownership |
| BL-WPN-GUN | Restore naval gun/CIWS control loop and entities | GunLI contract and targeting acceptance |
| BL-MSL-SM3 | Add SM-3 runtime and validated flight parameters | Parameter ADR; do not infer masked constructor values |
| BL-MSL-ESSM | Add ESSM runtime and short-range maneuver behavior | Product decision and physics specification |

## Priority 3 — Consoles and presentation

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-UI-PPI | Restore LSD/PPI radar GUI foundation | GUI specification and client data contract |
| BL-UI-TOAST | Restore toast framework after shared GUI primitives | `newGui` ownership decision |
| BL-DEV-IOTHER | Restore `machineI_other` devices with original interaction semantics | Per-device evidence package |
| BL-DEV-MACHINEO | Restore remaining `machineO` props/functional devices | Classify prop vs functional behavior first |
| BL-RENDER-OBJ | Add remaining OBJ/device renderers with their owning runtime | No detached render shells |

## Priority 4 — Hardening and extensions

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-PERF-MQO | Profile startup and decide whether MQO pre-baking is justified | Measurement and performance ADR |
| BL-REC-KEYFRAME | Bound reverse recording playback with periodic keyframes | Recording-format ADR/migration |
| BL-EXT-THERMAL | Add IR/thermal signature and guidance model | User-approved gameplay specification |
| BL-EXT-ENERGY | Add missile fuel/energy accounting | Physics architecture and save/network impact |

Detailed reverse-engineering evidence and older P0–P7 notes remain in the companion `ASM-Recovere`
repository. Copying an old checkbox here does not make it implementation-ready.
