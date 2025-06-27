package com.fabrik.form.card.model.validation

import com.fabrik.form.card.model.SecurityCodeError
import javax.inject.Inject

class SecurityCodeValidator @Inject constructor() {

    fun validate(code: String, expectedLength: Int): SecurityCodeError? = when {
        code.isBlank() -> SecurityCodeError.Empty
        code.length != expectedLength -> SecurityCodeError.InvalidLength
        else -> null
    }
}
