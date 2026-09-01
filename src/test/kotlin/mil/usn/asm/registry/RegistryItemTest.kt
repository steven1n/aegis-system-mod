package mil.usn.asm.registry

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class RegistryItemTest {
    @Test
    fun `Tier B1 registry manifest is exact ordered and unique`() {
        val names = RegistryItem.itemRegistrations.map { it.registryName }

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
            names,
        )
        assertEquals(names.size, names.toSet().size)
        assertFalse("Item_ESSM" in names)
        assertFalse("Item_SRBOC" in names)
    }
}
