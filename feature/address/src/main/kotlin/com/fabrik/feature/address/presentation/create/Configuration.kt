package com.fabrik.feature.address.presentation.create

import com.fabrik.mvi.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect

@GenerateConfigurationDsl
data class AddressConfiguration(
    val route: String,
    val sideEffects: AddressSideEffects,
)

data class AddressSideEffects(
    val onBack: SideEffect<AddressUiState, AddressIntent> = navigationSideEffect(event = NavigationEvent.PopBack),
    val addressSaved: SideEffect<AddressUiState, AddressIntent> = noOpSideEffect(),
    val saveAddress: SideEffect<AddressUiState, AddressIntent> = noOpSideEffect(),
    val validateCity: SideEffect<AddressUiState, AddressIntent> = ValidateCity,
    val validateCountry: SideEffect<AddressUiState, AddressIntent> = ValidateCountry,
    val validateStreet: SideEffect<AddressUiState, AddressIntent> = ValidateStreet,
    val validateZipCode: SideEffect<AddressUiState, AddressIntent> = ValidateZipCode,
)
