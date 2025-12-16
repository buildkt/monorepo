package com.buildkt.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.app.ui.pane.preview.FlowPreviewIntent
import com.buildkt.app.ui.pane.preview.flowPreviewReducer
import com.buildkt.app.ui.pane.preview.flowsPreviewPane
import com.buildkt.feature.address.ADDRESS_FLOW_ROUTE
import com.buildkt.feature.address.addressFlowNavigation
import com.buildkt.feature.card.presentation.CARD_APPLICATION_ROUTE
import com.buildkt.feature.card.presentation.cardApplicationFlowNavigation
import com.buildkt.feature.product.ProductRoutes
import com.buildkt.feature.product.productsFlowNavigation
import com.buildkt.feature.restaurants.RESTAURANTS_FLOW_ROUTE
import com.buildkt.feature.restaurants.restaurantsFlowNavigation
import com.buildkt.feature.review.presentation.REVIEW_FLOW_ROUTE
import com.buildkt.feature.review.presentation.reviewFlowNavigation
import com.buildkt.flow.account.ACCOUNT_FLOW_ROUTE
import com.buildkt.flow.account.accountFlowNavigation
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.routeTo
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent { ExtendedMaterialTheme { MainScreen() } }
    }
}

@Composable
private fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val activity = LocalActivity.current as Activity
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = ShowcaseAppEntryPoint::class.java
    )

    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = "flows"
    ) {
        flowsPreviewPane(
            navController = navController,
            route = "flows",
        ) {
            middlewares += LogMiddleware()

            reducer = flowPreviewReducer

            sideEffects {
                launchFlow = routeTo { _, intent ->
                    intent as FlowPreviewIntent.LaunchFlow
                    intent.flowRoute
                }
            }
        }

        accountFlowNavigation(
            navController = navController,
            route = ACCOUNT_FLOW_ROUTE,
            addressRepository = entryPoint.getAddressRepository(),
            userInfoRepository = entryPoint.getUserInfoRepository(),
        )

        addressFlowNavigation(
            navController = navController,
            route = ADDRESS_FLOW_ROUTE,
            addressRepository = entryPoint.getAddressRepository()
        )

        cardApplicationFlowNavigation(
            navController = navController,
            route = CARD_APPLICATION_ROUTE,
        )

        productsFlowNavigation(
            navController = navController,
            route = ProductRoutes.route,
            productRepository = entryPoint.getProductRepository()
        )

        restaurantsFlowNavigation(
            navController = navController,
            route = RESTAURANTS_FLOW_ROUTE,
            restaurantRepository = entryPoint.getRestaurantRepository()
        )

        reviewFlowNavigation(
            navController = navController,
            route = REVIEW_FLOW_ROUTE,
        )
    }
}