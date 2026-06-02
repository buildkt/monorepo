package com.buildkt.pricetrack.domain

data class Product(
    val id: String,
    val nameDutch: String?,
    val nameLocal: String?,
) {
    fun displayLabel(): String {
        val parts = listOfNotNull(
            nameLocal?.takeIf { it.isNotBlank() },
            nameDutch?.takeIf { it.isNotBlank() },
        )
        return if (parts.isEmpty()) {
            "Unnamed product"
        } else {
            parts.joinToString(separator = " · ")
        }
    }

    fun hasAtLeastOneName(): Boolean =
        !nameDutch.isNullOrBlank() || !nameLocal.isNullOrBlank()
}
