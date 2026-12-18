package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.data.model.AppLanguage
import com.example.data.model.CatalogPatch
import com.example.data.model.FriendLink
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.GameSettings
import com.example.data.model.MatchInvite
import com.example.data.model.MatchResultSummary
import com.example.data.model.PlayerProfile
import com.example.data.model.PrivateRoom
import com.example.data.network.DeviceIdProvider
import com.example.data.network.GitHubUpdateManager
import com.example.data.network.NetworkMonitor
import com.example.data.repository.LocalPrefsRepository
import com.example.data.repository.PlayerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    LOADING,
    UPDATE_BLOCKING,
    CONSENT,
    PSEUDO_SETUP,
    CHARACTER_CREATION,
    LOBBY,
    CHARACTER_SHOP,
    WEAPONS,
    BOUTIQUE,
    BATTLE_PASS,
    FRIENDS_CLAN,
    LEADERBOARD,
    MAILBOX,
    PRE_MATCH,
    IN_GAME,
    POST_MATCH,
    SETTINGS,
    LEGAL_DOC
}

data class UpdateUiState(
    val required: Boolean = false,
    val patch: CatalogPatch = CatalogPatch(),
    val isDownloading: Boolean = false,
    val progressPercent: Int = 0,
    val downloadedMb: Int = 0,
    val totalMb: Int = 28,
    val completed: Boolean = false
)

data class MatchmakingUiState(
    val isSearching: Boolean = false,
    val secondsElapsed: Int = 0,
    val selectedMode: GameMode = GameMode.SOLO,
    val selectedCityId: String = "douala",
    val selectedMaxPlayers: Int = 20,
    val activePrivateRoom: PrivateRoom? = null,
    val autoDestinationCountdown: Int = 0,
    val assignedCityId: String = "douala"
)

class DropZoneViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    val deviceId: String = DeviceIdProvider.getPersistentDeviceId(context)
    val networkMonitor = NetworkMonitor(context)
    private val prefsRepo = LocalPrefsRepository(context)
    private val playerRepo = PlayerRepository(context)
    private val updateManager = GitHubUpdateManager()
    val soundEffects = SoundEffects(context)

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
    val settings: StateFlow<GameSettings> = prefsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = GameSettings()
    )

    private val _currentScreen = MutableStateFlow(AppScreen.LOADING)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _loadingProgress = MutableStateFlow(0f)
    val loadingProgress: StateFlow<Float> = _loadingProgress.asStateFlow()

    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _catalogPatch = MutableStateFlow(CatalogPatch())
    val catalogPatch: StateFlow<CatalogPatch> = _catalogPatch.asStateFlow()

    private val _installedVersion = MutableStateFlow(GameCatalog.CURRENT_APP_VERSION)
    val installedVersion: StateFlow<String> = _installedVersion.asStateFlow()

    private val _playerProfile = MutableStateFlow<PlayerProfile?>(null)
    val playerProfile: StateFlow<PlayerProfile?> = _playerProfile.asStateFlow()

    private val _welcomeBackMessage = MutableStateFlow<String?>(null)
    val welcomeBackMessage: StateFlow<String?> = _welcomeBackMessage.asStateFlow()

    private val _friends = MutableStateFlow<List<FriendLink>>(emptyList())
    val friends: StateFlow<List<FriendLink>> = _friends.asStateFlow()

    private val _incomingInvites = MutableStateFlow<List<MatchInvite>>(emptyList())
    val incomingInvites: StateFlow<List<MatchInvite>> = _incomingInvites.asStateFlow()

    private val _leaderboard = MutableStateFlow<List<PlayerProfile>>(emptyList())
    val leaderboard: StateFlow<List<PlayerProfile>> = _leaderboard.asStateFlow()

    private val _matchmaking = MutableStateFlow(MatchmakingUiState())
    val matchmaking: StateFlow<MatchmakingUiState> = _matchmaking.asStateFlow()

    private val _lastMatchResult = MutableStateFlow<MatchResultSummary?>(null)
    val lastMatchResult: StateFlow<MatchResultSummary?> = _lastMatchResult.asStateFlow()

    private val _selectedLegalDocId = MutableStateFlow("privacy")
    val selectedLegalDocId: StateFlow<String> = _selectedLegalDocId.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Draft character setup
    var draftPseudo: String = ""
    var draftGender: String = "MALE"
    var draftSkinTone: Int = 2
    var draftFaceStyle: Int = 0
    var draftHairStyle: Int = 0
    var draftOutfitId: String = "outfit_starter"

    private var profileListenerJob: Job? = null
    private var friendsListenerJob: Job? = null
    private var invitesListenerJob: Job? = null
    private var matchmakingJob: Job? = null

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundEffects.sfxEnabled = s.sfxEnabled
                soundEffects.vibrationsEnabled = s.vibrationsEnabled
            }
        }
        startStartupSequence()
    }

    fun startStartupSequence() {
        viewModelScope.launch {
            _currentScreen.value = AppScreen.LOADING
            _loadingProgress.value = 0.15f

            val installedVer = prefsRepo.getInstalledVersion()
            _installedVersion.value = installedVer
            prefsRepo.getCatalogPatchJson()?.let { raw ->
                _catalogPatch.value = updateManager.parsePatchJson(raw, installedVer)
            }

            delay(350L)
            _loadingProgress.value = 0.45f

            // Check GitHub remote manifest for mandatory update
            val currentSettings = settings.value
            val updateCheck = updateManager.checkForUpdate(installedVer, currentSettings.githubRepoSlug)
            if (updateCheck.updateRequired) {
                _updateState.value = UpdateUiState(
                    required = true,
                    patch = updateCheck.remotePatch,
                    totalMb = updateCheck.remotePatch.downloadSizeMb
                )
                _currentScreen.value = AppScreen.UPDATE_BLOCKING
                return@launch
            }

            _loadingProgress.value = 0.78f
            // Fetch existing profile by persistent ANDROID_ID from Firebase
            val hadLocalFlag = prefsRepo.hasLocalProfileFlag()
            val remoteResult = playerRepo.fetchProfile(deviceId)
            val remoteProfile = remoteResult.getOrNull()

            _loadingProgress.value = 1f
            delay(250L)

            if (remoteProfile != null) {
                val refreshed = applyLifeRecharge(remoteProfile)
                _playerProfile.value = refreshed
                playerRepo.ensureFriendCodeRegistered(refreshed)
                startRealtimeListeners()
                if (!hadLocalFlag) {
                    // Reinstalled on same phone!
                    prefsRepo.setHasLocalProfileFlag(true)
                    _welcomeBackMessage.value = if (settings.value.language == AppLanguage.FR) {
                        "Bon retour ! On a retrouvé ta progression."
                    } else {
                        "Welcome back! Your progress was restored."
                    }
                }
                _currentScreen.value = if (refreshed.consentAccepted) AppScreen.LOBBY else AppScreen.CONSENT
            } else {
                _currentScreen.value = AppScreen.CONSENT
            }
        }
    }

    fun startUpdateDownload() {
        val state = _updateState.value
        if (state.isDownloading || state.completed) return
        viewModelScope.launch {
            _updateState.update { it.copy(isDownloading = true, progressPercent = 0) }
            val appliedPatch = updateManager.downloadAndInstallUpdate(
                patch = state.patch,
                repoSlug = settings.value.githubRepoSlug
            ) { pct, dlMb, totMb ->
                _updateState.update {
                    it.copy(
                        isDownloading = true,
                        progressPercent = pct,
                        downloadedMb = dlMb,
                        totalMb = totMb
                    )
                }
            }
            prefsRepo.saveInstalledPatch(
                version = appliedPatch.version,
                patchJson = updateManager.serializePatchJson(appliedPatch)
            )
            _installedVersion.value = appliedPatch.version
            _catalogPatch.value = appliedPatch
            _updateState.update {
                it.copy(isDownloading = false, progressPercent = 100, completed = true)
            }
        }
    }

    fun finishUpdateAndEnterGame() {
        _updateState.value = UpdateUiState()
        viewModelScope.launch {
            val remoteProfile = playerRepo.fetchProfile(deviceId).getOrNull()
            if (remoteProfile != null) {
                val refreshed = applyLifeRecharge(remoteProfile)
                _playerProfile.value = refreshed
                startRealtimeListeners()
                _currentScreen.value = AppScreen.LOBBY
            } else {
                _currentScreen.value = AppScreen.CONSENT
            }
        }
    }

    /**
     * Allows the developer/creator to preview the full blocking GitHub update experience anytime.
     */
    fun triggerTestUpdatePreview() {
        val nextVer = "1.1"
        val demoPatch = CatalogPatch(
            version = nextVer,
            releaseNotesFr = "Nouvelle arme M4-Cameroon, amélioration visuelle de Douala et corrections de bugs.",
            releaseNotesEn = "New M4-Cameroon rifle, Douala visual polish and bug fixes.",
            downloadSizeMb = 45,
            bonusWeaponIds = listOf("m4_237")
        )
        _updateState.value = UpdateUiState(
            required = true,
            patch = demoPatch,
            totalMb = 45
        )
        _currentScreen.value = AppScreen.UPDATE_BLOCKING
    }

    fun acceptConsent() {
        val existing = _playerProfile.value
        if (existing != null) {
            viewModelScope.launch {
                playerRepo.updatePlayerFields(deviceId, mapOf("consentAccepted" to true))
                _currentScreen.value = AppScreen.LOBBY
            }
        } else {
            _currentScreen.value = AppScreen.PSEUDO_SETUP
        }
    }

    fun submitPseudo(pseudo: String) {
        draftPseudo = pseudo.trim().take(20).ifBlank { "Lion237" }
        _currentScreen.value = AppScreen.CHARACTER_CREATION
    }

    fun finalizeCharacterCreation(
        gender: String,
        skinToneIndex: Int,
        faceStyleIndex: Int,
        hairStyleIndex: Int,
        outfitId: String
    ) {
        draftGender = gender
        draftSkinTone = skinToneIndex
        draftFaceStyle = faceStyleIndex
        draftHairStyle = hairStyleIndex
        draftOutfitId = outfitId

        viewModelScope.launch {
            val result = playerRepo.createNewPlayerProfile(
                deviceId = deviceId,
                pseudo = draftPseudo,
                gender = gender,
                skinToneIndex = skinToneIndex,
                faceStyleIndex = faceStyleIndex,
                hairStyleIndex = hairStyleIndex,
                equippedOutfitId = outfitId
            )
            result.onSuccess { created ->
                prefsRepo.setHasLocalProfileFlag(true)
                _playerProfile.value = created
                startRealtimeListeners()
                _currentScreen.value = AppScreen.LOBBY
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Erreur Firebase lors de la création")
            }
        }
    }

    private fun startRealtimeListeners() {
        profileListenerJob?.cancel()
        friendsListenerJob?.cancel()
        invitesListenerJob?.cancel()

        profileListenerJob = viewModelScope.launch {
            playerRepo.observeProfile(deviceId)
                .catch { /* logged in repo */ }
                .collect { profile ->
                    if (profile != null) {
                        _playerProfile.value = applyLifeRecharge(profile)
                    }
                }
        }
        friendsListenerJob = viewModelScope.launch {
            playerRepo.observeFriends(deviceId)
                .catch { }
                .collect { _friends.value = it }
        }
        invitesListenerJob = viewModelScope.launch {
            playerRepo.observeIncomingInvites(deviceId)
                .catch { }
                .collect { _incomingInvites.value = it }
        }
    }

    private fun applyLifeRecharge(profile: PlayerProfile): PlayerProfile {
        val now = System.currentTimeMillis()
        val last = if (profile.lastLifeEpochMs <= 0L) now else profile.lastLifeEpochMs
        if (profile.lives >= GameCatalog.MAX_LIVES) return profile
        val elapsed = (now - last).coerceAtLeast(0L)
        val recharged = (elapsed / GameCatalog.LIFE_RECHARGE_MS).toInt()
        if (recharged <= 0) return profile
        val newLives = (profile.lives + recharged).coerceAtMost(GameCatalog.MAX_LIVES.toLong())
        val newLast = last + recharged * GameCatalog.LIFE_RECHARGE_MS
        viewModelScope.launch {
            playerRepo.updatePlayerFields(
                deviceId,
                mapOf("lives" to newLives, "lastLifeEpochMs" to newLast)
            )
        }
        return profile.copy(lives = newLives, lastLifeEpochMs = newLast)
    }

    fun navigateTo(screen: AppScreen) {
        if (screen == AppScreen.LEADERBOARD) {
            refreshLeaderboard()
        }
        _currentScreen.value = screen
    }

    fun openLegalDoc(docId: String) {
        _selectedLegalDocId.value = docId
        _currentScreen.value = AppScreen.LEGAL_DOC
    }

    fun dismissWelcomeBack() {
        _welcomeBackMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun refreshLeaderboard() {
        viewModelScope.launch {
            playerRepo.fetchLeaderboard(deviceId).onSuccess { list ->
                _leaderboard.value = list
            }
        }
    }

    // --- SHOP, WEAPONS, CHARACTER, BATTLE PASS, MAIL ---

    fun updateCharacterAppearance(
        gender: String,
        skinToneIndex: Int,
        faceStyleIndex: Int,
        hairStyleIndex: Int
    ) {
        val p = _playerProfile.value ?: return
        viewModelScope.launch {
            val fields = mapOf(
                "gender" to gender,
                "skinToneIndex" to skinToneIndex.toLong(),
                "faceStyleIndex" to faceStyleIndex.toLong(),
                "hairStyleIndex" to hairStyleIndex.toLong()
            )
            _playerProfile.value = p.copy(
                gender = gender,
                skinToneIndex = skinToneIndex.toLong(),
                faceStyleIndex = faceStyleIndex.toLong(),
                hairStyleIndex = hairStyleIndex.toLong()
            )
            playerRepo.updatePlayerFields(deviceId, fields)
            showToast(if (settings.value.language == AppLanguage.FR) "Apparence enregistrée" else "Appearance saved")
        }
    }

    fun equipOrBuySkin(itemId: String, priceCoins: Long, priceDiamonds: Long, category: String) {
        val p = _playerProfile.value ?: return
        val owned = itemId in p.ownedSkinIds
        if (!owned) {
            if (p.coins < priceCoins || p.diamonds < priceDiamonds) {
                showToast(
                    if (settings.value.language == AppLanguage.FR) "Pièces ou diamants insuffisants !" else "Not enough coins or diamonds!"
                )
                return
            }
        }
        viewModelScope.launch {
            val newOwned = if (owned) p.ownedSkinIds else p.ownedSkinIds + itemId
            val newCoins = if (owned) p.coins else p.coins - priceCoins
            val newDiamonds = if (owned) p.diamonds else p.diamonds - priceDiamonds
            val fieldKey = when (category) {
                "BAG" -> "equippedBagId"
                "EMOTE" -> "equippedEmoteId"
                else -> "equippedOutfitId"
            }
            val updates = mapOf(
                "coins" to newCoins,
                "diamonds" to newDiamonds,
                "ownedSkinIds" to newOwned,
                fieldKey to itemId
            )
            playerRepo.updatePlayerFields(deviceId, updates)
            soundEffects.playLoot()
            showToast(if (settings.value.language == AppLanguage.FR) "Équipé avec succès !" else "Equipped!")
        }
    }

    fun buyOrUpgradeWeapon(weaponId: String) {
        val p = _playerProfile.value ?: return
        val spec = GameCatalog.activeWeapons(_catalogPatch.value).firstOrNull { it.id == weaponId } ?: return
        val owned = weaponId in p.ownedWeaponIds
        if (!owned) {
            if (p.coins < spec.unlockCoins || p.diamonds < spec.unlockDiamonds) {
                showToast(if (settings.value.language == AppLanguage.FR) "Fonds insuffisants pour débloquer ${spec.name}" else "Not enough funds to unlock ${spec.name}")
                return
            }
            viewModelScope.launch {
                val newLevels = p.weaponLevels.toMutableMap().apply { put(weaponId, 1L) }
                playerRepo.updatePlayerFields(
                    deviceId,
                    mapOf(
                        "coins" to (p.coins - spec.unlockCoins),
                        "diamonds" to (p.diamonds - spec.unlockDiamonds),
                        "ownedWeaponIds" to (p.ownedWeaponIds + weaponId),
                        "weaponLevels" to newLevels
                    )
                )
                soundEffects.playLoot()
                showToast("${spec.name} débloquée !")
            }
        } else {
            val currentLvl = p.weaponLevel(weaponId)
            if (currentLvl >= 10) {
                showToast("Niveau Max atteint !")
                return
            }
            val cost = spec.upgradeCostCoins(currentLvl)
            if (p.coins < cost) {
                showToast(if (settings.value.language == AppLanguage.FR) "Il faut $cost pièces pour améliorer" else "Need $cost coins to upgrade")
                return
            }
            viewModelScope.launch {
                val newLevels = p.weaponLevels.toMutableMap().apply { put(weaponId, (currentLvl + 1).toLong()) }
                playerRepo.updatePlayerFields(
                    deviceId,
                    mapOf(
                        "coins" to (p.coins - cost),
                        "weaponLevels" to newLevels
                    )
                )
                soundEffects.playLoot()
                showToast("${spec.name} → Niv. ${currentLvl + 1}")
            }
        }
    }

    fun buyLivesPackWithDiamonds() {
        val p = _playerProfile.value ?: return
        val cost = 25L
        if (p.diamonds < cost) {
            showToast(if (settings.value.language == AppLanguage.FR) "Il faut $cost diamants pour le pack +5 vies" else "Need $cost diamonds for +5 lives pack")
            return
        }
        viewModelScope.launch {
            val newLives = (p.lives + 5L).coerceAtMost(GameCatalog.MAX_LIVES.toLong())
            playerRepo.updatePlayerFields(
                deviceId,
                mapOf(
                    "diamonds" to (p.diamonds - cost),
                    "lives" to newLives,
                    "lastLifeEpochMs" to System.currentTimeMillis()
                )
            )
            soundEffects.playLoot()
            showToast("+5 Vies ajoutées !")
        }
    }

    fun claimBattlePassTier(tierNumber: Int) {
        val p = _playerProfile.value ?: return
        val tier = GameCatalog.passTiers.firstOrNull { it.tier == tierNumber } ?: return
        val tierKey = "tier_$tierNumber"
        if (tierKey in p.claimedPassTiers || p.battlePassXp < tier.requiredXp) return
        viewModelScope.launch {
            val newSkins = if (tier.skinId != null && tier.skinId !in p.ownedSkinIds) {
                p.ownedSkinIds + tier.skinId
            } else {
                p.ownedSkinIds
            }
            playerRepo.updatePlayerFields(
                deviceId,
                mapOf(
                    "coins" to (p.coins + tier.coins),
                    "diamonds" to (p.diamonds + tier.diamonds),
                    "ownedSkinIds" to newSkins,
                    "claimedPassTiers" to (p.claimedPassTiers + tierKey)
                )
            )
            soundEffects.playVictory()
            showToast("Récompense Palier $tierNumber réclamée !")
        }
    }

    fun claimMailGift(mailId: String) {
        val p = _playerProfile.value ?: return
        val gift = GameCatalog.mailGifts.firstOrNull { it.id == mailId } ?: return
        if (mailId in p.claimedMailIds) return
        viewModelScope.launch {
            playerRepo.updatePlayerFields(
                deviceId,
                mapOf(
                    "coins" to (p.coins + gift.coins),
                    "diamonds" to (p.diamonds + gift.diamonds),
                    "claimedMailIds" to (p.claimedMailIds + mailId)
                )
            )
            soundEffects.playLoot()
            showToast("+${gift.coins} Pièces, +${gift.diamonds} Diamants !")
        }
    }

    // --- REWARDED ADS ---

    fun grantRewardedAdBonus(purpose: com.example.ui.components.RewardedAdPurpose) {
        val p = _playerProfile.value ?: return
        viewModelScope.launch {
            when (purpose) {
                com.example.ui.components.RewardedAdPurpose.ADD_TWO_LIVES -> {
                    val newLives = (p.lives + 2L).coerceAtMost(GameCatalog.MAX_LIVES.toLong())
                    playerRepo.updatePlayerFields(deviceId, mapOf("lives" to newLives))
                    showToast("+2 Points de vie ajoutés !")
                }
                com.example.ui.components.RewardedAdPurpose.BONUS_COINS -> {
                    playerRepo.updatePlayerFields(deviceId, mapOf("coins" to (p.coins + 80L)))
                    showToast("+80 Pièces reçues !")
                }
                com.example.ui.components.RewardedAdPurpose.BONUS_DIAMONDS -> {
                    playerRepo.updatePlayerFields(deviceId, mapOf("diamonds" to (p.diamonds + 5L)))
                    showToast("+5 Diamants reçus !")
                }
                com.example.ui.components.RewardedAdPurpose.DOUBLE_MATCH_REWARDS -> {
                    val summary = _lastMatchResult.value ?: return@launch
                    if (!summary.rewardDoubled) {
                        playerRepo.updatePlayerFields(
                            deviceId,
                            mapOf(
                                "coins" to (p.coins + summary.coinsEarned),
                                "diamonds" to (p.diamonds + summary.diamondsEarned)
                            )
                        )
                        _lastMatchResult.value = summary.copy(
                            coinsEarned = summary.coinsEarned * 2,
                            diamondsEarned = summary.diamondsEarned * 2,
                            rewardDoubled = true
                        )
                        showToast("Récompenses doublées !")
                    }
                }
            }
            soundEffects.playLoot()
        }
    }

    // --- FRIENDS & CLAN ---

    fun addFriendByCode(code: String) {
        val p = _playerProfile.value ?: return
        viewModelScope.launch {
            playerRepo.addFriendByCode(p, code)
                .onSuccess { friend ->
                    soundEffects.playLoot()
                    showToast("${friend.pseudo} ajouté à tes amis !")
                }
                .onFailure { err ->
                    showToast(err.localizedMessage ?: "Code ami introuvable")
                }
        }
    }

    fun inviteFriend(friend: FriendLink) {
        val p = _playerProfile.value ?: return
        viewModelScope.launch {
            val room = _matchmaking.value.activePrivateRoom
            val code = room?.roomCode ?: p.friendCode
            val city = room?.cityId ?: _matchmaking.value.selectedCityId
            playerRepo.sendMatchInvite(p, friend.friendDeviceId, _matchmaking.value.selectedMode, city, code)
                .onSuccess { showToast("Invitation envoyée à ${friend.pseudo} !") }
                .onFailure { showToast("Impossible d'envoyer l'invitation") }
        }
    }

    fun respondToInvite(invite: MatchInvite, accept: Boolean) {
        viewModelScope.launch {
            playerRepo.respondToInvite(invite.id, accept, deviceId)
            if (accept) {
                val mode = when (invite.mode) {
                    "DUO" -> GameMode.DUO
                    "SQUAD" -> GameMode.SQUAD
                    else -> GameMode.PRIVATE
                }
                _matchmaking.update {
                    it.copy(
                        selectedMode = mode,
                        selectedCityId = invite.cityId,
                        assignedCityId = invite.cityId
                    )
                }
                _currentScreen.value = AppScreen.PRE_MATCH
            }
        }
    }

    fun createOrJoinClan(clanName: String) {
        val clean = clanName.trim().take(24)
        if (clean.length < 2) return
        viewModelScope.launch {
            playerRepo.updatePlayerFields(deviceId, mapOf("clanName" to clean))
            showToast("Clan « $clean » rejoint !")
        }
    }

    // --- MATCHMAKING & MATCH START / END ---

    fun selectMode(mode: GameMode) {
        _matchmaking.update { it.copy(selectedMode = mode) }
    }

    fun selectPrivateCity(cityId: String) {
        _matchmaking.update { it.copy(selectedCityId = cityId, assignedCityId = cityId) }
    }

    fun selectPrivateMaxPlayers(count: Int) {
        _matchmaking.update { it.copy(selectedMaxPlayers = count) }
    }

    fun createPrivateRoom() {
        val p = _playerProfile.value ?: return
        viewModelScope.launch {
            val state = _matchmaking.value
            playerRepo.createOrUpdatePrivateRoom(p, state.selectedCityId, state.selectedMaxPlayers, state.selectedMode)
                .onSuccess { room ->
                    _matchmaking.update { it.copy(activePrivateRoom = room, assignedCityId = room.cityId) }
                    showToast("Room ${room.roomCode} prête (${GameCatalog.cityById(room.cityId).name})")
                }
        }
    }

    fun startMatchmakingOrPrivateLaunch() {
        val p = _playerProfile.value ?: return
        if (p.lives <= 0L) {
            showToast(
                if (settings.value.language == AppLanguage.FR) {
                    "Plus de points de vie ! Regarde une pub (+2) ou achète un pack."
                } else {
                    "Out of lives! Watch an ad (+2) or get a pack in the Shop."
                }
            )
            return
        }

        matchmakingJob?.cancel()
        val state = _matchmaking.value
        if (state.selectedMode == GameMode.PRIVATE) {
            _matchmaking.update {
                it.copy(
                    isSearching = false,
                    assignedCityId = state.selectedCityId,
                    autoDestinationCountdown = 0
                )
            }
            _currentScreen.value = AppScreen.IN_GAME
            return
        }

        // Public Online Mode: pick a random Cameroon city automatically (weighted toward Douala on first match or random among all 10)
        val randomCity = GameCatalog.cities.random().id
        matchmakingJob = viewModelScope.launch {
            _matchmaking.update {
                it.copy(
                    isSearching = true,
                    secondsElapsed = 1,
                    assignedCityId = randomCity,
                    autoDestinationCountdown = 10
                )
            }
            val matchedCity = playerRepo.joinPublicMatchmakingTicket(p, state.selectedMode, randomCity)
                .getOrDefault(randomCity)
            _matchmaking.update { it.copy(assignedCityId = matchedCity) }

            for (sec in 1..10) {
                _matchmaking.update {
                    it.copy(secondsElapsed = sec, autoDestinationCountdown = 10 - sec)
                }
                delay(1000L)
            }
            playerRepo.leaveMatchmakingTicket(deviceId)
            _matchmaking.update { it.copy(isSearching = false) }
            _currentScreen.value = AppScreen.IN_GAME
        }
    }

    fun cancelMatchmaking() {
        matchmakingJob?.cancel()
        viewModelScope.launch { playerRepo.leaveMatchmakingTicket(deviceId) }
        _matchmaking.update { it.copy(isSearching = false, secondsElapsed = 0) }
    }

    fun onMatchFinished(summary: MatchResultSummary) {
        _lastMatchResult.value = summary
        _currentScreen.value = AppScreen.POST_MATCH
        val p = _playerProfile.value ?: return
        viewModelScope.launch {
            val newXp = p.xp + summary.xpEarned
            val newLevel = (1L + newXp / 400L).coerceAtLeast(p.level)
            val lifeDelta = if (summary.isVictory) 0L else -1L
            val newLives = (p.lives + lifeDelta).coerceIn(0L, GameCatalog.MAX_LIVES.toLong())
            val lastLifeTime = if (p.lives == GameCatalog.MAX_LIVES.toLong() && newLives < GameCatalog.MAX_LIVES.toLong()) {
                System.currentTimeMillis()
            } else {
                p.lastLifeEpochMs
            }

            playerRepo.updatePlayerFields(
                deviceId,
                mapOf(
                    "coins" to (p.coins + summary.coinsEarned),
                    "diamonds" to (p.diamonds + summary.diamondsEarned),
                    "xp" to newXp,
                    "level" to newLevel,
                    "kills" to (p.kills + summary.kills),
                    "wins" to (p.wins + if (summary.isVictory) 1L else 0L),
                    "matchesPlayed" to (p.matchesPlayed + 1L),
                    "lives" to newLives,
                    "lastLifeEpochMs" to lastLifeTime,
                    "battlePassXp" to (p.battlePassXp + 80L + summary.kills * 25L)
                )
            )
            if (summary.isVictory) soundEffects.playVictory()
        }
    }

    // --- SETTINGS & PRIVACY ---

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(settings.value)
        viewModelScope.launch { prefsRepo.saveSettings(next) }
    }

    fun setPersonalizedAdsConsent(enabled: Boolean) {
        viewModelScope.launch {
            playerRepo.updatePlayerFields(deviceId, mapOf("personalizedAdsConsent" to enabled))
            showToast(if (enabled) "Pubs personnalisées activées" else "Consentement pubs personnalisées retiré")
        }
    }

    fun submitSupportReport(reportedPseudo: String, reason: String, description: String) {
        viewModelScope.launch {
            playerRepo.submitSupportReport(deviceId, reportedPseudo, reason, description)
                .onSuccess {
                    showToast(if (settings.value.language == AppLanguage.FR) "Signalement envoyé !" else "Report submitted!")
                }
                .onFailure {
                    showToast("Erreur lors de l'envoi")
                }
        }
    }

    fun deleteAccountWithConfirmation(pseudoInput: String, onSuccess: () -> Unit) {
        val p = _playerProfile.value ?: return
        if (!pseudoInput.trim().equals(p.pseudo.trim(), ignoreCase = true)) {
            showToast(if (settings.value.language == AppLanguage.FR) "Le pseudo ne correspond pas !" else "Nickname does not match!")
            return
        }
        viewModelScope.launch {
            profileListenerJob?.cancel()
            friendsListenerJob?.cancel()
            invitesListenerJob?.cancel()
            playerRepo.deletePlayerAccount(deviceId, p.friendCode)
                .onSuccess {
                    prefsRepo.setHasLocalProfileFlag(false)
                    _playerProfile.value = null
                    _friends.value = emptyList()
                    _currentScreen.value = AppScreen.CONSENT
                    onSuccess()
                }
                .onFailure {
                    showToast("Suppression impossible pour le moment")
                }
        }
    }
}
