package com.buildkt.supermarket.feature.checkout.shipping

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.repository.AddressRepository

fun loadAddresses(repository: AddressRepository) =
    sideEffect<ShippingUiState, ShippingIntent> { _, _ ->
        try {
            val addresses = repository.getAddresses()
            val defaultAddress = addresses.find { it.isDefault }

            ShippingIntent.LoadResult.Success(
                addresses = addresses.map { address ->
                    AddressUiModel(
                        id = address.id,
                        fullName = address.fullName,
                        formattedAddress = address.formattedAddress,
                        isDefault = address.isDefault,
                        address = address,
                    )
                },
                defaultAddressId = defaultAddress?.id,
            )
        } catch (e: Exception) {
            ShippingIntent.LoadResult.Failure(
                message = e.message ?: "Failed to load addresses"
            )
        }
    }

fun saveNewAddress(repository: AddressRepository) =
    sideEffect<ShippingUiState, ShippingIntent> { state, _ ->
        if (!state.showAddressForm || !state.isFormValid) return@sideEffect null

        try {
            val address = Address(
                id = "",
                fullName = state.fullName,
                phone = state.phone,
                streetAddress = state.streetAddress,
                city = state.city,
                state = state.state,
                postalCode = state.postalCode,
                country = state.country,
                isDefault = state.savedAddresses.isEmpty(),
            )
            val saved = repository.create(address)
            ShippingIntent.SaveAddressResult.Success(saved.id)
        } catch (e: Exception) {
            ShippingIntent.SaveAddressResult.Failure(
                message = e.message ?: "Failed to save address"
            )
        }
    }
