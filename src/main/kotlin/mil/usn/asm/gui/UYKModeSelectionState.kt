package mil.usn.asm.gui

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.radar.TileSPY1D
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.Connection
import mil.usn.asm.vector.Vec3I
import net.minecraft.client.gui.GuiButton
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import java.util.BitSet
import java.util.WeakHashMap

@SideOnly(Side.CLIENT)
internal data class ModeButtonSpec<M : Enum<M>>(val mode: M, val x: Int, val y: Int, val label: String)

/** Tracks one existing radar read for each entry into an installed CD child. */
@SideOnly(Side.CLIENT)
internal class CDRadarEntryRequestTracker {
    private var enteredTile: TileUYK43_CD? = null

    fun enter(tile: TileUYK43_CD?): Boolean {
        if (tile == null || tile.isInvalid || tile.mode != UYK43Type.CD || tile.actsMode != ActsMode.Normal) {
            enteredTile = null
            return false
        }
        if (enteredTile === tile) return false
        enteredTile = tile
        return true
    }

    fun clear() {
        enteredTile = null
    }
}

@SideOnly(Side.CLIENT)
internal fun dispatchCDRadarReadOnEntry(
    tile: TileUYK43_CD?,
    tracker: CDRadarEntryRequestTracker,
    request: (TileUYK43_CD) -> Unit,
): Boolean {
    if (!tracker.enter(tile)) return false
    request(tile ?: return false)
    return true
}

/** Returns no displayable age after a clock reversal or arithmetic overflow. */
@SideOnly(Side.CLIENT)
internal fun radarObservationAge(appliedTick: Long, currentTick: Long): Long? =
    if (currentTick < appliedTick) null else runCatching { Math.subtractExact(currentTick, appliedTick) }.getOrNull()

/** Per-open GUI context; terminal identities, including out-of-range evaluations, are consumed once. */
@SideOnly(Side.CLIENT)
internal class CDSpyPowerRequestTracker {
    private var enteredCD: TileUYK43_CD? = null
    // TileEntity uses identity equality; weak keys retain an active connected terminal through the
    // graph, but do not keep a sequence of replaced terminals alive for the lifetime of the GUI.
    private val evaluatedTerminals = WeakHashMap<TileUYK43_SPY1D, Boolean>()

    fun evaluate(cd: TileUYK43_CD?, terminal: TileUYK43_SPY1D?, playerX: Double, playerY: Double, playerZ: Double,
                 request: (TileUYK43_SPY1D) -> Unit): Boolean {
        if (cd == null || cd.isInvalid || cd.mode != UYK43Type.CD || cd.actsMode != ActsMode.Normal) {
            clear()
            return false
        }
        if (enteredCD !== cd) {
            enteredCD = cd
            evaluatedTerminals.clear()
        }
        terminal ?: return false
        if (evaluatedTerminals.containsKey(terminal)) return false
        evaluatedTerminals[terminal] = true
        val dx = playerX - (terminal.xCoord + 0.5)
        val dy = playerY - (terminal.yCoord + 0.5)
        val dz = playerZ - (terminal.zCoord + 0.5)
        if (!(dx * dx + dy * dy + dz * dz <= 64.0)) return false
        request(terminal)
        return true
    }

    fun clear() {
        enteredCD = null
        evaluatedTerminals.clear()
    }
}

@SideOnly(Side.CLIENT)
internal class USC42EntryRequestTracker {
    private var enteredPanel: TileEntity? = null
    private val evaluated = WeakHashMap<TileUSC42, Boolean>()

    fun evaluate(panel: TileEntity?, usc: TileUSC42?, playerX: Double, playerY: Double, playerZ: Double,
                 request: (TileUSC42) -> Unit): Boolean {
        if (panel == null || panel.isInvalid) {
            clear()
            return false
        }
        if (enteredPanel !== panel) {
            enteredPanel = panel
            evaluated.clear()
        }
        usc ?: return false
        if (evaluated.put(usc, true) != null) return false
        val dx = playerX - (usc.xCoord + 0.5)
        val dy = playerY - (usc.yCoord + 0.5)
        val dz = playerZ - (usc.zCoord + 0.5)
        if (!(dx * dx + dy * dy + dz * dz <= 64.0)) return false
        request(usc)
        return true
    }

    fun clear() {
        enteredPanel = null
        evaluated.clear()
    }
}

@SideOnly(Side.CLIENT)
internal data class USC42ObservationView(val power: Boolean?, val age: Long?)

/** A null result means the client has no complete loaded reciprocal local route. */
@SideOnly(Side.CLIENT)
internal fun resolveLoadedLINKUSC(
    world: World,
    linkTile: TileUYK43_LINK,
    resolveTile: (World, Int, Int, Int) -> TileEntity? = { target, x, y, z -> target.getTileEntity(x, y, z) },
): TileUSC42? = runCatching {
    fun live(tile: TileEntity): Boolean = !tile.isInvalid && tile.worldObj === world &&
        world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord) &&
        resolveTile(world, tile.xCoord, tile.yCoord, tile.zCoord) === tile

    if (!world.isRemote || linkTile.mode != UYK43Type.LINK || !live(linkTile)) return null
    val cdConnection = linkTile.cdPort.connection ?: return null
    if (!linkTile.cdPort.accept || cdConnection.to !== linkTile.cdPort ||
        cdConnection.from.connection !== cdConnection || cdConnection.signalKind != SignalKind.Gray ||
        !cdConnection.from.accept) return null
    val cd = cdConnection.from.owner
    if (cd.mode != UYK43Type.CD || cd.actsMode != ActsMode.Normal || cd.linkPort.connection !== cdConnection ||
        !live(cd)) return null

    val bridgeConnection = linkTile.uyk44Port.connection ?: return null
    if (!linkTile.uyk44Port.accept || bridgeConnection.to !== linkTile.uyk44Port ||
        bridgeConnection.from.connection !== bridgeConnection || bridgeConnection.signalKind != SignalKind.Gray ||
        !bridgeConnection.from.accept) return null
    val bridge: TileUYK44DataLINK11 = bridgeConnection.from.owner
    if (bridge.mode != UYK44Type.DataLINK11 || bridge.uyk43Port.connection !== bridgeConnection || !live(bridge)) return null

    val whiteConnection = bridge.usc42Port.connection ?: return null
    if (!bridge.usc42Port.accept || whiteConnection.to !== bridge.usc42Port ||
        whiteConnection.from.connection !== whiteConnection || whiteConnection.signalKind != SignalKind.White ||
        !whiteConnection.from.accept) return null
    val usc: TileUSC42 = whiteConnection.from.owner
    if (usc.uykPort.connection !== whiteConnection || !live(usc)) return null
    usc
}.getOrNull()

/** One loaded reciprocal CD identity for the LINK child entry request. */
@SideOnly(Side.CLIENT)
internal fun resolveLoadedLINKCD(world: World, link: TileUYK43_LINK): TileUYK43_CD? = runCatching {
    if (!world.isRemote || link.isInvalid || link.mode != UYK43Type.LINK || link.worldObj !== world ||
        !world.blockExists(link.xCoord, link.yCoord, link.zCoord) ||
        world.getTileEntity(link.xCoord, link.yCoord, link.zCoord) !== link) return null
    val connection = link.cdPort.connection ?: return null
    if (!link.cdPort.accept || connection.to !== link.cdPort || connection.signalKind != SignalKind.Gray ||
        !connection.from.accept || connection.from.connection !== connection) return null
    val cd = connection.from.owner
    if (cd.linkPort.connection !== connection || cd.mode != UYK43Type.CD || cd.actsMode != ActsMode.Normal ||
        cd.isInvalid || cd.worldObj !== world || !world.blockExists(cd.xCoord, cd.yCoord, cd.zCoord) ||
        world.getTileEntity(cd.xCoord, cd.yCoord, cd.zCoord) !== cd) return null
    cd
}.getOrNull()

@SideOnly(Side.CLIENT)
internal fun resolveLoadedCDUSC(
    world: World,
    cd: TileUYK43_CD,
    resolveTile: (World, Int, Int, Int) -> TileEntity? = { target, x, y, z -> target.getTileEntity(x, y, z) },
): TileUSC42? = runCatching {
    if (!world.isRemote || cd.mode != UYK43Type.CD || cd.actsMode != ActsMode.Normal ||
        cd.isInvalid || cd.worldObj !== world || !world.blockExists(cd.xCoord, cd.yCoord, cd.zCoord) ||
        resolveTile(world, cd.xCoord, cd.yCoord, cd.zCoord) !== cd) return null
    val connection = cd.linkPort.connection ?: return null
    if (!cd.linkPort.accept || connection.from !== cd.linkPort ||
        connection.to.connection !== connection || connection.signalKind != SignalKind.Gray ||
        !connection.to.accept) return null
    val link = connection.to.owner
    if (link.cdPort.connection !== connection) return null
    resolveLoadedLINKUSC(world, link, resolveTile)
}.getOrNull()

@SideOnly(Side.CLIENT)
internal fun usc42ObservationView(usc: TileUSC42?, currentTick: () -> Long): USC42ObservationView? {
    usc ?: return null
    val receipt = usc.lastPowerObservation ?: return USC42ObservationView(null, null)
    val age = runCatching { radarObservationAge(receipt.appliedClientTick, currentTick()) }.getOrNull()
        ?: return USC42ObservationView(null, null)
    return USC42ObservationView(receipt.value, age)
}

@SideOnly(Side.CLIENT)
internal data class CDSpyObservationView(val facingBits: BitSet, val power: Boolean, val age: Long)

/** Resolve the exact live NORMAL reciprocal terminal pair without following physical Cable arms. */
@SideOnly(Side.CLIENT)
internal fun resolveCDSpyTerminal(
    world: World,
    cd: TileUYK43_CD,
    resolveTile: (World, Int, Int, Int) -> TileEntity? = { target, x, y, z -> target.getTileEntity(x, y, z) },
): TileUYK43_SPY1D? = runCatching {
    if (world.isRemote.not() || cd.isInvalid || cd.mode != UYK43Type.CD || cd.actsMode != ActsMode.Normal ||
        cd.worldObj !== world || !cd.spyPort.accept || !world.blockExists(cd.xCoord, cd.yCoord, cd.zCoord) ||
        resolveTile(world, cd.xCoord, cd.yCoord, cd.zCoord) !== cd
    ) return null
    val link = cd.spyPort.connection ?: return null
    if (link.from !== cd.spyPort || link.signalKind != SignalKind.Gray || !link.to.accept ||
        link.to.connection !== link
    ) return null
    val terminal = link.to.owner
    if (terminal.mode != UYK43Type.SPY1 || terminal.cdPort.connection !== link || !terminal.cdPort.accept ||
        terminal.isInvalid || terminal.worldObj !== world || !world.blockExists(terminal.xCoord, terminal.yCoord, terminal.zCoord) ||
        resolveTile(world, terminal.xCoord, terminal.yCoord, terminal.zCoord) !== terminal
    ) return null
    terminal
}.getOrNull()

/** Source-shaped NORMAL CD BitSet, fail-closed when receipt or loaded graph evidence is incomplete. */
@SideOnly(Side.CLIENT)
internal fun cdSpyObservationView(
    world: World,
    cd: TileUYK43_CD,
    currentTick: () -> Long,
    resolveTile: (World, Int, Int, Int) -> TileEntity? = { target, x, y, z -> target.getTileEntity(x, y, z) },
): CDSpyObservationView? = runCatching {
    val terminal = resolveCDSpyTerminal(world, cd, resolveTile) ?: return null
    val receipt = terminal.lastPowerObservation ?: return null
    val age = radarObservationAge(receipt.appliedClientTick, currentTick()) ?: return null
    if (!receipt.value) return CDSpyObservationView(BitSet(), false, age)

    val bits = BitSet()
    var connected = 0
    for (port in terminal.spy1dPorts) {
        val link = port.connection ?: continue
        if (!port.accept || link.to !== port || link.signalKind != SignalKind.Gray || !link.from.accept ||
            link.from.connection !== link
        ) return null
        val peer = link.from.owner
        if (peer.uykPort.connection !== link || peer.isInvalid || peer.worldObj !== world ||
            !world.blockExists(peer.xCoord, peer.yCoord, peer.zCoord) ||
            resolveTile(world, peer.xCoord, peer.yCoord, peer.zCoord) !== peer
        ) return null
        val metadata = world.getBlockMetadata(peer.xCoord, peer.yCoord, peer.zCoord)
        if (metadata !in 0..3) return null
        bits.set(metadata)
        connected++
    }
    if (connected == 0) return null
    CDSpyObservationView(bits, true, age)
}.getOrNull()

@SideOnly(Side.CLIENT)
internal fun dispatchCDSpyPowerReadOnEntry(
    world: World,
    cd: TileUYK43_CD?,
    playerX: Double,
    playerY: Double,
    playerZ: Double,
    tracker: CDSpyPowerRequestTracker,
    resolveTile: (World, Int, Int, Int) -> TileEntity? = { target, x, y, z -> target.getTileEntity(x, y, z) },
    request: (TileUYK43_SPY1D) -> Unit,
): Boolean {
    if (cd == null) return tracker.evaluate(null, null, playerX, playerY, playerZ, request)
    val terminal = resolveCDSpyTerminal(world, cd, resolveTile)
    return tracker.evaluate(cd, terminal, playerX, playerY, playerZ, request)
}

/** Pure part of the original radio selector and SPY metadata display. */
@SideOnly(Side.CLIENT)
internal object UYKModeSelectionState {
    val uyk43Buttons = buttonSpecs(UYK43Type.values().drop(1)) {
        if (it == UYK43Type.SPY1) "SPY-1" else it.viewName
    }
    val uyk44Buttons = buttonSpecs(UYK44Type.values().drop(1), UYK44Type::viewName)

    fun <M : Enum<M>> buttonSpecs(modes: List<M>, label: (M) -> String): List<ModeButtonSpec<M>> =
        modes.mapIndexed { index, mode ->
            val isUyk43Layout = modes.size == 8
            val x = if (isUyk43Layout) 20 else 20 + 70 * (index / 4)
            val y = if (isUyk43Layout) 10 + 25 * index else 10 + 30 * (index % 4)
            ModeButtonSpec(mode, x, y, label(mode))
        }

    fun <M : Enum<M>> requestedMode(installed: M, clicked: M, none: M): M =
        if (installed == clicked) none else clicked

    fun <M : Enum<M>> requestForButton(
        button: GuiButton,
        buttons: List<ModeButtonSpec<M>>,
        installed: M?,
        none: M,
    ): M? {
        if (!button.enabled) return null
        val clicked = buttons.firstOrNull { it.mode.ordinal == button.id }?.mode ?: return null
        return if (installed == null) null else requestedMode(installed, clicked, none)
    }

    fun <M : Enum<M>> dispatchButtonRequest(
        button: GuiButton,
        buttons: List<ModeButtonSpec<M>>,
        installed: M?,
        none: M,
        onRequest: (M) -> Unit,
    ) {
        requestForButton(button, buttons, installed, none)?.let(onRequest)
    }

    fun <M : Enum<M>> isSelected(installed: M?, mode: M): Boolean = installed == mode

    fun resolveInstalledTile(
        playerWorld: World?,
        expectedWorld: World,
        currentPlayerMatches: Boolean,
        position: Vec3I,
        expectedType: Class<out TileEntity>,
    ): TileEntity? {
        if (!currentPlayerMatches || playerWorld !== expectedWorld ||
            !expectedWorld.blockExists(position.x, position.y, position.z)
        ) return null
        val candidate = expectedWorld.getTileEntity(position.x, position.y, position.z) ?: return null
        return candidate.takeIf {
            !it.isInvalid && it.worldObj === expectedWorld && expectedType.isInstance(it)
        }
    }

    fun facingBits(metadata: Iterable<Int>): BitSet = BitSet().apply {
        metadata.filter { it in 0..3 }.forEach(::set)
    }

    fun facingBitsForLoadedPeers(
        world: World,
        ports: Iterable<SlavePort<TileUYK43_SPY1D, TileSPY1D>>,
    ): BitSet = facingBits(ports.mapNotNull { port ->
        val peer = port.masterTile ?: return@mapNotNull null
        if (!port.accept || !port.hasConnection || peer.isInvalid || peer.worldObj !== world ||
            !world.blockExists(peer.xCoord, peer.yCoord, peer.zCoord) ||
            world.getTileEntity(peer.xCoord, peer.yCoord, peer.zCoord) !== peer
        ) return@mapNotNull null
        peer.getBlockMetadata()
    })
}
