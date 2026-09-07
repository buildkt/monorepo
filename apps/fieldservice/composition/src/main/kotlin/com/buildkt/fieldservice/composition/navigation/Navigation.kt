package com.buildkt.fieldservice.composition.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.fieldservice.feature.jobs.JobsListIntent
import com.buildkt.fieldservice.feature.jobs.JobsListReducer
import com.buildkt.fieldservice.feature.jobs.JobsListUiState
import com.buildkt.fieldservice.feature.jobs.jobsListPane
import com.buildkt.mvi.android.navigateToRoute

internal fun NavGraphBuilder.fieldServiceNavigation(
    navController: NavController,
    isUserAuthenticated: Boolean,
    route: String = FieldServiceRoute.navGraphRoute,
) = navigation(
    route = route,
    startDestination = when (isUserAuthenticated) {
        true -> FieldServiceRoute.Jobs.route
        false -> FieldServiceRoute.Login.route
    },
) {
    jobsListPane(navController, route = FieldServiceRoute.Jobs.route) {
        reducer = JobsListReducer

        sideEffects {
            jobSelected = navigateToRoute<JobsListUiState, JobsListIntent, JobsListIntent.JobSelected> { _, intent ->
                FieldServiceRoute.JobDetail(jobId = intent.jobId).route
            }
        }
    }
}
