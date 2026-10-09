# WP-M2-QA-103 — Authorized repaired CIWS client launch

Date: 2026-10-09 Asia/Singapore. Owner: primary runtime handoff; no native visual observation.
USER `好` accepted the offered original Smoke repair, regression, independent repeat and relaunch.

## Qualified source and runner

ENG101 source `c61baca63aac805cbc1c4f6e93a375423292e9c5`; independent QA102 report
`f1bc91c42d94aed87238fa093258a850ed704af9`. Source merge `0bb2638` and report cherry-pick
`cd5bf2c` locally integrated main; primary directly reviewed the four-line original override,
RED XML, independent full XML (82 suites/397 tests, zero skips/failures/errors) and artifact hashes.
No remote push. Headless tests exercise the actual Smoke setter/tick but do not render GL.

Retained runtime directory: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-099-r3`.
Its role explicitly changed from historical QA099-R3 runner `ffc3ee6` to QA103 runtime runner,
clean detached `cd5bf2cc50f229aa84d0b9e8e915a8893f1b6ed4`; source/tests/resources equal `c61baca`.
Original `ffc3ee6` commit retained by local `codex/evidence-qa099-r3`; old report remains historical.
Fresh QA102 worktree and independent verification artifacts were not reused or overwritten.

## Crash and save preservation

Before source checkout and launch, New World `level.dat` SHA256 remained
`7ecea60c0c7d14cb145c787f159150cfd78b10aa07dbc6eddec59ef1b4186d3e`.
Source checkout did not change it. No agent copied/deleted/migrated/rewrote a save or operated
world-entry, wiring or spawn UI. Only prior logs were copied to ignored `run/qa100-retained-evidence`.
Retained original latest-log SHA256 `5f65e6b5f42e630c4e095af87d778899f466cd95878e836c4f16e6cf7237a748`;
original crash and its retained copy SHA256
`a609f7289b392d9f460ad339f8e49f0e9594b6851c20127154251240d1a938bf` remain unchanged.
After runtime world entry/save logs, level.dat snapshot was
`ed25c9b5a865fea94d4f6db16a57f07fb40447c42049b0634462256d22ee4ea3`.
This is game-generated save activity, not a claim that save bytes remain unchanged while playing.

## Actual launch evidence

Explicit Azul JDK8.0.502 `JAVA_HOME`/bin, `./gradlew runClient --no-daemon`, session **11508**.
Log 18:06:50: AegisSystemMod initialization complete, 4 Mods successfully loaded.
Log 18:06:53 integrated server, 18:06:54 existing New World dimensions/protocol2/player join,
18:06:55 and 18:07:03 game saving/pausing. These are log observations, not agent visual checks
or proof of who performed specific UI actions. No new dedicated server/EULA operation.
At this handoff the session is running; no final exit/task total is claimed.

runClient rebuilt its local runtime JAR SHA256
`f5b0cca7d74ca169927a19cbf3dcaa9b3885a950fcbedd78d129e18cf0559e54`;
it is not QA102's independent reobfuscated artifact. No new 397-test repeat is claimed by launch.
Startup retains development binary-patch/signature diagnostics, Kotlin multi-release module-info
scanner errors and Forge version-check JSON failure also present in the retained QA100 log;
OpenAL AudioUnit initialization warnings occurred despite sound-engine-start logs. Therefore this
is not zero-warning or audible-audio acceptance. No new Smoke crash was logged at this snapshot,
but without actual firing/effect observation this does not close KI-021.

## Remaining acceptance

USER should replay CIWS actual firing/Smoke, sustained fire and ammo behavior, impact/cleanup,
F3+T then firing, save/rejoin and original presentation/audio. Native GL/effect appearance, real
ticket/quota/partial-failure, Netty/S35/Anvil internal timing, multiplayer/dedicated/performance
remain NOT RUN unless separately observed. Accepted catalog remains 34/50; CIWS 35/50 is pending.
Protected main cfg staged deletion/mcmod bytes unchanged; sound bytes remain separate approved
`5fa91c6`. Archive read-only; reset permission remains false and no reset was consumed.
