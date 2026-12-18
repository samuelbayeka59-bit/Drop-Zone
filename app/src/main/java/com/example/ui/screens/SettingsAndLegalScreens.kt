package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsQuality
import com.example.data.model.LegalTexts
import com.example.data.model.PlayerProfile
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElevatedSlateCard
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    profile: PlayerProfile?,
    settings: GameSettings,
    installedVersion: String,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onOpenLegalDoc: (String) -> Unit,
    onSetPersonalizedAdsConsent: (Boolean) -> Unit,
    onSubmitReport: (String, String, String) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onTriggerTestUpdate: () -> Unit,
    onShowToast: (String) -> Unit,
    onBack: () -> Unit
) {
    val lang = settings.language
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var showDataDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    var deletePseudoConfirm by remember { mutableStateOf("") }
    var reportPseudo by remember { mutableStateOf("") }
    var reportReason by remember { mutableStateOf("Triche / Hack") }
    var reportDesc by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (lang == AppLanguage.FR) "PARAMÈTRES" else "SETTINGS",
            profile = profile,
            onBack = onBack
        )

        // PART 1: GAME SETTINGS
        Text(
            text = if (lang == AppLanguage.FR) "PARTIE 1 — RÉGLAGES DU JEU" else "PART 1 — GAME SETTINGS",
            color = SunsetGold,
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            color = DeepSlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToggleRow(
                    label = if (lang == AppLanguage.FR) "Son : Musique" else "Sound: Music",
                    checked = settings.musicEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(musicEnabled = v) } }
                )
                ToggleRow(
                    label = if (lang == AppLanguage.FR) "Son : Effets" else "Sound: SFX",
                    checked = settings.sfxEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(sfxEnabled = v) } }
                )
                ToggleRow(
                    label = if (lang == AppLanguage.FR) "Vibrations" else "Vibrations",
                    checked = settings.vibrationsEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(vibrationsEnabled = v) } }
                )

                Text(
                    text = if (lang == AppLanguage.FR) "Graphisme" else "Graphics",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GraphicsQuality.entries.forEach { q ->
                        FilterChip(
                            selected = settings.graphics == q,
                            onClick = { onUpdateSettings { it.copy(graphics = q) } },
                            label = { Text(if (lang == AppLanguage.FR) q.labelFr else q.labelEn) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )
                    }
                }

                Text(
                    text = "${if (lang == AppLanguage.FR) "Sensibilité Visée" else "Aim Sensitivity"} : ${(settings.aimSensitivity * 100).toInt()}%",
                    color = TextPrimary
                )
                Slider(
                    value = settings.aimSensitivity,
                    onValueChange = { v -> onUpdateSettings { it.copy(aimSensitivity = v) } }
                )

                Text(
                    text = "${if (lang == AppLanguage.FR) "Sensibilité Caméra" else "Camera Sensitivity"} : ${(settings.cameraSensitivity * 100).toInt()}%",
                    color = TextPrimary
                )
                Slider(
                    value = settings.cameraSensitivity,
                    onValueChange = { v -> onUpdateSettings { it.copy(cameraSensitivity = v) } }
                )

                Text(
                    text = if (lang == AppLanguage.FR) "Langue" else "Language",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { l ->
                        FilterChip(
                            selected = settings.language == l,
                            onClick = { onUpdateSettings { it.copy(language = l) } },
                            label = { Text(if (lang == AppLanguage.FR) l.labelFr else l.labelEn) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Creator / GitHub / Unity Ads Config
        Surface(
            color = DeepSlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (lang == AppLanguage.FR) "DÉPLOIEMENT GITHUB & UNITY ADS" else "GITHUB UPDATES & UNITY ADS",
                    color = SunsetGold,
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedTextField(
                    value = settings.githubRepoSlug,
                    onValueChange = { v -> onUpdateSettings { it.copy(githubRepoSlug = v) } },
                    label = { Text("GitHub Repo (pseudo/depot)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = settings.unityGameId,
                    onValueChange = { v -> onUpdateSettings { it.copy(unityGameId = v) } },
                    label = { Text("Unity Ads Android Game ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onTriggerTestUpdate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_github_update_button")
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = SunsetAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == AppLanguage.FR) "Tester l'écran Mise à jour GitHub (v1.1)" else "Preview GitHub Update Screen (v1.1)",
                        color = SunsetAmber
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // PART 2: LEGAL & PRIVACY (ALL 12 ITEMS)
        Text(
            text = if (lang == AppLanguage.FR) "PARTIE 2 — LÉGAL & CONFIDENTIALITÉ" else "PART 2 — LEGAL & PRIVACY",
            color = SunsetGold,
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        val legalEntries = listOf(
            Triple("privacy", "1. Politique de Confidentialité", "1. Privacy Policy"),
            Triple("terms", "2. Conditions d'Utilisation / CGU", "2. Terms of Use"),
            Triple("mentions", "3. Mentions Légales", "3. Legal Notices"),
            Triple("cookies", "4. Politique des Cookies", "4. Cookie Policy"),
            Triple("data_mgmt", "5. Gestion des Données Personnelles", "5. Personal Data Management"),
            Triple("community", "6. Règles de la Communauté", "6. Community Rules"),
            Triple("report", "7. Signaler un joueur / un problème", "7. Report a Player / Issue"),
            Triple("support", "8. Contact & Support", "8. Contact & Support"),
            Triple("licenses", "9. Licences et Crédits", "9. Licenses & Credits"),
            Triple("age", "10. Informations sur l'Âge (12+)", "10. Age Information (12+)"),
            Triple("consent_info", "11. Consentement Pubs et Données", "11. Ads & Data Consent")
        )

        legalEntries.forEach { (id, titleFr, titleEn) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        when (id) {
                            "data_mgmt" -> showDataDialog = true
                            "report" -> showReportDialog = true
                            "support" -> showSupportDialog = true
                            "consent_info" -> showDataDialog = true
                            else -> onOpenLegalDoc(id)
                        }
                    }
                    .testTag("legal_btn_$id"),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (lang == AppLanguage.FR) titleFr else titleEn,
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = SunsetAmber
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "DROP ZONE - Version $installedVersion - © 2026 Tous droits réservés - Fait au Cameroun",
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
    }

    // 5 & 11: Personal Data Management Dialog
    if (showDataDialog && profile != null) {
        val jsonData = """
            {
              "deviceId": "${profile.deviceId}",
              "pseudo": "${profile.pseudo}",
              "friendCode": "${profile.friendCode}",
              "coins": ${profile.coins},
              "diamonds": ${profile.diamonds},
              "level": ${profile.level},
              "wins": ${profile.wins},
              "kills": ${profile.kills},
              "personalizedAdsConsent": ${profile.personalizedAdsConsent}
            }
        """.trimIndent()

        AlertDialog(
            onDismissRequest = { showDataDialog = false },
            containerColor = DeepSlateSurface,
            title = {
                Text(
                    if (lang == AppLanguage.FR) "Gestion des données personnelles" else "Personal Data Management",
                    color = SunsetGold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (lang == AppLanguage.FR) "Mes données liées à ce téléphone :" else "Data tied to this phone:",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(color = ElevatedSlateCard, shape = RoundedCornerShape(10.dp)) {
                        Text(jsonData, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
                    }
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(jsonData))
                            onShowToast(if (lang == AppLanguage.FR) "Données JSON copiées !" else "JSON data copied!")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber)
                    ) {
                        Text(if (lang == AppLanguage.FR) "Télécharger mes données (JSON)" else "Download my data (JSON)", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onSetPersonalizedAdsConsent(!profile.personalizedAdsConsent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (profile.personalizedAdsConsent) {
                                if (lang == AppLanguage.FR) "Retirer mon consentement pubs personnalisées" else "Withdraw personalized ads consent"
                            } else {
                                if (lang == AppLanguage.FR) "Réactiver pubs personnalisées" else "Enable personalized ads"
                            },
                            color = SunsetGold
                        )
                    }
                    Button(
                        onClick = {
                            showDataDialog = false
                            showDeleteDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerCrimson)
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (lang == AppLanguage.FR) "Supprimer mon compte et mes données" else "Delete my account & data",
                            color = TextPrimary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDataDialog = false }) {
                    Text("OK", color = SunsetAmber)
                }
            }
        )
    }

    // Account Deletion Confirmation with Pseudo
    if (showDeleteDialog && profile != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = DeepSlateSurface,
            title = { Text(if (lang == AppLanguage.FR) "Confirmer la suppression" else "Confirm deletion", color = DangerCrimson) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.FR) {
                            "Tape ton pseudo (${profile.pseudo}) pour supprimer définitivement ton ID d'appareil et toute ta progression de Firebase."
                        } else {
                            "Type your nickname (${profile.pseudo}) to permanently delete your device ID from Firebase."
                        },
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = deletePseudoConfirm,
                        onValueChange = { deletePseudoConfirm = it },
                        label = { Text(profile.pseudo) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAccount(deletePseudoConfirm)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCrimson)
                ) {
                    Text(if (lang == AppLanguage.FR) "SUPPRIMER" else "DELETE", color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(if (lang == AppLanguage.FR) "Annuler" else "Cancel", color = TextSecondary)
                }
            }
        )
    }

    // 7. Report Player / Problem Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = DeepSlateSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Report, contentDescription = null, tint = SunsetAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (lang == AppLanguage.FR) "Signaler" else "Report", color = SunsetGold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reportPseudo,
                        onValueChange = { reportPseudo = it },
                        label = { Text(if (lang == AppLanguage.FR) "Pseudo du joueur (ou Bug)" else "Player nickname (or Bug)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text(if (lang == AppLanguage.FR) "Raison" else "Reason") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = reportDesc,
                        onValueChange = { reportDesc = it },
                        label = { Text(if (lang == AppLanguage.FR) "Description" else "Description") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reportDesc.trim().length >= 3) {
                            onSubmitReport(reportPseudo, reportReason, reportDesc)
                            reportPseudo = ""
                            reportDesc = ""
                            showReportDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical)
                ) {
                    Text(if (lang == AppLanguage.FR) "ENVOYER" else "SEND", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text(if (lang == AppLanguage.FR) "Annuler" else "Cancel", color = TextSecondary)
                }
            }
        )
    }

    // 8. Contact & Support Dialog
    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = DeepSlateSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = SunsetAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Contact & Support", color = SunsetGold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Email : ${LegalTexts.SUPPORT_EMAIL}", color = TextPrimary)
                    Text("Site : ${LegalTexts.POLICY_WEB_URL}", color = TextSecondary, fontSize = 12.sp)
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${LegalTexts.SUPPORT_EMAIL}")))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber)
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = ObsidianBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Envoyer un Email", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LegalTexts.WHATSAPP_SUPPORT_URL)))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("WhatsApp Support", color = EmeraldTactical)
                    }
                    OutlinedButton(
                        onClick = {
                            showSupportDialog = false
                            showReportDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(if (lang == AppLanguage.FR) "Message au support" else "Message support", color = SunsetGold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text("OK", color = SunsetAmber)
                }
            }
        )
    }
}

@Composable
fun LegalDocumentScreen(
    docId: String,
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val doc = LegalTexts.documents.firstOrNull { it.id == docId } ?: LegalTexts.documents.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = TextPrimary)
            }
            Text(
                text = if (language == AppLanguage.FR) doc.titleFr else doc.titleEn,
                style = MaterialTheme.typography.headlineMedium,
                color = SunsetGold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = DeepSlateSurface,
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Text(
                text = if (language == AppLanguage.FR) doc.bodyFr else doc.bodyEn,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(18.dp)
            )
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
