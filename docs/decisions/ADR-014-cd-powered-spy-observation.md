# ADR-014 — C&D power-qualified loaded-SPY observation

- **Status:** Accepted — USER `继续`2026-10-08 after the named ADR014/scope handoff
- **Date:** 2026-10-08
- **Owners:** User / primary Architecture
- **Affected work packages:** ARCH082; conditional ENG083 / independent QA084

## Context

Original C&D `Connected SPY : <BitSet>` is not a numeric count or the accepted ungated SPY-mode
line. NormalNetworkData returns empty when terminal absent/unpowered, otherwise its four radar
ports' metadata BitSet. Current client defaultsfalse and has no power receipt marker. Packet96
restores only resolvable client-loaded nodes and carries no retained per-node completeness flag.
An empty local graph does not prove server absence. ADR013 explicitly excluded CD SPY and admitted
only radar observation; the scheduled continuation permits evidence but requires approval before
expanding that scope. ARCH082 proves the exact original/current path and limitations.

## Decision

1. Add only NORMAL C&D's original white Connected SPY line at child(0,10). Keep original radar
   warning at child(0,60), existing selectors/SPY-mode/power controls intact. Adjust only added
   support annotations to prevent overlap within the existing200×160 child, no new font/asset.
2. Add an exact SPY-terminal-owned private/internal transient power observation with Boolean and
   applied-client tick; defaultUnknown, not NBT. Only valid NORMAL69 on a live same-world remote
   installed SPY1 subtype records it after legacy power apply. Direct setter/NBT load/invalidate/
   chunk-unload/replacement clears it; delegate unchanged parent hooks and Cable ownership.
3. Specialize only NORMAL SPY client69 qualification: safe receipt-world reference off-thread,
   loaded checks/Tile resolution/identity recheck/clock/apply on owning client thread. Invalid
   context rejects; unavailable clock preserves valid legacy apply but clears observation. ACTS
   and other power consumers keep legacy behavior without this NORMAL marker. No common context,
   server69/71, security policy, Packet96 or shared lifecycle refactor.
4. GUI independently re-resolves reciprocal live CD↔SPY and accepted installed loaded array
   peers. Use live world metadata0..3 and BitSet deduplication, not cached Tile metadata or count.
   Missing terminal, missing power reply, clock/peer/identity failure→Unknown/unavailable.
   Last-received powerfalse→{} by original power gate, explicitly not proof no arrays exist.
   Last-received powertrue→nonempty qualifying loaded facing projection. True with no qualifying
   arrays is unavailable, not confirmedempty; even nonempty sets are labeled loaded-only because
   null ports can conceal unresolved remote targets. Never claim a complete server inventory.
5. Retain original one-shot SPY init71 and permit at most one additional existing71 per exact
   CD-entry/resolved-terminal identity. Late first valid peer may trigger its one entry evaluation;
   no redraw/idle/poller/retry. Send only for loaded terminal within the existing target-centered
   eight-block bound. Out-of-range entry sends nothing; reopen to reevaluate. Unchanged server
   guards remain authoritative. No far read bypass from CD or use of UYQ authentication shortcuts.
6. Prominent last-received power/application-age and loaded-local-projection wording is required.
   Power69/71 lacks nonce/sampletime/Tilegeneration;96 does not correlate topology to that power
   sample. Old packets first resolved after replacement/reopen cannot be identified. Identity
   checks protect since first safe main-thread capture only. No current/fresh/simultaneous or
   request-correlated promise. Existing aged receipt can survive reopen on the same Tile only
   with this limitation; new Tile startsUnknown, but later old reply can become LastReceived.

This supersedes only ADR013's exclusion of the powered-SPY row. It adds no registry/NBT/
protocol/public domain API/cross-module dependency/global cache/event/tick owner/authority change.
The new internal receipt/reset/qualified apply/request/view are explicit necessary safety glue,
not recovered original features. Existing source-faithful power gate/BitSet/text/position are
transplants. No other original SPY runtime/detection/setter broadcast behavior is copied or repaired.

## Alternatives considered

- Direct ungated SPY-mode reuse: not original CD semantics, rejected.
- Defaultfalse or empty local graph as confirmed{}: no receipt/completeness evidence, rejected.
- Full server-complete/fresh correlated status: requires separately admitted protocol/provenance
  contract, deferred; no concealed new nonce or graph receipt service.
- Broad power/96 lifecycle redesign or wider read radius: unnecessary expansion, not admitted.
- Keep radar-only C&D view: safe default if this proposal is not accepted.

## Consequences

Restores one useful original-gated status without false OFF/empty claims. Does not restore every
original C&D line, all remote devices, ACTS/Link11/PPI or weapon runtime. Some legitimate empty
original cases stay unknown in this bounded client view. Nearby power read may be denied/no reply;
far layouts may remain unknown until an existing valid power message arrives. This is a disclosed
partial-presentation tradeoff requiring user acceptance, not full original-state parity.

Freeze exactly4production and at most5test paths in ARCH082 only after acceptance; source in clean
worktree followed by independent frozen-source QA. Actual applier/request closures and reset/
range/unknown/BitSet/reciprocal identity/loaded metadata/error/lifecycle/codec/old-power regression
tests required. JDK8 focused/full clean test assemble with directly recorded XML/hash/scope/package
checks. Preserve all305 inherited tests; source-only evidence does not prove native GUI/world.
Manual OFF/ON/default/duplicates/facings/disconnect/reconnect/None/peer-unload/replacement/reopen/
in-range/far/no-reply/save-rejoin/F3T/icons/rotation required before declaring tested product.
Multiplayer/real packet order/dedicated/performance and exact sample freshness remain unqualified.

## Compatibility and rollout

No change to69 Boolean body/13-byte normal Tile header,71 empty body,96 framing/port order,
registration sides/policy/audience, existing power NBT and Tile/Block names. No world migration,
saved-field addition or asset/icon replacement. Matching-build support boundaries unchanged;
byte compatibility is not proof mixed-build runtime semantics or exact version enforcement.
Rollback removes only added client observation/projection/request behavior, preserves world state.
User cfg staged deletion/sounds/mcmod remain untouched and excluded from commits/build candidates.
No game/EULA/world operations or remote push authorized by this proposal.

## Evidence

`docs/reports/architecture/WP-M2-ARCH-082-cd-powered-spy-contract.md` records original class/method/
studied-note/bytecode, actual current69/71/96 path, exact proposed ownership, commands/criteria/
Git risks and unexecuted manual checks. Original ASM.jar SHA256
66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8; JDK8 NormalNetworkData28–60
plus Bootstrap19/22 confirms power gate; SPY getter/lambda/KotlinUtil helper confirms BitSet.
ARCH078/079 and Accepted ADR002/003/011/012/013 remain authoritative. No source/test/build/game
result exists at admission; current catalog33/50/35 unchanged. USER `继续`2026-10-08 accepts
the presented named scope. ENG083 frozen contract then independent QA084; no game/push inferred.

Implementation lookup clarification: the69 wire has no subtype before a safe client-thread lookup.
For NORMAL addressing, gate that initial lookup on loaded position/current receipt-world first;
do not force-load merely to discover whether it is SPY. Other valid loaded rich-IPower/UYQ applies
retain their existing setter/dirty/block-update behavior; only exact NORMAL SPY records the new
observation. ACTS uses its existing resolution/apply path with no NORMAL marker. This is necessary
loaded-lookup safety glue within the admitted69 apply work, not a C2S policy/radius or common
context/codec change. Regression-test the actual dispatch and non-SPY valid paths.
