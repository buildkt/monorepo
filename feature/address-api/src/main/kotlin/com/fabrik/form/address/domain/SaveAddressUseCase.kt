package com.fabrik.form.address.domain

interface SaveAddressUseCase {

    suspend operator fun invoke(street: String, city: String, zip: String, country: String): Boolean

}
