package mil.usn.asm.display

import cpw.mods.fml.common.registry.GameRegistry

/** Additive exhibit registration, kept separate from the original-catalog manifest. */
object MissileDisplayCatalog {
    val registrations: List<Pair<MissileDisplayKind, BlockMissileDisplay>> =
        MissileDisplayKind.values().map { it to BlockMissileDisplay(it) }

    fun registerAll() {
        registrations.forEach { (kind, block) ->
            GameRegistry.registerBlock(block, kind.registryName)
        }
        GameRegistry.registerTileEntity(TileMissileDisplay::class.java, "TileMissileDisplay")
    }

    fun kindFor(block: net.minecraft.block.Block): MissileDisplayKind? =
        registrations.firstOrNull { it.second === block }?.first
}
