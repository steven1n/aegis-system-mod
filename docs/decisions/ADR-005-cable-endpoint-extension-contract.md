# ADR-005 — Restore Cable endpoint-extension capability

- **Status:** Accepted
- **Date:** 2026-08-31
- **Owners:** User / Chief Architect
- **Affected work packages:** WP-M2-ARCH-010, WP-M2-ENG-012, WP-M2-QA-013

## Context

The user promoted visually continuous Cable-to-Cable and Cable-to-device joins while retaining the
existing communication model and the evidence-first reconstruction rule. The original Mod exposed
`getCableExtendedLong(EnumFacing)` on `ICableConnectableTile`, with a default of `0.0`; its Cable
renderer and collision path used that query to extend the source Cable texture into a device.

The current rewrite omitted the interface member. `TileUYK43` retained an unbound equivalent method,
while `TileUYK44` and `TileHitBox` omitted their original override/forwarding paths. Reconstructing the
device-side segment without a Cable-owned capability would require Cable infrastructure to type-switch
on concrete device packages or infer connection depth from unrelated global block bounds.

This is a public Kotlin/JVM interface change and therefore remains gated until the user accepts this
ADR. It does not require a packet, NBT, registry, save-format, authority, signal, or tick-phase change.

## Decision

Add the following read-only geometry query to `ICableConnectableTile`:

```kotlin
fun getCableExtendedLong(side: EnumFacing): Double = 0.0
```

- `TileUYK43` overrides it with the evidenced values: `0.25` on horizontal faces and `0.0` on
  `UP`/`DOWN`.
- `TileUYK44` overrides it with `0.2` on all six faces.
- `TileHitBox` delegates to its validated, same-world installed core and otherwise returns `0.0`.
- All other current implementers inherit `0.0`.
- The caller treats negative, non-finite, or greater-than-one results as `0.0`.
- The queried facing points from the Cable toward the adjacent endpoint, matching original behavior.

The value belongs only to world rendering, component collision, ray selection, and selection outline.
It must not drive `CableNetwork`, Master/Slave port resolution, Packet 96/99, persistence, or business
state. Handheld, inventory, and dropped Cable items remain the accepted 2D icons.

## Alternatives considered

- **Concrete device type switches in Cable code:** rejected because it reverses dependency ownership
  and would require every future device to be added to infrastructure code.
- **Infer extension from global block bounds:** rejected because multi-part and directional devices do
  not expose a unique connection depth through those bounds.
- **Omit the endpoint segment:** rejected because it leaves the promoted Cable-to-device continuity
  objective and confirmed original behavior incomplete.
- **Put geometry in Packet 96:** rejected because Packet 96 is the server-owned logical port graph;
  local world shape is already derivable and must remain separate from communication authority.

## Consequences

- Cable rendering, collision and selection can share one original-compatible endpoint contract.
- The change is source-compatible for current in-tree implementers through the default value.
- Independently compiled third-party implementers of the rewrite interface may have JVM ABI risk;
  no supported external implementer is currently known.
- Focused tests must cover the default, UYK43, UYK44 and validated/dangling proxy cases, invalid-value
  sanitization, and separation from logical communication.
- Engineering remains blocked while this ADR is `Proposed`.

## Compatibility and rollout

No packet discriminator, side, payload, security policy, NBT key, GameRegistry name, Tile id, metadata
meaning, save data, lifecycle phase, or client/server authority changes. Rollback removes only the
new source-level geometry capability and its visual/physical consumers; worlds remain compatible.

The renderer uses locally synchronized block metadata and Tile/proxy state. Packet 96/99 continues to
carry only the logical device-port graph. A dedicated server must not load the client renderer class.

## Evidence

- Architecture ruling: `docs/reports/architecture/WP-M2-ARCH-010-cable-contract.md`
- Inventory: `docs/reports/evidence/WP-M2-BO-011-cable-continuity-inventory.md`
- Current interface: `src/main/kotlin/mil/usn/asm/cable/CableInterfaces.kt`
- Current retained UYK43 method: `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43.kt`
- Original interface/default: `ASM-Recovere/decompile_clean/asm/cable/ICableConnectableTile.kt`
- Original endpoint consumers: `ASM-Recovere/decompile_clean/asm/block/cable/RenderCable.kt` and
  `BlockCable.kt`
- Original overrides: archive UYK43, UYK44 and `block/hitBox/TileHitBox.kt`; suspicious control flow
  was checked against `original/ASM.jar` bytecode as recorded in the architecture report.
