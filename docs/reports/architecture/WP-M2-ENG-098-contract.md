# WP-M2-ENG-098 — Frozen local CIWS implementation contract

- **ID:** WP-M2-ENG-098
- **Status:** READY after USER accepts ADR-017 on2026-10-09; no implementation writer dispatched yet.
- **OWNER ROLE:** One primary-owned Implementation author; a fresh isolated worktree before source writes.
- **Model / effort:** If delegated, requested gpt-6-sol/high; not an assertion of primary runtime identity.
- **SUBSYSTEM:** One complete NORMAL local Single CIWS vertical slice.
- **Dependencies:** Accepted ADR017, ARCH096/097-A/B evidence; sound-only resource5fa91c6 already integrated.
- **Parallel group:** none; shared lifecycle/registry/network/GUI have exactly one source writer.
- **Authority:** USER “我接受adr017”; not a blanket weapon scope, native acceptance, reset, push or game authorization.

## OBJECTIVE

Transplant the source-confirmed control/ammo/autonomous aim/three-round projectile/impact/cleanup/
world-model/particle/audio path into one complete local candidate:
seated UYQ21 ADS-only Missile→ADS→C&D→downstream WCS→UYK44 CIWS→CIWS.
Do not publish a placeable display shell before its business/effects/resource closure.

## READ FIRST

Root/local network/gui/radar/modelLoader AGENTS, ARCHITECTURE, current task/build/issue ledgers,
networking/forge-lifecycle/gui/radar/rendering specifications, Accepted ADR002/003/007/010–017.
Read the exact clean original sources and matching reading_material:
CIWS Block/Tile/model/renderer/bullet/model/render/damage; weapon/base/EntityWeaponBase;
TileAutoWeapon; roateModelBase/RotateModelTile2; EntityRadar.autoWeaponRadar/Internal and risk/
intercept helpers; WCS/TileUYK44CIWS/Power GUI; original64/67/70/75/3/69/71 messages;
CustomParticle dispatcher, CustomParticleBase, WhiteExplode, Smoke, DarkSmoke, AuraFX and
FireParticleIIconManager. Failed bullet methods use exact original ASM.jar and mechanically
normalized Java evidence, not incomplete clean Kotlin or the known-bad CFR branch.

### Immutable evidence snapshot

The approved scope below is the exact ARCH097 proposal at Git695d2f7, not a mutable later report:

- ARCH097 primary SHA256 6c806326b8678ed3f11d2da9bcc1839fc2201a3c37eba626fee59f00d87ba815.
- ARCH097-A SHA256 f936f5210e5536ef1a6f288541e44a15fd6b6967f74271a8db9fc79888d9f70e.
- ARCH097-B SHA256 bb6cf2133bb748c7e0a40d6a73900cdb3c9315fdfcedd62f3f53a97a25c36809.
- ASM.jar66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8;
  originalbullet d36f5c00407076103ccdd61c65e63b7073da33e2ee21960786d68d8ea961ffb4.
- Retained NormalizeBullet.java af88def32f82fddfed753cabff1cfa00a7e86b43f5d77b3fa9c6c3b8dbff90b0;
  occurrences.tsv a54e3e6e3a16a5fc3596523a2fe2f0d07b1f253208335d0ea7d4bda7a4e29de4.
- Generated Java/class scratch may disappear; regenerate using retained helper and A commands.
  The original 64sites/15methods are structural evidence, not native equivalence/source compilation.

Prior proposal-status notes in695d2f7 remain historical; Accepted ADR017 and this contract supersede
that USER gate, without rewriting old evidence or falsely promoting old tests.

## SCOPE / exact file ownership

One author owns these 32 production Kotlin paths, only methods necessary for the admitted slice.
No directory-wide wildcard authorization:

- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/BlockCIWSBlock1B.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/TileCIWSBlock1B.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSAutoWeaponTile.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSRotationState.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSTargeting.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSClientState.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSChunkTickets.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSSweepAdmission.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSBlock1BModel.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSBlock1BRenderer.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/bulletCIWS/EntityBulletCIWS.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/bulletCIWS/DamageSourceBulletCIWS.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/bulletCIWS/RenderBulletCIWS.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/bulletCIWS/BulletCIWSModel.kt
- src/main/kotlin/mil/usn/asm/weapon/ciwsBlock1B/client/CIWSFireParticles.kt
- src/main/kotlin/mil/usn/asm/machineI/uyk44/TileUYK44CIWS.kt
- src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_WCS.kt
- src/main/kotlin/mil/usn/asm/machineI/uyk43/NormalPowerGraph.kt
- src/main/kotlin/mil/usn/asm/network/tileSync/AngPitchYawMessage.kt
- src/main/kotlin/mil/usn/asm/network/tileSync/PowerMessage.kt
- src/main/kotlin/mil/usn/asm/network/tileSync/GunMessage.kt
- src/main/kotlin/mil/usn/asm/network/tileSync/RotateONOFFMessage.kt
- src/main/kotlin/mil/usn/asm/network/tileSync/SyncAutoWeaponMessage.kt
- src/main/kotlin/mil/usn/asm/network/other/PositionSoundMessage.kt
- src/main/kotlin/mil/usn/asm/network/PacketHandlerASM.kt
- src/main/kotlin/mil/usn/asm/gui/UYQ21PowerGui.kt
- src/main/kotlin/mil/usn/asm/registry/RegistryBlock.kt
- src/main/kotlin/mil/usn/asm/registry/RegistryEntity.kt
- src/main/kotlin/mil/usn/asm/proxy/ASMProxy.kt
- src/main/kotlin/mil/usn/asm/proxy/ASMClientProxy.kt
- src/main/kotlin/mil/usn/asm/AegisSystemMod.kt
- src/main/kotlin/mil/usn/asm/TickEventManager.kt

Exactly 12 test paths are permitted:

- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSCatalogTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSAmmoTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSRotationTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSTargetingTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSVolleyTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSBulletTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSChunkTicketsTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSSyncTest.kt
- src/test/kotlin/mil/usn/asm/weapon/ciwsBlock1B/CIWSPresentationTest.kt
- src/test/kotlin/mil/usn/asm/network/CIWSMessageTest.kt
- src/test/kotlin/mil/usn/asm/gui/CIWSPowerGuiTest.kt
- src/test/kotlin/mil/usn/asm/machineI/uyk43/NormalPowerGraphTest.kt

Author alone owns docs/reports/engineering/WP-M2-ENG-098-ciws-complete-runtime.md.
Primary alone owns shared boards, ADRs and integration. No resource files belong to ENG098.
Additional files/public API/phase/protocol/dependency or new uncertainties require primary architecture
review before edits; changes beyond Accepted ADR017 need USER decision. Do not silently revise this
immutable contract; create a reviewed revision with hash and exact changes if one is necessary.

## DO NOT CHANGE

Do not edit shared EntityRadar/TileAutoWeapon/RotateModelTileBase, existing USC/OPS28/SPS49 algorithms,
common Cable codecs, ServerPacketSecurity, other weapons, accepted Bullet_CIWS Item, or assets.
Preserve main staged cfg deletion and dirty mcmod.info; sound JSON5fa91c6 is already authorized
baseline, not a file to rewrite or absorb from any other dirty tree. Archive/decompile_clean is read-only.
No settings re-enable/reset consumption, old worktree/branch cleanup, push, game/server launch,
EULA or save copying/migration/deletion/autowiring. New game approval is separate.

## ACCEPTANCE CRITERIA

1. Actual installed reciprocal Gray/White CD/WCS/typedbridge/platform graph; exactCIWS Power
   whitelist, unchanged ADS-ownWCS/seat/window/World/captured-object/edit/range/rates and128-target
   guard. CD with WCS stays Single under ADR016; no wireless weapon targets.
2. Originalammo50/Item,1550cap/ceil partial,0/2/3 conditions; no client inventory authority.
   Originalloaded-entity selection/risk/intercept55/27,pitch−25..85/yaw±150,refresh5; no new hostile-
   only, aim-ready or Cable-continuity firing gate. Neutral/friendly original eligibility remains.
3. Device-local exact AutoWeapon/RotateModelTile2/radar method transplants, not generic rewrites.
   Original six NBT keys/missing-key quirks/fresh5.75/OFF-can-enable-rotation/AND-sync/yaw-load
   verified via bytecode; no migration/schema marker, current shared algorithms unchanged.
4. Normal sequence spawn→firstUpdate3,spawn→firstUpdate2,spawn→firstUpdate1,−3/Gun67.
   firstUpdate factor is num/3, producing55/36.6667/18.3333, not num-times speed.
   Original asymmetric yaw−.015/pitch−.0015, swept nearest collision/random damage/.25smoking
   impact, no-expiry explosion; damage/spawn/ammo/world effects server-only.
5. Accepted identity asm:CIWS_Block1B/TileCIWSBlock1B/BulletCIWS mod-local1; Seat4 unchanged,
   original tracking30M/frequency1/velocitytrue with actual Forge clamp distinguished.
6. Ticket admission after muzzle positioning, one ticket/bullet≤25pairs, World128tickets/512pairs,
   server256/1024, actual Forge quotas respected. Preflight ray/sweep/inherited water/impact/density
   candidate boxes; explicit bounded load only admittedcoords; no movement before complete admission.
   Replacement retains current/intersection, unforces old-only before new-only forcing/load.
   Cap/failedrequest/load/world change retires safely; no free ticketless fallback or stale refs.
   Bounds apply CIWS-owned queries; arbitrary post-event Explosion additions/callbacks remain
   documented external boundaries, not a promised global no-load guarantee.
7. Reserve all3 before firing effects; forcing/IO/generation are not rollbackable. Partial unexpected
   spawn/update failures charge acceptedspawns, stop remaining, restore motion in finally, sync actual
   rounds/one visual, clean reservations; ordinary original interleaving preserved.
8. Normalactive-World releaseonce. WorldUnload LOWEST after Forge HIGHEST local-only cleanup,
   no Forge unforce/release against clearedmaps; serverStopped local-only. Ordered restore callback
   excludes only exactowned CIWS ENTITY tickets and locally kills before nextupdate, no Forge APIs
   before map insertion/new ticket/new NBT/shooter inference. Forge's initial restorechunkIO remains.
9. CIWS-only initial/late S35 six existingkey snapshot plus guarded clientthread/exactinstalledTile/
   World/clock/reset; postchange64CLIENTextension preservesUSC,67/75/70CLIENTonly(noSERVER70),
   69/71bytes/security unchanged,96finite CIWSrecord only. Unknown is not OFF; no nonce/freshness.
10. Packet3 originalwire aegissystemmod:ciws_start/launch/stop only→fixedasm clientresource mapping,
    originalgzip ints/modifiedUTF,1024compressed/256inflated/64encodedUTF cap, strict lengths/side/
    loadedWorld/thread and500-blockserveraudience. Allpacket ACTSfixtures retain originalframing,
    but CIWS NORMAL application rejectsACTS; no C2S fakefire.
11. Realplatform/projectile models, originalpivot1.5958/yaw/pitch/gunAng36/no duplicatewholemetadata
    rotation; flatoriginalitem icon. Correct1×4+20×5 particle emission and requiredfire0..3iconowner,
    existingRegisterIconsEvent/F3T cleanup; GL exception cleanup/common-side isolation.
    Soundonlycommit5fa91c6/13checkedassets baseline unchanged; no fabricated audio/runtimePASS.
12. Exact originalclass.method→studieddoc→transplantedmethod/glue mapping for every behavior,
    source review independent of testgreenness. Retain375baseline tests but never label themCIWSQA.
    Candidate remains blocked if full coupling/model/audio/actual business is missing.

## VERIFY

JDK8 only:
```sh
export JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
java -version
./gradlew test --no-daemon --tests 'mil.usn.asm.weapon.ciwsBlock1B.*' --tests 'mil.usn.asm.network.CIWSMessageTest' --tests 'mil.usn.asm.gui.CIWSPowerGuiTest' --tests 'mil.usn.asm.machineI.uyk43.NormalPowerGraphTest'
# Record focused XML before the clean command.
./gradlew clean test assemble --no-daemon
git diff --check
git diff --name-only
```

Record actual commands/exits/taskcounts/XML suites/tests/failures/errors/skips and bothJAR hashes,
reobf/common-side/SRG/codec fixtures/provenance/scope/asset bytecmp and unchangedsource guards.
Constructor/Netty/Anvil/S35/ticket/save/rejoin/GUI/effects/GL/F3T/multiplayer/dedicated/performance
are separate native checks; NOT RUN until authorized and actually observed.
No generation/native equality claim from structural normalization or headless seams.

## REPORT / handoff

Return summary, exactsourceSHA/worktree, changedfiles, originalmethods/docs/glue map, percriterion
PASS/FAIL/NOTRUN, focused/full exits/XML/JARhashes and native limitations. Commit only ownedfiles;
candidate freeze and mainintegration belong to primary. One complete candidate then separate QA099
frozen-source worktree/report-only diagnosis, not authorself-check recast as independentQA.
Current accepted34/50logical/36stacks/19TESR does not advance on ADR/contract acceptance.
