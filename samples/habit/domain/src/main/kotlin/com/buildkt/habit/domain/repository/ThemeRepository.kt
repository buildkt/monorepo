package com.buildkt.habit.domain.repository

import kotlinx.coroutines.flow.Flow

enum class ThemeMode {
    Light,
    Dark,
    Auto,
}

interface ThemeRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
