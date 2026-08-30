# ADR-001 — Active repository is the engineering system of record

- **Status:** Accepted
- **Date:** 2026-08-30
- **Owners:** User / General Contractor

## Context

Current code lived in `Aegis-System-Mod` while plans and status lived in `ASM-Recovere`. Both evolved,
and the code README and older progress counters became stale. Agents could select conflicting sources.

## Decision

`Aegis-System-Mod` owns current architecture, ADRs, specifications, roadmap, active/backlog/completed
work packages, build status, and known issues. `ASM-Recovere` remains the evidence and history archive
for decompiled sources, bytecode findings, equipment research, and the reconstruction ledger.

The explicit user instruction is still higher authority than either repository. Archive evidence may
inform a decision but does not itself authorize current implementation.

## Consequences

- New agents can start from one short root map and bounded documents.
- Legacy status documents need a visible migration banner rather than parallel updates.
- Work packages must link evidence from the archive when reconstructing behavior.
- This does not merge or delete either repository.
