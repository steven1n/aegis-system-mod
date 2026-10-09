package mil.usn.asm.network

import cpw.mods.fml.common.network.NetworkRegistry
import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.hooks.getLoadingPlayersAt
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.world.World
import net.minecraft.world.WorldServer

/**
 * The mod's single SimpleImpl network channel and packet registry.
 *
 * Rewritten from `network/PacketHandlerASM.kt`. This is the A-layer
 * infrastructure only: the channel, the send helpers, and the reserved packet
 * ID table ([PacketId]). The actual [init] registrations are commented out
 * because the 64 concrete message classes haven't been rewritten yet — each
 * one gets un-commented (and its handler wired) as its owning business module
 * is ported. The discriminator numbers and sides are preserved verbatim in
 * [PacketId] so the wire protocol stays byte-compatible and no ID is lost.
 */
object PacketHandlerASM {

    /** Channel name must match the original for protocol compatibility. */
    // The single SimpleImpl channel is created when the normal preInit call to
    // init() registers messages. Keeping its construction lazy also lets
    // headless tests exercise the production send seam without bootstrapping
    // Forge's LaunchClassLoader.
    private val channel: SimpleNetworkWrapper by lazy(LazyThreadSafetyMode.NONE) {
        NetworkRegistry.INSTANCE.newSimpleChannel("AegisSystemMod")
    }
    private val registeredKeys = linkedSetOf<Pair<Side, Int>>()
    /** Headless transport seam; production always delegates to SimpleImpl. */
    internal var sendToPlayerForTests: ((IMessage, EntityPlayerMP) -> Unit)? = null

    /**
     * Registers every message type currently owned by a migrated module.
     * Remaining reserved IDs are enabled together with their business module. When porting a message
     * class, add a line here of the form:
     *
     *     register(Foo.Companion, Foo::class.java, PacketId.FOO, PacketId.FOO_SIDE)
     *
     * using the reserved id/side from [PacketId]. Some packets are registered
     * on *both* sides under the same discriminator (e.g. AllyShare, Power,
     * ActsModeSet) — those get two `register` calls, matching the original.
     */
    fun init() {
        register(mil.usn.asm.network.li.LaunchingItemDataNewMessage.Companion, mil.usn.asm.network.li.LaunchingItemDataNewMessage::class.java, PacketId.LAUNCHING_ITEM_DATA_NEW, Side.CLIENT)
        register(mil.usn.asm.network.li.LaunchingItemUpdateToCliMessage.Companion, mil.usn.asm.network.li.LaunchingItemUpdateToCliMessage::class.java, PacketId.LAUNCHING_ITEM_UPDATE_TO_CLI, Side.CLIENT)
        register(mil.usn.asm.network.radar.ClearRadarDataMessage.Companion, mil.usn.asm.network.radar.ClearRadarDataMessage::class.java, PacketId.CLEAR_RADAR_DATA, Side.SERVER)
        register(mil.usn.asm.network.radar.RadarDataNewMessage.Companion, mil.usn.asm.network.radar.RadarDataNewMessage::class.java, PacketId.RADAR_DATA_NEW, Side.CLIENT)
        register(mil.usn.asm.network.radar.RadarDataUpdateMessage.Companion, mil.usn.asm.network.radar.RadarDataUpdateMessage::class.java, PacketId.RADAR_DATA_UPDATE, Side.CLIENT)
        register(mil.usn.asm.network.link11.SetLink11SettingMessage.Companion, mil.usn.asm.network.link11.SetLink11SettingMessage::class.java, PacketId.SET_LINK11_SETTING, Side.SERVER)
        register(mil.usn.asm.network.link11.SetLink11SettingMessage.Companion, mil.usn.asm.network.link11.SetLink11SettingMessage::class.java, PacketId.SET_LINK11_SETTING, Side.CLIENT)
        register(mil.usn.asm.network.link11.RequestLink11Setting.Companion, mil.usn.asm.network.link11.RequestLink11Setting::class.java, PacketId.REQUEST_LINK11_SETTING, Side.SERVER)
        register(mil.usn.asm.network.link11.ShowToastLink11ChannelNothing.Companion, mil.usn.asm.network.link11.ShowToastLink11ChannelNothing::class.java, PacketId.SHOW_TOAST_LINK11_CHANNEL_NOTHING, Side.CLIENT)
        register(mil.usn.asm.network.link11.ShowToastLink11ChannelTooFar.Companion, mil.usn.asm.network.link11.ShowToastLink11ChannelTooFar::class.java, PacketId.SHOW_TOAST_LINK11_CHANNEL_TOO_FAR, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.LSDGuiOperationMessage.Companion, mil.usn.asm.network.tileSync.LSDGuiOperationMessage::class.java, PacketId.LSD_GUI_OPERATION, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.LSDOperationMessage.Companion, mil.usn.asm.network.tileSync.LSDOperationMessage::class.java, PacketId.LSD_OPERATION, Side.SERVER)
        register(mil.usn.asm.network.tileSync.MSetSeat.Companion, mil.usn.asm.network.tileSync.MSetSeat::class.java, PacketId.M_SET_SEAT, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.AngPitchYawMessage.Companion, mil.usn.asm.network.tileSync.AngPitchYawMessage::class.java, PacketId.ANG_PITCH_YAW, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.GunMessage.Companion, mil.usn.asm.network.tileSync.GunMessage::class.java, PacketId.GUN, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.RotateONOFFMessage.Companion, mil.usn.asm.network.tileSync.RotateONOFFMessage::class.java, PacketId.ROTATE_ON_OFF, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.SyncAutoWeaponMessage.Companion, mil.usn.asm.network.tileSync.SyncAutoWeaponMessage::class.java, PacketId.SYNC_AUTO_WEAPON, Side.CLIENT)
        register(mil.usn.asm.network.other.PositionSoundMessage.Companion, mil.usn.asm.network.other.PositionSoundMessage::class.java, PacketId.POSITION_SOUND, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.PowerMessage.Companion, mil.usn.asm.network.tileSync.PowerMessage::class.java, PacketId.POWER, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.PowerMessage.Companion, mil.usn.asm.network.tileSync.PowerMessage::class.java, PacketId.POWER, Side.SERVER)
        register(mil.usn.asm.network.tileSync.RPowerMessage.Companion, mil.usn.asm.network.tileSync.RPowerMessage::class.java, PacketId.R_POWER, Side.SERVER)
        register(mil.usn.asm.network.tileSync.RadarEnabledMessage.Companion, mil.usn.asm.network.tileSync.RadarEnabledMessage::class.java, PacketId.RADAR_ENABLED, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.RequestRadarEnabledMessage.Companion, mil.usn.asm.network.tileSync.RequestRadarEnabledMessage::class.java, PacketId.REQUEST_RADAR_ENABLED, Side.SERVER)
        register(mil.usn.asm.network.tileSync.RUYKMode.Companion, mil.usn.asm.network.tileSync.RUYKMode::class.java, PacketId.R_UYK_MODE, Side.SERVER)
        register(mil.usn.asm.network.tileSync.UYKModeSetMessage.Companion, mil.usn.asm.network.tileSync.UYKModeSetMessage::class.java, PacketId.UYK_MODE_SET, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.UYKModeSetMessage.Companion, mil.usn.asm.network.tileSync.UYKModeSetMessage::class.java, PacketId.UYK_MODE_SET, Side.SERVER)
        register(mil.usn.asm.network.tileSync.UYK44ModeSetMessage.Companion, mil.usn.asm.network.tileSync.UYK44ModeSetMessage::class.java, PacketId.UYK44_MODE_SET, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.UYK44ModeSetMessage.Companion, mil.usn.asm.network.tileSync.UYK44ModeSetMessage::class.java, PacketId.UYK44_MODE_SET, Side.SERVER)
        register(mil.usn.asm.network.tileSync.CableConnectionDataPacketMessage.Companion, mil.usn.asm.network.tileSync.CableConnectionDataPacketMessage::class.java, PacketId.CABLE_CONNECTION_DATA_PACKET, Side.CLIENT)
        register(mil.usn.asm.network.tileSync.RequestCableConnectionDataMessage.Companion, mil.usn.asm.network.tileSync.RequestCableConnectionDataMessage::class.java, PacketId.REQUEST_CABLE_CONNECTION_DATA, Side.SERVER)

        check(
            registeredKeys.filter { it.first == Side.SERVER }.map { it.second }.toSet() ==
                ServerPacketPolicies.active.map(ServerPacketPolicy::discriminator).toSet(),
        ) { "server packet registrations and security policies differ" }
    }

    fun <REQ : IMessage, REPLY : IMessage?> register(
        handler: IMessageHandler<REQ, REPLY>,
        messageType: Class<REQ>,
        discriminator: Int,
        side: Side,
    ) {
        check(registeredKeys.add(side to discriminator)) {
            "duplicate packet discriminator $discriminator on $side"
        }
        if (side == Side.SERVER) {
            check(ServerPacketPolicies.byDiscriminator(discriminator) != null) {
                "server packet $discriminator has no security policy"
            }
        }
        channel.registerMessage(handler, messageType, discriminator, side)
    }

    fun sendPacketServer(message: IMessage) {
        channel.sendToServer(message)
    }

    fun sendPacketAll(message: IMessage) {
        channel.sendToAll(message)
    }

    fun sendPacketEPM(message: IMessage, player: EntityPlayerMP) {
        val fixture = sendToPlayerForTests
        if (fixture != null) fixture(message, player) else channel.sendTo(message, player)
    }

    /** An 80 mutation refreshes watchers and the requester exactly once each. */
    internal fun sendLink11State(message: IMessage, world: World, x: Int, z: Int,
                                 requester: EntityPlayerMP) {
        val watchers = (world as? WorldServer)?.playerManager?.getLoadingPlayersAt(x shr 4, z shr 4)
        val recipients = LinkedHashSet<EntityPlayerMP>()
        if (watchers != null) recipients.addAll(watchers)
        recipients.add(requester)
        recipients.forEach { sendPacketEPM(message, it) }
    }

    fun sendPacketAround(message: IMessage, dimension: Int, x: Double, y: Double, z: Double, range: Double) {
        channel.sendToAllAround(message, NetworkRegistry.TargetPoint(dimension, x, y, z, range))
    }

    /**
     * 只发给**正在观察该方块所在区块**的玩家。
     *
     * 这是全 mod 网络性能优化的核心手段：设备状态同步包非常密集，广播全服会白白
     * 浪费带宽给根本看不见这个方块的玩家。依赖 coreMod 注入到原版 `PlayerManager`
     * 上的 [mil.usn.asm.hooks.getLoadingPlayersAt]（原版没有这个查询 API）。
     *
     * 只能在服务端调用；[world] 必须是 [WorldServer]，否则直接返回不发包。
     */
    fun sendPacketPlayersLoadingTheBlock(message: IMessage, world: World, x: Int, z: Int) {
        val server = world as? WorldServer ?: return
        val watchers = server.playerManager.getLoadingPlayersAt(x shr 4, z shr 4)
        for (player in watchers) {
            channel.sendTo(message, player)
        }
    }
}

/**
 * Reserved packet discriminators + sides, transcribed verbatim from the
 * original `PacketHandlerASM.init()`. This is the most complete map of the
 * mod's networked interactions that exists — every player action (switch VLS
 * page, set Link11 channel, manual-fire permission, radar toggle, ...) maps to
 * one entry here. Keep it as the authoritative ID table as message classes get
 * ported so no two packets collide and the wire format stays compatible.
 *
 * A few discriminators are shared across both sides (registered twice in the
 * original), noted inline.
 */
object PacketId {
    // --- li (LaunchingItem) ---
    const val ADD_REQUEST_TARGET = 16                 // SERVER
    const val LANCING_ITEM_DATA_UPDATE_TO_SERVER = 17 // SERVER   (sic: "Lancing" typo is original)
    const val LAUNCHING_ITEM_DATA_NEW = 18            // CLIENT
    const val LAUNCHING_ITEM_UPDATE_TO_CLI = 19       // CLIENT
    const val WAYPOINT_UPDATE = 20                    // SERVER
    const val SHOW_TOAST_LI_FIRE_RESULT = 9           // CLIENT

    // --- gunLi (GunLaunchingItem) ---
    const val GUN_LANCING_ITEM_DATA_UPDATE_TO_SERVER = 112 // SERVER
    const val GUN_LAUNCHING_ITEM_DATA_NEW = 113            // CLIENT
    const val GUN_LAUNCHING_ITEM_UPDATE_TO_CLI = 114       // CLIENT
    const val GUN_MANUAL_FIRE_PERMISSION = 115             // SERVER + CLIENT (registered on both)
    const val GUN_MANUAL_FIRE_LAUNCH = 116                 // SERVER

    // --- missile ---
    const val LAUNCHING = 32          // CLIENT
    const val MISSILE_EXPLODE = 33    // CLIENT
    const val MISSILE_LAUNCHED = 34   // CLIENT
    const val MISSILE_REQUEST_SYNC = 35 // SERVER
    const val MISSILE_STARE = 36      // CLIENT
    const val REG_DEL_MISSILE = 37    // CLIENT

    // --- radar ---
    const val ALLY_SHARE = 48         // SERVER + CLIENT (registered on both)
    const val CLEAR_RADAR_DATA = 49   // SERVER
    const val RADAR_DATA_NEW = 50     // CLIENT
    const val RADAR_DATA_UPDATE = 51  // CLIENT

    // --- link11 ---
    const val SET_LINK11_SETTING = 80              // SERVER + CLIENT (registered on both)
    const val SHOW_TOAST_LINK11_CHANNEL_NOTHING = 81 // CLIENT
    const val SHOW_TOAST_LINK11_CHANNEL_TOO_FAR = 82 // CLIENT
    const val REQUEST_LINK11_SETTING = 83          // SERVER

    // --- tileSync ---
    const val ANG_PITCH_YAW = 64                  // CLIENT
    const val CABLE_UPDATE = 65                   // CLIENT
    const val REQUEST_UYQ21_MODE_CHANGE = 66      // SERVER
    const val GUN = 67                            // CLIENT
    const val M_SET_SEAT = 68                     // CLIENT
    const val POWER = 69                          // SERVER + CLIENT (registered on both)
    const val ROTATE_ON_OFF = 70                  // SERVER + CLIENT (registered on both)
    const val R_POWER = 71                        // SERVER + CLIENT (registered on both)
    const val R_UYK_MODE = 72                     // SERVER
    const val UYK_MODE_SET = 73                   // SERVER + CLIENT (registered on both)
    const val UYK44_MODE_SET = 74                 // SERVER + CLIENT (registered on both)
    const val SYNC_AUTO_WEAPON = 75               // CLIENT
    const val RADAR_ENABLED = 76                  // CLIENT
    const val OPERATING_MODE = 77                 // SERVER + CLIENT (registered on both)
    const val REQUEST_NBT_DATA = 78               // SERVER
    const val NBT_DATA = 79                       // CLIENT
    const val CABLE_CONNECTION_DATA_PACKET = 96   // CLIENT
    const val LSD_GUI_OPERATION = 97              // CLIENT
    const val LSD_OPERATION = 98                  // SERVER
    const val REQUEST_CABLE_CONNECTION_DATA = 99  // SERVER
    const val REQUEST_RADAR_ENABLED = 100         // SERVER

    // --- other / debug / ui ---
    const val CTUL_SHOW = 0                   // CLIENT
    const val DEAD = 1                        // CLIENT
    const val POSITION_SOUND = 3              // CLIENT
    const val REQUEST_SPAWN_DEMO_ENTITY = 4   // SERVER
    const val SEND_CHAT = 5                   // CLIENT
    const val SET_ASM_DEBUG = 6               // CLIENT
    const val ADD_REQUEST_TARGET_RESULT = 8   // CLIENT
    const val POWER_CANT_CHANGE = 10          // CLIENT
    const val SWITCH_VLS_PAGE = 13            // SERVER
    const val ACTS_MODE_SET = 14              // SERVER + CLIENT (registered on both)
    const val DEBUG_SHOW_CONNECTIONS = 54     // SERVER
    const val DEBUG_GET_INFO = 55             // SERVER
}
