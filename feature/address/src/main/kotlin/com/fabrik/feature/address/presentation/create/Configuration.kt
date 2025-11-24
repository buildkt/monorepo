package com.fabrik.feature.address.presentation.create

import com.fabrik.mvi.GenerateConfigurationDsl
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class AddressConfiguration(
    val route: String,
    val sideEffects: AddressSideEffects
)

data class AddressSideEffects(
    val onBackClicked: SideEffect<AddressUiState, AddressIntent> = navigationSideEffect(event = NavigationEvent.PopBack),
    val loadAddress: SideEffect<AddressUiState, AddressIntent> = noOpSideEffect(),

    val validateStreet: SideEffect<AddressUiState, AddressIntent> = ValidateStreet,
    val validateCity: SideEffect<AddressUiState, AddressIntent> = ValidateCity,
    val validateZip: SideEffect<AddressUiState, AddressIntent> = ValidateZip,
    val validateCountry: SideEffect<AddressUiState, AddressIntent> = ValidateCountry,

    val saveAddress: SideEffect<AddressUiState, AddressIntent> = noOpSideEffect(),
    val onSaveSuccess: SideEffect<AddressUiState, AddressIntent> = navigationSideEffect(event = NavigationEvent.PopBack),
)
