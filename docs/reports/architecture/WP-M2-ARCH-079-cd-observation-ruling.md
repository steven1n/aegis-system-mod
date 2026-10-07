# WP-M2-ARCH-079 — Primary C&D observation scope ruling

- **Date:**2026-10-07
- **Status:** COMPLETE architecture — USER accepts ADR013, frozen ENG080 followed by distinct QA081
- **Owner:** primary Architecture/docs/integration
- **Input:** ARCH078 read in full plus final SPY-power clarification; accepted source92ceec9,
  independent289 baseline and USER QA077 acceptance. No new implementation worktree/writer.

## Accepted evidence / corrected interpretation

All six original lines/positions/getters/predicates mapped. Root independently JDK8 checked
originalCDElement.tick and TileNavalGun.isConectedGunFCS: gun warning is **any gun missingFCS**,
emptylist suppresses. At155–168, positivecallee produces lambdaFalse/continues, false produces
lambdaTrue/exits;178–182 directlypasses result tovisibility. Early agent polarity readings were
corrected before report acceptance; do not invent a source bug or reverseoriginalbehavior.

Root independently checked NormalNetworkData.getSpy1DAng28–60: missing/unpowered terminal
returns newemptyBitSet; only poweredterminal calls original facinggetter. Therefore ENG075 SPY-
mode un-gated loaded-peer display is not the CD powered-SPY row. Current69/71 defaults/no receipt
and farreadguard make that row Unknown without moreadmission. ARCH078 revised proposal accordingly.

Current100→76 returns local C&D radar-power Boolean via own realpeers; no receipt/freshness/
correlation marker. Defaults/send-on-change and existing container subscribers do not establish
initialfalse or currentwindow data. No new data source for SPG/USC42/VLS/naval guns accepted.
Originalradargetter Link11/ACTS branches are broader than currentgetThisRadarEnabled; don't
declare equivalence across contexts or a complete operationalstatus panel.

## Accepted next slice (USER `同意 继续`2026-10-07)

Accepted ADR013: radar-only child, existing100/76 local observation, Unknown until a validreply
is applied, thereafter explicitLastObserved/client-application age/limits. Original radar warning
appears only on observedfalse; true hidesit. Actor/world/installedTile re-resolution, receipt-
to-apply identity guards, transientTile-owned marker and resetdelegateparenthook; no globalcache/
newtick/poller/NBT/wire. Oldresponse firstreceivedafternewopen cannotbecorrelated, prominently
unclaimed. Ifuserwants guaranteedfresh/correlated status, stopforseparateprotocolproposal.

PartialUI exception is explicit: no fake0/false/empty/unconnected values for SPG/USC/VLS/guns/
CDSPY. Accepted currentselectors/SPY-mode/Grayrelay/Powerroute retained. Newinternalstatus access/
clienthandler qualification/reset and presentationrequire namedacceptance; continuationalone
doesnotadmit thesesurfaces; subsequent named USER `同意 继续` accepts them. ENG080 exact allowlist
is frozen in its contract, QA081 follows source. No game/push or further status business admitted.

Primary thread precision: capture only receipt-world off-thread; loaded Tile lookup/capture/apply
belongs to client thread (a World lookup may lazily mutate). Identity only guards since that safe
capture, never pre-capture generation/correlation. Document rather than invent a stronger promise.

## Verification / status

ARCH078 source/notes/JARhash/JDK8 bytecode checks and rootcounterchecks completed exit0;
docspath/whitespace/protectedresources checked atintegration. Nonewtests/build/game this audit.
Post-acceptance QA077 assemble belongs topreviousdelivery andis packagingonly, notARCH078QA.
Source92ceec9/independent81/289/userproductacceptance remain intact;33/50/35 unchanged.
Mainusercfg stageddeletion/sounds/mcmod preserved; archive/decompile_clean readonly. No EULA/
worldmanipulation/commitwithresources/remote push or sourceimplementation beforedecision.
