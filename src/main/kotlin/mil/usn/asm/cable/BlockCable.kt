package mil.usn.asm.cable

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.client.renderer.texture.IIconRegister
import net.minecraft.creativetab.CreativeTabs
import net.minecraft.entity.EntityLivingBase
import net.minecraft.item.Item
import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.IIcon
import net.minecraft.world.World

/** The three metadata variants of the physical ASM data cable. */
object BlockCable : BlockContainer(Material.iron), ICableConnectableBlock {
    private lateinit var textures: Array<IIcon>

    init {
        setBlockName("Cable")
        setBlockTextureName("asm:cable_0")
        setCreativeTab(AegisSystemMod.ASMTabs)
        setBlockBounds(0.35f, 0.35f, 0.35f, 0.65f, 0.65f, 0.65f)
    }

    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo =
        CableConnectableInfo(SignalKind.values().toSet())

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileCable()

    override fun hasTileEntity(metadata: Int): Boolean = true

    override fun isOpaqueCube(): Boolean = false

    override fun renderAsNormalBlock(): Boolean = false

    override fun damageDropped(metadata: Int): Int = metadata.coerceIn(0, CableKind.values().lastIndex)

    override fun onBlockPlacedBy(
        world: World,
        x: Int,
        y: Int,
        z: Int,
        entity: EntityLivingBase?,
        stack: ItemStack?,
    ) {
        TickEventManager.setUpdateAuto(world.isRemote)
    }

    override fun breakBlock(world: World, x: Int, y: Int, z: Int, oldBlock: net.minecraft.block.Block, metadata: Int) {
        super.breakBlock(world, x, y, z, oldBlock, metadata)
        TickEventManager.setUpdateAuto(world.isRemote)
    }

    @SideOnly(Side.CLIENT)
    override fun getSubBlocks(item: Item, tab: CreativeTabs?, entries: MutableList<Any?>) {
        CableKind.values().indices.forEach { entries.add(ItemStack(item, 1, it)) }
    }

    @SideOnly(Side.CLIENT)
    override fun registerBlockIcons(register: IIconRegister) {
        textures = Array(CableKind.values().size) { register.registerIcon("asm:cable_$it") }
    }

    @SideOnly(Side.CLIENT)
    override fun getIcon(side: Int, metadata: Int): IIcon =
        textures.getOrElse(metadata) { textures[0] }
}

class ItemBlockCable(block: net.minecraft.block.Block) : ItemBlock(block) {
    init {
        hasSubtypes = true
    }

    override fun getMetadata(damage: Int): Int = damage.coerceIn(0, CableKind.values().lastIndex)

    override fun getUnlocalizedName(stack: ItemStack): String =
        "${super.getUnlocalizedName(stack)}.${stack.itemDamage.coerceIn(0, CableKind.values().lastIndex)}"
}
