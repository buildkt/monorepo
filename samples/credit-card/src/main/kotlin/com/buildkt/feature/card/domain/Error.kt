package com.buildkt.feature.card.domain

sealed class CardNumberError {
    object Empty : CardNumberError()
    object InvalidLuhn : CardNumberError()
}

sealed class CvvError {
    object Empty : CvvError()
    object InvalidLength : CvvError()
}

sealed class ExpiryCodeError {
    object Empty : ExpiryCodeError()
    object Expired : ExpiryCodeError()
    object InvalidMonth : ExpiryCodeError()
    object Malformed : ExpiryCodeError()
}
