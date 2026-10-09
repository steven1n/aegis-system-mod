# GUI Specification

## Current scope

The rewrite currently provides the GUI router and minimum UYK43/UYK44 mode-selection flow. The full
original `newGui`, radar PPI, launch-control pages, inventory pages, and toast framework are not yet
migrated and must be restored as bounded vertical slices.

## Authority and security

- A GUI displays client state and submits requests; it does not authoritatively mutate server state.
- Server handlers revalidate player, world/chunk, distance, Tile type/mode, permissions, active GUI
  capability, enum/value bounds, and request rate.
- Closing/reopening a GUI must not create a second source of persistent state.
- GUI IDs and packet contracts are compatibility surfaces.

## Restoration order

1. Define shared layout/input primitives and ownership.
2. Restore one production screen with focused interaction tests.
3. Restore radar PPI clipping/track presentation against the client radar cache.
4. Restore launch-control screens alongside implemented weapon runtime.
5. Restore toast notifications on top of the accepted shared GUI framework.

Do not restore a selection control for an unsupported runtime type without an explicit disabled/error
behavior. Do not copy decompiler-generated UI loops without checking suspicious control flow.

## UYQ21 admitted limited Power candidate (ADR011 / ENG068 / QA069)

Integrated64ccc40 supplies ADS-only Missile Entry and Power local views in one authenticated server
window, current Entry2/Power8 with UYK439/UYK4410 unchanged. Original required layout/button/scroll
semantics map to ARCH070; launch/ACTS/operating/BMD controls are withheld with scope notices.
Server console/seat/ADS/CD/target identity and loaded logical graph, permissions/range/rates govern
actions, never the client view flag/index. Initial target identities are captured once per session;
reopen for newly loaded/replaced targets. Successful authenticated opening sends one state69 to
opener; no new GUI request wire or read-radius expansion. Candidate automated71/281 PASS does
not observe native window/input/GL; those remain user runtime gates before product acceptance.

## Verification (all production screens)

LocalCIWS R3 uses existingADS-onlyseatedUYQ Power window/downstreamCD-WCS graph, noGunpage/
newGUIid/directplatformswitch. ExactinstalledCIWS andqualified69/S35 power are required before
ON/OFF/toggle; otherwiseUnknown/unavailable. OriginalPowernameCIWSBlock1B derivesfromblock
unlocalizedsubstring5; deathsenderCIWS separate. Existingcapturedgraph/window/seat/edit/range/
rates areunchanged. Independentsource/49/395 PASS isnotnativeGUI/input/font/audience acceptance.

Accepted ADR-016 hosts required original LINK controls/keypad in currentid9/200x160 child,
no newGUI id/optimisticmap/state/PPI. Local editing is not accepted membership; qualified80
LastReceived and one83 enrollment read perchild/CD, Unknown before reply, no newpoller/retry.
Original81/82 text is bounded page-local notice through sided proxy, not globalToast/HUD or
requestcorrelation proof. ExistingC&D40/50/90/selector/observation contracts retained.
Frozen ENG-094 then independentQA-095, nativefont/GL/input/runtime not assumed from approval.

ADR-015 implementation7dfa8ed/final QA6a79772 independently passes108/341. Initial340-green
source was rejected for valid long-age wrap overlap. Renderer-used internal support layout now
reserves radar130/140, SPY power160/age170/180 and sample note110, protecting40/50/90 anchors;
bundled Unicode glyph/row fixtures fit child end190. These are CPU/source checks, not native
font/scale/language/window/GL/input acceptance. Current USC views/unknown-control/entry read and
existing radar/SPY regressions are source-qualified only pending user runtime; no wireless actions.

Accepted ADR-015 (2026-10-08) adds only C&D/LINK local USC presence/last-received power view,
using reciprocal installed loaded identity and qualified NORMAL69. Missing graph/power receipt
stays Unknown/unavailable, not confirmed OFF/disconnection. One nearby71 entry evaluation per
loaded USC identity, no added timer/retry; old UYQ bounded reads stay. USC Power row disables
action until qualified; old radar rows unchanged. Deliberate exception to original constructor-only
USC caption uses last-received/client-application-age/loaded-only wording. Preserve SPY/radar
anchors; no wireless channel controls. Native checks await implemented frozen ENG-089/QA-090.

Accepted ADR0142026-10-08 admits only NORMAL CD powered-SPY row with qualified69 last-received
terminalpower and live-metadata loaded reciprocal facingBitSet. Unknown beforeusablepower/peer
data, observedOFF gates{} but doesnotprove arrayabsence; ONwithnolocalpeer unavailable, not{}.
One existing71 per child/resolvedterminal entry evaluation withinordinary8-block targetrange;
no poll/retry/fresh/complete/correlated claim. Keep SPY-mode/selector and radarwarning contracts.
Implementation and independent QA gates remain required; approval alone is not native GUI PASS.

FinalADR014 source52f31b1 and distinctQA09c8798 are integrated with independent67/319 automatic/
sourcePASS. ExactSPY row170,40 andradarwarning170,90 retained; short/wrapped addedsupport inside
existingchild. Nativefontfit/input/resize/GL/world/transport are NOTRUN, userhandoffpending.
Initialnotification-before-receipt requirementfailedsource6c3349c (318green), repairedR1 then
independent319 rerun. No productCOMPLETE/fullCD/readradius/nonce/otherpages fromautomaticPASS.

Subsequent USER QA085 `通过`2026-10-08 supplies overallscopedproductacceptance. InitialQA
nativeNOTRUN remainshistorical; startup/world/save/normalexit arelogged, notper-check native/
transport/GL evidence. No fullCD/LINK/ACTS/USC/weapon ornewstatus protocol bythisacceptance.

ADR013 USERaccepted2026-10-07 admits only CD radar localobservation: Unknown before received76,
explicitLastObserved/applicationage thereafter, originalwarning onobservedfalse and one100entry
read. No fresh/correlated/current-generation guarantee or unsupportedCDSPY/otherstatus invention.
ENG080ef07d48/QA081084aca5 integratedwithindependent65/305 PASS; frozenmarker/reset/clientthread/
UI source verified, nativeuserhandoff pending. No allsixline/currentfreshstatus/game claim.

ARCH072/0742026-10-07 proves original UYK400×220 grids/pushed/deselect→None/SPY metadata BitSet.
USER `确认` accepts ADR012 and removes added direct Power control; integrated ENG07592ceec9 and
QA076ac2d73c supply source/automatic81/289 PASS. Complete CD/LINK/ACTS status/actions deferred;
existing server/window/IDs remain. USER QA077 `验收通过 请继续`2026-10-07 accepts the handoff
overall, not per-check native/GL/packet instrumentation. Source-shaped Unicode widgets/metadata
BitSet/None is not all22 business or server-fresh status. Next CD data/freshness evidence ARCH078
does not admit a new Boolean default-as-OFF display, status API/protocol or unsupported mode action.

USER `通过`2026-10-07 accepts QA071's bounded Entry/Power runtime handoff overall. This closes
the product gate, not individually measured native input/window/GL or multiplayer behavior.
Independent automatic71/281 remains separately attributed; launch/WCS-only/distant-status excluded.

Each GUI package specifies persistence across reopen where applicable, server rejection cases, screen
resize/input behavior, and a runtime interaction path. Screenshot appearance alone is not proof that
the server accepted or persisted an action.
