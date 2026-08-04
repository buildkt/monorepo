package com.buildkt.pricetrack.feature.supermarketlist

import android.content.Context
import android.content.Intent
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import javax.inject.Inject
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext

@MviSideEffects(uiState = SupermarketListUiState::class)
class SupermarketListSideEffects @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supermarketRepository: SupermarketRepository
) : SupermarketListSideEffectMap() {

    override val openSupermarketWebsite get() = openSupermarketWebsite(context)

    override val loadSupermarketList get() = loadSupermarkets(supermarketRepository)
}

private fun loadSupermarkets(repository: SupermarketRepository) = sideEffect<SupermarketListUiState, SupermarketListIntent> { _, _ ->
    try {
        val supermarkets = repository.getAll()

        SupermarketListIntent.LoadSupermarketsResult.Success(supermarkets = supermarkets)
    } catch (e: Exception) {
        SupermarketListIntent.LoadSupermarketsResult.Failure(e.message.orEmpty())
    }
}

private fun openSupermarketWebsite(context: Context) = sideEffect<SupermarketListUiState, SupermarketListIntent> { _, intent ->
    if (intent !is SupermarketListIntent.OpenSupermarketWebsite) {
        error("Expected SupermarketListIntent.OpenSupermarketWebsite intent but was $intent")
    }
    context.startActivity(
        Intent(Intent.ACTION_VIEW, intent.supermarketUrl.toUri()).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    )

    null
}
