package com.fabrik.form.billinginfo.defaults

import com.fabrik.form.address.domain.SaveAddressUseCase
import kotlinx.coroutines.delay
import javax.inject.Inject

class DefaultSaveAddressUseCase @Inject constructor(): SaveAddressUseCase {

    override suspend operator fun invoke(street: String, city: String, zip: String, country: String): Boolean {
        delay(timeMillis = 1500)
        // TODO implement later -> Call to the repository. The repository should be implemented as offline first
        // Also fix the return type.

        return zip == "00000"
    }
}
