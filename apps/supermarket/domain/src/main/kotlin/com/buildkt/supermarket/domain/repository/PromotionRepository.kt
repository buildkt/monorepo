package com.buildkt.supermarket.domain.repository

import com.buildkt.supermarket.domain.Promotion

interface PromotionRepository {
    suspend fun getActivePromotions(): List<Promotion>
    suspend fun getWeekendDeals(): List<Promotion>
    suspend fun getDailyOffers(): List<Promotion>
    suspend fun getById(id: String): Promotion?
}
