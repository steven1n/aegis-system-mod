package mil.usn.asm.block.seat

import mil.usn.asm.machineI.uyq21.TileUYQ21
import net.minecraft.entity.Entity
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.DamageSource
import net.minecraft.util.AxisAlignedBB
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.world.World

class EntitySeat(world: World) : Entity(world) {
    var owner: TileUYQ21? = null
        private set
    private var ownerCheckTicks = 0
    private var extendedBounds: AxisAlignedBB? = null

    constructor(world: World, owner: TileUYQ21) : this(world) {
        this.owner = owner
    }

    init {
        setSize(0.5f, 0.75f)
        setInvisible(true)
        renderDistanceWeight = 0.0
        noClip = true
    }

    override fun entityInit() {}
    override fun readEntityFromNBT(nbt: NBTTagCompound) {}
    override fun writeEntityToNBT(nbt: NBTTagCompound) {}

    /** Neither the world entity list nor a rider's nested Riding tag may save a transient seat. */
    override fun writeToNBTOptional(nbt: NBTTagCompound): Boolean = false
    override fun writeMountToNBT(nbt: NBTTagCompound): Boolean = false

    fun associateWith(tile: TileUYQ21): Boolean {
        if (owner != null && owner !== tile) return false
        if (worldObj !== tile.worldObj || isDead || !tile.seatAtExpectedPosition(this)) return false
        owner = tile
        return true
    }

    fun releaseOwner(tile: TileUYQ21) {
        if (owner === tile) owner = null
    }

    override fun setPosition(x: Double, y: Double, z: Double) {
        super.setPosition(x, y, z)
        extendedBounds = boundingBox.expand(0.0, -0.25, 0.0).offset(0.0, -0.25, 0.0)
    }

    override fun getBoundingBox(): AxisAlignedBB {
        val cached = extendedBounds
        if (cached != null) return cached
        return boundingBox.expand(0.0, -0.25, 0.0).offset(0.0, -0.3, 0.0).also {
            extendedBounds = it
        }
    }

    @SideOnly(Side.CLIENT)
    override fun setPositionAndRotation2(x: Double, y: Double, z: Double, yaw: Float, pitch: Float, increments: Int) {
        setPosition(x, y, z)
        setRotation(yaw, pitch)
    }

    override fun onUpdate() {
        if (!worldObj.isRemote && ownerCheckTicks++ > 20) {
            val tile = owner
            if (tile == null || !tile.ownsSeat(this)) {
                riddenByEntity?.mountEntity(null)
                setDead()
            }
            ownerCheckTicks = 0
        }
    }

    override fun updateRiderPosition() {
        riddenByEntity?.setPosition(posX, posY + riddenByEntity.getYOffset(), posZ)
    }

    override fun interactFirst(player: EntityPlayer): Boolean {
        if (riddenByEntity !is EntityPlayer || riddenByEntity === player) {
            if (!worldObj.isRemote) player.mountEntity(this)
        }
        return true
    }

    override fun canBeCollidedWith(): Boolean = !isDead
    override fun attackEntityFrom(source: DamageSource, amount: Float): Boolean = false
}
