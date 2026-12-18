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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.FriendLink
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.PlayerProfile
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElevatedSlateCard
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MatchmakingUiState

@Composable
fun FriendsClanScreen(
    profile: PlayerProfile,
    friends: List<FriendLink>,
    language: AppLanguage,
    onAddFriendByCode: (String) -> Unit,
    onInviteFriend: (FriendLink) -> Unit,
    onJoinClan: (String) -> Unit,
    onShowToast: (String) -> Unit,
    onBack: () -> Unit
) {
    var showAddPanel by remember { mutableStateOf(false) }
    var friendCodeInput by remember { mutableStateOf("") }
    var clanInput by remember { mutableStateOf(profile.clanName) }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = if (language == AppLanguage.FR) "AMIS & CLAN" else "FRIENDS & CLAN",
            profile = profile,
            onBack = onBack
        )

        // Add Friend Button (reveals both generated code + input box)
        Button(
            onClick = { showAddPanel = !showAddPanel },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("add_friend_toggle_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber)
        ) {
            Icon(Icons.Filled.GroupAdd, contentDescription = null, tint = ObsidianBg)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (language == AppLanguage.FR) "AJOUTER UN AMI" else "ADD A FRIEND",
                color = ObsidianBg,
                fontWeight = FontWeight.Bold
            )
        }

        if (showAddPanel) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = DeepSlateSurface,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (language == AppLanguage.FR) "Ton code à partager :" else "Your shareable code:",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSlateCard)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = profile.friendCode,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SunsetGold
                        )
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(profile.friendCode))
                            onShowToast(if (language == AppLanguage.FR) "Code copié : ${profile.friendCode}" else "Copied: ${profile.friendCode}")
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copier", tint = SunsetAmber)
                        }
                    }

                    OutlinedTextField(
                        value = friendCodeInput,
                        onValueChange = { friendCodeInput = it.uppercase() },
                        label = {
                            Text(if (language == AppLanguage.FR) "Entrer le code de ton ami" else "Enter your friend's code")
                        },
                        placeholder = { Text("DZ-4829-XY") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("friend_code_input")
                    )
                    Button(
                        onClick = {
                            onAddFriendByCode(friendCodeInput)
                            friendCodeInput = ""
                        },
                        enabled = friendCodeInput.trim().length >= 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("validate_friend_code_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldTactical)
                    ) {
                        Text(
                            text = if (language == AppLanguage.FR) "VALIDER LE CODE" else "VALIDATE CODE",
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Clan Box
        Surface(
            color = DeepSlateSurface,
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = SunsetGold)
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = clanInput,
                    onValueChange = { if (it.length <= 24) clanInput = it },
                    label = { Text(if (language == AppLanguage.FR) "Nom du Clan" else "Clan Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onJoinClan(clanInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElevatedSlateCard),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("OK", color = SunsetGold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (language == AppLanguage.FR) {
                "Mes amis (${friends.size}) — Touche un ami pour l'inviter"
            } else {
                "Friends (${friends.size}) — Tap a friend to invite"
            },
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (friends.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (language == AppLanguage.FR) {
                        "Aucun ami pour l'instant.\nAppuie sur AJOUTER UN AMI pour échanger vos codes !"
                    } else {
                        "No friends yet.\nTap ADD A FRIEND to exchange codes!"
                    },
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(friends, key = { it.friendDeviceId }) { friend ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onInviteFriend(friend) },
                        color = DeepSlateSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (friend.online) EmeraldTactical else TextSecondary)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(friend.pseudo, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${friend.friendCode} • ${if (friend.online) "En ligne" else "Hors ligne"}",
                                        color = if (friend.online) EmeraldTactical else TextSecondary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (language == AppLanguage.FR) "INVITER" else "INVITE",
                                    color = SunsetAmber,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.Send, contentDescription = null, tint = SunsetAmber, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PreMatchScreen(
    profile: PlayerProfile,
    matchmaking: MatchmakingUiState,
    language: AppLanguage,
    onSelectMode: (GameMode) -> Unit,
    onSelectPrivateCity: (String) -> Unit,
    onSelectPrivateMaxPlayers: (Int) -> Unit,
    onCreatePrivateRoom: () -> Unit,
    onStartMatch: () -> Unit,
    onCancelSearch: () -> Unit,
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
            title = if (language == AppLanguage.FR) "AVANT PARTIE" else "PRE-MATCH",
            profile = profile,
            onBack = {
                onCancelSearch()
                onBack()
            }
        )

        if (matchmaking.isSearching) {
            // 10-second public online matchmaking countdown
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                color = DeepSlateSurface,
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SunsetAmber)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val assignedCity = GameCatalog.cityById(matchmaking.assignedCityId)
                    Text(
                        text = if (language == AppLanguage.FR) {
                            "Prochaine destination : ${assignedCity.name}"
                        } else {
                            "Next destination: ${assignedCity.name}"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = SunsetGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = assignedCity.districts.joinToString(" • "),
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    CircularProgressIndicator(
                        color = SunsetAmber,
                        trackColor = BorderSubtle,
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 6.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (language == AppLanguage.FR) {
                            "Recherche de joueurs... ${matchmaking.secondsElapsed}s / 10s"
                        } else {
                            "Searching for players... ${matchmaking.secondsElapsed}s / 10s"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.FR) {
                            "Connexion au serveur temps réel (${matchmaking.selectedMode.labelFr})..."
                        } else {
                            "Connecting to live match (${matchmaking.selectedMode.labelEn})..."
                        },
                        color = EmeraldTactical,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = onCancelSearch,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (language == AppLanguage.FR) "ANNULER" else "CANCEL", color = DangerCrimson)
                    }
                }
            }
            return
        }

        // Mode Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GameMode.entries.forEach { mode ->
                FilterChip(
                    selected = matchmaking.selectedMode == mode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(if (language == AppLanguage.FR) mode.labelFr else mode.labelEn, maxLines = 1) },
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

        Spacer(modifier = Modifier.height(14.dp))

        if (matchmaking.selectedMode == GameMode.PRIVATE) {
            // Private Room with Friends: Creator picks from 10 Cameroon Cities + 10/20/30/50 players
            Text(
                text = if (language == AppLanguage.FR) "Choisis une ville du Cameroun :" else "Pick a Cameroon city:",
                style = MaterialTheme.typography.titleMedium,
                color = SunsetGold
            )
            Spacer(modifier = Modifier.height(8.dp))

            GameCatalog.cities.forEach { city ->
                val selected = matchmaking.selectedCityId == city.id
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectPrivateCity(city.id) },
                    color = if (selected) SunsetAmber.copy(alpha = 0.18f) else DeepSlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) SunsetAmber else BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(city.accentColor.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.LocationCity, contentDescription = null, tint = city.accentColor)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(city.name, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                            Text(city.districts.joinToString(", "), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (language == AppLanguage.FR) "Nombre de joueurs :" else "Player count:",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 30, 50).forEach { count ->
                    FilterChip(
                        selected = matchmaking.selectedMaxPlayers == count,
                        onClick = { onSelectPrivateMaxPlayers(count) },
                        label = { Text("$count") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onCreatePrivateRoom,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = matchmaking.activePrivateRoom?.let {
                        "Room active : ${it.roomCode} (${GameCatalog.cityById(it.cityId).name})"
                    } ?: if (language == AppLanguage.FR) "CRÉER LE CODE DE ROOM" else "CREATE ROOM CODE",
                    color = SunsetGold
                )
            }
        } else {
            // Public Online Mode: Auto city preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = DeepSlateSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column {
                    Box(modifier = Modifier.height(140.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cameroun_cities_collage),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.9f)))
                                )
                        )
                        Text(
                            text = if (language == AppLanguage.FR) {
                                "DESTINATION ALÉATOIRE • 10 VILLES DU CAMEROUN"
                            } else {
                                "RANDOM DESTINATION • 10 CAMEROON CITIES"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = SunsetGold,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.FR) {
                            "En partie publique, le serveur choisit automatiquement une des 10 villes (Douala, Yaoundé, Kribi, Limbe...) et recherche des adversaires pendant 10 secondes."
                        } else {
                            "In public mode, matchmaking picks one of the 10 cities automatically and searches for live opponents for 10 seconds."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onStartMatch,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_match_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral),
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = TextPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (language == AppLanguage.FR) "DÉMARRER" else "START MATCH",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
