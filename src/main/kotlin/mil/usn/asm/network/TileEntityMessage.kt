package mil.usn.asm.network

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.cable.getTileEntityAt
import mil.usn.asm.currentWorld
import mil.usn.asm.vector.Vec3I
import mil.usn.asm.vector.readVec3I
import mil.usn.asm.vector.writeVec3I
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

/**
 * Base class for every packet that targets a specific TileEntity by position.
 *
 * Rewritten from `network/TileEntityMessage.kt`. Handles the shared wire
 * framing — the target [pos], plus an optional [actsPos] — and resolves the
 * concrete world + tile on receipt.
 *
 * The [actsPos] field implements the mod's "world within a world" (ACTS)
 * addressing: normally a packet operates on the sender's own world, but if it
 * carries [actsPos], resolution first locates a `TileUYK43_ACTS` block at that
 * position in the host world and redirects the operation into that block's
 * separate "active ACTS (training) world". Because `acts`/`machineI.uyk43`
 * aren't rewritten yet, that redirection goes through the pluggable
 * [ActsWorldResolver] seam below — the normal (non-ACTS) path is fully
 * functional now, and installing a real resolver later needs no change here.
 */
abstract class TileEntityMessage : IMessage {

    var pos: Vec3I = Vec3I(0, 0, 0)
        private set

    var actsPos: Vec3I? = null
        private set

    /** Physical host-world position used for C2S reach/permission checks. */
    internal val serverAccessPos: Vec3I
        get() = actsPos ?: pos

    constructor()

    constructor(tileEntity: TileEntity) {
        this.pos = Vec3I(tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord)
        val world = tileEntity.worldObj
        if (world != null && ActsWorldResolver.installed.isActsWorld(world)) {
            this.actsPos = this.pos
        }
    }

    final override fun toBytes(buf: ByteBuf) {
        buf.writeVec3I(pos)
        val acts = actsPos
        buf.writeBoolean(acts != null)
        if (acts != null) buf.writeVec3I(acts)
        write(buf)
    }

    final override fun fromBytes(buf: ByteBuf) {
        buf.requireReadableBytes(13, "tile message header")
        pos = buf.readVec3I()
        actsPos = if (buf.readBoolean()) {
            buf.requireReadableBytes(12, "ACTS position")
            buf.readVec3I()
        } else {
            null
        }
        read(buf)
        require(!buf.isReadable) { "unexpected ${buf.readableBytes()} trailing packet bytes" }
    }

    /** Subclass payload serialization (everything after the pos/actsPos header). */
    protected abstract fun write(buf: ByteBuf)

    /** Subclass payload deserialization (everything after the pos/actsPos header). */
    protected abstract fun read(buf: ByteBuf)

    /** Resolves the world this message operates on — the ACTS world if [actsPos] is set and resolvable, else the context world. */
    protected fun getWorld(ctx: MessageContext): World? {
        val acts = actsPos ?: return ctx.currentWorld
        return ActsWorldResolver.installed.resolveActiveActsWorld(ctx.currentWorld, acts)
    }

    /** Resolves the target [TileEntity] within [getWorld], or null if the world/tile is unavailable. */
    protected fun getTileEntity(ctx: MessageContext): TileEntity? =
        getWorld(ctx)?.getTileEntityAt(pos)
}

/**
 * Seam for the ACTS "world within a world" mechanism, owned by the (not yet
 * rewritten) `acts` + `machineI.uyk43` modules. The default implementation
 * treats nothing as an ACTS world, so [TileEntityMessage]'s normal path works
 * unchanged; once ACTS is rewritten it installs a real resolver via
 * [ActsWorldResolver.installed].
 */
interface ActsWorldResolver {
    /** True if [world] is an ACTS (training) world — used when framing a packet to decide whether to attach `actsPos`. */
    fun isActsWorld(world: World): Boolean

    /**
     * Given the [hostWorld] a packet arrived in and the [actsPos] it carries,
     * locate the `TileUYK43_ACTS` block at that position and return its active
     * ACTS world, or null if there isn't one.
     */
    fun resolveActiveActsWorld(hostWorld: World, actsPos: Vec3I): World?

    companion object {
        /** No-op default: no world is ACTS, so ACTS redirection never happens. Replace once `acts` is rewritten. */
        private val NONE = object : ActsWorldResolver {
            override fun isActsWorld(world: World): Boolean = false
            override fun resolveActiveActsWorld(hostWorld: World, actsPos: Vec3I): World? = null
        }

        var installed: ActsWorldResolver = NONE
    }
}
