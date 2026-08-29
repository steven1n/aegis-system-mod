package mil.usn.asm.coreMod

import cpw.mods.fml.relauncher.IFMLLoadingPlugin
import cpw.mods.fml.relauncher.IFMLLoadingPlugin.MCVersion
import cpw.mods.fml.relauncher.IFMLLoadingPlugin.SortingIndex
import cpw.mods.fml.relauncher.IFMLLoadingPlugin.TransformerExclusions

/**
 * CoreMod 入口。由 jar MANIFEST 里的 `FMLCorePlugin` 指向本类。
 *
 * [TransformerExclusions] 列出的包**不会**被自己的 transformer 处理——必须排除
 * kotlin 运行时和 coreMod 自身，否则会在类加载期递归。注意同时列出重定位前后的
 * kotlin 包名：开发环境是 `kotlin.*`，发布 jar 经 shadow 重定位后是
 * `mil.usn.asm.libs.kotlin.*`。
 *
 * [SortingIndex] 1100 > 1000，保证在 FML 的反混淆 transformer 之后运行，这样
 * [ASMClassTransformer.transform] 拿到的 `transformedName` 已经是 MCP/SRG 名。
 */
@TransformerExclusions(
    "kotlin",
    "mil.usn.asm.libs.kotlin",
    "mil.usn.asm.coreMod",
)
@SortingIndex(1100)
@MCVersion("1.7.10")
class ASMFMLLoadingPlugin : IFMLLoadingPlugin {

    override fun getASMTransformerClass(): Array<String> =
        arrayOf("mil.usn.asm.coreMod.ASMClassTransformer")

    override fun getModContainerClass(): String? = null

    override fun getSetupClass(): String? = null

    override fun getAccessTransformerClass(): String? = null

    override fun injectData(data: MutableMap<String, Any>) {
        isSrgName = data["runtimeDeobfuscationEnabled"] as Boolean
    }

    companion object {
        /**
         * 运行时是否启用了 SRG 反混淆。开发环境为 false（用 MCP 名），
         * 打包进正式游戏时为 true（用 SRG 名）。
         */
        @JvmStatic
        private var isSrgName: Boolean = false

        @JvmStatic
        fun getSrgOrMcpName(mcp: String, srg: String): String = if (isSrgName) srg else mcp
    }
}
