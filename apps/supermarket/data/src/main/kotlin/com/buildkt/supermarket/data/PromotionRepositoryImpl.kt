package com.buildkt.supermarket.data

import com.buildkt.supermarket.data.local.PromotionDao
import com.buildkt.supermarket.domain.Promotion
import com.buildkt.supermarket.domain.PromotionType
import com.buildkt.supermarket.domain.repository.PromotionRepository

class PromotionRepositoryImpl(
    private val promotionDao: PromotionDao,
) : PromotionRepository {

    override suspend fun getActivePromotions(): List<Promotion> =
        promotionDao.getActive().map { it.toDomain() }

    override suspend fun getWeekendDeals(): List<Promotion> =
        promotionDao.getByType(PromotionType.WEEKEND_DEAL).map { it.toDomain() }

    override suspend fun getDailyOffers(): List<Promotion> =
        promotionDao.getByType(PromotionType.DAILY_OFFER).map { it.toDomain() }

    override suspend fun getById(id: String): Promotion? =
        promotionDao.getById(id)?.toDomain()
}
