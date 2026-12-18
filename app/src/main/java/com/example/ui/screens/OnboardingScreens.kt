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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.Gender
import com.example.ui.components.CharacterPreviewCanvas
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElevatedSlateCard
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutfitColors
import com.example.ui.theme.SkinTonePalette
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ConsentScreen(
    language: AppLanguage,
    onAccept: () -> Unit,
    onReadPolicy: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_douala_map_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(ObsidianBg.copy(alpha = 0.6f), ObsidianBg.copy(alpha = 0.94f))
                    )
                )
        )

        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(14.dp)
                .widthIn(max = 560.dp)
                .navigationBarsPadding(),
            shape = RoundedCornerShape(24.dp),
            color = DeepSlateSurface.copy(alpha = 0.96f),
            border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Policy,
                    contentDescription = null,
                    tint = SunsetAmber,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "DROP ZONE • CAMEROUN",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SunsetGold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (language == AppLanguage.FR) {
                        "En continuant, tu acceptes notre Politique de Confidentialité et nos Conditions d'Utilisation."
                    } else {
                        "By continuing, you accept our Privacy Policy and Terms of Use."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (language == AppLanguage.FR) {
                        "Aucun email, aucun compte Google requis : ton compte est lié uniquement à l'ID de ton téléphone. Jeu réservé aux 12 ans et plus."
                    } else {
                        "No email or Google account required: your account is bound solely to your device ID. Ages 12+."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("accept_consent_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical)
                ) {
                    Text(
                        text = if (language == AppLanguage.FR) "ACCEPTER ET JOUER" else "ACCEPT AND PLAY",
                        color = ObsidianBg,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onReadPolicy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("read_policy_button")
                ) {
                    Text(
                        text = if (language == AppLanguage.FR) "LIRE LA POLITIQUE" else "READ POLICY",
                        color = SunsetGold
                    )
                }
            }
        }
    }
}

@Composable
fun PseudoSetupScreen(
    deviceId: String,
    language: AppLanguage,
    onContinue: (String) -> Unit
) {
    var pseudo by remember { mutableStateOf("") }
    val valid = pseudo.trim().length in 3..20

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            shape = RoundedCornerShape(24.dp),
            color = DeepSlateSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    tint = EmeraldTactical,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (language == AppLanguage.FR) "TON IDENTITÉ DE COMBAT" else "YOUR BATTLE IDENTITY",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (language == AppLanguage.FR) {
                        "Pas d'email, pas de mot de passe, pas de compte Google. Ton téléphone (${deviceId.take(12)}...) garde toute ta progression même si tu réinstalles le jeu."
                    } else {
                        "No email, no password, no Google account. Your phone (${deviceId.take(12)}...) keeps all progress even after reinstalling."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                OutlinedTextField(
                    value = pseudo,
                    onValueChange = { if (it.length <= 20) pseudo = it },
                    label = {
                        Text(if (language == AppLanguage.FR) "Choisis ton pseudo (3-20 car.)" else "Choose nickname (3-20 chars)")
                    },
                    placeholder = { Text("Ex: Lion_Douala") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pseudo_input")
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { onContinue(pseudo) },
                    enabled = valid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pseudo_continue_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber)
                ) {
                    Text(
                        text = if (language == AppLanguage.FR) "CRÉER MON PERSONNAGE" else "CREATE CHARACTER",
                        color = ObsidianBg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CharacterCreationScreen(
    pseudo: String,
    language: AppLanguage,
    onConfirm: (gender: String, skinTone: Int, faceStyle: Int, hairStyle: Int, outfitId: String) -> Unit
) {
    var gender by remember { mutableStateOf(Gender.MALE.id) }
    var skinTone by remember { mutableIntStateOf(2) }
    var faceStyle by remember { mutableIntStateOf(0) }
    var hairStyle by remember { mutableIntStateOf(1) }
    val outfitId = "outfit_starter"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (language == AppLanguage.FR) "CRÉATION DE PERSONNAGE" else "CHARACTER CREATION",
            style = MaterialTheme.typography.headlineLarge,
            color = SunsetGold
        )
        Text(
            text = pseudo,
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldTactical
        )
        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .height(230.dp),
            shape = RoundedCornerShape(22.dp),
            color = DeepSlateSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1B2740), Color(0xFF111827))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                CharacterPreviewCanvas(
                    gender = gender,
                    skinToneIndex = skinTone,
                    faceStyleIndex = faceStyle,
                    hairStyleIndex = hairStyle,
                    outfitId = outfitId,
                    bagId = "bag_starter",
                    modifier = Modifier.size(210.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Gender
            Text(
                text = if (language == AppLanguage.FR) "Genre" else "Gender",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Gender.entries.forEach { g ->
                    FilterChip(
                        selected = gender == g.id,
                        onClick = { gender = g.id },
                        label = { Text(if (language == AppLanguage.FR) g.labelFr else g.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SunsetAmber,
                            selectedLabelColor = ObsidianBg
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Skin Tone
            Text(
                text = if (language == AppLanguage.FR) "Couleur de peau" else "Skin Tone",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SkinTonePalette.forEachIndexed { idx, color ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (skinTone == idx) 3.dp else 1.dp,
                                color = if (skinTone == idx) SunsetAmber else BorderSubtle,
                                shape = CircleShape
                            )
                            .clickable { skinTone = idx }
                    )
                }
            }

            // Hairstyles
            val hairNames = if (language == AppLanguage.FR) {
                listOf("Dégradé", "Tresses", "Afro", "Bandeau", "Coupe Pro")
            } else {
                listOf("Fade", "Braids", "Afro", "Bandana", "Pro Cut")
            }
            Text(
                text = if (language == AppLanguage.FR) "Coiffure" else "Hairstyle",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                hairNames.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = hairStyle == idx,
                        onClick = { hairStyle = idx },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Face expression
            Text(
                text = if (language == AppLanguage.FR) "Visage & Tenue de départ" else "Face & Starter Outfit",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (0..3).forEach { idx ->
                    FilterChip(
                        selected = faceStyle == idx,
                        onClick = { faceStyle = idx },
                        label = { Text("#${idx + 1}") },
                        modifier = Modifier.height(48.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                val (c1, _) = OutfitColors[outfitId] ?: Pair(EmeraldTactical, SunsetAmber)
                Surface(
                    color = c1.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, c1)
                ) {
                    Text(
                        text = if (language == AppLanguage.FR) "Tenue Mboa Offerte" else "Free Mboa Outfit",
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onConfirm(gender, skinTone, faceStyle, hairStyle, outfitId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("finish_character_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical)
            ) {
                Text(
                    text = if (language == AppLanguage.FR) "ENTRER DANS LE LOBBY" else "ENTER LOBBY",
                    color = ObsidianBg,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
