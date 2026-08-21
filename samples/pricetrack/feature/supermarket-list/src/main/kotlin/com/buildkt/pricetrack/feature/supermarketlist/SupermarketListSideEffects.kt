package com.buildkt.pricetrack.feature.supermarketlist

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

@MviSideEffects(uiState = SupermarketListUiState::class)
class SupermarketListSideEffects @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supermarketRepository: SupermarketRepository
) : SupermarketListSideEffectMap() {

    override val openSupermarketWebsite get() = openSupermarketWebsite(context)

    override val loadSupermarketList get() = loadSupermarkets(supermarketRepository)
}

private fun loadSupermarkets(repository: SupermarketRepository) = sideEffect<SupermarketListUiState, SupermarketListIntent> {
        _,
        _
    ->
    try {
        val supermarkets = repository.getAll()

        SupermarketListIntent.LoadSupermarketsResult.Success(supermarkets = supermarkets)
    } catch (e: AppErrorException) {
        SupermarketListIntent.LoadSupermarketsResult.Failure(e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        SupermarketListIntent.LoadSupermarketsResult.Failure(AppError.Unknown(e))
    }
}

private fun openSupermarketWebsite(context: Context) = sideEffect<SupermarketListUiState, SupermarketListIntent> {
        _,
        intent
    ->
    if (intent !is SupermarketListIntent.OpenSupermarketWebsite) {
        error("Expected SupermarketListIntent.OpenSupermarketWebsite intent but was $intent")
    }
    context.startActivity(
        Intent(Intent.ACTION_VIEW, intent.supermarketUrl.toUri()).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    )

    null
}
