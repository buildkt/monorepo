package com.buildkt.habittrack.composition.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.buildkt.habittrack.composition.presentation.content.MainTab
import com.buildkt.habittrack.feature.habitlist.HabitListRoute
import com.buildkt.habittrack.feature.progress.ProgressRoute
import com.buildkt.habittrack.feature.today.TodayRoute
import com.buildkt.mvi.android.NavigationEvent

/** The tab whose screen this is, or `null` for any other screen. */
internal fun NavDestination.tab(): MainTab? = when {
    hasRoute<TodayRoute>() -> MainTab.TODAY
    hasRoute<ProgressRoute>() -> MainTab.PROGRESS
    hasRoute<HabitListRoute>() -> MainTab.HABITS
    else -> null
}

/** Opens this tab. Today stays below the other tabs, so going back from them leads there, and from there out. */
internal fun MainTab.navigationEvent(): NavigationEvent = when (this) {
    MainTab.TODAY -> NavigationEvent.PopUpTo(route = TodayRoute)
    MainTab.PROGRESS -> NavigationEvent.To(route = ProgressRoute, popUpToRoute = TodayRoute)
    MainTab.HABITS -> NavigationEvent.To(route = HabitListRoute, popUpToRoute = TodayRoute)
}
