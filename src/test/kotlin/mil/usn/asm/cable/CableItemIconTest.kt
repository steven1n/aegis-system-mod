package mil.usn.asm.cable

import net.minecraft.util.IIcon
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertSame

class CableItemIconTest {
    @Test fun `item damage selects each registered cable icon and clamps invalid damage`() {
        val icons = Array(3) { index -> Proxy.newProxyInstance(IIcon::class.java.classLoader, arrayOf(IIcon::class.java)) { _, method, _ ->
            when (method.name) { "toString" -> "icon_$index"; "hashCode" -> index; "equals" -> false; else -> 0 }
        } as IIcon }
        val field = BlockCable::class.java.getDeclaredField("textures").apply { isAccessible = true }
        field.set(BlockCable, icons)
        val item = ItemBlockCable(BlockCable)
        assertSame(icons[0], item.getIconFromDamage(0))
        assertSame(icons[1], item.getIconFromDamage(1))
        assertSame(icons[2], item.getIconFromDamage(2))
        assertSame(icons[0], item.getIconFromDamage(-1))
        assertSame(icons[2], item.getIconFromDamage(99))
    }
}
