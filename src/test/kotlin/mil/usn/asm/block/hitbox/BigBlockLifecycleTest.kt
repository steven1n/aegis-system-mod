package mil.usn.asm.block.hitbox

import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.tileentity.TileEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFalse
import mil.usn.asm.cable.CableDevice

class BigBlockLifecycleTest {
    @Test fun `proxy persists only an explicit core link and missing keys fail closed`() {
        TileEntity.addMapping(TileHitBox::class.java, "TileHitBox")
        val linked = TileHitBox().apply { linkTo(BigBlockPos(4, 70, -3)) }
        val tag = NBTTagCompound().also(linked::writeToNBT)
        val restored = TileHitBox().apply { readFromNBT(tag) }
        assertEquals(BigBlockPos(4, 70, -3), restored.corePos)
        assertNull(TileHitBox().apply { readFromNBT(NBTTagCompound()) }.corePos)

        val client = TileHitBox()
        client.onDataPacket(null, linked.descriptionPacket as S35PacketUpdateTileEntity)
        assertEquals(BigBlockPos(4, 70, -3), client.corePos)
        client.onDataPacket(null, S35PacketUpdateTileEntity(0, 0, 0, 1, NBTTagCompound()))
        assertNull(client.corePos)
    }

    @Test fun `proxy is an alias rather than a ticking cable device`() {
        assertFalse(CableDevice::class.java.isAssignableFrom(TileHitBox::class.java))
        assertNull(TileHitBox().resolveCableDevice())
    }
}
