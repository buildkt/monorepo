package com.buildkt.playground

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
import com.buildkt.feature.signup.AUTH_FLOW_ROUTE
import com.buildkt.feature.signup.authenticationFlowNavigation
import com.buildkt.feature.userinfo.USER_INFO_FLOW_ROUTE
import com.buildkt.feature.userinfo.userInfoFlowNavigation
import com.buildkt.flow.account.ACCOUNT_FLOW_ROUTE
import com.buildkt.flow.account.accountFlowNavigation
import com.buildkt.material3.ExtendedMaterialTheme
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
        entryPoint = PlaygroundAppEntryPoint::class.java
    )

    NavHost(
        navController = navController,
        startDestination = ACCOUNT_FLOW_ROUTE,
        modifier = modifier,
        builder = {
            accountFlowNavigation(
                navController = navController,
                route = ACCOUNT_FLOW_ROUTE,
                addressRepository = entryPoint.getAddressRepository(),
                userInfoRepository = entryPoint.getUserInfoRepository()
            )
            addressFlowNavigation(
                navController = navController,
                route = ADDRESS_FLOW_ROUTE,
                addressRepository = entryPoint.getAddressRepository()
            )
            authenticationFlowNavigation(
                navController = navController,
                route = AUTH_FLOW_ROUTE,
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
            userInfoFlowNavigation(
                navController = navController,
                route = USER_INFO_FLOW_ROUTE,
                addressRepository = entryPoint.getAddressRepository(),
                userInfoRepository = entryPoint.getUserInfoRepository(),
            )
        }
    )
}
