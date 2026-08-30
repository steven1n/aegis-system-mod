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
| BL-P1-CABLE-VISUAL-CONTINUITY | Restore topology-derived, visually continuous Cable-to-Cable and Cable-to-device joins, including connected/disconnected geometry, collision, and selection, without changing cable topology semantics | Requires Architect gates for client visual-state derivation, renderer/Block bounds ownership, and any protocol/resource lifecycle impact; preserve ADR-002/ADR-003 and original item views; focused Forge client QA required |

### BL-P1-CABLE-VISUAL-CONTINUITY — bounded candidate definition

This is a research-backed candidate, not an authorization to implement. It must keep the
current Aegis-System-Mod topology and protocol semantics unchanged. The current conclusion is
based on player/runtime-reachable current code; archive UYQ-21 behavior is evidence only and does
not authorize a detached cosmetic shell.

#### Required coverage

1. **Cable-to-Cable join:** derive the visible center plus one arm for each connected direction
   from the current six-neighbor physical topology. Exercise disconnected, connected, and
   four-way/five-way/six-way junctions. Four-way and five-way cases are subsets of the six-way
   direction set; the historical renderer explicitly iterates all `EnumFacing` values.
2. **Cable-to-device join:** cover the endpoint segment between a cable and a neighboring
   `ICableConnectableTile`, including connected and disconnected states. The historical contract
   used `getCableExtendedLong(side)`; the current `ICableConnectableTile` interface does not
   expose that visual contract, so its replacement or preservation requires an Architect ruling.
3. **Collision and selection:** make rendered connection geometry agree with ray selection and
   collision behavior, including removal/disconnection and all six directions. Do not treat a
   render-only arm as sufficient.
4. **Client state:** use state derived from authoritative current topology. The current
   `CableConnectionSync`/Packet 96 path synchronizes cable-device port connections, while
   `CableConnectionMaker` and `WorldCableConnectionResolver` own physical six-neighbor and
   reachability semantics. Any new client data, packet payload, NBT, or discriminator requires
   an ADR/Architect approval; do not infer or alter topology to serve rendering.
5. **Lifecycle and item view:** verify resource reload leaves no stale renderer/display-list
   state, and preserve the original three metadata item variants and their inventory/hand/drop
   views. A missing current cable renderer must not be papered over by changing registration or
   item semantics without approval.

#### Evidence and current-file inventory

Current implementation/topology inputs are
`src/main/kotlin/mil/usn/asm/cable/BlockCable.kt:20-73`,
`src/main/kotlin/mil/usn/asm/cable/CableNetwork.kt:38-154`,
`src/main/kotlin/mil/usn/asm/cable/CableConnectionResolver.kt:40-77`,
`src/main/kotlin/mil/usn/asm/cable/CableInterfaces.kt:14-24`,
`src/main/kotlin/mil/usn/asm/cable/serializer/CableConnectionSync.kt:14-76`,
`src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt:60-61`,
`src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt:99-100`,
`src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt:31-56`, and
`src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43.kt:115-121`.
Relevant regression inputs are
`src/test/kotlin/mil/usn/asm/cable/CableTest.kt`,
`src/test/kotlin/mil/usn/asm/cable/serializer/CableStateCodecTest.kt`,
`src/test/kotlin/mil/usn/asm/cable/serializer/CableWireFormatTest.kt`, and
`src/test/kotlin/mil/usn/asm/network/CableConnectionPacketTest.kt`.
Historical evidence is
`/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/block/cable/RenderCable.kt`,
`/Users/akiyama/IdeaProjects/ASM-Recovere/decompile_clean/asm/block/cable/BlockCable.kt`,
and `/Users/akiyama/IdeaProjects/ASM-Recovere/docs/cable/cable.md`.

#### Architect gates and QA

Before promotion, the Architect must decide whether client geometry is derived locally from
current world topology or requires an extension of the existing snapshot, whether Block bounds
and renderer ownership may change, and whether any packet/NBT/registration or resource-loader
contract is affected. The promoted package must include focused topology/geometry assertions and
a Forge client smoke pass for disconnected, connected, four-way, five-way, and six-way cases,
Cable-to-device extension, ray selection, collision, resource reload, and inventory/hand/drop
item views. QA must also verify that no cosmetic state creates or changes a cable connection.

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
