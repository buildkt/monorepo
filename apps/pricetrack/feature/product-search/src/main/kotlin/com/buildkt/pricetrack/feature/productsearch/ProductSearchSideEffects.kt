package com.buildkt.pricetrack.feature.productsearch

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = ProductSearchUiState::class)
class ProductSearchSideEffectsImpl @Inject constructor(private val productRepository: ProductRepository,) :
    ProductSearchSideEffectMap() {

    override val triggerSearch = triggerSearch(productRepository)
    override val loadBrands = loadBrands(productRepository)
}

internal fun triggerSearch(repository: ProductRepository) = sideEffect<ProductSearchUiState, ProductSearchIntent> {
        state,
        intent
    ->
    if (intent !is ProductSearchIntent.TriggerSearch) {
        error("triggerSearch only handles ProductSearchIntent.TriggerSearch. Current intent is $intent")
    }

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

internal fun loadBrands(repository: ProductRepository) = sideEffect<ProductSearchUiState, ProductSearchIntent> {
        _,
        intent
    ->
    if (intent !is ProductSearchIntent.LoadBrands) {
        error("loadBrands only handles ProductSearchIntent.LoadBrands. Current intent is $intent")
    }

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
