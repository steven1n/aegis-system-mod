package mil.usn.asm.registry

import cpw.mods.fml.common.registry.GameRegistry
import mil.usn.asm.block.hitbox.BlockHitBox
import mil.usn.asm.block.hitbox.ItemBigBlock
import mil.usn.asm.block.hitbox.ItemBlockHitBox
import mil.usn.asm.block.hitbox.TileHitBox
import mil.usn.asm.machineI.cicClearBoard.BlockClearBoard
import mil.usn.asm.machineI.cicClearBoard.TileClearBoard
import mil.usn.asm.machineI.uyq21.BlockUYQ21
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyk43.BlockUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_ACTS
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_BMD
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_GunFCS
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.machineI.uyk44.BlockUYK44
import mil.usn.asm.machineI.uyk44.TileSimpleUYK44
import mil.usn.asm.machineI.uyk44.TileUYK44CIWS
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyk44.TileUYK44GunFCS
import mil.usn.asm.machineI.uyk44.TileUYK44HarpoonMissile
import mil.usn.asm.machineI.uyk44.TileUYK44MissileFCS
import mil.usn.asm.machineI.uyk44.TileUYK44MissileVLS
import mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.machineO.bmdL.BlockBMDL
import mil.usn.asm.machineO.bmdL.TileBMDL
import mil.usn.asm.machineO.bmdRUHF.BlockBMDR
import mil.usn.asm.machineO.bmdRUHF.TileBMDR
import mil.usn.asm.machineO.nora1.BlockNORA
import mil.usn.asm.machineO.nora1.TileNORA
import mil.usn.asm.machineO.nolQ2.BlockNOLQ2
import mil.usn.asm.machineO.nolQ2.TileNOLQ2
import mil.usn.asm.machineO.norq1.BlockNORQ1
import mil.usn.asm.machineO.norq1.TileNORQ1
import mil.usn.asm.machineO.orq1.BlockORQ1
import mil.usn.asm.machineO.orq1.TileORQ1
import mil.usn.asm.machineO.strAntena.BlockSTR
import mil.usn.asm.machineO.strAntena.TileSTR
import mil.usn.asm.machineO.tacan.BlockTACAN
import mil.usn.asm.machineO.tacan.TileTACAN
import mil.usn.asm.machineO.usc42.BlockUSC42
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.display.MissileDisplayCatalog
import mil.usn.asm.cable.BlockCable
import mil.usn.asm.cable.ItemBlockCable
import mil.usn.asm.cable.TileCable
import mil.usn.asm.radar.ops20.BlockOPS20
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.ops24b.BlockOPS24b
import mil.usn.asm.radar.ops24b.TileOPS24b
import mil.usn.asm.radar.ops28.BlockOPS28
import mil.usn.asm.radar.ops28.TileOPS28
import mil.usn.asm.radar.sps49.BlockSPS49
import mil.usn.asm.radar.sps49.TileSPS49
import mil.usn.asm.radar.spy1d_V5.BlockSPY1DV5
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.radar.spy1d_V6.BlockSPY1DV6
import mil.usn.asm.radar.spy1d_V6.TileSPY1DV6
import mil.usn.asm.weapon.ciwsBlock1B.BlockCIWSBlock1B
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import net.minecraft.block.Block
import net.minecraft.tileentity.TileEntity

data class BlockRegistration(
    val registryName: String,
    val tileRegistryName: String,
    val block: () -> Block,
    val tileClass: Class<out TileEntity>,
)

data class TileRegistration(
    val registryName: String,
    val tileClass: Class<out TileEntity>,
)

/** The authoritative registration manifest for currently migrated blocks. */
object RegistryBlock {
    val legacyBlockRegistryNames: Set<String> = setOf(
        "asm:tile.UYK-43",
        "asm:tile.UYK-44",
    )

    val blockRegistrations: List<BlockRegistration> = listOf(
        BlockRegistration("Clearboard", "TileClearBoard", { BlockClearBoard }, TileClearBoard::class.java),
        BlockRegistration("Control", "Tile_Fire", { BlockUYQ21 }, TileUYQ21::class.java),
        BlockRegistration("UYK-43", "TileUYK43", { BlockUYK43 }, TileUYK43::class.java),
        BlockRegistration("UYK-44", "TileSimpleUYK44", { BlockUYK44 }, TileSimpleUYK44::class.java),
        BlockRegistration("OPS20", "TileOPS20", { BlockOPS20.INSTANCE }, TileOPS20::class.java),
        BlockRegistration("OPS24B", "TileOPS24B", { BlockOPS24b.INSTANCE }, TileOPS24b::class.java),
        BlockRegistration("OPS28Block", "TileOPS28", { BlockOPS28.INSTANCE }, TileOPS28::class.java),
        BlockRegistration("SPS49Block", "TileSPS49", { BlockSPS49.INSTANCE }, TileSPS49::class.java),
        BlockRegistration("SPY1D_V5", "Tile_SYP1D_V5", { BlockSPY1DV5.INSTANCE }, TileSPY1DV5::class.java),
        BlockRegistration("SPY1D_V6", "Tile_SYP1D_V6", { BlockSPY1DV6.INSTANCE }, TileSPY1DV6::class.java),
        BlockRegistration("NOLQ2", "TileNOLQ2", { BlockNOLQ2 }, TileNOLQ2::class.java),
        BlockRegistration("NORQ", "TileNORQ1", { BlockNORQ1 }, TileNORQ1::class.java),
        BlockRegistration("ORQ1", "TileORQ1", { BlockORQ1 }, TileORQ1::class.java),
        BlockRegistration("STRBlock", "TileSTR", { BlockSTR }, TileSTR::class.java),
        BlockRegistration("TACAN", "TileTACAN", { BlockTACAN }, TileTACAN::class.java),
        BlockRegistration("BMDLBlock", "TileBMDL", { BlockBMDL }, TileBMDL::class.java),
        BlockRegistration("BMDRBlock", "TileBMDR", { BlockBMDR }, TileBMDR::class.java),
        BlockRegistration("NoraBlock", "Tile_Nora", { BlockNORA }, TileNORA::class.java),
        BlockRegistration("USC-42", "TileUSC42", { BlockUSC42 }, TileUSC42::class.java),
        BlockRegistration("CIWS_Block1B", "TileCIWSBlock1B", { BlockCIWSBlock1B }, TileCIWSBlock1B::class.java),
        BlockRegistration("HitBoxBlock", "TileHitBox", { BlockHitBox.INSTANCE }, TileHitBox::class.java),
    )

    val additionalTileRegistrations: List<TileRegistration> = listOf(
        TileRegistration("TileUYK43_ADS", TileUYK43_ADS::class.java),
        TileRegistration("TileUYK43_CD", TileUYK43_CD::class.java),
        TileRegistration("TileUYK43_LINK", TileUYK43_LINK::class.java),
        TileRegistration("TileUYK43_SPY1D", TileUYK43_SPY1D::class.java),
        TileRegistration("TileUYK43_WCS", TileUYK43_WCS::class.java),
        TileRegistration("TileUYK43_GunFCS", TileUYK43_GunFCS::class.java),
        TileRegistration("TileUYK43_BMD", TileUYK43_BMD::class.java),
        TileRegistration("TileUYK43_ACTS", TileUYK43_ACTS::class.java),
        TileRegistration("TileUYK44SatelliteTR", TileUYK44SatelliteTR::class.java),
        TileRegistration("TileUYK44DataLINK11", TileUYK44DataLINK11::class.java),
        TileRegistration("TileUYK44HarpoonMissile", TileUYK44HarpoonMissile::class.java),
        TileRegistration("TileUYK44MissileVLS", TileUYK44MissileVLS::class.java),
        TileRegistration("TileUYK44GunFCS", TileUYK44GunFCS::class.java),
        TileRegistration("TileUYK44MissileFCS", TileUYK44MissileFCS::class.java),
        TileRegistration("TileUYK44CIWS", TileUYK44CIWS::class.java),
        TileRegistration("TileUYK44SurfaceRadar", TileUYK44SurfaceRadar::class.java),
    )

    fun registerAll() {
        blockRegistrations.forEach { entry ->
            when (entry.registryName) {
                "SPY1D_V5", "SPY1D_V6" -> GameRegistry.registerBlock(entry.block(), ItemBigBlock::class.java, entry.registryName)
                "HitBoxBlock" -> GameRegistry.registerBlock(entry.block(), ItemBlockHitBox::class.java, entry.registryName)
                else -> GameRegistry.registerBlock(entry.block(), entry.registryName)
            }
            GameRegistry.registerTileEntity(entry.tileClass, entry.tileRegistryName)
        }
        additionalTileRegistrations.forEach { entry ->
            GameRegistry.registerTileEntity(entry.tileClass, entry.registryName)
        }
        GameRegistry.registerBlock(BlockCable, ItemBlockCable::class.java, "Cable")
        GameRegistry.registerTileEntity(TileCable::class.java, "TileCable")
        MissileDisplayCatalog.registerAll()
    }

    fun legacyBlockFor(registryName: String): Block? = when (registryName) {
        "asm:tile.UYK-43" -> BlockUYK43
        "asm:tile.UYK-44" -> BlockUYK44
        else -> null
    }
}
