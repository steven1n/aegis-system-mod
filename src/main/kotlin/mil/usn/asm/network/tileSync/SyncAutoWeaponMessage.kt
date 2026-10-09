package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B

/** Original packet 75: Tile header + signed round count. */
class SyncAutoWeaponMessage : TileEntityMessage {
    var rounds = 0
        private set
    constructor() : super()
    constructor(tile: TileCIWSBlock1B, rounds: Int) : super(tile) {
        require(rounds in 0..1550)
        this.rounds = rounds
    }
    override fun read(buf: ByteBuf) {
        require(buf.readableBytes() >= 4)
        rounds = buf.readInt()
        require(rounds in 0..1550)
    }
    override fun write(buf: ByteBuf) { buf.writeInt(rounds) }

    companion object : IMessageHandler<SyncAutoWeaponMessage, IMessage> {
        override fun onMessage(message: SyncAutoWeaponMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                CIWSMessageGuard.apply(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() },
                    message.pos, message.actsPos == null) { it.applyClientRounds(message.rounds) }
            }
            return null
        }
    }
}
