package com.fabrik.feature.billinginfo.domain

import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.address.domain.SaveAddressUseCase
import com.fabrik.feature.billinginfo.data.BillingInfoRepository

class SaveAddressUseCaseImpl(private val addressRepository: BillingInfoRepository): SaveAddressUseCase {

    override suspend operator fun invoke(address: Address) {
        addressRepository.upsertAddress(address = address)
    }
}
