package com.buildkt.habittracker.composition.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.habittracker.feature.auth.AuthReducer
import com.buildkt.habittracker.feature.auth.authPane
import com.buildkt.habittracker.feature.habits.HabitListReducer
import com.buildkt.habittracker.feature.habits.HabitListIntent
import com.buildkt.habittracker.feature.habits.HabitListUiState
import com.buildkt.habittracker.feature.habits.habitListPane
import com.buildkt.habittracker.feature.habitdetail.HabitDetailReducer
import com.buildkt.habittracker.feature.habitdetail.habitDetailPane
import com.buildkt.habittracker.feature.habiteditor.HabitEditorReducer
import com.buildkt.habittracker.feature.habiteditor.habitEditorPane
import com.buildkt.habittracker.feature.profile.ProfileReducer
import com.buildkt.habittracker.feature.profile.profilePane

internal fun NavGraphBuilder.habitTrackerNavigation(
    navController: NavController,
    isUserAuthenticated: Boolean,
    route: String = HabitTrackerRoute.navGraphRoute,
) = navigation(
    route = route,
    startDestination = if (isUserAuthenticated) HabitTrackerRoute.HabitList.route else HabitTrackerRoute.Auth.route,
) {
    authPane(navController, route = HabitTrackerRoute.Auth.route) {
        reducer = AuthReducer
        sideEffects {
            authResultSuccess = navigateToRoute { _, _ -> HabitTrackerRoute.HabitList.route }
        }
    }

    habitListPane(navController, route = HabitTrackerRoute.HabitList.route) {
        reducer = HabitListReducer
        sideEffects {
            selectHabit = navigateToRoute<HabitListUiState, HabitListIntent, HabitListIntent.SelectHabit> { _, intent ->
                HabitTrackerRoute.HabitDetail(intent.id)
            }
        }
    }

    habitDetailPane(navController, route = HabitTrackerRoute.HabitDetail.route) {
        reducer = HabitDetailReducer
    }

    habitEditorPane(navController, route = HabitTrackerRoute.HabitEditor.route) {
        // reducer = HabitEditorReducer
    }

    profilePane(navController, route = HabitTrackerRoute.Profile.route) {
        // reducer = ProfileReducer
    }
}
