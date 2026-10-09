package mil.usn.asm.machineO.usc42

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class USC42Model : DirectionModelParallelLoad<TileUSC42>(
    ResourceLocation(DOMAIN, "models/USC_42.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileUSC42, model: ObjModel, partialTicks: Float) = model.renderAll()
}
