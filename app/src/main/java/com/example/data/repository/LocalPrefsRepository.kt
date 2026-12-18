package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.GameCatalog
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dropZoneDataStore by preferencesDataStore(name = "dropzone_prefs")

class LocalPrefsRepository(private val context: Context) {
    private object Keys {
        val HAS_LOCAL_PROFILE = booleanPreferencesKey("has_local_profile")
        val INSTALLED_VERSION = stringPreferencesKey("installed_version")
        val CATALOG_PATCH_JSON = stringPreferencesKey("catalog_patch_json")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val GRAPHICS = stringPreferencesKey("graphics_quality")
        val AIM_SENS = floatPreferencesKey("aim_sensitivity")
        val CAM_SENS = floatPreferencesKey("camera_sensitivity")
        val LANGUAGE = stringPreferencesKey("language")
        val VIBRATIONS = booleanPreferencesKey("vibrations_enabled")
        val GITHUB_REPO = stringPreferencesKey("github_repo_slug")
        val UNITY_GAME_ID = stringPreferencesKey("unity_game_id")
    }

    val settingsFlow: Flow<GameSettings> = context.dropZoneDataStore.data.map { prefs ->
        GameSettings(
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            graphics = enumValues<GraphicsQuality>().firstOrNull {
                it.name == prefs[Keys.GRAPHICS]
            } ?: GraphicsQuality.MEDIUM,
            aimSensitivity = prefs[Keys.AIM_SENS] ?: 0.65f,
            cameraSensitivity = prefs[Keys.CAM_SENS] ?: 0.70f,
            language = enumValues<AppLanguage>().firstOrNull {
                it.name == prefs[Keys.LANGUAGE]
            } ?: AppLanguage.FR,
            vibrationsEnabled = prefs[Keys.VIBRATIONS] ?: true,
            githubRepoSlug = prefs[Keys.GITHUB_REPO] ?: "samuelbayeka/drop-zone-updates",
            unityGameId = prefs[Keys.UNITY_GAME_ID] ?: "UNITY_ANDROID_GAME_ID_PENDING"
        )
    }

    suspend fun hasLocalProfileFlag(): Boolean =
        context.dropZoneDataStore.data.first()[Keys.HAS_LOCAL_PROFILE] ?: false

    suspend fun setHasLocalProfileFlag(value: Boolean) {
        context.dropZoneDataStore.edit { it[Keys.HAS_LOCAL_PROFILE] = value }
    }

    suspend fun getInstalledVersion(): String =
        context.dropZoneDataStore.data.first()[Keys.INSTALLED_VERSION] ?: GameCatalog.CURRENT_APP_VERSION

    suspend fun getCatalogPatchJson(): String? =
        context.dropZoneDataStore.data.first()[Keys.CATALOG_PATCH_JSON]

    suspend fun saveInstalledPatch(version: String, patchJson: String) {
        context.dropZoneDataStore.edit {
            it[Keys.INSTALLED_VERSION] = version
            it[Keys.CATALOG_PATCH_JSON] = patchJson
        }
    }

    suspend fun saveSettings(settings: GameSettings) {
        context.dropZoneDataStore.edit {
            it[Keys.MUSIC_ENABLED] = settings.musicEnabled
            it[Keys.SFX_ENABLED] = settings.sfxEnabled
            it[Keys.GRAPHICS] = settings.graphics.name
            it[Keys.AIM_SENS] = settings.aimSensitivity
            it[Keys.CAM_SENS] = settings.cameraSensitivity
            it[Keys.LANGUAGE] = settings.language.name
            it[Keys.VIBRATIONS] = settings.vibrationsEnabled
            it[Keys.GITHUB_REPO] = settings.githubRepoSlug
            it[Keys.UNITY_GAME_ID] = settings.unityGameId
        }
    }
}
