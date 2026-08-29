package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
// import mil.usn.asm.weapon.ciws.TileCIWS (stubbing)

class TileUYK44CIWS : TileUYK44(UYK44Type.CIWS) {
    override val info = CableConnectableInfo(setOf())

    val ciwsPort by lazy { SlavePort<TileUYK44CIWS, mil.usn.asm.cable.CableDevice>(this) }
    val wcsPort by lazy { MasterPort<TileUYK44CIWS, TileUYK43_WCS>(this, listOf(TileUYK43_WCS::class.java), SignalKind.White) }
}
