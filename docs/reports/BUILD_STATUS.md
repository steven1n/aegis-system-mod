# Build and Runtime Status

## M1 QA resume after lifecycle repair — AUTOMATED PASS, RUNTIME BLOCKED

- **Date:** 2026-08-30
- **Integrated repair:** `d8613e0`; board/QA base `141c17a`
- **QA branch:** `codex/wp-m1-qa-resume` (clean)
- **Environment:** Azul OpenJDK 8 `1.8.0_502`, Gradle 7.6.6, ForgeGradle 1.2,
  Minecraft/Forge 1.7.10-10.13.4.1614, Kotlin 1.7.0
- **Automated result:** `clean test assemble` passed; 173 tests, 0 failures/errors/skips
- **Artifacts:**
  - dev JAR — `d0f9327a1c4d7a7ad9ad7fbf69979c589c34fc5aaa4c23e3fa0dc4d3fafe227d`
  - sources JAR — `d29a0242753c653929a0e7962617818df68fa2539805f479579db2529c10dff3`
  - reobfuscated Mod JAR — `36c3ba38cbe79d4d5ea6a141b5a8921911157f9c08add6e73782193a66b7753a`
- **Runtime actually executed:** Forge loaded four Mods; protocol version 2 client/server handshake
  completed; copied `New World` loaded; the short basic session showed no `TileUYK43` NPE and shut
  down through the client shutdown path.
- **Not executed/accepted:** ordinary GUI `None -> SPY1 -> CD -> None`; powered SPY-1D save/rejoin;
  complete UYK43/UYK44 low-light/cardinal/connection matrix; resource reload repetition; independent
  OPS-28 and SPS-49 ON/OFF/smooth-motion checks.
- **Blocker:** the existing QA task ended without a visible report or evidence commit because its
  available execution/response quota was insufficient. M1 remains BLOCKED; the automated pass alone
  is not runtime acceptance.

## Latest M1 QA attempt — BLOCKED

- **Date:** 2026-08-30
- **Implementation commit:** `fd7851b`
- **Board/QA base:** `04ce6e4`
- **Environment:** macOS x86_64, Azul OpenJDK 8 (`1.8.0_502`), Gradle 7.6.6,
  ForgeGradle 1.2, Minecraft/Forge 1.7.10-10.13.4.1614, Kotlin 1.7.0
- **Automated command:** `./gradlew clean test assemble --no-daemon`
- **Automated result:** exit 0; 20 tasks; 169/169 tests passed; assemble succeeded
- **Artifacts:**
  - `Aegis-System-Mod-0.0-dev.jar` — SHA-256
    `511515e98cb3e9bd9e8d0affadf189e135595368e0db59eae962588de1ebad8f`
  - sources JAR — SHA-256
    `15db2947bf1dca4bc8775f5c9247e626d15bbf2b5611588b5e669a8cbe3c20fe`
  - reobfuscated Mod JAR — SHA-256
    `de02cefe0ba7a3f5b45a4b5c7636bcda7fc760ed1941c90569e57ac88f71c1fa`

### Runtime scope actually exercised

- Forge loaded four Mods, CoreMod transformations completed, `New World` loaded, and the integrated
  client/server protocol handshake succeeded.
- Existing UYK43 `None` and `CD`, and UYK44 initialized screen emission were observed at night;
  geometry stayed present and handheld/hotbar UYK items retained their original 2D icons.
- F3+T resource reload rebuilt the block/item atlases and restarted the sound engine. No new MQO,
  missing texture/model, OpenGL, display-list, stale-geometry, or light/color-leak failure appeared.
- OPS-28 logged ON/OFF transitions and consecutive screenshots showed smooth angular motion.
- UYK43 GUI mode change `None -> SPY1` reproducibly crashed the integrated server before the SPY-1D
  off/on and Packet 71 rejoin matrix could be accepted. SPS-49 was not independently completed.
- A second client run was saved/paused before the window closed; the remaining headless Gradle client
  process was interrupted, so that `runClient` terminal ended with exit 130. This is not recorded as a
  successful runtime command.

Detailed evidence is in `docs/reports/evidence/WP-M1-QA-003.md`. The blocking defect is `KI-007`.

## Last accepted baseline

- **Date:** 2026-08-30
- **Commit:** `aeb28bc`
- **Environment:** macOS x86_64, Azul OpenJDK 8 (`1.8.0_502`), Gradle 7.6.6,
  ForgeGradle 1.2, Minecraft/Forge 1.7.10-10.13.4.1614, Kotlin 1.7.0
- **Automated result:** 163/163 tests passed; reobf, shadow, and assemble succeeded
- **Artifact:** `build/libs/Aegis-System-Mod-0.0.jar` (approximately 4.9 MiB)

## Accepted command

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
./gradlew clean test assemble --no-daemon
```

## Runtime result

- Forge client loaded four Mods and initialized AegisSystemMod/CoreMod.
- Existing `New World` loaded; integrated client/server protocol handshake completed.
- Migrated device models and textures loaded without new MQO, display-list, texture, or OpenGL errors.
- OPS-28/SPS-49 interpolation logic is covered by wrap/normalization unit tests.
- Original handheld, inventory, and dropped item texture icons remain the intended behavior.

## Expected development-environment noise

- Forge ASM5 logs failures while scanning Kotlin multi-release `module-info.class` entries. Forge
  ignores those entries and continues; this is not a Mod class-load failure.
- Forge's legacy version-check endpoint may return content its old Gson parser rejects.
- OpenAL initialization may emit a macOS audio-device warning while the game still starts.

Treat these as known noise only when the client continues to `Forge Mod Loader has successfully
loaded 4 mods` and Aegis initialization completes. Any new exception, model/resource error, failed
handshake, or test failure must be diagnosed.

## QA update protocol

After a package changes production code or assets, QA updates this file with commit, environment,
commands, exit status, test count, runtime scope actually exercised, and deviations. Do not claim a
runtime behavior was verified solely because unit tests passed.
