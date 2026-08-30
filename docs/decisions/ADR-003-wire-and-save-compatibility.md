# ADR-003 — Preserve wire and save compatibility surfaces

- **Status:** Accepted
- **Date:** 2026-08-30
- **Owners:** Chief Architect

## Context

The rewrite preserves original packet discriminators while incrementally migrating message classes.
Worlds also contain Tile NBT and registry identifiers, including names accidentally used by an early
rewrite version. Silent changes can corrupt worlds or desynchronize clients and servers.

## Decision

Packet discriminator, registration side, payload layout, NBT key/meaning, GameRegistry name, and
legacy remap behavior are compatibility contracts. Active server-bound packets require explicit
security policy and bounded decoding. A change requires a proposed ADR that explains compatibility,
migration, rollback, and tests before implementation.

## Consequences

- Local refactors must preserve wire and save semantics by default.
- Packet registration and server policy manifests remain test-coupled.
- New messages consume an evidence-backed reserved ID or a user-approved protocol extension.
