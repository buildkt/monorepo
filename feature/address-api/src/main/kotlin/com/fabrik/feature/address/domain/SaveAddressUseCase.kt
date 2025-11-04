package com.fabrik.feature.address.domain

interface SaveAddressUseCase {

    suspend operator fun invoke(address: Address)
}