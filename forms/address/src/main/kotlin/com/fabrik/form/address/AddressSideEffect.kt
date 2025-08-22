package com.fabrik.form.address

sealed interface AddressSideEffect {

    object ValidateAddress : AddressSideEffect
}