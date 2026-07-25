package mil.usn.asm.hooks

import cpw.mods.fml.common.eventhandler.Cancelable
import cpw.mods.fml.common.eventhandler.Event
import net.minecraft.client.renderer.texture.IIconRegister
import net.minecraft.util.IIcon

/**
 * 原版纹理图集注册完自己的图标后触发，让 mod 有机会补登记自定义图标。
 *
 * [textureType] 对应 `TextureMap.textureType`（0 = 方块图集，1 = 物品图集）。
 */
@Cancelable
class RegisterIconsEvent(
    val textureType: Int,
    val register: IIconRegister,
) : Event() {
    fun registerIcon(textureName: String): IIcon = register.registerIcon(textureName)
}
