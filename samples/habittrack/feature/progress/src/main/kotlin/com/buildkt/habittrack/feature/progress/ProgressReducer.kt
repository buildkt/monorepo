package com.buildkt.habittrack.feature.progress

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val ProgressReducer: Reducer<ProgressUiState, ProgressIntent> = Reducer { state, intent ->
    when (intent) {
        // There's nothing to show in the weeks to come
        is ProgressIntent.WeekChanged -> state.copy(weeksAgo = intent.weeksAgo.coerceAtLeast(0), loadError = null)

        is ProgressIntent.LoadResult.Success -> state.copy(week = intent.week, loadError = null)

        is ProgressIntent.LoadResult.Failure -> state.copy(loadError = intent.error)

        is ProgressIntent.HabitSelected -> state
    }
}
