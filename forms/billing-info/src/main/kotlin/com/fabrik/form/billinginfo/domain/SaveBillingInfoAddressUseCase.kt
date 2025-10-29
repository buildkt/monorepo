package com.fabrik.form.billinginfo.domain

import com.fabrik.form.address.domain.SaveAddressUseCase
import kotlinx.coroutines.delay

class SaveBillingInfoAddressUseCase : SaveAddressUseCase() {

    // TODO
    override suspend operator fun invoke(street: String, city: String, zip: String, country: String): Boolean {
        delay(timeMillis = 1500)

        return zip == ""
    }
}