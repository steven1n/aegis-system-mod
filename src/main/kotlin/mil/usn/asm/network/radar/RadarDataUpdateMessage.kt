package mil.usn.asm.network.radar
import cpw.mods.fml.common.network.simpleimpl.IMessage
import io.netty.buffer.ByteBuf
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
class RadarDataUpdateMessage(val added: Any?, val update: Any?, val del: Any?, val map: Any?) : IMessage {
    constructor() : this(null, null, null, null)
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}
}
