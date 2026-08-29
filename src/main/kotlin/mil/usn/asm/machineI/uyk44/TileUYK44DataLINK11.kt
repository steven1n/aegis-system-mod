package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineO.usc42.TileUSC42

class TileUYK44DataLINK11 : TileUYK44(UYK44Type.DataLINK11) {
    override val info = CableConnectableInfo(setOf())

    val usc42Port by lazy { SlavePort<TileUYK44DataLINK11, TileUSC42>(this) }
    val uyk43Port by lazy { MasterPort<TileUYK44DataLINK11, TileUYK43_LINK>(this, listOf(TileUYK43_LINK::class.java), SignalKind.Gray) }
}
