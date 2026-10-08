package mil.usn.asm.gui

import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.TileBoundServerContainer
import mil.usn.asm.network.Link11ServerSession
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.datalink.Link11Route
import mil.usn.asm.datalink.installed
import mil.usn.asm.datalink.installedLink11Route
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.inventory.Container
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import org.apache.logging.log4j.LogManager

/**
 * Server-authoritative session for the two mode-selection screens.
 *
 * The container carries no inventory slots; its purpose is to bind a Forge
 * window id to one live TileEntity so C2S mode packets can prove that the
 * player actually opened that machine and is still close enough to use it.
 */
class TileModeContainer(
    override val boundWorld: World,
    override val boundPos: Vec3I,
    private val expectedTileType: Class<out TileEntity>,
    subscriber: EntityPlayerMP? = null,
) : Container(), TileBoundServerContainer, Link11ServerSession {
    override fun permits(action: ServerTileAction): Boolean =
        action == ServerTileAction.MODE_CHANGE || action == ServerTileAction.POWER_CHANGE

    private val launchingItemTile = if (boundWorld.blockExists(boundPos.x, boundPos.y, boundPos.z)) {
        boundWorld.getTileEntity(boundPos.x, boundPos.y, boundPos.z) as? TileUYK43_CD
    } else null
    // A window may open on None and select LINK before its first 83. Capture only then.
    private var linkTile: TileUYK43_LINK? = null
    private var enrolled: Link11Route? = null
    private var cleanupBinding: Link11Route? = null
    private var bindingRetired = false
    private var lastLinkReadTick: Long? = null
    private var lastLinkMutationTick: Long? = null
    private var subscribedAccess: mil.usn.asm.radarEntity.server.ServerEntityRadarAccess? = null
    private var radarSubscriber: EntityPlayerMP? = null
    private val accessChange: (mil.usn.asm.radarEntity.server.ServerEntityRadarAccess?,
        mil.usn.asm.radarEntity.server.ServerEntityRadarAccess?) -> Unit = { _, next ->
        val player = radarSubscriber
        if (player != null && subscribedAccess !== next) {
            subscribedAccess?.radarDataUnRequest(player)
            subscribedAccess = null
            if (next != null) {
                try {
                    next.radarDataRequestShare(player)
                    subscribedAccess = next
                } catch (failure: Throwable) {
                    next.radarDataUnRequest(player)
                    LogManager.getLogger("AegisSystemMod/Link11").error("radar snapshot subscription failed", failure)
                }
            }
        }
    }

    init {
        if (subscriber != null) {
            launchingItemTile?.requestShareLIData(subscriber)
            if (launchingItemTile != null) {
                radarSubscriber = subscriber
                launchingItemTile.subscribeLink11Access(accessChange)
                accessChange(null, launchingItemTile.erAccess)
            }
        }
    }

    override fun authorizeLink11(player: EntityPlayerMP, cd: TileUYK43_CD, mutation: Boolean,
                                 requestedMode: Link11Mode?): Boolean =
        authorizeLink11AtTick(player, cd, mutation, requestedMode, boundWorld.totalWorldTime)

    /** Same production guard with an explicit clock for headless World fixtures. */
    internal fun authorizeLink11AtTick(player: EntityPlayerMP, cd: TileUYK43_CD, mutation: Boolean,
                                       requestedMode: Link11Mode?, now: Long): Boolean {
        val world = player.worldObj ?: return false
        val cleanupAllowed = mutation && requestedMode == Link11Mode.Single &&
            cleanupBinding?.cd === cd && cleanupBinding?.link === linkTile
        if (bindingRetired && !cleanupAllowed) return false
        if (world !== boundWorld || world.isRemote ||
            !world.blockExists(boundPos.x, boundPos.y, boundPos.z) ||
            !world.blockExists(cd.xCoord, cd.yCoord, cd.zCoord)) {
            if (enrolled != null) bindingRetired = true
            enrolled = null
            cleanupBinding = null
            return false
        }
        val currentLink = world.getTileEntity(boundPos.x, boundPos.y, boundPos.z) as? TileUYK43_LINK
        val link = linkTile ?: currentLink ?: return false
        if (linkTile != null && currentLink !== linkTile) {
            bindingRetired = true
            cleanupBinding = null
        }
        if (link.mode != UYK43Type.LINK || !installed(world, link) ||
            world.getTileEntity(boundPos.x, boundPos.y, boundPos.z) !== link || !installed(world, cd)) {
            if (enrolled != null) bindingRetired = true
            enrolled = null
            cleanupBinding = null
            return false
        }
        // Temporary range/edit denials do not prove a captured route identity changed. Keep the
        // session binding so an authorized Single cleanup can still run if power is later lost.
        if (bindingRetired && !cleanupAllowed || !canInteractWith(player) ||
            !player.capabilities.allowEdit || !world.canMineBlock(player, link.xCoord, link.yCoord, link.zCoord) ||
            !world.canMineBlock(player, cd.xCoord, cd.yCoord, cd.zCoord)) return false
        val saved = enrolled
        val leg = cd.linkPort.connection
        val cleanup = cleanupAllowed && cleanupBinding?.link === link &&
            leg != null && leg.from === cd.linkPort && leg.to === link.cdPort &&
            leg.signalKind == SignalKind.Gray && cd.linkPort.accept && link.cdPort.accept &&
            link.cdPort.connection === leg
        if (!cleanup) {
            val route = installedLink11Route(cd, mutation && requestedMode != Link11Mode.Single)
            if (route == null || route.link !== link ||
                saved != null && (saved.cd !== route.cd || saved.link !== route.link ||
                    saved.bridge !== route.bridge || saved.usc !== route.usc)) {
                if (enrolled != null) bindingRetired = true
                enrolled = null
                return false
            }
            if (saved == null) {
                if (mutation) return false // only a first authorized 83 may enroll
                enrolled = route
                cleanupBinding = route
                linkTile = link
            }
        }
        val previous = if (mutation) lastLinkMutationTick else lastLinkReadTick
        if (previous != null && (now < previous || now - previous < 5L)) {
            if (now < previous) {
                enrolled = null
                bindingRetired = true
                cleanupBinding = null
            }
            return false
        }
        if (mutation) lastLinkMutationTick = now else lastLinkReadTick = now
        return true
    }

    override fun canInteractWith(player: EntityPlayer): Boolean {
        if (player.worldObj !== boundWorld) return false
        if (!boundWorld.blockExists(boundPos.x, boundPos.y, boundPos.z)) return false
        val tile = boundWorld.getTileEntity(boundPos.x, boundPos.y, boundPos.z) ?: return false
        if (tile.isInvalid || !expectedTileType.isInstance(tile)) return false
        return ServerPacketGuard.distanceSquaredToBlockCenter(
            player.posX,
            player.posY,
            player.posZ,
            boundPos,
        ) <= ServerPacketGuard.MAX_TILE_DISTANCE_SQUARED
    }

    override fun onContainerClosed(player: EntityPlayer) {
        if (player is EntityPlayerMP) {
            launchingItemTile?.unRequestLIData(player)
            launchingItemTile?.unsubscribeLink11Access(accessChange)
            subscribedAccess?.radarDataUnRequest(player)
            subscribedAccess = null
            radarSubscriber = null
        }
        enrolled = null
        cleanupBinding = null
        bindingRetired = true
        lastLinkReadTick = null
        lastLinkMutationTick = null
        super.onContainerClosed(player)
    }
}
