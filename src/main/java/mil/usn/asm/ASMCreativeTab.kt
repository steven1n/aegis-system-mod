package mil.usn.asm

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.creativetab.CreativeTabs
import net.minecraft.item.Item

class ASMCreativeTab : CreativeTabs(AegisSystemMod.ModName) {

    @SideOnly(Side.CLIENT)
    override fun getTabIconItem(): Item {
        //TODO
        return Item()
    }

    @SideOnly(Side.CLIENT)
    override fun getTranslatedTabLabel(): String {
        return AegisSystemMod.ModName
    }

}

