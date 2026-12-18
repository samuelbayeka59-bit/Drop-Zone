package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CatalogPatch
import com.example.data.model.GameCatalog
import com.example.data.model.PlayerProfile
import com.example.data.model.ShopCategory
import com.example.ui.components.CharacterPreviewCanvas
import com.example.ui.components.NativeOfferAdCard
import com.example.ui.components.RewardedAdPurpose
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.DiamondBlue
import com.example.ui.theme.ElevatedSlateCard
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkinTonePalette
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SubScreenHeader(
    title: String,
    profile: PlayerProfile?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = TextPrimary
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = SunsetGold
            )
        }
        if (profile != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${profile.coins} C", color = SunsetGold, style = MaterialTheme.typography.labelLarge)
                Text("${profile.diamonds} D", color = DiamondBlue, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun CharacterCustomizationScreen(
    profile: PlayerProfile,
    catalogPatch: CatalogPatch,
    language: AppLanguage,
    onUpdateAppearance: (String, Int, Int, Int) -> Unit,
    onEquipOrBuySkin: (String, Long, Long, String) -> Unit,
    onBack: () -> Unit
) {
    var gender by remember(profile.gender) { mutableStateOf(profile.gender) }
    var skinTone by remember(profile.skinToneIndex) { mutableIntStateOf(profile.skinToneIndex.toInt()) }
    var faceStyle by remember(profile.faceStyleIndex) { mutableIntStateOf(profile.faceStyleIndex.toInt()) }
    var hairStyle by remember(profile.hairStyleIndex) { mutableIntStateOf(profile.hairStyleIndex.toInt()) }
    val items = GameCatalog.activeShopItems(catalogPatch)
        .filter { it.category in listOf(ShopCategory.OUTFIT, ShopCategory.BAG) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (language == AppLanguage.FR) "PERSONNAGE" else "CHARACTER",
            profile = profile,
            onBack = onBack
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            color = DeepSlateSurface,
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CharacterPreviewCanvas(
                    gender = gender,
                    skinToneIndex = skinTone,
                    faceStyleIndex = faceStyle,
                    hairStyleIndex = hairStyle,
                    outfitId = profile.equippedOutfitId,
                    bagId = profile.equippedBagId,
                    modifier = Modifier.size(180.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = gender == "MALE",
                onClick = { gender = "MALE" },
                label = { Text(if (language == AppLanguage.FR) "Homme" else "Male") },
                modifier = Modifier.height(48.dp)
            )
            FilterChip(
                selected = gender == "FEMALE",
                onClick = { gender = "FEMALE" },
                label = { Text(if (language == AppLanguage.FR) "Femme" else "Female") },
                modifier = Modifier.height(48.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { onUpdateAppearance(gender, skinTone, faceStyle, hairStyle) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical),
                modifier = Modifier.height(48.dp)
            ) {
                Text(if (language == AppLanguage.FR) "Sauver" else "Save", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkinTonePalette.forEachIndexed { idx, c ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (skinTone == idx) 3.dp else 1.dp, if (skinTone == idx) SunsetAmber else BorderSubtle, CircleShape)
                        .clickable { skinTone = idx }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (0..4).forEach { idx ->
                FilterChip(
                    selected = hairStyle == idx,
                    onClick = { hairStyle = idx },
                    label = { Text("Hair ${idx + 1}") },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (language == AppLanguage.FR) "Tenues & Sacs" else "Outfits & Bags",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        items.forEach { item ->
            val owned = item.id in profile.ownedSkinIds
            val equipped = item.id == profile.equippedOutfitId || item.id == profile.equippedBagId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (equipped) EmeraldTactical else BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(item.previewColor)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (language == AppLanguage.FR) item.nameFr else item.nameEn, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(if (language == AppLanguage.FR) item.descriptionFr else item.descriptionEn, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = { onEquipOrBuySkin(item.id, item.priceCoins, item.priceDiamonds, item.category.name) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                equipped -> ElevatedSlateCard
                                owned -> EmeraldTactical
                                else -> SunsetAmber
                            }
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        val label = when {
                            equipped -> if (language == AppLanguage.FR) "Équipé" else "Equipped"
                            owned -> if (language == AppLanguage.FR) "Équiper" else "Equip"
                            item.priceDiamonds > 0 -> "${item.priceDiamonds} D"
                            else -> "${item.priceCoins} C"
                        }
                        Text(label, color = if (equipped) TextSecondary else ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun WeaponsScreen(
    profile: PlayerProfile,
    catalogPatch: CatalogPatch,
    language: AppLanguage,
    onBuyOrUpgrade: (String) -> Unit,
    onBack: () -> Unit
) {
    val weapons = GameCatalog.activeWeapons(catalogPatch)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (language == AppLanguage.FR) "ARMES" else "WEAPONS",
            profile = profile,
            onBack = onBack
        )
        Text(
            text = if (language == AppLanguage.FR) {
                "En partie, tu peux ramasser uniquement les armes que tu possèdes déjà ici. Améliore-les progressivement !"
            } else {
                "In matches, you can only pick up weapons you already own here. Upgrade them over time!"
            },
            color = TextSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(12.dp))

        weapons.forEach { w ->
            val owned = w.id in profile.ownedWeaponIds
            val lvl = profile.weaponLevel(w.id)
            val upgradeCost = w.upgradeCostCoins(lvl)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (owned) SunsetAmber.copy(alpha = 0.5f) else BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(w.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                text = if (language == AppLanguage.FR) w.descriptionFr else w.descriptionEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        if (owned) {
                            Surface(color = EmeraldTactical.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Niv. $lvl/10",
                                    color = EmeraldTactical,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "DMG: ${w.damageAtLevel(lvl)} • Mag: ${w.magazineSize} • Range: ${w.rangeMeters.toInt()}m",
                        color = SunsetGold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onBuyOrUpgrade(w.id) },
                        enabled = !owned || lvl < 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (owned) SunsetAmber else SunsetCoral
                        )
                    ) {
                        val label = when {
                            !owned && w.unlockDiamonds > 0 -> "${if (language == AppLanguage.FR) "ACHETER" else "BUY"} (${w.unlockCoins} C + ${w.unlockDiamonds} D)"
                            !owned -> "${if (language == AppLanguage.FR) "ACHETER" else "BUY"} (${w.unlockCoins} C)"
                            lvl >= 10 -> "MAX"
                            else -> "${if (language == AppLanguage.FR) "AMÉLIORER" else "UPGRADE"} ($upgradeCost C)"
                        }
                        Text(label, color = if (owned) ObsidianBg else TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BoutiqueScreen(
    profile: PlayerProfile,
    catalogPatch: CatalogPatch,
    language: AppLanguage,
    onEquipOrBuySkin: (String, Long, Long, String) -> Unit,
    onBuyLivesPack: () -> Unit,
    onTriggerRewardedAd: (RewardedAdPurpose) -> Unit,
    onBack: () -> Unit
) {
    val items = GameCatalog.activeShopItems(catalogPatch)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (language == AppLanguage.FR) "BOUTIQUE" else "SHOP",
            profile = profile,
            onBack = onBack
        )

        NativeOfferAdCard(
            language = language,
            onWatchRewardedClick = { onTriggerRewardedAd(RewardedAdPurpose.BONUS_COINS) }
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Rewarded Video Actions & Life Pack
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onTriggerRewardedAd(RewardedAdPurpose.BONUS_DIAMONDS) },
                colors = ButtonDefaults.buttonColors(containerColor = DiamondBlue),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Icon(Icons.Filled.Diamond, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+5 D (Pub)", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBuyLivesPack,
                colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+5 Vies (25 D)", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        items.filter { it.priceCoins > 0 || it.priceDiamonds > 0 }.forEach { item ->
            val owned = item.id in profile.ownedSkinIds
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(item.previewColor)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (language == AppLanguage.FR) item.nameFr else item.nameEn, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(if (language == AppLanguage.FR) item.descriptionFr else item.descriptionEn, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = { onEquipOrBuySkin(item.id, item.priceCoins, item.priceDiamonds, item.category.name) },
                        colors = ButtonDefaults.buttonColors(containerColor = if (owned) EmeraldTactical else SunsetAmber),
                        modifier = Modifier.height(48.dp)
                    ) {
                        val txt = when {
                            owned -> if (language == AppLanguage.FR) "Équiper" else "Equip"
                            item.priceDiamonds > 0 -> "${item.priceDiamonds} D"
                            else -> "${item.priceCoins} C"
                        }
                        Text(txt, color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BattlePassScreen(
    profile: PlayerProfile,
    language: AppLanguage,
    onClaimTier: (Int) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (language == AppLanguage.FR) "PASS DE COMBAT" else "BATTLE PASS",
            profile = profile,
            onBack = onBack
        )

        Surface(
            color = DeepSlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("XP Pass : ${profile.battlePassXp} / 1000", color = SunsetGold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (profile.battlePassXp / 1000f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = SunsetAmber,
                    trackColor = BorderSubtle
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(if (language == AppLanguage.FR) "Paliers du Pass" else "Pass Tiers", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        GameCatalog.passTiers.forEach { tier ->
            val unlocked = profile.battlePassXp >= tier.requiredXp
            val claimed = "tier_${tier.tier}" in profile.claimedPassTiers
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Palier ${tier.tier} (${tier.requiredXp} XP)", color = SunsetGold, style = MaterialTheme.typography.labelLarge)
                        Text(if (language == AppLanguage.FR) tier.rewardLabelFr else tier.rewardLabelEn, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                    Button(
                        onClick = { onClaimTier(tier.tier) },
                        enabled = unlocked && !claimed,
                        colors = ButtonDefaults.buttonColors(containerColor = if (claimed) ElevatedSlateCard else EmeraldTactical),
                        modifier = Modifier.height(48.dp)
                    ) {
                        val lbl = when {
                            claimed -> if (language == AppLanguage.FR) "Reçu" else "Claimed"
                            unlocked -> if (language == AppLanguage.FR) "Réclamer" else "Claim"
                            else -> if (language == AppLanguage.FR) "Bloqué" else "Locked"
                        }
                        Text(lbl, color = if (claimed || !unlocked) TextSecondary else ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(if (language == AppLanguage.FR) "Missions quotidiennes" else "Daily Missions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        GameCatalog.dailyMissions.forEach { m ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (language == AppLanguage.FR) m.titleFr else m.titleEn, color = TextPrimary, modifier = Modifier.weight(1f))
                    Text("+${m.rewardPassXp} XP", color = EmeraldTactical, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    profile: PlayerProfile,
    players: List<PlayerProfile>,
    language: AppLanguage,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (language == AppLanguage.FR) "CLASSEMENT CAMEROUN & MONDE" else "LEADERBOARD",
            profile = profile,
            onBack = onBack
        )

        if (players.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (language == AppLanguage.FR) "Chargement du classement en ligne..." else "Loading live rankings...",
                    color = TextSecondary
                )
            }
        } else {
            players.forEachIndexed { idx, p ->
                val isMe = p.deviceId == profile.deviceId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    color = if (isMe) SunsetAmber.copy(alpha = 0.16f) else DeepSlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isMe) SunsetAmber else BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (idx < 3) SunsetGold else TextSecondary,
                            modifier = Modifier.width(44.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.pseudo, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                            Text("${p.country} • Niv. ${p.level}", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${p.wins} W", color = SunsetGold, fontWeight = FontWeight.Bold)
                            }
                            Text("${p.kills} Kills", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MailboxScreen(
    profile: PlayerProfile,
    language: AppLanguage,
    onClaimMail: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (language == AppLanguage.FR) "BOÎTE MAIL" else "MAILBOX",
            profile = profile,
            onBack = onBack
        )

        GameCatalog.mailGifts.forEach { gift ->
            val claimed = gift.id in profile.claimedMailIds
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (claimed) BorderSubtle else SunsetAmber)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = SunsetAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.FR) gift.titleFr else gift.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.FR) gift.bodyFr else gift.bodyEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("+${gift.coins} C  •  +${gift.diamonds} D", color = SunsetGold, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { onClaimMail(gift.id) },
                            enabled = !claimed,
                            colors = ButtonDefaults.buttonColors(containerColor = if (claimed) ElevatedSlateCard else EmeraldTactical),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = if (claimed) {
                                    if (language == AppLanguage.FR) "Récupéré" else "Claimed"
                                } else {
                                    if (language == AppLanguage.FR) "RÉCLAMER" else "CLAIM"
                                },
                                color = if (claimed) TextSecondary else ObsidianBg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
