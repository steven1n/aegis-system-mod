package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.SlavePort

class TileUYK43_SPY1D : TileUYK43(UYK43Type.SPY1), CableDevice, mil.usn.asm.radar.IRadarAntenna {
    override fun canSeeEntityAt(pos: mil.usn.asm.vector.Vec3D, entity: net.minecraft.entity.Entity): Boolean = false
    val cdPort = SlavePort<TileUYK43_SPY1D, TileUYK43_CD>(this)
    override fun doResetPhase() {}
    override fun doConnectPhase() {}
    override fun doSomethingPhase() {}
    override fun onUpdate() {}
}
