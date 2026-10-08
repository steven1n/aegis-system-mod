package mil.usn.asm.machineO.usc42

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class USC42Model : DirectionModelParallelLoad<TileUSC42>(
    ResourceLocation(DOMAIN, "models/usc_42.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileUSC42, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
