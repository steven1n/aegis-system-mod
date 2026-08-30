package mil.usn.asm.machineI.uyk43

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.FixedLightPass
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class UYK43Model : DirectionModelParallelLoad<TileUYK43>(
    ResourceLocation(DOMAIN, "models/uyk_43.mqo"),
    ResourceLocation(DOMAIN, "textures/models/uyk4443.png"),
) {
    override fun renderModel(tile: TileUYK43, model: MetasequoiaObject, partialTicks: Float) {
        model.renderOnly("obj1")
        if (uyk43ScreenIsEmissive(tile.isInited && tile.worldObj != null, tile.mode, (tile as? TileUYK43_SPY1D)?.power)) {
            FixedLightPass.render(0.5f) { model.renderOnly("obj2") }
        } else {
            model.renderOnly("obj2")
        }
    }
}

internal fun uyk43ScreenIsEmissive(clientReady: Boolean, mode: UYK43Type, spyPower: Boolean?): Boolean {
    if (!clientReady) return false
    return when (mode) {
        UYK43Type.None -> false
        UYK43Type.SPY1 -> spyPower == true
        else -> true
    }
}
