package com.buildkt.habittracker.feature.habiteditor

import androidx.compose.runtime.Immutable

@Immutable
data class HabitEditorUiState(
    val name: String = "",
    val unit: String = "",
    val colorHex: String = "#FF0000",
    val isLoading: Boolean = false
)
