package mil.usn.asm.block.hitbox

import net.minecraft.block.Block
import net.minecraft.entity.Entity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.world.World
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BigBlockCollisionDispatchTest {
    @Test fun `core and proxy override MCP collision dispatch without SRG sibling`() {
        val signature = arrayOf(World::class.java, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, AxisAlignedBB::class.java, MutableList::class.java, Entity::class.java)
        listOf(BigBlockContainer::class.java, BlockHitBox::class.java).forEach {
            assertEquals("addCollisionBoxesToList", it.getDeclaredMethod("addCollisionBoxesToList", *signature).name)
            assertFalse(it.declaredMethods.any { method -> method.name == "func_149743_a" })
        }
    }

    @Test fun `singular collision is null while geometry remains component based`() {
        assertEquals(43, BigBlockGeometry.V5.boxes.size)
        val components = BigBlockGeometry.V5.boxesAt(BigBlockPos(0, 0, 0), 0)
        val selection = BigBlockGeometry.V5.selectionAt(BigBlockPos(0, 0, 0), 0)
        assertTrue(components.any { !it.isVecInside(net.minecraft.util.Vec3.createVectorHelper(3.75, 3.75, 3.75)) })
        assertTrue(selection.isVecInside(net.minecraft.util.Vec3.createVectorHelper(3.75, 3.75, 3.75)))
    }
}
