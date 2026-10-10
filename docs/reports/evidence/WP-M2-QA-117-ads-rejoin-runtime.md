# WP-M2-QA-117 — Authorized KI022 client launch

Date: 2026-10-10 Asia/Singapore. Primary runtime handoff, no agent visual/UI operation.
USER「要」accepts the offer to launch the fixed client for manual ADS/UYQ21 rejoin acceptance.

## USER result — FAIL, original UYQ21 UI symptom persists

USER confirms「是和以前一样，UYQ21无法进入UI」after finalrun prompt clarification. This
qualifies the manual UYQ21 outcome as FAILED; do not reinterpret it as intentional disconnect/None.
The earlier uncertainty below is the pre-feedback snapshot. Exact native packet/graph failure
mechanism remains unobserved, but successful startup/exit and424green cannot override this failure.
ARCH118 diagnoses real saved state/lifecycle next, without another automatic launch/save operation.

## Final session follow-up — exited normally, repeated prompt observed

Session84348 completed **exit0**, BUILD SUCCESSFUL2m10s,16tasks5executed11up-to-date.
The running statements below describe the earlier launch snapshot, not the final state.
Latestlog records sameNewWorld entries09:26:24,09:27:12/13 and09:27:37; client stop09:27:43.
Client connection prompt `Please Connect UYK43 C&D and ADS or WCS by Cable!!` appears at
09:27:14/15/33/34 and09:27:38/41. Repeated prompt after reentry is relevant negative runtime
evidence, but without UI/wiring/mode observation or USER feedback it cannot identify the same
device/operation or distinguish an intentional disconnect/None test. **Not native KI022 PASS.**
Do not automatically relaunch after the session closes or change wiring to hide the prompt.

Final latestlog SHA256 `4b92e102cc3a88576c79c25711921fa39afe045d6ce0cca3935f9b17b6e86e4b`;
game-saved level.dat `0a191ac439941f9109855bfc4ebbe94fd870249fd2519ff22111ef102d57bd6e`.
Options remain `34aa2804...4181e7`. The save change follows normal runtime saving; no agent
save edit/copy/rewire or UI action. USER manual classification/acceptance remains pending.

## Source and runner

Retained `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-099-r3` was clean detached
`cd5bf2c` (previous QA103); it already held the affected `New World`. No game process was running.
Non-destructive source fast-forward to `8ad64d0` preserved ignored saves/config/options. Source/tests
equal frozen ENG115 `d53be61`; independent QA116 43/424 evidence remains separate, not rerun here.
This runner now serves QA117. Historical QA103/QA099 commits, reports, crash and clean QA116 tree
remain retained; no branch deletion, world copy/migration or old artifact cleanup.

## Preservation checks

Before AND after source FF, before launch:

- `run/saves/New World/level.dat`: `9c1e2139c153f1d74b4a3c620ba1dac6e0b0c97ba2043cbb6885d13688e6ced9`.
- `run/options.txt`: `34aa28046f4a6e641000a823da30c25f6a4780442d34ed08a89c27c2254181e7`.
- Previous QA103 latest log copied only to ignored `run/qa117-retained-evidence.60c3uV/qa103-latest.log`:
  `c4ceef3da58b708c5aeb50d97738ca1186f66829537d48a37ce8cb4940cce12b`.

No agent changed save contents, wiring, config/options, EULA or World-entry UI. Ordinary game/user
save activity after launch is permitted and may change save/options bytes; equality above is a
source-upgrade check, not a promise of immutable saves while playing. Existing crash report is
still `crash-2026-10-09_17.37.52-client.txt`; no new crash file at the launch snapshot.

## Observed launch snapshot

Explicit Azul JDK8 `1.8.0_502`, JAVA_HOME/bin first, `./gradlew runClient --no-daemon`,
session **84348**, currently running. No final exit/status/task count is claimed.

`run/logs/latest.log` records:

- 09:26:15 AegisSystemMod initialization complete; Forge successfully loaded 4 mods.
- 09:26:24 existing New World dimensions load, protocol2 on client/server, player login/join.

These are log observations; neither agent visual confirmation nor attribution of who clicked which
UI action. No agent entered the World, moved/rewired/spawned devices or measured the GUI/ADS.
No new FATAL/reported-exception match at this snapshot. Known development binary/signature,
Kotlin multi-release scanning, Forge version-check JSON and audio warning noise is not a zero-error
claim. New critical runtime failures must be evaluated separately.

Runtime rebuilt `build/libs/Aegis-System-Mod-0.0.jar` SHA256
`7d921cd3c1d168aa1b8916e61b4f03f14e9f056ae2196ebe76765ca9eadcdadc`.
It is a runClient artifact, not QA116's reobfuscated `63085be6...bcf673d`; no artifact identity or
additional424-test result is inferred from launching.

## Manual acceptance pending

After initial synchronization (normally the40-server-tick cooldown, about2 seconds at20TPS), check
ADS display, first mount/second own UYQ21 click opens GUI without breaking/replacing the block,
downstream Power, then return to menu/rejoin. Later fully exit/relaunch and repeat in the same save.
None/disconnect/reconnect, distant terminal and another-save control remain additional checks.
Agent logs alone do not prove any of these or actual S35/Packet96/99 causality, Anvil restoration,
multiplayer/dedicated startup or performance. KI022 remains PENDING NATIVE/USER acceptance.

Main protected cfg staged deletion and mcmod hash preserved; sounds bytes unchanged. Archive
read-only. No game-stop command, remote push, reset use, EULA or save operation performed by agent.
