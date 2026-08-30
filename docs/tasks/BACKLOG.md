# Prioritized Backlog

Items here are not authorized implementation packages. The General Contractor must promote and fully
scope an item in `ACTIVE.md` before delegation.

## Priority 1 — Reachable correctness

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-P1-ESSM | Resolve the historical ESSM entry before restoring any current player-selectable path, by implementing it or explicitly accepting unsupported behavior | Requires audit evidence and user product decision |
| BL-P1-SELECT | Reconcile current player-reachable weapon modes separately from historical UYQ-21 selectable lists and registered runtime support | Requires audit table; protocol changes escalate |
| BL-P1-TCTM | Resolve the historical TcTM entry before restoring a current player-selectable path, by providing a launch/entity path or explicitly accepting unsupported behavior | Requires audit evidence; launch semantics and persistence/network contract require Architect review |
| BL-P1-VLA | Resolve VLA selectable entries and the UYK44 VLA mode against a bounded runtime outcome | Requires ASW target/effect decision and Architect/User acceptance |
| BL-P1-HARPOON-TOMAHAWK | Resolve Harpoon and Tomahawk UYK44 selectable modes against bounded launcher/entity/effect paths | Requires launcher ownership, packet, NBT, and product decision; no detached mode-only implementation |
| BL-P1-GUN-SELECTION | Resolve the four historical naval-gun entries before restoring a current selectable gun GUI, against concrete platform/projectile/fire paths | Requires Gun LI protocol and gun/CIWS ownership decision |
| BL-P1-CIWS | Resolve the selectable CIWS mode and bullet stub into a complete bounded runtime outcome | Requires autonomous targeting, projectile/effect, registration, and persistence contract |
| BL-P1-COEFF | Recover/verify failed `Coefficients` decompilation before dependent physics work | Bytecode evidence required |

## Priority 2 — Runtime vertical slices

| Candidate ID | Outcome | Dependency / architecture gate |
|---|---|---|
| BL-WPN-VLS | Restore one complete VLS vertical slice: Block/Tile, launch state, entity, packets, GUI, persistence, renderer | Missile type evidence and protocol ownership |
| BL-WPN-GUN | Restore naval gun/CIWS control loop and entities | GunLI contract and targeting acceptance |
| BL-MSL-SM3 | Add SM-3 runtime and validated flight parameters | Parameter ADR; do not infer masked constructor values |
| BL-MSL-ESSM | Add ESSM runtime and short-range maneuver behavior | Product decision and physics specification |
| BL-MSL-SM2-BLOCK4 | Add SM-2 Block 4 runtime and validate its simplified/current flight model | Parameter evidence/ADR; no enum or packet changes without approval |
| BL-MSL-SRBOC | Resolve SRBOC's defined-but-unreachable placeholder against a countermeasure runtime decision | Countermeasure ownership and effect specification |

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
