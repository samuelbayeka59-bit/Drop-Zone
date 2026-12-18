package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.PlayerProfile
import com.example.game.PostMatchScreen
import com.example.game.ThirdPersonGameScreen
import com.example.ui.components.NetworkBlockedOverlay
import com.example.ui.components.RewardedAdPurpose
import com.example.ui.components.RewardedVideoAdDialog
import com.example.ui.components.TopBannerAdBar
import com.example.ui.screens.BattlePassScreen
import com.example.ui.screens.BoutiqueScreen
import com.example.ui.screens.CharacterCreationScreen
import com.example.ui.screens.CharacterCustomizationScreen
import com.example.ui.screens.ConsentScreen
import com.example.ui.screens.FriendsClanScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MailboxScreen
import com.example.ui.screens.PreMatchScreen
import com.example.ui.screens.PseudoSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UpdateBlockingScreen
import com.example.ui.screens.WeaponsScreen
import com.example.ui.theme.DropZoneTheme
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.AppScreen
import com.example.viewmodel.DropZoneViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DropZoneTheme {
                DropZoneApp()
            }
        }
    }
}

@Composable
fun DropZoneApp(vm: DropZoneViewModel = viewModel()) {
    val isOnline by vm.isOnline.collectAsStateWithLifecycle()
    val screen by vm.currentScreen.collectAsStateWithLifecycle()
    val loadingProgress by vm.loadingProgress.collectAsStateWithLifecycle()
    val updateState by vm.updateState.collectAsStateWithLifecycle()
    val catalogPatch by vm.catalogPatch.collectAsStateWithLifecycle()
    val installedVersion by vm.installedVersion.collectAsStateWithLifecycle()
    val profile by vm.playerProfile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val friends by vm.friends.collectAsStateWithLifecycle()
    val invites by vm.incomingInvites.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
    val matchmaking by vm.matchmaking.collectAsStateWithLifecycle()
    val lastMatchResult by vm.lastMatchResult.collectAsStateWithLifecycle()
    val selectedLegalDocId by vm.selectedLegalDocId.collectAsStateWithLifecycle()
    val welcomeBackMsg by vm.welcomeBackMessage.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    var activeRewardedAd by remember { mutableStateOf<RewardedAdPurpose?>(null) }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2800L)
            vm.clearToast()
        }
    }

    val showTopBanner = screen !in setOf(
        AppScreen.LOADING,
        AppScreen.UPDATE_BLOCKING,
        AppScreen.CONSENT
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Persistent Top Ad Banner across Lobby, Shop, Character, AND entire Gameplay
            if (showTopBanner) {
                TopBannerAdBar(
                    unityGameId = settings.unityGameId,
                    personalizedAds = profile?.personalizedAdsConsent ?: true,
                    language = settings.language
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val activeProfile = profile ?: PlayerProfile(deviceId = vm.deviceId)

                when (screen) {
                    AppScreen.LOADING -> LoadingScreen(
                        progress = loadingProgress,
                        language = settings.language
                    )

                    AppScreen.UPDATE_BLOCKING -> UpdateBlockingScreen(
                        state = updateState,
                        language = settings.language,
                        onStartDownload = { vm.startUpdateDownload() },
                        onPlayAfterUpdate = { vm.finishUpdateAndEnterGame() }
                    )

                    AppScreen.CONSENT -> ConsentScreen(
                        language = settings.language,
                        onAccept = { vm.acceptConsent() },
                        onReadPolicy = { vm.openLegalDoc("privacy") }
                    )

                    AppScreen.PSEUDO_SETUP -> PseudoSetupScreen(
                        deviceId = vm.deviceId,
                        language = settings.language,
                        onContinue = { vm.submitPseudo(it) }
                    )

                    AppScreen.CHARACTER_CREATION -> CharacterCreationScreen(
                        pseudo = vm.draftPseudo,
                        language = settings.language,
                        onConfirm = { g, skin, face, hair, outfit ->
                            vm.finalizeCharacterCreation(g, skin, face, hair, outfit)
                        }
                    )

                    AppScreen.LOBBY -> LobbyScreen(
                        profile = activeProfile,
                        selectedMode = matchmaking.selectedMode,
                        incomingInvites = invites,
                        welcomeBackMessage = welcomeBackMsg,
                        installedVersion = installedVersion,
                        language = settings.language,
                        onDismissWelcomeBack = { vm.dismissWelcomeBack() },
                        onSelectMode = { vm.selectMode(it) },
                        onNavigate = { vm.navigateTo(it) },
                        onWatchRewardedLives = { activeRewardedAd = RewardedAdPurpose.ADD_TWO_LIVES },
                        onWatchNativeCoinsAd = { activeRewardedAd = RewardedAdPurpose.BONUS_COINS },
                        onRespondInvite = { inv, accept -> vm.respondToInvite(inv, accept) }
                    )

                    AppScreen.CHARACTER_SHOP -> CharacterCustomizationScreen(
                        profile = activeProfile,
                        catalogPatch = catalogPatch,
                        language = settings.language,
                        onUpdateAppearance = { g, s, f, h -> vm.updateCharacterAppearance(g, s, f, h) },
                        onEquipOrBuySkin = { id, c, d, cat -> vm.equipOrBuySkin(id, c, d, cat) },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.WEAPONS -> WeaponsScreen(
                        profile = activeProfile,
                        catalogPatch = catalogPatch,
                        language = settings.language,
                        onBuyOrUpgrade = { vm.buyOrUpgradeWeapon(it) },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.BOUTIQUE -> BoutiqueScreen(
                        profile = activeProfile,
                        catalogPatch = catalogPatch,
                        language = settings.language,
                        onEquipOrBuySkin = { id, c, d, cat -> vm.equipOrBuySkin(id, c, d, cat) },
                        onBuyLivesPack = { vm.buyLivesPackWithDiamonds() },
                        onTriggerRewardedAd = { activeRewardedAd = it },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.BATTLE_PASS -> BattlePassScreen(
                        profile = activeProfile,
                        language = settings.language,
                        onClaimTier = { vm.claimBattlePassTier(it) },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.FRIENDS_CLAN -> FriendsClanScreen(
                        profile = activeProfile,
                        friends = friends,
                        language = settings.language,
                        onAddFriendByCode = { vm.addFriendByCode(it) },
                        onInviteFriend = { vm.inviteFriend(it) },
                        onJoinClan = { vm.createOrJoinClan(it) },
                        onShowToast = { vm.showToast(it) },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.LEADERBOARD -> LeaderboardScreen(
                        profile = activeProfile,
                        players = leaderboard,
                        language = settings.language,
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.MAILBOX -> MailboxScreen(
                        profile = activeProfile,
                        language = settings.language,
                        onClaimMail = { vm.claimMailGift(it) },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.PRE_MATCH -> PreMatchScreen(
                        profile = activeProfile,
                        matchmaking = matchmaking,
                        language = settings.language,
                        onSelectMode = { vm.selectMode(it) },
                        onSelectPrivateCity = { vm.selectPrivateCity(it) },
                        onSelectPrivateMaxPlayers = { vm.selectPrivateMaxPlayers(it) },
                        onCreatePrivateRoom = { vm.createPrivateRoom() },
                        onStartMatch = { vm.startMatchmakingOrPrivateLaunch() },
                        onCancelSearch = { vm.cancelMatchmaking() },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.IN_GAME -> ThirdPersonGameScreen(
                        profile = activeProfile,
                        cityId = matchmaking.assignedCityId,
                        mode = matchmaking.selectedMode,
                        maxPlayers = matchmaking.selectedMaxPlayers,
                        catalogPatch = catalogPatch,
                        settings = settings,
                        soundEffects = vm.soundEffects,
                        onMatchFinished = { vm.onMatchFinished(it) },
                        onAbandonMatch = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.POST_MATCH -> {
                        val summary = lastMatchResult
                        if (summary != null) {
                            PostMatchScreen(
                                profile = activeProfile,
                                summary = summary,
                                language = settings.language,
                                onWatchDoubleRewardAd = {
                                    activeRewardedAd = RewardedAdPurpose.DOUBLE_MATCH_REWARDS
                                },
                                onBackToLobby = { vm.navigateTo(AppScreen.LOBBY) }
                            )
                        } else {
                            vm.navigateTo(AppScreen.LOBBY)
                        }
                    }

                    AppScreen.SETTINGS -> SettingsScreen(
                        profile = profile,
                        settings = settings,
                        installedVersion = installedVersion,
                        onUpdateSettings = { vm.updateSettings(it) },
                        onOpenLegalDoc = { vm.openLegalDoc(it) },
                        onSetPersonalizedAdsConsent = { vm.setPersonalizedAdsConsent(it) },
                        onSubmitReport = { p, r, d -> vm.submitSupportReport(p, r, d) },
                        onDeleteAccount = { pseudo -> vm.deleteAccountWithConfirmation(pseudo) {} },
                        onTriggerTestUpdate = { vm.triggerTestUpdatePreview() },
                        onShowToast = { vm.showToast(it) },
                        onBack = { vm.navigateTo(AppScreen.LOBBY) }
                    )

                    AppScreen.LEGAL_DOC -> LegalDocumentScreen(
                        docId = selectedLegalDocId,
                        language = settings.language,
                        onBack = {
                            if (profile == null) vm.navigateTo(AppScreen.CONSENT)
                            else vm.navigateTo(AppScreen.SETTINGS)
                        }
                    )
                }
            }
        }

        // Toast Feedback Banner
        toastMsg?.let { msg ->
            Surface(
                color = EmeraldTactical,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 84.dp, start = 20.dp, end = 20.dp)
            ) {
                Text(
                    text = msg,
                    color = ObsidianBg,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }

        // Rewarded Video Ad Dialog
        activeRewardedAd?.let { purpose ->
            RewardedVideoAdDialog(
                purpose = purpose,
                unityGameId = settings.unityGameId,
                language = settings.language,
                onCompleted = {
                    vm.grantRewardedAdBonus(purpose)
                    activeRewardedAd = null
                },
                onDismiss = { activeRewardedAd = null }
            )
        }

        // Mandatory Always-Online Gate ("Connexion internet requise")
        if (!isOnline) {
            NetworkBlockedOverlay(
                language = settings.language,
                onRetry = {
                    if (vm.networkMonitor.refresh() && screen == AppScreen.LOADING) {
                        vm.startStartupSequence()
                    }
                }
            )
        }
    }
}
