# WP-M2-QA-085 — Powered-SPY clean client handoff

- **Date:**2026-10-08, user/client Asia/Singapore context; logtimes retained verbatim as hosttimes.
- **Authority:** USER `要` authorizes offeredgame launch, not sourcechange/push/worldrewiring.
- **Status:** COMPLETE — USER `通过`2026-10-08 overall; commandEXIT0/save/normalshutdown logged.
- **Owner:** primary runtimeQA, no independent nativeGUI/visual check claimed.

## Preflight / source and world preservation

Clean retained `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-054` moved fromdetached
0ef09f94a77d0b20a93ba6a16b932c61c5886339 to detached7f7c3de3144bf6b1909f9000fd765a36ee945e8b.
Trackedsource equals verified52f31b1cfa74f2928c4300a2724f652e97273b29 (gitdiffexit0), runnerclean.
Processinventory found no existing GradleStart/launchwrapper/runClient beforelaunch (rgexit1 means
no matches). OriginalNewWorld/config/logs retainedinplace; no copy/delete/replace/migration/rewire.

NewWorld level.dat SHA256 before AND immediately aftercheckout:
0374d06a7197515988bd896a626c7af2bca46608113635d828639ec16257c29c.
This proves same-content checkout preserved that savefile, not absence of later normal game saves.
Usercontrols worldentry/interactions/save/exit; primary didnot operate gameUI.

Exact Azul/ZuluJDK8 1.8.0_502-b07 at
/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home; JAVA_HOME andbin-firstPATH.
Mainprotectedcfg stageddeletion/sounds/mcmod remain untouched. No archive/resourcecode changes.
IndependentQA084-R1 JAR hash reconfirmedunchanged:
e26468f737f72b75cd6a8e0a935f595d3135a4e4560787118cd09dd3e5afe42f.
Independent67/319 is inherited, notrerun by launch. InitialQA orderFAIL history remainsretained.

## Observed startup / active command

`./gradlew runClient --no-daemon` exactJDK8, session29595, stillRUNNING at thishandoff.
Currentlog shows Java1.8.0_502/Forge1.7.10; host09:42:00 Aegis initializationcomplete and
successful4-Mod loading/final512×256Block and1024×512Item atlases. Integratedserver starts
existingNewWorld host09:42:03; protocol2/client-server connection andplayerworldjoin09:42:04.
This is realstartup/worldentry evidence, not C&D/GUI/Power/loadedgraph/rotation/GL/native PASS.

Logs contain old Kotlin multi-release module-info.class scanner errors, Forgeversion JSON parse
noise and originalsound namespace warnings, but continue to successfulMod/worldstartup. No new
candidate-specific fatal/handshake/model/texture/GL/Tile failure established in this inspected scope.
No zero-error-log or zero-warning assertion. Later unseen events require separate diagnosis.

Repeated `Please Connect UYK43 C&D and ADS or WCS by Cable!!` chat at09:42:06 andlater is
observed routeguard text, not independently proved source/communication failure. Usermustverify
installedmodes/Gray orBlack terminalwiring; source doesnot automatically migrate/rewrite oldCable.
No agentworld edits performed to silence it.

RunClient regenerates runnerdevelopmentJAR; its bytes are not the independentQA release identity.
No finalrunnerreleaseSHA/user-tested-packagedhash/commandcompletion/extra testPASS while active.
Post-usernormalexit assembly, ifperformed, is recorded separately as packaging-only verification.

## Pending user matrix

1. Use UYK43 C&D connectedviaGray/Black to UYK43 SPY1 terminal and realSPY arrays. For nearby71
   qualification, keepplayerwithin8blocks of theSPY controlterminal whileopeningC&D; CD GUI also
   retains its own interactionrange. No fresh/servercomplete/generation guarantee advertised.
2. With no usablepowerreply or unavailablegraph, CD showsUnknown, not falseOFF/confirmedempty.
   ActualPowerOFF applied→ConnectedSPY{} frompowergate; ON→loadedfacingBitSet, duplicatescollapse.
   Use existingUYQ seated ADS→C&D Power controls for realON/OFF; no newdirectPowerbutton.
3. Close/reopen, break/reconnectCable, switchterminalNone/backSPY, replacea terminal/array and
   unload/reloadpeer; no staleoldTile display. Far/noauthorizedreply mayremainUnknown; one
   out-of-rangeidentity evaluation doesnotretryjustbymovingcloser, reopen fornewread evaluation.
4. Text/age/wrapping fitinsidechild, originalradarwarning coexistence/selector/SPY-mode unchanged;
   save/rejoin/F3T, originalflatitemicons and OPS28/SPS49 smoothstart/stop/multiSPY orientation.

Nativewindow/input/GL/visualtextfit/real69-71 timing/worldsave/Anvil/S35/actualCablegraph,
multiplayer/dedicated/performance remain NOTRUN byagents unless observed separately. Userresult
will be attributedoverall orper-check exactlyasprovided, not inferredfromstartup orprior319tests.
ENG083/QA084/QA085 stayQA/PENDING USER;33/50logical/35stacks/18TESRs unchanged.
No gamekill/EULA/remote push/newfeature or nextbusiness scope from thislaunch request.

## Subsequent normal exit (before user acceptance result)

Primarypoll ofsession29595 returnedexit0/BUILD SUCCESSFUL;16tasks4executed12up-to-date,
duration3m1s. Host09:44:25Stopping/player-world-chunksave/unload/normalshutdown logged. User
controlsexit; no primarytermination. Chat Radar:ON09:42:43 andSPY-1D Radar:ON/OFF09:43:37
plusPowerstatusratelimit09:44:02 are observedtext, not individually provedGUI/graph/rotation/
packet-status results or independently diagnosed sourcefailure. USER resultstillpending.
Historical RUNNING paragraphs above are startup chronology, not currentcommandstatus.
No post-exitassemble/finalrunnerreleasehash/new319-testresult inferred; independentQArelease
remainsintact andrunnerdevelopmentpackage isnot a released/independently qualifiedartifact.

## USER acceptance — 2026-10-08

USER `通过` following the handoff accepts integratedC&D radar/poweredSPY sliceoverall, not
individualnativeGUI/clock/Power/peer/GL/transport/Anvil/S35 measurements. ENG083/QA084/QA085
COMPLETE forboundedADR014 outcome; earlierpending/NOTRUN rows retained ashistoricalindependent
evidence. Inherited67/319 unaffected; no newtest/postexitassembly/runnerreleasehash inferred.
FinalrunlogSHA256fe56bd80e3b9cc7a088704c95f87d78e3790059126cf3fa15c1505af7eb9e1ca.
Nextsingleheartbeat11-10-aegis setfor2026-10-08 11:10 Asia/Singapore, currentchat/evidencefirst.
No push/newsource/game/EULA/worldmigration fromthisacceptance/schedule; userresourcespreserved.
