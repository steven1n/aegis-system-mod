# Build and Runtime Status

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
