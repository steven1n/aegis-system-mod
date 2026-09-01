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
import net.minecraft.entity.Entity
import net.minecraft.item.Item
import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.IIcon
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.MovingObjectPosition
import net.minecraft.util.Vec3
import net.minecraft.world.World

/** The three metadata variants of the physical ASM data cable. */
object BlockCable : BlockContainer(Material.iron), ICableConnectableBlock {
    private lateinit var textures: Array<IIcon>

    init {
        setBlockName("Cable")
        setBlockTextureName("asm:cable_0")
        setCreativeTab(AegisSystemMod.ASMTabs)
        setBlockBounds(0.4f, 0.4f, 0.4f, 0.6f, 0.6f, 0.6f)
    }

    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo =
        CableConnectableInfo(SignalKind.values().toSet())

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileCable()

    override fun hasTileEntity(metadata: Int): Boolean = true

    override fun isOpaqueCube(): Boolean = false

    override fun renderAsNormalBlock(): Boolean = false

    /** The id is assigned only from ASMClientProxy; -1 keeps dedicated servers renderer-free. */
    override fun getRenderType(): Int = CableRenderType.id

    override fun getCollisionBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB? = null

    override fun addCollisionBoxesToList(
        world: World,
        x: Int,
        y: Int,
        z: Int,
        search: AxisAlignedBB,
        boxes: MutableList<Any?>,
        entity: Entity?,
    ) {
        CableGeometry.worldComponentsAt(world, x, y, z)
            .filter(search::intersectsWith)
            .forEach(boxes::add)
    }

    override fun getSelectedBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB =
        CableGeometry.worldSelectionEnvelopeAt(world, x, y, z)

    override fun collisionRayTrace(world: World, x: Int, y: Int, z: Int, from: Vec3, to: Vec3): MovingObjectPosition? {
        var nearest: MovingObjectPosition? = null
        var nearestDistance = Double.POSITIVE_INFINITY
        try {
            CableGeometry.shapeAt(world, x, y, z).localComponents().forEach { component ->
                setBlockBounds(
                    component.minX.toFloat(), component.minY.toFloat(), component.minZ.toFloat(),
                    component.maxX.toFloat(), component.maxY.toFloat(), component.maxZ.toFloat(),
                )
                val hit = super.collisionRayTrace(world, x, y, z, from, to) ?: return@forEach
                val distance = from.squareDistanceTo(hit.hitVec)
                if (distance < nearestDistance) {
                    nearest = hit
                    nearestDistance = distance
                }
            }
            return nearest
        } finally {
            setBlockBounds(0.4f, 0.4f, 0.4f, 0.6f, 0.6f, 0.6f)
        }
    }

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
        world.markBlockForUpdate(x, y, z)
    }

    override fun breakBlock(world: World, x: Int, y: Int, z: Int, oldBlock: net.minecraft.block.Block, metadata: Int) {
        super.breakBlock(world, x, y, z, oldBlock, metadata)
        TickEventManager.setUpdateAuto(world.isRemote)
    }

    override fun onNeighborBlockChange(world: World, x: Int, y: Int, z: Int, neighbor: net.minecraft.block.Block) {
        super.onNeighborBlockChange(world, x, y, z, neighbor)
        world.markBlockForUpdate(x, y, z)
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

    @SideOnly(Side.CLIENT)
    override fun getIconFromDamage(damage: Int): IIcon = BlockCable.getIcon(0, getMetadata(damage))

    override fun getUnlocalizedName(stack: ItemStack): String =
        "${super.getUnlocalizedName(stack)}.${stack.itemDamage.coerceIn(0, CableKind.values().lastIndex)}"
}
