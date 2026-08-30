# Project Documentation Map

This directory contains the active engineering system of record.

| Document | Purpose | Owner role |
|---|---|---|
| `ROADMAP.md` | Ordered milestones, dependencies, and milestone acceptance | General Contractor |
| `tasks/ACTIVE.md` | Work packages currently ready, active, or blocked | General Contractor |
| `tasks/BACKLOG.md` | Prioritized work not admitted to the current milestone | General Contractor |
| `tasks/COMPLETED.md` | Accepted work packages and milestone evidence | General Contractor / QA |
| `tasks/WORK_PACKAGE_TEMPLATE.md` | Required delegation contract | General Contractor |
| `reports/BUILD_STATUS.md` | Last verified build/runtime baseline | QA |
| `reports/KNOWN_ISSUES.md` | Reproducible defects, environment noise, and risks | QA / Architect |
| `decisions/` | Accepted and proposed architecture decisions | Chief Architect |
| `specifications/` | Current subsystem behavioral contracts | Chief Architect / Leads |

Historical decompilation notes, bytecode evidence, and equipment research belong in the companion
`ASM-Recovere` repository. If archive evidence conflicts with an accepted ADR or current user
instruction, escalate; do not silently copy historical behavior into production code.
