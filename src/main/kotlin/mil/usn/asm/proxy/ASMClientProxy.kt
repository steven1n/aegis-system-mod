package mil.usn.asm.proxy

import cpw.mods.fml.client.registry.ClientRegistry
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.UYK43Renderer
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
import net.minecraft.world.World

class ASMClientProxy : ASMProxy() {
    val radarData = ClientEntityRadarAccess()

    override fun init() {
    }

    override fun callRegisterRenderer() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileUYK43::class.java, UYK43Renderer())
        ClientRegistry.bindTileEntitySpecialRenderer(TileOPS20::class.java, OPS20Renderer())
        ClientRegistry.bindTileEntitySpecialRenderer(TileOPS24b::class.java, OPS24bRenderer())
        ClientRegistry.bindTileEntitySpecialRenderer(TileOPS28::class.java, OPS28Renderer())
        ClientRegistry.bindTileEntitySpecialRenderer(TileSPS49::class.java, SPS49Renderer())
        ClientRegistry.bindTileEntitySpecialRenderer(TileSPY1DV5::class.java, SPY1DV5Renderer())
        ClientRegistry.bindTileEntitySpecialRenderer(TileSPY1DV6::class.java, SPY1DV6Renderer())
    }

    override fun onWorldUnload(world: World) {
        if (world.isRemote) radarData.reset()
    }
}
