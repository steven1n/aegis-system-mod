package mil.usn.asm.weapon.ciwsBlock1B

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.modelLoader.CustomModelLoader
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

/** The original platform groups own their axes; metadata is not a second whole-model rotation. */
@SideOnly(Side.CLIENT)
class CIWSBlock1BModel : IParallelModelLoad {
    private val mesh = ResourceLocation("asm", "models/CIWS_BLOCK1B.obj")
    private val texture = ResourceLocation("asm", "textures/models/wgb.png")

    override fun loadModel() { CustomModelLoader.load(mesh) }

    fun render(tile: TileCIWSBlock1B, x: Double, y: Double, z: Double) {
        val model = CustomModelLoader.load(mesh)
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT or GL11.GL_CURRENT_BIT or GL11.GL_TEXTURE_BIT or GL11.GL_TRANSFORM_BIT)
        var pushed = false
        try {
            GL11.glMatrixMode(GL11.GL_MODELVIEW)
            GL11.glPushMatrix()
            pushed = true
            GL11.glTranslated(x + 0.5, y, z + 0.5)
            GL11.glEnable(GL11.GL_TEXTURE_2D)
            GL11.glColor4f(1f, 1f, 1f, 1f)
            Minecraft.getMinecraft().textureManager.bindTexture(texture)
            model.renderOnly("obj0")
            GL11.glRotated(-tile.angYaw + 90.0, 0.0, 1.0, 0.0)
            model.renderOnly("obj1")
            GL11.glTranslated(0.0, 1.5958, 0.0)
            GL11.glRotated(-tile.angPitch, 1.0, 0.0, 0.0)
            model.renderOnly("obj2")
            GL11.glRotated(tile.gunAng, 0.0, 0.0, 1.0)
            model.renderOnly("obj3")
        } finally {
            try {
                if (pushed) {
                    GL11.glMatrixMode(GL11.GL_MODELVIEW)
                    GL11.glPopMatrix()
                }
            } finally { GL11.glPopAttrib() }
        }
    }
}
