package mil.usn.asm.block.hitbox

import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
import net.minecraft.world.World
import net.minecraft.block.Block

class ItemBlockHitBox(block: Block) : ItemBlock(block) {
    override fun onItemUse(stack: ItemStack, player: net.minecraft.entity.player.EntityPlayer, world: World, x: Int, y: Int, z: Int, side: Int, hitX: Float, hitY: Float, hitZ: Float) = false
}
