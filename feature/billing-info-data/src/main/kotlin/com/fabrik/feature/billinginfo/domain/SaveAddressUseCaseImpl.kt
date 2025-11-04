package com.fabrik.feature.billinginfo.domain

import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.address.domain.SaveAddressUseCase
import kotlinx.coroutines.delay
import javax.inject.Inject

class SaveAddressUseCaseImpl @Inject constructor(): SaveAddressUseCase {

    override suspend operator fun invoke(address: Address) {
        delay(timeMillis = 1500)
        // TODO implement later -> Call to the repository. The repository should be implemented as offline first
    }
}
