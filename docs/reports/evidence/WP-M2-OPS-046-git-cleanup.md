# WP-M2-OPS-046 — BMD acceptance, main integration and safe branch cleanup

## Outcome

**COMPLETE, 2026-10-06.** USER `通过 清理git的分支 把最新的分支合并到main去`
accepts BMD overall and requests Git maintenance. Source b0929e7 and independent report f672043
were already main ancestors at830c2eb; explicit `git merge --ff-only codex/wp-m2-qa-045`
reported Already up to date. No unnecessary merge/rebase of old or rejected candidates.

Accepted catalog is now28/46 logical entries/30 stacks, not28 complete business runtimes.
Self/independent JDK8 focused26/26 and full229/229 are prior verified evidence, not new runs.
User PASS is an overall acceptance, not a list of individually measured checks or a new agent
client run. QA-045 independent NOT RUN matrix and internal S35/queue/dedicated limits retained.

## Cleanup rule and actual actions

App list_artifacts returned no managed attachments on this task. These are CLI-created Git
worktrees; no managed worktree or repository directory was archived/deleted. All live scoped
implementation/QA agents are completed, with no source writer running.

Every target was rechecked for current HEAD==recorded SHA, exact branch, clean tracked/untracked
status, unlocked inventory and ancestry in main. Each worktree was switched to **detached HEAD at
the same SHA**, then the branch was removed with **non-force git branch -d**. Post-check found
the same SHA and clean status. No worktree removal, force deletion, reset, stash, reflog expiry,
GC, resource overwrite or ignored-file deletion. Git metadata only; all directories and their
build packages/logs/world saves remain intact.

### Eight deleted local refs (all commits remain reachable from main)

| Deleted branch | Frozen SHA | Worktree retained at same detached SHA |
| --- | --- | --- |
| codex/wp-m2-eng-012 | 83c1daa9e0a43c782e2dcac4b2a2e562cec60850 | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-012 |
| codex/wp-m2-eng-034 | 3192bbd9f2467dabacbb90c39ad251f5f1497e93 | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-034 |
| codex/wp-m2-eng-037 | 575faf6e4c7efc6b29f2bdb3082612c448ebf767 | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-037 |
| codex/wp-m2-eng-044 | b0929e78428159a19be3f0b82ed71a0af318facb | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-044 |
| codex/wp-m2-qa-004 | 13e9ad2baddaaa91f8bfaef10ee67949c6f1074a | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-004 |
| codex/wp-m2-qa-035 | 8ac51a27bff02f25b83578771eadbd2f36148bc5 | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-035 |
| codex/wp-m2-qa-038 | bf78b70fc13f1e69e6220b25dbe04c27aebfc2a5 | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-038 |
| codex/wp-m2-qa-045 | f6720439d736317a683d3550da8b2ea6e2f20e43 | /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-045 |

### Twenty-three retained historical refs

Each retained branch has commits not reachable by ancestry from main; some may have been
cherry-picked or their reports copied, but that is not permission to merge/delete their history.
Two also contain user/unrelated uncommitted documents. These were not switched or modified.

| Retained branch | Independent commit count vs audit main | Dirty / preserved paths |
| --- | ---: | --- |
| codex/wp-m1-eng-005 | 1 | clean, history retained |
| codex/wp-m1-qa-003 | 1 | clean, history retained |
| codex/wp-m1-qa-resume | 1 | clean, history retained |
| codex/wp-m2-arch-002 | 3 | clean, history retained |
| codex/wp-m2-arch-006 | 2 | M docs/specifications/rendering.md |
| codex/wp-m2-arch-023 | 2 | clean, history retained |
| codex/wp-m2-arch-028 | 2 | clean, history retained |
| codex/wp-m2-arch-029 | 1 | clean, history retained |
| codex/wp-m2-arch-030 | 1 | clean, history retained |
| codex/wp-m2-bo-005 | 1 | ?? docs/reports/evidence/WP-M2-BO-011-cable-continuity-inventory.md |
| codex/wp-m2-bo-022 | 1 | clean, history retained |
| codex/wp-m2-bo-027 | 1 | clean, history retained |
| codex/wp-m2-bo-028 | 1 | clean, history retained |
| codex/wp-m2-eng-003 | 9 | clean, history retained |
| codex/wp-m2-eng-016 | 1 | clean, history retained |
| codex/wp-m2-eng-020 | 3 | clean, history retained |
| codex/wp-m2-eng-025 | 1 | clean, history retained |
| codex/wp-m2-eng-031 | 1 | clean, history retained |
| codex/wp-m2-qa-013 | 1 | clean, history retained |
| codex/wp-m2-qa-017 | 1 | clean, history retained |
| codex/wp-m2-qa-021 | 1 | clean, history retained |
| codex/wp-m2-qa-026 | 1 | clean, history retained |
| codex/wp-m2-qa-032 | 1 | clean, history retained |

No remote branch is deleted or pushed. Archive ASM-Recovere stays clean main5b34b25 with only one
worktree. Main is the active engineering repository; its resources remain user-owned.

## Recovery and artifact retention

To recreate a deleted local branch, use `git branch <exact-deleted-name> <frozen-SHA>` from the
active repository and, if needed, switch the corresponding retained detached checkout back to it.
The SHAs above are still in main and the detached worktrees, not dependent on reflog retention.
Branch refs alone were removed, not production/evidence/artifact data.

QA045 final JAR remains at
`/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-045/build/libs/Aegis-System-Mod-0.0.jar`,
SHA256 edd527c734ec38419921d97a65fb2a413b9672a73bd8bddf319c2e2e3d6f2dba, rechecked before and
after cleanup. Its old branch name in independent reports is historical; current checkout is
detached at f672043. Do not treat the branch-ref cleanup as a new build or runtime event.

## Protected state

Main staged deletion: src/main/resources/META-INF/AegisSystemMod_at.cfg, preserved in index.
User sounds SHA256:
608899f0ac6bf34474245886a4b18067664cf307fc08e30ab0fc8c89ff84845c.
User mcmod.info SHA256:
a4d128a0e1976e6851864284780c37c8fda8002e78c12ad6e3aac5e49041c1ef.
Neither file/its change enters the acceptance/maintenance commit. Dirty ARCH-006 rendering spec
and BO-005 untracked BO-011 report remain in their original worktrees; no historical ledger rewrite.

## Verification

Initial inventory:32 worktrees and32 local branches (main plus31 task branches). Removed8 merged
clean refs, leaving main plus23 retained task refs; all32 worktree directories remain.
Per-target exact ref/HEAD/status/ancestor/detach/delete/post-state checks succeeded. Latest source
and QA report were verified main ancestors; no unique accepted commit was discarded.
Final refs/worktree count, retained dirty statuses, protected hashes/index, source-only tree match,
QA artifact hash, archive status and document diffcheck are rechecked at local commit.

No fresh Gradle test/build/game/server launch is needed for documentation/Git-only maintenance.
Production source is unchanged from accepted b0929e7; no new instrumentation/user measurements,
EULA consent, protocol/NBT/registry change, code repair or remote push. Only named acceptance/
task/architecture/spec/report documents are committed; completed source stays on main.

Final pre-commit checks passed:24 local branches(main+23 retained),32 worktrees,8 deleted refs
absent; every detached target still clean at its exact recorded SHA/main ancestor. Protected
resource hashes/index and two dirty historical statuses match audit; archive clean5b34b25.
QA JAR hash unchanged; git diff --check exits0 and new report no-index check emits no whitespace
diagnostics (exit1 means content differs from /dev/null). Eleven explicitly scoped documentation
paths only enter the acceptance/maintenance commit; main source remains accepted b0929e7.
