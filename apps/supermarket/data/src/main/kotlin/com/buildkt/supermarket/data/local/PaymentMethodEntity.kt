package com.buildkt.supermarket.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.supermarket.domain.CardType
import com.buildkt.supermarket.domain.PaymentMethod

@Entity(tableName = "payment_methods")
data class PaymentMethodEntity(
    @PrimaryKey val id: String,
    val cardType: CardType,
    val lastFourDigits: String,
    val cardholderName: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val isDefault: Boolean,
) {
    fun toDomain(): PaymentMethod = PaymentMethod(
        id = id,
        cardType = cardType,
        lastFourDigits = lastFourDigits,
        cardholderName = cardholderName,
        expiryMonth = expiryMonth,
        expiryYear = expiryYear,
        isDefault = isDefault,
    )
}

fun PaymentMethod.toEntity(): PaymentMethodEntity = PaymentMethodEntity(
    id = id,
    cardType = cardType,
    lastFourDigits = lastFourDigits,
    cardholderName = cardholderName,
    expiryMonth = expiryMonth,
    expiryYear = expiryYear,
    isDefault = isDefault,
)
