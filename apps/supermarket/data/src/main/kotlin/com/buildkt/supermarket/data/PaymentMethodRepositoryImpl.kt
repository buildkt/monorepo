package com.buildkt.supermarket.data

import com.buildkt.supermarket.data.local.PaymentMethodDao
import com.buildkt.supermarket.data.local.toEntity
import com.buildkt.supermarket.domain.PaymentMethod
import com.buildkt.supermarket.domain.repository.PaymentMethodRepository
import java.util.UUID

class PaymentMethodRepositoryImpl(
    private val paymentMethodDao: PaymentMethodDao,
) : PaymentMethodRepository {

    override suspend fun getPaymentMethods(): List<PaymentMethod> =
        paymentMethodDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): PaymentMethod? =
        paymentMethodDao.getById(id)?.toDomain()

    override suspend fun getDefault(): PaymentMethod? =
        paymentMethodDao.getDefault()?.toDomain()

    override suspend fun create(paymentMethod: PaymentMethod): PaymentMethod {
        val withId = paymentMethod.copy(id = UUID.randomUUID().toString())
        if (withId.isDefault) {
            paymentMethodDao.clearDefault()
        }
        paymentMethodDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun delete(id: String) {
        paymentMethodDao.deleteById(id)
    }

    override suspend fun setDefault(id: String) {
        paymentMethodDao.clearDefault()
        paymentMethodDao.setDefault(id)
    }
}
