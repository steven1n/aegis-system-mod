package mil.usn.asm.gen

import java.io.File

object Main {
    @JvmStatic
    fun main(args: Array<String>) {
        val base = File(args[0])
        mil.usn.asm.gen.Vec3XGen.generates(base)
        mil.usn.asm.gen.Vec2XGen.generates(base)
        mil.usn.asm.gen.Vec3IRangeGen.generates(base)
    }
}
