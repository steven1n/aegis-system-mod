package mil.usn.asm.display

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.modelLoader.CustomModelLoader
import mil.usn.asm.modelLoader.cardinalBaseAngle
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.OpenGlHelper
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL13

@SideOnly(Side.CLIENT)
class MissileDisplayRenderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    override fun loadModel() {
        MissileDisplayKind.values().forEach { CustomModelLoader.load(it.modelResource) }
    }

    override fun renderTileEntityAt(tile: TileEntity?, x: Double, y: Double, z: Double, partialTicks: Float) {
        val display = tile as? TileMissileDisplay ?: return
        val world = display.worldObj ?: return
        val kind = MissileDisplayCatalog.kindFor(world.getBlock(display.xCoord, display.yCoord, display.zCoord)) ?: return
        val model = CustomModelLoader.load(kind.modelResource)
        val metadata = world.getBlockMetadata(display.xCoord, display.yCoord, display.zCoord)

        renderMissileDisplay(LwjglMissileDisplayGl, kind, metadata, x, y, z) { model.renderAll() }
    }
}

/** Device-local GL seam: the shared model loader/cache API remains unchanged. */
internal interface MissileDisplayGl {
    fun pushAttrib(mask: Int)
    fun popAttrib()
    fun matrixMode(mode: Int)
    fun pushMatrix()
    fun popMatrix()
    fun translated(x: Double, y: Double, z: Double)
    fun rotate(angle: Float, x: Float, y: Float, z: Float)
    fun disable(capability: Int)
    fun enable(capability: Int)
    fun colorMaterial(face: Int, mode: Int)
    fun color(red: Float, green: Float, blue: Float, alpha: Float)
    fun activeTextureUnit(): Int
    fun activeTexture(unit: Int)
}

private object LwjglMissileDisplayGl : MissileDisplayGl {
    override fun pushAttrib(mask: Int) = GL11.glPushAttrib(mask)
    override fun popAttrib() = GL11.glPopAttrib()
    override fun matrixMode(mode: Int) = GL11.glMatrixMode(mode)
    override fun pushMatrix() = GL11.glPushMatrix()
    override fun popMatrix() = GL11.glPopMatrix()
    override fun translated(x: Double, y: Double, z: Double) = GL11.glTranslated(x, y, z)
    override fun rotate(angle: Float, x: Float, y: Float, z: Float) = GL11.glRotatef(angle, x, y, z)
    override fun disable(capability: Int) = GL11.glDisable(capability)
    override fun enable(capability: Int) = GL11.glEnable(capability)
    override fun colorMaterial(face: Int, mode: Int) = GL11.glColorMaterial(face, mode)
    override fun color(red: Float, green: Float, blue: Float, alpha: Float) = GL11.glColor4f(red, green, blue, alpha)
    override fun activeTextureUnit(): Int = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE)
    override fun activeTexture(unit: Int) = OpenGlHelper.setActiveTexture(unit)
}

internal fun renderMissileDisplay(
    gl: MissileDisplayGl,
    kind: MissileDisplayKind,
    metadata: Int,
    x: Double,
    y: Double,
    z: Double,
    draw: () -> Unit,
) {
    val originalActiveTexture = gl.activeTextureUnit()
    gl.pushAttrib(GL11.GL_ALL_ATTRIB_BITS)
    var matrixPushed = false
    try {
        gl.matrixMode(GL11.GL_MODELVIEW)
        gl.pushMatrix()
        matrixPushed = true
        gl.translated(x + 0.5, y + MissileDisplayGeometry.groundOffset(kind).toDouble(), z + 0.5)
        gl.rotate(cardinalBaseAngle(metadata), 0f, 1f, 0f)
        when (kind.pose) {
            MissileDisplayPose.ASTER -> gl.rotate(-90f, 0f, 0f, 1f)
            MissileDisplayPose.UPRIGHT_Y -> Unit
            MissileDisplayPose.TOMAHAWK -> gl.rotate(90f, 1f, 0f, 0f)
        }
        gl.activeTexture(OpenGlHelper.defaultTexUnit)
        gl.disable(GL11.GL_TEXTURE_2D)
        gl.enable(GL11.GL_LIGHTING)
        gl.enable(GL11.GL_COLOR_MATERIAL)
        gl.colorMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_AMBIENT_AND_DIFFUSE)
        gl.color(0.82f, 0.84f, 0.87f, 1f)
        draw()
    } finally {
        try {
            if (matrixPushed) {
                gl.matrixMode(GL11.GL_MODELVIEW)
                gl.popMatrix()
            }
        } finally {
            try {
                gl.popAttrib()
            } finally {
                gl.activeTexture(originalActiveTexture)
            }
        }
    }
}
