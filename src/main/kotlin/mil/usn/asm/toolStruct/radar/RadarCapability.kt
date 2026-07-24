package mil.usn.asm.toolStruct.radar

/** Something that receives ADS-relayed data (surface radar / satellite feeds routed through a CD). */
interface IDataReceiveWithADS

/** Anything exposing a live radar-tracking access point (CD, LSD, etc). */
interface IEntityRadarAccess

/** A GUI-facing "radar screen" host (LSD, UYQ21, etc) — see `gui.radarGui`. */
interface RadarViewer {
    val radarAccess: IEntityRadarAccess
}