package com.fabrik.form.billinginfo.domain.usecase

interface SaveBuyerInfoUseCase {

    suspend operator fun invoke(name: String, lastName: String)
}
