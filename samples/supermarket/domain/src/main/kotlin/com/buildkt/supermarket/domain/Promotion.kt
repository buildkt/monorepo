package com.buildkt.supermarket.domain

data class Promotion(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val discountPercentage: Int?,
    val validFrom: Long,
    val validUntil: Long,
    val productIds: List<String>?,
    val promotionType: PromotionType,
) {
    val isActive: Boolean
        get() {
            val now = System.currentTimeMillis()
            return now in validFrom..validUntil
        }
}

enum class PromotionType(val displayName: String) {
    WEEKEND_DEAL("Weekend Deal"),
    DAILY_OFFER("Daily Offer"),
    FLASH_SALE("Flash Sale"),
    CLEARANCE("Clearance"),
    SEASONAL("Seasonal"),
}
