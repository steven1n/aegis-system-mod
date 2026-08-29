package mil.usn.asm

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.machineI.uyk43.BlockUYK43
import net.minecraft.init.Items
import net.minecraft.creativetab.CreativeTabs
import net.minecraft.item.Item

class ASMCreativeTab : CreativeTabs(AegisSystemMod.ModName) {

    @SideOnly(Side.CLIENT)
    override fun getTabIconItem(): Item {
        return Item.getItemFromBlock(BlockUYK43) ?: Items.compass
    }

    @SideOnly(Side.CLIENT)
    override fun getTranslatedTabLabel(): String {
        return AegisSystemMod.ModName
    }

}
