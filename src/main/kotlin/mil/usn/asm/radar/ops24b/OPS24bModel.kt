package mil.usn.asm.radar.ops24b

import net.minecraft.client.model.ModelBase
import net.minecraft.client.model.ModelRenderer
import net.minecraft.entity.Entity

class OPS24bModel : ModelBase() {
    val box = ModelRenderer(this, 0, 0).apply {
        addBox(-8f, -8f, -8f, 16, 16, 16)
    }

    override fun render(entity: Entity?, f: Float, f1: Float, f2: Float, f3: Float, f4: Float, f5: Float) {
        box.render(f5)
    }
}
