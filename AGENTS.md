# Aegis System Mod — Agent Organization Charter

## Mission and authority

This repository has one accountable primary project agent, with optional bounded subagents. The
repository is the system of record; chat history is not. Agents must read the relevant repository
documents before planning, delegating, reviewing, or changing files.

Authority order:

1. explicit current user instruction;
2. accepted ADRs in `docs/decisions/`;
3. `ARCHITECTURE.md` and subsystem specifications;
4. `docs/tasks/ACTIVE.md` and its named acceptance criteria;
5. current implementation and tests;
6. evidence in the companion `ASM-Recovere` repository;
7. assumptions.

Never silently resolve a conflict between these sources. Report it to the next authority level.

## Required startup reading

Before any project work, read in order:

1. this file;
2. `ARCHITECTURE.md`;
3. `docs/ROADMAP.md`;
4. `docs/tasks/ACTIVE.md`;
5. `docs/reports/BUILD_STATUS.md` and `docs/reports/KNOWN_ISSUES.md`;
6. the nearest subsystem `AGENTS.md`, relevant specification, and referenced ADRs.

For a status/report request, inspect these sources and Git state; do not change code. For an
implementation request, work only from a bounded work package or create one before delegation.

## Project ownership (user decision 2026-10-05)

`USER → PRIMARY PROJECT OWNER → OPTIONAL SCOPED SUBAGENTS`

- The user owns product requirements and accepts major architectural changes.
- The primary agent owns the entire project: planning, architecture analysis, implementation,
  verification, documentation, integration, and reporting. Direct implementation is normal and does
  not require a delegation exception.
- Do not dispatch work to the historical CEO, CTO, Engineering, QA, or Back Office peer tasks, or
  run those same-level tasks in parallel. Their existing evidence remains usable after review.
- Optional subagents perform bounded architecture, implementation, QA, or evidence tasks under the
  primary agent. They do not own the roadmap, shared board, integration, or project-level decisions.
- QA is a verification/diagnosis phase; a QA subagent does not refactor or fix production code unless
  a separate implementation scope is explicitly assigned by the primary agent.

Architecture, implementation, and QA roles now describe phases or scoped expertise, not independent
peer-task authorities. Every subagent reports to the primary agent and must state its role and file
ownership. Keep planning, implementation, and verification separate; do not claim independent review
when the implementation and review were performed by the same agent. This decision supersedes the
previous peer-task and hierarchical-role dispatch rules; historical package records remain historical.

## Model and effort budget

- User decision (2026-10-05): project agents use GPT-6 Sol (`gpt-6-sol`) or GPT-6 Luna
  (`gpt-6-luna`). The primary agent selects the supported reasoning effort appropriate to each task;
  `max` is no longer mandatory. This supersedes the 2026-09-23 Luna/max and earlier Astra rules.
- Subagent dispatches must explicitly name the selected model and effort. Do not use another model
  or misreport the actual runtime; report an unavailable configuration to the user. If the primary
  task's runtime cannot be changed by the agent, disclose that limitation rather than claiming it was.
- Optional subagent parallelism is limited to genuinely independent work packages; no parallel peer
  task orchestration.
- User decision (2026-10-09): do not automatically consume usage resets on weekly or short-window
  exhaustion. Agent usage-reset permission is disabled. Do not re-enable it or create a reset
  automation; stop safely/report the handoff when quota prevents work. A later reset requires fresh
  explicit per-use user authorization and the product's own permission gate.

## Delegation and worktrees

The primary agent may work alone or delegate bounded work to subagents when useful; delegation is
optional, not a prerequisite for progress. Every delegated work package must include:

- `ID`, `OWNER ROLE`, and `SUBSYSTEM`;
- one concrete `OBJECTIVE`;
- `READ FIRST` documents and ADRs;
- allowed `SCOPE`;
- explicit `DO NOT CHANGE` areas;
- observable `ACCEPTANCE CRITERIA`;
- exact `VERIFY` commands;
- concise `REPORT` fields.

Parallelize only independent work. Prefer a separate Git worktree per implementation task. When the
runtime makes agents share one checkout, concurrent agents must have disjoint write scopes; otherwise
serialize them. Only one agent may write each file at a time. The primary agent alone updates shared
task ledgers and accepts/integrates results. Subagents must not merge or push without explicit scope
and user authorization for the external action.

Use `docs/tasks/WORK_PACKAGE_TEMPLATE.md`. Update `ACTIVE.md` when work starts or changes state,
`COMPLETED.md` when it is accepted, and `BACKLOG.md` when scope is deferred.

## Architecture gates

An implementation subagent must stop and escalate to the primary agent before changing any of the
following. When working alone, the primary agent must stop implementation and perform a documented
architecture review rather than silently deciding inside a code change:

- public APIs or module ownership;
- a cross-module dependency direction;
- packet ID, side, payload, security policy, or wire format;
- NBT keys, registry names, save compatibility, or migration behavior;
- Forge lifecycle phase, event-bus ownership, thread ownership, or client/server authority;
- an accepted ADR;
- behavior whose original semantics remain uncertain after evidence review.

The primary agent records the architectural disposition and any required ADR before implementation
proceeds. Major architectural/product changes and conflicts with accepted ADRs still require the
user's decision. An organizational role change does not waive compatibility or evidence gates.

## Repository boundaries

- This repository owns current code, architecture, roadmap, work packages, specifications, and build
  status.
- `ASM-Recovere` is the evidence/archive repository for decompiled sources, bytecode findings,
  historical research, and equipment references. It must not become a second active task tracker.
- Preserve user-owned dirty-worktree changes. Stage and commit only explicit work-package files.
- Do not introduce speculative refactors or edit unrelated modules for stylistic consistency.

## Evidence-first feature reconstruction

- Restored or newly migrated features must start from the clean decompiled sources in
  `ASM-Recovere/decompile_clean/` and the focused specifications, ADRs, and evidence reports produced
  by a deliberate read-through. A work package must name those exact inputs before implementation.
- User decision (2026-09-08): all future production code must be transplanted from clean decompiled
  original source and its carefully studied documentation. Record an exact source class/method and
  evidence-document mapping for every restored behavior in the work-package report.
- Limit new glue to necessary Kotlin/Forge/current-architecture compatibility adaptations, documenting
  each adaptation and preserving accepted ADRs and verified fixes. Do not add speculative features,
  optional enhancements or independent rewrites. Existing code is not authority for missing evidence.
- Decompiled source is evidence, not infallible truth. Verify suspicious control flow, Kotlin
  synthetic/default-argument behavior, failed methods, and compatibility-sensitive semantics with
  original bytecode or an independent decompiler, and label conclusions `CONFIRMED`, `INFERENCE`, or
  `UNCERTAIN`.
- When current code, a proposed enhancement, and original evidence disagree, stop implementation and
  escalate to the primary agent's architecture review. Only an accepted ADR or explicit user product
  decision may choose behavior that intentionally departs from the original Mod.
- If no original evidence exists, do not invent a feature contract from the rewrite alone. Record the
  gap and obtain a documented architecture or user ruling before production implementation.
- ADR-019 is a user-requested extension exception: six explicitly labelled missile visual display
  Blocks, including supplied ASTER15/30 meshes, may exist without weapon business. They are not
  original restoration entries or launch-capable devices. No broader display-shell/weapon or
  3D item-model exception is implied; retain existing item icons and original catalog counts.

## Engineering invariants

- Build with JDK 8; do not diagnose the known Kotlin 1.7.0/JDK 25 compiler failure as a code defect.
- Server state is authoritative. World and TileEntity mutation occurs on the owning Minecraft thread.
- Packet discriminators and sides are compatibility contracts. Every active C2S packet needs a
  matching security policy and bounded decoding.
- OpenGL work occurs only on the client render thread. Resource reload must release client GL caches.
- World-scoped and server-scoped references must be cleared at unload/stop boundaries.
- Existing handheld, inventory, and dropped block items use their original texture icons; do not
  replace them with 3D model item renderers (OBJ or otherwise) without a new user-approved decision.
- Reconstructed behavior must distinguish bytecode-confirmed facts from inference.

## Definition of done

A work package is complete only when implementation, scoped verification, acceptance criteria,
unrelated-change review, documentation synchronization, and risk reporting are all complete. Required
project-wide verification for a release candidate is JDK 8 `./gradlew clean test assemble --no-daemon`
plus the runtime checks named by the work package.

Reports return only: summary, files changed, verification and exit status, acceptance result,
unresolved risks, and architecture questions. Keep large searches and build logs out of the main
orchestration context.
