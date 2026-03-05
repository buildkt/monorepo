package com.buildkt.supermarket.domain.repository

import com.buildkt.supermarket.domain.PaymentMethod

interface PaymentMethodRepository {
    suspend fun getPaymentMethods(): List<PaymentMethod>
    suspend fun getById(id: String): PaymentMethod?
    suspend fun getDefault(): PaymentMethod?
    suspend fun create(paymentMethod: PaymentMethod): PaymentMethod
    suspend fun delete(id: String)
    suspend fun setDefault(id: String)
}
