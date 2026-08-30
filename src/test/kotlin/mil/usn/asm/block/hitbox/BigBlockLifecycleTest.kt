package mil.usn.asm.block.hitbox

import net.minecraft.nbt.NBTTagCompound
import net.minecraft.tileentity.TileEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BigBlockLifecycleTest {
    @Test fun `proxy persists only an explicit core link and missing keys fail closed`() {
        TileEntity.addMapping(TileHitBox::class.java, "TileHitBox")
        val linked = TileHitBox().apply { linkTo(BigBlockPos(4, 70, -3)) }
        val tag = NBTTagCompound().also(linked::writeToNBT)
        val restored = TileHitBox().apply { readFromNBT(tag) }
        assertEquals(BigBlockPos(4, 70, -3), restored.corePos)
        assertNull(TileHitBox().apply { readFromNBT(NBTTagCompound()) }.corePos)
    }
}
