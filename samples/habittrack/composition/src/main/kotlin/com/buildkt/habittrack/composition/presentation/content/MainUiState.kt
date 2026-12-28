package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.habittrack.domain.AppSettings

data class MainUiState(
    /** `null` until they're read. The app shows nothing until then, or it could flash in the wrong theme. */
    val settings: AppSettings? = null,
    /** The tab on screen, or `null` on any other screen, which has no bottom bar. */
    val selectedTab: MainTab? = null,
)

enum class MainTab { TODAY, PROGRESS, HABITS }
