package mil.usn.asm.registry

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.enums.CanisterType13
import mil.usn.asm.enums.CanisterType14
import mil.usn.asm.enums.CanisterType15
import mil.usn.asm.enums.CanisterType21
import mil.usn.asm.enums.CanisterType214
import mil.usn.asm.enums.CanisterType25
import mil.usn.asm.enums.MissileItemKind
import mil.usn.asm.enums.MissileTypeSM2
import mil.usn.asm.enums.MissileTypeSm2Block4
import mil.usn.asm.enums.MissileTypeSm3
import mil.usn.asm.enums.MissileTypeTcTM
import mil.usn.asm.enums.MissileTypeVla
import mil.usn.asm.missile.item.MissileItem
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS
import mil.usn.asm.weapon.mk455inchGun.bullet5inch.ItemBullet5inch
import mil.usn.asm.weapon.otoM127mm.bullet127.ItemBullet127mm
import net.minecraft.item.Item
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CreativeCatalogItemTest {
    @Test
    fun `every accepted Item preserves its exact identity and flat presentation`() {
        val expected = listOf(
            Expected(MissileTypeSM2, "Item_SM-2", "asm:sm2"),
            Expected(CanisterType13, "Item_Used_Canister13", "asm:used_canister"),
            Expected(MissileTypeTcTM, "Item_TcTM", "asm:tctm"),
            Expected(CanisterType14, "Item_Used_Canister14", "asm:used_canister"),
            Expected(MissileTypeVla, "Item_ASR", "asm:vla"),
            Expected(CanisterType15, "Item_Used_Canister15", "asm:used_canister"),
            Expected(CanisterType25, "Item_Used_Canister25", "asm:used_canister"),
            Expected(CanisterType214, "Item_Used_Canister214", "asm:used_canister"),
            Expected(MissileTypeSm3, "Item_SM-3", "asm:sm3"),
            Expected(CanisterType21, "Item_Used_Canister21", "asm:used_canister"),
            Expected(MissileTypeSm2Block4, "Item_SM-2_Block4", "asm:sm2_block4"),
        )

        assertEquals(expected.size, RegistryItem.itemRegistrations.size)
        RegistryItem.itemRegistrations.zip(expected).forEach { (entry, expectedItem) ->
            val item = entry.item
            assertSame(expectedItem.kind, item.kind)
            assertEquals("item.${expectedItem.unlocalizedName}", item.unlocalizedName)
            assertEquals(expectedItem.textureName, iconName(item))
            assertSame(AegisSystemMod.ASMTabs, item.creativeTab)
            assertEquals(1, item.itemStackLimit)
        }
    }

    @Test
    fun `accepted missile and ammunition registrations coexist with unique names`() {
        assertEquals(
            listOf(
                "Item_SM-2",
                "Used_Mk.13_canister",
                "Item_TcTM",
                "Used_Mk.14_canister",
                "Item_ASR",
                "Used_Mk.15_canister",
                "Used_Mk.25_canister",
                "Used_Mk.214_canister",
                "Item_SM3",
                "Used_Mk.21_canister",
                "Item_SM2_Block4",
            ),
            RegistryItem.itemRegistrations.map { it.registryName },
        )
        assertEquals(
            listOf("Bullet_CIWS", "Bullet_5inch", "Bullet_127mm"),
            RegistryItem.ammoItemRegistrations.map { it.registryName },
        )
        assertEquals(
            listOf(ItemBulletCIWS::class.java, ItemBullet5inch::class.java, ItemBullet127mm::class.java),
            RegistryItem.ammoItemRegistrations.map { it.item.javaClass },
        )

        val allNames = RegistryItem.itemRegistrations.map { it.registryName } +
            RegistryItem.ammoItemRegistrations.map { it.registryName }
        assertEquals(14, allNames.size)
        assertEquals(allNames.size, allNames.toSet().size)
    }

    @Test
    fun `original ammunition constructors preserve identity and flat presentation`() {
        val expected = listOf(
            AmmoExpected("ItemBulletCIWS", "asm:bullet_ciws", 31, "assets/asm/textures/items/bullet_ciws.png"),
            AmmoExpected("Item_Bullet_5inch", "asm:bullet_127mm", 20, "assets/asm/textures/items/bullet_127mm.png"),
            AmmoExpected("Item_Bullet_127", "asm:bullet_127mm", 22, "assets/asm/textures/items/bullet_127mm.png"),
        )

        RegistryItem.ammoItemRegistrations.zip(expected).forEach { (entry, expectedItem) ->
            val item = entry.item
            assertEquals("item.${expectedItem.unlocalizedName}", item.unlocalizedName)
            assertEquals(expectedItem.textureName, iconName(item))
            assertSame(AegisSystemMod.ASMTabs, item.creativeTab)
            assertEquals(expectedItem.maxStackSize, item.itemStackLimit)
            assertTrue(javaClass.classLoader.getResource(expectedItem.assetPath) != null)
            assertTrue(item.javaClass.superclass == Item::class.java)
            assertTrue(item.javaClass.declaredMethods.isEmpty())
        }
    }

    @Test
    fun `catalog item adds no use hooks beyond vanilla Item`() {
        val declaredNames = MissileItem::class.java.declaredMethods.map { it.name }.toSet()
        assertEquals(emptySet(), declaredNames.intersect(setOf("onItemUse", "onItemRightClick", "onEaten")))
    }

    private fun iconName(item: Item): String = Item::class.java.getDeclaredField("iconString")
        .apply { isAccessible = true }
        .get(item) as String

    private data class Expected(
        val kind: MissileItemKind,
        val unlocalizedName: String,
        val textureName: String,
    )

    private data class AmmoExpected(
        val unlocalizedName: String,
        val textureName: String,
        val maxStackSize: Int,
        val assetPath: String,
    )
}
