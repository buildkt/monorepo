package com.buildkt.pricetrack.data.remote

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductRemoteKeysEntity
import com.buildkt.pricetrack.data.local.ProductWithMinPrice
import com.buildkt.pricetrack.data.mapper.toAppError
import com.buildkt.pricetrack.domain.AppErrorException

@OptIn(ExperimentalPagingApi::class)
class ProductRemoteMediator(
    private val database: PriceTrackDatabase,
    private val remoteDataSource: ProductRemoteDataSource,
    private val query: String? = null,
    private val brand: String? = null,
) : RemoteMediator<Int, ProductWithMinPrice>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ProductWithMinPrice>
    ): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> {
                val remoteKeys = getRemoteKeyClosestToCurrentPosition(state)
                remoteKeys?.nextKey?.minus(1) ?: 1
            }
            LoadType.PREPEND -> {
                val remoteKeys = getRemoteKeyForFirstItem(state)
                val prevKey = remoteKeys?.prevKey
                    ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                prevKey
            }
            LoadType.APPEND -> {
                val remoteKeys = getRemoteKeyForLastItem(state)
                val nextKey = remoteKeys?.nextKey
                    ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                nextKey
            }
        }

        try {
            val offset = (page - 1) * state.config.pageSize
            val limit = state.config.pageSize
            val products = remoteDataSource.getProducts(offset = offset, limit = limit, query = query, brand = brand)

            val endOfPaginationReached = products.isEmpty()
            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    database.productRemoteKeysDao().clearRemoteKeys()
                    database.productDao().clearAll()
                }
                val prevKey = if (page == 1) null else page - 1
                val nextKey = if (endOfPaginationReached) null else page + 1
                val keys = products.map {
                    ProductRemoteKeysEntity(productId = it.id, prevKey = prevKey, nextKey = nextKey)
                }
                database.productRemoteKeysDao().insertAll(keys)
                database.productDao().insertAll(products.map { it.toEntity() })
            }
            return MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: Exception) {
            return MediatorResult.Error(AppErrorException(e.toAppError()))
        }
    }

    private suspend fun getRemoteKeyForLastItem(
        state: PagingState<Int, ProductWithMinPrice>
    ): ProductRemoteKeysEntity? = state.pages.lastOrNull {
        it.data.isNotEmpty()
    }?.data?.lastOrNull()
        ?.let { product ->
            database.productRemoteKeysDao().getRemoteKeysForProductId(product.id)
        }

    private suspend fun getRemoteKeyForFirstItem(
        state: PagingState<Int, ProductWithMinPrice>
    ): ProductRemoteKeysEntity? = state.pages.firstOrNull {
        it.data.isNotEmpty()
    }?.data?.firstOrNull()
        ?.let { product ->
            database.productRemoteKeysDao().getRemoteKeysForProductId(product.id)
        }

    private suspend fun getRemoteKeyClosestToCurrentPosition(
        state: PagingState<Int, ProductWithMinPrice>
    ): ProductRemoteKeysEntity? = state.anchorPosition?.let { position ->
        state.closestItemToPosition(position)?.id?.let { productId ->
            database.productRemoteKeysDao().getRemoteKeysForProductId(productId)
        }
    }
}
