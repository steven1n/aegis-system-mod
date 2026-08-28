package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import io.netty.buffer.ByteBuf
import mil.usn.asm.tileentity.CustomTileEntity

class PowerMessage(var te: CustomTileEntity?, var power: Boolean) : IMessage {
    constructor() : this(null, false)
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}
}

class RPowerMessage(var te: CustomTileEntity?) : IMessage {
    constructor() : this(null)
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}
}
