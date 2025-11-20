package com.fabrik.feature.card.presentation

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.feature.card.cvv.CardCvvConfiguration
import com.fabrik.feature.card.expiry.CardExpiryConfiguration
import com.fabrik.feature.card.number.CardNumberConfiguration
import com.fabrik.feature.card.review.CardReviewConfiguration

@GenerateConfigurationDsl
data class CardFormConfiguration(
    val route: String,
    val numberPane: CardNumberConfiguration,
    val expiryPane: CardExpiryConfiguration,
    val cvvPane: CardCvvConfiguration,
    val reviewPane: CardReviewConfiguration,
)
