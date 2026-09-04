package com.buildkt.habittracker.feature.habiteditor

sealed interface HabitEditorIntent {
    data class NameChanged(val name: String) : HabitEditorIntent
    data class UnitChanged(val unit: String) : HabitEditorIntent
    data class ColorChanged(val colorHex: String) : HabitEditorIntent
    data object Save : HabitEditorIntent
}
