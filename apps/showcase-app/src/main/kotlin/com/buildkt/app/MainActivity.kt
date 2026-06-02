package com.buildkt.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.buildkt.app.ui.pane.APPS_PREVIEW_ROUTE
import com.buildkt.app.ui.pane.FLOWS_PREVIEW_ROUTE
import com.buildkt.app.ui.pane.preview.FlowPreviewIntent
import com.buildkt.app.ui.pane.preview.appsShowcaseLandingPane
import com.buildkt.app.ui.pane.preview.flowPreviewReducer
import com.buildkt.app.ui.pane.preview.flowsShowcaseLandingPane
import com.buildkt.feature.account.AccountRoutes
import com.buildkt.feature.account.accountFlowNavigation
import com.buildkt.feature.address.AddressRoutes
import com.buildkt.feature.address.addressFlowNavigation
import com.buildkt.feature.card.presentation.CardRoutes
import com.buildkt.feature.card.presentation.cardApplicationFlowNavigation
import com.buildkt.feature.product.ProductRoutes
import com.buildkt.feature.product.productsFlowNavigation
import com.buildkt.feature.restaurants.RESTAURANTS_FLOW_ROUTE
import com.buildkt.feature.restaurants.restaurantsFlowNavigation
import com.buildkt.feature.review.presentation.ReviewRoutes
import com.buildkt.feature.review.presentation.reviewFlowNavigation
import com.buildkt.habit.app.HabitRoute
import com.buildkt.habit.app.habitFlowNavigation
import com.buildkt.pricetrack.app.PriceTrackRoute
import com.buildkt.pricetrack.app.priceTrackFlowNavigation
import com.buildkt.habit.domain.repository.ThemeMode
import com.buildkt.habit.domain.repository.ThemeRepository
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.PrimaryTopAppBar
import com.buildkt.material3.components.SystemBarsDefaults
import com.buildkt.material3.components.SystemBarsEffect
import com.buildkt.material3.components.SystemBarsStyle
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.railguide.app.railGuideNavigation
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var themeRepository: ThemeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val themeMode by themeRepository.themeMode.collectAsState(initial = ThemeMode.Auto)

            val darkTheme = when (themeMode) {
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                ThemeMode.Auto -> isSystemInDarkTheme()
            }
            ExtendedMaterialTheme(darkTheme = darkTheme) { Playground() }
        }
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
    val bottomNavItems = listOf(FLOWS_PREVIEW_ROUTE, APPS_PREVIEW_ROUTE)
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val systemBarsStyle = when (currentRoute) {
        in bottomNavItems -> SystemBarsStyle(
            statusBarColor = Color.Transparent,
            darkIcons = false
        )
        else -> SystemBarsDefaults.style
    }

    SystemBarsEffect(systemBarsStyle)

    Scaffold(
        modifier = modifier,
        topBar = {
            PrimaryTopAppBar(title = currentRoute.orEmpty())
        },
        bottomBar = {
            if (currentRoute in bottomNavItems) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen,
                            onClick = {
                                navController.navigate(route = screen) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Screenshot,
                                    contentDescription = screen
                                )
                            },
                            label = {
                                Text(text = screen)
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            modifier = Modifier.padding(paddingValues),
            startDestination = APPS_PREVIEW_ROUTE
        ) {
            appsShowcaseLandingPane(
                navController = navController,
                route = APPS_PREVIEW_ROUTE,
            ) {
                reducer = flowPreviewReducer

                sideEffects {
                    launchFlow = navigateToRoute { _, intent ->
                        intent as FlowPreviewIntent.LaunchFlow
                        intent.flowRoute
                    }
                }
            }

            flowsShowcaseLandingPane(
                navController = navController,
                route = FLOWS_PREVIEW_ROUTE,
            ) {
                reducer = flowPreviewReducer

                sideEffects {
                    launchFlow = navigateToRoute { _, intent ->
                        intent as FlowPreviewIntent.LaunchFlow
                        intent.flowRoute
                    }
                }
            }

            accountFlowNavigation(
                navController = navController,
                route = AccountRoutes.route,
                addressRepository = entryPoint.getAddressRepository(),
                userInfoRepository = entryPoint.getUserInfoRepository(),
            )

            addressFlowNavigation(
                navController = navController,
                route = AddressRoutes.route,
                addressRepository = entryPoint.getAddressRepository()
            )

            cardApplicationFlowNavigation(
                navController = navController,
                route = CardRoutes.route,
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
                route = ReviewRoutes.route,
            )

            habitFlowNavigation(
                navController = navController,
                habitRepository = entryPoint.getHabitRepository(),
                predefinedHabitRepository = entryPoint.getPredefinedHabitRepository(),
                themeRepository = entryPoint.getThemeRepository(),
                languageRepository = entryPoint.getLanguageRepository(),
            )

            priceTrackFlowNavigation(
                navController = navController,
                productRepository = entryPoint.getPriceTrackProductRepository(),
                supermarketRepository = entryPoint.getPriceTrackSupermarketRepository(),
                priceRepository = entryPoint.getPriceTrackPriceRepository(),
            )

            railGuideNavigation(
                navController = navController,
                repository = entryPoint.getArticleRepository(),
            )

            deliveryAppNavigation(
                activity = activity,
                navController = navController,
            )
        }
    }
}

@Composable
private fun Playground(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val activity = LocalActivity.current as Activity
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = ShowcaseAppEntryPoint::class.java
    )

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = HabitRoute.navGraphRoute
    ) {
        habitFlowNavigation(
            navController = navController,
            habitRepository = entryPoint.getHabitRepository(),
            predefinedHabitRepository = entryPoint.getPredefinedHabitRepository(),
            themeRepository = entryPoint.getThemeRepository(),
            languageRepository = entryPoint.getLanguageRepository(),
        )
    }
}
