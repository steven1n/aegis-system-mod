package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineO.fcS2.TileFCS2
import mil.usn.asm.machineO.spq_9.TileSPQ9
import mil.usn.asm.weapon.TileNavalGun
import mil.usn.asm.TickEventManager

class TileUYK44GunFCS : TileUYK44(UYK44Type.GunFCS) {
    override val info = CableConnectableInfo(setOf())

    val gunPort by lazy { SlavePort<TileUYK44GunFCS, TileNavalGun>(this) }
    val fcsPort by lazy { MasterPort<TileUYK44GunFCS, TileFCS2>(this, listOf(TileFCS2::class.java), SignalKind.White) }
    val spqPort by lazy { MasterPort<TileUYK44GunFCS, TileSPQ9>(this, listOf(TileSPQ9::class.java), SignalKind.White) }
    val controllerPort by lazy { MasterPort<TileUYK44GunFCS, mil.usn.asm.cable.CableDevice>(this, null, SignalKind.Gray) } // Generic ControllerPort

    val controller: IGunController<*>?
        get() = controllerPort.connection?.slaveTile as? IGunController<*>

    override fun doSomethingPhase() {
        val gun = gunPort.masterTile
        val type = gun?.fcsType

        val needUpdate = if (type == null) {
            setAccept(fcs = true, spq = true)
        } else {
            when (type) {
                TileNavalGun.FCSType.Type1 -> setAccept(fcs = true, spq = false)
                TileNavalGun.FCSType.Type2 -> setAccept(fcs = false, spq = true)
            }
        }
        
        if (needUpdate) {
            TickEventManager.setUpdate()
        }
    }

    private fun setAccept(fcs: Boolean, spq: Boolean): Boolean {
        val result = fcsPort.accept != fcs || spqPort.accept != spq
        fcsPort.accept = fcs
        spqPort.accept = spq
        return result
    }
}
