package mil.usn.asm.proxy

import cpw.mods.fml.client.registry.ClientRegistry
import cpw.mods.fml.client.registry.RenderingRegistry
import mil.usn.asm.cable.CableRenderType
import mil.usn.asm.cable.client.CableWorldRenderer
import mil.usn.asm.machineI.cicClearBoard.ClearBoardRenderer
import mil.usn.asm.machineI.cicClearBoard.TileClearBoard
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Renderer
import mil.usn.asm.block.seat.client.SeatClientSync
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.UYK43Renderer
import mil.usn.asm.machineI.uyk44.TileUYK44
import mil.usn.asm.machineI.uyk44.UYK44Renderer
import mil.usn.asm.machineO.bmdL.BMDLRenderer
import mil.usn.asm.machineO.bmdL.TileBMDL
import mil.usn.asm.machineO.bmdRUHF.BMDRRenderer
import mil.usn.asm.machineO.bmdRUHF.TileBMDR
import mil.usn.asm.machineO.nora1.NORARenderer
import mil.usn.asm.machineO.nora1.TileNORA
import mil.usn.asm.machineO.nolQ2.NOLQ2Renderer
import mil.usn.asm.machineO.nolQ2.TileNOLQ2
import mil.usn.asm.machineO.norq1.NORQ1Renderer
import mil.usn.asm.machineO.norq1.TileNORQ1
import mil.usn.asm.machineO.orq1.ORQ1Renderer
import mil.usn.asm.machineO.orq1.TileORQ1
import mil.usn.asm.machineO.strAntena.STRRenderer
import mil.usn.asm.machineO.strAntena.TileSTR
import mil.usn.asm.machineO.tacan.TACANRenderer
import mil.usn.asm.machineO.tacan.TileTACAN
import mil.usn.asm.machineO.usc42.USC42Renderer
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.modelLoader.CustomModelLoader
import mil.usn.asm.radar.ops20.OPS20Renderer
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.ops24b.OPS24bRenderer
import mil.usn.asm.radar.ops24b.TileOPS24b
import mil.usn.asm.radar.ops28.OPS28Renderer
import mil.usn.asm.radar.ops28.TileOPS28
import mil.usn.asm.radar.sps49.SPS49Renderer
import mil.usn.asm.radar.sps49.TileSPS49
import mil.usn.asm.radar.spy1d_V5.SPY1DV5Renderer
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.radar.spy1d_V6.SPY1DV6Renderer
import mil.usn.asm.radar.spy1d_V6.TileSPY1DV6
import mil.usn.asm.radarEntity.client.ClientEntityRadarAccess
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.world.World
import net.minecraftforge.common.MinecraftForge
import cpw.mods.fml.common.FMLCommonHandler
import net.minecraft.client.Minecraft
import mil.usn.asm.gui.UYK43ModeSelectionGui
import mil.usn.asm.TickEventManager
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import mil.usn.asm.weapon.ciwsBlock1B.CIWSClientState
import mil.usn.asm.weapon.ciwsBlock1B.client.CIWSFireParticles
import mil.usn.asm.weapon.ciwsBlock1B.CIWSBlock1BRenderer
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.RenderBulletCIWS
import mil.usn.asm.display.MissileDisplayRenderer
import mil.usn.asm.display.TileMissileDisplay
import net.minecraft.network.play.server.S35PacketUpdateTileEntity

class ASMClientProxy : ASMProxy() {
    val radarData = ClientEntityRadarAccess()

    override fun init() {
        FMLCommonHandler.instance().bus().register(SeatClientSync)
        MinecraftForge.EVENT_BUS.register(SeatClientSync)
        MinecraftForge.EVENT_BUS.register(CIWSFireParticles)
    }

    override fun callRegisterRenderer() {
        CustomModelLoader.init()

        CableRenderType.id = RenderingRegistry.getNextAvailableRenderId()
        RenderingRegistry.registerBlockHandler(CableWorldRenderer())

        val uyk43 = UYK43Renderer()
        val uyq21 = UYQ21Renderer()
        val clearBoard = ClearBoardRenderer()
        val uyk44 = UYK44Renderer()
        val ops20 = OPS20Renderer()
        val ops24b = OPS24bRenderer()
        val ops28 = OPS28Renderer()
        val sps49 = SPS49Renderer()
        val spy1dV5 = SPY1DV5Renderer()
        val spy1dV6 = SPY1DV6Renderer()
        val nolq2 = NOLQ2Renderer()
        val norq1 = NORQ1Renderer()
        val orq1 = ORQ1Renderer()
        val str = STRRenderer()
        val tacan = TACANRenderer()
        val bmdL = BMDLRenderer()
        val bmdR = BMDRRenderer()
        val nora = NORARenderer()
        val usc42 = USC42Renderer()
        val ciws = CIWSBlock1BRenderer()
        val bulletCIWS = RenderBulletCIWS()
        val missileDisplays = MissileDisplayRenderer()

        ClientRegistry.bindTileEntitySpecialRenderer(TileUYK43::class.java, uyk43)
        ClientRegistry.bindTileEntitySpecialRenderer(TileUYQ21::class.java, uyq21)
        ClientRegistry.bindTileEntitySpecialRenderer(TileClearBoard::class.java, clearBoard)
        ClientRegistry.bindTileEntitySpecialRenderer(TileUYK44::class.java, uyk44)
        ClientRegistry.bindTileEntitySpecialRenderer(TileOPS20::class.java, ops20)
        ClientRegistry.bindTileEntitySpecialRenderer(TileOPS24b::class.java, ops24b)
        ClientRegistry.bindTileEntitySpecialRenderer(TileOPS28::class.java, ops28)
        ClientRegistry.bindTileEntitySpecialRenderer(TileSPS49::class.java, sps49)
        ClientRegistry.bindTileEntitySpecialRenderer(TileSPY1DV5::class.java, spy1dV5)
        ClientRegistry.bindTileEntitySpecialRenderer(TileSPY1DV6::class.java, spy1dV6)
        ClientRegistry.bindTileEntitySpecialRenderer(TileNOLQ2::class.java, nolq2)
        ClientRegistry.bindTileEntitySpecialRenderer(TileNORQ1::class.java, norq1)
        ClientRegistry.bindTileEntitySpecialRenderer(TileORQ1::class.java, orq1)
        ClientRegistry.bindTileEntitySpecialRenderer(TileSTR::class.java, str)
        ClientRegistry.bindTileEntitySpecialRenderer(TileTACAN::class.java, tacan)
        ClientRegistry.bindTileEntitySpecialRenderer(TileBMDL::class.java, bmdL)
        ClientRegistry.bindTileEntitySpecialRenderer(TileBMDR::class.java, bmdR)
        ClientRegistry.bindTileEntitySpecialRenderer(TileNORA::class.java, nora)
        ClientRegistry.bindTileEntitySpecialRenderer(TileUSC42::class.java, usc42)
        ClientRegistry.bindTileEntitySpecialRenderer(TileCIWSBlock1B::class.java, ciws)
        ClientRegistry.bindTileEntitySpecialRenderer(TileMissileDisplay::class.java, missileDisplays)
        RenderingRegistry.registerEntityRenderingHandler(EntityBulletCIWS::class.java, bulletCIWS)

        // Parse all currently registered models during initialization so missing/corrupt resources
        // fail once with a useful startup error. Display lists are still created on the render thread.
        listOf<IParallelModelLoad>(clearBoard, uyk43, uyq21, uyk44, ops20, ops24b, ops28, sps49, spy1dV5, spy1dV6,
            nolq2, norq1, orq1, str, tacan, bmdL, bmdR, nora, usc42, ciws, bulletCIWS, missileDisplays)
            .forEach(IParallelModelLoad::loadModel)
    }

    override fun onWorldUnload(world: World) {
        if (world.isRemote) {
            radarData.reset()
            SeatClientSync.reset()
        }
    }

    override fun showLink11PageNotice(world: World, text: String) {
        val mc = Minecraft.getMinecraft()
        if (mc.theWorld !== world) return
        (mc.currentScreen as? UYK43ModeSelectionGui)?.showLink11Notice(text)
    }

    override fun applyCIWSSnapshot(tile: TileCIWSBlock1B, packet: S35PacketUpdateTileEntity) {
        val receiptWorld = Minecraft.getMinecraft().theWorld ?: return
        val tag = packet.func_148857_g()?.copy() as? net.minecraft.nbt.NBTTagCompound ?: return
        val x = packet.func_148856_c()
        val y = packet.func_148855_d()
        val z = packet.func_148854_e()
        if (tile.xCoord != x || tile.yCoord != y || tile.zCoord != z || !CIWSClientState.validSnapshot(tag)) return
        TickEventManager.onClientTick {
            val minecraft = Minecraft.getMinecraft()
            if (minecraft.theWorld !== receiptWorld || !CIWSClientState.installed(tile, receiptWorld) ||
                tile.xCoord != x || tile.yCoord != y || tile.zCoord != z) return@onClientTick
            // A chunk S35 can beat the first local updateEntity call. Run the
            // one-shot installed initialization before the snapshot writes angles.
            tile.tryInitEntity()
            if (minecraft.theWorld !== receiptWorld || !CIWSClientState.installed(tile, receiptWorld) ||
                tile.xCoord != x || tile.yCoord != y || tile.zCoord != z) return@onClientTick
            tile.applyClientSnapshot(tag, receiptWorld.totalWorldTime)
        }
    }

    override fun showCIWSFire(tile: TileCIWSBlock1B) = CIWSFireParticles.fire(tile)

    override fun playCIWSSound(world: World, x: Int, y: Int, z: Int, event: String) {
        if (Minecraft.getMinecraft().theWorld === world)
            world.playRecord(event, x, y, z)
    }
}
