package mil.usn.asm.registry

import cpw.mods.fml.common.registry.GameRegistry
import mil.usn.asm.missile.item.MissileCatalogItems
import mil.usn.asm.missile.item.MissileItem
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS
import mil.usn.asm.weapon.mk455inchGun.bullet5inch.ItemBullet5inch
import mil.usn.asm.weapon.otoM127mm.bullet127.ItemBullet127mm
import net.minecraft.item.Item

internal data class ItemRegistration(
    val registryName: String,
    val item: MissileItem,
)

internal data class AmmoItemRegistration(
    val registryName: String,
    val item: Item,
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

    /** The three original constructor-only ammunition Items, in original catalog order. */
    internal val ammoItemRegistrations: List<AmmoItemRegistration> = listOf(
        AmmoItemRegistration("Bullet_CIWS", ItemBulletCIWS()),
        AmmoItemRegistration("Bullet_5inch", ItemBullet5inch()),
        AmmoItemRegistration("Bullet_127mm", ItemBullet127mm()),
    )

    internal fun registerAll() {
        itemRegistrations.forEach { entry ->
            GameRegistry.registerItem(entry.item, entry.registryName)
        }
        ammoItemRegistrations.forEach { entry ->
            GameRegistry.registerItem(entry.item, entry.registryName)
        }
    }
}
