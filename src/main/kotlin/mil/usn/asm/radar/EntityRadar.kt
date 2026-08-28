package mil.usn.asm.radar

import mil.usn.asm.Logger
import mil.usn.asm.ModAegisSystem
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.datalink.BmdExtraRadarInfo
import mil.usn.asm.datalink.RadarSystemInfo
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.radar.RadarDataUpdateMessage
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.radarEntity.server.*
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.toolStruct.Tool
import mil.usn.asm.toolStruct.WeaponEntity
import mil.usn.asm.toolStruct.WeaponRadarEntityData
import mil.usn.asm.toolStruct.math.AngleRange
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import mil.usn.asm.weapon.otoM127mm.bullet127.EntityBullet127mm
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityHanging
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
      val addUpIdTr: HashMap<Int, EntityBasicInfo> = ModAegisSystem.proxy.getDataAddUPIDTr()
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
            val iterComplex = ERA.listRMED.iterator()

            while (iterComplex.hasNext()) {
               (iterComplex.next() as mil.usn.asm.radarEntity.server.ComplexServerRadarEntityData).checkIsSpited(ERA)
            }

            val iterComplex2: Iterator<Any> = ERA.listRMED.iterator()

            while (iterComplex2.hasNext()) {
               val complexData: ComplexServerRadarEntityData = iterComplex2.next() as ComplexServerRadarEntityData
               if (complexData.isValidComplex) {
                  complexData.update(mil.usn.asm.vector.Vec3D(0.0, 0.0, 0.0), worldTime, sredUpdateConfig)
               }
            }

            updateEntityList.addAll(ERA.listRMED)
            val iterServerData: Iterator<Any> = asmEntityList.iterator()

            while (iterServerData.hasNext()) {
               val serverData: ServerRadarEntityData = iterServerData.next() as ServerRadarEntityData
               val oldStatus: RadarEntityStatus = serverData.status
               if (serverData.trNo == -1
                  || serverData.upLost(worldObj.totalWorldTime)
                     >= mil.usn.asm.ASMConfigCore.rsLost) {
                  ERA.lostRadarEntityByTrack(serverData.trNo)
               } else if (oldStatus
                  != serverData.status) {
                  updateEntityList.add(serverData)
               }
            }
         }

         if (!ERA.isUpdatedAllEntities) {
            var unusedInt: Int = 0

            for (i in 0 until mil.usn.asm.ASMConfigCore.rsUpdateCount) {
               if (ERA.updateI
                  >= allActiveEntities.size) {
                  ERA.isUpdatedAllEntities = true
                  ERA.updateI = 0
                  break
               }

               var activeEntity: Any = allActiveEntities.get(ERA.updateI) as Entity
               val riders = ArrayList<mil.usn.asm.toolStruct.EntityBasicInfo>()

               while ((activeEntity as Entity).ridingEntity != null) {
                  if (!mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString((activeEntity as Entity).ridingEntity))) {
                     var basicInfo: mil.usn.asm.toolStruct.EntityBasicInfo? = ERA.getEntityBasicInfo(activeEntity.entityId)
                     if (basicInfo == null) {
                        basicInfo = createTrackNoAndAlly(activeEntity as Entity)
                        addUpIdTr.put(activeEntity.entityId, basicInfo!!)
                        ERA.setEntityBasicInfo(activeEntity.entityId, basicInfo!!)
                     }

                     riders.add(basicInfo)
                     if (activeEntity is EntityPlayer) {
                        break
                     }
                  }

                  val tempEntity: Entity = (activeEntity as Entity).ridingEntity
                  activeEntity = tempEntity
               }

               
               if (((activeEntity as? net.minecraft.entity.player.EntityPlayer)?.capabilities?.isFlying != true) && activeEntity !is EntityItem
                  && activeEntity !is EntityHanging
                  && !mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(activeEntity as Entity))) {
                  val visibleSystems: List<Any> = getEntityVisibleRadarSystems(activeEntity as Entity, radarSysteminfos)
                  if (!visibleSystems.isEmpty()) {
                     val entityId: Int = (activeEntity as Entity).entityId
                     val info: String = getEntityNameForAssign(activeEntity as Entity)
                     val `entityPosVec` = mil.usn.asm.vector.Vec3D((activeEntity as Entity).posX, (activeEntity as Entity).posY, (activeEntity as Entity).posZ)
                     var `radarData`: SingleServerRadarEntityData? = ERA.getEntityDataFromEntity(entityId, false)
                     var isNew: Boolean = false
                     if (`radarData` == null) {
                        var it: EntityBasicInfo? = ERA.getEntityBasicInfo(entityId)
                        if (it == null) {
                           val `systems`: Array<RadarSystemInfo> = radarSysteminfos
                           val sysCount: Int = radarSysteminfos.size
                           var `sysIndex`: Int = 0

                           var isFriend = false
                           while (true) {
                              if (`sysIndex` >= sysCount) {
                                 isFriend = false
                                 break
                              }

                              if ((`systems`[`sysIndex`] as RadarSystemInfo).iff?.isFriend(activeEntity as Entity) == true) {
                                 isFriend = true
                                 break
                              }

                              `sysIndex`++
                           }

                           it = EntityBasicInfo(
                              mil.usn.asm.CommonVars.getTrackNo(getEntityNameForAssign(activeEntity as net.minecraft.entity.Entity)),
                              if (isFriend) Ally.Friend else Ally.Unknown,
                              null
                           )
                           isNew = true
                        }

                        `radarData` = SingleServerRadarEntityData(it, riders, (activeEntity as Entity), ERA, info)
                        ERA.addRadarEntity(`radarData`)
                        Logger.trace(StringBuilder().append("add entity #").append(`radarData`.trNo).append(" for ").append(entityId).toString())
                     } else {
                        (`radarData` as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).updateRiders(riders, worldTime)
                        (`radarData` as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).update(`entityPosVec`, worldTime, sredUpdateConfig)
                        updateEntityList.add(`radarData`)
                     }

                     val systemsIterable: Iterable<Any> = visibleSystems
                     val cdPositions: MutableCollection<Any> = LinkedHashSet<Any>()
                     val iterSys: Iterator<Any> = systemsIterable.iterator()

                     while (iterSys.hasNext()) {
                        val nxt = iterSys.next() as RadarSystemInfo
                        if (nxt.tileCD != null) {
                            (cdPositions as MutableCollection<Any>).add(mil.usn.asm.vector.Vec3D(nxt.tileCD!!.xCoord.toDouble(), nxt.tileCD!!.yCoord.toDouble(), nxt.tileCD!!.zCoord.toDouble()))
                        }
                     }

                     
                     (`radarData` as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).checkCanInComplex()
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

         val bmdList: MutableCollection<Any> = ArrayList()
         val sysArray: Array<RadarSystemInfo> = radarSysteminfos
         val sysLen: Int = radarSysteminfos.size

         repeat(sysLen) { sysIdx ->
            val sys: RadarSystemInfo = sysArray[sysIdx] as RadarSystemInfo
            if ((sysArray[sysIdx] as RadarSystemInfo).bmdExtraRadarInfo != null) {
               bmdList.add(sys.bmdExtraRadarInfo!!)
            }
         }

         val iterBmd: Iterator<Any> = (bmdList as List<Any>).iterator()

         while (iterBmd.hasNext()) {
            val bmd: BmdExtraRadarInfo = iterBmd.next() as BmdExtraRadarInfo
            val iterTargetId: Iterator<Any> = bmd.bmdTargetEntityIds.iterator()

            while (iterTargetId.hasNext()) {
               val targetId: Int = (iterTargetId.next() as Number).toInt()
               val bmdRadarData: SingleServerRadarEntityData? = ERA.getEntityDataFromEntity(targetId, false)
               if (bmdRadarData != null) {
                  val bmdEntity: Entity = worldObj.getEntityByID(targetId)
                  if (bmdEntity != null) {
                     var currentBmdEntity: Entity = bmdEntity
                     if (bmd.bmdRadar?.canSeeEntityAt(mil.usn.asm.vector.Vec3D(bmdEntity.posX, bmdEntity.posY, bmdEntity.posZ), bmdEntity) == true) {
                        val bmdRiders = ArrayList<mil.usn.asm.toolStruct.EntityBasicInfo>()

                        while (currentBmdEntity.ridingEntity != null) {
                           if (!mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(currentBmdEntity.ridingEntity))) {
                              var bmdBasicInfo: EntityBasicInfo? = ERA.getEntityBasicInfo(currentBmdEntity.entityId)
                              if (bmdBasicInfo == null) {
                                 bmdBasicInfo = createTrackNoAndAlly(currentBmdEntity)
                                 addUpIdTr.put(currentBmdEntity.entityId, bmdBasicInfo)
                                 ERA.setEntityBasicInfo(currentBmdEntity.entityId, bmdBasicInfo)
                              }

                              bmdRiders.add(bmdBasicInfo)
                              if (currentBmdEntity is EntityPlayer) {
                                 break
                              }
                           }

                           val riding: Entity = currentBmdEntity.ridingEntity
                           currentBmdEntity = riding
                        }

                        val bmdEntityPosVec: Vec3D = mil.usn.asm.vector.Vec3D(currentBmdEntity.posX, currentBmdEntity.posY, currentBmdEntity.posZ)
                        (bmdRadarData as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).updateRiders(bmdRiders, worldTime)
                        bmdRadarData.update(bmdEntityPosVec, worldTime, sredUpdateConfig)
                        updateEntityList.add(bmdRadarData)
                     }
                  }
               }
            }
         }
      } finally {
         val subscriptions = arrayOf(
            ERA.onAddEntity { addedEntityList.add(it) },
            ERA.onRemoveEntity { delEntityList.add(it) },
            ERA.onModificationEntity { updateEntityList.add(it) }
         )
         subscriptions.forEach { it.unsubscribe() }
      }

      if (worldObj.totalWorldTime % 10 == 0L) {
         val iterEntries = addUpIdTr.entries.iterator()
         while (iterEntries.hasNext()) {
            val entry = iterEntries.next() as java.util.Map.Entry<Int, mil.usn.asm.toolStruct.EntityBasicInfo>
            ERA.setEntityBasicInfo(entry.key, entry.value)
         }

         val updateMap = ERA.getUpdateMap()
         if (!addedEntityList.isEmpty()
            || !updateEntityList.isEmpty()
            || !delEntityList.isEmpty()
            || !updateMap.isEmpty()) {
            val updateMsg: RadarDataUpdateMessage = RadarDataUpdateMessage(addedEntityList, updateEntityList, delEntityList, updateMap)
            val iterPlayers = ERA.shareRequestedEDP.iterator()

            while (iterEntries.hasNext()) {
               PacketHandlerASM.sendPacketEPM(updateMsg, iterPlayers.next() as EntityPlayerMP)
            }

            val iterRec = ERA.recorders.iterator()

            while (iterEntries.hasNext()) {
               (iterRec.next() as mil.usn.asm.radarEntity.recording.RadarDataRecorder).onSendPacket(ERA, addedEntityList, updateEntityList, delEntityList, updateMap)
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
      val targetCenter = mil.usn.asm.vector.Vec3D(entity.posX, entity.posY + entity.height / 2, entity.posZ)
      val enabledSystems = radarSysteminfos.filter { it.tileCD?.getThisRadarEnabled() ?: false }
      
      return enabledSystems.filter { info ->
          info.radarAntennas.any { antenna ->
              antenna.canSeeEntityAt(targetCenter, entity)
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
      val targetVec = this.autoWeaponRadarInternal(tileAW, target, BulletSPD, maxTime, pitchRange, yawRangeReal, fUP, entities.map { mil.usn.asm.toolStruct.WeaponRadarEntityData(it as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData) })
      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(
         targetVec.target as mil.usn.asm.toolStruct.WeaponRadarEntityData?,
         targetVec.l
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
      val targetVec = this.autoWeaponRadarInternal(tileAW, target as? mil.usn.asm.toolStruct.WeaponEntityData, BulletSPD, maxTime, pitchRange, yawRange, fUP, entities.asSequence()
            .filterNot { it is EntityItem }
            .filterNot { it is EntityHanging }
            .filterNot { it is EntityBulletCIWS }
            .filterNot { it is EntityBullet127mm }
            .filterNot { it is EntitySeat }
            .filterNot { it is EntityPlayer && (it as EntityPlayer).capabilities.isFlying }
            .map { mil.usn.asm.toolStruct.WeaponEntityData(it) }
            .toList())
      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(
         targetVec.target as mil.usn.asm.toolStruct.WeaponRadarEntityData?,
         targetVec.l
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
            val iterWeaponEntity: Iterator<Any> = entities.iterator()

            label151@ while (iterWeaponEntity.hasNext()) {
               val weaponEntity = iterWeaponEntity.next() as T
               if (weaponEntity.entity.canAttackWithItem()
                  && !mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(weaponEntity.entity))) {
                  var from: Vec3 = Vec3.createVectorHelper(tileAW.xCoord + 0.5, tileAW.yCoord
                        + tileAW.gunHeight, tileAW.zCoord + 0.5)
                  var entityCenterY: Double = weaponEntity.posY
                     + weaponEntity.height / 2
                     var mopx: MovingObjectPosition = world.rayTraceBlocks(from, Vec3.createVectorHelper(weaponEntity.posX, entityCenterY, weaponEntity.posZ))
                  if (mopx != null) {
                     from = Vec3.createVectorHelper(tileAW.xCoord + 0.5, tileAW.yCoord
                           + tileAW.gunHeight, tileAW.zCoord + 0.5)
                     entityCenterY = weaponEntity.posY
                        + weaponEntity.height * 5 / 6
                        mopx = world.rayTraceBlocks(from, Vec3.createVectorHelper(weaponEntity.posX, entityCenterY, weaponEntity.posZ))
                  }

                  if (mopx == null) {
                     val risk: Double = this.calculateRisk(
                        weaponEntity.lastTickPosX,
                        weaponEntity.lastTickPosY,
                        weaponEntity.lastTickPosZ,
                        weaponEntity.posX,
                        weaponEntity.posY,
                        weaponEntity.posZ,
                        tileAW.xCoord.toDouble(),
                        tileAW.yCoord.toDouble(),
                        tileAW.zCoord.toDouble(),
                        tileAW.angYaw,
                        tileAW.angPitch
                     )
                     if (risk > maxRisk) {
                        val targetZ: Double = weaponEntity.posZ
                        var dx: Double = weaponEntity.posX
                           - (tileAW.xCoord + 0.5)
                           var dy: Double = entityCenterY
                           - (
                              tileAW.yCoord
                                 + tileAW.gunHeight
                           )
                           var dz: Double = targetZ - (tileAW.zCoord + 0.5)
                        var distSqCalculated: Double = dx * dx + dy * dy + (targetZ - (tileAW.zCoord + 0.5)) * (targetZ - (tileAW.zCoord + 0.5))
                        var timex: Int = 0

                        for (distSq in maxTime..timex) {
                           if (distSqCalculated <= BulletSPD * timex * BulletSPD * timex) {
                              val pitch: Double = Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)))
                              val yawx: Double = Math.toDegrees(Math.atan2(dz, dx))
                              if (pitchRange.contains(pitch)
                                 && yawRangeReal.contains(yawx)) {
                                 tmpTarget = weaponEntity
                                 maxRisk = risk
                                 pitchAtCurrentTarget = pitch
                                 yawAtCurrentTarget = yawx
                                 currentTarget = weaponEntity as T
                                 timeToCurrentTarget = timex + 1
                                 continue@label151
                              }
                           }

                           dx += weaponEntity.posX
                              - weaponEntity.prevPosX
                              dy += weaponEntity.posY
                              - weaponEntity.prevPosY
                              dz += weaponEntity.posZ
                              - weaponEntity.prevPosZ
                              distSqCalculated = dx * dx + dy * dy + dz * dz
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
