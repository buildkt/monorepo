package com.buildkt.habittrack.data

import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.buildkt.habittrack.data.mapper.runDataCatching
import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import com.buildkt.habittrack.domain.repository.SettingsRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val ThemeModeKey = stringPreferencesKey("theme_mode")

private val ThemePaletteKey = stringPreferencesKey("theme_palette")

/** The settings in DataStore, each stored as its enum name. */
class SettingsRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) : SettingsRepository {

    override fun observe(): Flow<AppSettings> = dataStore.data
        // The app shows nothing until it has its settings: better the default theme than a blank screen
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toSettings() }
        .distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) = save(key = ThemeModeKey, value = mode)

    override suspend fun setThemePalette(palette: ThemePalette) = save(key = ThemePaletteKey, value = palette)

    private suspend fun save(key: Preferences.Key<String>, value: Enum<*>) {
        runDataCatching { dataStore.edit { it[key] = value.name } }
    }
}

/** A value that's missing, or that this version of the app or of Android doesn't know, is the default. */
private fun Preferences.toSettings(): AppSettings {
    val defaults = AppSettings()
    return AppSettings(
        themeMode = ThemeMode.entries.find { it.name == this[ThemeModeKey] } ?: defaults.themeMode,
        themePalette = ThemePalette.entries.find { it.name == this[ThemePaletteKey] && it.isSupported }
            ?: defaults.themePalette,
    )
}

/** A backup can restore the wallpaper colors onto an older phone, which doesn't have them. */
private val ThemePalette.isSupported: Boolean
    get() = this != ThemePalette.WALLPAPER || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
