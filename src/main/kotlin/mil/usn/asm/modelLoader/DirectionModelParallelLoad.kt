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
        renderDirection(LwjglDirectionGl, authoritativeBlockMetadata(tile), x, y, z, textureResource) {
            renderModel(tile, model, partialTicks)
        }
    }

    protected abstract fun renderModel(tile: T, model: MetasequoiaObject, partialTicks: Float)

}

/** Resolve orientation from the live block state, without populating TileEntity's stale cache. */
internal fun authoritativeBlockMetadata(tile: TileEntity): Int =
    tile.worldObj?.getBlockMetadata(tile.xCoord, tile.yCoord, tile.zCoord) ?: tile.blockMetadata

/** Internal GL boundary so transform ownership is testable without a render context. */
internal interface DirectionGl {
    fun pushAttrib(mask: Int)
    fun popAttrib()
    fun matrixMode(mode: Int)
    fun pushMatrix()
    fun popMatrix()
    fun translated(x: Double, y: Double, z: Double)
    fun rotate(angle: Float, x: Float, y: Float, z: Float)
    fun color(red: Float, green: Float, blue: Float, alpha: Float)
    fun enable(capability: Int)
    fun bindTexture(texture: ResourceLocation)
}

private object LwjglDirectionGl : DirectionGl {
    override fun pushAttrib(mask: Int) = GL11.glPushAttrib(mask)
    override fun popAttrib() = GL11.glPopAttrib()
    override fun matrixMode(mode: Int) = GL11.glMatrixMode(mode)
    override fun pushMatrix() = GL11.glPushMatrix()
    override fun popMatrix() = GL11.glPopMatrix()
    override fun translated(x: Double, y: Double, z: Double) = GL11.glTranslated(x, y, z)
    override fun rotate(angle: Float, x: Float, y: Float, z: Float) = GL11.glRotatef(angle, x, y, z)
    override fun color(red: Float, green: Float, blue: Float, alpha: Float) = GL11.glColor4f(red, green, blue, alpha)
    override fun enable(capability: Int) = GL11.glEnable(capability)
    override fun bindTexture(texture: ResourceLocation) = Minecraft.getMinecraft().textureManager.bindTexture(texture)
}

/**
 * Always creates the device transform on MODELVIEW, even if a preceding TESR
 * left the current mode as TEXTURE or PROJECTION.  GL_TRANSFORM_BIT restores
 * the caller's mode; the explicit MODELVIEW selection in finally makes the
 * paired pop independent of whatever a model-specific renderer did.
 */
internal fun renderDirection(
    gl: DirectionGl,
    metadata: Int,
    x: Double,
    y: Double,
    z: Double,
    texture: ResourceLocation,
    renderModel: () -> Unit,
) {
    gl.pushAttrib(DIRECTION_STATE_BITS)
    var matrixPushed = false
    try {
        gl.matrixMode(GL11.GL_MODELVIEW)
        gl.pushMatrix()
        matrixPushed = true
        gl.translated(x + 0.5, y, z + 0.5)
        gl.rotate(cardinalBaseAngle(metadata), 0f, 1f, 0f)
        gl.color(1f, 1f, 1f, 1f)
        gl.enable(GL11.GL_TEXTURE_2D)
        gl.enable(GL11.GL_CULL_FACE)
        gl.bindTexture(texture)
        renderModel()
    } finally {
        try {
            if (matrixPushed) {
                gl.matrixMode(GL11.GL_MODELVIEW)
                gl.popMatrix()
            }
        } finally {
            gl.popAttrib()
        }
    }
}

private val DIRECTION_STATE_BITS = GL11.GL_ENABLE_BIT or GL11.GL_COLOR_BUFFER_BIT or GL11.GL_CURRENT_BIT or
    GL11.GL_TEXTURE_BIT or GL11.GL_TRANSFORM_BIT

internal fun cardinalBaseAngle(metadata: Int): Float = when (metadata and 3) {
    0 -> 0f
    1 -> 270f
    2 -> 180f
    3 -> 90f
    else -> error("unreachable")
}
