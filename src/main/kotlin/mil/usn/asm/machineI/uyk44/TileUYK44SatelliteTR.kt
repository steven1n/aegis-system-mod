package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineO.nora1.TileNORA

class TileUYK44SatelliteTR : TileUYK44(UYK44Type.SatelliteTR) {
    override val info: CableConnectableInfo
        get() = BlockUYK44.getConnectableInfo(pos)

    val norPort = SlavePort<TileUYK44SatelliteTR, TileNORA>(this)
    val cdPort = MasterPort(this, listOf(TileUYK43_CD::class.java), SignalKind.Gray) { it.satellitePort }
    override val portContainer = PortsContainer(this, norPort, cdPort)

    override fun initEntity() {
        TickEventManager.setUpdateAuto(worldObj.isRemote)
        // Parent may replace this Tile for pending mode NBT; no child work follows.
        super.initEntity()
    }
}
