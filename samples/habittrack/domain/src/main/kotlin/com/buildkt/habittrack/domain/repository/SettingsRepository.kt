package com.buildkt.habittrack.domain.repository

import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    /** The current settings and every change. A setting that can't be read has its default value. */
    fun observe(): Flow<AppSettings>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setThemePalette(palette: ThemePalette)
}
