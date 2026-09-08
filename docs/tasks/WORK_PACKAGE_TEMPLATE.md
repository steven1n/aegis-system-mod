# Work Package Template

Copy this template into `ACTIVE.md` or provide the same fields when delegating.

## WP-AREA-NNN — Short title

- **Status:** READY | ACTIVE | BLOCKED | QA | COMPLETE
- **Owner role:** Architect | Engineering Lead | Implementation | QA | Back Office
- **Model / reasoning:** `gpt-6-astra` / `low` (all roles; user decision 2026-09-08)
- **Subsystem:** one bounded subsystem
- **Dependencies:** work-package IDs or `none`
- **Parallel group:** identifier or `none`

### OBJECTIVE

One concrete observable outcome.

### READ FIRST

- `AGENTS.md`
- nearest subsystem `AGENTS.md`
- relevant specification and ADRs
- exact evidence documents when reconstructing original behavior
- exact clean decompiled source classes/methods and their studied documentation; missing evidence
  requires investigation before production implementation

### SCOPE

- Files/directories allowed to change.

### DO NOT CHANGE

- Protected APIs, protocols, persistence, lifecycle, and unrelated files.

### ACCEPTANCE CRITERIA

1. Observable criterion.
2. Compatibility/non-regression criterion.
3. Documentation criterion when applicable.

### VERIFY

```bash
exact scoped command
```

State any required game/runtime procedure separately.

### REPORT

Return only:

- summary;
- files changed;
- original-source/documentation mapping and any necessary compatibility adaptations;
- commands and exit status;
- acceptance criteria result;
- unresolved issues;
- architecture questions.

Do not attach full build logs unless requested. Do not mark complete when a required runtime criterion
was not executed.
