package com.fabrik.feature.address

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.feature.address.presentation.create.createAddress
import com.fabrik.feature.address.presentation.create.createAddressPane
import com.fabrik.feature.address.presentation.create.createAddressValidateCity
import com.fabrik.feature.address.presentation.create.createAddressValidateCountry
import com.fabrik.feature.address.presentation.create.createAddressValidateStreet
import com.fabrik.feature.address.presentation.create.createAddressValidateZip
import com.fabrik.feature.address.presentation.edit.editAddress
import com.fabrik.feature.address.presentation.edit.editAddressPane
import com.fabrik.feature.address.presentation.edit.editAddressValidateCity
import com.fabrik.feature.address.presentation.edit.editAddressValidateCountry
import com.fabrik.feature.address.presentation.edit.editAddressValidateStreet
import com.fabrik.feature.address.presentation.edit.editAddressValidateZip
import com.fabrik.feature.address.presentation.edit.loadAddress
import com.fabrik.feature.address.presentation.listing.AddressListIntent
import com.fabrik.feature.address.presentation.listing.addressListPane
import com.fabrik.feature.address.presentation.listing.loadAddresses
import com.fabrik.mvi.android.LogMiddleware
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.android.routeNavigationSideEffect
import com.fabrik.mvi.android.toastSideEffect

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

    /*
    // 1. User clicks the delete button
            deleteClicked = deleteAddress(repository = addressRepository)

            // 2. Deletion in the repo was successful
            deleteResultSuccess = showSnackbarSideEffect(
                message = "Address deleted",
                actionLabel = "Revert",
                // When "Revert" is clicked, it posts the RevertDeleteClicked intent
                onActionPerformed = EditAddressIntent.RevertDeleteClicked,
                // When the snackbar dismisses, we navigate back with the deleted ID
                onDismissed = navigationSideEffect { state, _ ->
                    NavigationEvent.PopBackWithResult(
                        key = ADDRESS_DELETED_RESULT,
                        result = state.addressId
                    )
                }
            )

            // 3. Deletion in the repo failed
            deleteResultFailure = toastSideEffect(message = "Ops! Something went wrong")

            // 4. User clicked "Revert" on the snackbar
            revertDeleteClicked = revertDelete(repository = addressRepository)
        }
     */
}

const val ADDRESS_FLOW_ROUTE = "addresses"
const val ADDRESS_FLOW_RESULT = "addresses/result"

private const val ListingPaneRoute = "addresses/listing"
private const val CreatePaneRoute = "addresses/create"
private const val EditPaneRoute = "addresses/edit?addressId={addressId}"
private const val ADDRESS_DELETED_RESULT = "addresses/deleted"

private fun editAddressRoute(addressId: Long) = EditPaneRoute.replace("{addressId}", addressId.toString())
