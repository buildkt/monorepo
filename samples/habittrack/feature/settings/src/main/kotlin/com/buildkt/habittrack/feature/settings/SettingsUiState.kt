package com.buildkt.habittrack.feature.settings

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppSettings

data class SettingsUiState(
    /** `null` until they're read. */
    val settings: AppSettings? = null,
    /** Why the last choice couldn't be saved. */
    val saveError: AppError? = null,
)
