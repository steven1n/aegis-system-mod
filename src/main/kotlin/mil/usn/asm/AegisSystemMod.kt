package mil.usn.asm

import cpw.mods.fml.common.Mod
import cpw.mods.fml.common.SidedProxy
import cpw.mods.fml.common.event.FMLInitializationEvent
import cpw.mods.fml.common.event.FMLPreInitializationEvent
import cpw.mods.fml.common.event.FMLServerStartingEvent
import cpw.mods.fml.common.network.NetworkRegistry
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.AegisSystemMod.ModName
import mil.usn.asm.AegisSystemMod.VERSION
import mil.usn.asm.gui.ASMGuiHandler
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.proxy.ASMProxy
import mil.usn.asm.registry.RegistryBlock
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import net.minecraft.creativetab.CreativeTabs

@Mod(modid = DOMAIN, name = ModName, version = VERSION)
object AegisSystemMod {
    const val DOMAIN = "asm"
    const val ModName = "AegisSystemMod"
    const val VERSION = "0.0"

    @Mod.InstanceFactory
    @JvmStatic
    fun instance() = this

    @SidedProxy(
        clientSide = "mil.usn.asm.proxy.ASMClientProxy",
        serverSide = "mil.usn.asm.proxy.ASMCommonProxy",
    )
    lateinit var proxy: ASMProxy

    /** The one creative tab used by every currently registered ASM block. */
    val ASMTabs: CreativeTabs = ASMCreativeTab()

    @Mod.EventHandler
    fun preInit(event: FMLPreInitializationEvent) {
        // Logger must be first: every later startup service may report a failure.
        Logger.registry(event)
        ASMConfigCore.loadConfig(event)
        PacketHandlerASM.init()
        RegistryBlock.registerAll()
    }

    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun init(event: FMLInitializationEvent) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, ASMGuiHandler)

        val eventBus = cpw.mods.fml.common.FMLCommonHandler.instance().bus()
        eventBus.register(TickEventManager)
        eventBus.register(ASMConfigCore.EventHandler)
        eventBus.register(ServerEntityRadarAccess)

        proxy.callRegisterRenderer()
        proxy.init()
        Logger.info("AegisSystemMod initialization complete")
    }

    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun serverLoad(event: FMLServerStartingEvent) {
    }
}
