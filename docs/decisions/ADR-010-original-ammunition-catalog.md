# ADR-010 — Correct original catalog evidence and admit three ammunition Items

- **Status:** Accepted — USER `接受`2026-10-06 after the named ADR010 handoff
- **Date:**2026-10-06
- **Owners:** User / primary project owner (Architecture)
- **Affected work:** BO057, ARCH059; future bounded ammunition Implementation/independent QA

## Context and factual correction

BO057 originalJAR constructor/registration/tab/subitems study confirms50 logical ASM-tab entries,
52 stacks:33 visible Blocks +17 standalone Items, Cable supplies3 variants. Historical BO022/
ADR007 Context's46 omitted LauncherItem and3 ammo Items; only2 debug Items and3 control Blocks are
actually hidden. This corrects a factual premise, not the accepted11 missile/canister and6 prop
manifest. Those identities and all existing product acceptance remain intact. Currently29 logical
entries/31 stacks are accepted; no new entry is authorized by evidence alone. Historical46-based
reports retain their original snapshot and attribution rather than being rewritten as new results.

User's catalog-first priority favors3 source-complete plain ammunition Items before a large unsafe/
source-incomplete weapon slice. ARCH056/058 prove original CIWS autonomous firing needs no Cable/
WCS prerequisite; bullet clean source/CFR remain unusable for direct transplant and original damage/
explosion side, ticket/bookkeeping, sync/audio ownership need a separate accepted contract. Do not
expose a weapon/model shell or manufacture a bullet runtime to move the catalog count.

## Decision (accepted)

Admit only these original constructor-only Item identities in existing asm preInit registration:

| Permanent registry name | Original concrete class | Unlocalized name | Original flat icon in current namespace | Max stack |
|---|---|---|---|---:|
| asm:Bullet_CIWS | weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS | ItemBulletCIWS | asm:bullet_ciws |31|
| asm:Bullet_5inch | weapon.mk455inchGun.bullet5inch.ItemBullet5inch | Item_Bullet_5inch | asm:bullet_127mm |20|
| asm:Bullet_127mm | weapon.otoM127mm.bullet127.ItemBullet127mm | Item_Bullet_127 | asm:bullet_127mm |22|

All use ASM creative tab and inherited vanilla Item behavior. 5-inch sharing127mm icon is original,
not permission to invent a separate icon. Current2 PNGs match originalJAR byte-for-byte; no asset,
language/sound/mcmod/cfg edits, MQO item models or fake missile type identity. Future guns reuse the
same classes/instances/IDs; these Items alone do not claim ammo loading, crafting, aiming or firing.

Preserve existing internal MissileItem registration record/list, eleven entries/order/type/signatures.
Add a separate internal plain-Item ammo record/list inside RegistryItem and register CIWS/5inch/127mm
in that original relative order after existing eleven. No common public API/module owner redesign,
Aegis lifecycle phase/call-site change, packet/policy/NBT/entity/Tile/GUI/crafting or weapon feature.
New Item classes transplant recovered original4 constructor calls with only current package,
MCP setter names and normalized asm namespace glue. Do not hand-write optional behavior.

## Exclusions and compatibility

- ADR007's existing batches/scope remain unchanged; this is a separate additive3-Item exception to
  its former bullet exclusion, not permission for all four newly discovered entries or weapons.
- LauncherItem excluded: it owns PosX/PosY/PosZ and client launch requests into C&D, with no texture
  assignment in original constructor. Its business/icon/security gate is separate; no inert fake tool.
- ESSM/SRBOC still excluded for missing original icons. Debug Items and3 hidden control Blocks stay
  hidden. No original-world namespace aliases/import/remaps or new entity/Block identities.
- Names are permanent save contracts. Existing worlds remain additive-compatible. Before rollback
  to a build without them, remove all new ammo stacks from inventories/storage/dropped entities.
- No custom Item NBT or metadata subtype: future business may add only under its own accepted
  compatibility/source contract. Current Items have no admitted use behavior beyond vanilla Item.
- Accepting this proposal acknowledges source-corrected50-entry original target; current acceptance
  stays29/31 until actual3-Item implementation/game acceptance. Candidate after source is32/50 and
  34 stacks, not32 complete business runtimes. Remaining items/devices retain bounded gates.

## Evidence and verification

BO057 complete count/class/filter map; ARCH059 original source/JAR/CFR constructor study. Original
ASM.jar SHA25666f2b77214b94259a0245f7c4d145b3261caff31e741d1018a9563cd8bf30bd8.
CFR0.152 independently recovers only3 ctor classes; original JDK8 bytecode offsets4-37 match
name/texture/tab/maxstack31/20/22 and class listings have no added business method.
Archive decompile_clean remains immutable. Generated temp Java is evidence, not claimed compiled
production; exact current-compatible Kotlin waits for accepted scope and normal JDK8 build.

After USER acceptance, freeze exact source/test package and independent clean implementation
worktree. Require original constructor/map/source diff/common-side JAR and icon assertions,
old11Item/registry/Block/model/Packet/NBT regressions, JDK8 focused then clean test assemble/XML/hash,
followed by distinct QA. Manual creative visibility/order/name/31-20-22 stacks/inventory-hand-drop
icons/inert use/save-rejoin/F3T; no3-Item product PASS merely from original static membership.
No implementation writer, build, new game or remote push is authorized before this named acceptance.

USER `接受` after the named handoff accepts the corrected50-entry original target and only the
exact3-Item additive catalog contract. ARCH059 scope is frozen: ENG060 six source/test paths,
then independent QA061. This is architecture/registration admission, not3-Item product acceptance;
current29/50 entries/31 stacks remains until runtime acceptance. No CIWS/Launcher/firing/recipe/
resource change, game/EULA or remote push is inferred from this approval.
