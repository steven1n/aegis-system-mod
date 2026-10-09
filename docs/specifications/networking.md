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

## UYQ21 limited Power admission (ADR011; candidate64ccc40)

Activate68 CLIENT only: Tile header +ordered seatId/entityId ints, single-seat-1, NORMAL21bytes;
33-byte ACTS-framed header exists but NORMAL handler rejects ACTS. Bounded256/100tick client
pending is world/Tile/entity identity-bound, precise/Forge1/32 pose validated, cleared at boundaries.
Existing69/71 bytes/sides/policy stay intact; exact-UYQ state-only adapter and powered seated session
may reach supported loaded graph targets without globally widening old nearby guards. C2S receipt
window/world guard prevents queued boundary elevation before lookup; unchanged wire has no nonce
to identify a packet first received after another session opens. Successful authenticated window
gets one requester69 snapshot, not a global/periodic sync. Logical512/2048/128 and1mutation/8reads
per5ticks bounds are not a measured whole-world resource budget. New96 device content has two
ADS/WCS masters, old finite shapes unchanged and infinity receivers emit no bytes; direct inner
codec fixture passes independently, live delivery/ordering/mixed-build behavior remains unqualified.

## Work-package requirements (future messages)

CIWS ADR017/ENG098-R3a33fdd3 islocallyintegrated withindependentsource/49focused/395full PASS,
notnativewireconvergence.64CLIENT adds exactCIWS toexistingUSC29/41 framing;67CLIENT13/25,
70CLIENT14/26 (NO70SERVER),75CLIENT17/29; NORMALCIWSapplicationrejectsACTS.69/71/security/
ordinaryreadradius unchanged; exactCIWS target/receipt inexistingPower context.96 addsstatic
typedCIWSbridge finitecontent; WCSsecondinfinityreceiver writesno extra finitepayload bytes.
Initial/lateCIWS S35uses sixexistingTilekeys withqualifiedclientthread/World/installedidentity
checks aroundsingleinit. Packet3CLIENTbounded singlegzip(x/y/zInt+modifiedUTF):1024compressed/
256inflated/64UTF/CRCISIZE/trailingvalidation; onlythreeoriginalaegissystemmod events maptoasm
playRecord. CurrentWorld/thread/side/Yvalidityguard, no inventedsource-chunk prerequisite;
original500-blocksenderaudience retained. No nonce/freshness/runtimeproof fromthese fixtures.

Accepted ADR-016 admits80 SERVER+CLIENT (NORMAL21/ACTS33, header+twoInt),83 SERVER13/25,
81/82 CLIENT0. Explicit Open0/Join1/Single2 wire adapter preserves currentenum/NBT Single0/
Open1/Join2; wire3/invalid/trailing/ACTS apply rejected. New exact enrolled LINK session owns
remote addressedCD authority; mutation33/LINK11_CHANGE and read25 dedicatedhandler check,
not genericmode/power/read permission. Window/world/loadedidentity/edit/8-blockLINK/rates
rechecked before apply. Existing69–71/96 and50/51bytes/rates remain. Only queued50/51 receipt
World qualification permitted, no freshnonce promise. Code and independent QA still required.

ADR-015 implementation7dfa8ed and distinct finalQA6a79772 have independent108/341 automated/
source/package PASS. Exact USC64 CLIENT decoding/queued helper and qualified69/authorized UYQ
USC eligibility/96 finite content fixtures are verified; actual Netty/watchers/normal DataLINK
startup/global publication/mixed-build runtime/dedicated remain NOT RUN. IDs/69–71 policy and
wire/radius/codec unchanged. No stronger nonce/fresh/complete/correlated-state claim is admitted.

Accepted ADR-015 (2026-10-08) admits reserved64 CLIENT only for exact USC-42. Original Tile
header + pitch/yaw Doubles (NORMAL29/ACTS41), finite/trailing validation and queued loaded identity
apply; ACTS apply withheld. No SERVER64/70/80–83 or new angle producer. Existing69/71 bytes/
sides/audiences/8-block ordinary radius remain. Exact USC joins the authenticated existing UYQ
target whitelist with all captured-target/seat/edit/graph/rate guards unchanged. NORMAL69 USC
receipt is transient and qualified only after setter→dirty/block-update; invalid context stays
Unknown. Packet96 finite LINK adds its second slave, order cd then uyk44; common codec unchanged,
matching new builds only, no asserted enforcement/mixed-build guarantee. Frozen ENG-089 and
independent QA-090 are required; this admission is not network/runtime PASS.

A new message package names its reserved ID and side, payload schema, maximum sizes, validation policy,
thread handoff, audience, compatibility evidence, unit tests, and runtime handshake test. Protocol
changes are never hidden inside a GUI or device feature package.
