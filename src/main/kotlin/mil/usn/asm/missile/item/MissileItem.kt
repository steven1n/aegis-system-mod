package mil.usn.asm.missile.item

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.enums.MissileItemKind
import net.minecraft.item.Item

/**
 * A creative-catalog representation of a missile or its spent canister.
 *
 * Tier B1 deliberately owns only the stable item identity and presentation.
 * Launch, use, inventory consumption, NBT, and network behavior remain with
 * later, separately accepted weapon slices.
 */
open class MissileItem(
    val kind: MissileItemKind,
    unlocalizedName: String,
    textureName: String,
) : Item() {
    init {
        setCreativeTab(AegisSystemMod.ASMTabs)
        setMaxStackSize(1)
        setUnlocalizedName(unlocalizedName)
        setTextureName(textureName)
    }
}
