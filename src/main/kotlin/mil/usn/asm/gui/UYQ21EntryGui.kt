package mil.usn.asm.gui

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.machineI.uyq21.TileUYQ21
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.world.World

@SideOnly(Side.CLIENT)
class UYQ21EntryGui(player: EntityPlayer, world: World, tile: TileUYQ21) :
    UYQ21PowerGui(player, world, tile, false)
