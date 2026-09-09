package com.buildkt.supermarket.feature.checkout.shipping

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.supermarket.domain.CheckoutSession
import com.buildkt.supermarket.domain.repository.AddressRepository
import javax.inject.Inject

@MviSideEffects(uiState = ShippingUiState::class)
class ShippingSideEffectsImpl @Inject constructor(
    private val addressRepository: AddressRepository,
    private val checkoutSession: CheckoutSession,
) : ShippingSideEffectMap {

    override val paneLaunched = loadAddresses(addressRepository)
    override val backClicked = navigateToEvent(NavigationEvent.PopBack)

    override val addressSelected = null // Logic to update checkoutSession could be here or in reducer

    override val continueClicked = navigateToRoute { state, _ ->
        checkoutSession.selectedAddress = state.savedAddresses.find { it.id == state.selectedAddressId }?.address
        "supermarket/checkout/payment"
    }

    override val addNewAddressClicked = null
    override val cancelNewAddressClicked = null
    override val saveAddressClicked = saveNewAddress(addressRepository)
    override val fullNameChanged = null
    override val phoneChanged = null
    override val streetAddressChanged = null
    override val cityChanged = null
    override val stateChanged = null
    override val postalCodeChanged = null
    override val countryChanged = null
    override val loadResultSuccess = null
    override val loadResultFailure = null
    override val saveAddressResultSuccess = null
    override val saveAddressResultFailure = null
}
