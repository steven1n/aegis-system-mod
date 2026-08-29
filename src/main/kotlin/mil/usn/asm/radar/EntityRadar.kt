package mil.usn.asm.radar

import mil.usn.asm.Logger
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.block.seat.EntitySeat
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
import net.minecraft.util.Vec3
import net.minecraft.world.World

public object EntityRadar {
   private const val ThresholdDistSum: Int = 10000
   private const val ThresholdNumOfUnits: Int = 5
   public const val SendPacketInterval: Int = 10


   public fun updateRadar(ERA: ServerEntityRadarAccess, radarSysteminfos: Array<RadarSystemInfo>, worldTime: Long, worldObj: World) {
      val asmEntityList: List<ServerRadarEntityData> = ERA.entityList.toList()
      val addedEntityList = ERA.addedEntityList
      val updateEntityList = ERA.updateEntityList
      val delEntityList = ERA.delEntityList
      val addUpIdTr: HashMap<Int, EntityBasicInfo> = AegisSystemMod.proxy.dataAddUPIDTr
      val allActiveEntities = worldObj.loadedEntityList.filterIsInstance<Entity>()
      val sredUpdateConfig: SREDUpdateConfig = this.makeSREDUpdateConfigFromRadarSystemInfos(radarSysteminfos)

      val subscriptions = arrayOf(
         ERA.onAddEntity { addedEntityList.add(it) },
         ERA.onRemoveEntity { delEntityList.add(it) },
         ERA.onModificationEntity { updateEntityList.add(it) }
      )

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
               iterComplex.next().checkIsSpited(ERA::createComplex)
            }

            val iterComplex2 = ERA.listRMED.iterator()

            while (iterComplex2.hasNext()) {
               val complexData = iterComplex2.next()
               if (complexData.isValidComplex) {
                  complexData.update(worldTime, sredUpdateConfig)
               }
            }

            updateEntityList.addAll(ERA.listRMED)
            val iterServerData = asmEntityList.iterator()

            while (iterServerData.hasNext()) {
               val serverData = iterServerData.next()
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
            for (i in 0 until mil.usn.asm.ASMConfigCore.rsUpdateCount) {
               if (ERA.updateI
                  >= allActiveEntities.size) {
                  ERA.isUpdatedAllEntities = true
                  ERA.updateI = 0
                  break
               }

               var activeEntity: Entity = allActiveEntities[ERA.updateI]
               val riders = ArrayList<mil.usn.asm.toolStruct.EntityBasicInfo>()

               while (activeEntity.ridingEntity != null) {
                  if (!mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(activeEntity.ridingEntity))) {
                     var basicInfo: mil.usn.asm.toolStruct.EntityBasicInfo? = ERA.getEntityBasicInfo(activeEntity.entityId)
                     if (basicInfo == null) {
                        basicInfo = createTrackNoAndAlly(activeEntity)
                        addUpIdTr[activeEntity.entityId] = basicInfo
                        ERA.setEntityBasicInfo(activeEntity.entityId, basicInfo)
                     }

                     riders.add(basicInfo)
                     if (activeEntity is EntityPlayer) {
                        break
                     }
                  }

                  val tempEntity: Entity = activeEntity.ridingEntity
                  activeEntity = tempEntity
               }

               
               if (((activeEntity as? net.minecraft.entity.player.EntityPlayer)?.capabilities?.isFlying != true) && activeEntity !is EntityItem
                  && activeEntity !is EntityHanging
                  && !mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(activeEntity))) {
                  val visibleSystems = getEntityVisibleRadarSystems(activeEntity, radarSysteminfos)
                  if (!visibleSystems.isEmpty()) {
                     val entityId = activeEntity.entityId
                     val info = getEntityNameForAssign(activeEntity)
                     val entityPos = Vec3D(activeEntity.posX, activeEntity.posY, activeEntity.posZ)
                     var radarData = ERA.getEntityDataFromEntity(entityId, false)
                     var firstUpdate = false
                     if (radarData == null) {
                        var it: EntityBasicInfo? = ERA.getEntityBasicInfo(entityId)
                        if (it == null) {
                           val isFriend = radarSysteminfos.any { system ->
                              system.iff?.isFriend(activeEntity) == true
                           }

                           it = EntityBasicInfo(
                              mil.usn.asm.CommonVars.getTrackNo(getEntityNameForAssign(activeEntity)),
                              if (isFriend) Ally.Friend else Ally.Unknown,
                              null
                           )
                           firstUpdate = true
                        }

                        radarData = SingleServerRadarEntityData(it, riders, activeEntity, ERA, info)
                        ERA.addRadarEntity(radarData)
                        Logger.trace("add entity #${radarData.trNo} for $entityId")
                     } else {
                        radarData.updateRiders(riders, worldTime)
                        radarData.update(entityPos, worldTime, sredUpdateConfig)
                        updateEntityList.add(radarData)
                     }

                     radarData.visibleSystems = visibleSystems.mapNotNull { it.tileCD?.pos }.toSet()
                     radarData.checkCanInComplex(ERA, firstUpdate, ERA::createComplex)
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

         val bmdList = radarSysteminfos.mapNotNull { it.bmdExtraRadarInfo }
         for (bmd in bmdList) {
            for (targetId in bmd.bmdTargetEntityIds) {
               val bmdRadarData: SingleServerRadarEntityData? = ERA.getEntityDataFromEntity(targetId, false)
               if (bmdRadarData != null) {
                  val bmdEntity: Entity? = worldObj.getEntityByID(targetId)
                  if (bmdEntity != null) {
                     var currentBmdEntity: Entity = bmdEntity
                     if (bmd.bmdRadar?.canSeeEntityAt(mil.usn.asm.vector.Vec3D(bmdEntity.posX, bmdEntity.posY, bmdEntity.posZ), bmdEntity) == true) {
                        val bmdRiders = ArrayList<mil.usn.asm.toolStruct.EntityBasicInfo>()

                        while (currentBmdEntity.ridingEntity != null) {
                           if (!mil.usn.asm.ASMConfigCore.noneLookType.contains(net.minecraft.entity.EntityList.getEntityString(currentBmdEntity.ridingEntity))) {
                              var bmdBasicInfo: EntityBasicInfo? = ERA.getEntityBasicInfo(currentBmdEntity.entityId)
                              if (bmdBasicInfo == null) {
                                 bmdBasicInfo = createTrackNoAndAlly(currentBmdEntity)
                                 addUpIdTr[currentBmdEntity.entityId] = bmdBasicInfo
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
                        bmdRadarData.updateRiders(bmdRiders, worldTime)
                        bmdRadarData.update(bmdEntityPosVec, worldTime, sredUpdateConfig)
                        updateEntityList.add(bmdRadarData)
                     }
                  }
               }
            }
         }
      } finally {
         subscriptions.forEach { it.unsubscribe() }
      }

      if (worldObj.totalWorldTime % 10 == 0L) {
         addUpIdTr.forEach(ERA::setEntityBasicInfo)

         val updateMap = ERA.getUpdateMap()
         if (!addedEntityList.isEmpty()
            || !updateEntityList.isEmpty()
            || !delEntityList.isEmpty()
            || !updateMap.isEmpty()) {
            val updateMsg: RadarDataUpdateMessage = RadarDataUpdateMessage(addedEntityList, updateEntityList, delEntityList, updateMap)
            dispatchRadarUpdate(
               ERA.shareRequestedEDP,
               ERA.recorders,
               sendPlayer = { PacketHandlerASM.sendPacketEPM(updateMsg, it) },
               record = { it.onSendPacket(ERA, addedEntityList, updateEntityList, delEntityList, updateMap) },
            )

            addUpIdTr.clear()
            addedEntityList.clear()
            updateEntityList.clear()
            delEntityList.clear()
         }
      }
   }

   internal fun <Player, Recorder> dispatchRadarUpdate(
      players: Iterable<Player>,
      recorders: Iterable<Recorder>,
      sendPlayer: (Player) -> Unit,
      record: (Recorder) -> Unit,
   ) {
      players.forEach(sendPlayer)
      recorders.forEach(record)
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
      val enabledSystems = radarSysteminfos.filter { it.tileCD?.getThisRadarEnabled() == true }
      if (enabledSystems.isEmpty()) return emptyList()

      val tileCDs = enabledSystems.mapNotNull { it.tileCD }
      val distributedSystem = tileCDs.size >= ThresholdNumOfUnits &&
         (tileCDs.maxOf { it.xCoord } - tileCDs.minOf { it.xCoord }) +
         (tileCDs.maxOf { it.zCoord } - tileCDs.minOf { it.zCoord }) >= ThresholdDistSum
      val systemsInSearchOrder = if (distributedSystem) {
         enabledSystems.sortedBy { info ->
            val tile = requireNotNull(info.tileCD)
            val dx = tile.xCoord - entity.posX
            val dy = tile.yCoord - entity.posY
            val dz = tile.zCoord - entity.posZ
            dx * dx + dy * dy + dz * dz
         }
      } else {
         enabledSystems
      }

      return systemsInSearchOrder.filter { info ->
          info.radarAntennas.any { antenna ->
              antenna.canSeeEntityAt(targetCenter, entity)
          }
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
      val targetVec = this.autoWeaponRadarInternal(tileAW, target, BulletSPD, maxTime, pitchRange, yawRangeReal, fUP, entities.map(::WeaponRadarEntityData))
      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(
         targetVec.target ,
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
   ): mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair<WeaponEntity> {
      val targetVec = this.autoWeaponRadarInternal(tileAW, target, BulletSPD, maxTime, pitchRange, yawRange, fUP, entities.asSequence()
            .filterNot { it is EntityItem }
            .filterNot { it is EntityHanging }
            .filterNot { it is EntityBulletCIWS }
            .filterNot { it is EntityBullet127mm }
            .filterNot { it is EntitySeat }
            .filterNot { it is EntityPlayer && it.capabilities.isFlying }
            .map { WeaponEntity(it) }
            .toList())
      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(
         targetVec.target,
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
      var pitchAtCurrentTarget: Double = 0.0
      var yawAtCurrentTarget: Double = 0.0
      var currentTarget: T? = null
      var timeToCurrentTarget: Int = 0
      if (tileAW.getBulletStack() > 0) {
         if (!fUP && target != null) {
            val origin = Vec3.createVectorHelper(tileAW.xCoord + 0.5, tileAW.yCoord + tileAW.gunHeight, tileAW.zCoord + 0.5)
            val targetY = selectClearTargetHeight(
               target.posY + target.height / 2,
               target.posY + target.height * 5 / 6,
            ) { y ->
               world.rayTraceBlocks(origin, Vec3.createVectorHelper(target.posX, y, target.posZ)) != null
            }

            if (targetY == null) {
               tmpTarget = null
            } else {
               val termX = target.posX - (tileAW.xCoord + 0.5)
               val termY = targetY - (tileAW.yCoord + tileAW.gunHeight)
               val termZ = target.posZ - (tileAW.zCoord + 0.5)
               val intercept = findIntercept(
                  termX, termY, termZ,
                  target.posX - target.prevPosX,
                  target.posY - target.prevPosY,
                  target.posZ - target.prevPosZ,
                  BulletSPD, maxTime, pitchRange, yawRangeReal,
               )
               if (intercept == null) {
                  tmpTarget = null
               } else {
                  pitchAtCurrentTarget = intercept.pitch
                  yawAtCurrentTarget = intercept.yaw
                  currentTarget = tmpTarget
                  timeToCurrentTarget = intercept.timeToTarget
               }
            }
         }

         if (fUP || tmpTarget == null) {
            tmpTarget = null
            val selected = selectHighestRisk(entities) { weaponEntity ->
               if (!weaponEntity.canAttackWithItem()
                  || mil.usn.asm.ASMConfigCore.noneLookType.contains(weaponEntity.entityString)) {
                  return@selectHighestRisk null
               }
               val origin = Vec3.createVectorHelper(
                  tileAW.xCoord + 0.5,
                  tileAW.yCoord + tileAW.gunHeight,
                  tileAW.zCoord + 0.5,
               )
               val targetY = selectClearTargetHeight(
                  weaponEntity.posY + weaponEntity.height / 2,
                  weaponEntity.posY + weaponEntity.height * 5 / 6,
               ) { y ->
                  world.rayTraceBlocks(origin, Vec3.createVectorHelper(weaponEntity.posX, y, weaponEntity.posZ)) != null
               } ?: return@selectHighestRisk null

               val risk = calculateRisk(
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
                  tileAW.angPitch,
               )
               val intercept = findIntercept(
                  weaponEntity.posX - (tileAW.xCoord + 0.5),
                  targetY - (tileAW.yCoord + tileAW.gunHeight),
                  weaponEntity.posZ - (tileAW.zCoord + 0.5),
                  weaponEntity.posX - weaponEntity.prevPosX,
                  weaponEntity.posY - weaponEntity.prevPosY,
                  weaponEntity.posZ - weaponEntity.prevPosZ,
                  BulletSPD, maxTime, pitchRange, yawRangeReal,
               ) ?: return@selectHighestRisk null
               TargetCandidate(weaponEntity, risk, intercept)
            }
            if (selected != null) {
               tmpTarget = selected.target
               pitchAtCurrentTarget = selected.intercept.pitch
               yawAtCurrentTarget = selected.intercept.yaw
               currentTarget = selected.target
               timeToCurrentTarget = selected.intercept.timeToTarget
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
            tileAW.nullTileUP()
         }
      } else {
         tileAW.nullTime = (0)
         if (!tileAW.setTYP(yawAtCurrentTarget, pitchAtCurrentTarget)
            )
          {
            tileAW.setRotateONOFFSer(true)
         }
      }

      return mil.usn.asm.weapon.TileAutoWeapon.TargetLongPair(currentTarget, timeToCurrentTarget)
   }

   internal data class InterceptSolution(val timeToTarget: Int, val pitch: Double, val yaw: Double)

   internal data class TargetCandidate<T>(
      val target: T,
      val risk: Double,
      val intercept: InterceptSolution,
   )

   internal fun <T> selectHighestRisk(
      targets: Iterable<T>,
      evaluate: (T) -> TargetCandidate<T>?,
   ): TargetCandidate<T>? = targets.mapNotNull(evaluate).maxByOrNull { it.risk }

   internal fun selectClearTargetHeight(
      centerY: Double,
      upperY: Double,
      isBlocked: (Double) -> Boolean,
   ): Double? = when {
      !isBlocked(centerY) -> centerY
      !isBlocked(upperY) -> upperY
      else -> null
   }

   /** Discrete-tick intercept search recovered from the original method's bytecode. */
   internal fun findIntercept(
      initialDx: Double,
      initialDy: Double,
      initialDz: Double,
      velocityX: Double,
      velocityY: Double,
      velocityZ: Double,
      projectileSpeed: Double,
      maxTime: Int,
      pitchRange: AngleRange,
      yawRange: AngleRange,
   ): InterceptSolution? {
      var dx = initialDx
      var dy = initialDy
      var dz = initialDz
      for (time in 0 until maxTime) {
         val distanceSquared = dx * dx + dy * dy + dz * dz
         val projectileDistance = projectileSpeed * time
         if (distanceSquared <= projectileDistance * projectileDistance) {
            val pitch = Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)))
            val yaw = Math.toDegrees(Math.atan2(dz, dx))
            if (pitch in pitchRange && yaw in yawRange) {
               return InterceptSolution(time + 1, pitch, yaw)
            }
         }
         dx += velocityX
         dy += velocityY
         dz += velocityZ
      }
      return null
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
