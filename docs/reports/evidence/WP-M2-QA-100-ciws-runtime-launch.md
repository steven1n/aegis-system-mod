# WP-M2-QA-100 — CIWS R3 authorized launch and runtime failure

- **Date:**2026-10-09 Asia/Singapore.
- **Status:** STARTUP/LOGGED WORLD ENTRY PASS; CIWS particle runtime FAIL. Not USER acceptance.
- **Owner:** Primary diagnostic/launch phase only; no production fix performed.
- **Authorization:** USER `要` accepts the offered clean-game launch, not server/EULA/save copying,
  automatic acceptance, resource edits or remote push.
- **Runner:** /Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-099-r3, clean detachedffc3ee6;
  committedsource/tests/resources equalindependentlyqualified a33fdd3. Main52739b0 sourceequivalent.

## Observed launch evidence

Explicit AzulJDK8.0.502 JAVA_HOME/bin, `./gradlew runClient --no-daemon`, execsession71997.
Gradle rebuilt runtime jar/extractednatives/assets; these are launchoutputs, not395test rerun.
The runner build/libs/Aegis-System-Mod-0.0.jar wasregeneratedbyrunClient, nowSHA256
ecdc150c520762d56595bad4d2585d9cef9e86b19db3cc405f3700697b4c7f5f; itisnot theearlierQA
reobfuscated1f4d6152...23d6e artifact. Thatoldhash remains historicalQAevidence, not aclaimed
currentreleasefile. Thedevjarstillmatches55fec04e...e934b. No postcrashassemble/requalification.
Logs show17:36:45 Aegis initialization complete/4Mods successfullyloaded,17:36:56 integrated
serverstart,17:36:57 protocol2/serverplayerjoin. No agent input/worldentry/rewiring/spawn commands.
Startup logs establish initialization andworldentry, not source-specificGUI/model/audio/per-check
userPASS. The client was not visually observed by an agent.

At17:37:52 clientFATAL `Ticking Particle`, Smoke age1, ITEM_TEXTURE layer. Crash lists actual
EntityBulletCIWS instances inclientWorld. Thus some liveCIWS entity/effect activity occurred, but
this doesnotprove completevolley/hit/quota/partialfailure/cleanup orfull visualcorrectness.
Gameexited255; runClient taskexit1/BUILD FAILED,16tasks5executed11up-to-date,1m30s.
Game is no longer running; no agent termination orautomaticrelaunch occurred.

## Confirmed cause: omitted original Smoke override

Exception `java.lang.RuntimeException: Invalid call to Particle.setMiscTex`:

1. `EntityFX.setParticleTextureIndex` requires `getFXLayer()==0` before updatingtextureindices.
2. Current nested `CIWSFireParticles.Smoke` returns layer2 andcalls inherited setter inonUpdate
   atline146; no matchingoverride exists. It therefore throws on its firstparticleupdate.
3. Original clean `particle/CustomParticleSmoke.kt` lines35–38 overrides SRGfunc_70536_a;
   originalJDK8bytecode offsets0–16 directlyassign field_94054_b=index%16 andfield_94055_c=index/16,
   bypassing the vanilla layer0 guard. OriginalgetFXLayer also returns2.
4. Both originalsource/ASM.jar javap andexactcandidateForge1614 EntityFX bytecode corroborate
   this missingmethod mapping. This is a reachableproduction source-transplant omission, not a
   Java25 compiler issue or assetfailure. All395 headless tests/sourceQA passed without exercising
   this layer2 setter/tick combination; that coverage gap must remainexplicit.

Suggested boundedrepair: restore that exactoverride withinalready-owned CIWSFireParticles.kt,
addactuallayer2 smoke tick/index regression inownedpresentation test, thenrepeat JDK8/source/
independentQA andseparatelyauthorizedruntime. Do not changeFXlayer, dropSmoke, catch-and-ignore
the exception orreplaceeffects to hide the omission. No repair is implemented by this QA task.

## Retained artifacts / save safety

- Crashfile inrunner: run/crash-reports/crash-2026-10-09_17.37.52-client.txt;
  SHA256 a609f7289b392d9f460ad339f8e49f0e9594b6851c20127154251240d1a938bf.
- run/logs/latest.log SHA256 5f65e6b5f42e630c4e095af87d778899f466cd95878e836c4f16e6cf7237a748.
- Runner run/saves/New World/level.dat existsafterclientinteraction;
  postexit SHA256 7ecea60c0c7d14cb145c787f159150cfd78b10aa07dbc6eddec59ef1b4186d3e.
  There wasno run/saves directory beforethislaunchinspection. No prematchedsavehash orunchanged-
  gameplay claim is made; agent didnotcopy/delete/migrate/replace/create aWorld. Game-generated
  files andthe crashsave remaininplace, notcleaned ormodifiedbydiagnostic commands.
- Runner trackedGit/source remainclean afterlaunch. MainUSERcfgstagedD/mcmod unchanged;
  no resources/index absorbed, archive read-only, noresetredeemed/push/EULA/serverlaunch.

Runtime/productgate nowFAIL onobservedSmoke tick, notPASS fromautomated395. Otherrequired
nativeitems remainuntested unlessspecificallylogged above; save/rejoin/F3T/audio/GL restoration/
multiplayer/dedicated/performance/realquota/partialcallback remainNOTRUN. Await explicit repair/
relaunch direction; usertesting worlds/crash evidence mustbe retained.
