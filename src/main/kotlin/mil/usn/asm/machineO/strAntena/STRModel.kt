package mil.usn.asm.machineO.strAntena

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class STRModel : DirectionModelParallelLoad<TileSTR>(
    ResourceLocation(DOMAIN, "models/STR_ANTENNA.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileSTR, model: ObjModel, partialTicks: Float) = model.renderAll()
}
