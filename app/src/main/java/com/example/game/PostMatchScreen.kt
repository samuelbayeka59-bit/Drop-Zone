package com.example.game

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.MatchResultSummary
import com.example.data.model.PlayerProfile
import com.example.ui.components.CharacterPreviewCanvas
import com.example.ui.theme.BorderSubtle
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

@Composable
fun PostMatchScreen(
    profile: PlayerProfile,
    summary: MatchResultSummary,
    language: AppLanguage,
    onWatchDoubleRewardAd: () -> Unit,
    onBackToLobby: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(DeepSlateSurface, ObsidianBg))
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = if (summary.isVictory) SunsetGold else SunsetCoral,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (summary.isVictory) {
                        if (language == AppLanguage.FR) "BOOYAH ! VICTOIRE #1" else "VICTORY #1!"
                    } else {
                        if (language == AppLanguage.FR) "CLASSEMENT #${summary.placement} / ${summary.totalPlayers}" else "RANK #${summary.placement} / ${summary.totalPlayers}"
                    },
                    style = MaterialTheme.typography.displayMedium,
                    color = if (summary.isVictory) SunsetGold else TextPrimary
                )
            }
            Text(
                text = "${summary.cityName} • ${if (language == AppLanguage.FR) summary.mode.labelFr else summary.mode.labelEn}",
                color = TextSecondary,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Victory Emote / Dance Showcase
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (summary.isVictory) SunsetGold else BorderSubtle
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CharacterPreviewCanvas(
                        gender = profile.gender,
                        skinToneIndex = profile.skinToneIndex.toInt(),
                        faceStyleIndex = profile.faceStyleIndex.toInt(),
                        hairStyleIndex = profile.hairStyleIndex.toInt(),
                        outfitId = profile.equippedOutfitId,
                        bagId = profile.equippedBagId,
                        isDancing = summary.isVictory,
                        modifier = Modifier.size(180.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Combat Stats Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatLine(if (language == AppLanguage.FR) "Éliminations (Kills)" else "Eliminations", "${summary.kills}")
                    StatLine(if (language == AppLanguage.FR) "Dégâts infligés" else "Damage Dealt", "${summary.damageDealt}")
                    StatLine(
                        if (language == AppLanguage.FR) "Temps survécu" else "Survival Time",
                        "${summary.survivalSeconds / 60}m ${summary.survivalSeconds % 60}s"
                    )
                    StatLine(if (language == AppLanguage.FR) "Pièces gagnées" else "Coins Earned", "+${summary.coinsEarned}", SunsetGold)
                    StatLine(if (language == AppLanguage.FR) "Diamants gagnés" else "Diamonds Earned", "+${summary.diamondsEarned}", DiamondBlue)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!summary.rewardDoubled) {
                Button(
                    onClick = onWatchDoubleRewardAd,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("double_rewards_ad_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber)
                ) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = ObsidianBg)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.FR) {
                            "REGARDER 1 PUB POUR X2 RÉCOMPENSES"
                        } else {
                            "WATCH AD TO DOUBLE REWARDS (2X)"
                        },
                        color = ObsidianBg,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Button(
                onClick = onBackToLobby,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("back_to_lobby_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical)
            ) {
                Text(
                    text = if (language == AppLanguage.FR) "RETOUR AU LOBBY" else "RETURN TO LOBBY",
                    color = ObsidianBg,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ElevatedSlateCard, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold)
    }
}
