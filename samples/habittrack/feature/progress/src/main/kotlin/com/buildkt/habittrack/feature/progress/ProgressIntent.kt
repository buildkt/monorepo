package com.buildkt.habittrack.feature.progress

import com.buildkt.habittrack.domain.AppError

sealed interface ProgressIntent {

    /**
     * Shows the week [weeksAgo] weeks before this one. Sent again for the same week when the user returns to the screen,
     * as today may have become another day.
     */
    data class WeekChanged(val weeksAgo: Int) : ProgressIntent

    sealed interface LoadResult : ProgressIntent {
        data class Success(val week: ProgressWeek) : LoadResult
        data class Failure(val error: AppError) : LoadResult
    }

    data class HabitSelected(val habitId: String) : ProgressIntent
}
