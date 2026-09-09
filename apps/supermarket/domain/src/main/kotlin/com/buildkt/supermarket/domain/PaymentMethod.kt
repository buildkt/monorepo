package com.buildkt.supermarket.domain

data class PaymentMethod(
    val id: String,
    val cardType: CardType,
    val lastFourDigits: String,
    val cardholderName: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val isDefault: Boolean,
) {
    val maskedNumber: String get() = "**** **** **** $lastFourDigits"

    val expiryDisplay: String get() = "%02d/%02d".format(expiryMonth, expiryYear % 100)
}

enum class CardType(val displayName: String) {
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    AMEX("American Express"),
    DISCOVER("Discover"),
}
