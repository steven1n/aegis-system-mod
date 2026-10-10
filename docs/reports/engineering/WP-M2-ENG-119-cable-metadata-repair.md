# WP-M2-ENG-119 — Cold-loaded Cable metadata accessor repair

Status: implementation self-check complete; independent QA120 and user native retest pending.
Frozen source/test commit: `c8deeeda013b4198936498f7fc20fe9946a50fa6` (base `768f55a`).
Owned source/test paths: `CableNetwork.kt` (`TileCable.kind` getter only),
`KI022NativeLoadDiagnosticTest.kt`, and new `CableMetadataLoadTest.kt`.

## Evidence and adaptation

ARCH118's read-only real-save inspection identified Black metadata `2` at Cable
`(1160,56,-174)` and `(1162,56,-174)`, beside the UYQ console
`(1160,57,-174)`, ADS `(1161,56,-174)`, and CD `(1163,56,-174)`.
The saved console has mode `0` and power `1`. Its exact saved runtime objects
remain uncaptured. The previous default-ctor headless reconstruction and
failed QA117/user native check established that the earlier rejoin repair was
insufficient; this change does not relabel those results as passing.

The original archive `decompile_clean/asm/block/cable/TileCable.kt:29-60`
shows the `cableKind` lazy lambda comparing each `CableKind.meta` with
`TileCable.this.func_145832_p()`. ARCH118 independently identified that
bootstrap-3 method as Forge `TileEntity.getBlockMetadata()`. In the local Forge
bytecode, the constructor initializes `blockMetadata=-1`; `getBlockMetadata()`
reads World metadata into that cache only when it is `-1`, and
`updateContainingBlockInfo()` resets it to `-1`. Pre-fix compiled `getKind()`
read the raw field, so a cold saved Black2 Cable looked White. The one-line
semantic change invokes `getBlockMetadata()` when a World is attached, while
keeping detached-kind precedence and no-World/invalid-ordinal White fallback.
No permanent lazy-kind cache, metadata schema, packet, lifecycle, topology, or
public API change was made.

Post-fix compiled `TileCable.getKind()` has `GETFIELD worldObj` followed by
World-present `INVOKEVIRTUAL getBlockMetadata:()I` at bytecode offset 25; it
does not use `GETFIELD blockMetadata` as the kind source. The early detached
branch and White out-of-range branch remain.

## RED → GREEN self-check

All runs used `JAVA_HOME=/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`
and prepended its `bin` to `PATH`, with `--no-daemon`. The existing
`mil.usn.asm.cable.CableTest` class was confirmed before using the contract's
exact focused command. Logs/XML were preserved under `/tmp/WP-M2-ENG-119-*`
before the clean build. These are local self-check artifacts, not committed QA.

| Run | Command | XML/result | Tasks |
| --- | --- | --- | --- |
| Pre-fix RED | Contract focused `test --tests` selection | 45 tests, 3 failures, 0 errors/skips; exit 1 | 12 actionable, 11 executed/1 up-to-date |
| Final focused GREEN | Same exact selection after accessor and White control | 45 tests, 0 failures/errors/skips; exit 0 | 12 actionable, 2 executed/10 up-to-date |
| Final clean full | `./gradlew clean test assemble --no-daemon` | 91 XML suites, 428 tests, 0 failures/errors/skips; exit 0, `BUILD SUCCESSFUL in 1m 27s` | 20 actionable, 15 executed/5 up-to-date |

The RED failures were: cold White0 getter left cache `-1` instead of loading
`0`; a Black2 getter returned White after reload; and the exact saved-route
test saw White rather than Black. Post-fix, a default-constructed/NBT-loaded
Black2 pair starts with `blockMetadata=-1`, resolves Black without manual
priming, and the production `SidedParts(Side.SERVER)` rebuild links
UYQ→ADS, CD→ADS, and `console.tileCD===cd`; original
`setModeWithConnecting()` selects Missile. Changing both Cable metadata values
to White, invoking the actual invalidation hook, and rebuilding disconnects
the Gray route. The new focused suite also covers all three metadata ordinals
and carried-signal sets, no-World/detached override, invalid ordinals, cache
invalidation, and unload/new-instance reload. No test constructs a connection
manually for the saved-route assertion.

Final assembled artifact SHA-256:
`build/libs/Aegis-System-Mod-0.0.jar` =
`8ec0365755c8a30819e2d8770e322efdeb06e89f25080a8e8f83e658d2eedb20`.
The dev JAR SHA-256 was
`36975c8ebd1c71e8ee7ef8c9460bdc94f40768e427ccda15d22a4eb4fe083a65`;
sources JAR SHA-256 was
`c95aba223a089854e06e143d8cb514b0d0536d528078d91148c9d5608d68c38e`.
`git diff --check` passed. Only the three owned source/test paths are in the
source commit; this report is the fourth owned path.

## Limits and handoff

The headless World fixture reproduces saved coordinates, metadata, NBT, and
the production server graph rebuild; it is not a native same-save observation.
No game/server was launched, no save/config/EULA/resource was changed, and no
GUI, seat, packet, full restart, performance, or live Tile-state result is
claimed. QA120 must independently repeat the frozen-source checks; user native
same-save acceptance remains **NOT RUN** after this repair. No merge or push
was performed by Engineering.
