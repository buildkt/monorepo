package com.buildkt.feature.card.domain

import java.time.LocalDate
import java.time.Year

class ExpiryDateValidator {

    /**
     *  Validates expiry date in the format "MMYY".
     */
    fun validate(expiry: String): ExpiryCodeError? {
        if (expiry.isBlank()) return ExpiryCodeError.Empty

        val month = expiry.substring(0, 2).toIntOrNull() ?: return ExpiryCodeError.Malformed
        val year = expiry.substring(2, 4).toIntOrNull() ?: return ExpiryCodeError.Malformed

        if (month !in 1..12) {
            return  ExpiryCodeError.InvalidMonth
        }

        val currentYear = Year.now().value % 100
        val currentMonth = LocalDate.now().monthValue
        if (year < currentYear || year == currentYear && month < currentMonth) return ExpiryCodeError.Expired

        return null
    }
}
