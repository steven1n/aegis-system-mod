# WP-M2-QA-026 — Tier B1 creative-catalog Item verification

## Verdict

**ACCEPT (2026-09-08).** The product owner returned PASS for the requested manual matrix.
The following automated-run details retain their original execution scope; the later user result
closes the manual checks, without claiming additional instrumentation or a full dedicated-server run.

The integrated Tier B1 implementation passes the focused registry/catalog
tests and the complete JDK 8 build gate. Dedicated/common and integrated-client startup reached the
expected Forge/Mod states without candidate registry or client-linkage failures. Creative-tab
visibility, item-context rendering, inert-use behavior, exclusions/regressions and F3+T were
subsequently accepted through the user-performed matrix.

## Candidate and environment

- Functional commit: `771e437` (integrated handoff `0417e23`)
- QA worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-026`
- Branch: `codex/wp-m2-qa-026`
- JVM: Azul OpenJDK `1.8.0_502`
- Gradle 7.6.6; Forge/Minecraft 1.7.10-10.13.4.1614; Kotlin 1.7.0
- Main worktree user changes (`AegisSystemMod_at.cfg`, `sounds.json`, `mcmod.info`) were not touched.

## Commands and results

| Command | Exit | Result |
|---|---:|---|
| Focused `CreativeCatalogItemTest`, `RegistryItemTest`, `RegistryBlockTest` | 0 | PASS; 10/10 test cases |
| `./gradlew clean test assemble --no-daemon` | 0 | PASS; 208/208 tests, 0 failures/errors/skips |
| `./gradlew runServer --no-daemon` | 0 | Forge common/server discovery reached 4 mods; stopped at fresh-worktree EULA gate |
| `./gradlew runClient --no-daemon` | 143 | Client reached world, protocol handshake and integrated server; QA terminated GUI after smoke audit |
| `git diff --check` | 0 | PASS |

Build output: `/tmp/aegis-m2-qa-026-build.log`; focused output: `/tmp/aegis-m2-qa-026-focused.log`.
Artifact SHA-256 values from this QA build:

```text
f1d6db7c2e9ed1c5b3230f056f147bf9c5937f75be10042b8a2ad08dd7425511  Aegis-System-Mod-0.0-dev.jar
4d3b33e06526116a6642f561e7b5b783e7b17fe6b37f33043b3dd85ade1ccb8d  Aegis-System-Mod-0.0-sources.jar
412b9f804f41b977fc14f8cf7c1c8b79244ac45f597fb1a0549b09e5c409a65f  Aegis-System-Mod-0.0.jar
```

## Acceptance matrix

- **PASS:** Focused tests verify the exact ordered eleven-item manifest, identity/type/icon mapping,
  maximum stack size one, and absence of custom use behavior. RegistryBlock tests remain green, so
  existing block/catalog registrations are not displaced.
- **PASS:** Full suite and assembly complete with 208/208 tests; reobf/shadow/final assembly succeed.
- **PASS:** `runServer` common-side discovery identifies 4 mods without client-only linkage failure.
  The session stops before ticking because no EULA was present in the isolated worktree; this is an
  environment gate, not a production failure.
- **PASS:** Client log shows Aegis initialization, 4 mods, integrated dimensions, protocol version 2
  on both sides, modded connection established, and `New World` entry in
  [latest.log](/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-026/run/logs/latest.log).
- **PASS:** No candidate-specific registry, missing-texture, renderer, Tile/NBT, or GL failure was
  observed. Kotlin multi-release ASM, Forge version-check JSON, OpenAL, and absent sound files are
  known environment noise.
- **NOT RUN:** Actual creative-tab visibility and ordering in the GUI; first/third-person hand,
  hotbar, inventory and dropped-item flat icon appearance.
- **NOT RUN:** Right-click/use attempts proving no consumption, entity/world/NBT/GUI/Packet effects.
- **NOT RUN:** F3+T followed by re-observation of all item icons.

## Authorized Tier B1 manifest

The focused manifest test covers exactly these eleven entries: `Item_SM-2`, `Used_Mk.13_canister`,
`Item_TcTM`, `Used_Mk.14_canister`, `Item_ASR`, `Used_Mk.15_canister`, `Used_Mk.25_canister`,
`Used_Mk.214_canister`, `Item_SM3`, `Used_Mk.21_canister`, and `Item_SM2_Block4`.

ESSM, SRBOC, hidden launcher/bullet/debug controls, existing nine logical entries, and Cable metadata
0/1/2 are covered by manifest/exclusion assertions and unchanged source paths; their live GUI visual
presence was not manually inspected in this run.

## Minimal manual matrix

1. Open the ASM creative tab and verify the eleven Items appear exactly once in ADR-007 order; ESSM,
   SRBOC and hidden controls must be absent. Existing nine logical entries and three Cable variants
   must remain present.
2. For each metadata-appropriate Item, verify stack limit one and original flat icon in creative,
   hotbar, first-person hand, third-person hand, and dropped form.
3. Right-click/use each Item in a test world; expect no consumption, entity spawn, world mutation,
   NBT write, GUI, or packet activity.
4. Trigger F3+T, repeat the icon checks, and inspect the fresh log for registry, texture, renderer,
   GL, Tile, or NBT errors.

No shared task-board document was changed by QA; no merge or push was performed.
