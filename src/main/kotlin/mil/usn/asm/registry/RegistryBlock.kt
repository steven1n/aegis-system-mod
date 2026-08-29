package mil.usn.asm.registry

import cpw.mods.fml.common.registry.GameRegistry
import net.minecraft.block.Block
import net.minecraft.tileentity.TileEntity
import mil.usn.asm.machineI.uyk43.BlockUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk44.BlockUYK44
import mil.usn.asm.machineI.uyk44.TileUYK44

object RegistryBlock {
    fun registerBlock() {
        registerBlock(BlockUYK43, TileUYK43::class.java)
        registerBlock(BlockUYK44, TileUYK44::class.java)
        
        // Register the derived tile entities manually since they share a block
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk43.TileUYK43_CD::class.java, "TileUYK43_CD")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk43.TileUYK43_WCS::class.java, "TileUYK43_WCS")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk43.TileUYK43_LINK::class.java, "TileUYK43_LINK")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D::class.java, "TileUYK43_SPY1D")
        
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileSimpleUYK44::class.java, "TileSimpleUYK44")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR::class.java, "TileUYK44SatelliteTR")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11::class.java, "TileUYK44DataLINK11")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44HarpoonMissile::class.java, "TileUYK44HarpoonMissile")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44MissileVLS::class.java, "TileUYK44MissileVLS")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44GunFCS::class.java, "TileUYK44GunFCS")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44MissileFCS::class.java, "TileUYK44MissileFCS")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44CIWS::class.java, "TileUYK44CIWS")
        GameRegistry.registerTileEntity(mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar::class.java, "TileUYK44SurfaceRadar")
    }

    private fun registerBlock(block: Block, tileEntityClass: Class<out TileEntity>) {
        GameRegistry.registerBlock(block, block.unlocalizedName)
        GameRegistry.registerTileEntity(tileEntityClass, block.unlocalizedName)
    }
}
