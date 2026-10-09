package mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.modelLoader.CustomModelLoader
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

@SideOnly(Side.CLIENT)
class BulletCIWSModel : IParallelModelLoad {
    private val mesh = ResourceLocation("asm", "models/CIWS_20_102MM_AP.obj")
    override fun loadModel() { CustomModelLoader.load(mesh) }
    fun render() {
        GL11.glRotatef(-90f, 0f, 0f, 1f)
        CustomModelLoader.load(mesh).renderOnly("obj1")
    }
}
