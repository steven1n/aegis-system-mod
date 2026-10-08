# Radar and Track Runtime Specification

## Authority and flow

Physical radar TileEntities provide position, power and visibility capability. UYK routing exposes only
physically connected sensors to the command path. Server radar services detect entities, maintain
track identities/formations, select updates, and synchronize derived client views.

```text
sensor Tile → Cable port route → UYK console/CD → server radar access → tracks/formations
                                                        ├→ WCS assignment
                                                        ├→ player sync
                                                        └→ recording subscriber
```

## Invariants

- Detection requires the accepted power/connectivity and sensor-face conditions.
- Range, horizon, bearing/elevation limits, and obstruction checks use world coordinates consistently.
- Track identity is stable across mutable position/ally data and safe through loss/reacquisition.
- Each subscribed consumer receives one intended update, not duplicates caused by nested iteration.
- Client radar data resets on client-world change.
- Strong world/entity references do not survive world removal.
- Surface-radar rotation is presentation; detection authority does not depend on render frames.

## Change gates

Escalate changes to track identity, formation merge/split rules, targeting priority, obstruction model,
sensor range, client/server ownership, or synchronization schema. Original behavior that looks like a
reversed range or iterator condition must be checked against bytecode evidence before modification.

## Verification

Accepted ADR-016 adds only one-master sameWorld radio sharing over unchanged detection/IDs/
formation engine: Open gate anyqualifiedmember localradar, Join nosecondproducer, exact access
viewers/resnapshot/retirement. WCS/entity-targetlaunchitems/inflightrefs/recorders excludechannel
participation; withdraw before localweaponflow. Singlelocal behavior retained; no merge/retarget/
globaltrackcounter reset/PPI/recording. Sourcefixtures and native sharing verification separate.

Focused tests cover sensor faces/horizon/obstruction, track lifecycle, formation split/merge, subscriber
delivery, targeting bounds, and client reset. Runtime work verifies a physical connected sensor chain,
not only construction of isolated test objects.
