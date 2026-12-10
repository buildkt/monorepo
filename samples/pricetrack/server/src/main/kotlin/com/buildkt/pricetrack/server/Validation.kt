package com.buildkt.pricetrack.server

import com.buildkt.backend.core.ApiException

/** [value] trimmed, or a 400 if it's blank or longer than [maxLength]. */
internal fun requiredText(field: String, value: String, maxLength: Int): String {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) throw ApiException.badRequest("'$field' must not be blank")
    return checkedLength(field, trimmed, maxLength)
}

/** [value] trimmed, `null` if blank, or a 400 if it's longer than [maxLength]. */
internal fun optionalText(field: String, value: String?, maxLength: Int): String? =
    value?.trim()?.takeIf { it.isNotEmpty() }?.let { checkedLength(field, it, maxLength) }

private fun checkedLength(field: String, value: String, maxLength: Int): String {
    if (value.length > maxLength) throw ApiException.badRequest("'$field' must have at most $maxLength characters")
    return value
}

internal object Limits {
    const val NAME = 200
    const val TEXT = 1_000
    const val BARCODE = 64
    const val URL = 2_048
    const val PATH = 512
    const val MAX_AMOUNT_CENTS = 100_000_000_00L
}
