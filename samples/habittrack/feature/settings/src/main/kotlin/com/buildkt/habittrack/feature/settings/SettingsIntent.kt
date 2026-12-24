package com.buildkt.habittrack.feature.settings

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette

sealed interface SettingsIntent {

    data object Load : SettingsIntent

    /** The settings were read, or have changed. */
    data class SettingsLoaded(val settings: AppSettings) : SettingsIntent

    data class ModeSelected(val mode: ThemeMode) : SettingsIntent

    data class PaletteSelected(val palette: ThemePalette) : SettingsIntent

    data class SaveFailed(val error: AppError) : SettingsIntent

    data object SaveErrorDismissed : SettingsIntent

    data object NavigateBack : SettingsIntent
}
