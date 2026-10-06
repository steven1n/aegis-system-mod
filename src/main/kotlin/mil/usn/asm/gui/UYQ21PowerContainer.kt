package mil.usn.asm.gui

import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.TileBoundServerContainer
import mil.usn.asm.network.UYQ21PowerSession
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.inventory.Container
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ChatComponentText
import net.minecraft.world.World

/** One server window for Entry and Power views; the displayed view grants no authority. */
class UYQ21PowerContainer private constructor(
    private val opener: EntityPlayer,
    private val console: TileUYQ21,
    private val installedSeat: EntitySeat?,
    private val ads: TileUYK43_ADS?,
    private val cd: TileUYK43_CD?,
) : Container(), TileBoundServerContainer, UYQ21PowerSession {
    override val boundWorld: World = requireNotNull(console.worldObj)
    override val boundPos = Vec3I(console.xCoord, console.yCoord, console.zCoord)
    private val capturedTargets = LinkedHashMap<Vec3I, TileEntity>()
    private var targetsCaptured = false
    private var closed = false
    private val budget = UYQ21PowerBudget()
    private var lastNotice = Long.MIN_VALUE

    override fun permits(action: ServerTileAction): Boolean = action == ServerTileAction.POWER_CHANGE

    override fun canInteractWith(player: EntityPlayer): Boolean {
        if (closed || player !== opener || player.worldObj !== boundWorld) return false
        if (!boundWorld.blockExists(boundPos.x, boundPos.y, boundPos.z) ||
            boundWorld.getTileEntity(boundPos.x, boundPos.y, boundPos.z) !== console || console.isInvalid) return false
        if (ServerPacketGuard.distanceSquaredToBlockCenter(player.posX, player.posY, player.posZ, boundPos) >
            ServerPacketGuard.MAX_TILE_DISTANCE_SQUARED) return false
        if (!player.capabilities.allowEdit || !boundWorld.canMineBlock(player, boundPos.x, boundPos.y, boundPos.z)) return false
        val seat = installedSeat ?: return false
        if (!console.ownsSeat(seat) || player.ridingEntity !== seat || seat.riddenByEntity !== player) return false
        if (console.mode != mil.usn.asm.machineI.uyq21.UYQ21Mode.Missile ||
            !console.adsPort.hasConnection || console.wcsPort.hasConnection) return false
        val linkedCD = cd ?: return false
        val linkedADS = ads ?: return false
        if (linkedADS.isInvalid || linkedADS.worldObj !== boundWorld ||
            !boundWorld.blockExists(linkedADS.xCoord, linkedADS.yCoord, linkedADS.zCoord) ||
            boundWorld.getTileEntity(linkedADS.xCoord, linkedADS.yCoord, linkedADS.zCoord) !== linkedADS) return false
        if (console.adsPort.connection?.slaveTile !== ads || linkedADS.cdPort.masterTile !== cd ||
            linkedCD.adsPort.connection?.slaveTile !== ads || console.tileCD !== cd ||
            linkedCD.isInvalid || linkedCD.worldObj !== boundWorld ||
            !boundWorld.blockExists(linkedCD.xCoord, linkedCD.yCoord, linkedCD.zCoord) ||
            boundWorld.getTileEntity(linkedCD.xCoord, linkedCD.yCoord, linkedCD.zCoord) !== linkedCD ||
            linkedCD.actsMode != mil.usn.asm.enums.ActsMode.Normal) return false
        return true
    }

    override fun allowOwnPowerOn(player: EntityPlayerMP, target: TileUYQ21, requested: Boolean): Boolean {
        if (!ownsRequestedPowerOn(console, target, requested) || player.openContainer !== this ||
            !canInteractWith(player)) return false
        if (!TickEventManager.canBCheck(false)) {
            notice(player, "Power network is settling; try again")
            return false
        }
        if (cd?.getNormalPowerTiles() == null) {
            notice(player, "Power network is unavailable or over its limit")
            return false
        }
        return consumeBudget(player, true)
    }

    override fun allowOwnPowerRead(player: EntityPlayerMP, target: TileUYQ21): Boolean =
        target === console && player.openContainer === this && canInteractWith(player) &&
            consumeBudget(player, false)

    override fun allowRemote(player: EntityPlayerMP, target: TileEntity, mutation: Boolean): Boolean {
        if (player.openContainer !== this || !canInteractWith(player) || !console.power) return false
        if (!targetsCaptured) { notice(player, "Power targets are not ready"); return false }
        val controlled = target as? IPowerControlledByUser ?: return false
        if (!mil.usn.asm.machineI.uyk43.NormalPowerGraph.allowedTarget(controlled)) return false
        val targetPos = Vec3I(target.xCoord, target.yCoord, target.zCoord)
        if (capturedTargets[targetPos] !== target || target.worldObj !== boundWorld || target.isInvalid ||
            !boundWorld.blockExists(targetPos.x, targetPos.y, targetPos.z) ||
            boundWorld.getTileEntity(targetPos.x, targetPos.y, targetPos.z) !== target ||
            !player.capabilities.allowEdit || !boundWorld.canMineBlock(player, targetPos.x, targetPos.y, targetPos.z)) {
            notice(player, "Power target changed or is unavailable; reopen this console")
            return false
        }
        val now = cd?.getNormalPowerTiles() ?: run { notice(player, "Power network is unavailable or over its limit"); return false }
        if (now.none { it === target }) {
            notice(player, "Power target is no longer connected")
            return false
        }
        return consumeBudget(player, mutation)
    }

    private fun consumeBudget(player: EntityPlayerMP, mutation: Boolean): Boolean {
        if (budget.consume(boundWorld.totalWorldTime, mutation)) return true
        notice(player, if (mutation) "Power control rate limit" else "Power status rate limit")
        return false
    }

    private fun captureTargets() {
        val targets = cd?.getNormalPowerTiles() ?: return
        targets.forEach { target -> capturedTargets[Vec3I(target.xCoord, target.yCoord, target.zCoord)] = target }
        targetsCaptured = true
    }

    private fun notice(player: EntityPlayerMP, message: String) {
        val tick = boundWorld.totalWorldTime
        if (lastNotice == Long.MIN_VALUE || tick < lastNotice || tick - lastNotice >= 20L) {
            player.addChatMessage(ChatComponentText(message))
            lastNotice = tick
        }
    }

    override fun detectAndSendChanges() {
        super.detectAndSendChanges()
        val player = opener as? EntityPlayerMP ?: return
        if (player.openContainer === this) {
            if (!canInteractWith(player)) player.closeScreen()
            else if (!targetsCaptured) captureTargets()
        }
    }

    override fun onContainerClosed(player: EntityPlayer) {
        closed = true
        capturedTargets.clear()
        targetsCaptured = false
        budget.clear()
        super.onContainerClosed(player)
    }

    companion object {
        internal fun ownsRequestedPowerOn(bound: TileUYQ21, target: TileUYQ21, requested: Boolean): Boolean =
            target === bound && requested

        fun open(player: EntityPlayer, tile: TileUYQ21): UYQ21PowerContainer? {
            val seat = tile.seat
            val ads = tile.adsPort.connection?.slaveTile
            val cd = ads?.cdPort?.masterTile
            val result = UYQ21PowerContainer(player, tile, seat, ads, cd)
            return if (result.canInteractWith(player)) result else null
        }

        /** Client window mirrors the server window but never authenticates requests. */
        fun client(player: EntityPlayer, tile: TileUYQ21): UYQ21PowerContainer =
            UYQ21PowerContainer(player, tile, tile.seat, tile.adsPort.connection?.slaveTile, tile.tileCD)
    }
}

/** Shared per-window counters: self PowerOn and remote writes consume the same mutation slot. */
internal class UYQ21PowerBudget {
    private var windowStart = Long.MIN_VALUE
    private var mutations = 0
    private var reads = 0

    fun consume(tick: Long, mutation: Boolean): Boolean {
        if (windowStart == Long.MIN_VALUE || tick < windowStart || tick - windowStart >= 5L) {
            windowStart = tick
            mutations = 0
            reads = 0
        }
        if (mutation) {
            if (mutations >= 1) return false
            mutations++
        } else {
            if (reads >= 8) return false
            reads++
        }
        return true
    }

    fun clear() {
        windowStart = Long.MIN_VALUE
        mutations = 0
        reads = 0
    }
}
