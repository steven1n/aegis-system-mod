# WP-M2-ARCH-070 — UYQ21 required widget source contract

**Status:** report-only source findings for accepted ADR-011 / ENG-068. This is not implementation,
visual-runtime evidence, or permission to add controls beyond the admitted Entry/Power surfaces.

## Source and verification identity

- Archive: `/Users/akiyama/IdeaProjects/ASM-Recovere`, governed by its evidence-only `AGENTS.md` and
  `MIGRATION_TO_AGENT_ORG.md`.
- Original input: `original/ASM.jar`, SHA256
  `66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`.
- Bytecode tool: Azul JDK 8u502 at
  `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin/javap`.
- Active authority: accepted `ADR-011-uyq21-connected-power-slice.md`, `WP-M2-ENG-068-contract.md`
  (including its primary GUI-window clarification), and reviewed ARCH-066. This report narrows widget
  source evidence; it does not amend any of those contracts.

## Confirmed original presentation

| Surface | Original evidence | Required behavior |
|---|---|---|
| Entry | `decompile_clean/asm/gui/UYQ21SelectModeGui.kt`, constructor and `tick`; `reading_material/gui/UYQ21SelectModeGui.md`; original JAR `UYQ21SelectModeGui.<init>` and `tick` | Root `SimpleContainerGuiElement` is 400×216. `setBackGroundColor(0)` means opaque RGB black: background is drawn because only `-1` means absent, and `glColor3ub(0,0,0)` sets RGB black and the OpenGL three-component color operation supplies alpha 1.0. Preserve literal zero semantics rather than substituting an ARGB interpretation. `NGuiButton(40, (170,106), "Power On")` calls the UYQ21 self-power request; it is visible iff console power is false. `NCustomGuiButtonPower((78,18),(90,9),"Weapon System")` is visible iff power is true. Original Gun/Missile buttons are 80 wide at `(150,131)` and `(150,156)`; their presence is outside this package's controls unless ENG-068 expressly retains original entry behavior. |
| Missile header | `decompile_clean/asm/gui/UYQ21MissileLaunchSetGui.kt` constructor and `UYQ21LaunchSetGuiBase.kt` constructor / `onPowerButton`; `reading_material/gui/UYQ21MissileLaunchSetGui.md` and `UYQ21LaunchSetGuiBase.md` | Header creates the same `NCustomGuiButtonPower` size `(78,18)`, offset `(90,9)`, label `Weapon System`; base Power On is `(40,(170,106))` and only shown in the `Off` state. A bounded unavailable launch body does not justify making any original launch action appear live. |
| Power list | `decompile_clean/asm/gui/UYQ21PowerGui.kt`, constructor, `powerIndexMap`, `initPowerButton`, tick/click methods; `reading_material/gui/UYQ21PowerGui.md`; bytecode constructor/callback | Root is 400×216 and background color is literal 0. Scroll viewport is 325×155 at `(40,36)`. Each original power button is `NCustomGuiButtonOnOff(80,...)`, placed at `x = column×80`, `y = categoryRow×20`; group rows come from original power-category indexing, at most four columns. Close is `NGuiButton(20,(365,6),"×")`. Button action captures the list index then resolves the current client-list member, checks `canChangePower()`, and requests inverse *current* `power`; index/client state is not authorization. The tick path refreshes button state/name and availability from live member state. The 400×216 page also has mode/ACTS radio groups; those controls are not authorized by this widget-only evidence and must stay non-actionable/omitted per ENG-068. |

The only explicit foreground/background widget background setting found on the required Entry and
Power roots is decimal `0`. In both `ContainerGuiElement.drawBackGround` and
`SingleChildGuiElement.drawBackGround`, `-1` suppresses background drawing; any other integer is sent
through RGB extraction to `glColor3ub`. Thus zero selects opaque black (`0xFF000000`); retain the
setter value, do not substitute an ARGB-alpha interpretation.

## Required custom button behavior and assets

### `NGuiButton` — Entry Power On and close

- Texture is vanilla `minecraft:textures/gui/widgets.png` (the `NGuiButton.<clinit>` string is
  `textures/gui/widgets.png`). The renderer uses a 200×20 source region with edge size 4 and top
  source row `46 + hoverState×20`.
- `getHoverState`: disabled `0`, enabled idle `1`, enabled hover `2`. Text defaults to decimal
  `14737632` / `0xFFE0E0E0`; disabled text is `10526880` / `0xFFA0A0A0`; hover text is `16777120` /
  `0xFFFFFFA0`. A nonzero explicit `textColour` overrides those defaults.
- Centered text uses `(width/2, height/2 - 4)` through `KotlinUtil.drawCenteredString$default`
  (`false, 16, null` at the call site). In the helper signature, parameter 6 is `shadow`, parameter 7
  is the default-mask integer; mask bit 16 selects the default `shadow=true`. Therefore NGuiButton
  text is shadowed. There is no width argument or width default in this helper.
- Kotlin synthetic constructor masks: the full `(width,height,offset,text,onClick,mask,marker)` form
  uses bits `4`/`8`/`16` for default origin/empty text/no-op callback. The `(width,offset,text,onClick,
  mask,marker)` form uses bits `2`/`4`/`8` for the same defaults; generated shorter overloads pass
  those masks explicitly.

### `NCustomGuiButtonOnOff` — connected power targets

- Texture is `aegissystemmod:textures/gui/widgets2.png`, source region 200×20, edge 4, source top
  row `hoverState×20`.
- `OnOffButtonBase.getHoverState`: disabled `0`; enabled idle `1`; enabled hover `2`; enabled
  pushed idle `3`; enabled pushed hover `4`. Push adds 2 after the idle/hover state. This button's
  draw path selects text color `0xFFE0E0E0` when enabled, `0xFFA0A0A0` when disabled, and
  `Tool.intCollar(255,90,90,255) = 0xFF5A5AFF` while pushed. Centering is `(w/2,h/2-4)`, shadow
  true: its `KotlinUtil.drawCenteredString$default(..., false, 16, null)` call also sets the shadow
  default through mask bit 16. There is no width argument/default in that helper.
- Synthetic constructor default mask for `(width,height,offset,text,onClick,mask,marker)` uses bits
  `2`/`4`/`8`/`16` for height 20/origin/empty text/no-op callback.
- JAR contains `assets/aegissystemmod/textures/gui/widgets2.png`. Current shipped counterpart
  `/Users/akiyama/IdeaProjects/Aegis-System-Mod/src/main/resources/assets/asm/textures/gui/widgets2.png`
  compared byte-for-byte equal (`cmp` exit 0). This establishes that existing asset only; do not
  retarget or rewrite it.

### `NCustomGuiButtonPower` — Weapon System link

- This is a separate flat GL button, not the OnOff textured button. It draws a filled quad and 1px
  outline (line width scaled by `GuiElement.guiScale`), then centered text `(w/2,h/2-4)`, shadow
  false. It has no `push` property and does not use `widgets2.png`.
- Exact `<clinit>` arrays, indexed by its hover state (`0` disabled, `1` idle, `2` hover):

  | Index | `colors` via `Color(int).getRGB()` | `edgeColors` via `Color(int).getRGB()` |
  |---:|---:|---:|
  | 0 | `0xFF000000` (source int 0; alpha 255 from `java.awt.Color(int)`) | `0xFF808080` (8421504) |
  | 1 | `0xFFF3F3F3` (15987699) | `0xFF6680FF` (6717695) |
  | 2 | `0xFFFFFFFF` (16777215) | `0xFF80A6E6` (8431334) |
  | 3 | `0xFFCCCCCC` (13421772) | `0xFF6680FF` (6717695) |
  | 4 | `0xFFE6E6E6` (15132390) | `0xFF80A6E6` (8431334) |

- All five entries are preserved here because they are the literal original arrays; only indices
  0–2 are reachable through this class's `getHoverState`. Fixed text is `new Color(100,140,255,255)`
  = `0xFF648CFF`. `GLTool.glColorARGB` interprets bits as `AARRGGBB`, so the black fill at index 0
  is fully opaque; it is not a transparent disabled fill.
- Unlike the textured buttons, this class calls the non-default
  `KotlinUtil.drawCenteredString(..., false)` overload. Its text shadow is explicitly false.
- Synthetic constructor default mask for `(size,offset,text,onClick,mask,marker)` uses bits
  `2`/`4`/`8` for origin/empty text/no-op callback.

## Scroll and nine-slice drawing

`ScrollGuiElement(Vec2D(325,155))` defaults, confirmed from constructor bytecode:

- `scrollSpeed = 0.01`, `scrollBarWidth = 5.0`, separator color `13421772` (auto-alpha =>
  `0xFFCCCCCC`), bar color `8947848` (auto-alpha => `0xFF888888`).
- Wheel handler uses the raw signed Minecraft `Mouse.getDWheel()` integer as `length`, updates
  `child.offset.y += length × 0.01`, and clamps to `0` through `-(child.height - viewport.height)`.
- Scissor-equivalent is stencil clipping: child content is clipped to `(0,0)` through
  `(viewport.width - 5, viewport.height)`; the bar occupies the rightmost 5 px. Drag stores the
  pointer's relative position within the current thumb; clicking elsewhere in the bar centers the
  thumb at that point, and drag movement clamps normalized travel to `[0,1]`. Mouse-up clears drag
  state to NaN.
- Default-size child content is viewport-sized and auto-expands from children. The thumb ratio is
  `min(viewport.height / child.height, 1)`; top ratio is derived from the negative child offset.

`EdgeReactRenderer` source appears to decompile its range loops in descending order. This is a
decompiler rendering defect, not original reverse traversal. Original JDK 8 bytecode confirms:

- `draw(TextureManager)`: x index initialized at bytecode 28–29; x loop condition at 43–46 exits
  when `xi >= valuesX.size/2`, and increments at 236–239. Inner y loop similarly exits at 124–128
  when `yi >= valuesY.size/2`, increments at 225–228. Both loops therefore traverse `0..last`.
- `calcValues(...)`: indices initialized by `getFirst/getLast` at 37–60; test at 62–66 exits when
  `i > last`; increment at 261–264. This is forward traversal too.
- `calcSizes(...)`: segment count is `ceil(size/segmentInterior)`; for ≤2 segments it splits the
  requested dimension into `ceil(size/2)-1` and `floor(size/2)-1`; for larger counts it emits
  segment-size-minus-one entries, then replaces the middle variable segment with the remainder
  minus one. `calcValues` pairs each source start offset with `size-minus-one`, using edge source
  starts for first/last segments and `edgeStart` for middle segments. `draw` adds one to each stored
  byte width/height and calls `GLTool.drawTexturedModalRect` at accumulated destination/source
  coordinates. For the required button constructors the source grid is 200×20 and symmetric edge
  thickness is 4.
- `javap -v` shows each Kotlin indy operation bootstrapped through
  `CallSite_ASM.m(Lookup,String,MethodType,int,Class,MethodType,String)`; bootstrap args identify
  `Math.ceil/floor`, `UByte`/`UByteArray`, array indices/get/set, and the actual GL calls. These are
  not evidence of loop direction; the branch/increment offsets above settle it.
- `KotlinUtil.drawCenteredString$default` descriptor is
  `(FontRenderer,String,double,double,int,boolean,int,Object)void`. JDK 8 bytecode offsets 0–9 test
  local slot 8 with mask `16` and write `iconst_1` into local slot 7 (the actual boolean `shadow`);
  offsets 11–20 pass slot 7 to `drawCenteredString`. The declared helper is
  `FontRenderer.drawCenteredString(string,centerX,y,color,shadow=true)` (`KotlinUtil.kt:271–275`),
  so the source call's placeholder `false` is replaced with `true` by the mask. The Power link uses
  the ordinary non-default overload with `false`, so its text is not shadowed.

## Bytecode checks and method map

All commands below were run from the archive root and exited 0; original JAR SHA matched above.

```text
J=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home/bin/javap
shasum -a 256 original/ASM.jar
$J -classpath original/ASM.jar -p -c -v com.gitlab.minecraft_defense_force.asm.gui.newGui.EdgeReactRenderer
$J -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.gui.newGui.ScrollGuiElement
$J -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.gui.newGui.buttons.NGuiButton
$J -classpath original/ASM.jar -p -c -v com.gitlab.minecraft_defense_force.asm.gui.newGui.buttons.NCustomGuiButtonPower
$J -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.gui.newGui.buttons.NCustomGuiButtonPower$Companion
$J -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.gui.newGui.buttons.NCustomGuiButtonOnOff
$J -classpath original/ASM.jar -p -c -s com.gitlab.minecraft_defense_force.asm.toolStruct.KotlinUtil
$J -classpath original/ASM.jar -p -c com.gitlab.minecraft_defense_force.asm.toolStruct.Tool
jar tf original/ASM.jar
cmp -s <(unzip -p original/ASM.jar assets/aegissystemmod/textures/gui/widgets2.png) \
  /Users/akiyama/IdeaProjects/Aegis-System-Mod/src/main/resources/assets/asm/textures/gui/widgets2.png
```

Source/method map for the implementation owner:

- Entry power visibility and dimensions: `decompile_clean/asm/gui/UYQ21SelectModeGui.kt` constructor,
  `tick`, `onPowerButton`; study note `reading_material/gui/UYQ21SelectModeGui.md`.
- Missile header and inherited Power On: `decompile_clean/asm/gui/UYQ21MissileLaunchSetGui.kt`
  constructor; `decompile_clean/asm/gui/UYQ21LaunchSetGuiBase.kt` constructor, `onPowerButton`,
  `onChangeState`; study notes `reading_material/gui/UYQ21MissileLaunchSetGui.md` and
  `reading_material/gui/UYQ21LaunchSetGuiBase.md`.
- Power list: `decompile_clean/asm/gui/UYQ21PowerGui.kt` constructor, `powerIndexMap`,
  `initPowerButton`, `tick`, `clickPowerButton`; callback
  `decompile_clean/asm/gui/UYQ21PowerGui$$special$$inlined$apply$lambda$3.kt`; study note
  `reading_material/gui/UYQ21PowerGui.md`.
- Draw/input: `decompile_clean/asm/gui/newGui/{GuiContainerGuiElement,ContainerGuiElement,
  SingleChildGuiElement,SimpleContainerGuiElement,ScrollGuiElement,EdgeReactRenderer}.kt`,
  `.../buttons/{NGuiButtonBase,NGuiButton,NCustomGuiButtonOnOff,NCustomGuiButtonPower}.kt`,
  `decompile_clean/asm/toolStruct/{GLTool,KotlinUtil,Tool}.kt`; focused notes are under
  `reading_material/gui__newGui/` for `GuiContainerGuiElement`, `SimpleContainerGuiElement`,
  `ScrollGuiElement`, `EdgeReactRenderer`, and `OnOffButtonBase`.

## Current adapter comparison and narrow adaptation map

Read-only current comparison: `Aegis-System-Mod/src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt`
and `TileModeContainer.kt`. Current mode screens use Forge `GuiContainer`, ordinary vanilla
`GuiButton`, a 248×210 root, 108×20 mode controls, and a 222×20 local power control. They do not
provide the original 400×216 composition, `NCustomGuiButtonPower` palette/drawing, pushed `OnOff`
state, texture atlas, category-row layout, raw-wheel scroll speed, 5px bar, or stencil clipping.
The current color-filled panel is not the original button palette. Existing wrappers are safe
Forge/container patterns; they are not evidence of visual equivalence.

For the frozen ENG-068 implementation, the narrow adapter boundary is:

1. Keep the existing Forge `GuiContainer`/single server `UYQ21PowerContainer` and window lifecycle.
   Entry and Power may be local views of that same admitted server container as ENG-068 specifies;
   widget callbacks must not open a second client GUI/container.
2. Port only source-backed layout and controls used by the admitted Entry/Power views: 400×216 root,
   literal background integer 0, required 40×20 Power On, 78×18 Weapon System, 80×20 OnOff power
   controls, 325×155 scroll viewport and 20×20 close. Use the existing current `GuiButton`/Forge
   drawing methods as input/lifecycle seam; reproduce custom drawing/palette/state only in those
   exact controls if the work package's file ownership and client boundary permit.
3. Port the scroll math, raw wheel scaling, drag mapping and clip rectangle only for the one power
   list. Do not transplant `GuiContainerGuiElement`, controller/event DSL, radio groups, toast,
   launch list, PPI, or a general widget framework.
4. Keep the client power list a display/request view. Click closures may select a currently displayed
   member, but the already accepted 69/71 server session, live graph, target identity, and security
   policy remain authoritative. The historical list index is not a wire identifier.

Static source/JAR study does not verify Forge draw transform, GL state restoration, appearance at a
particular scale, wheel hardware behavior, or user interaction. Those remain runtime/manual evidence
for the later package and are not reported PASS here.

## Disposition

**CONFIRMED:** listed constants, geometry, texture identities, button states/colors, background
integer behavior, scroll defaults/input/clipping, and forward renderer loops from source plus original
JDK 8 bytecode. `widgets2.png` is byte-identical in the current shipped resource.

**INFERENCE / implementation constraint:** the narrow adapter map follows accepted ADR-011/ENG-068;
it is not a standalone authorization to broaden their UI or control inventory.

**NOT RUN:** build/tests, live GUI/GL rendering, mouse-wheel device test, client/server interaction,
game launch, or EULA/runtime acceptance.
