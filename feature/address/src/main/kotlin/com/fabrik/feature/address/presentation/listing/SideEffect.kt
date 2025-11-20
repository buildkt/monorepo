package com.fabrik.feature.address.presentation.listing

import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.OneShotSideEffect
import com.fabrik.mvi.PopBackSideEffect
import com.fabrik.mvi.SideEffect
import kotlinx.coroutines.delay

fun loadAddresses() = OneShotSideEffect<AddressListUiState, AddressListIntent> { _, _ ->
    delay(1000) // Simulate network delay

    val mockAddresses = listOf(
        AddressListUiState.AddressItem("1", "Hoofdweg 351II", "Amsterdam", true),
        AddressListUiState.AddressItem("2", "Ilpendamstraat 10", "Zaandam", false),
        AddressListUiState.AddressItem("3", "Corrientes 3735", "BEX Córdoba", false),
        AddressListUiState.AddressItem("4", "Nuñez 2670", "Cdad. Autónoma de Buenos Aires", false)
    )
    AddressListIntent.AddressesLoaded(mockAddresses)
}


//val onAddressSelected = NavigationSideEffect<AddressListUiState, AddressListIntent> { _, intent ->
//    val addressId = (intent as AddressListIntent.AddressClicked).addressId
//    "address/selected/$addressId"
//}
//
//class AddressListSideEffectsImpl : AddressListSideEffects {
//    override val onBackClicked = PopBackSideEffect<AddressListUiState, AddressListIntent>()
//    override val onAddNewAddress = NavigationSideEffect<AddressListUiState, AddressListIntent> { _, _ ->
//        "address/add"
//    }
//    override val onAddressSelected = NavigationSideEffect<AddressListUiState, AddressListIntent> { _, intent ->
//        val addressId = (intent as AddressListIntent.AddressClicked).addressId
//        "address/selected/$addressId"
//    }
//    override val onEditAddress = NavigationSideEffect<AddressListUiState, AddressListIntent> { _, intent ->
//        val addressId = (intent as AddressListIntent.EditAddressClicked).addressId
//        "address/edit/$addressId"
//    }
//}
