package com.fabrik.feature.address.domain

import com.fabrik.feature.address.data.AddressRepository

class SaveAddressUseCaseImpl(private val addressRepository: AddressRepository): SaveAddressUseCase {

    override suspend operator fun invoke(address: Address) {
        addressRepository.upsert(address = address)
    }
}
