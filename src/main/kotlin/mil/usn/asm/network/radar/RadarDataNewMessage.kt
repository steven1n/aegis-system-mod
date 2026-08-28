package mil.usn.asm.network.radar

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.radarEntity.debugPoint.DebugPointInfo
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.vector.Vec3I

class RadarDataNewMessage(
    val entityList: Collection<ServerRadarEntityData>,
    val debugPoints: Collection<DebugPointInfo>,
    val radarSearchPosition: Vec3I?
) : IMessage {
    constructor() : this(emptyList(), emptyList(), null)

    override fun fromBytes(buf: ByteBuf) {
        // TODO: Implement
    }

    override fun toBytes(buf: ByteBuf) {
        // TODO: Implement
    }

    companion object : IMessageHandler<RadarDataNewMessage, IMessage?> {
        override fun onMessage(message: RadarDataNewMessage, ctx: MessageContext): IMessage? {
            // TODO: Implement client side handler
            return null
        }
    }
}
