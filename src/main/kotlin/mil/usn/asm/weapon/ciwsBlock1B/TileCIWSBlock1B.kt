package mil.usn.asm.weapon.ciwsBlock1B

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.machineI.uyk44.TileUYK44CIWS
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.other.PositionSoundMessage
import mil.usn.asm.network.tileSync.AngPitchYawMessage
import mil.usn.asm.network.tileSync.GunMessage
import mil.usn.asm.network.tileSync.RotateONOFFMessage
import mil.usn.asm.network.tileSync.SyncAutoWeaponMessage
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.tileentity.sendToLoadingPlayers
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.world.WorldServer

/** The complete local platform state; shared AutoWeapon/RotateModelTileBase remain unchanged. */
class TileCIWSBlock1B : CustomTileEntity(), CableDevice, IPowerControlledByUser {
    val uykPort = MasterPort(this, listOf(TileUYK44CIWS::class.java), SignalKind.White) { it.ciwsPort }
    override val portContainer = PortsContainer(this, uykPort)
    override val info: CableConnectableInfo get() = BlockCIWSBlock1B.getConnectableInfo(pos)

    override val powerCategory = PowerCategory.WeaponMissile
    override val powerName: String get() = getBlockType().unlocalizedName.substring(5)
    override var power = false
        set(value) {
            field = value
            clientState.clearObservation()
            val world = worldObj
            if (parsingNbt) {
                if (world != null && !world.isRemote) {
                    if (!rotateONOFF) {
                        // Preserve the source setter's logical side effect while
                        // deferring its packet and World update until installation.
                        rotateONOFF = true
                        pendingNbtRotateSync = true
                    }
                    pendingNbtInstalledSync = true
                }
                return
            }
            // Original setter enables rotation on either ON or OFF assignment.
            if (world != null && !world.isRemote && !rotateONOFF) setRotateONOFFSer(true)
            if (world != null && !world.isRemote) {
                markDirty()
                world.markBlockForUpdate(xCoord, yCoord, zCoord)
            }
        }

    var bulletStack = 0
        private set
    var gunAng = 0.0
        private set
    val gunHeight get() = 1.6
    var angleSPD = 5.75f
        private set
    var rotateONOFF = true
        private set
    internal val rotation = CIWSRotationState()
    val angYaw get() = rotation.angYaw
    val angPitch get() = rotation.angPitch
    val tangYaw get() = rotation.tangYaw
    val tangPitch get() = rotation.tangPitch
    internal val clientState = CIWSClientState()
    private var parsingNbt = false
    private var pendingNbtInstalledSync = false
    private var pendingNbtRotateSync = false

    private var target: net.minecraft.entity.Entity? = null
    private var interceptTime = 0
    private var updateCnt = 5
    private var nullTime = 0
    private var launching = 0

    override fun initEntity() {
        rotation.initialize(getBlockMetadata())
        if (!rotation.valid()) {
            mil.usn.asm.Logger.warn("CIWS unsupported metadata at {},{},{}", xCoord, yCoord, zCoord)
            return
        }
        TickEventManager.setUpdate()
        val world = worldObj ?: return
        if (world.isRemote) {
            mil.usn.asm.network.PacketHandlerASM.sendPacketServer(mil.usn.asm.network.tileSync.RPowerMessage(this))
        } else {
            world.markBlockForUpdate(xCoord, yCoord, zCoord)
        }
        validate()
        if (!world.isRemote) flushPendingNbtSync(world, blockUpdateAlreadySent = true)
    }

    override fun onUpdate() {
        val world = worldObj ?: return
        if (!world.isRemote) flushPendingNbtSync(world)
        if (!rotation.valid() || !angleSPD.isFinite() || angleSPD < 0) return
        if (!world.isRemote) {
            if (power && bulletStack >= 3) {
                val selected = CIWSTargeting.select(this, target, updateCnt >= 5)
                target = selected.target
                interceptTime = selected.time
                if (target != null) {
                    nullTime = 0
                    if (!rotation.setTYP(selected.yaw, selected.pitch)) setRotateONOFFSer(true)
                    sendAngles()
                } else if (nullTime > 20) {
                    if (!rotation.setTYP(CIWSRotationState.metadataYaw(getBlockMetadata()), 0.0)) setRotateONOFFSer(true)
                    sendAngles()
                } else nullTime++
                val oldCount = updateCnt++
                if (oldCount >= 5) updateCnt = 0
            } else {
                target = null
                rotation.setTYP(CIWSRotationState.metadataYaw(getBlockMetadata()), 0.0)
            }
        }
        if (rotation.tick(getBlockMetadata(), angleSPD, rotateONOFF)) sendAngles()
        if (!world.isRemote) {
            if (target != null && bulletStack >= 3) fireVolley(world as? WorldServer ?: return)
            else if (launching > 0) {
                sendSound("aegissystemmod:ciws_stop")
                launching = 0
            }
        }
    }

    /** Fully reserve three positioned bullets before the first firing effect. */
    private fun fireVolley(world: WorldServer) {
        val shots = VOLLEY_STEPS.map { EntityBulletCIWS(world, this, angPitch, angYaw, 55.0, interceptTime) }
        if (!CIWSChunkTickets.reserveVolley(shots)) {
            shots.forEach(EntityBulletCIWS::localOnlyRetire)
            if (launching > 0) runCatching { sendSound("aegissystemmod:ciws_stop") }
            launching = 0
            return
        }
        var accepted = 0
        var startedSound = false
        try {
            if (launching == 0) {
                startedSound = true
                sendSound("aegissystemmod:ciws_start")
            }
            else if (launching % 20 == 0) sendSound("aegissystemmod:ciws_launch")
            for ((index, bullet) in shots.withIndex()) {
                if (!world.spawnEntityInWorld(bullet)) break
                accepted++
                bullet.firstUpdate(VOLLEY_STEPS[index])
            }
        } catch (failure: Exception) {
            mil.usn.asm.Logger.info("CIWS volley stopped after {} accepted bullets: {}", accepted, failure.toString())
        } finally {
            shots.drop(accepted).forEach { it.setDead() }
            if (accepted > 0) {
                launching++
                runCatching { setBulletStack(bulletStack - accepted) }
                    .onFailure { mil.usn.asm.Logger.warn("CIWS round sync failed: {}", it.toString()) }
                runCatching { sendToLoadingPlayers(GunMessage(this)) }
                    .onFailure { mil.usn.asm.Logger.warn("CIWS visual sync failed: {}", it.toString()) }
            } else {
                if (launching > 0 || startedSound) runCatching { sendSound("aegissystemmod:ciws_stop") }
                launching = 0
            }
        }
    }

    private fun sendSound(event: String) {
        val world = worldObj ?: return
        PacketHandlerASM.sendPacketAround(PositionSoundMessage(event, xCoord, yCoord, zCoord),
            world.provider.dimensionId, xCoord.toDouble(), yCoord.toDouble(), zCoord.toDouble(), 500.0)
    }

    private fun sendAngles() {
        val world = worldObj ?: return
        if (!world.isRemote && rotation.valid()) sendToLoadingPlayers(AngPitchYawMessage(this, tangPitch, tangYaw))
    }

    fun setRotateONOFFSer(value: Boolean) {
        if (rotateONOFF != value) {
            rotateONOFF = value
            val world = worldObj ?: return
            if (!world.isRemote) sendToLoadingPlayers(RotateONOFFMessage(this, value))
        }
    }

    internal fun applyClientRotate(value: Boolean) { if (worldObj?.isRemote == true) rotateONOFF = value }
    internal fun applyClientAngles(pitch: Double, yaw: Double) { rotation.applyClientAngles(pitch, yaw) }
    internal fun applyClientRounds(rounds: Int) { if (worldObj?.isRemote == true && rounds in 0..1550) bulletStack = rounds }
    internal fun recordPowerObservation(value: Boolean, tick: Long) { clientState.record(this, value, tick) }
    internal fun applyClientSnapshot(tag: NBTTagCompound, tick: Long) {
        if (worldObj?.isRemote != true || !CIWSClientState.validSnapshot(tag)) return
        rotation.applyClientAngles(tag.getDouble("tangPitch"), tag.getDouble("tangYaw"))
        angleSPD = tag.getFloat("angleSPD")
        rotateONOFF = tag.getBoolean("rotateONOFF")
        bulletStack = tag.getInteger("StackSize")
        power = tag.getBoolean("power")
        recordPowerObservation(power, tick)
    }

    fun addBullet(stack: ItemStack): Boolean {
        val world = worldObj ?: return false
        if (world.isRemote || stack.item !is ItemBulletCIWS || bulletStack >= 1550 || stack.stackSize <= 0) return false
        val (newRounds, consumed) = ammoLoad(bulletStack, stack.stackSize)
        if (consumed == stack.stackSize && newRounds < 1550) {
            setBulletStack(newRounds)
            stack.stackSize = 0
        } else {
            stack.splitStack(consumed)
            setBulletStack(newRounds)
        }
        return true
    }

    private fun setBulletStack(value: Int) {
        bulletStack = value
        markDirty()
        worldObj?.let { if (!it.isRemote) sendToLoadingPlayers(SyncAutoWeaponMessage(this, value)) }
    }

    override fun readFromNBT(tag: NBTTagCompound) {
        super.readFromNBT(tag)
        rotation.readFromNBT(tag)
        angleSPD = tag.getFloat("angleSPD")
        rotateONOFF = tag.getBoolean("rotateONOFF")
        bulletStack = tag.getInteger("StackSize")
        val savedPower = tag.getBoolean("power")
        if (power != savedPower) {
            parsingNbt = true
            try {
                power = savedPower
            } finally {
                parsingNbt = false
            }
        }
        clientState.clearObservation()
    }

    private fun flushPendingNbtSync(world: net.minecraft.world.World, blockUpdateAlreadySent: Boolean = false) {
        if ((!pendingNbtInstalledSync && !pendingNbtRotateSync) || world.isRemote || worldObj !== world ||
            isInvalid || !world.blockExists(xCoord, yCoord, zCoord) ||
            world.getTileEntity(xCoord, yCoord, zCoord) !== this) return

        if (pendingNbtRotateSync) {
            pendingNbtRotateSync = false
            sendToLoadingPlayers(RotateONOFFMessage(this, rotateONOFF))
        }
        if (pendingNbtInstalledSync) {
            pendingNbtInstalledSync = false
            markDirty()
            if (!blockUpdateAlreadySent) world.markBlockForUpdate(xCoord, yCoord, zCoord)
        }
    }

    override fun writeToNBT(tag: NBTTagCompound) {
        super.writeToNBT(tag)
        rotation.writeToNBT(tag)
        tag.setFloat("angleSPD", angleSPD)
        tag.setBoolean("rotateONOFF", rotateONOFF)
        tag.setInteger("StackSize", bulletStack)
        tag.setBoolean("power", power)
    }

    override fun getDescriptionPacket(): Packet {
        val tag = NBTTagCompound()
        rotation.writeToNBT(tag)
        tag.setFloat("angleSPD", angleSPD)
        tag.setBoolean("rotateONOFF", rotateONOFF)
        tag.setInteger("StackSize", bulletStack)
        tag.setBoolean("power", power)
        return S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag)
    }

    override fun onDataPacket(network: NetworkManager?, packet: S35PacketUpdateTileEntity) {
        AegisSystemMod.proxy.applyCIWSSnapshot(this, packet)
    }

    fun fire() {
        gunAng += 36.0
        if (gunAng >= 360.0) gunAng = 0.0
        val world = worldObj ?: return
        if (world.isRemote) AegisSystemMod.proxy.showCIWSFire(this)
    }

    override fun invalidate() {
        clientState.clearObservation()
        target = null
        portContainer.disconnectAll()
        val remote = worldObj?.isRemote
        super.invalidate()
        if (remote != null) TickEventManager.setUpdateAuto(remote)
    }

    override fun onChunkUnload() {
        clientState.clearObservation()
        target = null
        portContainer.disconnectAll()
        if (isInited) TickEventManager.unRegisterCableTickUpdate(this)
        worldObj?.let { TickEventManager.setUpdateAuto(it.isRemote) }
        super.onChunkUnload()
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 1.5, yCoord.toDouble(), zCoord - 1.5, xCoord + 2.5, yCoord + 3.6, zCoord + 2.5)

    companion object {
        internal val VOLLEY_STEPS = listOf(3, 2, 1)
        internal fun ammoLoad(rounds: Int, items: Int): Pair<Int, Int> {
            val need = 1550 - rounds
            return if (items * 50 < need) rounds + items * 50 to items
            else 1550 to (need / 50 + if (need % 50 > 0) 1 else 0)
        }
    }
}
