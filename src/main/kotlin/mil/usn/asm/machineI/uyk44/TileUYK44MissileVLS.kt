package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.weapon.vls.TileVLS

class TileUYK44MissileVLS : TileUYK44(UYK44Type.MissileVLS) {
    override val info = CableConnectableInfo(setOf())

    val vlsPort by lazy { SlavePort<TileUYK44MissileVLS, TileVLS>(this) }
    val wcsPort by lazy { MasterPort<TileUYK44MissileVLS, TileUYK43_WCS>(this, listOf(TileUYK43_WCS::class.java), SignalKind.White) }
}
