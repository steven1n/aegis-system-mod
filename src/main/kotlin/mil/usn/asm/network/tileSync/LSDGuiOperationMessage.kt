package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import net.minecraft.client.Minecraft
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.zip.GZIPInputStream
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
    }

    companion object : IMessageHandler<LSDGuiOperationMessage, IMessage> {
        override fun onMessage(message: LSDGuiOperationMessage, ctx: MessageContext): IMessage? {
            Logger.info("received LSD GUI operation: ${message.op.javaClass.simpleName}")
            message.op.run()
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
            fun read(buf: ByteBuf): Operation = when (buf.readByte().toInt()) {
                0 -> RecordedDataNames(buf)
                1 -> ToastMaximumRecordingTimeHasReached
                2 -> ToastEndOfRecordHasReached
                else -> error("unsupported operation tag")
            }
        }

        class RecordedDataNames(val names: List<String>) : Operation() {
            constructor(buf: ByteBuf) : this(
                DataInputStream(GZIPInputStream(ByteArrayInputStream(buf.readBytes(buf.readableBytes()).array()))).use { dis ->
                    val size = dis.readInt()
                    val list = mutableListOf<String>()
                    for (i in 0 until size) list.add(dis.readUTF())
                    list
                }
            )

            override fun write(buf: ByteBuf) {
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
