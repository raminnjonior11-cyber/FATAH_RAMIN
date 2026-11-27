package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fathSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "fath_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
    }

    val settingsFlow: Flow<GameSettings> = context.fathSettingsDataStore.data.map { prefs ->
        val qualityName = prefs[Keys.GRAPHICS_QUALITY] ?: GraphicsQuality.MEDIUM.name
        val quality = runCatching { GraphicsQuality.valueOf(qualityName) }
            .getOrDefault(GraphicsQuality.MEDIUM)
        val soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true
        val soundVolume = (prefs[Keys.SOUND_VOLUME] ?: 0.75f).coerceIn(0f, 1f)
        GameSettings(
            graphicsQuality = quality,
            soundEnabled = soundEnabled,
            soundVolume = soundVolume
        )
    }

    suspend fun setGraphicsQuality(quality: GraphicsQuality) {
        context.fathSettingsDataStore.edit { prefs ->
            prefs[Keys.GRAPHICS_QUALITY] = quality.name
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.fathSettingsDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.fathSettingsDataStore.edit { prefs ->
            prefs[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }
}
