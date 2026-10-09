# Rendering and Model Department Rules

Read root `AGENTS.md`, `ARCHITECTURE.md`, and `docs/specifications/rendering.md`.

- OpenGL calls and display-list creation/deletion occur only on the client render thread.
- Resource reload must dispose GL caches and leave models safe for lazy rebuild.
- Preserve GL state isolation and normalized lowercase `asm:` resource paths.
- ADR-018/user naming exception: model filenames use exact uppercase designation tokens from
  `docs/model-migration/names.json`; namespace and texture paths remain lowercase. Preserve this
  case in cache/load calls. OBJ migration keeps existing GL/reload owners and per-corner data;
  do not use native Forge Face rendering that discards normals or alters UVs.
- Update full-asset parse/decode and expected-group tests when assets/contracts change.
- Keep handheld, inventory, and dropped items on original texture icons; no new 3D item renderer.
- Restore remaining OBJ renderers with their owning runtime; do not create detached shells.
- ADR-019 alone admits six user-requested textureless missile exhibit Blocks; keep their separate
  display labels/identities and no business claims. ASTER input assets stay read-only; all repeated
  group sections must render. This does not admit 3D item renderers or other showcase shells.
- Lighting/emissive work is blocked until `WP-M1-ARCH-001` defines the state contract.
- New background loading, renderer API, texture layout, or cache lifecycle needs architect review.

Verification includes JDK 8 model tests, the project test suite, clean assemble, and the runtime visual
matrix named by the work package.
