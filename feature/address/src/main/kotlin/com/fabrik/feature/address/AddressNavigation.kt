package com.fabrik.feature.address

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.feature.address.presentation.create.CreateAddress
import com.fabrik.feature.address.presentation.create.CreateAddressValidateCity
import com.fabrik.feature.address.presentation.create.CreateAddressValidateCountry
import com.fabrik.feature.address.presentation.create.CreateAddressValidateStreet
import com.fabrik.feature.address.presentation.create.CreateAddressValidateZip
import com.fabrik.feature.address.presentation.create.createAddressPane
import com.fabrik.feature.address.presentation.edit.EditAddressValidateCity
import com.fabrik.feature.address.presentation.edit.EditAddressValidateCountry
import com.fabrik.feature.address.presentation.edit.EditAddressValidateStreet
import com.fabrik.feature.address.presentation.edit.EditAddressValidateZip
import com.fabrik.feature.address.presentation.edit.LoadAddress
import com.fabrik.feature.address.presentation.edit.UpdateAddress
import com.fabrik.feature.address.presentation.edit.editAddressPane
import com.fabrik.feature.address.presentation.listing.AddressListIntent
import com.fabrik.feature.address.presentation.listing.addressListPane
import com.fabrik.feature.address.presentation.listing.loadAddresses
import com.fabrik.mvi.android.LogMiddleware
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.android.routeNavigationSideEffect
import com.fabrik.mvi.android.toastSideEffect

fun NavGraphBuilder.addressFlowNavigation(navController: NavController, addressRepository: AddressRepository) = navigation(
    route = AddressFlowRoute,
    startDestination = ListingPaneRoute
) {
    addressListPane(navController, route = ListingPaneRoute) {
        middlewares += LogMiddleware(tag = ListingPaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)
            paneLaunched = loadAddresses(repository = addressRepository)

            addressSelected = navigationSideEffect { _, intent ->
                intent as AddressListIntent.AddressSelected
                NavigationEvent.PopBackWithResult(key = AddressFlowResult, result = intent.addressId)
            }

            addNewAddress = routeNavigationSideEffect { _, _ -> CreatePaneRoute }

            editAddress = routeNavigationSideEffect { _, intent ->
                intent as AddressListIntent.EditAddress
                EditAddressRoute(addressId = intent.addressId)
            }
        }
    }

    createAddressPane(navController, route = CreatePaneRoute) {
        middlewares += LogMiddleware(tag = CreatePaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)

            streetChanged = CreateAddressValidateStreet
            cityChanged = CreateAddressValidateCity
            zipChanged = CreateAddressValidateZip
            countryChanged = CreateAddressValidateCountry

            saveAddress = CreateAddress(repository = addressRepository)
            saveAddressResultSuccess = navigationSideEffect(event = NavigationEvent.PopBack)
            saveAddressResultFailure = toastSideEffect(message = "Ops! Something went wrong")
        }
    }

    editAddressPane(navController, route = EditPaneRoute) {
        middlewares += LogMiddleware(tag = "testing")

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)

            loadAddress = LoadAddress(repository = addressRepository)

            streetChanged = EditAddressValidateStreet
            cityChanged = EditAddressValidateCity
            zipChanged = EditAddressValidateZip
            countryChanged = EditAddressValidateCountry

            saveAddress = UpdateAddress(repository = addressRepository)
            saveAddressResultSuccess = navigationSideEffect(event = NavigationEvent.PopBack)
            saveAddressResultFailure = toastSideEffect(message = "Ops! Something went wrong")
        }
    }
}

val AddressFlowRoute = "addresses"
val AddressFlowResult = "addresses/result"

private val ListingPaneRoute = "addresses/listing"
private val CreatePaneRoute = "addresses/create"
private val EditPaneRoute = "addresses/edit?addressId={addressId}"
private fun EditAddressRoute(addressId: Long) = EditPaneRoute.replace("{addressId}", addressId.toString())