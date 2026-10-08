# WP-M2-ENG-089 — USC-42 local restoration integration report

## Outcome and identity

The Accepted ADR-015 local USC-42 endpoint/relay/power/status candidate is integrated locally.
Source and independent automatic QA pass; **ENG-089 / QA-090 remain QA/PENDING USER RUNTIME**.
No wireless channel service, target sharing or other device/weapon business was added.

- Admission: USER `同意`, 2026-10-08; documentation/frozen contract commit `211deec4c7e780e464ef8e960fd4c5fd7d245e94`.
- Source: `5181cc1f09d1b5147a56d0a31c3a57c4a4840e18` → Black fixture `4b195365355453b28bfff3980cc5176720b7ae69` → final GUI repair `7dfa8ed0c315cfb2aacb1d0bd72df0a11e932275`.
- Final independent report: `6a79772435398bc1c68959276ba78d4c4d03d715`.
- Clean local integration merge: `90f9f4c` combines main documentation with final source/report; `git diff --exit-code 7dfa8ed HEAD -- src` exits 0.
- Implementation worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-eng-089`.
- Final QA worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-090-r1`.
- Integration worktree: `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-int-089`.
- Requested configurations: scoped author GPT-6 Sol/high; distinct QA GPT-6 Luna/high. Actual runtime model identity is not independently exposed; primary chat cannot change its runtime model. No historical peer tasks were dispatched.

## Files and source mapping

Exactly 26 source/test paths changed: all 16 permitted production paths and 10 tests from the frozen
contract. No archive, resources, common lifecycle, shared rotation, codec or policy changes.

| Original behavior / studied evidence | Current owner / necessary adaptation |
| --- | --- |
| USC `BlockUSC42.getInfo/onBlockPlacedBy/createNewTileEntity` and rendering declarations; matching `reading_material/machineO__usc42/BlockUSC42.md` | USC Block, registry/proxy: canonical asm:USC-42 / TileUSC42, rock, original flat icon, four facings, inherited placement schedule, unit collision/drop, same registration phases |
| USC Tile port callback, init/invalidate, NBT, power/category/name and render bounds; matching Tile note and ARCH-086 | TileUSC42 over unchanged RotateModelTileBase; one White master, exact five keys/raw defaults, installed block-derived name; base owns initial register, device owns disconnect/receipt/chunk cleanup |
| RotateModelTile2 tick/setTYP/sendSync/NBT and Tool metadata helper; deliberate ARCH-086/088 study + original JDK8 bytecode (no separate Rotate2 note exists) | USC-local numeric composition, exact facing offsets/ties, fresh9f/true versus absent0f/false, confirmed angPitch double assignment/angYaw untouched, AND tick sync; no shared migration or invented visible spin |
| USC model/renderer renderAll + matching USC model notes | Current reload-aware direction model/TESR uses whole usc_42.mqo/wgb with live metadata, no angles/power animation or item3D |
| DataLINK11 ports/callback/init and LINK finite ports/getTileUSC42/getUsc42Enabled; matching machineI notes + ARCH-087 | Original White USC leg and Gray bridge/CD legs, real containers/callbacks, ordered96 slots, original Gray+White DataLINK capability; parent lifecycle delegated, owned stale release |
| NormalNetworkData/normal CD power list, UYQ Power GUI and notes | Exact USC whitelist addition to existing bounded/authenticated graph; old seat/captured identity/edit/rate/range authority unchanged; no generic power elevation |
| Original 64 and 69/71 source/notes | CLIENT-only exact-USC64 framing/strict finite/trailing/queued loaded identity checks; unchanged69/71 bytes/radius/audience. USC transient qualified NORMAL receipt only after setter→dirty/block-update |
| UYK43GUI CDElement/LINKElement source + ARCH-087 | Explicit ADR-015 loaded-only/Unknown/last-received/application-age view and one nearby entry71; unsupported radio actions absent. Original constructor-static text intentionally not copied as fake confirmed OFF |
| Independent initial QA source/font finding | Two-file added-support layout repair + actual renderer-used internal wrapping seam and bundled-glyph regression; original SPY40/USC50/radar warning90 remain |

The 10 changed test paths are USC42CatalogTest, USC42StateTest, LinkUscConnectionTest,
USC42PowerObservationMessageTest, USC42AnglesMessageTest, USC42ObservationGuiTest,
RegistryBlockTest, MaterialProvenanceTest, UYQ21PowerSecurityTest and CableStateCodecTest.
Other allowed test paths were untouched, not removed. All old tests remain.

## Verification and failure history

Exact JDK8: `/Users/akiyama/Library/Java/JavaVirtualMachines/azul-1.8.0_502/Contents/Home`.
Exact ARCH-088 focused command ran before `./gradlew clean test assemble --no-daemon`.

| Phase | Focused suites/tests | Full suites/tests | Disposition |
| --- | --- | --- | --- |
| Author initial source5181cc1 | 19 / 106 | 65 / 339 | self-check only, then primary required Black coverage |
| Author Black follow-up4b19536 | 19 / 107 | 65 / 340 | self-check only |
| Independent initial QA4b19536 | 19 / 107 | 65 / 340 | source REJECT despite green tests: criterion6 wrap overlap |
| Author final7dfa8ed | 19 / 108 | 65 / 341 | self-check PASS; initial two inherited source-string failures before correction separately attributed |
| Independent repeat7dfa8ed | 19 / 108 | 65 / 341 | source/automatic PASS, native NOT RUN |

Final independent commands exit0; no failures/errors/skips,20 actionable tasks15 executed5 up-to-date.
Focused XML recorded before clean full overwrote it; no focused replay after final full.
Primary directly recounted final QA XML65/341 and release hash, read full final report/diffs,
verified contract and asset hashes, source equality and scope/whitespace. Packaged common-side/SRG/
64 registration and original source/callback/default/rotation evidence were reviewed.

Final independent JAR SHA256:
`ed5b20f28eec7d6f16864be4bef366ddcb2d99765a65634475e4b99ac342dc1f`.
Author final JAR `21c135ab0813596320df3c7b0ffb902a30ba17303e565c8b68584d5bf8537663`
is a separate build identity; no deterministic ZIP equality claim.
Contract SHA256 `34c207f1761051bd844da4d214688c1b2a29faeff22d116ce034bfe1981d7a7b` unchanged.

Initial QA report-only5266a596/JAR038b141b736918d829586bf212536bee8bcbb8fd4b51f9e4933fd2c3164a2765
remain in `/Users/akiyama/IdeaProjects/Aegis-System-Mod-wp-m2-qa-090`; no history rewrite or
merging the rejected report over the final one. Its old code permitted a valid Long.MAX radar
age string of209px to wrap130→140 into SPY support140. Primary independently reproduced209px
from bundled glyph bytes and JDK8 FontRenderer formula. R2 reserves radar130/140, SPY power160,
SPY age170/180 and sample note110; source/test glyph proof fits child bottom189<=190.
This is CPU/static layout evidence, not an observed native GUI rendering failure or fix.

## Acceptance limits and next gate

All seven frozen criteria have final source/automated evidence; see independent QA report for
per-row PASS/NOT RUN. Installed resolver/reset/connect/business fixtures prove White/Gray/Black
reciprocal paths and captured UYQ eligibility, not every actual Forge/Netty/world event.

**Mandatory native gap:** normal DataLINK11 parent init and global96 publication require Forge
LaunchClassLoader and are not exercised in the plain JUnit runner. The fixture manually registers
DataLINK11 and uses actual side-local production SidedParts; it must not be called normal startup
or single-registration proof. LINK/USC tryInit, exact retirement and actual parent-driven pending-NBT
replacement are separately exercised. No out-of-scope production seam was introduced to hide this.

NOT RUN: native creative/icon/world models/facings/multiple devices/unit bounds/drop, physical
cable placement, UYQ ON/OFF and C&D/LINK windows, distance/reopen/None/unload/replacement,
actual save/rejoin/F3T, GUI/font/scale/language/resize/GL, real Netty/Anvil/TileTicks, multiplayer,
dedicated server and performance. No game/server/EULA/world was touched.

Candidate catalog:34/50 logical entries,36 stacks,21 registered Blocks including hidden HitBox,
19 TESR. Current USER-accepted product remains33/50 /35 /18 until runtime handoff passes.
Matching new builds only; unchanged protocol2/version does not enforce exact build matching.
No old/original-world import, automatic rewiring/migration, wireless Link11 or missing icon substitution.

The next step is an explicitly authorized clean client handoff, not new device/weapon implementation.
User cfg staged deletion/sounds.json/mcmod.info and historical dirty/unique worktrees remain protected;
archive is read-only. No remote push authorized or performed.

## USER acceptance addendum — 2026-10-08

USER `验收通过 继续还原` accepts the presented local slice overall; ENG-089/QA-090 COMPLETE,
accepted34/50 /36 stacks/19 TESR. The initial automated report/native NOT RUN matrix above is
historical, not rewritten as separately measured PASS. This chat did not start the new USC
candidate; known logs are older and exact user-tested runtime identity is not independently
captured. Normal DataLINK init/single-register/global publish and actual Netty/Anvil/GUI/internal
measurements are not fabricated from aggregate feedback. No code/build/game/push from this addendum.
Next work is read-only Link11 original-runtime/security audit; new major surfaces still need approval.
