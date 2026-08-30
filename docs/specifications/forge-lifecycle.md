# Forge Lifecycle Specification

## Startup order

`AegisSystemMod.preInit` performs, in order:

1. logger registration;
2. configuration load;
3. network message registration;
4. Block and TileEntity registration.

`AegisSystemMod.init` performs:

1. GUI handler registration;
2. FML and Forge event-bus registration;
3. client renderer/model registration through the sided proxy;
4. remaining proxy initialization.

Do not move a service to another phase merely for code organization. A phase change is an architecture
gate because registry timing, resource manager availability, and dedicated-server classloading differ.

## Side boundaries

- Common code must load on dedicated servers without resolving client classes.
- Rendering, Minecraft client caches, OpenGL, and `@SideOnly(CLIENT)` behavior remain behind the client
  proxy or client-only types.
- A TileEntity constructor does not own a valid world/position. Use `initEntity()` after installation.

## Tick and world boundaries

- Cable topology updates are coalesced and executed at the appropriate tick phase.
- Client and server queued actions remain separated.
- World unload removes every registered object belonging to that world.
- Server stop clears global server-world state, including Link11 references.
- Resource reload is a client resource boundary, not a server lifecycle event.

## Change acceptance

Any new event bus subscription documents bus, side, event phase, owner, cleanup, and test seam. Any new
global registry documents scope and reset event. Forge startup/runtime smoke testing is required for
changes that classloading or unit tests cannot prove.
