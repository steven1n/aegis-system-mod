package mil.usn.asm.block.hitbox

import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB

/** Deterministic transaction adapter; production uses the same [BigBlockPlacement.place] path. */
internal class BigBlockTestWorld : BigBlockPlacement.Access {
    private data class Cell(val block: Block, val meta: Int, val tile: TileEntity? = null)
    private val cells = mutableMapOf<BigBlockPos, Cell>()
    private val air = object : Block(Material.air) {}
    var failSetAt: Int? = null
    var failLinkAt: Int? = null
    var blocked: BigBlockPos? = null
    var entityCollision = false
    var topologyChanges = 0
    var rollbackEntries = 0
    var rollbackExits = 0
    var consumes = 0
    var placements = 0
    private var writes = 0
    private var links = 0

    override val remote = false
    override fun block(pos: BigBlockPos): Block = cells[pos]?.block ?: air
    override fun metadata(pos: BigBlockPos): Int = cells[pos]?.meta ?: 0
    override fun tile(pos: BigBlockPos): TileEntity? = cells[pos]?.tile
    override fun exists(pos: BigBlockPos) = pos.y in 0..255
    override fun canEdit(pos: BigBlockPos) = true
    override fun replaceable(pos: BigBlockPos) = pos != blocked && block(pos) === air
    override fun canPlace(block: BigBlockContainer, pos: BigBlockPos) = pos != blocked
    override fun noEntityCollision(box: AxisAlignedBB) = !entityCollision
    override fun set(pos: BigBlockPos, block: Block, metadata: Int): Boolean {
        writes++
        if (writes == failSetAt) return false
        cells[pos] = Cell(block, metadata, if (block === BlockHitBox.INSTANCE) TileHitBox() else null)
        return true
    }
    override fun setTile(pos: BigBlockPos, tile: TileEntity) { cells[pos] = Cell(block(pos), metadata(pos), tile) }
    override fun linkProxy(pos: BigBlockPos, core: BigBlockPos): Boolean {
        links++
        if (links == failLinkAt) return false
        (tile(pos) as TileHitBox).linkTo(core)
        return true
    }
    override fun clear(pos: BigBlockPos) { cells.remove(pos) }
    override fun restore(pos: BigBlockPos, block: Block, metadata: Int, tile: TileEntity?) {
        if (block === air) cells.remove(pos) else cells[pos] = Cell(block, metadata, tile)
    }
    override fun rollback(cells: Set<BigBlockPos>, action: () -> Unit) {
        rollbackEntries++
        try {
            action()
        } finally {
            rollbackExits++
        }
    }
    override fun placed(core: BigBlockPos, block: BigBlockContainer) { placements++ }
    override fun consume() { consumes++ }
    override fun topologyChanged() { topologyChanges++ }

    fun structureCells(): Set<BigBlockPos> = cells.keys.toSet()
    fun linkedProxyCount(core: BigBlockPos) = cells.values.count { (it.tile as? TileHitBox)?.corePos == core }
}
