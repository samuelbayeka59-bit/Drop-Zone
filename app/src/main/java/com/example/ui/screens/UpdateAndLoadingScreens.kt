package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.LoadingBottomAdBanner
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.UpdateUiState

@Composable
fun LoadingScreen(
    progress: Float,
    language: AppLanguage
) {
    val tipsFr = listOf(
        "Astuce : À Douala, les toits d'Akwa et le port offrent le meilleur équipement !",
        "Astuce : Mode Éco-Data actif — consomme moins de 2 Ko/s en partie.",
        "Astuce : Achète de nouvelles armes dans l'Armurerie pour pouvoir les ramasser au sol."
    )
    val tipsEn = listOf(
        "Tip: In Douala, Akwa rooftops and Wouri port hold the best loot!",
        "Tip: Eco-Data mode is active — uses under 2 KB/s in combat.",
        "Tip: Unlock weapons in the Armory so you can pick them up on the ground."
    )
    val tip = if (language == AppLanguage.FR) tipsFr[0] else tipsEn[0]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_update_gameplay_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.55f),
                            ObsidianBg.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = SunsetAmber.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber)
                ) {
                    Text(
                        text = "CAMEROON BATTLE ROYALE • 237",
                        style = MaterialTheme.typography.labelLarge,
                        color = SunsetGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "DROP ZONE",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                    color = TextPrimary
                )
                Text(
                    text = if (language == AppLanguage.FR) "Atterris. Pille. Survis." else "Drop. Loot. Survive.",
                    style = MaterialTheme.typography.titleMedium,
                    color = SunsetAmber
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = tip,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = SunsetAmber,
                    trackColor = BorderSubtle
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = SunsetGold
                )
                Spacer(modifier = Modifier.height(18.dp))
                LoadingBottomAdBanner(language = language)
            }
        }
    }
}

/**
 * Mandatory blocking Update Screen triggered automatically when GitHub version.json > installed version.
 * Cannot be skipped (no Later / Ignore button).
 */
@Composable
fun UpdateBlockingScreen(
    state: UpdateUiState,
    language: AppLanguage,
    onStartDownload: () -> Unit,
    onPlayAfterUpdate: () -> Unit
) {
    val spin by rememberInfiniteTransition(label = "dl_spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "deg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("update_blocking_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_update_gameplay_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Dark veil for high text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "DROP ZONE",
                style = MaterialTheme.typography.headlineLarge,
                color = SunsetGold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (language == AppLanguage.FR) {
                    "Mets à jour le jeu pour pouvoir continuer"
                } else {
                    "Update the game to continue"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))

            val notes = if (language == AppLanguage.FR) state.patch.releaseNotesFr else state.patch.releaseNotesEn
            Text(
                text = if (language == AppLanguage.FR) {
                    "Nouvelle version disponible : Version ${state.patch.version} - Nouveautés : $notes"
                } else {
                    "New version available: Version ${state.patch.version} - What's new: $notes"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                state.completed -> {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldTactical,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (language == AppLanguage.FR) "Mise à jour terminée !" else "Update complete!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmeraldTactical
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Button(
                        onClick = onPlayAfterUpdate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("update_play_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.FR) "JOUER" else "PLAY",
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                state.isDownloading -> {
                    Box(
                        modifier = Modifier.size(116.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { (state.progressPercent / 100f).coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(spin),
                            color = SunsetAmber,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            strokeWidth = 9.dp
                        )
                        Text(
                            text = "${state.progressPercent}%",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (language == AppLanguage.FR) {
                            "Téléchargement en cours... Ne quitte pas l'application"
                        } else {
                            "Downloading... Do not close the app"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${state.downloadedMb} Mo / ${state.totalMb} Mo",
                        style = MaterialTheme.typography.titleMedium,
                        color = SunsetGold
                    )
                }

                else -> {
                    Button(
                        onClick = onStartDownload,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("download_update_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            tint = TextPrimary
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (language == AppLanguage.FR) {
                                "TÉLÉCHARGER LA MISE À JOUR"
                            } else {
                                "DOWNLOAD UPDATE"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
