package mil.usn.asm.machineI.uyk43

enum class UYK43Type(val viewName: String) {
    None("None") { override fun createTE() = TileUYK43(None) },
    ADS("ADS") { override fun createTE() = TileUYK43_ADS() },
    CD("C&D") { override fun createTE() = TileUYK43_CD() },
    SPY1("SPY1") { override fun createTE() = TileUYK43_SPY1D() },
    WCS("WCS") { override fun createTE() = TileUYK43_WCS() },
    LINK("LINK") { override fun createTE() = TileUYK43_LINK() },
    GunFCS("GunFCS") { override fun createTE() = TileUYK43_GunFCS() },
    BMD("BMD") { override fun createTE() = TileUYK43_BMD() },
    ACTS("ACTS") { override fun createTE() = TileUYK43_ACTS() };

    abstract fun createTE(): TileUYK43
}
