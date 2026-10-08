package mil.usn.asm.network

import cpw.mods.fml.relauncher.Side
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.tileentity.TileEntity
import mil.usn.asm.machineI.uyq21.TileUYQ21
import net.minecraft.world.World
import java.util.Collections
import java.util.WeakHashMap

/**
 * Implement this on every server-side GUI container that authorizes actions
 * against a TileEntity. A window id alone is not authorization: the container
 * must also prove which world and block it belongs to.
 */
interface TileBoundServerContainer {
    val boundWorld: World
    val boundPos: Vec3I
    fun permits(action: ServerTileAction): Boolean
}

/** Dedicated installed UYQ21 session branch; ordinary local tile guards remain unchanged. */
interface UYQ21PowerSession {
    fun allowOwnPowerOn(player: EntityPlayerMP, target: TileUYQ21, requested: Boolean): Boolean
    fun allowOwnPowerRead(player: EntityPlayerMP, target: TileUYQ21): Boolean
    fun allowRemote(player: EntityPlayerMP, target: TileEntity, mutation: Boolean): Boolean
}

enum class ServerTileAction {
    MODE_CHANGE,
    POWER_CHANGE,
    RADAR_CLEAR,
    LSD_OPERATION,
    LINK11_CHANGE,
}

enum class ServerPacketAccess {
    GLOBAL_READ,
    TILE_READ,
    TILE_MUTATION,
}

/** Machine-readable audit manifest for every currently registered C2S packet. */
data class ServerPacketPolicy(
    val discriminator: Int,
    val access: ServerPacketAccess,
    val maximumPayloadBytes: Int,
    val requiredAction: ServerTileAction? = null,
    val dispatchedToMainThread: Boolean = true,
)

object ServerPacketPolicies {
    val active: List<ServerPacketPolicy> = listOf(
        ServerPacketPolicy(
            PacketId.CLEAR_RADAR_DATA,
            ServerPacketAccess.TILE_MUTATION,
            25,
            ServerTileAction.RADAR_CLEAR,
        ),
        ServerPacketPolicy(
            PacketId.POWER,
            ServerPacketAccess.TILE_MUTATION,
            26,
            ServerTileAction.POWER_CHANGE,
        ),
        ServerPacketPolicy(PacketId.R_POWER, ServerPacketAccess.TILE_READ, 25),
        ServerPacketPolicy(PacketId.R_UYK_MODE, ServerPacketAccess.TILE_READ, 25),
        ServerPacketPolicy(
            PacketId.UYK_MODE_SET,
            ServerPacketAccess.TILE_MUTATION,
            29,
            ServerTileAction.MODE_CHANGE,
        ),
        ServerPacketPolicy(
            PacketId.UYK44_MODE_SET,
            ServerPacketAccess.TILE_MUTATION,
            29,
            ServerTileAction.MODE_CHANGE,
        ),
        ServerPacketPolicy(
            PacketId.LSD_OPERATION,
            ServerPacketAccess.TILE_MUTATION,
            25 + NetworkPayloadLimits.MAX_LSD_OPERATION_PAYLOAD_BYTES,
            ServerTileAction.LSD_OPERATION,
        ),
        ServerPacketPolicy(PacketId.REQUEST_CABLE_CONNECTION_DATA, ServerPacketAccess.GLOBAL_READ, 0),
        ServerPacketPolicy(PacketId.REQUEST_RADAR_ENABLED, ServerPacketAccess.TILE_READ, 25),
        ServerPacketPolicy(PacketId.SET_LINK11_SETTING, ServerPacketAccess.TILE_MUTATION, 33,
            ServerTileAction.LINK11_CHANGE),
        ServerPacketPolicy(PacketId.REQUEST_LINK11_SETTING, ServerPacketAccess.TILE_READ, 25),
    )

    init {
        require(active.all { it.maximumPayloadBytes >= 0 && it.dispatchedToMainThread })
        require(active.all {
            (it.access == ServerPacketAccess.TILE_MUTATION) == (it.requiredAction != null)
        }) { "mutation policies must declare one GUI capability" }
        require(active.map { Side.SERVER to it.discriminator }.distinct().size == active.size) {
            "duplicate server packet discriminator in security manifest"
        }
    }

    fun byDiscriminator(discriminator: Int): ServerPacketPolicy? =
        active.firstOrNull { it.discriminator == discriminator }
}

object ServerPacketGuard {
    const val MAX_TILE_DISTANCE_SQUARED: Double = 64.0

    fun canReadTile(player: EntityPlayerMP, message: TileEntityMessage): Boolean =
        canReach(player, message.serverAccessPos)

    fun canMutateTile(
        player: EntityPlayerMP,
        message: TileEntityMessage,
        action: ServerTileAction,
    ): Boolean {
        val pos = message.serverAccessPos
        val world = player.worldObj ?: return false
        if (!canReach(player, pos)) return false
        if (!player.capabilities.allowEdit || !world.canMineBlock(player, pos.x, pos.y, pos.z)) return false

        val open = player.openContainer
        val bound = open as? TileBoundServerContainer ?: return false
        return open !== player.inventoryContainer &&
            bound.boundWorld === world &&
            bound.boundPos == pos &&
            bound.permits(action) &&
            open.canInteractWith(player)
    }

    fun canReach(player: EntityPlayerMP, pos: Vec3I): Boolean {
        val world = player.worldObj ?: return false
        if (!world.blockExists(pos.x, pos.y, pos.z)) return false
        return distanceSquaredToBlockCenter(player.posX, player.posY, player.posZ, pos) <=
            MAX_TILE_DISTANCE_SQUARED
    }

    internal fun distanceSquaredToBlockCenter(
        playerX: Double,
        playerY: Double,
        playerZ: Double,
        pos: Vec3I,
    ): Double {
        val dx = playerX - (pos.x + 0.5)
        val dy = playerY - (pos.y + 0.5)
        val dz = playerZ - (pos.z + 0.5)
        return dx * dx + dy * dy + dz * dz
    }
}

/** Per-player tick limiter used for global snapshot requests. */
internal class TickRateLimiter<K>(private val minimumIntervalTicks: Long) {
    private val lastAccepted = HashMap<K, Long>()

    init {
        require(minimumIntervalTicks >= 0)
    }

    @Synchronized
    fun tryAcquire(key: K, now: Long): Boolean {
        val previous = lastAccepted[key]
        if (previous != null && now >= previous && now - previous < minimumIntervalTicks) return false
        lastAccepted[key] = now
        return true
    }
}

object ServerPacketRateLimits {
    private const val CABLE_REQUEST_INTERVAL_TICKS = 40L
    private val cableRequests = Collections.synchronizedMap(
        WeakHashMap<EntityPlayerMP, Long>(),
    )

    fun allowCableSnapshot(player: EntityPlayerMP): Boolean {
        val now = player.worldObj?.totalWorldTime ?: return false
        synchronized(cableRequests) {
            val previous = cableRequests[player]
            if (previous != null && now >= previous && now - previous < CABLE_REQUEST_INTERVAL_TICKS) {
                return false
            }
            cableRequests[player] = now
            return true
        }
    }
}
