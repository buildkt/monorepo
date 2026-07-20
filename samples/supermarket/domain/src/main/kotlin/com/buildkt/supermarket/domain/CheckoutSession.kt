package com.buildkt.supermarket.domain

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckoutSession @Inject constructor() {
    var selectedAddress: Address? = null
    var selectedDeliveryMethod: DeliveryMethod = DeliveryMethod.STANDARD
    var selectedPaymentMethod: PaymentMethod? = null
    var lastOrderId: String = ""

    fun clear() {
        selectedAddress = null
        selectedDeliveryMethod = DeliveryMethod.STANDARD
        selectedPaymentMethod = null
        lastOrderId = ""
    }
}
