package mil.usn.asm

import cpw.mods.fml.common.FMLCommonHandler
import cpw.mods.fml.common.Mod
import cpw.mods.fml.common.SidedProxy
import cpw.mods.fml.common.event.FMLInitializationEvent
import cpw.mods.fml.common.event.FMLPreInitializationEvent
import cpw.mods.fml.common.event.FMLServerStartingEvent
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.AegisSystemMod.ModName
import mil.usn.asm.proxy.ASMProxy
import mil.usn.asm.registry.RegistryBlock
import net.minecraft.creativetab.CreativeTabs

@Mod(modid = DOMAIN, name = ModName)
object AegisSystemMod {
    const val DOMAIN = "asm"
    const val ModName = "AegisSystemMod"

    @Mod.InstanceFactory
    @JvmStatic
    fun instance() = this

    @SidedProxy(
        clientSide = "mil.usn.asm.proxy.ASMClientProxy",
        serverSide = "mil.usn.asm.proxy.ASMCommonProxy",
    )
    lateinit var proxy: ASMProxy

    val arwTabs: CreativeTabs = ASMCreativeTab()

    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun preInit(event: FMLPreInitializationEvent) {
        RegistryBlock.registerBlock()
    }

    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun init(event: FMLInitializationEvent) {
        if (FMLCommonHandler.instance().side == Side.CLIENT) {
            proxy.callRegisterRenderer()
        }
    }

    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun serverLoad(event: FMLServerStartingEvent) {
    }
}
