# Architecture Decision Records

Status values: `Proposed`, `Accepted`, `Superseded`, `Rejected`.

An ADR is required before changing public APIs, module ownership/dependencies, wire protocol, NBT or
registry compatibility, Forge lifecycle/thread authority, or an already accepted decision. Small local
implementation details do not require an ADR.

Index:

- `ADR-022-isolated-development-environment.md` — Accepted limited USER2026-10-11 environment request; independent IdeaProjects local repository, neutral temporary identity, NeoForge1.21.1/JDK21/Kotlin; no brand/business/remote/game authority.

- `ADR-021-project-renewal-and-neoforge-identity.md` — Proposed2026-10-10; new-brand/NeoForge1.21.1 planning authorized, retain legacy and use new saves; Pelagos identity and implementation await USER approval.

- `ADR-020-uyk43-rejoin-initialization.md` — Accepted2026-10-10 original+USER批准supplement; d53be61 implementation/independentQA11643/424 locallyintegrated516abcb; KI022PENDINGNATIVE, no game/save/push permission.

- `ADR-001-repository-system-of-record.md` — current engineering state belongs in this repository.
- `ADR-002-server-authoritative-runtime.md` — server owns mutable gameplay state.
- `ADR-003-wire-and-save-compatibility.md` — packet IDs, NBT, registry names are contracts.
- `ADR-004-spy1d-multiblock-proxy-compatibility.md` — proposed SPY-1D proxy, registry, NBT, and rollout contract.
- `ADR-005-cable-endpoint-extension-contract.md` — accepted restoration of the original Cable endpoint-extension capability.
- `ADR-006-cable-item-segment-rendering.md` — accepted original small Cable-segment rendering for Cable items only.
- `ADR-007-staged-original-creative-catalog.md` — accepted staged restoration of evidence-confirmed original creative Items and placeable devices.
- `ADR-011-uyq21-connected-power-slice.md` — accepted2026-10-07 ADS-side original UYQ21/seat/Power slice, explicit limited presentation and authenticated loaded-target control; ENG068 then independent QA069, not product acceptance.
- `ADR-014-cd-powered-spy-observation.md` — Accepted2026-10-08 NORMAL C&D powered-SPY loaded projection, exact-SPY receipt/reset and one nearby71 read; scoped extension of ADR013, ENG083 then independent QA084.
- `ADR-015-usc42-connected-power-observation.md` — Accepted 2026-10-08 USC local connection/power/status first; named identity/state/64/96 record/whitelist/lifecycle/qualified view. ENG-089 then independent QA-090; wireless Link11 deferred.
- `ADR-TEMPLATE.md` — required format for new decisions.
- `ADR-016-normal-link11-radar-sharing.md` — Accepted2026-10-08 NORMAL sameWorld public radio-only sharing, explicit80 wire/currentNBT adapter, dedicated LINK authority/bounds/quiescence/access cleanup. Frozen ENG-094 then independent QA-095.
- `ADR-017-local-ciws-complete-runtime.md` — Accepted2026-10-09 USER `我接受adr017`: complete local ADS/CD/WCS/CIWS original business with named server/ticket/restore/sync/identity scope; frozen ENG-098 then independent QA-099, not product acceptance.
