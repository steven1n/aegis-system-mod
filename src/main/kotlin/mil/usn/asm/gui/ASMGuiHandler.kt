package mil.usn.asm.gui

import cpw.mods.fml.common.network.IGuiHandler
import mil.usn.asm.Logger
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk44.TileUYK44
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.world.World

/**
 * Forge GUI routing seam.
 *
 * The original GUI/container classes have not been migrated yet. Registering
 * this handler makes calls to `openGui` safe and gives each future GUI module a
 * single place to install its factory without changing the mod entry point.
 */
object ASMGuiHandler : IGuiHandler {
    override fun getServerGuiElement(
        id: Int,
        player: EntityPlayer,
        world: World,
        x: Int,
        y: Int,
        z: Int,
    ): Any? {
        val pos = Vec3I(x, y, z)
        return when (GuiId.getById(id)) {
            GuiId.UYK43 -> if (world.getTileEntity(x, y, z) is TileUYK43) {
                TileModeContainer(
                    world,
                    pos,
                    TileUYK43::class.java,
                    player as? EntityPlayerMP,
                )
            } else null
            GuiId.UYK44 -> if (world.getTileEntity(x, y, z) is TileUYK44) {
                TileModeContainer(world, pos, TileUYK44::class.java)
            } else null
            else -> unresolved(id, "server")
        }
    }

    override fun getClientGuiElement(
        id: Int,
        player: EntityPlayer,
        world: World,
        x: Int,
        y: Int,
        z: Int,
    ): Any? = when (GuiId.getById(id)) {
        GuiId.UYK43 -> (world.getTileEntity(x, y, z) as? TileUYK43)?.let {
            UYK43ModeSelectionGui(player, world, it)
        }
        GuiId.UYK44 -> (world.getTileEntity(x, y, z) as? TileUYK44)?.let {
            UYK44ModeSelectionGui(player, world, it)
        }
        else -> unresolved(id, "client")
    }

    private fun unresolved(id: Int, side: String): Any? {
        val gui = GuiId.getById(id)
        if (gui == null) {
            Logger.warn("Rejected unknown GUI id {} on {}", id, side)
        } else {
            Logger.warn("GUI {} is not migrated yet on {}", gui, side)
        }
        return null
    }
}
