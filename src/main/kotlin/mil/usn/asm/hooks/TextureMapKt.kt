@file:JvmName("TextureMapKt")

package mil.usn.asm.hooks

import net.minecraft.client.renderer.texture.TextureMap
import net.minecraftforge.common.MinecraftForge

/**
 * coreMod 注入到 `TextureMap.registerIcons` 每个 RETURN 之前的触发器
 * （即原版登记完所有图标之后）。
 *
 * 仅客户端会走到这里——本文件只在被注入代码调用时才加载，专用服务端不会触碰
 * [TextureMap]，因此不会引发 NoClassDefFoundError。
 */
fun fireRegisterIconsEvent(register: TextureMap) {
    MinecraftForge.EVENT_BUS.post(RegisterIconsEvent(register.textureType, register))
}
