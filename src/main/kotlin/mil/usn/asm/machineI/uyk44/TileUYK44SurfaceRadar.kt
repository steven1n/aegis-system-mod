package mil.usn.asm.machineI.uyk44

import mil.usn.asm.cable.MasterPort
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.tileentity.CustomTileEntity

class TileUYK44SurfaceRadar : CustomTileEntity(), mil.usn.asm.cable.CableDevice, mil.usn.asm.radar.IRadarAntenna {
    override fun canSeeEntityAt(pos: mil.usn.asm.vector.Vec3D, entity: net.minecraft.entity.Entity): Boolean = false
    override val info = mil.usn.asm.cable.CableConnectableInfo(setOf())

    val cdPort: MasterPort<TileUYK44SurfaceRadar, TileUYK43_CD> by lazy {
        MasterPort<TileUYK44SurfaceRadar, TileUYK43_CD>(this, listOf(TileUYK43_CD::class.java), mil.usn.asm.cable.SignalKind.White)
    }
    // MasterPort<TileUYK44SurfaceRadar, TileUYK43_CD> = MasterPort<TileUYK44SurfaceRadar, TileUYK43_CD>(this, listOf(TileUYK43_CD::class.java), mil.usn.asm.cable.SignalKind.White)
}
