package mil.usn.asm.registry

import cpw.mods.fml.common.registry.GameRegistry
import mil.usn.asm.missile.item.MissileCatalogItems
import mil.usn.asm.missile.item.MissileItem

internal data class ItemRegistration(
    val registryName: String,
    val item: MissileItem,
)

/** The complete, ordered Tier B1 Item registration manifest. */
object RegistryItem {
    internal val itemRegistrations: List<ItemRegistration> = listOf(
        ItemRegistration("Item_SM-2", MissileCatalogItems.sm2),
        ItemRegistration("Used_Mk.13_canister", MissileCatalogItems.canister13),
        ItemRegistration("Item_TcTM", MissileCatalogItems.tctm),
        ItemRegistration("Used_Mk.14_canister", MissileCatalogItems.canister14),
        ItemRegistration("Item_ASR", MissileCatalogItems.asr),
        ItemRegistration("Used_Mk.15_canister", MissileCatalogItems.canister15),
        ItemRegistration("Used_Mk.25_canister", MissileCatalogItems.canister25),
        ItemRegistration("Used_Mk.214_canister", MissileCatalogItems.canister214),
        ItemRegistration("Item_SM3", MissileCatalogItems.sm3),
        ItemRegistration("Used_Mk.21_canister", MissileCatalogItems.canister21),
        ItemRegistration("Item_SM2_Block4", MissileCatalogItems.sm2Block4),
    )

    internal fun registerAll() {
        itemRegistrations.forEach { entry ->
            GameRegistry.registerItem(entry.item, entry.registryName)
        }
    }
}
