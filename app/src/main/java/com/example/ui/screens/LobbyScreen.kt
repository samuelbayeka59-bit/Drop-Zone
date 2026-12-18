package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.MatchInvite
import com.example.data.model.PlayerProfile
import com.example.ui.components.CharacterPreviewCanvas
import com.example.ui.components.NativeOfferAdCard
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyanZone
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.DiamondBlue
import com.example.ui.theme.ElevatedSlateCard
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppScreen

@Composable
fun LobbyScreen(
    profile: PlayerProfile,
    selectedMode: GameMode,
    incomingInvites: List<MatchInvite>,
    welcomeBackMessage: String?,
    installedVersion: String,
    language: AppLanguage,
    onDismissWelcomeBack: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onWatchRewardedLives: () -> Unit,
    onWatchNativeCoinsAd: () -> Unit,
    onRespondInvite: (MatchInvite, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Reinstall Recovery Banner
            if (welcomeBackMessage != null) {
                Surface(
                    color = EmeraldTactical.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldTactical),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDismissWelcomeBack() }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = welcomeBackMessage,
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text("OK", color = EmeraldTactical, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Incoming Match Invitation from Friend
            incomingInvites.firstOrNull()?.let { invite ->
                Surface(
                    color = SunsetAmber.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, SunsetAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (language == AppLanguage.FR) {
                                "${invite.fromPseudo} t'invite à jouer (${invite.mode} • ${GameCatalog.cityById(invite.cityId).name})."
                            } else {
                                "${invite.fromPseudo} invites you to play (${invite.mode} • ${GameCatalog.cityById(invite.cityId).name})."
                            },
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onRespondInvite(invite, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    if (language == AppLanguage.FR) "ACCEPTER" else "ACCEPT",
                                    color = ObsidianBg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { onRespondInvite(invite, false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    if (language == AppLanguage.FR) "REFUSER" else "DECLINE",
                                    color = DangerCrimson
                                )
                            }
                        }
                    }
                }
            }

            // Player Status Bar (Pseudo, Level, Lives, Coins, Diamonds)
            Surface(
                color = DeepSlateSurface,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = profile.pseudo,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Niv. ${profile.level} • Code: ${profile.friendCode} • v$installedVersion",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            color = CyanZone.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Éco-Data",
                                color = CyanZone,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatPill(
                            icon = Icons.Filled.Favorite,
                            value = "${profile.lives}/${GameCatalog.MAX_LIVES}",
                            tint = DangerCrimson,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onWatchRewardedLives() }
                        )
                        StatPill(
                            icon = Icons.Filled.MonetizationOn,
                            value = "${profile.coins}",
                            tint = SunsetGold,
                            modifier = Modifier.weight(1f)
                        )
                        StatPill(
                            icon = Icons.Filled.Diamond,
                            value = "${profile.diamonds}",
                            tint = DiamondBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (profile.lives < GameCatalog.MAX_LIVES) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (language == AppLanguage.FR) {
                                "1 vie se recharge toutes les 30 min • Touche les cœurs pour +2 vies (Pub vidéo)"
                            } else {
                                "1 life recharges every 30m • Tap hearts for +2 lives (Rewarded Ad)"
                            },
                            color = SunsetAmber,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Hero Character Showcase over Douala Sunset
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber.copy(alpha = 0.45f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_lobby_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ObsidianBg.copy(alpha = 0.85f), ObsidianBg.copy(alpha = 0.25f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CharacterPreviewCanvas(
                            gender = profile.gender,
                            skinToneIndex = profile.skinToneIndex.toInt(),
                            faceStyleIndex = profile.faceStyleIndex.toInt(),
                            hairStyleIndex = profile.hairStyleIndex.toInt(),
                            outfitId = profile.equippedOutfitId,
                            bagId = profile.equippedBagId,
                            modifier = Modifier.size(165.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = SunsetAmber.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "SAISON 1 • CAMEROUN",
                                    color = SunsetGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "DOUALA & 10 VILLES",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (language == AppLanguage.FR) {
                                    "${profile.wins} Victoires • ${profile.kills} Kills"
                                } else {
                                    "${profile.wins} Wins • ${profile.kills} Kills"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Mode Quick Picker + Big Play Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameMode.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { onSelectMode(mode) },
                        label = {
                            Text(
                                text = if (language == AppLanguage.FR) mode.labelFr else mode.labelEn,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SunsetAmber,
                            selectedLabelColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }
            }

            Button(
                onClick = { onNavigate(AppScreen.PRE_MATCH) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("lobby_play_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.FR) "JOUER" else "PLAY",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
            }

            // Native Ad Card in Lobby
            NativeOfferAdCard(
                language = language,
                onWatchRewardedClick = onWatchNativeCoinsAd
            )

            // All Lobby Navigation Buttons (2 rows x 4 columns)
            val buttons = listOf(
                Triple(
                    if (language == AppLanguage.FR) "PERSONNAGE" else "CHARACTER",
                    Icons.Filled.Checkroom,
                    AppScreen.CHARACTER_SHOP
                ),
                Triple(
                    if (language == AppLanguage.FR) "ARMES" else "WEAPONS",
                    Icons.Filled.SportsEsports,
                    AppScreen.WEAPONS
                ),
                Triple(
                    if (language == AppLanguage.FR) "BOUTIQUE" else "SHOP",
                    Icons.Filled.ShoppingBag,
                    AppScreen.BOUTIQUE
                ),
                Triple(
                    if (language == AppLanguage.FR) "PASS COMBAT" else "BATTLE PASS",
                    Icons.Filled.MilitaryTech,
                    AppScreen.BATTLE_PASS
                ),
                Triple(
                    if (language == AppLanguage.FR) "AMIS / CLAN" else "FRIENDS",
                    Icons.Filled.Group,
                    AppScreen.FRIENDS_CLAN
                ),
                Triple(
                    if (language == AppLanguage.FR) "CLASSEMENT" else "RANKINGS",
                    Icons.Filled.EmojiEvents,
                    AppScreen.LEADERBOARD
                ),
                Triple(
                    if (language == AppLanguage.FR) "BOÎTE MAIL" else "MAILBOX",
                    Icons.Filled.Mail,
                    AppScreen.MAILBOX
                ),
                Triple(
                    if (language == AppLanguage.FR) "PARAMÈTRES" else "SETTINGS",
                    Icons.Filled.Settings,
                    AppScreen.SETTINGS
                )
            )

            buttons.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { (title, icon, target) ->
                        LobbyMenuTile(
                            title = title,
                            icon = icon,
                            onClick = { onNavigate(target) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("nav_${target.name.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(48.dp),
        color = ElevatedSlateCard,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = value, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun LobbyMenuTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = DeepSlateSurface,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SunsetAmber.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = SunsetAmber, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
