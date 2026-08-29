package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.weapon.mk141HMLauncher.TileHMLauncher

class TileUYK44HarpoonMissile : TileUYK44(UYK44Type.HarpoonMissile) {
    override val info = CableConnectableInfo(setOf())

    val launcherPort by lazy { SlavePort<TileUYK44HarpoonMissile, TileHMLauncher>(this) }
    val wcsPort by lazy { MasterPort<TileUYK44HarpoonMissile, TileUYK43_WCS>(this, listOf(TileUYK43_WCS::class.java), SignalKind.White) }
}
