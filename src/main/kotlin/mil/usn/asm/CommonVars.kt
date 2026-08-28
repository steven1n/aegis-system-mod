package mil.usn.asm

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.launchingitem.GunLIId
import mil.usn.asm.toolStruct.UnicodeFontRenderer
import net.minecraft.client.Minecraft

object CommonVars {
    const val NEAR_LENGTH = 5

    var gunManualFirePermission: GunLIId? = null
        internal set

    @get:SideOnly(Side.CLIENT)
    val unicodeFontRenderer: UnicodeFontRenderer by lazy {
        UnicodeFontRenderer(Minecraft.getMinecraft())
    }

    var trNoMax = 1
        internal set

    fun getTrackNo(entityName: String): Int {
        return if (entityName !in AegisSystemMod.proxy.noneAssignEntityType) {
            trNoMax++
        } else {
            -1
        }
    }
}
