package mil.usn.asm.machineI.uyk43

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.TickEventManager
import net.minecraft.client.Minecraft
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.world.World

/** The vanilla description is mode-only; the installed Tile owns its one graph refresh. */
@SideOnly(Side.CLIENT)
internal object UYK43ClientSync {
    fun receive(source: TileUYK43, packet: S35PacketUpdateTileEntity) {
        val receiptWorld = Minecraft.getMinecraft().theWorld ?: return
        val tag = packet.func_148857_g()?.copy() as? NBTTagCompound ?: return
        val action = packet.func_148853_f()
        val x = packet.func_148856_c()
        val y = packet.func_148855_d()
        val z = packet.func_148854_e()
        if (modeOf(tag, action) == null || !installed(source, receiptWorld, x, y, z)) return
        TickEventManager.onClientTick {
            apply(source, receiptWorld, Minecraft.getMinecraft().theWorld, x, y, z, action, tag)
        }
    }

    internal fun modeOf(tag: NBTTagCompound, action: Int): UYK43Type? {
        if (action != 0 || !tag.hasKey("mode", 3)) return null
        val ordinal = tag.getInteger("mode")
        return UYK43Type.values().getOrNull(ordinal)
    }

    internal fun installed(tile: TileUYK43, world: World, x: Int, y: Int, z: Int): Boolean =
        world.isRemote && tile.worldObj === world && !tile.isInvalid &&
            tile.xCoord == x && tile.yCoord == y && tile.zCoord == z &&
            world.blockExists(x, y, z) && world.getBlock(x, y, z) === BlockUYK43 &&
            world.getTileEntity(x, y, z) === tile

    internal fun apply(source: TileUYK43, receiptWorld: World, currentWorld: World?,
                       x: Int, y: Int, z: Int, action: Int, tag: NBTTagCompound,
                       send: () -> Unit = {
                           mil.usn.asm.network.PacketHandlerASM.sendPacketServer(
                               mil.usn.asm.network.tileSync.RequestCableConnectionDataMessage())
                       }): Boolean {
        val mode = modeOf(tag, action) ?: return false
        if (currentWorld !== receiptWorld || !installed(source, receiptWorld, x, y, z)) return false
        source.installPendingModeReplacement()
        val current = receiptWorld.getTileEntity(x, y, z) as? TileUYK43 ?: return false
        if (!installed(current, receiptWorld, x, y, z)) return false
        current.mode = mode
        val liveTile = receiptWorld.getTileEntity(x, y, z) as? TileUYK43 ?: return false
        if (liveTile.mode != mode || !installed(liveTile, receiptWorld, x, y, z)) return false
        liveTile.tryInitEntity()
        if (!installed(liveTile, receiptWorld, x, y, z)) return false
        liveTile.requestInstalledSnapshot(send)
        return true
    }
}
