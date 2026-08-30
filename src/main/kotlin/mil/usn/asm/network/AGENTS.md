# Network Department Rules

Read root `AGENTS.md`, `ARCHITECTURE.md`, `docs/specifications/networking.md`, ADR-002, and ADR-003.

- `PacketId`, registration side, payload order and established bounds are compatibility contracts.
- Every active server-bound packet requires a matching `ServerPacketPolicy` and tests.
- Decode bounds precede allocation; game mutation follows main-thread handoff and authorization.
- Do not add an unbounded gzip/string/collection decoder or accept trailing data without specification.
- Do not broaden packet audiences for convenience; prefer the narrow required audience.
- Packet work packages must name discriminator, side, validation, thread, audience, cleanup, and tests.
- Any protocol or NBT change stops and escalates to the Chief Architect for an ADR.

Minimum verification is focused network/security tests plus JDK 8 `./gradlew test --no-daemon`.
