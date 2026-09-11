package com.buildkt.pricetrack.feature.supermarketdetail

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = SupermarketDetailUiState::class)
class SupermarketDetailSideEffects @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supermarketRepository: SupermarketRepository
) : SupermarketDetailSideEffectMap() {

    override val loadSupermarket get() = loadSupermarket(supermarketRepository)

    override val deleteSupermarket get() = deleteSupermarket(supermarketRepository)

    override val openMap get() = openMap(context)
}

private fun loadSupermarket(repository: SupermarketRepository) =
    sideEffect<SupermarketDetailUiState, SupermarketDetailIntent> {
            _,
            intent
        ->
        if (intent !is SupermarketDetailIntent.LoadSupermarket) {
            error("Expected SupermarketDetailIntent.LoadSupermarket intent but was $intent")
        }

        try {
            val supermarket = repository.getById(intent.supermarketId)
            if (supermarket != null) {
                SupermarketDetailIntent.LoadSupermarketResult.Success(supermarket)
            } else {
                SupermarketDetailIntent.LoadSupermarketResult.Failure(
                    AppError.Unknown(IllegalStateException("Supermarket not found."))
                )
            }
        } catch (e: AppErrorException) {
            SupermarketDetailIntent.LoadSupermarketResult.Failure(e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            SupermarketDetailIntent.LoadSupermarketResult.Failure(AppError.Unknown(e))
        }
    }

private fun deleteSupermarket(repository: SupermarketRepository) =
    sideEffect<SupermarketDetailUiState, SupermarketDetailIntent> {
            state,
            intent
        ->
        if (intent !is SupermarketDetailIntent.DeleteSupermarket) {
            error("Expected SupermarketDetailIntent.DeleteSupermarket intent but was $intent")
        }

        try {
            repository.delete(state.supermarketId)
            SupermarketDetailIntent.DeleteSupermarketResult.Success(state.supermarketId)
        } catch (e: AppErrorException) {
            SupermarketDetailIntent.DeleteSupermarketResult.Failure(e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            SupermarketDetailIntent.DeleteSupermarketResult.Failure(AppError.Unknown(e))
        }
    }

private fun openMap(context: Context) = sideEffect<SupermarketDetailUiState, SupermarketDetailIntent> {
        state,
        _
    ->
    val mapsLink = state.supermarket?.mapsLink
    if (!mapsLink.isNullOrBlank()) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, mapsLink.toUri()).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    null
}
