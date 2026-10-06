package mil.usn.asm.registry

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS
import mil.usn.asm.weapon.mk455inchGun.bullet5inch.ItemBullet5inch
import mil.usn.asm.weapon.otoM127mm.bullet127.ItemBullet127mm
import net.minecraft.item.Item
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class OriginalAmmoCatalogTest {
    @Test
    fun `ammunition manifest has exact registry identities and original order`() {
        val entries = RegistryItem.ammoItemRegistrations

        assertEquals(listOf("Bullet_CIWS", "Bullet_5inch", "Bullet_127mm"), entries.map { it.registryName })
        assertEquals(
            listOf(ItemBulletCIWS::class.java, ItemBullet5inch::class.java, ItemBullet127mm::class.java),
            entries.map { it.item.javaClass },
        )
        assertEquals(entries.size, entries.map { it.registryName }.toSet().size)
    }

    @Test
    fun `ammunition items retain original constructor fields and vanilla item inheritance`() {
        val expected = listOf(
            Expected("item.ItemBulletCIWS", "asm:bullet_ciws", 31, "assets/asm/textures/items/bullet_ciws.png"),
            Expected("item.Item_Bullet_5inch", "asm:bullet_127mm", 20, "assets/asm/textures/items/bullet_127mm.png"),
            Expected("item.Item_Bullet_127", "asm:bullet_127mm", 22, "assets/asm/textures/items/bullet_127mm.png"),
        )

        RegistryItem.ammoItemRegistrations.zip(expected).forEach { (entry, fields) ->
            val item = entry.item
            assertEquals(fields.unlocalizedName, item.unlocalizedName)
            assertEquals(fields.iconName, iconName(item))
            assertSame(AegisSystemMod.ASMTabs, item.creativeTab)
            assertEquals(fields.maxStackSize, item.itemStackLimit)
            assertTrue(javaClass.classLoader.getResource(fields.assetPath) != null)
            assertTrue(item.javaClass.superclass == Item::class.java)
            assertTrue(item.javaClass.declaredMethods.isEmpty())
        }
    }

    private fun iconName(item: Item): String = Item::class.java.getDeclaredField("iconString")
        .apply { isAccessible = true }
        .get(item) as String

    private data class Expected(
        val unlocalizedName: String,
        val iconName: String,
        val maxStackSize: Int,
        val assetPath: String,
    )
}
