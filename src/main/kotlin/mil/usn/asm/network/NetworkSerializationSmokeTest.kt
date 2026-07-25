package mil.usn.asm.network

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/**
 * Minimal manual smoke test for the JDK-only parts of [NetworkSerialization],
 * run as a plain `main()` (this project has no test source set yet — same
 * convention as [mil.usn.asm.observer.main] / [mil.usn.asm.cable.main]).
 *
 * Focuses on the list/collection round-trips (which "fix" the Vineflower
 * `for (i in size..0)` resugar artifact into a correct `repeat(size)`) and the
 * gzip stream wrappers. The ByteBuf/UTF8 helpers need a live Netty buffer +
 * Forge's ByteBufUtils, so they're exercised at runtime in-game, not here.
 */
fun main() {
    var failures = 0
    fun check(label: String, condition: Boolean) {
        val status = if (condition) "PASS" else "FAIL"
        if (!condition) failures++
        println("[$status] $label")
    }

    // --- 1. writeList / readList round-trip (the resugar-artifact fix) ---
    run {
        val original = listOf(1, 20, 300, 4000, -5)
        val out = ByteArrayOutputStream()
        out.forData().writeList(original) { d, v -> d.writeInt(v) }
        val back = ByteArrayInputStream(out.toByteArray()).toData().readList { it.readInt() }
        check("writeList/readList preserves elements + order", back == original)
    }

    // --- 2. empty list round-trip (size=0 must read zero elements, not loop) ---
    run {
        val out = ByteArrayOutputStream()
        out.forData().writeList(emptyList<Int>()) { d, v -> d.writeInt(v) }
        val back = ByteArrayInputStream(out.toByteArray()).toData().readList { it.readInt() }
        check("empty writeList/readList yields empty list", back.isEmpty())
    }

    // --- 3. writeCollection / readCollectionTo round-trip into a Set ---
    run {
        val original = setOf("alpha", "beta", "gamma")
        val out = ByteArrayOutputStream()
        out.forData().writeCollection(original) { d, v -> d.writeUTF(v) }
        val back = ByteArrayInputStream(out.toByteArray()).toData()
            .readCollectionTo(mutableSetOf<String>()) { it.readUTF() }
        check("writeCollection/readCollectionTo preserves a Set", back == original)
    }

    // --- 4. size prefix is honored (a second value after the list is still readable) ---
    run {
        val out = ByteArrayOutputStream()
        val dout = out.forData()
        dout.writeList(listOf(7, 8)) { d, v -> d.writeInt(v) }
        dout.writeInt(999) // trailing marker
        val din = ByteArrayInputStream(out.toByteArray()).toData()
        val list = din.readList { it.readInt() }
        val trailer = din.readInt()
        check("readList consumes exactly `size` elements, leaving the trailer", list == listOf(7, 8) && trailer == 999)
    }

    // --- 5. gzip / gunzip stream round-trip ---
    run {
        val payload = "cable network state ".repeat(50).toByteArray()
        val out = ByteArrayOutputStream()
        out.gzip().use { it.write(payload) }
        val compressed = out.toByteArray()
        val restored = ByteArrayInputStream(compressed).gunzip().use { it.readBytes() }
        check("gzip/gunzip round-trip restores payload", restored.contentEquals(payload))
        check("gzip actually compresses repetitive data", compressed.size < payload.size)
    }

    println(if (failures == 0) "ALL PASS" else "$failures FAILURE(S)")
}
