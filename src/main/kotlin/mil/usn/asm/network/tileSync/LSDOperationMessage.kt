package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.ByteBufUtils
import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.network.NetworkPayloadLimits
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.network.isSafeRecordingName
import mil.usn.asm.network.requireReadableBytes
import mil.usn.asm.radar.lsd.TileLSD

class LSDOperationMessage : TileEntityMessage {
    private lateinit var op: Operation

    constructor() : super()
    private constructor(lsd: TileLSD, op: Operation) : super(lsd) {
        this.op = op
    }

    override fun write(buf: ByteBuf) {
        op.write(buf)
    }

    override fun read(buf: ByteBuf) {
        require(buf.readableBytes() <= NetworkPayloadLimits.MAX_LSD_OPERATION_PAYLOAD_BYTES) {
            "LSD operation payload is too large"
        }
        op = Operation.read(buf)
    }

    companion object : IMessageHandler<LSDOperationMessage, IMessage> {
        override fun onMessage(message: LSDOperationMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER) return null
            val player = ctx.serverHandler.playerEntity
            TickEventManager.onServerTick {
                if (!ServerPacketGuard.canMutateTile(player, message, ServerTileAction.LSD_OPERATION)) {
                    return@onServerTick
                }
                val tile = message.getTileEntity(ctx) as? TileLSD
                if (tile != null) {
                    Logger.info("received LSD operation: ${message.op.javaClass.simpleName}")
                    message.op.run(tile)
                } else {
                    Logger.error("LSDOperationMessage: ${message.pos} is not TileLSD")
                }
            }
            return null
        }

        fun pause(lsd: TileLSD) = LSDOperationMessage(lsd, Operation.Pause)
        fun restart(lsd: TileLSD) = LSDOperationMessage(lsd, Operation.Restart)
        fun speed(lsd: TileLSD, speed: Int) = LSDOperationMessage(lsd, Operation.Speed(speed))
        fun showRadarOnly(tile: TileLSD) = LSDOperationMessage(tile, Operation.OpenShowRadarOnly)
        fun recordingRadar(tile: TileLSD) = LSDOperationMessage(tile, Operation.OpenRecordingRadar)
        fun recordedRadar(tile: TileLSD, name: String) = LSDOperationMessage(tile, Operation.OpenRecordedRadar(name))
        fun showRecordedDataNames(tile: TileLSD) = LSDOperationMessage(tile, Operation.ShowRecordedDataNames)
    }

    sealed class Operation {
        abstract fun write(buf: ByteBuf)
        abstract fun run(lsd: TileLSD)

        companion object {
            fun read(buf: ByteBuf): Operation {
                buf.requireReadableBytes(1, "LSD operation tag")
                return when (buf.readByte().toInt()) {
                0 -> Pause
                1 -> Restart
                2 -> {
                    buf.requireReadableBytes(4, "LSD playback speed")
                    Speed(buf.readInt())
                }
                3 -> OpenShowRadarOnly
                4 -> OpenRecordingRadar
                5 -> {
                    require(buf.readableBytes() <= NetworkPayloadLimits.MAX_RECORDING_NAME_WIRE_BYTES) {
                        "recording name payload is too large"
                    }
                    OpenRecordedRadar(ByteBufUtils.readUTF8String(buf))
                }
                6 -> ShowRecordedDataNames
                else -> error("unsupported operation tag")
                }
            }
        }

        object Pause : Operation() {
            override fun write(buf: ByteBuf) { buf.writeByte(0) }
            override fun run(lsd: TileLSD) { lsd.pause() }
        }

        object Restart : Operation() {
            override fun write(buf: ByteBuf) { buf.writeByte(1) }
            override fun run(lsd: TileLSD) { lsd.restart() }
        }

        class Speed(val speed: Int) : Operation() {
            init {
                require(speed in 1..NetworkPayloadLimits.MAX_LSD_PLAYBACK_SPEED) {
                    "LSD playback speed must be in 1..${NetworkPayloadLimits.MAX_LSD_PLAYBACK_SPEED}"
                }
            }

            override fun write(buf: ByteBuf) {
                buf.writeByte(2)
                buf.writeInt(speed)
            }
            override fun run(lsd: TileLSD) { lsd.playingSpeed(speed) }
        }

        object OpenShowRadarOnly : Operation() {
            override fun write(buf: ByteBuf) { buf.writeByte(3) }
            override fun run(lsd: TileLSD) { lsd.showRadarOnly() }
        }

        object OpenRecordingRadar : Operation() {
            override fun write(buf: ByteBuf) { buf.writeByte(4) }
            override fun run(lsd: TileLSD) { lsd.recordingRadar() }
        }

        class OpenRecordedRadar(val name: String) : Operation() {
            init {
                require(isSafeRecordingName(name)) { "unsafe recording name" }
            }

            override fun write(buf: ByteBuf) {
                buf.writeByte(5)
                ByteBufUtils.writeUTF8String(buf, name)
            }
            override fun run(lsd: TileLSD) { lsd.recordedRadar(name) }
        }

        object ShowRecordedDataNames : Operation() {
            override fun write(buf: ByteBuf) { buf.writeByte(6) }
            override fun run(lsd: TileLSD) { lsd.showRecordedDataNames() }
        }
    }
}
