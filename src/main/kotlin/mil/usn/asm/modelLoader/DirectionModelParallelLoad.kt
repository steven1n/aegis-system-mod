package mil.usn.asm.modelLoader

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.Minecraft
import net.minecraft.client.model.ModelBase
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

/** Common transform, texture binding and state isolation for direction-aware TESR models. */
@SideOnly(Side.CLIENT)
abstract class DirectionModelParallelLoad<T : TileEntity>(
    private val modelResource: ResourceLocation,
    private val textureResource: ResourceLocation,
) : ModelBase(), IParallelModelLoad {
    final override fun loadModel() {
        CustomModelLoader.load(modelResource)
    }

    fun render(tile: T, x: Double, y: Double, z: Double, partialTicks: Float) {
        val model = CustomModelLoader.load(modelResource)
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT or GL11.GL_COLOR_BUFFER_BIT or GL11.GL_CURRENT_BIT or GL11.GL_TEXTURE_BIT)
        GL11.glPushMatrix()
        try {
            GL11.glTranslated(x + 0.5, y, z + 0.5)
            GL11.glRotatef(cardinalBaseAngle(tile.blockMetadata and 3), 0f, 1f, 0f)
            GL11.glColor4f(1f, 1f, 1f, 1f)
            GL11.glEnable(GL11.GL_TEXTURE_2D)
            GL11.glEnable(GL11.GL_CULL_FACE)
            Minecraft.getMinecraft().textureManager.bindTexture(textureResource)
            renderModel(tile, model, partialTicks)
        } finally {
            GL11.glPopMatrix()
            GL11.glPopAttrib()
        }
    }

    protected abstract fun renderModel(tile: T, model: MetasequoiaObject, partialTicks: Float)

}

internal fun cardinalBaseAngle(metadata: Int): Float = when (metadata and 3) {
    0 -> 0f
    1 -> 270f
    2 -> 180f
    3 -> 90f
    else -> error("unreachable")
}
