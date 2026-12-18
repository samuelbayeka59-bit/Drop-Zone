package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val labelFr: String, val labelEn: String) {
    FR("fr", "Français", "French"),
    EN("en", "Anglais", "English")
}

enum class GraphicsQuality(val labelFr: String, val labelEn: String) {
    LOW("Bas", "Low"),
    MEDIUM("Moyen", "Medium"),
    ULTRA("Ultra", "Ultra")
}

enum class GameMode(val id: String, val labelFr: String, val labelEn: String, val teamSize: Int) {
    SOLO("SOLO", "Solo", "Solo", 1),
    DUO("DUO", "Duo (2v2)", "Duo (2v2)", 2),
    SQUAD("SQUAD", "Squad (4v4)", "Squad (4v4)", 4),
    PRIVATE("PRIVATE", "Room Privée", "Private Room", 1)
}

enum class Gender(val id: String, val labelFr: String, val labelEn: String) {
    MALE("MALE", "Homme", "Male"),
    FEMALE("FEMALE", "Femme", "Female")
}

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    val deviceId: String = "",
    val pseudo: String = "",
    val friendCode: String = "",
    val coins: Long = 500L,
    val diamonds: Long = 20L,
    val level: Long = 1L,
    val xp: Long = 0L,
    val kills: Long = 0L,
    val wins: Long = 0L,
    val matchesPlayed: Long = 0L,
    val lives: Long = 10L,
    val lastLifeEpochMs: Long = 0L,
    val gender: String = "MALE",
    val skinToneIndex: Long = 1L,
    val faceStyleIndex: Long = 0L,
    val hairStyleIndex: Long = 0L,
    val equippedOutfitId: String = "outfit_starter",
    val equippedBagId: String = "bag_starter",
    val equippedEmoteId: String = "emote_victory",
    val ownedSkinIds: List<String> = listOf("outfit_starter", "bag_starter", "emote_victory"),
    val ownedWeaponIds: List<String> = listOf("pistol", "ak47"),
    val weaponLevels: Map<String, Long> = mapOf("pistol" to 1L, "ak47" to 1L),
    val battlePassXp: Long = 0L,
    val claimedPassTiers: List<String> = emptyList(),
    val claimedMailIds: List<String> = emptyList(),
    val clanName: String = "",
    val consentAccepted: Boolean = false,
    val personalizedAdsConsent: Boolean = true,
    val online: Boolean = true,
    val country: String = "Cameroun",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun weaponLevel(weaponId: String): Int =
        (weaponLevels[weaponId] ?: 1L).toInt().coerceIn(1, 10)
}

@Keep
@IgnoreExtraProperties
data class FriendLink(
    val friendDeviceId: String = "",
    val pseudo: String = "",
    val friendCode: String = "",
    val online: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchInvite(
    val id: String = "",
    val fromDeviceId: String = "",
    val fromPseudo: String = "",
    val toDeviceId: String = "",
    val mode: String = "DUO",
    val cityId: String = "douala",
    val roomCode: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateRoom(
    val roomCode: String = "",
    val hostDeviceId: String = "",
    val hostPseudo: String = "",
    val cityId: String = "douala",
    val maxPlayers: Long = 20L,
    val mode: String = "PRIVATE",
    val memberIds: List<String> = emptyList(),
    val status: String = "waiting",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class GameSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val graphics: GraphicsQuality = GraphicsQuality.MEDIUM,
    val aimSensitivity: Float = 0.65f,
    val cameraSensitivity: Float = 0.70f,
    val language: AppLanguage = AppLanguage.FR,
    val vibrationsEnabled: Boolean = true,
    val githubRepoSlug: String = "samuelbayeka/drop-zone-updates",
    val unityGameId: String = "UNITY_ANDROID_GAME_ID_PENDING"
)

data class MatchResultSummary(
    val cityName: String,
    val mode: GameMode,
    val placement: Int,
    val totalPlayers: Int,
    val kills: Int,
    val damageDealt: Int,
    val survivalSeconds: Int,
    val coinsEarned: Int,
    val diamondsEarned: Int,
    val xpEarned: Int,
    val isVictory: Boolean,
    val teamAliveCount: Int,
    val rewardDoubled: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
