package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.model.CameroonCity
import com.example.data.model.GameCatalog
import kotlin.random.Random

data class MapBuilding(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val depth: Float,
    val height: Float,
    val wallColor: Color,
    val roofColor: Color,
    val district: String,
    val hasDoor: Boolean = true
)

data class MapVehicle(
    val x: Float,
    val y: Float,
    val angleDeg: Float,
    val bodyColor: Color
)

data class MapTree(
    val x: Float,
    val y: Float,
    val canopyRadius: Float
)

enum class LootType { WEAPON, AMMO, VEST, HELMET, MEDKIT, GRENADE }

data class GroundLoot(
    val id: String,
    val x: Float,
    val y: Float,
    val type: LootType,
    val weaponId: String? = null,
    val amount: Int = 1,
    var collected: Boolean = false
)

data class CityMapLayout(
    val city: CameroonCity,
    val worldSize: Float = 900f,
    val buildings: List<MapBuilding>,
    val vehicles: List<MapVehicle>,
    val trees: List<MapTree>,
    val initialLoot: List<GroundLoot>
)

object CityMapGenerator {
    fun generate(cityId: String, availableWeaponIds: List<String>): CityMapLayout {
        val city = GameCatalog.cityById(cityId)
        val rng = Random(city.id.hashCode() + 237)
        val buildings = mutableListOf<MapBuilding>()
        val vehicles = mutableListOf<MapVehicle>()
        val trees = mutableListOf<MapTree>()
        val loot = mutableListOf<GroundLoot>()

        val districtZones = listOf(
            Pair(260f, 260f),
            Pair(640f, 260f),
            Pair(260f, 640f),
            Pair(640f, 640f)
        )

        // Central plaza + 4 districts (Akwa, Deïdo, Bonanjo, Bali for Douala)
        for (i in 0 until 26) {
            val zone = districtZones[i % districtZones.size]
            val bx = (zone.first + rng.nextFloat() * 240f - 120f).coerceIn(70f, 830f)
            val by = (zone.second + rng.nextFloat() * 240f - 120f).coerceIn(70f, 830f)
            val bw = 34f + rng.nextFloat() * 28f
            val bd = 30f + rng.nextFloat() * 26f
            val bh = when {
                city.id == "douala" && i % 4 == 0 -> 72f + rng.nextFloat() * 35f // Akwa towers
                city.isDesert -> 24f + rng.nextFloat() * 14f
                else -> 32f + rng.nextFloat() * 30f
            }
            val wallCol = when {
                city.id == "douala" -> listOf(Color(0xFFCBD5E1), Color(0xFFE2A86B), Color(0xFF64748B)).random(rng)
                city.isDesert -> Color(0xFFC29563)
                city.isForest -> Color(0xFF785136)
                else -> listOf(Color(0xFF94A3B8), Color(0xFFBD8E62)).random(rng)
            }
            val roofCol = when {
                city.id == "douala" -> listOf(Color(0xFFB45309), Color(0xFF0F766E), Color(0xFF475569)).random(rng)
                else -> city.accentColor.copy(alpha = 0.78f)
            }
            val district = city.districts[i % city.districts.size]

            buildings.add(
                MapBuilding(
                    id = "b_$i",
                    x = bx,
                    y = by,
                    width = bw,
                    depth = bd,
                    height = bh,
                    wallColor = wallCol,
                    roofColor = roofCol,
                    district = district
                )
            )

            // Spawn loot inside/around building
            val wId = availableWeaponIds.random(rng)
            loot.add(
                GroundLoot(
                    id = "loot_w_$i",
                    x = bx + (rng.nextFloat() - 0.5f) * 26f,
                    y = by + (rng.nextFloat() - 0.5f) * 26f,
                    type = LootType.WEAPON,
                    weaponId = wId,
                    amount = 1
                )
            )
            loot.add(
                GroundLoot(
                    id = "loot_sup_$i",
                    x = bx + (rng.nextFloat() - 0.5f) * 34f,
                    y = by + (rng.nextFloat() - 0.5f) * 34f,
                    type = listOf(LootType.AMMO, LootType.MEDKIT, LootType.VEST, LootType.HELMET, LootType.GRENADE).random(rng),
                    amount = 20
                )
            )
        }

        // Parked vehicles along wide avenues (iconic yellow taxis in Douala)
        for (v in 0 until 14) {
            val onHorizontal = v % 2 == 0
            val vx = if (onHorizontal) 90f + rng.nextFloat() * 720f else if (v % 4 == 1) 435f else 465f
            val vy = if (onHorizontal) if (v % 4 == 0) 435f else 465f else 90f + rng.nextFloat() * 720f
            val carColor = if (city.id == "douala" && v % 3 != 0) {
                Color(0xFFFACC15) // Douala yellow taxi
            } else {
                listOf(Color(0xFF38BDF8), Color(0xFFE11D48), Color(0xFFE2E8F0)).random(rng)
            }
            vehicles.add(
                MapVehicle(
                    x = vx,
                    y = vy,
                    angleDeg = if (onHorizontal) 0f else 90f,
                    bodyColor = carColor
                )
            )
        }

        // Palm / savannah / forest trees
        val treeCount = if (city.isForest) 55 else 34
        for (t in 0 until treeCount) {
            trees.add(
                MapTree(
                    x = 55f + rng.nextFloat() * 790f,
                    y = 55f + rng.nextFloat() * 790f,
                    canopyRadius = 11f + rng.nextFloat() * 9f
                )
            )
        }

        // Extra center loot cache
        for (k in 0 until 14) {
            val wId = availableWeaponIds.random(rng)
            loot.add(
                GroundLoot(
                    id = "loot_center_$k",
                    x = 380f + rng.nextFloat() * 140f,
                    y = 380f + rng.nextFloat() * 140f,
                    type = if (k % 2 == 0) LootType.WEAPON else listOf(LootType.AMMO, LootType.MEDKIT, LootType.VEST).random(rng),
                    weaponId = if (k % 2 == 0) wId else null,
                    amount = 24
                )
            )
        }

        return CityMapLayout(
            city = city,
            buildings = buildings,
            vehicles = vehicles,
            trees = trees,
            initialLoot = loot
        )
    }
}
