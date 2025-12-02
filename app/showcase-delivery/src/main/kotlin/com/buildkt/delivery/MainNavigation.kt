package com.buildkt.delivery

import android.app.Activity
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.address.ADDRESS_FLOW_ROUTE
import com.buildkt.feature.address.addressFlowNavigation
import com.buildkt.feature.checkout.CheckoutIntent
import com.buildkt.feature.checkout.CheckoutUiState
import com.buildkt.feature.checkout.checkoutPane
import com.buildkt.feature.restaurants.presentation.RestaurantsIntent
import com.buildkt.feature.restaurants.presentation.detail.RestaurantDetailIntent
import com.buildkt.feature.restaurants.presentation.detail.loadPaginatedMenus
import com.buildkt.feature.restaurants.presentation.detail.loadRestaurantInfo
import com.buildkt.feature.restaurants.presentation.detail.restaurantDetailPane
import com.buildkt.feature.restaurants.presentation.loadPaginatedRestaurants
import com.buildkt.feature.restaurants.presentation.restaurantsPane
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigationSideEffect
import com.buildkt.mvi.android.routeNavigationSideEffect
import com.buildkt.mvi.parallelSideEffect
import com.buildkt.mvi.sideEffect
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.delay

fun NavGraphBuilder.deliveryAppNavigation(activity: Activity, navController: NavController) = navigation(
    startDestination = RestaurantsPaneRoute,
    route = DeliveryAppRoute
) {
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = DeliveryAppEntryPoint::class.java
    )

    restaurantsPane(navController, route = RestaurantsPaneRoute) {
        middlewares += LogMiddleware(tag = RestaurantsPaneRoute)

        sideEffects {
            paneLaunched = loadPaginatedRestaurants(repository = entryPoint.getRestaurantRepository())
            restaurantSelected = routeNavigationSideEffect { _, intent ->
                intent as RestaurantsIntent.RestaurantSelected
                RestaurantDetailPaneRoute(restaurantId = intent.restaurantId)
            }
        }
    }

    restaurantDetailPane(navController, route = RestaurantDetailPaneRoute) {
        middlewares += LogMiddleware(tag = RestaurantDetailPaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)
            paneLaunched = parallelSideEffect(
                loadRestaurantInfo(repository = entryPoint.getRestaurantRepository()),
                loadPaginatedMenus(repository = entryPoint.getRestaurantRepository())
            )
            menuItemSelected = routeNavigationSideEffect { state, intent ->
                intent as RestaurantDetailIntent.MenuItemSelected
                RestaurantNewOrderPaneRoute(restaurantId = state.restaurantInfo.id) // TODO use menuItemId
            }
        }
    }

    checkoutPane(navController, route = RestaurantNewOrderPaneRoute) {
        middlewares += LogMiddleware(tag = RestaurantNewOrderPaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)
            addressClicked = routeNavigationSideEffect { _, _ -> ADDRESS_FLOW_ROUTE }
            loadCheckoutInfo = sideEffect { _, _ ->
                // Simulate a network call
                delay(timeMillis = 1000)

                // In a real app, you would fetch this data from a repository
                val dummyData = CheckoutUiState(
                    isLoading = false,
                    restaurantName = "KFC",
                    restaurantLogoUrl = "https://example.com/kfc_logo.png",
                    restaurantItemCount = 2,
                    deliveryAddress = "Ilpendamstraat 10",
                    phoneNumber = "+31 6 20951908",
                    deliveryTime = "2:30 PM - 2:53 PM",
                    subtotal = "€36.96",
                    marketplaceFee = "€1.49",
                    total = "€38.45",
                    paymentMethod = "iDEAL",
                    paymentMethodLogoUrl = "https://example.com/ideal_logo.png"
                )

                CheckoutIntent.CheckoutInfoLoaded(dummyData)
            }
        }
    }

    addressFlowNavigation(navController, addressRepository = entryPoint.getAddressRepository())
}

val DeliveryAppRoute = "delivery_app"

private val RestaurantsPaneRoute = "delivery_app/restaurants"

private val RestaurantDetailPaneRoute = "delivery_app/restaurant/{restaurantId}"
fun RestaurantDetailPaneRoute(restaurantId: String) = RestaurantDetailPaneRoute.replace(oldValue = "{restaurantId}", newValue = restaurantId)

private val RestaurantNewOrderPaneRoute = "delivery_app/restaurant/{restaurantId}/order"
private fun RestaurantNewOrderPaneRoute(restaurantId: String) = RestaurantNewOrderPaneRoute.replace(oldValue = "{restaurantId}", newValue = restaurantId)
