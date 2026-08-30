# ADR-002 — Server-authoritative runtime and explicit lifecycle cleanup

- **Status:** Accepted
- **Date:** 2026-08-30
- **Owners:** Chief Architect

## Context

Cable connectivity, device power/modes, radar tracks, and weapon assignments affect multiplayer game
state. Forge SimpleImpl handlers may run off the Minecraft thread, and integrated-world transitions
can leave global references alive if cleanup is incomplete.

## Decision

The server owns mutable gameplay truth. Clients hold derived GUI/render caches only. Any handler that
mutates world, player, entity, or TileEntity state executes on the owning Minecraft thread. World-
scoped caches clear on unload; server-scoped registries clear on server stop. Tile construction does
not assume world or coordinates; deferred initialization uses the installed Tile lifecycle.

## Consequences

- Client presentation cannot invent or authoritatively toggle unsynchronized domain state.
- New global services must document and test their cleanup boundary.
- Any proposal to make a client authoritative or add cross-thread mutation requires a superseding ADR.
