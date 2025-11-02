package com.fabrik.form.billinginfo.domain.usecase

import com.fabrik.form.address.domain.SaveAddressUseCase
import kotlinx.coroutines.delay
import javax.inject.Inject

class SaveBillingInfoAddressUseCase @Inject constructor() : SaveAddressUseCase() {

    // TODO from here I should get the buyer info and save it with the address in a billing info!
    override suspend operator fun invoke(street: String, city: String, zip: String, country: String): Boolean {
        delay(timeMillis = 1500)

        return zip == ""
    }
}