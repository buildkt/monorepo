package com.buildkt.feature.bootstrap

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.buildkt.feature.data.RepositoryImpl
import com.buildkt.feature.featureName.presentation.createFeaturePane
import com.buildkt.feature.featureName.presentation.createDomain
import com.buildkt.feature.featureName.presentation.createFeatureReducer
import com.buildkt.feature.featureName.presentation.validateDomain
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent

fun NavGraphBuilder.feature(
    navController: NavHostController,
) {
    createFeaturePane(
        navController = navController,
        route = "featureA"
    ) {

        reducer = createFeatureReducer()

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            paneLaunched = TODO()

            field1Changed = validateDomain

            saveDomain = createDomain(
                repository = RepositoryImpl(
                    cache = TODO(),
                    remote = TODO()
                )
            )
        }
    }
}