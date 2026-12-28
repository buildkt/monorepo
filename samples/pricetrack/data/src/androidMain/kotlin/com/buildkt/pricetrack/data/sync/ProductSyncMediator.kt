package com.buildkt.pricetrack.data.sync

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.buildkt.pricetrack.data.local.ProductWithMinPrice
import com.buildkt.pricetrack.data.mapper.toAppError
import com.buildkt.pricetrack.domain.AppErrorException
import kotlinx.coroutines.CancellationException

/**
 * Makes refreshing the product list a sync. The list itself is paged from Room, which holds the whole catalog after
 * the first sync, so there are no remote pages to load. A filtered list ([syncOnStart] false) only syncs when the user
 * refreshes it, not on every letter typed.
 */
@OptIn(ExperimentalPagingApi::class)
class ProductSyncMediator(private val syncManager: SyncManager, private val syncOnStart: Boolean) :
    RemoteMediator<Int, ProductWithMinPrice>() {

    override suspend fun initialize(): InitializeAction =
        if (syncOnStart) InitializeAction.LAUNCH_INITIAL_REFRESH else InitializeAction.SKIP_INITIAL_REFRESH

    override suspend fun load(loadType: LoadType, state: PagingState<Int, ProductWithMinPrice>): MediatorResult = try {
        if (loadType == LoadType.REFRESH) syncManager.syncNow()
        MediatorResult.Success(endOfPaginationReached = true)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        MediatorResult.Error(AppErrorException(e.toAppError()))
    }
}
