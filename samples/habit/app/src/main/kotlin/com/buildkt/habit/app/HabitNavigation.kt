package com.buildkt.habit.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.habit.domain.repository.LanguageRepository
import com.buildkt.habit.domain.repository.PredefinedHabitRepository
import com.buildkt.habit.domain.repository.ThemeRepository
import com.buildkt.habit.feature.addhabit.AddHabitReducer
import com.buildkt.habit.feature.addhabit.addHabitPane
import com.buildkt.habit.feature.addhabit.addHabitValidateName
import com.buildkt.habit.feature.addhabit.loadPredefinedHabit
import com.buildkt.habit.feature.addhabit.saveHabit
import com.buildkt.habit.feature.analytics.AnalyticsReducer
import com.buildkt.habit.feature.analytics.analyticsPane
import com.buildkt.habit.feature.analytics.loadAnalytics
import com.buildkt.habit.feature.habitlist.HabitListReducer
import com.buildkt.habit.feature.habitlist.habitListPane
import com.buildkt.habit.feature.habitlist.loadHabits
import com.buildkt.habit.feature.habitlist.toggleHabitCompletion
import com.buildkt.habit.feature.quickhabits.QuickHabitsIntent
import com.buildkt.habit.feature.quickhabits.QuickHabitsIntent.PredefinedHabitSelected
import com.buildkt.habit.feature.quickhabits.QuickHabitsReducer
import com.buildkt.habit.feature.quickhabits.QuickHabitsUiState
import com.buildkt.habit.feature.quickhabits.loadPredefinedHabits
import com.buildkt.habit.feature.quickhabits.quickHabitsPane
import com.buildkt.habit.feature.quickhabits.searchInPredefinedHabits
import com.buildkt.habit.feature.settings.observeLanguage
import com.buildkt.habit.feature.settings.observeThemeMode
import com.buildkt.habit.feature.settings.saveLanguage
import com.buildkt.habit.feature.settings.saveThemeMode
import com.buildkt.habit.feature.settings.settingsPane
import com.buildkt.habit.feature.settings.settingsReducer
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showSnackbar
import com.buildkt.mvi.parallelSideEffect

/**
 * Registers the app flow navigation graph. The repositories must be obtained from Hilt
 * (e.g. via [com.buildkt.habit.app.di.DataModule]) or passed explicitly for tests.
 */
fun NavGraphBuilder.habitFlowNavigation(
    navController: NavController,
    habitRepository: HabitRepository,
    predefinedHabitRepository: PredefinedHabitRepository,
    themeRepository: ThemeRepository,
    languageRepository: LanguageRepository,
    route: String = HabitRoute.navGraphRoute,
) = navigation(
    route = route,
    startDestination = HabitRoute.HabitList.route,
) {
    habitListPane(navController, route = HabitRoute.HabitList.route) {
        reducer = HabitListReducer

        sideEffects {
            paneLaunched = loadHabits(repository = habitRepository)
            categorySelected = loadHabits(repository = habitRepository)
            habitCompletionToggled = toggleHabitCompletion(repository = habitRepository)
            addHabitClicked = navigateToRoute { _, _ -> HabitRoute.QuickHabits.route }
            analyticsTabClicked = navigateToRoute { _, _ -> HabitRoute.Analytics.route }
            settingsTabClicked = navigateToRoute { _, _ -> HabitRoute.Settings.route }
        }
    }

    settingsPane(navController, route = HabitRoute.Settings.route) {
        reducer = settingsReducer()

        sideEffects {
            paneLaunched = parallelSideEffect(
                observeThemeMode(repository = themeRepository),
                observeLanguage(repository = languageRepository)
            )
            themeModeSelected = saveThemeMode(repository = themeRepository)
            languageSelected = saveLanguage(repository = languageRepository)
            habitsTabClicked = navigateToRoute { _, _ -> HabitRoute.HabitList.route }
            analyticsTabClicked = navigateToRoute { _, _ -> HabitRoute.Analytics.route }
        }
    }

    analyticsPane(navController, route = HabitRoute.Analytics.route) {
        reducer = AnalyticsReducer

        sideEffects {
            paneLaunched = loadAnalytics(repository = habitRepository)
            habitSelected = loadAnalytics(repository = habitRepository)
            habitsTabClicked = navigateToRoute { _, _ -> HabitRoute.HabitList.route }
            settingsTabClicked = navigateToRoute { _, _ -> HabitRoute.Settings.route }
        }
    }

    quickHabitsPane(navController, route = HabitRoute.QuickHabits.route) {
        reducer = QuickHabitsReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            paneLaunched = loadPredefinedHabits(repository = predefinedHabitRepository)
            triggerSearch = searchInPredefinedHabits(repository = predefinedHabitRepository)
            createCustomHabit = navigateToRoute { _, _ -> HabitRoute.AddHabit.route }
            predefinedHabitSelected =
                navigateToRoute<QuickHabitsUiState, QuickHabitsIntent, PredefinedHabitSelected> { _, intent ->
                    HabitRoute.AddHabit(predefinedHabitId = intent.habit.id)
                }
        }
    }

    addHabitPane(navController, route = HabitRoute.AddHabit.route) {
        reducer = AddHabitReducer

        sideEffects {
            paneLaunched = loadPredefinedHabit(repository = predefinedHabitRepository)
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            nameChanged = addHabitValidateName
            saveHabit = saveHabit(repository = habitRepository)
            saveHabitResultSuccess =
                navigateToEvent(event = NavigationEvent.PopUpTo(route = HabitRoute.HabitList.route))
            saveHabitResultFailure = showSnackbar(message = "Something went wrong. Please try again.")
        }
    }
}

/**
 * Defines the navigation routes for the habit tracking feature.
 *
 * This sealed class encapsulates all possible destinations within the habit-related
 * section of the app. Each object represents a specific screen or pane, holding its unique
 * route string. Using a sealed class ensures type-safety and provides a centralized
 * location for all habit feature routes.
 *
 * The [navGraphRoute] in the companion object defines the root route for this entire
 * navigation graph.
 *
 * @param route The unique string identifier for a navigation destination.
 */
sealed class HabitRoute(val route: String) {

    object AddHabit : HabitRoute(route = "habits/add?parent={predefinedHabitId}") {

        operator fun invoke(predefinedHabitId: String) = "habits/add?parent=$predefinedHabitId"
    }
    object Analytics : HabitRoute(route = "habits/analytics")

    object HabitList : HabitRoute(route = "habits/list")

    object QuickHabits : HabitRoute(route = "habits/quick")

    object Settings : HabitRoute(route = "habits/settings")

    companion object {
        const val navGraphRoute = "habits"
    }
}
