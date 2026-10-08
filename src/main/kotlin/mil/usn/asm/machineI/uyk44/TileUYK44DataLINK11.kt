package mil.usn.asm.machineI.uyk44
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineO.usc42.TileUSC42

class TileUYK44DataLINK11 : TileUYK44(UYK44Type.DataLINK11) {
    override val info: CableConnectableInfo
        get() = BlockUYK44.getConnectableInfo(pos)

    val usc42Port = SlavePort<TileUYK44DataLINK11, TileUSC42>(this)
    val uyk43Port = MasterPort(this, listOf(TileUYK43_LINK::class.java), SignalKind.Gray) { it.uyk44Port }
    override val portContainer = PortsContainer(this, uyk43Port, usc42Port)

    override fun initEntity() {
        TickEventManager.setUpdateAuto(worldObj.isRemote)
        super.initEntity()
    }

    override fun invalidate() {
        portContainer.disconnectAll()
        val remote = worldObj?.isRemote
        super.invalidate()
        if (remote != null) TickEventManager.setUpdateAuto(remote)
    }

    override fun onChunkUnload() {
        portContainer.disconnectAll()
        if (isInited) TickEventManager.unRegisterCableTickUpdate(this)
        worldObj?.let { TickEventManager.setUpdateAuto(it.isRemote) }
        super.onChunkUnload()
    }
}
