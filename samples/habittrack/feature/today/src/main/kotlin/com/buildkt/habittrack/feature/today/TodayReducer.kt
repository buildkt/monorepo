package com.buildkt.habittrack.feature.today

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val TodayReducer: Reducer<TodayUiState, TodayIntent> = Reducer { state, _ -> state }
