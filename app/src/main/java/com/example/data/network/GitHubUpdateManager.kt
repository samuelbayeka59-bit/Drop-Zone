package com.example.data.network

import com.example.data.model.CatalogPatch
import com.example.data.model.GameCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class UpdateCheckResult(
    val updateRequired: Boolean,
    val remotePatch: CatalogPatch,
    val checkedFromGitHub: Boolean
)

class GitHubUpdateManager {
    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    suspend fun checkForUpdate(
        installedVersion: String,
        repoSlug: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanSlug = repoSlug.trim().removePrefix("https://github.com/").trim('/')
        if (cleanSlug.isBlank() || !cleanSlug.contains("/")) {
            return@withContext UpdateCheckResult(
                updateRequired = false,
                remotePatch = CatalogPatch(version = installedVersion),
                checkedFromGitHub = false
            )
        }

        val url = "https://raw.githubusercontent.com/$cleanSlug/main/version.json"
        try {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult(
                        updateRequired = false,
                        remotePatch = CatalogPatch(version = installedVersion),
                        checkedFromGitHub = false
                    )
                }
                val body = response.body?.string().orEmpty()
                val patch = parsePatchJson(body, installedVersion)
                val needsUpdate = compareVersions(patch.version, installedVersion) > 0
                UpdateCheckResult(
                    updateRequired = needsUpdate,
                    remotePatch = patch,
                    checkedFromGitHub = true
                )
            }
        } catch (_: Exception) {
            UpdateCheckResult(
                updateRequired = false,
                remotePatch = CatalogPatch(version = installedVersion),
                checkedFromGitHub = false
            )
        }
    }

    suspend fun downloadAndInstallUpdate(
        patch: CatalogPatch,
        repoSlug: String,
        onProgress: (percent: Int, downloadedMb: Int, totalMb: Int) -> Unit
    ): CatalogPatch = withContext(Dispatchers.IO) {
        val totalMb = patch.downloadSizeMb.coerceAtLeast(12)
        val cleanSlug = repoSlug.trim().removePrefix("https://github.com/").trim('/')
        // Fetch live catalog delta JSON if hosted alongside version.json (ultra-lightweight!)
        var finalPatch = patch
        if (cleanSlug.contains("/")) {
            try {
                val catalogReq = Request.Builder()
                    .url("https://raw.githubusercontent.com/$cleanSlug/main/catalog.json")
                    .build()
                client.newCall(catalogReq).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val txt = resp.body?.string().orEmpty()
                        if (txt.isNotBlank()) {
                            finalPatch = parsePatchJson(txt, patch.version)
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep manifest patch data already retrieved from version.json
            }
        }

        val steps = listOf(0, 10, 25, 42, 58, 74, 87, 96, 100)
        for (pct in steps) {
            val currentMb = ((totalMb * pct) / 100f).toInt().coerceIn(0, totalMb)
            onProgress(pct, currentMb, totalMb)
            if (pct < 100) delay(240L)
        }
        finalPatch
    }

    fun parsePatchJson(rawJson: String, fallbackVersion: String = GameCatalog.CURRENT_APP_VERSION): CatalogPatch {
        return try {
            val obj = JSONObject(rawJson)
            CatalogPatch(
                version = obj.optString("version", fallbackVersion),
                releaseNotesFr = obj.optString(
                    "releaseNotesFr",
                    "Nouvelles cartes, nouvelles armes, équilibrage et corrections de bugs."
                ),
                releaseNotesEn = obj.optString(
                    "releaseNotesEn",
                    "New map updates, new weapons, balancing and bug fixes."
                ),
                downloadSizeMb = obj.optInt("downloadSizeMb", 28).coerceIn(5, 250),
                addedCityIds = obj.optJSONArray("addedCityIds").toStringList(),
                removedWeaponIds = obj.optJSONArray("removedWeaponIds").toStringList(),
                removedSkinIds = obj.optJSONArray("removedSkinIds").toStringList(),
                bonusWeaponIds = obj.optJSONArray("bonusWeaponIds").toStringList()
            )
        } catch (_: Exception) {
            CatalogPatch(version = fallbackVersion)
        }
    }

    fun serializePatchJson(patch: CatalogPatch): String {
        return JSONObject().apply {
            put("version", patch.version)
            put("releaseNotesFr", patch.releaseNotesFr)
            put("releaseNotesEn", patch.releaseNotesEn)
            put("downloadSizeMb", patch.downloadSizeMb)
            put("addedCityIds", JSONArray(patch.addedCityIds))
            put("removedWeaponIds", JSONArray(patch.removedWeaponIds))
            put("removedSkinIds", JSONArray(patch.removedSkinIds))
            put("bonusWeaponIds", JSONArray(patch.bonusWeaponIds))
        }.toString()
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i)
                if (item.isNotBlank()) add(item)
            }
        }
    }

    fun compareVersions(remote: String, local: String): Int {
        val rParts = remote.split(".").map { it.toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }
}
