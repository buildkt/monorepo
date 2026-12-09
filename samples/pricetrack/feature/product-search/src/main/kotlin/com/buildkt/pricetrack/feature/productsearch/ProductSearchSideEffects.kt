package com.buildkt.pricetrack.feature.productsearch

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.latest
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = ProductSearchUiState::class)
class ProductSearchSideEffectsImpl @Inject constructor(private val productRepository: ProductRepository,) :
    ProductSearchSideEffectMap() {

    // Latest: a newer search cancels one still running, so a slow older query can't overwrite newer results.
    override val triggerSearch = triggerSearch(productRepository).latest()
    override val loadBrands = loadBrands(productRepository)
}

internal fun triggerSearch(repository: ProductRepository) =
    sideEffect<ProductSearchUiState, ProductSearchIntent.TriggerSearch, ProductSearchIntent> { state, intent ->
        try {
            val resultsFlow = repository.getPagedAll(query = state.query, brand = state.selectedBrand)
            ProductSearchIntent.SearchResult.Success(results = resultsFlow)
        } catch (e: AppErrorException) {
            ProductSearchIntent.SearchResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            ProductSearchIntent.SearchResult.Failure(error = AppError.Unknown(e))
        }
    }

internal fun loadBrands(repository: ProductRepository) =
    sideEffect<ProductSearchUiState, ProductSearchIntent.LoadBrands, ProductSearchIntent> { _, intent ->
        try {
            val brands = repository.getBrands()
            ProductSearchIntent.LoadBrandsResult.Success(brands = brands)
        } catch (e: AppErrorException) {
            ProductSearchIntent.LoadBrandsResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            ProductSearchIntent.LoadBrandsResult.Failure(error = AppError.Unknown(e))
        }
    }
