package com.fabrik.delivery

import android.app.Activity
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.fabrik.feature.address.presentation.create.SaveAddress
import com.fabrik.feature.address.presentation.create.createAddressPane
import com.fabrik.feature.address.presentation.listing.addressListPane
import com.fabrik.feature.address.presentation.listing.loadAddresses
import com.fabrik.feature.checkout.CheckoutIntent
import com.fabrik.feature.checkout.CheckoutUiState
import com.fabrik.feature.checkout.checkoutPane
import com.fabrik.feature.restaurants.presentation.RestaurantsIntent
import com.fabrik.feature.restaurants.presentation.detail.RestaurantDetailIntent
import com.fabrik.feature.restaurants.presentation.detail.loadPaginatedMenus
import com.fabrik.feature.restaurants.presentation.detail.loadRestaurantInfo
import com.fabrik.feature.restaurants.presentation.detail.restaurantDetailPane
import com.fabrik.feature.restaurants.presentation.loadPaginatedRestaurants
import com.fabrik.feature.restaurants.presentation.restaurantsPane
import com.fabrik.mvi.android.LogMiddleware
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.android.snackbarSideEffect
import com.fabrik.mvi.parallelSideEffect
import com.fabrik.mvi.sideEffect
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
            restaurantSelected = navigationSideEffect { _, intent ->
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
            menuItemSelected = navigationSideEffect { state, intent ->
                intent as RestaurantDetailIntent.MenuItemSelected
                RestaurantNewOrderPaneRoute(restaurantId = state.restaurantInfo.id) // TODO use menuItemId
            }
        }
    }

    checkoutPane(navController, route = RestaurantNewOrderPaneRoute) {
        middlewares += LogMiddleware(tag = RestaurantNewOrderPaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)
            addressClicked = navigationSideEffect { _, _ -> CheckoutAddressesPaneRoute }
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

    addressListPane(navController, route = CheckoutAddressesPaneRoute) {
        middlewares += LogMiddleware(tag = CheckoutAddressesPaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)
            paneLaunched = loadAddresses(repository = entryPoint.getAddressRepository())
            addNewAddressSelected = navigationSideEffect { _, _ -> AddressCreatePaneRoute }
            editAddressSelected = snackbarSideEffect(message = "Coming soon")
//                navigationSideEffect { _, intent ->
//                intent as AddressListIntent.EditAddressSelected
//                addressUpdateRoute(addressId = intent.addressId)
//            }
        }
    }

    createAddressPane(navController, route = AddressCreatePaneRoute) {
        middlewares += LogMiddleware(tag = AddressCreatePaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)
            saveAddress = SaveAddress(repository = entryPoint.getAddressRepository())
            saveAddressResultSuccess = navigationSideEffect(event = NavigationEvent.PopBack)
        }
    }

//    updateAddressPane(navController, route = AddressUpdatePaneRoute) {
//        middlewares += LogMiddleware(tag = "testing")
//
//        sideEffects {
//            loadAddress = LoadAddress(repository = entryPoint.getAddressRepository())
//            saveAddress = SaveAddress(repository = entryPoint.getAddressRepository())
//            onSaveSuccess = navigationSideEffect(event = NavigationEvent.PopBack)
//        }
//    }
}

val DeliveryAppRoute = "delivery_app"

private val RestaurantsPaneRoute = "delivery_app/restaurants"

private val RestaurantDetailPaneRoute = "delivery_app/restaurant/{restaurantId}"
fun RestaurantDetailPaneRoute(restaurantId: String) = RestaurantDetailPaneRoute.replace(oldValue = "{restaurantId}", newValue = restaurantId)

private val RestaurantNewOrderPaneRoute = "delivery_app/restaurant/{restaurantId}/order"
private fun RestaurantNewOrderPaneRoute(restaurantId: String) = RestaurantNewOrderPaneRoute.replace(oldValue = "{restaurantId}", newValue = restaurantId)

private val CheckoutAddressesPaneRoute = "delivery_app/checkout/addresses"

private val AddressCreatePaneRoute = "delivery_app/checkout/addresses/create"
private val AddressUpdatePaneRoute = "delivery_app/checkout/addresses/update?addressId={addressId}"
private fun addressUpdateRoute(addressId: Long) = AddressUpdatePaneRoute.replace("{addressId}", addressId.toString())