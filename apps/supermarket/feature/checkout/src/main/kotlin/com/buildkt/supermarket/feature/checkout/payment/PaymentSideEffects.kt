package com.buildkt.supermarket.feature.checkout.payment

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.CardType
import com.buildkt.supermarket.domain.PaymentMethod
import com.buildkt.supermarket.domain.repository.PaymentMethodRepository

fun loadPaymentMethods(repository: PaymentMethodRepository) =
    sideEffect<PaymentUiState, PaymentIntent> { _, _ ->
        try {
            val methods = repository.getPaymentMethods()
            val defaultMethod = methods.find { it.isDefault }

            PaymentIntent.LoadResult.Success(
                paymentMethods = methods.map { method ->
                    PaymentMethodUiModel(
                        id = method.id,
                        cardType = method.cardType,
                        maskedNumber = method.maskedNumber,
                        cardholderName = method.cardholderName,
                        expiryDisplay = method.expiryDisplay,
                        isDefault = method.isDefault,
                        paymentMethod = method,
                    )
                },
                defaultPaymentMethodId = defaultMethod?.id,
            )
        } catch (e: Exception) {
            PaymentIntent.LoadResult.Failure(
                message = e.message ?: "Failed to load payment methods"
            )
        }
    }

fun saveNewCard(repository: PaymentMethodRepository) =
    sideEffect<PaymentUiState, PaymentIntent> { state, _ ->
        if (!state.showCardForm || !state.isFormValid) return@sideEffect null
        if (!state.saveCard) return@sideEffect null

        try {
            val expiryParts = state.expiryDate.split("/")
            val paymentMethod = PaymentMethod(
                id = "",
                cardType = state.detectedCardType ?: CardType.VISA,
                lastFourDigits = state.cardNumber.takeLast(4),
                cardholderName = state.cardholderName,
                expiryMonth = expiryParts[0].toInt(),
                expiryYear = 2000 + expiryParts[1].toInt(),
                isDefault = state.savedPaymentMethods.isEmpty(),
            )
            val saved = repository.create(paymentMethod)
            PaymentIntent.SaveCardResult.Success(saved.id)
        } catch (e: Exception) {
            PaymentIntent.SaveCardResult.Failure(
                message = e.message ?: "Failed to save card"
            )
        }
    }
