# WP-M2-ARCH-072 — Original UYK43/UYK44 GUI and mode-state contract

**Status:** report-only Architecture/Evidence finding for primary review. No GUI implementation, build,
native rendering, or game acceptance is claimed. `CONFIRMED` below means original source plus the
specified original-JAR bytecode where decompilation was suspect; a current-code observation is
identified separately. This report does not admit new behavior or change ADR-002/003/011.

## Inputs and source identity

- Archive `decompile_clean/asm/gui/{UYK43GUI,UYK44GUI,ContainerASM}.kt`, their named nested
  classes and callback files; `decompile_clean/asm/gui/newGui/{RadioButtonController,
  OnOffButtonBase,TextGuiElement,SimpleContainerGuiElement}.kt`,
  `newGui/buttons/NCustomGuiButtonOnOff.kt`; corresponding `reading_material/gui/` and
  `reading_material/gui__newGui/` notes. Notes quote decompiled text and are secondary evidence.
- Original `ASM-Recovere/original/ASM.jar` SHA256
  `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
  Suspicious default masks, loop direction, callbacks, and mode dispatch were checked with Azul
  JDK 8u502 `javap -p -c` against that JAR; all listed invocations exited 0.
- Active authority: root startup documents, GUI/network rules, GUI/network/lifecycle specifications,
  accepted ADR-002/003/011, and ARCH-070. Current comparison is the checked-out main source at this
  report's preparation, including `TileModeSelectionGui`, `TileModeContainer`, `ASMGuiHandler`,
  UYK Tiles and modes, Packet 69/71/72/73/74/76/100 handlers/policies, transplanted OnOff button and tests.
  Archive rules and `MIGRATION_TO_AGENT_ORG.md` make original code evidence, not present authority.

## Exact original selector and input contract

`UYK43GUI.<init>` and `UYK44GUI.<init>` each create a `SimpleContainerGuiElement(400,220)`, set
background integer `0` (the black opaque case already established by ARCH-070), use
`NCustomGuiButtonOnOff` at its default height **20**, and overlay a `ToastContainer` for the
respective GUI ID. The button's enabled-idle/hover states are 1/2; pushed-idle/hover are 3/4;
disabled is 0. It uses `widgets2.png`, source y=`state*20`, normal text `0xFFE0E0E0`, disabled
`0xFFA0A0A0`, pushed `0xFF5A5AFF` (ARCH-070; original OnOff/OnOffButton code). Initial selected
state comes from the Tile's mode, not a click callback. There is no visible `None` button.

| GUI | Exact buttons, excluding `None` | Position and child |
| --- | --- | --- |
| UYK43 | ADS, C&D, SPY-1, WCS, LINK, GunFCS, BMD, ACTS, each width 60 | x=20; y=10,35,60,85,110,135,160,185 in that order. Child container 200×160 at (170,30). |
| UYK44 | Enum indices 1–12: LAMPS, VLA, SatelliteTR, SurfaceRadar, DataLINK11, DataLINK4A, HarpoonMissile, TomahawkMissile, MissileVLS, GunFCS, MissileFCS, CIWS, each width 60 and label `viewName` | Four rows per column: x=20,90,160; y=10,40,70,100. For enum index `i` (1-based), x=`20+70*((i-1)/4)`, y=`10+30*((i-1)%4)`. No per-mode child. |

**CONFIRMED subtle default:** both constructors pass `RadioButtonController(None,false,false,6,null)`.
This is a Kotlin synthetic default constructor call. `javap` shows mask bit 2 replaces the apparent
`false` `uncheckable` argument with `noneValue != null`, hence **true**; mask bit 4 sets
`allowUnknownValue=false`. This is not a fixed non-deselectable group. `onButtonClick` bytecode
offsets 0–56 checks `uncheckable && noneValue!=null && selected==clicked`, unpushes the selected
button, sets `_value=None`, and emits `onChanged(None)`; other clicks unpush the old button,
push the new one, and emit the clicked enum. A programmatic `setValue` updates highlight and
`_value` without emitting `onChanged` (offsets 103–113). Clicking the selected mode again
therefore makes a real `None` mode request, not merely a local visual clear. The source study's
`false` argument is misleading unless interpreted with the bytecode mask.

**UYK43 callback and refresh:** `UYK43GUI$1$1$1` calls `onModeClicked`, which sends Packet 73
`UYKModeSetMessage(live Tile at captured world/position, enum)` and does not set the local Tile.
`UYK43GUI.tick` compares radio value to the Tile's mode; on difference it `setValue`s and rebuilds
the child. `getTileUYK43` re-resolves at the captured position, so a replacement Tile can be picked
up. The source's cast is unchecked at the lifecycle boundary: a missing/different Tile can throw;
that failure is not a behavior to transplant. On rejection/no server confirmation, the original
widget may be temporarily pushed until the next Tick observes the unchanged Tile and rolls back.
`setPerMode` runs initially and only on mode mismatch. It replaces controller slot 0 and child.
Closing calls `ToastAlert.clearTiMode(UYK43)`.

**UYK44 callback and refresh:** `UYK44GUI$1$1$1` calls `onChangeMode`, which invokes
`tileUYK44.setMode(type)` locally **before** sending Packet 74. The original class has no
mode-to-Tile tick reconciliation; constructor merely selects the initial Tile mode. This immediate
client mutation is source fact, not an admitted authority pattern. A rejected request or a
replacement Tile can leave the original UI stale. Under ADR-002 the present GUI must send a request,
observe the installed Tile after server confirmation, and roll back the highlight on rejection.
`setValue` must not recursively send. Do not copy the original client `setMode` action.

## All original modes and children

The UYK43 dispatch below is verified by `UYK43GUI$WhenMappings` enum mapping and
`UYK43GUI.setPerMode` `tableswitch` (1–9). The UYK44 constructor loop was checked in bytecode:
index starts at 1, exits after index 12, increments at offsets 262–265. Thus all twelve buttons
exist; `None` is enum index 0, making thirteen total, and has no button or child.

| UYK43 enum | Original child/action | Current dependency and disposition |
| --- | --- | --- |
| None | No child. Only selected-button second click sends None. | Concrete base Tile and mode packet exist; no button needed. |
| ADS | No child. | Mode Tile exists; no original GUI action here. |
| CD | `CDElement`, read-only text/status as below. | Current CD/radar and Packet 76 exist, but most original status getters do not; exact panel gated. |
| SPY1 | `SPY1DElement`, read-only connected-SPY `BitSet` text. | Current SPY Tile/ports expose loaded peers. A GUI-local `BitSet` projection may reproduce the original metadata-indexed display without a common Tile API or wire change, subject to loaded-peer verification. |
| WCS | No child. | Mode Tile exists; no GUI weapon action proven here. |
| LINK | `LINKElement` with channel controls; details below. | Current `TileUYK43_LINK` has only `cdPort`; Link11 channel/mode/USC42 behavior and authoritative action route absent. Gated. |
| GunFCS | No child. | Mode Tile exists; no gun GUI action proven here. |
| BMD | No child. | Mode Tile exists; no BMD GUI action proven here. |
| ACTS | `ACTSElement`: CD/WCS connected text at (10,10)/(10,30), white when connected, red when absent. | Current ACTS Tile only exposes `cdPort`; no WCS getter or equivalent client status. Exact child gated. |

`CDElement` is 200×160. Dynamic white text at (0,0)/(0,10) is exactly
`Connected SPG : <getConnectedSPGSize()>` and `Connected SPY : <getSpy1Dang()>` (nested lambda
sources). Original `getConnectedSPGSize()` returns an `Int`, but `getSpy1Dang()` returns a
`java.util.BitSet` through `IASMNetworkData.getSpy1DAng()`; its GUI text therefore prints the
`BitSet` string (for example `{0, 2}`), not a numeric count. At (0,20), USC42 text is constructed as
`USC42 Connect State : Connected (Enabled|Disable)` and visibility follows `getTileUSC42()!=null`.
Warnings in color 16734810 at (0,50)/(0,60)/(0,70) respectively say connect VLS, Radar, and
FCS2/GunFCS by Cable; visibility follows empty VLS list, negated radar-enabled state, and a
`TileNavalGun.isConectedGunFCS()` predicate over the gun list. The latter decompiled iterator has
a suspicious negation; no safety decision should depend on it until the focused bytecode/predicate
and connected gun types are recovered. These are **display only**; there is no CD action callback.
Current `TileUYK43_CD` has `_radarEnabledCli` populated by existing Packet 76 and a server-side
`getThisRadarEnabled()`, but lacks the named SPG/SPY/USC42/VLS/NavGun getters. A locally observed
loaded-port count is an adaptation, not proof of the original count's meaning or remote freshness.
Existing C2S Packet 100 `RequestRadarEnabledMessage` is a guarded nearby read that responds to
the requester with 76, so the GUI could request the state without a new wire ID. The current Tile
field starts false and Packet 76 writes only that Boolean; there is no receipt/freshness marker to
distinguish a pending or stale request from a confirmed false reply. A source-exact CD panel needs
additional status provenance decisions even when reusing 100/76.

`SPY1DElement` is 200×160, with one dynamic white line at (0,0):
`TileUYK_SPY Connected SPY : <getSpy1DAng()>` (nested lambda). This is a `BitSet` string,
**not** a count. Original `TileUYK43_SPY1D.getSpy1DAng` maps each connected SPY radar to its
`TileEntity.getBlockMetadata()` index and calls `KotlinUtil.bitSetFromIndices`, which sets each
index true in a `BitSet`; duplicate metadata values collapse. Original JAR bytecode confirms
`getSpy1DAng(): java.util.BitSet`, and `javap -v` on
`TileUYK43_SPY1D$spy1DAng$1` resolves the opaque invokedynamic bootstrap to
`TileSPY1D.func_145832_p()` (mapped `getBlockMetadata()`). `KotlinUtil.bitSetFromIndices`
bytecode sets each integer at offsets 62–72. Current
`connectedRadars` exposes loaded `TileSPY1D` peers; a GUI-local `BitSet` built from their
metadata indices can reproduce this line without a common Tile API or new packet, if the client
has the same loaded connection snapshot. It must not replace the bit positions with list size,
ordinal, facing label or operational state. Guard invalid/stale peer/metadata before display and
re-resolve the SPY terminal after replacement. Existing 69/71 synchronize power, not this set;
Packet 96 client connection snapshot and actual game refresh still require verification.

`LINKElement` chooses `CDNotConnected` warning at (0,50), or Opening/Joining/Start from
`Link11Mode` after a CD connection. Connected base shows state (`Open (Owner)`, `Joined`,
`Single`, `Not Connect`), channel number or dash and USC42 state at y=0/10/20. Start buttons
at (10,40)/(110,40) are enabled only when USC42 is enabled; a missing-USC42 warning is at
(0,20). Opening uses Channel Close, Join Channel and Generate & Open; Joining uses Channel Open,
Defect Channel, a 0–999999 numeric keypad and Enter. Actions set Link11 setting on a client Tile
(including `Open` random channel 1–999999), with no standalone authenticated request in this GUI.
The nested `LINKElement.tick` calls its current child tick but does not call its own `setPerMode`
again; automatic child transition on external Link state is not proven. The current LINK Tile
does not implement those state/action APIs; retain the child as gated, rather than a cosmetic form.

`ACTSElement.tick` reads live `getTileCD/getTileWCS` and changes two labels/colors. Current
ACTS has no WCS peer/status API. Neither original child action nor current substitute is proven.

All UYK44 values in the matrix below get only a mode radio button: no child page, status, or action
exists in `UYK44GUI`. This is a GUI observation, not evidence that every mode has complete business.

| UYK44 enum | Current Tile mapping | Business/UI boundary |
| --- | --- | --- |
| None | `TileSimpleUYK44` | Clear by second click. |
| LAMPS | `TileSimpleUYK44` | No LAMPS business shown. |
| VLA | `TileSimpleUYK44` | No VLA launch path shown. |
| SatelliteTR | `TileUYK44SatelliteTR` | NORA normal presence is accepted, not satellite business. |
| SurfaceRadar | `TileUYK44SurfaceRadar` | Existing radar runtime; no original per-mode controls. |
| DataLINK11 | `TileUYK44DataLINK11` | Mode-only GUI; do not infer link control. |
| DataLINK4A | `TileSimpleUYK44` | No DataLINK4A business shown. |
| HarpoonMissile | `TileUYK44HarpoonMissile` | Port bridge only; no fire page. |
| TomahawkMissile | `TileSimpleUYK44` | No Tomahawk runtime shown. |
| MissileVLS | `TileUYK44MissileVLS` | Abstract VLS bridge, no complete launch. |
| GunFCS | `TileUYK44GunFCS` | Mode-only GUI; no gun fire action. |
| MissileFCS | `TileUYK44MissileFCS` | Mode-only GUI; no missile fire action. |
| CIWS | `TileUYK44CIWS` | Port bridge only; autonomous CIWS gate remains separate. |

## Current authority, refresh and replacement gap

Current `TileModeSelectionGui` is 248×210, ordinary 108×20 `GuiButton`s in six-row columns,
colored panel, local title, and a 222×20 generic Power button at y=174 for
`IPowerControlledByUser`. It filters out `None`, never marks selected modes, never sends None by
second click, and does not refresh a mode highlight from the installed Tile. It does re-resolve the
current Tile by position for each action, but the mode click accepts any `TileUYK43`/`TileUYK44`
and allows every enum currently present, including modes with incomplete downstream business.
`ASMGuiHandler` routes current IDs 9/10; preserve those (and UYQ21 2/Power 8), not original numeric
IDs. `TileModeContainer` binds world/position/type, checks live Tile and distance, and permits
MODE_CHANGE/POWER_CHANGE; CD open/close subscribes/unsubscribes existing data requests. Do not
drop this window/session behavior while changing only presentation.

For mode requests, existing Packet 73/74 (29-byte policy, both directions) carries the enum ordinal;
Packet 72 `RUYKMode` requests the current mode; Packet 71 `RPowerMessage` reads power. The server
handlers schedule on its tick, then require
`ServerPacketGuard.canMutateTile`: loaded block, ≤64 squared block-center distance, editing/mining
permissions, bound open container with mode capability and live interaction. Packet 73 sets mode,
re-resolves the installed replacement Tile, then broadcasts only if its mode matches. Packet 74
currently broadcasts before `tile.mode=...` replacement; a GUI should not treat that broadcast or
an optimistic click as proof that its cached Tile instance is installed. Both client handlers apply
to the Tile resolved by the message. Tile mode setters replace installed Tile on a changed mode;
NBT key `mode` remains the compatibility surface. A GUI-specific confirmation/rejection signal is
absent: reconcile selection against the live installed Tile; if unchanged after a rejected request,
the visual state must return to it. Exact 74 ordering/Tile lifecycle and late packet timing need a
focused Engineering/QA gate if the original-style refresh is implemented; this report does not
authorize a wire or server-order change.

Current `TileUYK43_SPY1D` power is synchronized by existing 69/71; current generic direct Power
button is a rewrite affordance, **not** present in original `UYK43GUI` (nor `UYK44GUI`). It is
already actionable under the accepted local container/policy and its removal changes the existing
player path. Primary architecture must choose and document one of these concrete outcomes before
an implementation writer changes it: (A) retain it as an explicit compatibility affordance, visually
separated from the original selector; or (B) remove it for source-exact GUI and provide/accept the
resulting power-access change. No new direct power route is justified by this report. Existing
ADR-011 UYQ21 connected Power route is distinct and remains within its accepted limits.

## Smallest reviewable slice and gates

**Recommended first reviewable slice (INFERENCE, subject to primary ruling):** restore the
400×220 black roots, exact 43/44 button grid, `widgets2.png` pushed/highlight palette, initial
installed-mode highlight, selected-button second click sending None, and live-installed-Tile
reconciliation after confirmation/rejection/replacement. The SPY child may render the original
metadata-indexed `BitSet` line from the current loaded `connectedRadars` snapshot as a GUI-local
read-only projection, with a truthful unavailable state when peers are not loaded. Retain the server-bound containers,
current GUI IDs, Packet 73/74 payload and policy, enum/NBT identities, and current security guard.
No additional C2S packet, NBT key, common Tile API, status claim, or framework port is necessary
for that selector/SPY display slice. For CD,
an explicitly identified existing `_radarEnabledCli` display is possible, but its default false
does not distinguish unknown/unreceived from confirmed OFF and its original status lines are not
available. Do not show an authoritative red/green operational state without a freshness contract.
Thus the exact original CD child is **not** in the zero-API/wire first slice, while the SPY child
is source-shaped but limited to client-loaded peers. This makes
selector fidelity complete while leaving truthful scope notices for unsupported child/business
surfaces; the primary should rule whether all historically selectable modes remain active or
specific unsupported modes become disabled with an explicit explanation. Hiding or silently
repurposing enum choices would change accepted UI behavior and needs a named product decision.

Suggested implementation allowlist for that ruling: `src/main/kotlin/mil/usn/asm/gui/
TileModeSelectionGui.kt`, optionally one bounded GUI-local helper under the same directory for
radio layout/selection, and a new focused `src/test/kotlin/mil/usn/asm/gui/
UYKModeSelectionGuiTest.kt`. Read-only regression dependencies:
`TileModeContainer.kt`, `ASMGuiHandler.kt`, `gui/newGui/buttons/NCustomGuiButtonOnOff.kt`,
`network/tileSync/{UYKModeSetMessage,UYK44ModeSetMessage,RUYKMode,PowerMessage,
RadarEnabledMessage,RequestRadarEnabledMessage}.kt`, `network/ServerPacketSecurity.kt`, `machineI/uyk43/TileUYK43.kt`,
`machineI/uyk44/TileUYK44.kt`, current `UYK43Test.kt`, `UYK44Test.kt`,
`UYK43ModeLifecycleTest.kt`, `NetworkSecurityTest.kt` and `UYQ21PowerGuiTest.kt`. If tests
expose an actual 74 ordering/replacement defect, stop and write a separate bounded network/lifecycle
scope/ADR analysis; do not quietly add those files to a GUI package. Focused tests should exercise
9/13 enum mapping, all 8/12 coordinates, no None button, second click None packet request,
initial/confirmed/rejected/replaced highlight, no callback on programmatic refresh, closed/window
guard, BitSet metadata positions/deduplication/peer loss, power affordance per the ruling, and no
unsupported child action. Native resize, input, render/GL, actual server refusal, save/rejoin and
multiplayer need later runtime evidence.

**Gated separately:** original LINK channel actions need authenticated server action, mode/channel
state and business APIs; ACTS CD/WCS status needs a real current peer contract; exact CD status
requires source-equivalent getters plus client sync/freshness, even though 100/76 already provide
a Boolean request/reply; the SPY `BitSet` needs live client
connection confirmation and an unknown/peer-loss display state; weapon/VLS/GunFCS/BMD/CIWS functions
need their own complete runtime; radar PPI, Toast and broader `newGui` DSL are not authorized by
these selectors. UYK44 grid modes are selectors, not per-mode capabilities. These gates remain
`UNCERTAIN` as future implementation scope until primary ARCH-074 reconciles ARCH-073's Cable/data
findings and the power/mode product choice.

ARCH-073 also reports an original SurfaceRadar Gray CD port versus the accepted current White
contract. This is a separate accepted-contract conflict for primary ARCH-074/user disposition,
not permission for this GUI package to change the port or imply SurfaceRadar data parity.

## Verification and limits

Read-only commands executed, all exit 0 unless stated:

```text
shasum -a 256 /Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar
/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin/javap -classpath /Users/akiyama/IdeaProjects/ASM-Recovere/original/ASM.jar -p -c <class>
```

The second command was applied to `gui.UYK43GUI`, `gui.UYK43GUI$WhenMappings`,
`gui.UYK43GUI$1$1$1`, `gui.UYK44GUI`, `gui.UYK44GUI$1$1$1`, and
`gui.newGui.RadioButtonController`, `machineI.uyk43.TileUYK43_SPY1D`, and
`machineI.uyk43.TileUYK43_CD` under the original package. The SPY lambda
`machineI.uyk43.TileUYK43_SPY1D$spy1DAng$1` was also checked with `-p -c -v`, and
`toolStruct.KotlinUtil.bitSetFromIndices` with `-p -c`. All names are under the original package
`com.gitlab.minecraft_defense_force.asm`. Source/notes/current comparisons used read-only
`rg`/`sed`. `git diff --check` exited 0; `git diff --no-index --check /dev/null <owned report>`
produced no whitespace diagnostics (exit 1 because the new file differs from `/dev/null`).

**NOT RUN:** any build, tests, Forge/game launch, GUI visual/GL check, real multiplayer packet
ordering, input hardware, or EULA flow. The report's code comparisons are source inspection only.
