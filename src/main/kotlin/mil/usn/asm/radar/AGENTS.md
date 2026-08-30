# Radar Department Rules

Read root `AGENTS.md`, `ARCHITECTURE.md`, `docs/specifications/radar.md`, networking rules, and ADR-002.

- Server radar/track state is authoritative; render angles and client caches never drive detection.
- Preserve physical Cable/UYK routing requirements unless an accepted architecture decision changes it.
- Treat range, horizon, obstruction, targeting and formation semantics as gameplay contracts.
- Verify suspicious decompiled loops/conditions against bytecode evidence before changing behavior.
- World/entity references and client tracks must clear at their documented lifecycle boundaries.
- Radar changes require focused detection/track/formation tests and a connected runtime path.
- Packet/schema, track identity, targeting priority, or sensor-physics changes escalate to Architect.

Do not fold weapon, GUI, or rendering redesign into a radar work package merely because they consume
radar state.
