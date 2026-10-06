package mil.usn.asm.toolStruct

import mil.usn.asm.block.seat.EntitySeat
import net.minecraft.tileentity.TileEntity

interface ISeat {
    fun setSeat(id: Int, seat: EntitySeat)
    val seat: EntitySeat? get() = null
    val seatTile: TileEntity? get() = this as? TileEntity
}
