package mil.usn.asm.modelLoader

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import net.minecraftforge.client.model.IModelCustom
import org.lwjgl.opengl.GL11

/** CPU OBJ parsing with the original lazy client display-list and reload ownership. */
@SideOnly(Side.CLIENT)
class ObjModel internal constructor(
    val resource: ResourceLocation,
    val data: ObjModelData,
) : IModelCustom {
    private val displayLists = linkedMapOf<Int, Int>()

    fun containsPart(partName: String): Boolean = data.containsPart(partName)

    override fun getType(): String = "obj"

    override fun renderAll() = data.groups.forEachIndexed(::renderGroup)

    override fun renderOnly(vararg groupNames: String) {
        data.groups.forEachIndexed { index, group ->
            if (groupNames.any(group::matches)) renderGroup(index, group)
        }
    }

    override fun renderPart(partName: String) = renderOnly(partName)

    override fun renderAllExcept(vararg excludedGroupNames: String) {
        data.groups.forEachIndexed { index, group ->
            if (excludedGroupNames.none(group::matches)) renderGroup(index, group)
        }
    }

    private fun renderGroup(index: Int, group: ObjGroup) {
        val displayList = displayLists[index] ?: compile(group).also { displayLists[index] = it }
        GL11.glCallList(displayList)
    }

    private fun compile(group: ObjGroup): Int {
        val id = GL11.glGenLists(1)
        check(id != 0) { "Could not allocate an OpenGL display list for $resource/${group.name}" }
        GL11.glNewList(id, GL11.GL_COMPILE)
        GL11.glBegin(GL11.GL_TRIANGLES)
        group.triangles.forEach { triangle ->
            repeat(3) { corner ->
                val normal = triangle.cornerNormals[corner]
                val uv = triangle.textureCoordinates[corner]
                val vertex = data.vertices[triangle.vertexIndices[corner]]
                GL11.glNormal3f(normal.x, normal.y, normal.z)
                GL11.glTexCoord2f(uv.u, uv.v)
                GL11.glVertex3f(vertex.x, vertex.y, vertex.z)
            }
        }
        GL11.glEnd()
        GL11.glEndList()
        return id
    }

    internal fun dispose() {
        displayLists.values.forEach { GL11.glDeleteLists(it, 1) }
        displayLists.clear()
    }

    companion object {
        internal fun load(resource: ResourceLocation): ObjModel {
            val resourceManager = Minecraft.getMinecraft().resourceManager
            resourceManager.getResource(resource).inputStream.use { stream ->
                return ObjModel(resource, ObjParser.parse(stream, resource.toString()))
            }
        }
    }
}
