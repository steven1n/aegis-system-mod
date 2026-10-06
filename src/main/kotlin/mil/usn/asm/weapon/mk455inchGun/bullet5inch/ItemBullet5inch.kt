package mil.usn.asm.weapon.mk455inchGun.bullet5inch

import mil.usn.asm.AegisSystemMod
import net.minecraft.item.Item

class ItemBullet5inch : Item() {
    init {
        setUnlocalizedName("Item_Bullet_5inch")
        setTextureName("asm:bullet_127mm")
        setCreativeTab(AegisSystemMod.ASMTabs)
        setMaxStackSize(20)
    }
}
