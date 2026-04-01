package com.buildkt.feature.address

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.address.domain.AddressRepository
import com.buildkt.feature.address.presentation.create.CreateAddressReducer
import com.buildkt.feature.address.presentation.create.createAddress
import com.buildkt.feature.address.presentation.create.createAddressPane
import com.buildkt.feature.address.presentation.create.createAddressValidateCity
import com.buildkt.feature.address.presentation.create.createAddressValidateCountry
import com.buildkt.feature.address.presentation.create.createAddressValidateStreet
import com.buildkt.feature.address.presentation.create.createAddressValidateZip
import com.buildkt.feature.address.presentation.edit.EditAddressReducer
import com.buildkt.feature.address.presentation.edit.editAddressPane
import com.buildkt.feature.address.presentation.edit.editAddressValidateCity
import com.buildkt.feature.address.presentation.edit.editAddressValidateCountry
import com.buildkt.feature.address.presentation.edit.editAddressValidateStreet
import com.buildkt.feature.address.presentation.edit.editAddressValidateZip
import com.buildkt.feature.address.presentation.edit.loadAddress
import com.buildkt.feature.address.presentation.edit.saveEditedAddress
import com.buildkt.feature.address.presentation.listing.AddressListIntent
import com.buildkt.feature.address.presentation.listing.AddressListIntent.EditAddress
import com.buildkt.feature.address.presentation.listing.AddressListReducer
import com.buildkt.feature.address.presentation.listing.AddressListUiState
import com.buildkt.feature.address.presentation.listing.addressListPane
import com.buildkt.feature.address.presentation.listing.loadAddresses
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showToast

fun NavGraphBuilder.addressFlowNavigation(
    navController: NavController,
    route: String,
    addressRepository: AddressRepository,
) = navigation(
    route = route,
    startDestination = AddressRoutes.Listing.route,
) {
    addressListPane(navController, route = AddressRoutes.Listing.route) {
        reducer = AddressListReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            paneLaunched = loadAddresses(repository = addressRepository)

            addressSelected =
                navigateToEvent { _, intent ->
                    intent as AddressListIntent.AddressSelected
                    NavigationEvent.PopBackWithResult(key = AddressRoutes.RESULT_KEY, result = intent.addressId)
                }

            addNewAddress = navigateToRoute { _, _ -> AddressRoutes.Create.route }

            editAddress =
                navigateToRoute<AddressListUiState, AddressListIntent, EditAddress> { _, intent ->
                    AddressRoutes.Edit(addressId = intent.addressId)
                }
        }
    }

    createAddressPane(navController, route = AddressRoutes.Create.route) {
        reducer = CreateAddressReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)

            streetChanged = createAddressValidateStreet
            cityChanged = createAddressValidateCity
            zipChanged = createAddressValidateZip
            countryChanged = createAddressValidateCountry

            saveAddress = createAddress(repository = addressRepository)
            saveAddressResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveAddressResultFailure = showToast(message = "Ops! Something went wrong")
        }
    }

    editAddressPane(navController, route = AddressRoutes.Edit.route) {
        reducer = EditAddressReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)

            loadAddress = loadAddress(repository = addressRepository)

            streetChanged = editAddressValidateStreet
            cityChanged = editAddressValidateCity
            zipChanged = editAddressValidateZip
            countryChanged = editAddressValidateCountry

            editAddress = saveEditedAddress(repository = addressRepository)
            editAddressResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            editAddressResultFailure = showToast(message = "Ops! Something went wrong")
        }
    }
}

sealed interface AddressRoutes {
    val route: String

    companion object : AddressRoutes {
        override val route = "addresses"
        const val RESULT_KEY = "addresses/result"
    }

    data object Listing : AddressRoutes {
        override val route = "addresses/listing"
    }

    data object Create : AddressRoutes {
        override val route = "addresses/create"
    }

    data object Edit : AddressRoutes {
        override val route = "addresses/edit?addressId={addressId}"

        operator fun invoke(addressId: Long) =
            route.replace("{addressId}", addressId.toString())
    }
}
