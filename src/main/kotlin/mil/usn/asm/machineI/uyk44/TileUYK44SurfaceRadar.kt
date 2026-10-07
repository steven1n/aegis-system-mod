package mil.usn.asm.machineI.uyk44

import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.radar.TileSurfaceRadarBase

class TileUYK44SurfaceRadar : TileUYK44(UYK44Type.SurfaceRadar) {
    val surfaceRadarPort = SlavePort<TileUYK44SurfaceRadar, TileSurfaceRadarBase>(this)

    val cdPort = MasterPort<TileUYK44SurfaceRadar, TileUYK43_CD>(
        this,
        listOf(TileUYK43_CD::class.java),
        SignalKind.Gray,
        { it.surfaceRadarPorts.availablePort() },
    )

    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))
    override val portContainer = PortsContainer(this, surfaceRadarPort, cdPort)
}
