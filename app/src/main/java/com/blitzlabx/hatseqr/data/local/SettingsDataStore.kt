package com.blitzlabx.hatseqr.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.blitzlabx.hatseqr.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "haste_qr_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val BEEP_ENABLED = booleanPreferencesKey("beep_enabled")
        val AUTO_OPEN_URLS = booleanPreferencesKey("auto_open_urls")
        val SAVE_HISTORY = booleanPreferencesKey("save_history")
        val AUTO_COPY = booleanPreferencesKey("auto_copy")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            beepEnabled = prefs[Keys.BEEP_ENABLED] ?: false,
            autoOpenUrls = prefs[Keys.AUTO_OPEN_URLS] ?: false,
            saveHistory = prefs[Keys.SAVE_HISTORY] ?: true,
            autoCopy = prefs[Keys.AUTO_COPY] ?: false
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setBeepEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BEEP_ENABLED] = enabled }
    }

    suspend fun setAutoOpenUrls(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_OPEN_URLS] = enabled }
    }

    suspend fun setSaveHistory(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SAVE_HISTORY] = enabled }
    }

    suspend fun setAutoCopy(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_COPY] = enabled }
    }
}
