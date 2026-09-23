# Aegis System Mod — Agent Organization Charter

## Mission and authority

This repository is developed through a hierarchical multi-agent workflow. The repository is the
system of record; chat history is not. Agents must read the relevant repository documents before
planning, delegating, reviewing, or changing files.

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

## Chain of command

`USER → GENERAL CONTRACTOR → CHIEF ARCHITECT → ENGINEERING LEAD → IMPLEMENTATION AGENT → QA`

- The user owns product requirements and accepts major architectural changes.
- The General Contractor owns milestones, dependencies, delegation, integration, and reporting.
- The Chief Architect owns boundaries, public APIs, lifecycle rules, protocols, persistence, and ADRs.
- Engineering Leads own bounded implementation packages and local design choices.
- Implementation Agents own exactly one scoped work package.
- QA verifies acceptance criteria and diagnoses failures; QA does not redesign or perform broad fixes.
- Back-office agents may search, inventory, reduce logs, synchronize docs, and perform mechanical work.

Lower roles must not override higher-role decisions. Every delegated task must state the role being
performed. The General Contractor normally does not implement routine features; the Chief Architect
normally does not implement business features. If only one agent is available, it must still separate
planning, implementation, and QA phases and report that no independent review occurred.

## Model and effort budget

- User decision (2026-09-23): every role uses GPT-6 Luna (`gpt-6-luna`) with the highest supported
  reasoning effort (`max`), including CEO, CTO, Engineering, QA and Back Office. This supersedes the
  2026-09-08 Astra/low decision.
- Dispatches must explicitly set this model and effort. Do not substitute another model or reduce
  effort; report an unavailable configuration to the user. OpenAI's official GPT-6 Luna model page
  lists `max` as a supported reasoning effort.
- Multi-agent execution: only for genuinely independent work packages.

## Delegation and worktrees

In organization mode, the General Contractor should delegate bounded implementation, research, and
QA work when agent tools are available. Every delegated work package must include:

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
serialize them. No two agents may edit the same file without an explicit integration owner.

Use `docs/tasks/WORK_PACKAGE_TEMPLATE.md`. Update `ACTIVE.md` when work starts or changes state,
`COMPLETED.md` when it is accepted, and `BACKLOG.md` when scope is deferred.

## Architecture gates

An Engineering Lead must escalate before changing any of the following:

- public APIs or module ownership;
- a cross-module dependency direction;
- packet ID, side, payload, security policy, or wire format;
- NBT keys, registry names, save compatibility, or migration behavior;
- Forge lifecycle phase, event-bus ownership, thread ownership, or client/server authority;
- an accepted ADR;
- behavior whose original semantics remain uncertain after evidence review.

The Chief Architect records an accepted change as an ADR before implementation proceeds.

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
  escalate to the Chief Architect. Only an accepted ADR or explicit user product decision may choose
  behavior that intentionally departs from the original Mod.
- If no original evidence exists, do not invent a feature contract from the rewrite alone. Record the
  gap and obtain an Architect or user ruling before production implementation.

## Engineering invariants

- Build with JDK 8; do not diagnose the known Kotlin 1.7.0/JDK 25 compiler failure as a code defect.
- Server state is authoritative. World and TileEntity mutation occurs on the owning Minecraft thread.
- Packet discriminators and sides are compatibility contracts. Every active C2S packet needs a
  matching security policy and bounded decoding.
- OpenGL work occurs only on the client render thread. Resource reload must release client GL caches.
- World-scoped and server-scoped references must be cleared at unload/stop boundaries.
- Existing handheld, inventory, and dropped block items use their original texture icons; do not
  replace them with 3D MQO item renderers without a new user-approved decision.
- Reconstructed behavior must distinguish bytecode-confirmed facts from inference.

## Definition of done

A work package is complete only when implementation, scoped verification, acceptance criteria,
unrelated-change review, documentation synchronization, and risk reporting are all complete. Required
project-wide verification for a release candidate is JDK 8 `./gradlew clean test assemble --no-daemon`
plus the runtime checks named by the work package.

Reports return only: summary, files changed, verification and exit status, acceptance result,
unresolved risks, and architecture questions. Keep large searches and build logs out of the main
orchestration context.
