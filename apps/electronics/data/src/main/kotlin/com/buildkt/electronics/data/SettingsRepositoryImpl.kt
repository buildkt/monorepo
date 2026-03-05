package com.buildkt.electronics.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.ThemeMode
import com.buildkt.electronics.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings_prefs")

class SettingsRepositoryImpl(
    private val context: Context,
) : SettingsRepository {

    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val languageKey = stringPreferencesKey("language")

    override fun observeThemeMode(): Flow<ThemeMode> =
        context.settingsDataStore.data.map { prefs ->
            val value = prefs[themeModeKey]
            value?.let { ThemeMode.valueOf(it) } ?: ThemeMode.Auto
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    override fun observeLanguage(): Flow<Language> =
        context.settingsDataStore.data.map { prefs ->
            val value = prefs[languageKey]
            value?.let { Language.valueOf(it) } ?: Language.DeviceDefault
        }

    override suspend fun setLanguage(language: Language) {
        context.settingsDataStore.edit { prefs ->
            prefs[languageKey] = language.name
        }
    }
}
