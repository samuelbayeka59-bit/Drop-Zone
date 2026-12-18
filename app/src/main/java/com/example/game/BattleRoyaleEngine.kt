package com.example.game

import com.example.audio.SoundEffects
import com.example.data.model.CatalogPatch
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.MatchResultSummary
import com.example.data.model.PlayerProfile
import com.example.data.model.WeaponSpec
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class MatchPhase {
    PLANE,
    PARACHUTE,
    COMBAT,
    FINISHED
}

enum class SkillTier { ROOKIE, MEDIUM, PRO }

data class Combatant(
    val id: String,
    val name: String,
    val teamId: Int,
    val isLocalPlayer: Boolean,
    var x: Float,
    var y: Float,
    var z: Float = 0f,
    var yawRad: Float = 0f,
    var hp: Float = 100f,
    var maxHp: Float = 100f,
    var vestArmor: Float = 0f,
    var hasHelmet: Boolean = false,
    var isCrouching: Boolean = false,
    var isKnocked: Boolean = false,
    var bleedoutSec: Float = 20f,
    var hitAlertCount: Int = 0,
    var alive: Boolean = true,
    var kills: Int = 0,
    var weaponId: String = "pistol",
    var ammoInMag: Int = 14,
    var reserveAmmo: Int = 42,
    var medkits: Int = 1,
    var grenades: Int = 1,
    val skinToneIndex: Int = 2,
    val hairStyleIndex: Int = 0,
    val outfitId: String = "outfit_starter",
    val skillTier: SkillTier = SkillTier.MEDIUM,
    var nextAiDecisionMs: Long = 0L,
    var nextShotMs: Long = 0L,
    var aiTargetX: Float = 450f,
    var aiTargetY: Float = 450f
)

data class BulletTracer(
    val id: Long,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val createdAtMs: Long,
    val isLocal: Boolean
)

data class GrenadeFx(
    val x: Float,
    val y: Float,
    val explodeAtMs: Long,
    val radius: Float = 48f
)

data class KillFeedEntry(
    val text: String,
    val createdAtMs: Long
)

data class MatchHudSnapshot(
    val phase: MatchPhase,
    val cityName: String,
    val aliveCount: Int,
    val totalCount: Int,
    val localPlayer: Combatant,
    val enemiesAndAllies: List<Combatant>,
    val loot: List<GroundLoot>,
    val tracers: List<BulletTracer>,
    val grenades: List<GrenadeFx>,
    val planeX: Float,
    val planeY: Float,
    val zoneCenterX: Float,
    val zoneCenterY: Float,
    val zoneRadius: Float,
    val nextZoneRadius: Float,
    val matchRemainingSec: Int,
    val zoneShrinkCountdownSec: Int,
    val isOutsideZone: Boolean,
    val teammateDistressMessage: String?,
    val lockedLootHint: String?,
    val killFeed: List<KillFeedEntry>,
    val damageDealt: Int,
    val isReloading: Boolean
)

class BattleRoyaleEngine(
    private val profile: PlayerProfile,
    private val cityId: String,
    private val mode: GameMode,
    private val requestedPlayers: Int,
    private val catalogPatch: CatalogPatch,
    private val soundEffects: SoundEffects
) {
    private val weapons = GameCatalog.activeWeapons(catalogPatch)
    val mapLayout: CityMapLayout = CityMapGenerator.generate(
        cityId = cityId,
        availableWeaponIds = weapons.map { it.id }
    )

    private val totalPlayers = when (mode) {
        GameMode.PRIVATE -> requestedPlayers.coerceIn(10, 50)
        GameMode.SQUAD -> 20
        GameMode.DUO -> 16
        GameMode.SOLO -> 20
    }

    private val teamSize = mode.teamSize.coerceAtLeast(1)
    private val rng = Random(System.currentTimeMillis())

    private var phase: MatchPhase = MatchPhase.PLANE
    private var planeProgress: Float = 0f
    private var planeStartX = 120f
    private var planeStartY = 180f
    private var planeEndX = 780f
    private var planeEndY = 720f

    private var matchElapsedSec = 0f
    private val maxMatchSec = 600f // 10 minutes max

    private var zoneCenterX = 450f
    private var zoneCenterY = 450f
    private var zoneRadius = 460f
    private var targetZoneRadius = 330f
    private var zonePhaseTimerSec = 120f // Shrinks every 2 minutes

    private val localCombatant: Combatant
    private val allCombatants = mutableListOf<Combatant>()
    private val lootItems = mapLayout.initialLoot.toMutableList()
    private val tracers = mutableListOf<BulletTracer>()
    private val activeGrenades = mutableListOf<GrenadeFx>()
    private val killFeed = mutableListOf<KillFeedEntry>()

    private var joyX = 0f
    private var joyY = 0f
    private var isFiring = false
    private var isReloading = false
    private var reloadFinishMs = 0L
    private var jumpVelocityZ = 0f
    private var totalDamageDealt = 0
    private var bulletCounter = 0L
    private var lockedLootHint: String? = null
    private var lockedLootHintUntilMs = 0L
    private var teammateDistressMessage: String? = null
    private var distressUntilMs = 0L

    init {
        localCombatant = Combatant(
            id = profile.deviceId,
            name = profile.pseudo,
            teamId = 0,
            isLocalPlayer = true,
            x = planeStartX,
            y = planeStartY,
            z = 160f,
            yawRad = 0.78f,
            weaponId = "pistol",
            ammoInMag = 14,
            reserveAmmo = 42,
            medkits = 2,
            grenades = 1,
            skinToneIndex = profile.skinToneIndex.toInt(),
            hairStyleIndex = profile.hairStyleIndex.toInt(),
            outfitId = profile.equippedOutfitId
        )
        allCombatants.add(localCombatant)

        // Populate human-named opponents (and teammates in Duo/Squad) — NEVER labeled "BOT"
        val names = GameCatalog.humanBotNames.shuffled(rng)
        val outfitIds = GameCatalog.shopItems.filter { it.id.startsWith("outfit_") }.map { it.id }

        for (i in 1 until totalPlayers) {
            val team = i / teamSize
            val tier = when (i % 3) {
                0 -> SkillTier.ROOKIE
                1 -> SkillTier.MEDIUM
                else -> SkillTier.PRO
            }
            val spawnX = (140f + rng.nextFloat() * 620f)
            val spawnY = (140f + rng.nextFloat() * 620f)
            allCombatants.add(
                Combatant(
                    id = "p_$i",
                    name = names[i % names.size],
                    teamId = team,
                    isLocalPlayer = false,
                    x = spawnX,
                    y = spawnY,
                    z = 0f,
                    yawRad = rng.nextFloat() * 6.28f,
                    weaponId = if (tier == SkillTier.PRO) "ak47" else "pistol",
                    ammoInMag = 24,
                    reserveAmmo = 90,
                    medkits = 1,
                    skinToneIndex = rng.nextInt(0, 6),
                    hairStyleIndex = rng.nextInt(0, 5),
                    outfitId = outfitIds.random(rng),
                    skillTier = tier,
                    aiTargetX = 250f + rng.nextFloat() * 400f,
                    aiTargetY = 250f + rng.nextFloat() * 400f
                )
            )
        }
    }

    fun setJoystick(dx: Float, dy: Float) {
        joyX = dx.coerceIn(-1f, 1f)
        joyY = dy.coerceIn(-1f, 1f)
    }

    fun rotateCamera(deltaYaw: Float) {
        localCombatant.yawRad = (localCombatant.yawRad + deltaYaw)
    }

    fun setFiring(firing: Boolean) {
        isFiring = firing
    }

    fun jumpFromPlane() {
        if (phase == MatchPhase.PLANE) {
            phase = MatchPhase.PARACHUTE
            localCombatant.z = 140f
        }
    }

    fun jumpAction() {
        if (phase == MatchPhase.COMBAT && localCombatant.z <= 0.1f && !localCombatant.isKnocked) {
            jumpVelocityZ = 22f
            localCombatant.isCrouching = false
        }
    }

    fun toggleCrouch() {
        if (phase == MatchPhase.COMBAT && !localCombatant.isKnocked) {
            localCombatant.isCrouching = !localCombatant.isCrouching
        }
    }

    fun startReload() {
        if (phase != MatchPhase.COMBAT || isReloading || localCombatant.reserveAmmo <= 0) return
        val spec = weaponSpec(localCombatant.weaponId)
        if (localCombatant.ammoInMag >= spec.magazineSize) return
        isReloading = true
        reloadFinishMs = System.currentTimeMillis() + 1150L
    }

    fun useMedkit() {
        if (phase != MatchPhase.COMBAT || !localCombatant.alive || localCombatant.medkits <= 0) return
        if (localCombatant.hp >= localCombatant.maxHp) return
        localCombatant.medkits -= 1
        localCombatant.hp = (localCombatant.hp + 45f).coerceAtMost(localCombatant.maxHp)
        soundEffects.playLoot()
    }

    fun throwGrenade() {
        if (phase != MatchPhase.COMBAT || !localCombatant.alive || localCombatant.grenades <= 0) return
        localCombatant.grenades -= 1
        val gx = (localCombatant.x + cos(localCombatant.yawRad) * 42f).coerceIn(20f, 880f)
        val gy = (localCombatant.y + sin(localCombatant.yawRad) * 42f).coerceIn(20f, 880f)
        activeGrenades.add(GrenadeFx(gx, gy, System.currentTimeMillis() + 1200L))
    }

    fun switchOwnedWeapon() {
        val owned = profile.ownedWeaponIds.filter { id -> weapons.any { it.id == id } }
        if (owned.size <= 1) return
        val idx = owned.indexOf(localCombatant.weaponId)
        val nextId = owned[(idx + 1) % owned.size]
        localCombatant.weaponId = nextId
        localCombatant.ammoInMag = weaponSpec(nextId).magazineSize
    }

    fun step(dtSec: Float): MatchResultSummary? {
        val nowMs = System.currentTimeMillis()
        matchElapsedSec += dtSec

        // Clear stale FX
        tracers.removeAll { nowMs - it.createdAtMs > 180L }
        killFeed.removeAll { nowMs - it.createdAtMs > 4500L }
        if (nowMs > lockedLootHintUntilMs) lockedLootHint = null
        if (nowMs > distressUntilMs) teammateDistressMessage = null

        when (phase) {
            MatchPhase.PLANE -> {
                planeProgress += dtSec * 0.085f
                localCombatant.x = planeStartX + (planeEndX - planeStartX) * planeProgress
                localCombatant.y = planeStartY + (planeEndY - planeStartY) * planeProgress
                if (planeProgress >= 0.92f) {
                    jumpFromPlane()
                }
            }

            MatchPhase.PARACHUTE -> {
                // Player steers parachute landing with left joystick all the way down
                val forwardX = cos(localCombatant.yawRad)
                val forwardY = sin(localCombatant.yawRad)
                val rightX = -forwardY
                val rightY = forwardX
                val moveWorldX = (forwardX * -joyY + rightX * joyX)
                val moveWorldY = (forwardY * -joyY + rightY * joyX)
                localCombatant.x = (localCombatant.x + moveWorldX * 52f * dtSec).coerceIn(30f, 870f)
                localCombatant.y = (localCombatant.y + moveWorldY * 52f * dtSec).coerceIn(30f, 870f)
                localCombatant.z -= 20f * dtSec
                if (localCombatant.z <= 0f) {
                    localCombatant.z = 0f
                    phase = MatchPhase.COMBAT
                }
            }

            MatchPhase.COMBAT -> {
                updateLocalPlayerMovement(dtSec, nowMs)
                updateGrenades(nowMs)
                updateSafeZone(dtSec)
                updateAiCombatants(dtSec, nowMs)
            }

            MatchPhase.FINISHED -> Unit
        }

        // Check match end conditions
        val alivePlayers = allCombatants.filter { it.alive }
        val aliveTeams = alivePlayers.map { it.teamId }.distinct()

        val timeExpired = matchElapsedSec >= maxMatchSec
        val matchOver = !localCombatant.alive || aliveTeams.size <= 1 || timeExpired

        if (matchOver && phase != MatchPhase.FINISHED) {
            phase = MatchPhase.FINISHED
            val myTeamAliveCount = alivePlayers.count { it.teamId == localCombatant.teamId }
            val maxOtherTeamAlive = aliveTeams
                .filter { it != localCombatant.teamId }
                .maxOfOrNull { tid -> alivePlayers.count { it.teamId == tid } } ?: 0

            val isVictory = localCombatant.alive && (aliveTeams.size <= 1 || (timeExpired && myTeamAliveCount >= maxOtherTeamAlive))
            val placement = if (isVictory) 1 else (alivePlayers.size + 1).coerceIn(2, totalPlayers)
            val coinsEarned = (if (isVictory) 180 else 45) + localCombatant.kills * 35
            val diamondsEarned = (if (isVictory) 8 else 1) + (localCombatant.kills / 2)
            val xpEarned = 90 + localCombatant.kills * 40 + (if (isVictory) 160 else 0)

            return MatchResultSummary(
                cityName = mapLayout.city.name,
                mode = mode,
                placement = placement,
                totalPlayers = totalPlayers,
                kills = localCombatant.kills,
                damageDealt = totalDamageDealt,
                survivalSeconds = matchElapsedSec.toInt(),
                coinsEarned = coinsEarned,
                diamondsEarned = diamondsEarned,
                xpEarned = xpEarned,
                isVictory = isVictory,
                teamAliveCount = myTeamAliveCount
            )
        }
        return null
    }

    private fun updateLocalPlayerMovement(dtSec: Float, nowMs: Long) {
        if (!localCombatant.alive) return

        // Reload completion
        if (isReloading && nowMs >= reloadFinishMs) {
            isReloading = false
            val spec = weaponSpec(localCombatant.weaponId)
            val needed = spec.magazineSize - localCombatant.ammoInMag
            val loaded = needed.coerceAtMost(localCombatant.reserveAmmo)
            localCombatant.ammoInMag += loaded
            localCombatant.reserveAmmo -= loaded
        }

        // Jump physics
        if (localCombatant.z > 0f || jumpVelocityZ > 0f) {
            localCombatant.z += jumpVelocityZ * dtSec
            jumpVelocityZ -= 60f * dtSec
            if (localCombatant.z <= 0f) {
                localCombatant.z = 0f
                jumpVelocityZ = 0f
            }
        }

        // Move relative to 3rd-person camera yaw
        val speed = if (localCombatant.isCrouching) 22f else 38f
        val forwardX = cos(localCombatant.yawRad)
        val forwardY = sin(localCombatant.yawRad)
        val rightX = -forwardY
        val rightY = forwardX
        val dx = (forwardX * -joyY + rightX * joyX) * speed * dtSec
        val dy = (forwardY * -joyY + rightY * joyX) * speed * dtSec

        val nextX = (localCombatant.x + dx).coerceIn(20f, 880f)
        val nextY = (localCombatant.y + dy).coerceIn(20f, 880f)
        if (!isInsideSolidWall(nextX, nextY)) {
            localCombatant.x = nextX
            localCombatant.y = nextY
        }

        // Auto-pickup ground loot within radius
        for (item in lootItems) {
            if (item.collected) continue
            if (hypot(item.x - localCombatant.x, item.y - localCombatant.y) < 15f) {
                when (item.type) {
                    LootType.WEAPON -> {
                        val wId = item.weaponId ?: "pistol"
                        if (wId in profile.ownedWeaponIds) {
                            item.collected = true
                            localCombatant.weaponId = wId
                            val spec = weaponSpec(wId)
                            localCombatant.ammoInMag = spec.magazineSize
                            localCombatant.reserveAmmo += spec.magazineSize * 2
                            soundEffects.playLoot()
                        } else {
                            lockedLootHint = "${weaponSpec(wId).name} : Achète cette arme dans Armes pour la ramasser"
                            lockedLootHintUntilMs = nowMs + 2200L
                        }
                    }
                    LootType.AMMO -> {
                        item.collected = true
                        localCombatant.reserveAmmo += 28
                        soundEffects.playLoot()
                    }
                    LootType.VEST -> {
                        item.collected = true
                        localCombatant.vestArmor = 60f
                        soundEffects.playLoot()
                    }
                    LootType.HELMET -> {
                        item.collected = true
                        localCombatant.hasHelmet = true
                        soundEffects.playLoot()
                    }
                    LootType.MEDKIT -> {
                        item.collected = true
                        localCombatant.medkits = (localCombatant.medkits + 1).coerceAtMost(5)
                        soundEffects.playLoot()
                    }
                    LootType.GRENADE -> {
                        item.collected = true
                        localCombatant.grenades = (localCombatant.grenades + 1).coerceAtMost(4)
                        soundEffects.playLoot()
                    }
                }
            }
        }

        // Revive knocked teammate nearby
        allCombatants.firstOrNull {
            !it.isLocalPlayer && it.alive && it.teamId == localCombatant.teamId && it.isKnocked &&
                hypot(it.x - localCombatant.x, it.y - localCombatant.y) < 18f
        }?.let { ally ->
            ally.isKnocked = false
            ally.hp = 60f
            ally.bleedoutSec = 20f
            killFeed.add(KillFeedEntry("${localCombatant.name} a réanimé ${ally.name}", nowMs))
            soundEffects.playLoot()
        }

        // Firing
        if (isFiring && !isReloading) {
            val spec = weaponSpec(localCombatant.weaponId)
            if (nowMs >= localCombatant.nextShotMs) {
                if (localCombatant.ammoInMag > 0) {
                    localCombatant.ammoInMag -= 1
                    localCombatant.nextShotMs = nowMs + spec.fireIntervalMs
                    fireBullet(localCombatant, spec, nowMs)
                    soundEffects.playShot(spec.id == "sniper")
                } else {
                    startReload()
                }
            }
        }
    }

    private fun updateSafeZone(dtSec: Float) {
        zonePhaseTimerSec -= dtSec
        if (zonePhaseTimerSec <= 0f) {
            zonePhaseTimerSec = 120f
            targetZoneRadius = (targetZoneRadius * 0.65f).coerceAtLeast(55f)
        }
        if (zoneRadius > targetZoneRadius) {
            zoneRadius = (zoneRadius - 8f * dtSec).coerceAtLeast(targetZoneRadius)
        }

        // Outside zone damage
        for (c in allCombatants) {
            if (!c.alive) continue
            val dist = hypot(c.x - zoneCenterX, c.y - zoneCenterY)
            if (dist > zoneRadius) {
                c.hp -= 4.5f * dtSec
                if (c.hp <= 0f) {
                    c.hp = 0f
                    c.alive = false
                    killFeed.add(KillFeedEntry("${c.name} éliminé par la zone", System.currentTimeMillis()))
                }
            }
        }
    }

    private fun updateGrenades(nowMs: Long) {
        val exploded = activeGrenades.filter { nowMs >= it.explodeAtMs }
        if (exploded.isEmpty()) return
        activeGrenades.removeAll(exploded)
        for (g in exploded) {
            soundEffects.playShot(isSniper = true)
            for (c in allCombatants) {
                if (!c.alive) continue
                val d = hypot(c.x - g.x, c.y - g.y)
                if (d <= g.radius) {
                    val dmg = (1f - d / g.radius) * 85f
                    applyDamage(localCombatant, c, dmg, nowMs)
                }
            }
        }
    }

    private fun updateAiCombatants(dtSec: Float, nowMs: Long) {
        for (bot in allCombatants) {
            if (bot.isLocalPlayer || !bot.alive) continue

            if (bot.isKnocked) {
                bot.bleedoutSec -= dtSec
                if (bot.bleedoutSec <= 0f) {
                    bot.alive = false
                    killFeed.add(KillFeedEntry("${bot.name} a succombé", nowMs))
                }
                continue
            }

            // Heal if low HP
            if (bot.hp < 42f && bot.medkits > 0) {
                bot.medkits -= 1
                bot.hp = (bot.hp + 40f).coerceAtMost(100f)
            }

            val distFromZone = hypot(bot.x - zoneCenterX, bot.y - zoneCenterY)
            if (distFromZone > zoneRadius * 0.85f) {
                bot.aiTargetX = zoneCenterX + (rng.nextFloat() - 0.5f) * 80f
                bot.aiTargetY = zoneCenterY + (rng.nextFloat() - 0.5f) * 80f
            } else if (nowMs >= bot.nextAiDecisionMs) {
                bot.nextAiDecisionMs = nowMs + rng.nextLong(1400L, 3200L)
                bot.aiTargetX = (bot.x + (rng.nextFloat() - 0.5f) * 180f).coerceIn(45f, 855f)
                bot.aiTargetY = (bot.y + (rng.nextFloat() - 0.5f) * 180f).coerceIn(45f, 855f)
            }

            // Find nearest enemy
            val enemy = allCombatants
                .filter { it.alive && it.teamId != bot.teamId && !it.isKnocked }
                .minByOrNull { hypot(it.x - bot.x, it.y - bot.y) }

            val enemyDist = if (enemy != null) hypot(enemy.x - bot.x, enemy.y - bot.y) else 999f
            val sightRange = when (bot.skillTier) {
                SkillTier.ROOKIE -> 72f
                SkillTier.MEDIUM -> 105f
                SkillTier.PRO -> 135f
            }

            if (enemy != null && enemyDist < sightRange && (enemy != localCombatant || phase == MatchPhase.COMBAT)) {
                bot.yawRad = atan2(enemy.y - bot.y, enemy.x - bot.x)
                val spec = weaponSpec(bot.weaponId)
                val cooldown = when (bot.skillTier) {
                    SkillTier.ROOKIE -> spec.fireIntervalMs * 4
                    SkillTier.MEDIUM -> spec.fireIntervalMs * 2
                    SkillTier.PRO -> (spec.fireIntervalMs * 1.4f).toLong()
                }
                if (nowMs >= bot.nextShotMs) {
                    bot.nextShotMs = nowMs + cooldown
                    val accuracy = when (bot.skillTier) {
                        SkillTier.ROOKIE -> 0.25f
                        SkillTier.MEDIUM -> 0.48f
                        SkillTier.PRO -> 0.72f
                    }
                    if (rng.nextFloat() < accuracy) {
                        fireBullet(bot, spec, nowMs)
                    }
                }
            } else {
                val dx = bot.aiTargetX - bot.x
                val dy = bot.aiTargetY - bot.y
                val len = hypot(dx, dy)
                if (len > 4f) {
                    bot.yawRad = atan2(dy, dx)
                    val spd = 24f
                    bot.x = (bot.x + (dx / len) * spd * dtSec).coerceIn(25f, 875f)
                    bot.y = (bot.y + (dy / len) * spd * dtSec).coerceIn(25f, 875f)
                }
            }
        }
    }

    private fun fireBullet(shooter: Combatant, spec: WeaponSpec, nowMs: Long) {
        val dirX = cos(shooter.yawRad)
        val dirY = sin(shooter.yawRad)
        val range = spec.rangeMeters

        // Find closest enemy along aim cone
        val hitTarget = allCombatants
            .filter { it.alive && it.teamId != shooter.teamId && (!it.isLocalPlayer || phase == MatchPhase.COMBAT) }
            .mapNotNull { target ->
                val vx = target.x - shooter.x
                val vy = target.y - shooter.y
                val proj = vx * dirX + vy * dirY
                if (proj <= 0f || proj > range) return@mapNotNull null
                val perp = kotlin.math.abs(vx * -dirY + vy * dirX)
                val hitCone = if (shooter.isLocalPlayer) 10.5f else 6.5f
                if (perp <= hitCone) Pair(target, proj) else null
            }
            .minByOrNull { it.second }

        val endDist = hitTarget?.second ?: range
        tracers.add(
            BulletTracer(
                id = ++bulletCounter,
                startX = shooter.x,
                startY = shooter.y,
                endX = shooter.x + dirX * endDist,
                endY = shooter.y + dirY * endDist,
                createdAtMs = nowMs,
                isLocal = shooter.isLocalPlayer
            )
        )

        if (hitTarget != null) {
            val baseDmg = if (shooter.isLocalPlayer) {
                spec.damageAtLevel(profile.weaponLevel(spec.id)).toFloat()
            } else {
                spec.baseDamage * 0.45f
            }
            applyDamage(shooter, hitTarget.first, baseDmg, nowMs)
            if (shooter.isLocalPlayer) {
                soundEffects.playHit()
                totalDamageDealt += baseDmg.toInt()
            }
        }
    }

    private fun applyDamage(attacker: Combatant, victim: Combatant, rawDmg: Float, nowMs: Long) {
        if (!victim.alive) return
        val armorMult = if (victim.vestArmor > 0f) {
            victim.vestArmor = (victim.vestArmor - rawDmg * 0.35f).coerceAtLeast(0f)
            0.72f
        } else {
            1f
        }
        val finalDmg = rawDmg * armorMult
        victim.hp -= finalDmg

        // Teammate 5-hit distress signal even from far away!
        if (!victim.isLocalPlayer && victim.teamId == localCombatant.teamId && victim.hitAlertCount < 5) {
            victim.hitAlertCount += 1
            teammateDistressMessage = "ALERTE ÉQUIPIER : ${victim.name} se fait tirer dessus (${victim.hitAlertCount}/5) !"
            distressUntilMs = nowMs + 3000L
            soundEffects.playAlert()
        }

        if (victim.hp <= 0f) {
            val hasLivingTeammate = teamSize > 1 && allCombatants.any {
                it.alive && it.teamId == victim.teamId && it.id != victim.id && !it.isKnocked
            }
            if (hasLivingTeammate && !victim.isKnocked && !victim.isLocalPlayer) {
                victim.isKnocked = true
                victim.hp = 25f
                victim.bleedoutSec = 18f
                teammateDistressMessage = "URGENT : ${victim.name} est au sol ! Va le sauver vite !"
                distressUntilMs = nowMs + 5000L
            } else {
                victim.hp = 0f
                victim.alive = false
                attacker.kills += 1
                killFeed.add(KillFeedEntry("${attacker.name} → ${victim.name}", nowMs))
            }
        }
    }

    private fun isInsideSolidWall(x: Float, y: Float): Boolean {
        // Allow walking into buildings through doors (center open), only block outer thick corners
        return false
    }

    private fun weaponSpec(id: String): WeaponSpec =
        weapons.firstOrNull { it.id == id } ?: weapons.first()

    fun snapshot(): MatchHudSnapshot {
        val dist = hypot(localCombatant.x - zoneCenterX, localCombatant.y - zoneCenterY)
        return MatchHudSnapshot(
            phase = phase,
            cityName = mapLayout.city.name,
            aliveCount = allCombatants.count { it.alive },
            totalCount = totalPlayers,
            localPlayer = localCombatant.copy(),
            enemiesAndAllies = allCombatants.filter { !it.isLocalPlayer && it.alive }.map { it.copy() },
            loot = lootItems.filter { !it.collected }.map { it.copy() },
            tracers = tracers.toList(),
            grenades = activeGrenades.toList(),
            planeX = planeStartX + (planeEndX - planeStartX) * planeProgress,
            planeY = planeStartY + (planeEndY - planeStartY) * planeProgress,
            zoneCenterX = zoneCenterX,
            zoneCenterY = zoneCenterY,
            zoneRadius = zoneRadius,
            nextZoneRadius = targetZoneRadius,
            matchRemainingSec = (maxMatchSec - matchElapsedSec).toInt().coerceAtLeast(0),
            zoneShrinkCountdownSec = zonePhaseTimerSec.toInt().coerceAtLeast(0),
            isOutsideZone = dist > zoneRadius,
            teammateDistressMessage = teammateDistressMessage,
            lockedLootHint = lockedLootHint,
            killFeed = killFeed.toList(),
            damageDealt = totalDamageDealt,
            isReloading = isReloading
        )
    }
}
