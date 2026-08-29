package mil.usn.asm.machineI.uyk44

enum class UYK44Type(val viewName: String) {
    None("None"),
    LAMPS("LAMPS"),
    VLA("VLA"),
    SatelliteTR("SatelliteTR") { override fun createTE() = TileUYK44SatelliteTR() },
    SurfaceRadar("SurfaceRadar") { override fun createTE() = TileUYK44SurfaceRadar() },
    DataLINK11("DataLINK11") { override fun createTE() = TileUYK44DataLINK11() },
    DataLINK4A("DataLINK4A"),
    HarpoonMissile("HarpoonMissile") { override fun createTE() = TileUYK44HarpoonMissile() },
    TomahawkMissile("TomahawkMissile"),
    MissileVLS("MissileVLS") { override fun createTE() = TileUYK44MissileVLS() },
    GunFCS("GunFCS") { override fun createTE() = TileUYK44GunFCS() },
    MissileFCS("MissileFCS") { override fun createTE() = TileUYK44MissileFCS() },
    CIWS("CIWS") { override fun createTE() = TileUYK44CIWS() };

    open fun createTE(): TileUYK44 {
        return TileSimpleUYK44(this)
    }
}
