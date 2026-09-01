package mil.usn.asm.cable.client

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler
import mil.usn.asm.cable.BlockCable
import mil.usn.asm.cable.CableGeometry
import mil.usn.asm.cable.CableRenderType
import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.client.renderer.RenderBlocks
import net.minecraft.client.renderer.Tessellator
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.IIcon
import net.minecraft.world.IBlockAccess
import org.lwjgl.opengl.GL11

/** World geometry renderer plus the original fixed Cable item segment. */
class CableWorldRenderer : ISimpleBlockRenderingHandler {
    override fun renderInventoryBlock(block: Block, metadata: Int, modelId: Int, renderer: RenderBlocks) {
        if (modelId != renderId || block !== BlockCable) return
        val itemState = RenderState(renderer)
        val oldMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE)
        var pushed = false
        try {
            GL11.glMatrixMode(GL11.GL_MODELVIEW)
            GL11.glPushMatrix()
            pushed = true
            GL11.glTranslatef(-0.5f, -0.5f, -0.5f)
            val normalized = metadata.coerceIn(0, 2)
            val bounds = itemSegmentBounds()
            renderer.setRenderBounds(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ)
            renderItemFaces(renderer, block, normalized)
        } finally {
            try {
                try {
                    if (pushed) {
                        GL11.glMatrixMode(GL11.GL_MODELVIEW)
                        GL11.glPopMatrix()
                    }
                } finally {
                    GL11.glMatrixMode(oldMatrixMode)
                }
            } finally {
                itemState.restore(renderer)
            }
        }
    }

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

    override fun shouldRender3DInInventory(modelId: Int): Boolean = modelId == renderId

    override fun getRenderId(): Int = CableRenderType.id

    private fun renderItemFaces(renderer: RenderBlocks, block: Block, metadata: Int) {
        val tessellator = Tessellator.instance
        fun face(normalX: Float, normalY: Float, normalZ: Float, draw: (IIcon) -> Unit, side: Int) {
            tessellator.startDrawingQuads()
            try {
                tessellator.setNormal(normalX, normalY, normalZ)
                draw(renderer.getBlockIconFromSideAndMetadata(block, side, metadata))
            } finally {
                tessellator.draw()
            }
        }
        face(0f, -1f, 0f, { renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, it) }, 0)
        face(0f, 1f, 0f, { renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, it) }, 1)
        face(0f, 0f, -1f, { renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, it) }, 2)
        face(0f, 0f, 1f, { renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, it) }, 3)
        face(-1f, 0f, 0f, { renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, it) }, 4)
        face(1f, 0f, 0f, { renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, it) }, 5)
    }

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

internal fun itemSegmentBounds(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(0.0, 0.4, 0.375, 1.0, 0.65, 0.625)
