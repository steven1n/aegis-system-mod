# WP-M2-ENG-119 — Original Cable metadata accessor repair

- **Status / owner:** READY after primary bounded architecture review2026-10-10;
  sole scoped Implementation GPT-6 Sol/high; distinct QA120 follows.
- **Objective / subsystem:** correct KI022 loaded Cable kind via original Forge getter, not raw
  uninitialized metadata cache. Preserve saved Black2 and Gray connectivity without world rewiring.
- **Dependencies:** ARCH118a3cc578 real-save/source/bytecode/core reproduction; USER continuing
  serious-defect repair and confirmed failedQA117; existing accepted Cable/restoration/ADR020 scope.

## Architecture disposition

Primary reviewed actualsave registry/metadata/hash findings and exact default-ctor reproduction,
then independently checked original `TileCable$cableKind$2` bootstrap3: target TileCable,
`()I`, `func_145832_p` (Forge getBlockMetadata). Currentcompiled `kind` uses GETFIELD at14.
Replacing the field read with the existing accessor restores original semantics. No public API,
dependency ownership, NBT/key/registry/metadataordinal/wire/security/thread/phase/GUI authority
change is required; this is within admitted source-faithful restoration, not another product ADR.
Do not transplant original permanent lazy-kind cache or redesign all metadata/lifecycle owners.
The actual live native objects remain uncaptured; source/control evidence is not USER acceptance.

## READ FIRST / original mapping

Root/currentrules/board/build/issues, nearest rules, Cable/Forge/networking specs, ADR002/003/005/
011/012/020, ARCH118 fullreport andactualdiagnostic; readonly
`ASM-Recovere/decompile_clean/asm/block/cable/TileCable.kt:29-60`, studied
`reading_material/block__cable/TileCable.md:12-31`, original ASM.jar lambda bytecode; local
Forge TileEntity ctor/read/getter/Chunk/Anvil bytecode. Preserve prior43/424+failedQA117 evidence.

## Exact SCOPE and file ownership — sole author

1. `src/main/kotlin/mil/usn/asm/cable/CableNetwork.kt` — ONLY `TileCable.kind`: when no detachedKind
   and World attached, explicitly call `getBlockMetadata()` rather than Kotlin raw `blockMetadata`
   field. Keep existing detachedKind override and safe no-World/invalid metadata White fallback.
   No other topology/lifecycle/member API changes.
2. `src/test/kotlin/mil/usn/asm/diagnostics/KI022NativeLoadDiagnosticTest.kt` — replace defect
   characterization with positive cold-load regression; preserve failure evidence in ARCH118/Git.
   Use real saved coordinates/NBT mode0/power1, default Cable constructors, cold -1 cache before
   first getter, actualWorldBlack2, production SidedParts topology with no manual priming/Connection.
   Assert exact UYQ→ADS/CD→ADS/console.tileCD; original setModeWithConnecting becomes Missile.
3. NEW `src/test/kotlin/mil/usn/asm/cable/CableMetadataLoadTest.kt` — cold NBT default constructor
   all three metadata values/signals, no-World and detached override controls, invalid input fallback,
   metadata invalidation hook and unload/new-instance reload without explicit getter priming.
4. NEW `docs/reports/engineering/WP-M2-ENG-119-cable-metadata-repair.md` — method/adaptation map,
   RED/GREEN/results/criterion/limits. Primary alone updates shared docs.

## DO NOT CHANGE

Other source/tests, CableKind/SignalKind values, renderer/items/assets/icons/rotation, snapshots/
Packets/GUI/seat/Power/S35/99/ADR020, registration/NBT/block metadata values, shared tick/world/Tile
base lifecycle, archive/decompile_clean, usercfg/mcmod/sounds, saves/config/EULA/remotes/reset/oldtrees.
No game/server launch or save/wiring operation. Another source path or contract change stops.

## ACCEPTANCE CRITERIA / VERIFY

- New positive test is RED on pre-fix code and GREEN after accessor restoration; record actual logs.
- Black2/default cold Anvil-like restore creates exact real-save Gray path and eligible original
  ADS-only mode selection, not detached-kind/manual connection shortcut. White negative remains
  disconnected; Gray and Black carry existing signals only. No new pointer/schema/mode meaning.
- Fresh reload/invalidation uses current metadata; no-World/detached/invalid fallback unchanged.
- ExistingCable/topology/ports/metadataicons/Power/security/UYK/Nora/snapshot regressions pass,
  onlyoneproductiongetter affected; common bytecode contains getter call in World-attached branch.

ExplicitAzulJDK8 `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.

```sh
./gradlew test --tests mil.usn.asm.cable.CableMetadataLoadTest --tests mil.usn.asm.diagnostics.KI022NativeLoadDiagnosticTest --tests mil.usn.asm.cable.CableTest --tests mil.usn.asm.cable.serializer.CableStateCodecTest --tests mil.usn.asm.machineI.uyq21.UYQ21RuntimeTest --tests mil.usn.asm.network.UYQ21PowerSecurityTest --no-daemon
./gradlew clean test assemble --no-daemon
```

First confirm existingCableTest exactname; if no suchclass use actual established Cable suites
and record final focused command, no invented result. Preserve RED/focusedXML beforeclean;
record actualtotals/exits/tasks/JDK/JARhashes/diffcheck. Distinct QA120 fresh frozen-source repeat
plus originalcurrentgetterbytecode/state/protectedresource review. Native same-save menu/full
restart/seat/GUI/ADS/packet/live-state/performance remains NOTRUN until newUSER handoff authority.

## REPORT

Exact frozen SHA/paths, original-method + ARCH118 mapping, RED→GREEN input/cache/route controls,
actual XML/log/exit/hash, oldfailure history and unresolvednative limits. Commit only four owned
paths; no merge/push/game byauthor. Stop for primary on scope/evidence/API/lifecycle/compatibility gates.
