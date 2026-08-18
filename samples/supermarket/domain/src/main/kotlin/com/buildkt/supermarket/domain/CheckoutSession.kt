package com.buildkt.supermarket.domain

class CheckoutSession {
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
