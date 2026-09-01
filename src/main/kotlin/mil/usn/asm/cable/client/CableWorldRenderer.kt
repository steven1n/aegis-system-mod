package mil.usn.asm.cable.client

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler
import mil.usn.asm.cable.BlockCable
import mil.usn.asm.cable.CableGeometry
import mil.usn.asm.cable.CableRenderType
import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.client.renderer.RenderBlocks
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.IIcon
import net.minecraft.world.IBlockAccess

/** World-only renderer for locally-derived Cable geometry. */
class CableWorldRenderer : ISimpleBlockRenderingHandler {
    override fun renderInventoryBlock(block: Block, metadata: Int, modelId: Int, renderer: RenderBlocks) = Unit

    override fun renderWorldBlock(
        world: IBlockAccess,
        x: Int,
        y: Int,
        z: Int,
        block: Block,
        modelId: Int,
        renderer: RenderBlocks,
    ): Boolean {
        if (modelId != renderId || block !== BlockCable) return false
        val saved = RenderState(renderer)
        try {
            clearUvs(renderer)
            val shape = CableGeometry.shapeAt(world, x, y, z)
            render(renderer, block, x, y, z, CableGeometry.center)
            shape.connectedFacings.forEach { facing ->
                rotateUvs(renderer, facing)
                render(renderer, block, x, y, z, CableGeometry.armFor(facing))
                val extension = shape.connectionAt(facing)?.extensionLength ?: 0.0
                if (extension > 0.0) {
                    render(
                        renderer,
                        IconDelegatingCableBlock(block, world.getBlockMetadata(x, y, z)),
                        x + facing.frontOffsetX,
                        y + facing.frontOffsetY,
                        z + facing.frontOffsetZ,
                        CableGeometry.extensionAtEndpointFor(facing, extension),
                    )
                }
                clearUvs(renderer)
            }
            return true
        } finally {
            saved.restore(renderer)
        }
    }

    override fun shouldRender3DInInventory(modelId: Int): Boolean = false

    override fun getRenderId(): Int = CableRenderType.id

    private fun render(renderer: RenderBlocks, block: Block, x: Int, y: Int, z: Int, bounds: AxisAlignedBB) {
        renderer.setRenderBounds(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ)
        renderer.renderStandardBlock(block, x, y, z)
    }

    private fun rotateUvs(renderer: RenderBlocks, facing: net.minecraft.util.EnumFacing) {
        when (facing) {
            net.minecraft.util.EnumFacing.NORTH, net.minecraft.util.EnumFacing.SOUTH -> {
                renderer.uvRotateWest = 1
                renderer.uvRotateEast = 1
            }
            net.minecraft.util.EnumFacing.WEST, net.minecraft.util.EnumFacing.EAST -> {
                renderer.uvRotateNorth = 1
                renderer.uvRotateSouth = 1
                renderer.uvRotateBottom = 2
                renderer.uvRotateTop = 2
            }
            else -> Unit
        }
    }

    private fun clearUvs(renderer: RenderBlocks) {
        renderer.uvRotateBottom = 0
        renderer.uvRotateTop = 0
        renderer.uvRotateNorth = 0
        renderer.uvRotateSouth = 0
        renderer.uvRotateWest = 0
        renderer.uvRotateEast = 0
    }

    /** Unregistered texture delegate for endpoint components; it has no world identity. */
    private class IconDelegatingCableBlock(private val cable: BlockCable, private val metadata: Int) : Block(Material.air) {
        override fun getIcon(side: Int, ignored: Int): IIcon = cable.getIcon(side, metadata)
    }

    private class RenderState(renderer: RenderBlocks) {
        private val minX = renderer.renderMinX
        private val minY = renderer.renderMinY
        private val minZ = renderer.renderMinZ
        private val maxX = renderer.renderMaxX
        private val maxY = renderer.renderMaxY
        private val maxZ = renderer.renderMaxZ
        private val bottom = renderer.uvRotateBottom
        private val top = renderer.uvRotateTop
        private val north = renderer.uvRotateNorth
        private val south = renderer.uvRotateSouth
        private val west = renderer.uvRotateWest
        private val east = renderer.uvRotateEast
        private val overrideTexture = renderer.overrideBlockTexture

        fun restore(renderer: RenderBlocks) {
            renderer.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ)
            renderer.uvRotateBottom = bottom
            renderer.uvRotateTop = top
            renderer.uvRotateNorth = north
            renderer.uvRotateSouth = south
            renderer.uvRotateWest = west
            renderer.uvRotateEast = east
            renderer.overrideBlockTexture = overrideTexture
        }
    }
}
