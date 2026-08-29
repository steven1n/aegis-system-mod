package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.radar.TileSPY1D

class TileUYK43_SPY1D : TileUYK43(UYK43Type.SPY1), CableDevice, mil.usn.asm.radar.IRadarAntenna {
    override fun canSeeEntityAt(pos: mil.usn.asm.vector.Vec3D, entity: net.minecraft.entity.Entity): Boolean = false
    val cdPort = SlavePort<TileUYK43_SPY1D, TileUYK43_CD>(this)
    private val spy1dPort0 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    private val spy1dPort1 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    private val spy1dPort2 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    private val spy1dPort3 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    val spy1dPorts = listOf(spy1dPort0, spy1dPort1, spy1dPort2, spy1dPort3)
    val connectedRadars: List<TileSPY1D>
        get() = spy1dPorts.mapNotNull { it.masterTile }

    var power: Boolean = false
        set(value) {
            field = value
            connectedRadars.forEach { it.power = value }
        }

    val isOperational: Boolean
        get() = power && connectedRadars.isNotEmpty()

    fun availableRadarPort(): SlavePort<TileUYK43_SPY1D, TileSPY1D> =
        spy1dPorts.firstOrNull { !it.hasConnection } ?: spy1dPorts.first()

    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))
    override val portContainer = PortsContainer(this, cdPort, *spy1dPorts.toTypedArray())
    override fun doSomethingPhase() {}
    override fun onUpdate() {}
}
