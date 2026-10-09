# WP-M2-ENG-101 — Restore original CIWS Smoke texture-index override

Status: author implementation and JDK 8 self-verification complete; candidate is frozen for independent QA102. This is not independent QA102 or native runtime acceptance.

## Scope and source mapping

Base: clean ENG098-R3 source `a33fdd3775a01ed06356c65463b6c9f7b882472a`. Only the existing
`CIWSFireParticles.kt`, its owned `CIWSPresentationTest.kt`, and this report are in scope. No
FX layer, Smoke dynamics, physics, wire/NBT/registry, assets, or shared render code changed.

Original behavior is `ASM-Recovere/decompile_clean/asm/particle/CustomParticleSmoke.kt`, method
`func_70536_a(index)`, source SHA-256
`b384ff097a8cc9561c3555bd02daeb46e70268f66fbc69ed69a9a308d367c87f`. The corresponding class
in read-only `original/ASM.jar` (SHA-256
`66f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8`) has `func_70536_a(int)`
bytecode offsets 0–16: direct `field_94054_b = index % 16` and
`field_94055_c = index / 16`. The original Smoke also returns layer 2 and calls this override from
its per-tick `onUpdate` frame selection.

The installed Forge 1.7.10 `EntityFX.setParticleTextureIndex(int)` is guarded by
`getFXLayer() == 0`; at bytecode offsets 0–17 it throws `RuntimeException("Invalid call to
Particle.setMiscTex")` for a layer-2 particle, then writes the same modulo/division fields. The
device-local nested `CIWSFireParticles.Smoke` now restores the original direct field override while
retaining layer 2 and its existing update path. No catch, layer change, or effect removal was added.

## Regression and verification

The regression was first run against the unchanged `a33fdd3` production source. Both actual nested
Smoke tests failed with the launch-crash exception: one invokes the layer-2 texture-index setter
with index 23 and checks both atlas coordinates; the other invokes Smoke's real `onUpdate` and
checks the selected frame. The pre-fix focused result was exit 1, 1 suite / 3 tests / 2 failures / 0
errors; the untouched asset test passed. Gradle reported 12 actionable tasks (2 executed, 10
up-to-date). Preserved evidence: XML `/tmp/wp-m2-eng-101-smoke-red.tIh8pl` and full log
`/tmp/wp-m2-eng-101-smoke-red.log`.

After the override, Azul JDK 8.0.502 focused CIWS tests passed with exit 0: 9 suites / 17 tests /
0 skipped / 0 failures / 0 errors; Gradle reported 12 actionable tasks (3 executed, 9 up-to-date).
The command was:

```sh
./gradlew test --no-daemon --tests 'mil.usn.asm.weapon.ciwsBlock1B.*' --tests 'mil.usn.asm.weapon.ciwsBlock1B.CIWSPresentationTest'
```

Focused XML was saved before the clean build at `/tmp/wp-m2-eng-101-smoke-green.CedHas`.
The focused tests instantiate the actual private nested Smoke class, assert layer 2, invoke the
texture-index setter at an index crossing into row 1, and execute `onUpdate` to exercise its live
frame selection. A `TextureManager` is minimally allocated with JDK Unsafe solely to satisfy the
Smoke constructor; setter/update do not read it. This is a headless-only construction seam, not
texture binding or GL validation, and the tests exercise actual particle methods rather than only
layer/index constants.

The clean `./gradlew clean test assemble --no-daemon` gate completed with exit 0 using Azul JDK
8.0.502. Gradle reported 20 actionable tasks (15 executed, 5 up-to-date); XML totals were 82
suites, 397 tests, 0 skipped, 0 failures, 0 errors; XML was preserved at
`/tmp/wp-m2-eng-101-smoke-full.QzIw85`. `git diff --check` passed. Artifact SHA-256:
dev JAR `8b2a631e7263646dc06037b5ce27e631c02098cb3f52d68cb7f6d2c9a6406129`; reobfuscated JAR
`f33f9e59e11221ac33b3e006b98637e58acbcc14108812a10f921cba3e6e8703`; sources JAR
`d6b430c7d50ae50ac90f3f1e67310f04cd4837a765736f0508dd45fd5e0a2e6b`.

Native/client runtime replay, render-layer GL state, visual parity, F3T, and independent QA102 remain
NOT RUN. The prior QA100 crash/save evidence and report remain untouched; this author repair does
not turn the failed runtime into a PASS. The QA100 retained run evidence lives in its QA runner and
was not modified by this task.

## Acceptance status

| Check | Author evidence | Result |
|---|---|---|
| Original override mapping | Clean source + original ASM bytecode; direct `% 16` and `/ 16` assignments | PASS |
| Old-source regression | Actual nested Smoke setter and `onUpdate` both reproduce layer-0 guard exception | RED reproduced |
| Restored override | Same Smoke paths pass; layer remains 2 and frame/index fields are asserted | PASS focused |
| Full JDK 8 build / source freeze | `clean test assemble` exit 0; 82 suites / 397 tests; zero skips/failures/errors | PASS author gate |
| Native crash replay / visual and GL matrix | No client launched in this author task | NOT RUN |

Current CIWS particle source SHA-256: `f6014cd6d1f70d1763251270659865ceba3d597b5a273836527ad158bf78c35e`.
