package com.buildkt.habit.feature.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.buildkt.habit.domain.repository.LanguageRepository
import com.buildkt.habit.domain.repository.ThemeRepository
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.sideEffect
import kotlinx.coroutines.flow.map

fun observeThemeMode(repository: ThemeRepository) =
    observableSideEffect<SettingsUiState, SettingsIntent> {
        repository.themeMode.map { SettingsIntent.ThemeModeLoaded(mode = it) }
    }

fun saveThemeMode(repository: ThemeRepository) =
    sideEffect<SettingsUiState, SettingsIntent> { _, intent ->
        if (intent !is SettingsIntent.ThemeModeSelected) return@sideEffect null
        repository.setThemeMode(intent.mode)
        null
    }

fun observeLanguage(repository: LanguageRepository) =
    observableSideEffect<SettingsUiState, SettingsIntent> {
        repository.language.map { SettingsIntent.LanguageLoaded(language = it) }
    }

fun saveLanguage(repository: LanguageRepository) =
    sideEffect<SettingsUiState, SettingsIntent> { _, intent ->
        if (intent !is SettingsIntent.LanguageSelected) return@sideEffect null
        repository.setLanguage(intent.language)
        val languageCode = intent.language.code

        val localeList = when {
            languageCode != null -> LocaleListCompat.forLanguageTags(languageCode)
            else -> LocaleListCompat.getEmptyLocaleList()
        }
        AppCompatDelegate.setApplicationLocales(localeList)

        null
    }
