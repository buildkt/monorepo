package com.buildkt.feature.card.domain

class SecurityCodeValidator {

    fun validate(code: String, expectedLength: Int): CvvError? = when {
        code.isBlank() -> CvvError.Empty
        code.length != expectedLength -> CvvError.InvalidLength
        else -> null
    }
}
