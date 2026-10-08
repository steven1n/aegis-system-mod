package mil.usn.asm.machineI.uyk43

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.datalink.Link11

class TileUYK43_LINK : TileUYK43(UYK43Type.LINK), CableDevice {
    val cdPort = SlavePort<TileUYK43_LINK, TileUYK43_CD>(this)
    val uyk44Port = SlavePort<TileUYK43_LINK, TileUYK44DataLINK11>(this)
    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))
    override val portContainer = PortsContainer(this, cdPort, uyk44Port)
    override fun doSomethingPhase() {}

    internal val tileUSC42: TileUSC42?
        get() = uyk44Port.masterTile?.usc42Port?.masterTile
    internal val usc42Enabled: Boolean get() = tileUSC42?.power == true

    override fun initEntity() {
        TickEventManager.setUpdate()
        super.initEntity()
    }

    override fun invalidate() {
        if (worldObj?.isRemote == false) {
            cdPort.masterTile?.takeIf { it.linkPort.connection?.slaveTile === this }?.let(Link11::retire)
        }
        portContainer.disconnectAll()
        val remote = worldObj?.isRemote
        super.invalidate()
        if (remote != null) TickEventManager.setUpdateAuto(remote)
    }

    override fun onChunkUnload() {
        if (worldObj?.isRemote == false) {
            cdPort.masterTile?.takeIf { it.linkPort.connection?.slaveTile === this }?.let(Link11::retire)
        }
        portContainer.disconnectAll()
        if (isInited) TickEventManager.unRegisterCableTickUpdate(this)
        worldObj?.let { TickEventManager.setUpdateAuto(it.isRemote) }
        super.onChunkUnload()
    }
}
