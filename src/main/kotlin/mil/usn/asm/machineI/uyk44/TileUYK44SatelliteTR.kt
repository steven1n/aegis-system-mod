package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineO.nora1.TileNORA

class TileUYK44SatelliteTR : TileUYK44(UYK44Type.SatelliteTR) {
    override val info = CableConnectableInfo(setOf())

    val norPort by lazy { SlavePort<TileUYK44SatelliteTR, TileNORA>(this) }
    val cdPort by lazy { MasterPort<TileUYK44SatelliteTR, TileUYK43_CD>(this, listOf(TileUYK43_CD::class.java), SignalKind.Gray) }
}
