package com.example.data.model

import androidx.compose.ui.graphics.Color

data class CameroonCity(
    val id: String,
    val name: String,
    val districts: List<String>,
    val descriptionFr: String,
    val descriptionEn: String,
    val groundColor: Color,
    val roadColor: Color,
    val accentColor: Color,
    val skyTopColor: Color,
    val skyHorizonColor: Color,
    val hasOcean: Boolean = false,
    val hasVolcano: Boolean = false,
    val isDesert: Boolean = false,
    val isForest: Boolean = false
)

enum class WeaponCategory { PISTOL, RIFLE, SHOTGUN, SNIPER }

data class WeaponSpec(
    val id: String,
    val name: String,
    val category: WeaponCategory,
    val baseDamage: Int,
    val fireIntervalMs: Long,
    val magazineSize: Int,
    val rangeMeters: Float,
    val unlockCoins: Long,
    val unlockDiamonds: Long,
    val upgradeBaseCoins: Long,
    val descriptionFr: String,
    val descriptionEn: String
) {
    fun damageAtLevel(level: Int): Int = baseDamage + (level - 1) * 4
    fun upgradeCostCoins(currentLevel: Int): Long = upgradeBaseCoins * currentLevel * currentLevel
}

enum class ShopCategory { OUTFIT, BAG, EMOTE, WEAPON, PACK }

data class ShopItem(
    val id: String,
    val nameFr: String,
    val nameEn: String,
    val category: ShopCategory,
    val priceCoins: Long,
    val priceDiamonds: Long,
    val previewColor: Color,
    val descriptionFr: String,
    val descriptionEn: String
)

data class BattlePassMission(
    val id: String,
    val titleFr: String,
    val titleEn: String,
    val target: Int,
    val rewardPassXp: Int,
    val rewardCoins: Int
)

data class BattlePassTier(
    val tier: Int,
    val requiredXp: Int,
    val rewardLabelFr: String,
    val rewardLabelEn: String,
    val coins: Long,
    val diamonds: Long,
    val skinId: String? = null
)

data class MailGift(
    val id: String,
    val titleFr: String,
    val titleEn: String,
    val bodyFr: String,
    val bodyEn: String,
    val coins: Long,
    val diamonds: Long
)

data class CatalogPatch(
    val version: String = "1.0",
    val releaseNotesFr: String = "",
    val releaseNotesEn: String = "",
    val downloadSizeMb: Int = 18,
    val addedCityIds: List<String> = emptyList(),
    val removedWeaponIds: List<String> = emptyList(),
    val removedSkinIds: List<String> = emptyList(),
    val bonusWeaponIds: List<String> = emptyList()
)

object GameCatalog {
    const val CURRENT_APP_VERSION = "1.0"
    const val MAX_LIVES = 10
    const val LIFE_RECHARGE_MS = 30L * 60L * 1000L // 30 minutes per life

    val cities: List<CameroonCity> = listOf(
        CameroonCity(
            id = "douala",
            name = "DOUALA",
            districts = listOf("Akwa", "Deïdo", "Bonanjo", "Bali"),
            descriptionFr = "Immeubles d'Akwa, Port du Wouri, grand marché, larges boulevards et taxis jaunes.",
            descriptionEn = "Akwa towers, Wouri port, bustling market, wide boulevards and yellow taxis.",
            groundColor = Color(0xFF2B3A33),
            roadColor = Color(0xFF39414E),
            accentColor = Color(0xFFFFB703),
            skyTopColor = Color(0xFF1A2238),
            skyHorizonColor = Color(0xFFFF7B3D),
            hasOcean = true
        ),
        CameroonCity(
            id = "yaounde",
            name = "YAOUNDÉ",
            districts = listOf("Mokolo", "Mvog-Mbi", "Bastos"),
            descriptionFr = "Ville aux 7 collines, bâtiments ministériels, quartiers vivants et marchés.",
            descriptionEn = "City of 7 hills, government towers, lively neighborhoods and markets.",
            groundColor = Color(0xFF2E4732),
            roadColor = Color(0xFF3F454F),
            accentColor = Color(0xFF10B981),
            skyTopColor = Color(0xFF16213E),
            skyHorizonColor = Color(0xFFFF8C42)
        ),
        CameroonCity(
            id = "bafoussam",
            name = "BAFOUSSAM",
            districts = listOf("Tamda", "Banengo", "Djeleng"),
            descriptionFr = "Maisons en briques rouges, grand marché animé et montagnes de l'Ouest.",
            descriptionEn = "Red brick homes, lively central market and Western highlands.",
            groundColor = Color(0xFF4A3B31),
            roadColor = Color(0xFF4C433F),
            accentColor = Color(0xFFEA580C),
            skyTopColor = Color(0xFF1F2437),
            skyHorizonColor = Color(0xFFF97316)
        ),
        CameroonCity(
            id = "garoua",
            name = "GAROUA",
            districts = listOf("Plateau", "Marouaré", "Roumde Adjia"),
            descriptionFr = "Maisons en terre, sable doré, soleil chaud du Nord et grand marché.",
            descriptionEn = "Earth-brick homes, golden sand, warm northern sun and grand market.",
            groundColor = Color(0xFF8A653A),
            roadColor = Color(0xFF6B533B),
            accentColor = Color(0xFFFBBF24),
            skyTopColor = Color(0xFF2A1F2D),
            skyHorizonColor = Color(0xFFFF9F1C),
            isDesert = true
        ),
        CameroonCity(
            id = "bamenda",
            name = "BAMENDA",
            districts = listOf("Up Station", "Commercial Ave", "Ntarikon"),
            descriptionFr = "Collines vertes embrumées et maisons construites en pente.",
            descriptionEn = "Misty green hills and hillside terraces.",
            groundColor = Color(0xFF224D3A),
            roadColor = Color(0xFF3B4742),
            accentColor = Color(0xFF34D399),
            skyTopColor = Color(0xFF142838),
            skyHorizonColor = Color(0xFFF59E0B)
        ),
        CameroonCity(
            id = "ngaoundere",
            name = "NGAOUNDÉRÉ",
            districts = listOf("Sabongari", "Baladji", "Mbidjoro"),
            descriptionFr = "Savane dorée et grandes plaines ouvertes de l'Adamaoua.",
            descriptionEn = "Golden savannah and vast open plains of Adamawa.",
            groundColor = Color(0xFF6C6233),
            roadColor = Color(0xFF5A4E39),
            accentColor = Color(0xFFD97706),
            skyTopColor = Color(0xFF1E2038),
            skyHorizonColor = Color(0xFFFB923C)
        ),
        CameroonCity(
            id = "kribi",
            name = "KRIBI",
            districts = listOf("Mpalla", "Grand Batanga", "Chutes de la Lobé"),
            descriptionFr = "Mer turquoise, plages de sable doré, palmiers et hôtels côtiers.",
            descriptionEn = "Turquoise sea, golden sandy beaches, palm trees and coastal resorts.",
            groundColor = Color(0xFF8C7A52),
            roadColor = Color(0xFF475569),
            accentColor = Color(0xFF38BDF8),
            skyTopColor = Color(0xFF0F2942),
            skyHorizonColor = Color(0xFFFF884B),
            hasOcean = true
        ),
        CameroonCity(
            id = "limbe",
            name = "LIMBE",
            districts = listOf("Down Beach", "Bota", "Mile 4"),
            descriptionFr = "Plages volcaniques noires, océan, montagne verdoyante et volcan.",
            descriptionEn = "Volcanic black sand coast, ocean, lush mountain and active volcano view.",
            groundColor = Color(0xFF283635),
            roadColor = Color(0xFF384247),
            accentColor = Color(0xFFFF5A36),
            skyTopColor = Color(0xFF1B1F36),
            skyHorizonColor = Color(0xFFFF6B35),
            hasOcean = true,
            hasVolcano = true
        ),
        CameroonCity(
            id = "maroua",
            name = "MAROUA",
            districts = listOf("Domayo", "Palar", "Kakataré"),
            descriptionFr = "Désert ensoleillé, rochers du Sahel et maisons traditionnelles.",
            descriptionEn = "Sun-drenched Sahel landscape and traditional compounds.",
            groundColor = Color(0xFF9C7244),
            roadColor = Color(0xFF735638),
            accentColor = Color(0xFFF59E0B),
            skyTopColor = Color(0xFF2F1E2E),
            skyHorizonColor = Color(0xFFFFB347),
            isDesert = true
        ),
        CameroonCity(
            id = "bertoua",
            name = "BERTOUA",
            districts = listOf("Mokolo Bertoua", "Kano", "Tigaza"),
            descriptionFr = "Forêt équatoriale dense, grands arbres et maisons en bois.",
            descriptionEn = "Dense equatorial forest, tall canopy trees and timber houses.",
            groundColor = Color(0xFF1E442A),
            roadColor = Color(0xFF4F3E30),
            accentColor = Color(0xFF22C55E),
            skyTopColor = Color(0xFF102A24),
            skyHorizonColor = Color(0xFFEAB308),
            isForest = true
        )
    )

    val allWeapons: List<WeaponSpec> = listOf(
        WeaponSpec(
            id = "pistol",
            name = "Pistolet 237",
            category = WeaponCategory.PISTOL,
            baseDamage = 22,
            fireIntervalMs = 340L,
            magazineSize = 14,
            rangeMeters = 45f,
            unlockCoins = 0L,
            unlockDiamonds = 0L,
            upgradeBaseCoins = 350L,
            descriptionFr = "Arme de départ fiable et rapide au corps à corps.",
            descriptionEn = "Reliable starter sidearm with crisp close-range handling."
        ),
        WeaponSpec(
            id = "ak47",
            name = "AK-47 Lion",
            category = WeaponCategory.RIFLE,
            baseDamage = 31,
            fireIntervalMs = 150L,
            magazineSize = 30,
            rangeMeters = 85f,
            unlockCoins = 0L,
            unlockDiamonds = 0L,
            upgradeBaseCoins = 600L,
            descriptionFr = "Fusil d'assaut puissant, redoutable à moyenne distance.",
            descriptionEn = "Heavy-hitting assault rifle built for mid-range domination."
        ),
        WeaponSpec(
            id = "m4",
            name = "M4 Tactique",
            category = WeaponCategory.RIFLE,
            baseDamage = 28,
            fireIntervalMs = 115L,
            magazineSize = 34,
            rangeMeters = 92f,
            unlockCoins = 2400L,
            unlockDiamonds = 0L,
            upgradeBaseCoins = 800L,
            descriptionFr = "Cadence élevée et recul stable pour les combats urbains.",
            descriptionEn = "High fire rate and tight recoil control for urban fights."
        ),
        WeaponSpec(
            id = "shotgun",
            name = "Fusil à Pompe Mboa",
            category = WeaponCategory.SHOTGUN,
            baseDamage = 68,
            fireIntervalMs = 760L,
            magazineSize = 8,
            rangeMeters = 26f,
            unlockCoins = 1800L,
            unlockDiamonds = 0L,
            upgradeBaseCoins = 700L,
            descriptionFr = "Dégâts massifs dans les maisons d'Akwa et de Deïdo.",
            descriptionEn = "Devastating close-quarters blast inside buildings."
        ),
        WeaponSpec(
            id = "sniper",
            name = "Sniper Wouri X",
            category = WeaponCategory.SNIPER,
            baseDamage = 94,
            fireIntervalMs = 1250L,
            magazineSize = 5,
            rangeMeters = 150f,
            unlockCoins = 4200L,
            unlockDiamonds = 45L,
            upgradeBaseCoins = 1100L,
            descriptionFr = "Précision longue portée pour dominer les toits.",
            descriptionEn = "Long-range precision rifle for rooftop eliminations."
        )
    )

    val shopItems: List<ShopItem> = listOf(
        ShopItem("outfit_starter", "Tenue Recrue Mboa", "Mboa Recruit Outfit", ShopCategory.OUTFIT, 0L, 0L, Color(0xFF10B981), "Tenue de départ offerte.", "Free starter outfit."),
        ShopItem("outfit_akwa_pro", "Veste Akwa Gold", "Akwa Gold Jacket", ShopCategory.OUTFIT, 1200L, 0L, Color(0xFFFFC145), "Style urbain chic de Douala.", "Douala urban gold streetwear."),
        ShopItem("outfit_kribi_wave", "Surfeur de Kribi", "Kribi Wave Gear", ShopCategory.OUTFIT, 1800L, 0L, Color(0xFF38BDF8), "Tenue côtière bleu océan.", "Ocean-blue coastal gear."),
        ShopItem("outfit_lion_gold", "Lion Indomptable", "Indomitable Lion", ShopCategory.OUTFIT, 0L, 60L, Color(0xFFFBBF24), "Armure légendaire vert et or.", "Legendary green & gold armor."),
        ShopItem("outfit_volcano", "Flamme de Limbe", "Limbe Volcano", ShopCategory.OUTFIT, 0L, 85L, Color(0xFFFF5A36), "Style volcanique rouge braise.", "Ember-red volcanic armor."),
        ShopItem("outfit_cyber_237", "Élite Cyber 237", "Cyber 237 Elite", ShopCategory.OUTFIT, 0L, 120L, Color(0xFF22D3EE), "Tenue futuriste néon premium.", "Futuristic neon elite outfit."),
        ShopItem("bag_starter", "Sac Tactique Base", "Starter Tactical Bag", ShopCategory.BAG, 0L, 0L, Color(0xFF64748B), "Sac à dos standard.", "Standard backpack."),
        ShopItem("bag_bastos", "Sac Bastos Luxe", "Bastos Lux Bag", ShopCategory.BAG, 950L, 0L, Color(0xFFF59E0B), "Sac blindé doré.", "Gold armored backpack."),
        ShopItem("bag_emerald", "Sac Forêt Bertoua", "Bertoua Forest Bag", ShopCategory.BAG, 0L, 35L, Color(0xFF10B981), "Sac camouflage émeraude.", "Emerald tactical pack."),
        ShopItem("emote_victory", "Danse Coupe-Décalé", "Victory Groove", ShopCategory.EMOTE, 0L, 0L, Color(0xFFFF8C24), "Danse de victoire offerte.", "Starter victory dance."),
        ShopItem("emote_lion_roar", "Célébration du Lion", "Lion Roar Emote", ShopCategory.EMOTE, 1400L, 0L, Color(0xFFFBBF24), "Emote rugissement champion.", "Champion roar celebration."),
        ShopItem("emote_moonwalk", "Danse Makossa Pro", "Makossa Pro Dance", ShopCategory.EMOTE, 0L, 40L, Color(0xFF38BDF8), "Danse étoile sur le podium.", "Signature podium dance.")
    )

    val dailyMissions: List<BattlePassMission> = listOf(
        BattlePassMission("m_play_1", "Jouer 1 partie à Douala ou au Cameroun", "Play 1 match in Cameroon", 1, 100, 150),
        BattlePassMission("m_kill_3", "Éliminer 3 adversaires en partie", "Eliminate 3 opponents in match", 3, 150, 220),
        BattlePassMission("m_top5", "Finir dans le Top 5", "Finish in Top 5", 1, 200, 300),
        BattlePassMission("m_loot_5", "Ramasser 5 équipements au sol", "Loot 5 items on the ground", 5, 120, 180)
    )

    val passTiers: List<BattlePassTier> = listOf(
        BattlePassTier(1, 100, "200 Pièces", "200 Coins", 200L, 0L),
        BattlePassTier(2, 250, "10 Diamants", "10 Diamonds", 0L, 10L),
        BattlePassTier(3, 450, "450 Pièces", "450 Coins", 450L, 0L),
        BattlePassTier(4, 700, "Sac Bastos Luxe", "Bastos Lux Bag", 150L, 10L, "bag_bastos"),
        BattlePassTier(5, 1000, "25 Diamants + 600 Pièces", "25 Diamonds + 600 Coins", 600L, 25L)
    )

    val mailGifts: List<MailGift> = listOf(
        MailGift(
            id = "mail_welcome_237",
            titleFr = "Bienvenue sur DROP ZONE Cameroun !",
            titleEn = "Welcome to DROP ZONE Cameroon!",
            bodyFr = "Merci de rejoindre le Battle Royale du 237. Voici ton pack de bienvenue pour bien démarrer à Douala !",
            bodyEn = "Thanks for joining Cameroon's Battle Royale. Claim your starter gift pack!",
            coins = 350L,
            diamonds = 15L
        ),
        MailGift(
            id = "mail_douala_launch",
            titleFr = "Événement Lancement Douala",
            titleEn = "Douala Launch Event",
            bodyFr = "Atterris à Akwa, Deïdo, Bonanjo ou Bali et réclame ces diamants bonus.",
            bodyEn = "Drop into Akwa, Deïdo, Bonanjo or Bali and claim your bonus diamonds.",
            coins = 200L,
            diamonds = 10L
        )
    )

    val humanBotNames: List<String> = listOf(
        "Kevin237", "Lion_Douala", "Amina_Bastos", "Boss_Akwa", "Mboa_Sniper",
        "Fally_Kribi", "Nadia_237", "Tyson_Garoua", "Samuel_Pro", "Brice_Yde",
        "Chantal_Limbe", "Junior_Bali", "Kamer_King", "Steeve_Deido", "Fatima_Maroua",
        "Alex_Bonanjo", "Cedric_West", "Grace_Bamenda", "Oumar_North", "Yannick_237",
        "Solange_Kmr", "Franck_Wouri", "Daryl_Baf", "Mireille_Pro", "Fabrice_Sniper",
        "Aicha_237", "Rodrigue_Kribi", "Herve_Bertoua", "Loic_Mokolo", "Vanessa_237",
        "Boris_Bonapriso", "Elodie_Mboa", "Patrick_237", "Karim_Ngd", "Sandra_Akwa",
        "Dimitri_237", "Clarisse_Yde", "Idriss_Garoua", "Maxime_Bali", "Rene_Douala",
        "Joel_237", "Carole_Limbe", "Armel_Baf", "Tania_Kribi", "Wilfried_237",
        "Moussa_North", "Benoit_Deido", "Laure_237", "Gael_Bastos"
    )

    fun activeWeapons(patch: CatalogPatch): List<WeaponSpec> {
        val base = allWeapons.filter { it.id !in patch.removedWeaponIds }
        val extras = patch.bonusWeaponIds.mapNotNull { bonusId ->
            if (base.any { it.id == bonusId }) null else WeaponSpec(
                id = bonusId,
                name = bonusId.uppercase(),
                category = WeaponCategory.RIFLE,
                baseDamage = 33,
                fireIntervalMs = 130L,
                magazineSize = 32,
                rangeMeters = 95f,
                unlockCoins = 2200L,
                unlockDiamonds = 20L,
                upgradeBaseCoins = 750L,
                descriptionFr = "Nouvelle arme ajoutée par mise à jour GitHub.",
                descriptionEn = "New weapon added via GitHub update."
            )
        }
        return base + extras
    }

    fun activeShopItems(patch: CatalogPatch): List<ShopItem> =
        shopItems.filter { it.id !in patch.removedSkinIds }

    fun cityById(id: String): CameroonCity =
        cities.firstOrNull { it.id == id } ?: cities.first()
}
