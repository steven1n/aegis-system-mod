package mil.usn.asm.block.hitbox

import net.minecraft.block.Block
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
import net.minecraft.world.World

class ItemBigBlock(block: Block) : ItemBlock(block) {
    private val bigBlock: BigBlockContainer get() = field_150939_a as BigBlockContainer

    override fun onItemUse(stack: ItemStack, player: EntityPlayer, world: World, x: Int, y: Int, z: Int, side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean =
        BigBlockPlacement.place(bigBlock, stack, player, world, x, y, z, side)
}
