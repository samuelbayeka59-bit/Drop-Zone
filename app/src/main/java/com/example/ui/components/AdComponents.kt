package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElevatedSlateCard
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

enum class RewardedAdPurpose {
    DOUBLE_MATCH_REWARDS,
    ADD_TWO_LIVES,
    BONUS_COINS,
    BONUS_DIAMONDS
}

/**
 * Persistent slim banner ad pinned at the top of the screen across all menus AND gameplay.
 * Never obscures fire/movement controls and never uses interstitials.
 */
@Composable
fun TopBannerAdBar(
    unityGameId: String,
    personalizedAds: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val shimmer by rememberInfiniteTransition(label = "ad_shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianBg.copy(alpha = 0.96f))
            .statusBarsPadding()
            .height(42.dp)
            .border(width = 0.5.dp, color = BorderSubtle)
            .padding(horizontal = 12.dp)
            .testTag("top_banner_ad"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = SunsetAmber.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "AD",
                        color = SunsetGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.AdsClick,
                    contentDescription = null,
                    tint = SunsetAmber.copy(alpha = 0.75f + 0.25f * shimmer),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.FR) {
                        "Unity Ads • Banner_Android • ${if (personalizedAds) "Adaptée" else "Standard"}"
                    } else {
                        "Unity Ads • Banner_Android • ${if (personalizedAds) "Personalized" else "Standard"}"
                    },
                    color = TextPrimary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (unityGameId.startsWith("UNITY_")) "SLOT PRÊT" else "ID: ${unityGameId.take(8)}",
                color = EmeraldTactical,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun LoadingBottomAdBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("loading_bottom_ad"),
        color = DeepSlateSurface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(color = SunsetAmber, shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = "PUB",
                        color = ObsidianBg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (language == AppLanguage.FR) {
                        "Bannière de chargement • Unity Placement: Loading_Banner"
                    } else {
                        "Loading banner • Unity Placement: Loading_Banner"
                    },
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.AdsClick,
                contentDescription = null,
                tint = SunsetAmber,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun NativeOfferAdCard(
    language: AppLanguage,
    onWatchRewardedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onWatchRewardedClick)
            .testTag("native_offer_ad_card"),
        colors = CardDefaults.cardColors(containerColor = ElevatedSlateCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(SunsetAmber.copy(alpha = 0.16f), SunsetCoral.copy(alpha = 0.10f))
                    )
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SunsetAmber.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = SunsetGold,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (language == AppLanguage.FR) "Offre spéciale" else "Special Offer",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.FR) "Pub Native" else "Native Ad",
                            fontSize = 9.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = if (language == AppLanguage.FR) {
                        "Regarde 1 courte vidéo Unity Ads pour recevoir +80 Pièces"
                    } else {
                        "Watch 1 short Unity Ads video to earn +80 Coins"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.Filled.PlayCircle,
                contentDescription = null,
                tint = SunsetAmber,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun RewardedVideoAdDialog(
    purpose: RewardedAdPurpose,
    unityGameId: String,
    language: AppLanguage,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(4) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val rewardLabel = when (purpose) {
        RewardedAdPurpose.DOUBLE_MATCH_REWARDS ->
            if (language == AppLanguage.FR) "Récompenses x2 !" else "2x Match Rewards!"
        RewardedAdPurpose.ADD_TWO_LIVES ->
            if (language == AppLanguage.FR) "+2 Points de vie !" else "+2 Lives!"
        RewardedAdPurpose.BONUS_COINS ->
            if (language == AppLanguage.FR) "+80 Pièces !" else "+80 Coins!"
        RewardedAdPurpose.BONUS_DIAMONDS ->
            if (language == AppLanguage.FR) "+5 Diamants !" else "+5 Diamonds!"
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = DeepSlateSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "UNITY ADS • REWARDED VIDEO",
                    color = SunsetGold,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Placement: Rewarded_Android ($unityGameId)",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                if (secondsLeft > 0) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { (4 - secondsLeft) / 4f },
                            color = SunsetAmber,
                            trackColor = BorderSubtle,
                            modifier = Modifier.size(68.dp),
                            strokeWidth = 5.dp
                        )
                        Text(
                            text = "${secondsLeft}s",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (language == AppLanguage.FR) {
                            "Lecture de la vidéo récompensée...\nRécompense : $rewardLabel"
                        } else {
                            "Playing rewarded video...\nReward: $rewardLabel"
                        },
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedSlateCard)
                    ) {
                        Text(if (language == AppLanguage.FR) "Annuler" else "Cancel", color = TextSecondary)
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldTactical,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = rewardLabel,
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmeraldTactical
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onCompleted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_rewarded_ad_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical)
                    ) {
                        Text(
                            text = if (language == AppLanguage.FR) "RÉCLAMER LA RÉCOMPENSE" else "CLAIM REWARD",
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
