package mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS

import mil.usn.asm.AegisSystemMod
import net.minecraft.item.Item

class ItemBulletCIWS : Item() {
    init {
        setUnlocalizedName("ItemBulletCIWS")
        setTextureName("asm:bullet_ciws")
        setCreativeTab(AegisSystemMod.ASMTabs)
        setMaxStackSize(31)
    }
}
