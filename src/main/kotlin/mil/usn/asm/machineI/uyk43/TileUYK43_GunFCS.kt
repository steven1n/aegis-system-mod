package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableDevice

class TileUYK43_GunFCS : TileUYK43(UYK43Type.GunFCS), CableDevice {
    override fun doResetPhase() {}
    override fun doConnectPhase() {}
    override fun doSomethingPhase() {}
    override fun onUpdate() {}
}
