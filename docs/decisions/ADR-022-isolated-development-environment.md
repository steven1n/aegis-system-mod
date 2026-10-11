# ADR-022 — Isolated renewal development environment only

- Status: Accepted for limited environment setup, not brand selection or business migration.
- Date: 2026-10-11 Asia/Singapore.
- Authority: USER「在idea的项目文件夹中立项 把项目仓库环境配置好」。
- Package: WP-P3-ENG-131; primary environment setup and self-verification.

The request authorizes a new local project/repository in IdeaProjects with build/IDE configuration.
Create `/Users/akiyama/IdeaProjects/Naval-Systems-Renewal`, keeping both old repositories unchanged
except primary-owned planning/handoff documents in Aegis-System-Mod. Do not move/rename them.
Use neutral temporary identity `naval_renewal_dev`, root `dev.navalrenewal.bootstrap`, explicitly
not a release brand. Pelagos/ADR021 identity and ARCH123 business mappings remain unapproved.

Target Minecraft1.21.1 / NeoForge21.1.256 / ModDevGradle2.0.148 / Gradle9.2.1 / Kotlin2.3.20 /
Java21, derived from the pinned official MDK and documented Kotlin compatibility. Legacy remains
JDK8. Use existing local Temurin21; no global JAVA_HOME, Gradle or IDEA SDK-table changes.
Bootstrap is only a JavaFML development entry with Kotlin compiler/stdlib packaging and build tests.
It registers no equipment, GUI, packet, entity, persisted data or domain lifecycle services.
Native Kotlin/FML runtime integration is NOT RUN until a separate authorized runtime handoff.

Use the official MDK's wrapper and template license, pin source commit and wrapper checksum.
Create local Git main and explicit initial commit; no remote repository/remote config/push or project
publication. Project-local ignored IDEA/JDK settings may target the existing temurin-21 SDK.
Configure isolated future client/server run directories, but do not launch, accept EULA or use saves.
No business/asset transplant, registration/NBT migration, resource-case exception or legacy-wire change.

Verification: JDK21 wrapper version, clean test build, task/run configuration availability, class
bytecode target, generated metadata and JAR contents, clean Git, legacy/archive and protected hashes.
Report actual results/remaining limits. QA performed by the author is not independent acceptance.
Final brand, full ADR021, Kotlin-specific lifecycle adapters and equipment migration require separate
decisions/contracts. This narrow environment authorization supersedes only the earlier no-new-repo
planning limitation; it does not accept the rest of ADR021 by implication.
