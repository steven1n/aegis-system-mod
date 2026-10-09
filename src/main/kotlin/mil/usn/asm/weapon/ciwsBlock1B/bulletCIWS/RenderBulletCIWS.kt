package mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.entity.Render
import net.minecraft.entity.Entity
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

@SideOnly(Side.CLIENT)
class RenderBulletCIWS : Render(), IParallelModelLoad {
    private val model = BulletCIWSModel()
    private val texture = ResourceLocation("asm", "textures/models/bullet.png")
    override fun loadModel() = model.loadModel()
    override fun getEntityTexture(entity: Entity): ResourceLocation = texture
    override fun doRender(entity: Entity, x: Double, y: Double, z: Double, yaw: Float, partialTicks: Float) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT or GL11.GL_CURRENT_BIT or GL11.GL_TEXTURE_BIT or GL11.GL_TRANSFORM_BIT)
        var pushed = false
        try {
            GL11.glMatrixMode(GL11.GL_MODELVIEW)
            GL11.glPushMatrix()
            pushed = true
            Minecraft.getMinecraft().textureManager.bindTexture(texture)
            GL11.glTranslatef(x.toFloat(), y.toFloat(), z.toFloat())
            GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90f,
                0f, 1f, 0f)
            GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks + 90f,
                0f, 0f, 1f)
            model.render()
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
