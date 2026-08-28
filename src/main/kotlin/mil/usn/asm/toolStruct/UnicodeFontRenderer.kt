package mil.usn.asm.toolStruct

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.FontRenderer
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class UnicodeFontRenderer(mc: Minecraft) : FontRenderer(mc.gameSettings, ResourceLocation("textures/font/ascii.png"), mc.renderEngine, true)
