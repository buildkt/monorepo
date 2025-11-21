package com.fabrik.delivery

import android.app.Activity
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.fabrik.feature.address.presentation.create.addressConfiguration
import com.fabrik.feature.address.presentation.create.addressPane
import com.fabrik.feature.address.presentation.create.saveAddress
import com.fabrik.feature.address.presentation.listing.addressListConfiguration
import com.fabrik.feature.address.presentation.listing.addressListPane
import com.fabrik.feature.checkout.CheckoutIntent
import com.fabrik.feature.checkout.CheckoutUiState
import com.fabrik.feature.checkout.checkoutConfiguration
import com.fabrik.feature.checkout.checkoutPane
import com.fabrik.feature.restaurants.presentation.RestaurantsIntent
import com.fabrik.feature.restaurants.presentation.detail.RestaurantDetailIntent
import com.fabrik.feature.restaurants.presentation.detail.loadPaginatedMenus
import com.fabrik.feature.restaurants.presentation.detail.loadRestaurantInfo
import com.fabrik.feature.restaurants.presentation.detail.restaurantDetailConfiguration
import com.fabrik.feature.restaurants.presentation.detail.restaurantDetailPane
import com.fabrik.feature.restaurants.presentation.loadPaginatedRestaurants
import com.fabrik.feature.restaurants.presentation.restaurantsConfiguration
import com.fabrik.feature.restaurants.presentation.restaurantsPane
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.intentSideEffect
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.delay

fun NavGraphBuilder.deliveryAppNavigation(activity: Activity, navController: NavController) = navigation(
    startDestination = RestaurantsPaneRoute,
    route = DeliveryAppRoute
) {
    restaurantsPane(navController, configuration = restaurantsConfiguration(route = RestaurantsPaneRoute) {
        val entryPoint = EntryPointAccessors.fromActivity(
            activity = activity,
            entryPoint = DeliveryAppEntryPoint::class.java
        )

        sideEffects {
            loadRestaurants = loadPaginatedRestaurants(repository = entryPoint.getRestaurantRepository())

            restaurantSelected = navigationSideEffect { _, intent ->
                intent as RestaurantsIntent.RestaurantSelected
                RestaurantDetailPaneRoute(restaurantId = intent.restaurantId)
            }
        }
    })

    restaurantDetailPane(navController, configuration = restaurantDetailConfiguration(route = RestaurantDetailPaneRoute) {
        val entryPoint = EntryPointAccessors.fromActivity(
            activity = activity,
            entryPoint = DeliveryAppEntryPoint::class.java
        )

        sideEffects {
            loadRestaurantInfo = loadRestaurantInfo(repository = entryPoint.getRestaurantRepository())

            loadMenus = loadPaginatedMenus(repository = entryPoint.getRestaurantRepository())

            onMenuItemSelected = navigationSideEffect { state, intent ->
                intent as RestaurantDetailIntent.MenuItemSelected
                RestaurantNewOrderPaneRoute(restaurantId = state.restaurantInfo.id) // TODO use menuItemId
            }
        }
    })

    checkoutPane(navController, configuration = checkoutConfiguration(route = RestaurantNewOrderPaneRoute) {
        sideEffects {
            onAddressClicked = navigationSideEffect { _, _ -> CheckoutAddressesPaneRoute }

            loadCheckoutData = intentSideEffect { _, _ ->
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
    })

    addressListPane(navController, configuration = addressListConfiguration(route = CheckoutAddressesPaneRoute) {
        sideEffects {
            onAddNewAddress = navigationSideEffect { _, _ -> CheckoutAddressesAddPaneRoute }
        }
    })

    addressPane(navController, configuration = addressConfiguration(CheckoutAddressesAddPaneRoute) {
        val entryPoint = EntryPointAccessors.fromActivity(
            activity = activity,
            entryPoint = DeliveryAppEntryPoint::class.java
        )

        sideEffects {
            saveAddress = saveAddress(repository = entryPoint.getAddressRepository())
            addressSaved = navigationSideEffect(event = NavigationEvent.PopBack)
        }
    })
}

val DeliveryAppRoute = "delivery_app"

private val RestaurantsPaneRoute = "delivery_app/restaurants"

private val RestaurantDetailPaneRoute = "delivery_app/restaurant/{restaurantId}"
fun RestaurantDetailPaneRoute(restaurantId: String) = RestaurantDetailPaneRoute.replace(oldValue = "{restaurantId}", newValue = restaurantId)

private val RestaurantNewOrderPaneRoute = "delivery_app/restaurant/{restaurantId}/order"
private fun RestaurantNewOrderPaneRoute(restaurantId: String) = RestaurantNewOrderPaneRoute.replace(oldValue = "{restaurantId}", newValue = restaurantId)

private val CheckoutAddressesPaneRoute = "delivery_app/checkout/addresses"
private val CheckoutAddressesAddPaneRoute = "delivery_app/checkout/addresses/add"
