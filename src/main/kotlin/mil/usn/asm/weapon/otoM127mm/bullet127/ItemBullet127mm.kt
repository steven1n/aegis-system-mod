package mil.usn.asm.weapon.otoM127mm.bullet127

import mil.usn.asm.AegisSystemMod
import net.minecraft.item.Item

class ItemBullet127mm : Item() {
    init {
        setUnlocalizedName("Item_Bullet_127")
        setTextureName("asm:bullet_127mm")
        setCreativeTab(AegisSystemMod.ASMTabs)
        setMaxStackSize(22)
    }
}
