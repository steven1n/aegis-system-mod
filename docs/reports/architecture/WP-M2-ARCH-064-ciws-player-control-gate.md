# WP-M2-ARCH-064 — Original CIWS player power-control entry

## Initial disposition — investigation complete, BLOCKED USER for next scope

2026-10-06, primary Architecture read-only investigation after Ammo product acceptance. No code,
GUI ID/policy/NBT/resource/lifecycle or original reference was changed. Current accepted catalog
32/50logical/34stacks. Recovering a readable projectile method does not prove a reachable working
weapon; the original player-control path is a separate dependency and cannot be invented in coding.

## Confirmed original route versus autonomous firing

- Original BlockCIWSBlock1B.onBlockActivated (`decompile_clean/asm/weapon/ciwsBlock1B/
  BlockCIWSBlock1B.kt:44-77`, studied Block note) looks up CIWS Tile, calls addBullet for held stack,
  displays ready-round count only on server, returns actual addBullet result. It has no local power
  toggle, GUI open or 'empty-hand ON' branch. Constructor/default power is false (ARCH056).
- Original human-client Power69 callers were inventoried across the clean source. CIWS is a
  generic controlled-power member reached through UYQ21PowerGui, not the naval-gun-specific
  UYQ21GunLaunchSetGui (the latter targets TileNavalGun). Other original radar/recording/selection
  GUI callers are not evidence of a direct CIWS control screen. Server Power synchronization and
  RPower reads are not human input paths.
- UYQ21PowerGui constructor uses `tileR.tileCD` then `tileCD.listPower`, creates per-IPowerControlled-
  ByUser buttons and installs indexed click callback. `clickPowerButton(index)` original JAR0-64:
  powers[index].second→canChangePower→new PowerMessage(power,!power.power)→sendPacketServer.
  Matching deliberate note: reading_material/gui/UYQ21PowerGui.md (constructor and click method).
- C&D getListPower NORMAL branch original JAR36-120 traverses its PortsContainer graph, filters
  IPowerControlledByUser members and returns a list. SourceCFR at TileUYK43_CD.kt1758+ is malformed
  (`void`/CallSite) but exact bytecode proves iteration/filter. This is **not** a simple use of
  NormalNetworkData.listCIWS: that separate getter exists but is not this normal power-list owner.
  Original structural CIWS→White UYK44CIWS→Gray WCS→C&D route supplies reachable controlled nodes;
  UYQ21's RadarViewer/ADS-to-CD route supplies the screen's network owner. Exact callbacks/bridge
  types remain ARCH056 evidence, no rewrite authorization.
- Original GuiHandler client Power case JAR457-540 constructs UYQ21PowerGui only after a
  `TileUYQ21` check; source GuiHandler.kt216+ and matching studied note agree. Bare IPower interface
  or registered Power69 message does not open a screen. Original UYQ21 also owns seat/mode/
  persistence/GUI/runtime dependencies (BO039/ARCH042); those need full bounded study, not a prop.
- Once power has been set, original CIWS server acquisition/three-shot loop does **not** require
  continued Cable/WCS connection or aim-ready state (ARCH056 original update gates). Power input
  network reachability and autonomous firing prerequisite must not be conflated. Preserve source
  targeting/spread unless user explicitly accepts a behavior change; no hidden new fire gate.

## GUI ID and current reachability incompatibility

Original GuiId.<clinit> bytecode164-174 constructs `Power` with ordinal8 but **id9**. Current
GuiId.kt exposes `id=ordinal`, hence Power8, UYK43=9 and UYK44=10. Current9/10 are exercised/
accepted console routes. Restoring original Power9 numerically would collide with current UYK43;
do not renumber the table or break accepted consoles inside a GUI restoration. A future ADR must
explicitly preserve current stable console contracts and select the compatible new Power mapping.

Current ASMGuiHandler has only UYK43/44 server/client factories and rejects other reserved routes;
TileModeSelectionGui's power button targets its own console Tile. It is not a registered CIWS or
UYQ21 power interface. RadarPowerInteraction implements current physical-radar right-click power,
but calling it from CIWS would add a new interaction not in original BlockCIWS. The current bridge/
WCS fields are insufficient for the original full control graph, and UYQ21/its GUI are unregistered/
unmigrated. A CIWS display/model or 'power packet exists' claim therefore cannot qualify player use.

Power69 currently has guarded server mutation/thread/permission/capability and bounded nearby-
target validation in ServerPacketSecurity/PowerMessage. Restoring a remote console needs a named
authenticated active-container/connected-target scope decision; do not broadly relax distance or
trust a client-supplied list. Current GUI spec also forbids functional-looking unsupported pages.

## Two bounded directions (neither implementation admitted)

1. **Original-control-first — recommended under source-first rules.** Prepare a coupled bounded
   UYQ21/RadarViewer/ADS-CD/connected controlled-power page contract before exposing CIWS, including
   exact Block/Tile/seat/GUI IDs/NBT/API/permission/lifecycle/real model and cleanup. Preserve current
   9/10 console GUI contracts, explicitly map Power page in the ADR. No fake unsupported gun/missile/
   ACTS controls; a page only enters acceptance with real supported backend. Then finish CIWS's
   bullet/server-owned effects/sync/tickets/particles/audio contract and independent source QA.
   Larger scope, but no invented local CIWS switch.
2. **Explicit compatibility interaction exception.** If USER prefers smaller independent CIWS,
   authorize a specified local power interaction (for example sneak+empty-hand right-click) under
   server validation, preserving ammo activation and original standalone firing rules. This is a
   deliberate new input path—not original clean-source behavior—and requires named user/ADR
   exception before code. It does not waive projectile, entity/packet/NBT/lifecycle/resource gates.

Root's recommendation is option1. User must choose this larger original route or explicitly permit
option2; ordinary continuation is not permission to invent the switch. After selection, primary
freezes a Proposed ADR and exact source/test work packages; no undisclosed registry/API/protocol
choice is made here. Protected user sounds.json/mcmod/cfg remain excluded. Audio integration still
requires exact separate resource review/authority, not folding existing user changes into code.

## Verification and limits

Primary read root/local GUI/network rules, specs, ADR002/003/010, ARCH056/058/063; exact original
Block/Tile/source/notes, UYQ21PowerGui constructor/click note, GuiHandler/GuiId and C&D power getter,
whole-source PowerMessage callsites and current GUI/guard/radar interaction. JDK8 javap-p-c on
original UYQ21PowerGui.clickPowerButton, GuiHandler Power factory, GuiId initializer and C&D
getListPower confirms named paths/offsets. Source GUI loops are not treated as executable when
decompiler shape is invalid. A full UYQ21/seat/all-GUI input audit and actual powered-CIWS original
game session remain NOT RUN; this identifies proven entry and current gates, not UI runtime PASS.
Document diffcheck only writes; no Mod/test/game/EULA/remote work or new CIWS source acceptance.

## Direction selection — 2026-10-06

USER `1` chooses original-control-first option1 after the two-option handoff. LocalCIWS switch
exception is not authorized. ARCH064 direction decision complete; primary prepares ARCH065 runtime/
seat and ARCH066 originalPowerGUI/security contract then ProposedADR011 for named new registry/
NBT/GUI/API/packet/lifecycle/admission. This selects sequence, not unseen exact surfaces/code.
Current32/50/34 acceptance/source unchanged; no sourcewriter/game/EULA/resource/remoteGO.

## Subsequent precision — ARCH065/066 review

Generic Power is proven on the original null-mode selection and ADS-selected Missile page, not
the WCS-only auto-Gun page. Do not infer player reachability solely from C&D CIWS graph membership.
Proposed ADR011 first restores a restricted ADS/radar power outcome with an explicit partial-entry
exception; it does not complete the later CIWS control route. Original seat persistence/arrival
gaps and two current IPower types also require named adaptations. Original direction remains;
new exact surfaces await USER and no production was changed.
