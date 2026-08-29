package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.network.NetworkPayloadLimits
import mil.usn.asm.network.checkedNetworkCount
import mil.usn.asm.network.readBoundedGzip
import mil.usn.asm.network.requireFullyConsumed
import mil.usn.asm.network.requireReadableBytes
import mil.usn.asm.network.isSafeRecordingName
import net.minecraft.client.Minecraft
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.GZIPOutputStream
// import mil.usn.asm.gui.LSDEntityRadarGui

@Suppress("UNUSED_VARIABLE")
class LSDGuiOperationMessage : IMessage {
    private lateinit var op: Operation

    constructor() : super()
    private constructor(op: Operation) : super() {
        this.op = op
    }

    override fun toBytes(buf: ByteBuf) {
        op.write(buf)
    }

    override fun fromBytes(buf: ByteBuf) {
        op = Operation.read(buf)
        require(!buf.isReadable) { "unexpected ${buf.readableBytes()} trailing LSD GUI bytes" }
    }

    companion object : IMessageHandler<LSDGuiOperationMessage, IMessage> {
        override fun onMessage(message: LSDGuiOperationMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            TickEventManager.onClientTick {
                Logger.info("received LSD GUI operation: ${message.op.javaClass.simpleName}")
                message.op.run()
            }
            return null
        }

        fun recordedDataNames(names: List<String>) = LSDGuiOperationMessage(Operation.RecordedDataNames(names))
        fun toastMaximumRecordingTimeHasReached() = LSDGuiOperationMessage(Operation.ToastMaximumRecordingTimeHasReached)
        fun toastEndOfRecordHasReached() = LSDGuiOperationMessage(Operation.ToastEndOfRecordHasReached)
    }

    sealed class Operation {
        abstract fun write(buf: ByteBuf)
        abstract fun run()

        companion object {
            fun read(buf: ByteBuf): Operation {
                buf.requireReadableBytes(1, "LSD GUI operation tag")
                return when (buf.readByte().toInt()) {
                0 -> RecordedDataNames(buf)
                1 -> ToastMaximumRecordingTimeHasReached
                2 -> ToastEndOfRecordHasReached
                else -> error("unsupported operation tag")
                }
            }
        }

        class RecordedDataNames(val names: List<String>) : Operation() {
            constructor(buf: ByteBuf) : this(
                buf.readBoundedGzip().use { dis ->
                    val size = checkedNetworkCount(
                        dis.readInt(),
                        NetworkPayloadLimits.MAX_RECORDED_DATA_NAMES,
                        "recording name",
                    )
                    val list = mutableListOf<String>()
                    for (i in 0 until size) {
                        val name = dis.readUTF()
                        require(isSafeRecordingName(name)) { "unsafe recording name" }
                        list.add(name)
                    }
                    dis.requireFullyConsumed()
                    list
                }
            )

            override fun write(buf: ByteBuf) {
                require(names.size <= NetworkPayloadLimits.MAX_RECORDED_DATA_NAMES)
                require(names.all(::isSafeRecordingName))
                buf.writeByte(0)
                val baos = ByteArrayOutputStream()
                DataOutputStream(GZIPOutputStream(baos)).use { dos ->
                    dos.writeInt(names.size)
                    names.forEach { dos.writeUTF(it) }
                }
                buf.writeBytes(baos.toByteArray())
            }

            override fun run() {
                val screen = Minecraft.getMinecraft().currentScreen
                /* if (screen is LSDEntityRadarGui) {
                    screen.onRecordedDataNames(names)
                } */
            }
        }

        object ToastMaximumRecordingTimeHasReached : Operation() {
            override fun write(buf: ByteBuf) { buf.writeByte(1) }
            override fun run() {
                Logger.info("Toast: Maximum recording time has reached")
            }
        }

        object ToastEndOfRecordHasReached : Operation() {
            override fun write(buf: ByteBuf) { buf.writeByte(2) }
            override fun run() {
                Logger.info("Toast: End of record has reached")
            }
        }
    }
}
