package com.buildkt.fieldservice.composition.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.fieldservice.feature.jobexecution.JobExecutionIntent
import com.buildkt.fieldservice.feature.jobexecution.JobExecutionReducer
import com.buildkt.fieldservice.feature.jobexecution.JobExecutionUiState
import com.buildkt.fieldservice.feature.jobexecution.jobExecutionPane
import com.buildkt.fieldservice.feature.jobs.JobsListIntent
import com.buildkt.fieldservice.feature.jobs.JobsListReducer
import com.buildkt.fieldservice.feature.jobs.JobsListUiState
import com.buildkt.fieldservice.feature.jobs.jobsListPane
import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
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

    jobExecutionPane(navController, route = FieldServiceRoute.JobDetail.routePrefix) {
        reducer = JobExecutionReducer

        sideEffects {
            resultSaveSuccess = SideEffect<JobExecutionUiState, JobExecutionIntent> { _, intent ->
                if ((intent as? JobExecutionIntent.Result.SaveSuccess)?.isComplete == true) {
                    SideEffectResult.Navigation(NavigationEvent.PopBack)
                } else SideEffectResult.NoOp
            }
        }
    }
}
