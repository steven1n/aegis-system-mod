package mil.usn.asm.radar

import mil.usn.asm.ASMConfigCore

import mil.usn.asm.CommonVars
import mil.usn.asm.Logger
import mil.usn.asm.ModAegisSystem
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.datalink.BmdExtraRadarInfo
import mil.usn.asm.datalink.RadarSystemInfo
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.radar.RadarDataUpdateMessage
import mil.usn.asm.observer.Observable
import mil.usn.asm.observer.Observer
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.radarEntity.recording.RadarDataRecorder
import mil.usn.asm.radarEntity.server.ComplexServerRadarEntityData
import mil.usn.asm.radarEntity.server.SREDUpdateConfig
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.server.SingleServerRadarEntityData
import mil.usn.asm.toolStruct.math.AngleRange
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.toolStruct.IFriendIdentification

import mil.usn.asm.toolStruct.Tool
import mil.usn.asm.toolStruct.WeaponEntity
import mil.usn.asm.toolStruct.WeaponEntityData
import mil.usn.asm.toolStruct.WeaponRadarEntityData
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.weapon.TileAutoWeapon
import mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import mil.usn.asm.weapon.otoM127mm.bullet127.EntityBullet127mm
import java.util.ArrayList
import java.util.Collections
import java.util.Collection
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashSet
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import kotlin.jvm.internal.Intrinsics
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityHanging
import net.minecraft.entity.EntityList
import net.minecraft.entity.item.EntityItem
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.util.MovingObjectPosition
import net.minecraft.util.Vec3
import net.minecraft.world.World

public object EntityRadar {
   private const val ThresholdDistSum: Int = 10000
   private const val ThresholdNumOfUnits: Int = 5
   private var radarSearchPositionX: Int = 0
   private var radarSearchPositionY: Int = 0
   private var radarSearchPositionZ: Int = 0
   public const val SendPacketInterval: Int = 10


   public fun updateRadar(ERA: ServerEntityRadarAccess, radarSysteminfos: Array<RadarSystemInfo>, worldTime: Long, worldObj: World) {
      radarSearchPositionX = ERA.radarSearchPosition
         .x
      radarSearchPositionY = ERA.radarSearchPosition
         .y
      radarSearchPositionZ = ERA.radarSearchPosition
         .z
      val asmEntityList: List<Any> = listOf(ERA.entityList)
      val addedEntityList = ERA.addedEntityList
      val updateEntityList = ERA.updateEntityList
      val delEntityList = ERA.delEntityList
      val addUpIdTr: java.util.HashMap<Int, mil.usn.asm.toolStruct.EntityBasicInfo> = mil.usn.asm.ModAegisSystem.proxy as java.util.HashMap<Int, mil.usn.asm.toolStruct.EntityBasicInfo>
      val allActiveEntities = worldObj.loadedEntityList as List<Any>
      val sredUpdateConfig: SREDUpdateConfig = this.makeSREDUpdateConfigFromRadarSystemInfos(radarSysteminfos)

      try {
         ERA.updateAllEntityListCnt += 1
         if (ERA.updateAllEntityListCnt
               >= mil.usn.asm.ASMConfigCore.rsUptime
            && (
               ERA.isUpdatedAllEntities
                  || allActiveEntities.isEmpty()
            )) {
            ERA.updateAllEntityListCnt = 0
            ERA.updateI = 0
            ERA.isUpdatedAllEntities = false
            val var23 = ERA.listRMED.iterator()

            while (var23.hasNext()) {
               (var23.next() as mil.usn.asm.radarEntity.server.ComplexServerRadarEntityData).checkIsSpited(ERA)
            }

            val var70: Iterator<Any> = ERA.listRMED.iterator()

            while (var70.hasNext()) {
               val var78: ComplexServerRadarEntityData = var70.next() as ComplexServerRadarEntityData
               if (var78.isValidComplex) {
                  var78.update(mil.usn.asm.vector.Vec3D(0.0, 0.0, 0.0), worldTime, sredUpdateConfig)
               }
            }

            updateEntityList.addAll(ERA.listRMED)
            val var65: Iterator<Any> = asmEntityList.iterator()

            while (var65.hasNext()) {
               val var59: ServerRadarEntityData = var65.next() as ServerRadarEntityData
               val var71: RadarEntityStatus = var59.status
               if (var59.trNo == -1
                  || var59.upLost(worldObj.totalWorldTime)
                     >= mil.usn.asm.ASMConfigCore.rsLost) {
                  ERA.lostRadarEntityByTrack(var59.trNo)
               } else if (var71
                  != var59.status) {
                  updateEntityList.add(var59)
               }
            }
         }

         if (!ERA.isUpdatedAllEntities) {
            var var60: Int = 0

            for (var66 in 0 until mil.usn.asm.ASMConfigCore.rsUpdateCount) {
               if (ERA.updateI
                  >= allActiveEntities.size) {
                  ERA.isUpdatedAllEntities = true
                  ERA.updateI = 0
                  break
               }

               var var72: Any = allActiveEntities.get(ERA.updateI) as Entity
               val var79 = ArrayList<mil.usn.asm.toolStruct.EntityBasicInfo>()

               while ((var72 as Entity).ridingEntity != null) {
                  if (!mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString((var72 as Entity).ridingEntity))) {
                     var var85: mil.usn.asm.toolStruct.EntityBasicInfo? = ERA.getEntityBasicInfo(var72.entityId)
                     if (var85 == null) {
                        var85 = createTrackNoAndAlly(var72 as Entity)
                        addUpIdTr.put(var72.entityId, var85!!)
                        ERA.setEntityBasicInfo(var72.entityId, var85!!)
                     }

                     var79.add(var85)
                     if (var72 is EntityPlayer) {
                        break
                     }
                  }

                  val var10000: Entity = (var72 as Entity).ridingEntity
                  var72 = var10000
               }

               
               if (((var72 as? net.minecraft.entity.player.EntityPlayer)?.capabilities?.isFlying != true) && var72 !is EntityItem
                  && var72 !is EntityHanging
                  && !mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(var72 as Entity))) {
                  val var117: List<Any> = getEntityVisibleRadarSystems(var72 as Entity, radarSysteminfos)
                  if (!var117.isEmpty()) {
                     val var121: Int = (var72 as Entity).entityId
                     val info: String = getEntityNameForAssign(var72 as Entity)
                     val `element$iv$iv$iv` = mil.usn.asm.vector.Vec3D((var72 as Entity).posX, (var72 as Entity).posY, (var72 as Entity).posZ)
                     var `element$iv$iv`: SingleServerRadarEntityData? = ERA.getEntityDataFromEntity(var121, false)
                     var var30: Boolean = false
                     if (`element$iv$iv` == null) {
                        var it: EntityBasicInfo? = ERA.getEntityBasicInfo(var121)
                        if (it == null) {
                           val `item$iv`: Array<RadarSystemInfo> = radarSysteminfos
                           val itx: Int = radarSysteminfos.size
                           var `it$iv$iv`: Int = 0

                           var var152 = false
                           while (true) {
                              if (`it$iv$iv` >= itx) {
                                 var152 = false
                                 break
                              }

                              if ((`item$iv`[`it$iv$iv`] as RadarSystemInfo).iff?.isFriend(var72 as Entity) == true) {
                                 var152 = true
                                 break
                              }

                              `it$iv$iv`++
                           }

                           it = EntityBasicInfo(
                              mil.usn.asm.CommonVars.getTrackNo(getEntityNameForAssign(var72 as net.minecraft.entity.Entity)),
                              if (var152) Ally.Friend else Ally.Unknown,
                              null
                           )
                           var30 = true
                        }

                        `element$iv$iv` = SingleServerRadarEntityData(it, var79, (var72 as Entity), ERA, info)
                        ERA.addRadarEntity(`element$iv$iv`)
                        Logger.trace(StringBuilder().append("add entity #").append(`element$iv$iv`.trNo).append(" for ").append(var121).toString())
                     } else {
                        (`element$iv$iv` as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).updateRiders(var79, worldTime)
                        (`element$iv$iv` as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).update(`element$iv$iv$iv`, worldTime, sredUpdateConfig)
                        updateEntityList.add(`element$iv$iv`)
                     }

                     val var129: Iterable<Any> = var117
                     val var144: MutableCollection<Any> = LinkedHashSet<Any>()
                     val var134: Iterator<Any> = var129.iterator()

                     while (var134.hasNext()) {
                        val nxt = var134.next() as RadarSystemInfo
                        if (nxt.tileCD != null) {
                            (var144 as MutableCollection<Any>).add(mil.usn.asm.vector.Vec3D(nxt.tileCD!!.xCoord.toDouble(), nxt.tileCD!!.yCoord.toDouble(), nxt.tileCD!!.zCoord.toDouble()))
                        }
                     }

                     
                     (`element$iv$iv` as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).checkCanInComplex()
                  }
               }

               ERA.updateI += 1
               if (ERA.updateI
                  >= allActiveEntities.size) {
                  ERA.isUpdatedAllEntities = true
                  ERA.updateI = 0
                  break
               }
            }
         }

         val var94: MutableCollection<Any> = ArrayList()
         val var118: Array<RadarSystemInfo> = radarSysteminfos
         val var122: Int = radarSysteminfos.size

         repeat(var122) { var124 ->
            val var130: RadarSystemInfo = var118[var124] as RadarSystemInfo
            if ((var118[var124] as RadarSystemInfo).bmdExtraRadarInfo != null) {
               var94.add(var130.bmdExtraRadarInfo!!)
            }
         }

         val var67: Iterator<Any> = (var94 as List<Any>).iterator()

         while (var67.hasNext()) {
            val var61: BmdExtraRadarInfo = var67.next() as BmdExtraRadarInfo
            val var81: Iterator<Any> = var61.bmdTargetEntityIds.iterator()

            while (var81.hasNext()) {
               val var74: Int = (var81.next() as Number).toInt()
               val var153: SingleServerRadarEntityData? = ERA.getEntityDataFromEntity(var74, false)
               if (var153 != null) {
                  val var154: Entity = worldObj.getEntityByID(var74)
                  if (var154 != null) {
                     var var95: Entity = var154
                     if (var61.bmdRadar?.canSeeEntityAt(mil.usn.asm.vector.Vec3D(var154.posX, var154.posY, var154.posZ), var154) == true) {
                        val var101 = ArrayList<mil.usn.asm.toolStruct.EntityBasicInfo>()

                        while (var95.ridingEntity != null) {
                           if (!mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(var95.ridingEntity))) {
                              var var108: EntityBasicInfo? = ERA.getEntityBasicInfo(var95.entityId)
                              if (var108 == null) {
                                 var108 = createTrackNoAndAlly(var95)
                                 addUpIdTr.put(var95.entityId, var108)
                                 ERA.setEntityBasicInfo(var95.entityId, var108)
                              }

                              var101.add(var108)
                              if (var95 is EntityPlayer) {
                                 break
                              }
                           }

                           val var155: Entity = var95.ridingEntity
                           var95 = var155
                        }

                        val var109: Vec3D = mil.usn.asm.vector.Vec3D(var95.posX, var95.posY, var95.posZ)
                        (var153 as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).updateRiders(var101, worldTime)
                        var153.update(var109, worldTime, sredUpdateConfig)
                        updateEntityList.add(var153)
                     }
                  }
               }
            }
         }
      } finally {
         val var47 = arrayOf(
            ERA.onAddEntity { addedEntityList.add(it) },
            ERA.onRemoveEntity { delEntityList.add(it) },
            ERA.onModificationEntity { updateEntityList.add(it) }
         )
         var47.forEach { it.unsubscribe() }
      }

      if (worldObj.totalWorldTime % 10 == 0L) {
         val iterEntries = addUpIdTr.entries.iterator()
         while (iterEntries.hasNext()) {
            val var102 = iterEntries.next() as java.util.Map.Entry<Int, mil.usn.asm.toolStruct.EntityBasicInfo>
            ERA.setEntityBasicInfo(var102.key, var102.value)
         }

         val var63 = ERA.getUpdateMap()
         if (!addedEntityList.isEmpty()
            || !updateEntityList.isEmpty()
            || !delEntityList.isEmpty()
            || !var63.isEmpty()) {
            val var69: RadarDataUpdateMessage = RadarDataUpdateMessage(addedEntityList, updateEntityList, delEntityList, var63)
            val iterPlayers = ERA.shareRequestedEDP.iterator()

            while (iterEntries.hasNext()) {
               PacketHandlerASM.sendPacketEPM(var69, iterPlayers.next() as EntityPlayerMP)
            }

            val iterRec = ERA.recorders.iterator()

            while (iterEntries.hasNext()) {
               (iterRec.next() as mil.usn.asm.radarEntity.recording.RadarDataRecorder).onSendPacket(ERA, addedEntityList, updateEntityList, delEntityList, var63)
            }

            addUpIdTr.clear()
            addedEntityList.clear()
            updateEntityList.clear()
            delEntityList.clear()
         }
      }
   }

   public fun makeSREDUpdateConfigFromRadarSystemInfos(radarSysteminfos: Array<RadarSystemInfo>): SREDUpdateConfig {
      val anyEnabled = radarSysteminfos.any { it.tileCD?.getThisRadarEnabled() ?: false }
      return SREDUpdateConfig(anyEnabled)
   }

   public fun getEntityNameForAssign(entity: Entity): String {
      val name = entity.commandSenderName
      if (name.startsWith("entity.") && name.endsWith(".name")) {
         return net.minecraft.entity.EntityList.getEntityString(entity) ?: name
      }
      return name
   }

   private fun createTrackNoAndAlly(entity: Entity): mil.usn.asm.toolStruct.EntityBasicInfo {
      if (mil.usn.asm.ASMConfigCore.noneLookType.contains(this.getEntityNameForAssign(entity))) {
         return mil.usn.asm.toolStruct.EntityBasicInfo(-1, mil.usn.asm.radarEntity.Ally.Unknown, null)
      } else {
         mil.usn.asm.CommonVars.trNoMax += 1
         return mil.usn.asm.toolStruct.EntityBasicInfo(mil.usn.asm.CommonVars.trNoMax, mil.usn.asm.radarEntity.Ally.Unknown, null)
      }
   }

   private fun getEntityVisibleRadarSystems(entity: Entity, radarSysteminfos: Array<RadarSystemInfo>): List<RadarSystemInfo> {
      val var33 = mil.usn.asm.vector.Vec3D(entity.posX, entity.posY + entity.height / 2, entity.posZ)
      val enabledSystems = radarSysteminfos.filter { it.tileCD?.getThisRadarEnabled() ?: false }
      
      return enabledSystems.filter { info ->
          info.radarAntennas.any { antenna ->
              antenna.canSeeEntityAt(var33, entity)
          }
      }.sortedBy { info -> 
          // Sort by distance to tileCD
          val dx = info.tileCD!!.xCoord - entity.posX
          val dy = info.tileCD!!.yCoord - entity.posY
          val dz = info.tileCD!!.zCoord - entity.posZ
          dx * dx + dy * dy + dz * dz
      }
   }

   public fun autoWeaponRadarForOto(
      tileAW: mil.usn.asm.weapon.TileAutoWeapon,
      target: WeaponRadarEntityData?,
      BulletSPD: Double,
      maxTime: Int,
      pitchRange: AngleRange,
      yawRangeReal: AngleRange,
      fUP: Boolean,
      entities: Iterable<SingleServerRadarEntityData>
   ): mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair<WeaponRadarEntityData> {
      val var12 = this.autoWeaponRadarInternal(tileAW, target, BulletSPD, maxTime, pitchRange, yawRangeReal, fUP, entities.map { mil.usn.asm.toolStruct.WeaponRadarEntityData(it as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData) })
      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(
         var12.target as mil.usn.asm.toolStruct.WeaponRadarEntityData?,
         var12.l
      )
   }

   public fun autoWeaponRadar(
      tileAW: mil.usn.asm.weapon.TileAutoWeapon,
      target: WeaponEntity?,
      BulletSPD: Double,
      maxTime: Int,
      pitchRange: AngleRange,
      yawRange: AngleRange,
      fUP: Boolean,
      entities: Iterable<Entity>
   ): mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair<mil.usn.asm.toolStruct.WeaponRadarEntityData> {
      val var12 = this.autoWeaponRadarInternal(tileAW, target as? mil.usn.asm.toolStruct.WeaponEntityData, BulletSPD, maxTime, pitchRange, yawRange, fUP, entities.asSequence()
            .filterNot { it is EntityItem }
            .filterNot { it is EntityHanging }
            .filterNot { it is EntityBulletCIWS }
            .filterNot { it is EntityBullet127mm }
            .filterNot { it is EntitySeat }
            .filterNot { it is EntityPlayer && (it as EntityPlayer).capabilities.isFlying }
            .map { mil.usn.asm.toolStruct.WeaponEntityData(it) }
            .toList())
      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(
         var12.target as mil.usn.asm.toolStruct.WeaponRadarEntityData?,
         var12.l
      )
   }

   public fun <T : mil.usn.asm.toolStruct.WeaponEntityData> autoWeaponRadarInternal(
      tileAW: mil.usn.asm.weapon.TileAutoWeapon,
      target: T?,
      BulletSPD: Double,
      maxTime: Int,
      pitchRange: AngleRange,
      yawRangeReal: AngleRange,
      fUP: Boolean,
      entities: Iterable<T>
   ): mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair<T> {
      var tmpTarget: T? = target
      val world: World = tileAW.worldObj
      var maxRisk: Double = java.lang.Double.NEGATIVE_INFINITY
      var pitchAtCurrentTarget: Double = 0.0
      var yawAtCurrentTarget: Double = 0.0
      var currentTarget: T? = null
      var timeToCurrentTarget: Int = 0
      if (tileAW.getBulletStack() > 0) {
         if (!fUP && target != null) {
            var entity: Vec3 = Vec3.createVectorHelper(tileAW.xCoord + 0.5, tileAW.yCoord + tileAW.gunHeight, tileAW.zCoord + 0.5)
            var termY: Double = target!!.posY
               + target!!.height / 2
               var mop: MovingObjectPosition = world.rayTraceBlocks(entity, Vec3.createVectorHelper(target!!.posX, termY, target!!.posZ))
            if (mop != null) {
               entity = Vec3.createVectorHelper(tileAW.xCoord + 0.5, tileAW.yCoord + tileAW.gunHeight, tileAW.zCoord + 0.5)
               termY = target!!.posY
                  + target!!.height * 5 / 6
                  mop = world.rayTraceBlocks(entity, Vec3.createVectorHelper(target!!.posX, termY, target!!.posZ))
            }

            if (mop != null) {
               tmpTarget = null
            } else {
               val risk: Double = target!!.posZ
               var termX: Double = target!!.posX
                  - (tileAW.xCoord + 0.5)
                  var termZ: Double = termY
                  - (tileAW.yCoord + tileAW.gunHeight)
                  var tX: Double = risk - (tileAW.zCoord + 0.5)
               var tY: Double = termX * termX + termZ * termZ + (risk - (tileAW.zCoord + 0.5)) * (risk - (tileAW.zCoord + 0.5))
               var tZ: Boolean = false
               var time: Int = 0

               for (squareOfLong in maxTime..time) {
                  if (tY <= BulletSPD * time * (BulletSPD * time)) {
                     val pitchTmp: Double = Math.toDegrees(Math.atan2(termZ, Math.sqrt(termX * termX + tX * tX)))
                     val yaw: Double = Math.toDegrees(Math.atan2(tX, termX))
                     if (pitchRange.contains(pitchTmp)
                        && yawRangeReal.contains(yaw)) {
                        maxRisk = 0.0
                        pitchAtCurrentTarget = pitchTmp
                        yawAtCurrentTarget = yaw
                        currentTarget = tmpTarget
                        timeToCurrentTarget = time + 1
                        tZ = true
                        break
                     }
                  }

                  termX += tmpTarget!!.posX
                     - tmpTarget!!.prevPosX
                     termZ += tmpTarget!!.posY
                     - tmpTarget!!.prevPosY
                     tX += tmpTarget!!.posZ
                     - tmpTarget!!.prevPosZ
                     tY = termX * termX + termZ * termZ + tX * tX
               }

               if (!tZ) {
                  tmpTarget = null
               }
            }
         }

         if (fUP || tmpTarget == null) {
            tmpTarget = null
            val var51: Iterator<Any> = entities.iterator()

            label151@ while (var51.hasNext()) {
               val var50 = var51.next() as T
               if (var50.entity.canAttackWithItem()
                  && !mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(var50.entity))) {
                  var from: Vec3 = Vec3.createVectorHelper(tileAW.xCoord + 0.5, tileAW.yCoord
                        + tileAW.gunHeight, tileAW.zCoord + 0.5)
                  var var54: Double = var50.posY
                     + var50.height / 2
                     var mopx: MovingObjectPosition = world.rayTraceBlocks(from, Vec3.createVectorHelper(var50.posX, var54, var50.posZ))
                  if (mopx != null) {
                     from = Vec3.createVectorHelper(tileAW.xCoord + 0.5, tileAW.yCoord
                           + tileAW.gunHeight, tileAW.zCoord + 0.5)
                     var54 = var50.posY
                        + var50.height * 5 / 6
                        mopx = world.rayTraceBlocks(from, Vec3.createVectorHelper(var50.posX, var54, var50.posZ))
                  }

                  if (mopx == null) {
                     val var57: Double = this.calculateRisk(
                        var50.lastTickPosX,
                        var50.lastTickPosY,
                        var50.lastTickPosZ,
                        var50.posX,
                        var50.posY,
                        var50.posZ,
                        tileAW.xCoord.toDouble(),
                        tileAW.yCoord.toDouble(),
                        tileAW.zCoord.toDouble(),
                        tileAW.angYaw,
                        tileAW.angPitch
                     )
                     if (var57 > maxRisk) {
                        val var59: Double = var50.posZ
                        var var60: Double = var50.posX
                           - (tileAW.xCoord + 0.5)
                           var var61: Double = var54
                           - (
                              tileAW.yCoord
                                 + tileAW.gunHeight
                           )
                           var var62: Double = var59 - (tileAW.zCoord + 0.5)
                        var var63: Double = var60 * var60 + var61 * var61 + (var59 - (tileAW.zCoord + 0.5)) * (var59 - (tileAW.zCoord + 0.5))
                        var timex: Int = 0

                        for (var64 in maxTime..timex) {
                           if (var63 <= BulletSPD * timex * BulletSPD * timex) {
                              val pitch: Double = Math.toDegrees(Math.atan2(var61, Math.sqrt(var60 * var60 + var62 * var62)))
                              val yawx: Double = Math.toDegrees(Math.atan2(var62, var60))
                              if (pitchRange.contains(pitch)
                                 && yawRangeReal.contains(yawx)) {
                                 tmpTarget = var50
                                 maxRisk = var57
                                 pitchAtCurrentTarget = pitch
                                 yawAtCurrentTarget = yawx
                                 currentTarget = var50 as T as T as T as T
                                 timeToCurrentTarget = timex + 1
                                 continue@label151
                              }
                           }

                           var60 += var50.posX
                              - var50.prevPosX
                              var61 += var50.posY
                              - var50.prevPosY
                              var62 += var50.posZ
                              - var50.prevPosZ
                              var63 = var60 * var60 + var61 * var61 + var62 * var62
                        }
                     }
                  }
               }
            }
         }
      } else {
         tmpTarget = null
         currentTarget = null
      }

      if (tmpTarget == null) {
         if (tileAW.nullTime > 20) {
            if (!tileAW.setTYP(Tool.INSTANCE.getAngFromMeta_Math(tileAW.getBlockMetadata()), 0.0)) {
               tileAW.setRotateONOFFSer(true)
            }
         } else {
            tileAW.nullTileUP
         }
      } else {
         tileAW.nullTime = (0)
         if (!tileAW.setTYP(yawAtCurrentTarget, pitchAtCurrentTarget)
            )
          {
            tileAW.setRotateONOFFSer(true)
         }
      }

      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(currentTarget as T?, timeToCurrentTarget.toLong())
   }

   private fun calculateRisk(
      preX: Double,
      preY: Double,
      preZ: Double,
      nowX: Double,
      nowY: Double,
      nowZ: Double,
      X: Double,
      Y: Double,
      Z: Double,
      angYaw: Double,
      angPitch: Double
   ): Double {
      val lpLong: Double = Math.sqrt((preX - X) * (preX - X) + (preY - Y) * (preY - Y) + (preZ - Z) * (preZ - Z))
      val lnX: Double = nowX - X
      val lnY: Double = nowY - Y
      val lnZ: Double = nowZ - Z
      val lnLong: Double = Math.sqrt(lnX * lnX + lnY * lnY + (nowZ - Z) * (nowZ - Z))
      val emptyZone: Double = lpLong - lnLong
      val f: Double = Math.sqrt(lnX * lnX + lnZ * lnZ)
      val tangYaw: Double = Math.toDegrees(Math.atan2(lnZ, lnX))
      val tangPitch: Double = Math.toDegrees(Math.atan2(lnY, f))
      return -lnLong + emptyZone * 100 - Math.sqrt((tangYaw - angYaw) * (tangYaw - angYaw) + (tangPitch - angPitch) * (tangPitch - angPitch)) * 0.1 + 100
}
}
