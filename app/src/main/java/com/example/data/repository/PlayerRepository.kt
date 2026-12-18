package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.FriendLink
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.MatchInvite
import com.example.data.model.PlayerProfile
import com.example.data.model.PrivateRoom
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class PlayerRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    suspend fun fetchProfile(deviceId: String): Result<PlayerProfile?> {
        val path = "players/$deviceId"
        return try {
            val snap = db.collection("players").document(deviceId).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path, deviceId)
            Result.failure(e)
        }
    }

    fun observeProfile(deviceId: String): Flow<PlayerProfile?> {
        val path = "players/$deviceId"
        return db.collection("players").document(deviceId)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.GET, path, deviceId)
                throw error
            }
    }

    suspend fun createNewPlayerProfile(
        deviceId: String,
        pseudo: String,
        gender: String,
        skinToneIndex: Int,
        faceStyleIndex: Int,
        hairStyleIndex: Int,
        equippedOutfitId: String
    ): Result<PlayerProfile> {
        val cleanPseudo = pseudo.trim().take(20).ifBlank { "Joueur237" }
        val friendCode = generateUniqueFriendCode()
        val nowMs = System.currentTimeMillis()
        val path = "players/$deviceId"
        return try {
            val payload = mapOf(
                "deviceId" to deviceId,
                "pseudo" to cleanPseudo,
                "friendCode" to friendCode,
                "coins" to 500L,
                "diamonds" to 25L,
                "level" to 1L,
                "xp" to 0L,
                "kills" to 0L,
                "wins" to 0L,
                "matchesPlayed" to 0L,
                "lives" to 10L,
                "lastLifeEpochMs" to nowMs,
                "gender" to gender,
                "skinToneIndex" to skinToneIndex.toLong(),
                "faceStyleIndex" to faceStyleIndex.toLong(),
                "hairStyleIndex" to hairStyleIndex.toLong(),
                "equippedOutfitId" to equippedOutfitId,
                "equippedBagId" to "bag_starter",
                "equippedEmoteId" to "emote_victory",
                "ownedSkinIds" to listOf("outfit_starter", "bag_starter", "emote_victory"),
                "ownedWeaponIds" to listOf("pistol", "ak47"),
                "weaponLevels" to mapOf("pistol" to 1L, "ak47" to 1L),
                "battlePassXp" to 0L,
                "claimedPassTiers" to emptyList<String>(),
                "claimedMailIds" to emptyList<String>(),
                "clanName" to "",
                "consentAccepted" to true,
                "personalizedAdsConsent" to true,
                "online" to true,
                "country" to "Cameroun",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(db.collection("players").document(deviceId), payload)
            batch.set(
                db.collection("friend_codes").document(friendCode),
                mapOf(
                    "code" to friendCode,
                    "deviceId" to deviceId,
                    "pseudo" to cleanPseudo,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            val created = PlayerProfile(
                deviceId = deviceId,
                pseudo = cleanPseudo,
                friendCode = friendCode,
                coins = 500L,
                diamonds = 25L,
                lives = 10L,
                lastLifeEpochMs = nowMs,
                gender = gender,
                skinToneIndex = skinToneIndex.toLong(),
                faceStyleIndex = faceStyleIndex.toLong(),
                hairStyleIndex = hairStyleIndex.toLong(),
                equippedOutfitId = equippedOutfitId,
                consentAccepted = true
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, deviceId)
            Result.failure(e)
        }
    }

    suspend fun ensureFriendCodeRegistered(profile: PlayerProfile) {
        if (profile.friendCode.isBlank()) return
        try {
            val codeRef = db.collection("friend_codes").document(profile.friendCode)
            val snap = codeRef.get().await()
            if (!snap.exists()) {
                codeRef.set(
                    mapOf(
                        "code" to profile.friendCode,
                        "deviceId" to profile.deviceId,
                        "pseudo" to profile.pseudo,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (_: Exception) {
        }
    }

    suspend fun updatePlayerFields(deviceId: String, fields: Map<String, Any>): Result<Unit> {
        val path = "players/$deviceId"
        return try {
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("players").document(deviceId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, deviceId)
            Result.failure(e)
        }
    }

    suspend fun deletePlayerAccount(deviceId: String, friendCode: String): Result<Unit> {
        val path = "players/$deviceId"
        return try {
            val friendsSnap = db.collection("players").document(deviceId).collection("friends").get().await()
            val batch = db.batch()
            for (doc in friendsSnap.documents) {
                batch.delete(doc.reference)
            }
            if (friendCode.isNotBlank()) {
                batch.delete(db.collection("friend_codes").document(friendCode))
            }
            batch.delete(db.collection("players").document(deviceId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, deviceId)
            Result.failure(e)
        }
    }

    // --- FRIEND CODE SYSTEM ---

    fun observeFriends(deviceId: String): Flow<List<FriendLink>> {
        val path = "players/$deviceId/friends"
        return db.collection("players").document(deviceId).collection("friends")
            .snapshots()
            .map { snap ->
                snap.toObjects(FriendLink::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.online }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, path, deviceId)
                throw error
            }
    }

    suspend fun addFriendByCode(myProfile: PlayerProfile, rawCode: String): Result<FriendLink> {
        val code = rawCode.trim().uppercase()
        if (code.length < 6) {
            return Result.failure(IllegalArgumentException("Code ami invalide"))
        }
        if (code == myProfile.friendCode) {
            return Result.failure(IllegalArgumentException("Tu ne peux pas ajouter ton propre code"))
        }
        val path = "friend_codes/$code"
        return try {
            val codeSnap = db.collection("friend_codes").document(code).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalStateException("Aucun joueur trouvé avec le code $code"))
            }
            val targetDeviceId = codeSnap.getString("deviceId").orEmpty()
            val targetPseudo = codeSnap.getString("pseudo").orEmpty().ifBlank { "Joueur237" }
            if (targetDeviceId.isBlank() || targetDeviceId == myProfile.deviceId) {
                return Result.failure(IllegalStateException("Code ami invalide"))
            }

            val targetOnline = try {
                db.collection("players").document(targetDeviceId).get().await()
                    .getBoolean("online") ?: true
            } catch (_: Exception) {
                true
            }

            val batch = db.batch()
            // Add target to my friend list
            batch.set(
                db.collection("players").document(myProfile.deviceId)
                    .collection("friends").document(targetDeviceId),
                mapOf(
                    "friendDeviceId" to targetDeviceId,
                    "pseudo" to targetPseudo,
                    "friendCode" to code,
                    "online" to targetOnline,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            // Mutual link: add me to friend's list automatically
            batch.set(
                db.collection("players").document(targetDeviceId)
                    .collection("friends").document(myProfile.deviceId),
                mapOf(
                    "friendDeviceId" to myProfile.deviceId,
                    "pseudo" to myProfile.pseudo,
                    "friendCode" to myProfile.friendCode,
                    "online" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(
                FriendLink(
                    friendDeviceId = targetDeviceId,
                    pseudo = targetPseudo,
                    friendCode = code,
                    online = targetOnline
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, myProfile.deviceId)
            Result.failure(e)
        }
    }

    // --- MATCH INVITATIONS ---

    fun observeIncomingInvites(deviceId: String): Flow<List<MatchInvite>> {
        val path = "match_invites"
        return db.collection("match_invites")
            .whereEqualTo("toDeviceId", deviceId)
            .whereEqualTo("status", "pending")
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(MatchInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = doc.id)
                }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, path, deviceId)
                throw error
            }
    }

    suspend fun sendMatchInvite(
        fromProfile: PlayerProfile,
        toDeviceId: String,
        mode: GameMode,
        cityId: String,
        roomCode: String
    ): Result<Unit> {
        val inviteId = "inv_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
        val path = "match_invites/$inviteId"
        return try {
            val mappedMode = when (mode) {
                GameMode.DUO -> "DUO"
                GameMode.SQUAD -> "SQUAD"
                else -> "PRIVATE"
            }
            db.collection("match_invites").document(inviteId).set(
                mapOf(
                    "fromDeviceId" to fromProfile.deviceId,
                    "fromPseudo" to fromProfile.pseudo,
                    "toDeviceId" to toDeviceId,
                    "mode" to mappedMode,
                    "cityId" to cityId,
                    "roomCode" to roomCode,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, fromProfile.deviceId)
            Result.failure(e)
        }
    }

    suspend fun respondToInvite(inviteId: String, accept: Boolean, deviceId: String): Result<Unit> {
        val path = "match_invites/$inviteId"
        return try {
            db.collection("match_invites").document(inviteId).update(
                mapOf(
                    "status" to if (accept) "accepted" else "declined",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, deviceId)
            Result.failure(e)
        }
    }

    // --- MATCHMAKING & PRIVATE ROOMS ---

    suspend fun joinPublicMatchmakingTicket(
        profile: PlayerProfile,
        mode: GameMode,
        selectedCityId: String
    ): Result<String> {
        val ticketId = "t_${profile.deviceId.take(40)}"
        val path = "matchmaking_queue/$ticketId"
        val mappedMode = when (mode) {
            GameMode.DUO -> "DUO"
            GameMode.SQUAD -> "SQUAD"
            else -> "SOLO"
        }
        return try {
            // Check if another player is searching right now in same mode
            val existingSnap = db.collection("matchmaking_queue")
                .whereEqualTo("mode", mappedMode)
                .whereEqualTo("status", "searching")
                .limit(5)
                .get()
                .await()

            val peer = existingSnap.documents.firstOrNull {
                it.getString("deviceId") != profile.deviceId
            }
            val matchId = peer?.getString("matchId") ?: "m_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
            val cityId = peer?.getString("cityId") ?: selectedCityId

            db.collection("matchmaking_queue").document(ticketId).set(
                mapOf(
                    "deviceId" to profile.deviceId,
                    "pseudo" to profile.pseudo,
                    "mode" to mappedMode,
                    "matchId" to matchId,
                    "cityId" to cityId,
                    "status" to "searching",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(cityId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, profile.deviceId)
            Result.success(selectedCityId)
        }
    }

    suspend fun leaveMatchmakingTicket(deviceId: String) {
        try {
            db.collection("matchmaking_queue").document("t_${deviceId.take(40)}").delete().await()
        } catch (_: Exception) {
        }
    }

    suspend fun createOrUpdatePrivateRoom(
        hostProfile: PlayerProfile,
        cityId: String,
        maxPlayers: Int,
        mode: GameMode
    ): Result<PrivateRoom> {
        val roomCode = "RM-${Random.nextInt(1000, 9999)}"
        val path = "private_rooms/$roomCode"
        return try {
            val mappedMode = when (mode) {
                GameMode.SOLO -> "SOLO"
                GameMode.DUO -> "DUO"
                GameMode.SQUAD -> "SQUAD"
                GameMode.PRIVATE -> "PRIVATE"
            }
            db.collection("private_rooms").document(roomCode).set(
                mapOf(
                    "roomCode" to roomCode,
                    "hostDeviceId" to hostProfile.deviceId,
                    "hostPseudo" to hostProfile.pseudo,
                    "cityId" to cityId,
                    "maxPlayers" to maxPlayers.toLong(),
                    "mode" to mappedMode,
                    "memberIds" to listOf(hostProfile.deviceId),
                    "status" to "waiting",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(
                PrivateRoom(
                    roomCode = roomCode,
                    hostDeviceId = hostProfile.deviceId,
                    hostPseudo = hostProfile.pseudo,
                    cityId = cityId,
                    maxPlayers = maxPlayers.toLong(),
                    mode = mappedMode,
                    memberIds = listOf(hostProfile.deviceId),
                    status = "waiting"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, hostProfile.deviceId)
            Result.failure(e)
        }
    }

    // --- LEADERBOARD & SUPPORT ---

    suspend fun fetchLeaderboard(deviceId: String): Result<List<PlayerProfile>> {
        val path = "players"
        return try {
            val snap = db.collection("players")
                .orderBy("wins", Query.Direction.DESCENDING)
                .limit(25)
                .get()
                .await()
            val list = snap.toObjects(
                PlayerProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path, deviceId)
            Result.failure(e)
        }
    }

    suspend fun submitSupportReport(
        reporterDeviceId: String,
        reportedPseudo: String,
        reason: String,
        description: String
    ): Result<Unit> {
        val reportId = "rep_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
        val path = "support_reports/$reportId"
        return try {
            db.collection("support_reports").document(reportId).set(
                mapOf(
                    "reporterDeviceId" to reporterDeviceId,
                    "reportedPseudo" to reportedPseudo.trim().take(40).ifBlank { "Général" },
                    "reason" to reason.trim().take(64).ifBlank { "Autre" },
                    "description" to description.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, reporterDeviceId)
            Result.failure(e)
        }
    }

    private fun generateUniqueFriendCode(): String {
        val digits = Random.nextInt(1000, 9999)
        val letters = ('A'..'Z')
        val l1 = letters.random()
        val l2 = letters.random()
        return "DZ-$digits-$l1$l2"
    }
}
