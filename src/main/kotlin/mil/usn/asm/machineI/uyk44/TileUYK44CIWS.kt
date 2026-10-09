package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B

class TileUYK44CIWS : TileUYK44(UYK44Type.CIWS) {
    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))

    val ciwsPort = SlavePort<TileUYK44CIWS, TileCIWSBlock1B>(this)
    val wcsPort = MasterPort(this, listOf(TileUYK43_WCS::class.java), SignalKind.Gray) { it.ciwsPorts.availablePort() }
    override val portContainer = PortsContainer(this, wcsPort, ciwsPort)
}
