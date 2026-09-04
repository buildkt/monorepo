package com.buildkt.habittracker.composition.navigation

sealed class HabitTrackerRoute(val route: String) {
    data object Auth : HabitTrackerRoute(route = "habittracker/auth")
    data object HabitList : HabitTrackerRoute(route = "habittracker/habits")
    data object HabitDetail : HabitTrackerRoute(route = "habittracker/habit/{habitId}") {
        operator fun invoke(habitId: String) = "habittracker/habit/$habitId"
    }
    data object HabitEditor : HabitTrackerRoute(route = "habittracker/habit/edit/{habitId}") {
        operator fun invoke(habitId: String? = null) = "habittracker/habit/edit/${habitId ?: "new"}"
    }
    data object Profile : HabitTrackerRoute(route = "habittracker/profile")

    companion object {
        const val navGraphRoute = "habittracker"
    }
}
