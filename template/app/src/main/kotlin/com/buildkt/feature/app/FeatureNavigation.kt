package com.buildkt.feature.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.domain.repository.FeatureRepository
import com.buildkt.feature.featurea.CreateFeatureReducer
import com.buildkt.feature.featurea.createFeaturePane
import com.buildkt.feature.featurea.saveDomain
import com.buildkt.feature.featurea.validateField
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent

object FeatureRoutes {
    const val GRAPH = "feature"
    const val CREATE = "feature/create"
}

fun NavGraphBuilder.featureNavigation(
    navController: NavController,
    repository: FeatureRepository,
) = navigation(
    route = FeatureRoutes.GRAPH,
    startDestination = FeatureRoutes.CREATE,
) {
    createFeaturePane(navController, route = FeatureRoutes.CREATE) {
        reducer = CreateFeatureReducer

        sideEffects {
            backClicked = navigateToEvent(NavigationEvent.PopBack)
            field1Changed = validateField
            saveDomain = saveDomain(repository)
            saveDomainResultSuccess = navigateToEvent(NavigationEvent.PopBack)
        }
    }
}
