package com.buildkt.pricetrack.domain

/** The shortest password the server accepts. */
const val MIN_PASSWORD_LENGTH = 8

private val EMAIL =
    Regex("[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+")

/** Whether [email] looks like an address worth sending to the server. */
fun isValidEmail(email: String): Boolean = EMAIL.matches(email)
