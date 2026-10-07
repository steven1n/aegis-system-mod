# WP-M2-ARCH-078 — Original C&D status data and freshness contract

**Status:** Evidence report for primary review; the original C&D child remains blocked from implementation. No source, test, build, runtime or product change is admitted here. `CONFIRMED` means the cited original source/JDK 8 bytecode or current source was inspected; `INFERENCE` marks a bounded proposal; `UNCERTAIN` is not resolved by labels or declarations.

## Authority and inputs

Current authority is the active repository startup guidance, GUI/network/lifecycle specifications,
ADR-002/003/011/012, and accepted reports ARCH-072/073/074, ENG-075, QA-076 and QA-077. The
archive `/Users/akiyama/IdeaProjects/ASM-Recovere` is evidence-only under its `AGENTS.md` and
`MIGRATION_TO_AGENT_ORG.md`; neither decompiled sources nor reading notes admit production behavior.

Original binary: `ASM-Recovere/original/ASM.jar`, SHA-256
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`. The following original
inputs were inspected read-only:

- `decompile_clean/asm/gui/UYK43GUI.kt`, `UYK43GUI$CDElement$$special$$inlined$apply$lambda$1.kt`,
  `...lambda$2.kt`; bytecode classes `UYK43GUI$CDElement` and both lambdas.
- `decompile_clean/asm/machineI/uyk43/TileUYK43_CD.kt` and its `getRadarEnabled`, `getListSPG`,
  `getListVLS`, `getTileNavGuns`, and `getSpy1DAng` paths.
- `decompile_clean/asm/toolStruct/{IASMNetworkData,NormalNetworkData}.kt`,
  `reading_material/gui/UYK43GUI.md`, `reading_material/machineI__uyk43/TileUYK43_CD.md`, and
  `reading_material/toolStruct/NormalNetworkData.md`.
- Current `TileUYK43_CD`, `NormalPowerGraph`, `TileUYK43_SPY1D`, `TileUYK44SurfaceRadar`, current
  endpoint declarations, `TileModeSelectionGui`, `TileModeContainer`, Packet 100/76 messages,
  packet registration/policy, `ServerPacketGuard`, and subscriber/send paths.

JDK 8 bytecode inspection used Azul `1.8.0_502` `javap -p -c` and `-v` against the exact JAR.
The decompiler's suspicious inline `any` and `getSpy1Dang` return type were resolved from the
method instructions and invokedynamic bootstrap mappings, not guessed from Kotlin syntax.

## Exact original C&D child

`UYK43GUI.CDElement` owns a `SimpleContainerGuiElement(200,160)` at child offset `(170,30)` in the
400×220 UYK43 GUI. It has no action callback. Its six original lines and current evidence are:

| Position | Exact source text | Original predicate/data path | Current evidence and limit |
| --- | --- | --- | --- |
| `(0,0)` | `Connected SPG : <value>` | `NormalNetworkData.listSPG.size`; `listSPG` follows CD `wcsPort` → WCS `missileFCSPorts` → each MissileFCS `spgPort` → SPG Tile. It is a count, unlike the SPY line. | No accepted current CD→WCS→MissileFCS→SPG read path/data contract. Do not show zero or derive count from another collection. |
| `(0,10)` | `Connected SPY : <value>` | `NormalNetworkData.spy1DAng`: CD `spyPort` → `TileUYK43_SPY1D`; if no terminal or it is not powered, return empty `BitSet`; otherwise call terminal `getSpy1DAng()`. The GUI stringifies the `BitSet`. | Current CD has a real SPY terminal port and four radar ports. A source-shaped client projection needs the installed same-world terminal, a loaded matching peer snapshot, metadata indices, **and a received terminal-power state**. Current terminal `power` starts false; existing 69/71 carries Boolean power but no receipt marker. Default false cannot prove the original empty BitSet. The already accepted UYK43 SPY selector BitSet does not establish this CD child’s power gate. |
| `(0,20)` | `USC42 Connect State : Connected (Enabled)` or `USC42 Connect State : Connected (Disable)` | `NormalNetworkData.tileUSC42` follows CD `linkPort` → LINK terminal → its USC42 peer; line is visible iff `tileUSC42 != null`; suffix is `usc42Enabled`, defined as peer exists and `getPower()` is true. | No accepted current CD-facing USC42 status consumer/API or freshness path for this child. Presence and enabled state must not be inferred from CD `linkPort` alone. |
| `(0,50)` | `Please Connect VLS by Cable!!` | Visible iff `NormalNetworkData.listVLS.isEmpty()`. Its route follows CD `wcsPort` → WCS `missileVLSPorts` → MissileVLS terminal → VLS endpoint. | No accepted current source-complete CD VLS endpoint/status route. Do not equate missing/unsupported endpoint or unloaded target with empty/zero. |
| `(0,60)` | `Please Connect Radar by Cable!!` | Visible iff `!tileCD.getRadarEnabled()`. The original getter is context-dependent: on the client, NORMAL mode reads `_radarEnabledCli`; ACTS mode uses ACTS-network state; on the server, behavior branches by Link11 mode and connected channel members. The `NormalNetworkData.surfaceRadarEnabled` path itself is `any(surfaceRadarBase.power)` over actual `listSurfaceRadar`, each item following CD infinity `surfaceRadarPorts` → UYK44 SurfaceRadar terminal → surface-radar endpoint. Do not simplify the GUI predicate to `!surfaceRadarEnabled` in every context. | Current `getThisRadarEnabled()` evaluates connected SurfaceRadar endpoint power or SPY terminal `isOperational`; current 100/76 can return that Boolean, but the client field has no receipt/freshness marker. Current computation is not established as equivalent to every original mode branch. |
| `(0,70)` | `Please Connect FCS2 to GunFCS by Cable!!` | Visible iff **any** `tileNavGuns` member has `isConectedGunFCS()==false`. `tileNavGuns` collects naval guns through WCS gun ports and the paired GunFCS terminal's ports. `TileNavalGun.isConectedGunFCS()` returns `getTileFCSBase()!=null` (original bytecode offsets 0–14); thus the warning appears when at least one listed gun has no FCS base. An empty list makes the `any` false and hides this warning. | No accepted current CD-facing naval-gun/FCS status path. Do not report a local empty/unavailable collection as a confirmed warning. |

The warning strings use color `16734810`; dynamic lines and USC42 use white `16777215`. Only the
USC42 and three warning widgets change visibility in `CDElement.tick`; the two dynamic lines always
render their values. `javap -p -c` for `UYK43GUI$CDElement.tick` shows `listVLS.isEmpty()` directly
feeding visibility, `getRadarEnabled()` negated at offsets 57–70, and the gun `any` loop. At offsets
153–168 branch on `gun.isConectedGunFCS()`: true becomes the lambda result false, while false
becomes true and exits the loop at 171. This confirms the original inline predicate is
`any(gun -> !gun.isConectedGunFCS())`, not `any(isConnected)`. `TileNavalGun.isConectedGunFCS`
bytecode offsets 0–14 call `getTileFCSBase`, test for null, and return that Boolean. Thus the
warning appears if at least one listed gun lacks an FCS base; an empty list suppresses it. Bootstrap
entries 1–11 map the calls to
`getTileUSC42`, `getListVLS`/`isEmpty`, `getRadarEnabled`, `getTileNavGuns`, collection iteration,
and `TileNavalGun.isConectedGunFCS`.

The two original text lambdas are also bytecode-confirmed: lambda 1 invokes `getConnectedSPGSize()`
and formats it after `Connected SPG : `; lambda 2 invokes `getSpy1Dang(): java.util.BitSet` and
appends the object after `Connected SPY : `. `javap -p -c NormalNetworkData.getSpy1DAng` at offsets
28–60 confirms missing/unpowered SPY returns a new empty `BitSet`; its bootstrap entry 22 resolves
`TileUYK43_SPY1D.getSpy1DAng`. The source declaration `IASMNetworkData.spy1DAng: BitSet` agrees.

## Current supported data and absent routes

**CONFIRMED:** current `TileUYK43_CD` owns Gray masters for ADS, SPY, LINK, ACTS and BMD; a WCS
slave; a SatelliteTR slave; and an infinity SurfaceRadar slave set. The accepted normal power graph
and current `getThisRadarEnabled()` traverse real loaded connections. The current SPY terminal's
four `spy1dPorts` expose loaded radar peers and its `isOperational` requires terminal power plus at
least one connected radar. The peer set is observable when loaded, but original CD `spy1DAng`
semantics are gated by terminal power. Current `TileUYK43_SPY1D.power` initializes false and no
received marker distinguishes that default from a confirmed false. The existing client `initEntity`
issues Packet 71 (`RPowerMessage`), whose server read is guarded; Packet 69 applies the Boolean but
records no receipt. Therefore this client path does not yet prove powered vs unpowered, even when
the connection snapshot itself is present.

**CONFIRMED:** the current CD Tile does not expose original `getListSPG`, `getTileUSC42`,
`getListVLS`, `getTileNavGuns` or `getSpy1DAng` getters. Although some endpoint classes and WCS
subsystem pieces exist elsewhere in the rewrite, that does not establish the complete original CD
consumer paths above, client freshness, or this GUI's data access. No supported status is admitted
for SPG, USC42, VLS or naval guns/FCS in this work package. They are unavailable/unknown here, not
business values equal to zero, absent, disabled or disconnected.

The currently accepted selector deliberately shows `Mode page not restored` for CD, LINK and ACTS.
It does not yet render these six original CD lines. That truthful scope message remains the only
admitted C&D presentation until the freshness/route gate below is resolved.

## Packet 100/76 read and freshness limits

Current Packet 100 (`RequestRadarEnabledMessage`, SERVER) has the inherited TileEntityMessage
header and empty body. Its handler schedules work on the server thread, runs `ServerPacketGuard`
read authorization, resolves the current CD Tile and replies only to the requesting player with
Packet 76 carrying one Boolean from `getThisRadarEnabled()`. Packet 76 is CLIENT-only; its body is
one Boolean and its handler schedules a client-thread update to `tile._radarEnabledCli`. The field
is initialized `false` and carries no `received`, world/session generation, timestamp, server tick,
or request identity.

The CD's server `onUpdate` additionally sends Packet 76 to players loading the CD block only when
`radarEnabledBuff` changes. There is no guaranteed initial packet when truth is initially false.
`TileModeContainer` subscribes the opener to launch-item data and radar-entity data, then removes
those subscriptions on close; it does not issue Packet 100 or subscribe to a radar-enabled status
stream. No current CD GUI status consumer was found.

Therefore the existing Boolean and change sends do not prove that a value was received for this GUI
open or still describes current state. A queued 76 has only TileEntity coordinates plus Boolean;
it has no nonce/window generation. Reopening the same CD or replacing a Tile at the same position
cannot identify a late old reply as belonging to the new session. The current guard on 100 protects
the server read; it does not provide client response correlation. Do not treat default false, an
optimistic request, a previous field value, or “first 76 after open” as confirmed OFF without an
accepted stale-packet policy.

### Minimal fail-closed representation and narrow-slice proposal

**INFERENCE / primary and user decision required:** recommend a radar-only first status slice using
the existing CD 100/76 read and a Tile-owned transient receipt marker. This avoids extending
receipt state into other Tiles. Keep the SPY line out of that first slice until the SPY terminal
power gate is handled. The original SPY BitSet line is a possible later addition only after either
(a) an additional transient receipt marker is added to the existing SPY 69/71 apply path and its
guarded initial read is qualified, or (b) the user explicitly accepts a presentation exception
that shows loaded connected metadata regardless of terminal power. Option (b) is not source-exact
and is not recommended. Never treat current default `false` as proof of the original empty `BitSet`,
and do not directly reuse the accepted ENG-075 SPY selector child as the CD line.

When separately admitted, the CD SPY projection must use CD→installed SPY terminal→client-loaded
radar peers, each installed radar's metadata index, and original BitSet semantics. Missing terminal,
unreceived terminal power, unavailable/mismatched graph snapshot, unloaded peer or invalid metadata
is Unknown/unavailable; it is never a numeric count or confirmed empty BitSet.

Represent the Boolean as `Unknown` or `LastObserved(value, clientWorldTick)` on the exact current
CD Tile. A receipt marker plus receipt tick is transient, client-side only, outside NBT; it defaults
to Unknown and naturally disappears with Tile replacement/world unload. Packet 76 updates both the
existing Boolean and marker on the client tick. The GUI sends one existing Packet 100 read on CD
child open and labels any available result as **last received/observed**, with age or an equivalent
visible limitation; a previous observation may be retained across reopening only with that label.
Missing response, unreceived initial false, unloaded Tile, replacement, and world boundary display
Unknown. Do not advertise a time-bounded current/fresh snapshot unless a separately accepted rule
defines that bound.

Packet 100 is an authorized server-thread read and replies to its requester, but Packet 76 carries
no request/window nonce. A response arriving after close/reopen can update the same CD Tile's last
observation; it cannot be proven to match the newest request. The proposed wording is intentionally
an observation, not a correlated or authoritative current-state claim. If the product requires a
fresh answer tied to this exact open, the status line remains blocked pending a separate protocol
decision under ADR-003. A new nonce is not required for the narrowly labeled last-observed view, but
the user must accept that limitation before implementation.

Keep the receipt marker owned by `TileUYK43_CD`; do not add a global observer/cache, persistent
field, common public getter, subscription service, or timer. Exact replacement/world cleanup is
object-lifetime cleanup; GUI must re-resolve the installed CD each tick and read no stale Tile
reference. The extra Tile marker, 100 request initiation from the GUI, and its last-observed text
are still architecture/product scope additions, so this report does not authorize them.

Unsupported lines need similarly source-backed route data; a local empty collection or failed cast
cannot be normalized into `0` or a red warning. Until those contracts exist, retain the current
scope notice and do not partially display the six-line child as an operational panel.

## Decision and future verification gate

Recommendation: offer a follow-up decision for the radar-only NORMAL slice above; keep the accepted
selector and scope notice until that decision. Do not implement the full six-line child: its SPG,
USC42, VLS and gun predicates have no accepted current data path, and the ACTS/Link11 radar getter
branches are outside this NORMAL slice. No server/presentation API, packet, policy, NBT, lifecycle
owner, subscription, product surface, or screen exception is approved here.

If primary/user accepts the radar-only observation semantics, the proposed source/test allowlist is
limited to:

1. `src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt` — CD-only radar view, send existing
   Packet 100 once when the CD status child opens, resolve current installed Tile on every draw/tick,
   and label the radar value as last observed with age/limitation. No SPY child in this first slice.
   No changes to selector IDs, container authority, or generic widgets.
2. `src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_CD.kt` — private/internal nullable
   client receipt marker and client-world-tick stamp, transient and excluded from NBT. The existing
   Tile instance owns reset on replacement/unload; do not add public domain API.
3. `src/main/kotlin/mil/usn/asm/network/tileSync/RadarEnabledMessage.kt` — set that marker only
   when the existing 76 Boolean is applied on the client thread. Do not alter message bytes,
   registration, security policy, or reply audience.
4. `src/test/kotlin/mil/usn/asm/gui/UYKModeSelectionGuiTest.kt`, a focused GUI-local radar-state
   test if needed, and the existing network read-policy tests — prove unknown/receipt/last-observed
   behavior without adding a wire or test-only production API.

No other production path is admitted by this recommendation. In particular, no SPY 69/71 client
receipt marker, `TileModeContainer`, PacketHandler registration, packet payload, server handler/
security guard, shared cable graph, NBT/schema, endpoint class, global observer, or world lifecycle
file belongs in the radar-only candidate.
If tests show any such file is necessary, stop and bring a revised contract to primary review.

If the radar-only slice is accepted, require focused tests for: initial Unknown, true/false 76
receipt marker, false remains Unknown before receipt, age/last-observed labeling, 100 server-thread/
read-guard behavior, no reply, queued reply after close/reopen, world transition, same-coordinate
Tile replacement and transient reset. No observation yet or a missing reply with no prior receipt
stays Unknown; a missing reply after an earlier receipt leaves only the explicitly aged
LastObserved value. A later SPY addition separately requires tests that terminal
power is Unknown before a 69/71 receipt, that a received false produces the original empty BitSet,
that true enables metadata BitSet projection, plus installed-client-loaded peer/graph guards, peer
loss and unavailable-vs-empty. Full-six-line future work additionally needs
the exact predicates already mapped above plus real endpoint data for SPG, USC42, VLS and guns;
never substitute local empty collections. Native GUI visuals/input/world behavior remain separate
manual evidence. Do not infer them from source or prior ENG-075 tests.

Manual matrix for any later admitted radar-only candidate: open CD before a 76 response and confirm
the UI says Unknown; exercise both observed true and false; reopen the same loaded CD and verify the
wording/age still says last observed rather than fresh; let the CD unload/reload,
replace the CD at the same coordinates, and cross a world transition; confirm stale Tile state does
not render. Test the real 100 request path while in
range and reject/read nothing outside its existing guard. The four unsupported line families and
SPY line remain scope-notice-only in this first candidate. A later SPY expansion must also verify
terminal-power receipt/default behavior and peer reload. These are proposed future checks, not
results of this report.

## Verification record

Read-only commands used (all completed with exit 0):

- `rg` inventories and focused source/notes reads for the exact archive and current paths listed above.
- Azul JDK 8 `jar tf original/ASM.jar`; `shasum -a 256 original/ASM.jar`.
- Azul JDK 8 `javap -classpath original/ASM.jar -p -c` on `UYK43GUI$CDElement`, both CDElement
  lambda classes, and `NormalNetworkData`; `javap -p -c -v` to resolve invokedynamic bootstrap owners.
- `git diff --check` after writing this report.

No builds, game/EULA operations, archive edits, source/test/resource changes, commits, merges,
pushes or Git-ref changes were made. The active worktree already had unrelated user changes before
this report, including `docs/tasks/ACTIVE.md`, a staged resource deletion, and dirty `sounds.json`
and `mcmod.info`; those remain untouched. Only this report is in this package's write allowlist.
