# Networking Specification

## Protocol ownership

`PacketHandlerASM` owns the single `AegisSystemMod` SimpleImpl channel. `PacketId` is the reserved
discriminator map. Business packages own their message payload and handler behavior, but may not
change discriminator or side without ADR-003.

## Registration invariants

- A `(Side, discriminator)` pair is unique.
- The same discriminator may exist on both sides only when the established protocol requires it.
- Every active `Side.SERVER` registration has one matching `ServerPacketPolicy`.
- Packet registration, policy manifest, and handler-direction tests change together.

## Decode and validation order

For client-to-server messages:

1. enforce payload, collection, gzip, and string bounds while decoding;
2. reject invalid enum ordinals, trailing bytes where forbidden, and malformed coordinates;
3. confirm direction and authenticated player context;
4. schedule game-state work onto the server thread;
5. validate chunk/world, interaction distance, editing capability, GUI session or ownership as needed;
6. mutate authoritative state;
7. synchronize only the audience that requires the result.

Do not trust a client TileEntity class, mode, target ID, or coordinate merely because it decoded.

## Audience and lifecycle

- Use watchers of the relevant chunk for dense Tile synchronization when appropriate.
- Use explicit target/range/all sends only when the business requirement calls for them.
- Partial packet accumulators and client caches clear on world transitions.
- Global request limiters tolerate clock/world reset without retaining prior-server state.

## Work-package requirements

A new message package names its reserved ID and side, payload schema, maximum sizes, validation policy,
thread handoff, audience, compatibility evidence, unit tests, and runtime handshake test. Protocol
changes are never hidden inside a GUI or device feature package.
