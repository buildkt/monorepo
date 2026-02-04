package com.buildkt.habit.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.habit.data.HabitRepositoryImpl
import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.feature.habit.presentation.addhabit.addHabitPane
import com.buildkt.habit.feature.addhabit.addHabitReducer
import com.buildkt.habit.feature.addhabit.addHabitValidateName
import com.buildkt.habit.feature.addhabit.loadCategories
import com.buildkt.habit.feature.addhabit.saveHabit
import com.buildkt.feature.habit.presentation.analytics.analyticsPane
import com.buildkt.habit.feature.analytics.analyticsReducer
import com.buildkt.habit.feature.analytics.loadAnalytics
import com.buildkt.habit.feature.habitlist.dismissSetup
import com.buildkt.feature.habit.presentation.habitlist.habitListPane
import com.buildkt.habit.feature.habitlist.habitListReducer
import com.buildkt.habit.feature.habitlist.loadHabits
import com.buildkt.habit.feature.habitlist.toggleHabitCompletion
import com.buildkt.habit.feature.quickhabits.loadPredefinedHabits
import com.buildkt.feature.habit.presentation.quickhabits.quickHabitsPane
import com.buildkt.habit.feature.quickhabits.quickHabitsReducer
import com.buildkt.habit.feature.settings.loadSetupProgress
import com.buildkt.feature.habit.presentation.settings.settingsPane
import com.buildkt.habit.feature.settings.settingsReducer
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigate
import com.buildkt.mvi.android.routeTo
import com.buildkt.mvi.android.showToast

/**
 * Registers the app flow navigation graph. The [habitRepository] can be obtained from Hilt
 * when the app uses [com.buildkt.habit.app.di.HabitModule], or passed explicitly for tests.
 */
fun NavGraphBuilder.habitFlowNavigation(
    navController: NavController,
    route: String,
    habitRepository: HabitRepository = HabitRepositoryImpl(),
) = navigation(
    route = route,
    startDestination = HABIT_LIST_ROUTE,
) {
    habitListPane(navController, route = HABIT_LIST_ROUTE) {
        reducer = habitListReducer()

        sideEffects {
            paneLaunched = loadHabits(repository = habitRepository)
            categorySelected = loadHabits(repository = habitRepository)
            setupDismissed = dismissSetup(repository = habitRepository)
            habitCompletionToggled = toggleHabitCompletion(repository = habitRepository)
            addHabitClicked = routeTo { _, _ -> QUICK_HABITS_ROUTE }
            analyticsTabClicked = routeTo { _, _ -> ANALYTICS_ROUTE }
            settingsTabClicked = routeTo { _, _ -> SETTINGS_ROUTE }
        }
    }

    settingsPane(navController, route = SETTINGS_ROUTE) {
        reducer = settingsReducer()

        sideEffects {
            paneLaunched = loadSetupProgress(repository = habitRepository)
            habitsTabClicked = routeTo { _, _ -> HABIT_LIST_ROUTE }
            analyticsTabClicked = routeTo { _, _ -> ANALYTICS_ROUTE }
        }
    }

    analyticsPane(navController, route = ANALYTICS_ROUTE) {
        reducer = analyticsReducer()

        sideEffects {
            paneLaunched = loadAnalytics(repository = habitRepository)
            habitSelected = loadAnalytics(repository = habitRepository)
            habitsTabClicked = routeTo { _, _ -> HABIT_LIST_ROUTE }
            settingsTabClicked = routeTo { _, _ -> SETTINGS_ROUTE }
        }
    }

    quickHabitsPane(navController, route = QUICK_HABITS_ROUTE) {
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

private const val HABIT_LIST_ROUTE = "habits/list"
private const val ANALYTICS_ROUTE = "habits/analytics"
private const val SETTINGS_ROUTE = "habits/settings"
private const val QUICK_HABITS_ROUTE = "habits/quick"
private const val ADD_HABIT_ROUTE = "habits/add"
