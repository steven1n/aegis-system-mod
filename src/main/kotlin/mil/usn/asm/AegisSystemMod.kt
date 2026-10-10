package mil.usn.asm

import cpw.mods.fml.common.Mod
import cpw.mods.fml.common.SidedProxy
import cpw.mods.fml.common.event.FMLInitializationEvent
import cpw.mods.fml.common.event.FMLMissingMappingsEvent
import cpw.mods.fml.common.event.FMLPreInitializationEvent
import cpw.mods.fml.common.event.FMLServerStartingEvent
import cpw.mods.fml.common.event.FMLServerStoppedEvent
import cpw.mods.fml.common.network.NetworkRegistry
import cpw.mods.fml.common.registry.GameRegistry
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.AegisSystemMod.ModName
import mil.usn.asm.AegisSystemMod.VERSION
import mil.usn.asm.gui.ASMGuiHandler
import mil.usn.asm.datalink.Link11
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.proxy.ASMProxy
import mil.usn.asm.registry.RegistryBlock
import mil.usn.asm.registry.RegistryEntity
import mil.usn.asm.block.seat.SeatLifecycle
import mil.usn.asm.weapon.ciwsBlock1B.CIWSChunkTickets
import mil.usn.asm.registry.RegistryItem
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import net.minecraft.creativetab.CreativeTabs
import net.minecraft.item.Item
import net.minecraftforge.common.MinecraftForge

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
        RegistryItem.registerAll()
        RegistryBlock.registerAll()
    }

    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun init(event: FMLInitializationEvent) {
        RegistryEntity.registerAll()
        NetworkRegistry.INSTANCE.registerGuiHandler(this, ASMGuiHandler)

        val eventBus = cpw.mods.fml.common.FMLCommonHandler.instance().bus()
        eventBus.register(TickEventManager)
        eventBus.register(ASMConfigCore.EventHandler)
        eventBus.register(ServerEntityRadarAccess)
        // World unload events live on the Forge bus, not the FML tick bus.
        MinecraftForge.EVENT_BUS.register(TickEventManager)
        MinecraftForge.EVENT_BUS.register(SeatLifecycle)
        CIWSChunkTickets.register()

        proxy.callRegisterRenderer()
        proxy.init()
        Logger.info("AegisSystemMod initialization complete")
    }

    /** Preserve worlds created by the early rewrite's accidental tile.* block IDs. */
    @Mod.EventHandler
    fun missingMappings(event: FMLMissingMappingsEvent) {
        event.get().forEach { mapping ->
            val block = RegistryBlock.legacyBlockFor(mapping.name) ?: return@forEach
            when (mapping.type) {
                GameRegistry.Type.BLOCK -> mapping.remap(block)
                GameRegistry.Type.ITEM -> mapping.remap(Item.getItemFromBlock(block))
                else -> return@forEach
            }
            Logger.info("Remapped legacy registry name {}", mapping.name)
        }
    }

    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun serverLoad(event: FMLServerStartingEvent) {
        Link11.init()
    }

    /** Link11 channels hold Tile references and must never survive a server world set. */
    @Mod.EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun serverStopped(event: FMLServerStoppedEvent) {
        mil.usn.asm.cable.serializer.CableConnectionSyncServer.serverStopped()
        CIWSChunkTickets.serverStopped()
        Link11.init()
    }
}
