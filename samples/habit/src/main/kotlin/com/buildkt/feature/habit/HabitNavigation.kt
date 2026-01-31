package com.buildkt.feature.habit

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.habit.data.HabitRepositoryImpl
import com.buildkt.feature.habit.domain.HabitRepository
import com.buildkt.feature.habit.presentation.addhabit.addHabitPane
import com.buildkt.feature.habit.presentation.addhabit.addHabitReducer
import com.buildkt.feature.habit.presentation.addhabit.loadCategories
import com.buildkt.feature.habit.presentation.addhabit.saveHabit
import com.buildkt.feature.habit.presentation.addhabit.addHabitValidateName
import com.buildkt.feature.habit.presentation.quickhabits.loadPredefinedHabits
import com.buildkt.feature.habit.presentation.quickhabits.quickHabitsPane
import com.buildkt.feature.habit.presentation.quickhabits.quickHabitsReducer
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigate
import com.buildkt.mvi.android.routeTo
import com.buildkt.mvi.android.showToast

fun NavGraphBuilder.habitFlowNavigation(
    navController: NavController,
    route: String,
    habitRepository: HabitRepository = HabitRepositoryImpl(),
) = navigation(
    route = route,
    startDestination = QUICK_HABITS_ROUTE,
) {
    quickHabitsPane(navController, route = QUICK_HABITS_ROUTE) {
        middlewares += LogMiddleware()
        reducer = quickHabitsReducer()

        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)
            paneLaunched = loadPredefinedHabits(repository = habitRepository)
            habitTypeFilterChanged = loadPredefinedHabits(repository = habitRepository)
            searchQueryChanged = loadPredefinedHabits(repository = habitRepository)
            createCustomHabit = routeTo { _, _ -> ADD_HABIT_ROUTE }
            predefinedHabitSelected = routeTo { _, _ -> ADD_HABIT_ROUTE }
        }
    }

    addHabitPane(navController, route = ADD_HABIT_ROUTE) {
        middlewares += LogMiddleware()
        reducer = addHabitReducer()

        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)
            paneLaunched = loadCategories(repository = habitRepository)
            nameChanged = addHabitValidateName
            saveHabit = saveHabit(repository = habitRepository)
            saveHabitResultSuccess = navigate(event = NavigationEvent.PopBack)
            saveHabitResultFailure = showToast(message = "Something went wrong. Please try again.")
        }
    }
}

const val HABIT_FLOW_ROUTE = "habits"

private const val QUICK_HABITS_ROUTE = "habits/quick"
private const val ADD_HABIT_ROUTE = "habits/add"
