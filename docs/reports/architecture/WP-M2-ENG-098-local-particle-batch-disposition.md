# ENG098 — Local original particle batch-safety disposition

- Primary architecture review2026-10-09; necessary client-only compatibility glue under Accepted
  ADR017's original particle/GL exception-cleanup criterion. No extra files/public API/shared
  renderer changes, no new thread/event/resource/product behavior, no native PASS.
- Exact cached Forge1614 EffectRenderer.renderParticles starts one Tessellator quad batch per
  layer, calls each particle.renderParticle, then draws the layer. Thus restoring blend/texture
  before the layer draw can erase a particle's intended state; simply leaving it changed leaks to
  other particles. Original CustomParticleBase/Smoke binds particle atlas inside layer2; DarkSmoke
  chooses the fire sprite each render and emits additive vertices in layer1.
- Approved local adaptation within already-owned CIWSFireParticles.kt: flush prior caller batch,
  capture required GL attributes, start own batch, apply original texture/blend, emit original
  geometry/color/brightness, draw own batch, restore caller GL binding/blend, restart caller quad
  batch. Smoke needs texture isolation just as DarkSmoke needs additive isolation.
- Exception cleanup must close any still-open own batch BEFORE restarting caller batch; do not
  unconditionally call startDrawingQuads while own batch is still drawing (Already tessellating).
  Preserve original exception and attach cleanup failures; restore GL in finally and leave exactly
  one caller batch active where the vanilla callback contract requires one. No nested shared-helper
  refactor or global EffectRenderer override is authorized. Bytecode confirms Tessellator.draw marks
  its batch not drawing before its GL submission; local state tracking must reflect that ordering.
- Particle constructor/randomness/death-height/brightness/UV/source lifetime semantics remain
  original. This batch glue is not permission to simplify original dynamics. Native GL/F3T/batch/
  visual/performance still require separately authorized observation; source/test seams cannot
  establish them. Independent QA099 must inspect successful and throwing cleanup paths.
