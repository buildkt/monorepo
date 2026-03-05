package com.buildkt.electronics.domain.repository

import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun observeThemeMode(): Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    fun observeLanguage(): Flow<Language>

    suspend fun setLanguage(language: Language)
}
