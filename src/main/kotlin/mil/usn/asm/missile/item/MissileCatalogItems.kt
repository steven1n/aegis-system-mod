package mil.usn.asm.missile.item

import mil.usn.asm.enums.CanisterType13
import mil.usn.asm.enums.CanisterType14
import mil.usn.asm.enums.CanisterType15
import mil.usn.asm.enums.CanisterType21
import mil.usn.asm.enums.CanisterType214
import mil.usn.asm.enums.CanisterType25
import mil.usn.asm.enums.MissileTypeSM2
import mil.usn.asm.enums.MissileTypeSm2Block4
import mil.usn.asm.enums.MissileTypeSm3
import mil.usn.asm.enums.MissileTypeTcTM
import mil.usn.asm.enums.MissileTypeVla

/** The eleven accepted, inert Tier B1 creative-catalog Items. */
object MissileCatalogItems {
    val sm2 = MissileItem(MissileTypeSM2, "Item_SM-2", "asm:sm2")
    val canister13 = MissileItem(CanisterType13, "Item_Used_Canister13", "asm:used_canister")
    val tctm = MissileItem(MissileTypeTcTM, "Item_TcTM", "asm:tctm")
    val canister14 = MissileItem(CanisterType14, "Item_Used_Canister14", "asm:used_canister")
    val asr = MissileItem(MissileTypeVla, "Item_ASR", "asm:vla")
    val canister15 = MissileItem(CanisterType15, "Item_Used_Canister15", "asm:used_canister")
    val canister25 = MissileItem(CanisterType25, "Item_Used_Canister25", "asm:used_canister")
    val canister214 = MissileItem(CanisterType214, "Item_Used_Canister214", "asm:used_canister")
    val sm3 = MissileItem(MissileTypeSm3, "Item_SM-3", "asm:sm3")
    val canister21 = MissileItem(CanisterType21, "Item_Used_Canister21", "asm:used_canister")
    val sm2Block4 = MissileItem(MissileTypeSm2Block4, "Item_SM-2_Block4", "asm:sm2_block4")
}
