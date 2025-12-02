package com.buildkt.feature.address

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.address.domain.AddressRepository
import com.buildkt.feature.address.presentation.create.createAddress
import com.buildkt.feature.address.presentation.create.createAddressPane
import com.buildkt.feature.address.presentation.create.createAddressValidateCity
import com.buildkt.feature.address.presentation.create.createAddressValidateCountry
import com.buildkt.feature.address.presentation.create.createAddressValidateStreet
import com.buildkt.feature.address.presentation.create.createAddressValidateZip
import com.buildkt.feature.address.presentation.edit.editAddress
import com.buildkt.feature.address.presentation.edit.editAddressPane
import com.buildkt.feature.address.presentation.edit.editAddressValidateCity
import com.buildkt.feature.address.presentation.edit.editAddressValidateCountry
import com.buildkt.feature.address.presentation.edit.editAddressValidateStreet
import com.buildkt.feature.address.presentation.edit.editAddressValidateZip
import com.buildkt.feature.address.presentation.edit.loadAddress
import com.buildkt.feature.address.presentation.listing.AddressListIntent
import com.buildkt.feature.address.presentation.listing.addressListPane
import com.buildkt.feature.address.presentation.listing.loadAddresses
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigationSideEffect
import com.buildkt.mvi.android.routeNavigationSideEffect
import com.buildkt.mvi.android.toastSideEffect

fun NavGraphBuilder.addressFlowNavigation(
    navController: NavController,
    addressRepository: AddressRepository,
) = navigation(
    route = ADDRESS_FLOW_ROUTE,
    startDestination = ListingPaneRoute,
) {
    addressListPane(navController, route = ListingPaneRoute) {
        middlewares += LogMiddleware(tag = ListingPaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)
            paneLaunched = loadAddresses(repository = addressRepository)

            addressSelected =
                navigationSideEffect { _, intent ->
                    intent as AddressListIntent.AddressSelected
                    NavigationEvent.PopBackWithResult(key = ADDRESS_FLOW_RESULT, result = intent.addressId)
                }

            addNewAddress = routeNavigationSideEffect { _, _ -> CreatePaneRoute }

            editAddress =
                routeNavigationSideEffect { _, intent ->
                    intent as AddressListIntent.EditAddress
                    editAddressRoute(addressId = intent.addressId)
                }
        }
    }

    createAddressPane(navController, route = CreatePaneRoute) {
        middlewares += LogMiddleware(tag = CreatePaneRoute)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)

            streetChanged = createAddressValidateStreet
            cityChanged = createAddressValidateCity
            zipChanged = createAddressValidateZip
            countryChanged = createAddressValidateCountry

            saveAddress = createAddress(repository = addressRepository)
            saveAddressResultSuccess = navigationSideEffect(event = NavigationEvent.PopBack)
            saveAddressResultFailure = toastSideEffect(message = "Ops! Something went wrong")
        }
    }

    editAddressPane(navController, route = EditPaneRoute) {
        middlewares += LogMiddleware(tag = "testing")

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)

            loadAddress = loadAddress(repository = addressRepository)

            streetChanged = editAddressValidateStreet
            cityChanged = editAddressValidateCity
            zipChanged = editAddressValidateZip
            countryChanged = editAddressValidateCountry

            editAddress = editAddress(repository = addressRepository)
            editAddressResultSuccess = navigationSideEffect(event = NavigationEvent.PopBack)
            editAddressResultFailure = toastSideEffect(message = "Ops! Something went wrong")
        }
    }
}

const val ADDRESS_FLOW_ROUTE = "addresses"
const val ADDRESS_FLOW_RESULT = "addresses/result"

private val ListingPaneRoute = "addresses/listing"
private val CreatePaneRoute = "addresses/create"
private val EditPaneRoute = "addresses/edit?addressId={addressId}"

private fun editAddressRoute(addressId: Long) = EditPaneRoute.replace("{addressId}", addressId.toString())
