# WP-P3-ENG-131 — Independent local project environment delivery

2026-10-11 Asia/Singapore. Primary authored and self-verified setup; not independent QA.
USER「在idea的项目文件夹中立项 把项目仓库环境配置好」authorizes this ADR022 bounded setup.

## Summary and changes

New standalone `/Users/akiyama/IdeaProjects/Naval-Systems-Renewal`, local Git main, no remote.
Initial source/config `daf41690252d77b159e9cbef8d4424d032d01e6f`; verified report/sharedIDE profiles
commit `c70d9b8`. Later report/IDE XML changes do not alter the qualified source/build configuration.
Neutral temporary modid naval_renewal_dev, root dev.navalrenewal.bootstrap; Pelagos not adopted.
Wrapper/MDK provenance+license, fixed build, basic JavaFML entry, Kotlin compiler/stdlib/test setup,
project-local ignored temurin-21 IDEA SDK settings, four shared Gradle run configurations and docs.
No equipment registration, original code/model transplant or source behavior mapping claimed.

Official MDK ad911709f06d3bdd5b1a500023a9156999216351 provides environment pattern and unchanged
wrapper/license. Platform glue only: JavaFML marker class, Kotlin JDK21 compiler, bounded provisional
metadata, stdlib Jar-in-Jar plus pre1.21.9 additional runtime classpath; exact sources in new provenance.

## Verification and acceptance

Temurin21.0.11 / MC1.21.1 / NeoForge21.1.256 / MDG2.0.148 / Gradle9.2.1 / projectKotlin2.3.20.
Explicit JAVA_HOME/PATH: new `./gradlew clean test build --no-daemon` exit0,4m34s,10tasks9/1;
one XML suite3tests/no skipped/failures/errors. Kotlin test compile and Java compile executed;
production Kotlin NO-SOURCE. Both generated class types major65. --version/tasks --all completed
exit0; client/server/data tasks available but not invoked. All4 shared run XML + localIDE XML pass
xmllint. Generated metadata/exact targets/Jar-in-Jar inspected; Gitdiffcheck and source equality pass.

Release JAR SHA256 `b04e027616e99929f4a9d99e55e1df26aaa96868e3ebdfb5b2d1a972e5a68259`.
Build log SHA256 `6b2eb19beeb24768f830cd0167331acd3b8d37bb84c49d645e5d1366f971c546`, retained
ignored new-project runs/setup-evidence; full XML/hash/sourceJAR/task details in its BUILD_STATUS.
Acceptance: bounded environment setup PASS, author checks only. New repo clean/local/no remote.

## Protection and pending decisions

Old source/build/resources/archive/worktrees unchanged; only this active repo's primary handoff
docs changed. User cfg staged deletion/mcmod hash a4d128a0...41c1ef and sounds hash608899f0...48c45c
preserved. No global JDK/SDK edits, EULA, saves, game/server launch, remote creation/push or resets.
Native FML/Kotlin/client/server, IDEA GUI import, multi-mod library compatibility, source restoration
and independent QA NOT RUN. No zero-warning/feature parity/old-save import conclusion.
Formal brand/ADR021/ARCH123 exact migration contracts remain blocked USER; setup is not a blanket
architecture approval. Open new README in IDEA as Gradle; existing temurin-21 SDK is configured locally.
