package mil.usn.asm.machineI.uyk44

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.FixedLightPass
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class UYK44Model : DirectionModelParallelLoad<TileUYK44>(
    ResourceLocation(DOMAIN, "models/uyk_44.mqo"),
    ResourceLocation(DOMAIN, "textures/models/uyk4443.png"),
) {
    override fun renderModel(tile: TileUYK44, model: MetasequoiaObject, partialTicks: Float) {
        model.renderOnly("obj1", "obj2")
        if (uyk44ScreenIsEmissive(tile.isInited && tile.worldObj != null)) {
            FixedLightPass.render(0.8f) { model.renderOnly("obj3") }
        } else {
            model.renderOnly("obj3")
        }
    }
}

internal fun uyk44ScreenIsEmissive(clientReady: Boolean): Boolean = clientReady
