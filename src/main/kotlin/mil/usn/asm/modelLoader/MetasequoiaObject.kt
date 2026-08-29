package mil.usn.asm.modelLoader

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import net.minecraftforge.client.model.IModelCustom
import org.lwjgl.opengl.GL11

/**
 * Renderable MQO model. Parsing is CPU-only; OpenGL display lists are created lazily on the
 * render thread and discarded on a resource reload.
 */
@SideOnly(Side.CLIENT)
class MetasequoiaObject internal constructor(
    val resource: ResourceLocation,
    val data: MqoModelData,
) : IModelCustom {
    private val displayLists = linkedMapOf<String, Int>()

    fun containsPart(partName: String): Boolean = data.containsPart(partName)

    override fun getType(): String = "mqo"

    override fun renderAll() = renderGroups(data.groups)

    override fun renderOnly(vararg groupNames: String) {
        val names = groupNames.map(String::lowercase).toSet()
        renderGroups(data.groups.filter { it.name.lowercase() in names })
    }

    override fun renderPart(partName: String) = renderOnly(partName)

    override fun renderAllExcept(vararg excludedGroupNames: String) {
        val names = excludedGroupNames.map(String::lowercase).toSet()
        renderGroups(data.groups.filterNot { it.name.lowercase() in names })
    }

    private fun renderGroups(groups: List<MqoGroup>) {
        groups.forEach { group ->
            val displayList = displayLists[group.name] ?: compile(group).also { displayLists[group.name] = it }
            GL11.glCallList(displayList)
        }
    }

    private fun compile(group: MqoGroup): Int {
        val id = GL11.glGenLists(1)
        check(id != 0) { "Could not allocate an OpenGL display list for $resource/${group.name}" }
        GL11.glNewList(id, GL11.GL_COMPILE)
        GL11.glBegin(GL11.GL_TRIANGLES)
        group.triangles.forEach { triangle ->
            repeat(3) { corner ->
                val normal = triangle.cornerNormals[corner]
                val uv = triangle.textureCoordinates[corner]
                val vertex = group.vertices[triangle.vertexIndices[corner]]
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
        internal fun load(resource: ResourceLocation): MetasequoiaObject {
            val resourceManager = Minecraft.getMinecraft().resourceManager
            resourceManager.getResource(resource).inputStream.use { stream ->
                val data = MqoParser.parse(stream.readBytes(), resource.toString())
                return MetasequoiaObject(resource, data)
            }
        }
    }
}
